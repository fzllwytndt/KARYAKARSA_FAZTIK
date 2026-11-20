package com.scriptsmiths.karyakarsa.ui.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scriptsmiths.karyakarsa.data.local.ChapterEntity
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.WorkType
import com.scriptsmiths.karyakarsa.ui.components.ComicPanel
import com.scriptsmiths.karyakarsa.ui.components.ContinueReadingCard
import com.scriptsmiths.karyakarsa.ui.components.EmptyState
import com.scriptsmiths.karyakarsa.ui.components.GenreTag
import com.scriptsmiths.karyakarsa.ui.components.InfoBanner
import com.scriptsmiths.karyakarsa.ui.components.KakoinPill
import com.scriptsmiths.karyakarsa.ui.components.KonfirmasiTransaksiDialog
import com.scriptsmiths.karyakarsa.ui.components.SaldoTidakCukupDialog
import com.scriptsmiths.karyakarsa.ui.components.SectionHeader
import com.scriptsmiths.karyakarsa.ui.components.WorkCover
import com.scriptsmiths.karyakarsa.ui.components.WorkPosterCard
import com.scriptsmiths.karyakarsa.ui.components.WorkRowCard
import com.scriptsmiths.karyakarsa.ui.screens.splash.SplashScreen
import com.scriptsmiths.karyakarsa.ui.theme.KaryaKarsaCloneTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SearchOff

/**
 * Pratinjau (Preview) komponen antarmuka.
 *
 * Proyek ini memakai Jetpack Compose sesuai ketentuan brief, sehingga tampilannya ditulis
 * dengan kode Kotlin — bukan berkas layout XML. Berkas inilah yang membuat panel
 * **Design / Split** di Android Studio dapat menampilkan rancangan antarmuka:
 * buka berkas ini, lalu pilih tombol **Split** atau **Design** di sudut kanan atas editor.
 *
 * Setiap fungsi di bawah memakai data contoh, jadi pratinjau dapat dirender tanpa menjalankan
 * aplikasi dan tanpa basis data.
 */

private val contohNovel = WorkEntity(
    id = "n1",
    title = "Senja di Ujung Tangga",
    author = "Anindya Prameswari",
    type = WorkType.NOVEL,
    genre = Genre.ROMANCE,
    tagline = "Dua orang, satu undakan tangga, dan senja yang jujur.",
    synopsis = "Lira selalu duduk di tangga darurat gedung Fakultas Teknik setiap pukul lima sore.",
    rating = 4.8,
    readerCount = 182_400,
    releaseOrder = 14,
    coverSeed = 0,
    isFeatured = true
)

private val contohKomik = WorkEntity(
    id = "k1",
    title = "Garuda Senja",
    author = "Studio Lintang",
    type = WorkType.KOMIK,
    genre = Genre.ACTION,
    tagline = "Satu peti, satu rangka sayap, satu kurir paket.",
    synopsis = "Jingga menemukan rangka sayap logam yang masih berdenyut di dalam sebuah peti.",
    rating = 4.8,
    readerCount = 221_700,
    releaseOrder = 7,
    coverSeed = 2,
    isFeatured = true
)

private val contohBab = ChapterEntity(
    workId = "n1",
    chapterIndex = 3,
    title = "Meja Pojok Perpustakaan",
    body = "Permintaan maaf, ternyata, tidak selalu membuat keadaan lebih ringan.",
    isPremium = true,
    priceKakoin = 20
)

@Preview(name = "Splash Screen", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun PratinjauSplash() {
    KaryaKarsaCloneTheme {
        SplashScreen(onFinished = {})
    }
}

@Preview(name = "Cover Karya", showBackground = true)
@Composable
private fun PratinjauCover() {
    KaryaKarsaCloneTheme {
        Surface {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WorkCover(
                    title = contohNovel.title,
                    coverSeed = contohNovel.coverSeed,
                    type = contohNovel.type
                )
                WorkCover(
                    title = contohKomik.title,
                    coverSeed = contohKomik.coverSeed,
                    type = contohKomik.type
                )
            }
        }
    }
}

