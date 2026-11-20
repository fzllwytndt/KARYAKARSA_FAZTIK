# -*- coding: utf-8 -*-
"""Mengubah PRD.md dan MVP.md menjadi dokumen Word bergaya akademik kampus."""
import re
import sys
from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

FONT = "Times New Roman"
FONT_KODE = "Consolas"
LEBAR_PAKAI = Cm(14.0)          # A4 21 cm - margin kiri 4 cm - kanan 3 cm
AMBANG_SAMBUNG = 70              # baris sumber dianggap terpotong bila >= sekian karakter


# ---------------------------------------------------------------- util dokumen
def arsir(elemen, warna_hex):
    """Memberi warna latar pada sel tabel atau paragraf."""
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), warna_hex)
    elemen.append(shd)


def ulang_baris_judul(baris):
    """Menandai baris pertama tabel agar diulang di tiap halaman."""
    trPr = baris._tr.get_or_add_trPr()
    el = OxmlElement("w:tblHeader")
    el.set(qn("w:val"), "true")
    trPr.append(el)


def siapkan_gaya(doc):
    normal = doc.styles["Normal"]
    normal.font.name = FONT
    normal.font.size = Pt(12)
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), FONT)
    pf = normal.paragraph_format
    pf.line_spacing = 1.5
    pf.space_after = Pt(6)
    pf.space_before = Pt(0)

    for sec in doc.sections:
        sec.left_margin = Cm(4)
        sec.top_margin = Cm(3)
        sec.right_margin = Cm(3)
        sec.bottom_margin = Cm(3)


# ------------------------------------------------------------- teks sebaris
POLA_INLINE = re.compile(r"(\*\*.+?\*\*|\*[^*\s][^*]*?\*|`[^`]+?`)")


def tulis_teks(par, teks, ukuran=Pt(12)):
    """Menulis teks ke paragraf sambil menerjemahkan **tebal**, *miring*, dan `kode`."""
    for bagian in POLA_INLINE.split(teks):
        if not bagian:
            continue
        if bagian.startswith("**") and bagian.endswith("**") and len(bagian) > 4:
            r = par.add_run(bagian[2:-2])
            r.bold = True
        elif bagian.startswith("`") and bagian.endswith("`") and len(bagian) > 2:
            r = par.add_run(bagian[1:-1])
            r.font.name = FONT_KODE
            r.font.size = Pt(ukuran.pt - 1.5)
        elif bagian.startswith("*") and bagian.endswith("*") and len(bagian) > 2:
            r = par.add_run(bagian[1:-1])
            r.italic = True
        else:
            r = par.add_run(bagian)
        r.font.size = ukuran
        if r.font.name != FONT_KODE:
            r.font.name = FONT


# ------------------------------------------------------------------ penulis
class Penulis:
    def __init__(self, doc):
        self.doc = doc

    def judul(self, teks):
        p = self.doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.space_after = Pt(6)
        r = p.add_run(teks.upper())
        r.bold = True
        r.font.size = Pt(14)
        r.font.name = FONT

    def subjudul(self, teks):
        p = self.doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.space_after = Pt(18)
        tulis_teks(p, teks, Pt(12))
        for r in p.runs:
            r.bold = True

    def heading(self, teks, taraf):
        p = self.doc.add_paragraph()
        pf = p.paragraph_format
        pf.space_before = Pt(18 if taraf == 1 else 12)
        pf.space_after = Pt(6)
        pf.keep_with_next = True
        r = p.add_run(teks.upper() if taraf == 1 else teks)
        r.bold = True
        r.font.size = Pt(14 if taraf == 1 else 12)
        r.font.name = FONT

    def paragraf(self, teks, indent=True):
        p = self.doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        if indent:
            p.paragraph_format.first_line_indent = Cm(1.27)
        tulis_teks(p, teks)

    def butir(self, teks, penanda, taraf=0):
        """Menulis butir daftar dengan penanda harfiah dari sumber (bukan penomoran Word,
        yang akan melanjutkan hitungan dari daftar sebelumnya)."""
        p = self.doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        pf = p.paragraph_format
        kiri = 1.0 + taraf * 0.75
        pf.left_indent = Cm(kiri)
        pf.first_line_indent = Cm(-0.75)
        pf.space_after = Pt(3)
        pf.line_spacing = 1.5
        pf.tab_stops.add_tab_stop(Cm(kiri))
        r = p.add_run(("•" if penanda in "*-" else penanda) + "\t")
        r.font.name = FONT
        r.font.size = Pt(12)
        tulis_teks(p, teks)

    def kode(self, baris_baris):
        # ukuran huruf dikecilkan secukupnya agar diagram terlebar tetap muat satu baris
        terpanjang = max((len(b) for b in baris_baris), default=1)
        ukuran = 8.5 if terpanjang <= 74 else max(6.5, round(13.7 / (terpanjang * 0.0212), 1))
        for baris in baris_baris:
            p = self.doc.add_paragraph()
            pf = p.paragraph_format
            pf.line_spacing = 1.0
            pf.space_after = Pt(0)
            pf.space_before = Pt(0)
            pf.left_indent = Cm(0.3)
            r = p.add_run(baris if baris.strip() else " ")
            r.font.name = FONT_KODE
            r.font.size = Pt(ukuran)
            arsir(p._p.get_or_add_pPr(), "F4F4F4")
        kosong = self.doc.add_paragraph()
        kosong.paragraph_format.space_after = Pt(6)
        kosong.paragraph_format.line_spacing = 1.0

    @staticmethod
    def _lebar_kolom(baris_baris, jml_kolom):
        """Membagi lebar kolom menurut panjang isinya, bukan dibagi rata."""
        bobot, dasar = [], []
        for j in range(jml_kolom):
            panjang, kata_terpanjang = [], 1
            for b in baris_baris:
                sel = re.sub(r"[*`]", "", b[j] if j < len(b) else "")
                panjang.append(len(sel))
                for kata in sel.split():
                    kata_terpanjang = max(kata_terpanjang, len(kata))
            terpanjang = min(max(panjang), 60)
            rata = sum(panjang) / len(panjang)
            bobot.append(max(0.55 * terpanjang + 0.45 * rata, 3.0))
            # kata terpanjang harus muat utuh agar kepala kolom tidak terpenggal
            dasar.append(min(2.8, 0.19 * kata_terpanjang + 0.5))

        total_cm = LEBAR_PAKAI.cm
        lebar_cm = [total_cm * b / sum(bobot) for b in bobot]

        # kolom sempit dinaikkan ke batas minimum, sisanya dibagi ulang
        for _ in range(jml_kolom):
            kurang = [i for i, v in enumerate(lebar_cm) if v < dasar[i]]
            if not kurang:
                break
            tambahan = sum(dasar[i] - lebar_cm[i] for i in kurang)
            longgar = [i for i in range(jml_kolom) if i not in kurang]
            if not longgar:
                break
            sisa = sum(lebar_cm[i] for i in longgar)
            for i in kurang:
                lebar_cm[i] = dasar[i]
            for i in longgar:
                lebar_cm[i] -= tambahan * lebar_cm[i] / sisa
        return [Cm(v) for v in lebar_cm]

    def tabel(self, baris_baris, ada_judul):
        jml_kolom = len(baris_baris[0])
        tbl = self.doc.add_table(rows=0, cols=jml_kolom)
        tbl.style = "Table Grid"
        tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
        tbl.autofit = False

        lebar = self._lebar_kolom(baris_baris, jml_kolom)
        ukuran_sel = Pt(9) if jml_kolom >= 5 else Pt(10)

        for i, isi_baris in enumerate(baris_baris):
            baris = tbl.add_row()
            judul_baris = ada_judul and i == 0
            for j, sel in enumerate(isi_baris):
                c = baris.cells[j]
                c.width = lebar[j]
                p = c.paragraphs[0]
                p.paragraph_format.line_spacing = 1.0
                p.paragraph_format.space_after = Pt(2)
                p.paragraph_format.space_before = Pt(2)
                tulis_teks(p, sel, ukuran_sel)
                if judul_baris:
                    for r in p.runs:
                        r.bold = True
                    arsir(c._tc.get_or_add_tcPr(), "EDEDED")
            if judul_baris:
                ulang_baris_judul(baris)

        sesudah = self.doc.add_paragraph()
        sesudah.paragraph_format.space_after = Pt(6)
        sesudah.paragraph_format.line_spacing = 1.0