@Preview(name = "Kartu Karya (poster)", showBackground = true)
@Composable
private fun PratinjauKartuPoster() {
    KaryaKarsaCloneTheme {
        Surface {
            WorkPosterCard(
                work = contohNovel,
                onClick = {},
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Kartu Karya (baris)", showBackground = true, widthDp = 360)
@Composable
private fun PratinjauKartuBaris() {
    KaryaKarsaCloneTheme {
        Surface {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WorkRowCard(work = contohNovel, onClick = {})
                WorkRowCard(work = contohKomik, onClick = {})
            }
        }
    }
}

@Preview(name = "Kartu Lanjut Baca", showBackground = true, widthDp = 300)
@Composable
private fun PratinjauLanjutBaca() {
    KaryaKarsaCloneTheme {
        Surface {
            ContinueReadingCard(
                title = contohKomik.title,
                author = contohKomik.author,
                coverSeed = contohKomik.coverSeed,
                type = contohKomik.type,
                lastChapter = 2,
                totalChapters = 4,
                onClick = {},
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Preview(name = "Judul Bagian & Lencana", showBackground = true, widthDp = 360)
@Composable
private fun PratinjauSectionDanLencana() {
    KaryaKarsaCloneTheme {
        Surface {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = "Sedang Populer",
                    subtitle = "Paling banyak dibaca minggu ini",
                    actionLabel = "Semua kategori",
                    onActionClick = {}
                )
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KakoinPill(balance = 1_000_000)
                    GenreTag(label = "Romance")
                    GenreTag(label = "Novel", highlight = true)
                    InfoBanner(
                        text = "Seluruh pembelian Kakoin pada aplikasi ini bersifat simulasi."
                    )
                }
            }
        }
    }
}

@Preview(name = "Panel Komik", showBackground = true, widthDp = 360)
@Composable
private fun PratinjauPanelKomik() {
    KaryaKarsaCloneTheme {
        Surface {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ComicPanel(
                    panelNumber = 1,
                    caption = "Kota Nusabaru dari udara saat matahari terbenam.",
                    coverSeed = 2
                )
                ComicPanel(
                    panelNumber = 3,
                    caption = "Jingga berlari di atas rel, sayap setengah terbuka.",
                    coverSeed = 2
                )
            }
        }
    }
}

@Preview(name = "Keadaan Kosong", showBackground = true, widthDp = 360, heightDp = 420)
@Composable
private fun PratinjauKeadaanKosong() {
    KaryaKarsaCloneTheme {
        Surface {
            EmptyState(
                icon = Icons.Filled.SearchOff,
                title = "Karya tidak ditemukan",
                message = "Tidak ada karya yang cocok dengan kata kunci atau filter yang dipilih.",
                actionLabel = "Hapus semua filter",
                onActionClick = {}
            )
        }
    }
}

@Preview(name = "Dialog Konfirmasi Kakoin", showBackground = true, widthDp = 360, heightDp = 520)
@Composable
private fun PratinjauDialogKonfirmasi() {
    KaryaKarsaCloneTheme {
        KonfirmasiTransaksiDialog(
            judul = "Buka bab premium?",
            pesan = "Bab ${contohBab.chapterIndex} — ${contohBab.title} adalah bab premium.",
            saldoSekarang = 1_000_000,
            jumlah = -contohBab.priceKakoin,
            labelSetuju = "Buka dengan ${contohBab.priceKakoin} Kakoin",
            onSetuju = {},
            onBatal = {}
        )
    }
}

@Preview(name = "Dialog Saldo Kurang", showBackground = true, widthDp = 360, heightDp = 420)
@Composable
private fun PratinjauDialogSaldoKurang() {
    KaryaKarsaCloneTheme {
        SaldoTidakCukupDialog(
            dibutuhkan = 20,
            saldo = 5,
            onTopUp = {},
            onTutup = {}
        )
    }
}