# ------------------------------------------------------------------- pengurai
RE_BUTIR = re.compile(r"^(\s*)([*\-]|\d+\.)\s+(.+)$")
RE_META = re.compile(r"^\*\*[^*]+:\*\*")
RE_HEAD = re.compile(r"^(#{1,6})\s+(.*)$")


def pisah_sel(baris):
    return [s.strip() for s in baris.strip().strip("|").split("|")]


def ubah(sumber, tujuan):
    teks = open(sumber, encoding="utf-8").read().replace("\r\n", "\n")
    baris_baris = teks.split("\n")

    doc = Document()
    siapkan_gaya(doc)
    w = Penulis(doc)

    i = 0
    judul_terpasang = False
    sudah_subjudul = False
    sisa_par = []

    def buang_par():
        nonlocal sisa_par
        if sisa_par:
            w.paragraf(" ".join(sisa_par))
            sisa_par = []

    while i < len(baris_baris):
        baris = baris_baris[i]
        polos = baris.strip()

        # --- blok kode ---
        if polos.startswith("```"):
            buang_par()
            i += 1
            isi = []
            while i < len(baris_baris) and not baris_baris[i].strip().startswith("```"):
                isi.append(baris_baris[i])
                i += 1
            w.kode(isi)
            i += 1
            continue

        # --- baris kosong / garis pemisah ---
        if not polos:
            buang_par()
            i += 1
            continue
        if re.fullmatch(r"-{3,}|\*{3,}|_{3,}", polos):
            buang_par()
            i += 1
            continue

        # --- heading ---
        m = RE_HEAD.match(polos)
        if m:
            buang_par()
            taraf, isi = len(m.group(1)), m.group(2).strip()
            if taraf == 1 and not judul_terpasang:
                w.judul(isi)
                judul_terpasang = True
            elif taraf == 2 and judul_terpasang and not sudah_subjudul and not re.match(r"^\d", isi):
                w.subjudul(isi)
                sudah_subjudul = True
            else:
                sudah_subjudul = True
                w.heading(isi, 1 if taraf == 2 else 2)
            i += 1
            continue

        # --- tabel ---
        if polos.startswith("|"):
            buang_par()
            blok = []
            while i < len(baris_baris) and baris_baris[i].strip().startswith("|"):
                blok.append(baris_baris[i])
                i += 1
            if len(blok) >= 2 and re.fullmatch(r"[\s|:\-]+", blok[1].strip()):
                judul_sel = pisah_sel(blok[0])
                isi = [pisah_sel(b) for b in blok[2:]]
                ada_judul = any(s for s in judul_sel)
                data = ([judul_sel] if ada_judul else []) + isi
                if data:
                    w.tabel(data, ada_judul)
            else:
                for b in blok:
                    w.paragraf(b.strip(), indent=False)
            continue

        # --- daftar ---
        mb = RE_BUTIR.match(baris)
        if mb:
            buang_par()
            spasi, tanda, isi = mb.group(1), mb.group(2), mb.group(3)
            taraf = min(len(spasi) // 2, 2)
            j = i + 1
            while j < len(baris_baris):
                lanjut = baris_baris[j]
                if not lanjut.strip() or RE_BUTIR.match(lanjut) or lanjut.strip().startswith(("|", "#", "```")):
                    break
                if not lanjut.startswith(" "):
                    break
                isi += " " + lanjut.strip()
                j += 1
            w.butir(isi, tanda, taraf)
            i = j
            continue

        # --- paragraf biasa (gabungkan baris yang terpotong di sumber) ---
        if sisa_par and (len(sisa_par[-1]) < AMBANG_SAMBUNG or RE_META.match(polos)):
            buang_par()
        sisa_par.append(polos)
        i += 1

    buang_par()
    doc.save(tujuan)
    return tujuan


if __name__ == "__main__":
    for sumber, tujuan in [(sys.argv[1], sys.argv[2])]:
        hasil = ubah(sumber, tujuan)
        print("selesai:", hasil)
