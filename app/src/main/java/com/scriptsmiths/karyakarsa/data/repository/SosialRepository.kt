package com.scriptsmiths.karyakarsa.data.repository

import com.scriptsmiths.karyakarsa.data.local.WorkDao
import com.scriptsmiths.karyakarsa.data.remote.ApiClient
import com.scriptsmiths.karyakarsa.data.remote.ApiException
import org.json.JSONArray
import org.json.JSONObject

/** Satu ulasan pembaca terhadap sebuah karya. */
data class Ulasan(
    val id: Long,
    val workId: String,
    val userId: String,
    val username: String,
    val displayName: String,
    val rating: Int,
    val isi: String,
    val dibuat: Long,
    val diubah: Long
)

/** Ringkasan seluruh ulasan sebuah karya: rata-rata, jumlah, dan sebaran per bintang. */
data class RingkasanUlasan(
    val rataRata: Double = 0.0,
    val jumlah: Int = 0,
    /** Indeks 0 = jumlah bintang 1, indeks 4 = jumlah bintang 5. */
    val sebaran: List<Int> = List(5) { 0 }
)

/** Satu halaman hasil ulasan dari server. */
data class HalamanUlasan(
    val ringkasan: RingkasanUlasan,
    /** Rating tampilan karya (campuran rating awal dan ulasan pembaca). */
    val ratingKarya: Double,
    val milikku: Ulasan?,
    val daftar: List<Ulasan>,
    val adaLagi: Boolean
)

/** Hasil menulis atau menghapus ulasan: ringkasan dan rating karya yang sudah dihitung ulang. */
data class HasilUlasan(
    val ulasanBaru: Ulasan?,
    val ringkasan: RingkasanUlasan,
    val ratingKarya: Double
)

/** Satu komentar pada sebuah bab. */
data class Komentar(
    val id: Long,
    val workId: String,
    val chapterIndex: Int,
    val userId: String,
    val username: String,
    val displayName: String,
    /** True bila pengomentarnya adalah pemilik karya (diberi lencana "Penulis"). */
    val penulis: Boolean,
    val isi: String,
    val dibuat: Long
)

data class HalamanKomentar(
    val total: Int,
    val daftar: List<Komentar>,
    val adaLagi: Boolean
)

/** Hasil operasi tulis pada ulasan/komentar: berhasil membawa data, gagal membawa pesan layar. */
sealed interface HasilSosial<out T> {
    data class Berhasil<T>(val data: T) : HasilSosial<T>
    data class Gagal(val pesan: String, val tidakTerhubung: Boolean = false) : HasilSosial<Nothing>
}

/** Aturan penulisan ulasan dan komentar; sama dengan aturan di backend. */
object ValidasiSosial {
    const val MAKS_ISI = 500

    fun periksaUlasan(rating: Int, isi: String): String? = when {
        rating !in 1..5 -> "Pilih jumlah bintang 1 sampai 5"
        isi.trim().length > MAKS_ISI -> "Ulasan maksimal $MAKS_ISI karakter"
        else -> null
    }

    fun periksaKomentar(isi: String): String? = when {
        isi.trim().isEmpty() -> "Komentar belum ditulis"
        isi.trim().length > MAKS_ISI -> "Komentar maksimal $MAKS_ISI karakter"
        else -> null
    }
}

/**
 * Fitur sosial: ulasan (bintang + teks) per karya dan komentar per bab.
 *
 * Datanya hidup di server (tabel `reviews` dan `comments`), bukan di Room, karena nilainya
 * milik semua pembaca — bukan hanya perangkat ini. Karena itu seluruh fungsi di sini butuh
 * koneksi; saat server tak terjangkau, layar menampilkan pesan dan tombol coba lagi.
 */
class SosialRepository(
    private val api: ApiClient,
    private val workDao: WorkDao
) {

    // ----- Ulasan -----

    suspend fun muatUlasan(workId: String, offset: Int, limit: Int = BATAS_HALAMAN_ULASAN): HasilSosial<HalamanUlasan> =
        panggil {
            val data = api.get("/api/works/$workId/reviews?limit=$limit&offset=$offset")
                .getJSONObject("data")
            val rating = data.optDouble("rating", 0.0)
            if (offset == 0) workDao.updateRating(workId, rating)
            HalamanUlasan(
                ringkasan = data.getJSONObject("summary").keRingkasan(),
                ratingKarya = rating,
                milikku = data.optJSONObject("mine")?.keUlasan(),
                daftar = data.getJSONArray("reviews").keDaftarUlasan(),
                adaLagi = data.optBoolean("hasMore", false)
            )
        }

    /** Menulis ulasan baru, atau memperbarui ulasan milik sendiri bila sudah ada. */
    suspend fun kirimUlasan(workId: String, rating: Int, isi: String): HasilSosial<HasilUlasan> {
        ValidasiSosial.periksaUlasan(rating, isi)?.let { return HasilSosial.Gagal(it) }
        val badan = JSONObject().put("rating", rating).put("body", isi.trim())
        return panggil {
            val data = api.put("/api/works/$workId/reviews", badan).getJSONObject("data")
            simpanRating(workId, data)
            HasilUlasan(
                ulasanBaru = data.getJSONObject("review").keUlasan(),
                ringkasan = data.getJSONObject("summary").keRingkasan(),
                ratingKarya = data.optDouble("rating", 0.0)
            )
        }
    }

    suspend fun hapusUlasanku(workId: String): HasilSosial<HasilUlasan> = panggil {
        val data = api.delete("/api/works/$workId/reviews/mine").getJSONObject("data")
        simpanRating(workId, data)
        HasilUlasan(null, data.getJSONObject("summary").keRingkasan(), data.optDouble("rating", 0.0))
    }

    /** Hapus ulasan orang lain (moderasi admin) atau ulasan sendiri berdasarkan id. */
    suspend fun hapusUlasan(workId: String, idUlasan: Long): HasilSosial<HasilUlasan> = panggil {
        val data = api.delete("/api/reviews/$idUlasan").getJSONObject("data")
        simpanRating(workId, data)
        HasilUlasan(null, data.getJSONObject("summary").keRingkasan(), data.optDouble("rating", 0.0))
    }

    // ----- Komentar bab -----

    /** [sebelum] adalah id komentar terlama yang sudah tampil; null untuk halaman pertama. */
    suspend fun muatKomentar(
        workId: String,
        chapterIndex: Int,
        sebelum: Long?,
        limit: Int = BATAS_HALAMAN_KOMENTAR
    ): HasilSosial<HalamanKomentar> = panggil {
        val query = buildString {
            append("?limit=").append(limit)
            if (sebelum != null) append("&before=").append(sebelum)
        }
        val data = api.get("/api/works/$workId/chapters/$chapterIndex/comments$query")
            .getJSONObject("data")
        HalamanKomentar(
            total = data.getInt("total"),
            daftar = data.getJSONArray("comments").keDaftarKomentar(),
            adaLagi = data.optBoolean("hasMore", false)
        )
    }

    suspend fun kirimKomentar(
        workId: String,
        chapterIndex: Int,
        isi: String
    ): HasilSosial<Pair<Komentar, Int>> {
        ValidasiSosial.periksaKomentar(isi)?.let { return HasilSosial.Gagal(it) }
        return panggil {
            val data = api.post(
                "/api/works/$workId/chapters/$chapterIndex/comments",
                JSONObject().put("body", isi.trim())
            ).getJSONObject("data")
            data.getJSONObject("comment").keKomentar() to data.getInt("total")
        }
    }

    /** Mengembalikan jumlah komentar bab itu setelah penghapusan. */
    suspend fun hapusKomentar(idKomentar: Long): HasilSosial<Int> = panggil {
        api.delete("/api/comments/$idKomentar").getJSONObject("data").getInt("total")
    }

    // ----- Bantuan -----

    private suspend fun simpanRating(workId: String, data: JSONObject) {
        if (data.has("rating")) workDao.updateRating(workId, data.getDouble("rating"))
    }

    private suspend fun <T> panggil(aksi: suspend () -> T): HasilSosial<T> = try {
        HasilSosial.Berhasil(aksi())
    } catch (e: ApiException) {
        HasilSosial.Gagal(
            pesan = if (e.sesiBerakhir) "Sesi berakhir. Silakan masuk lagi." else e.message,
            tidakTerhubung = e.tidakTerhubung
        )
    } catch (e: org.json.JSONException) {
        HasilSosial.Gagal("Balasan server tidak lengkap. Coba lagi.")
    }

    private fun JSONObject.keRingkasan(): RingkasanUlasan {
        val sebaran = optJSONObject("distribution")
        return RingkasanUlasan(
            rataRata = optDouble("average", 0.0),
            jumlah = optInt("count", 0),
            sebaran = List(5) { sebaran?.optInt((it + 1).toString(), 0) ?: 0 }
        )
    }

    private fun JSONObject.keUlasan() = Ulasan(
        id = getLong("id"),
        workId = getString("workId"),
        userId = getString("userId"),
        username = getString("username"),
        displayName = getString("displayName"),
        rating = getInt("rating"),
        isi = optString("body", ""),
        dibuat = getLong("createdAt"),
        diubah = getLong("updatedAt")
    )

    private fun JSONArray.keDaftarUlasan(): List<Ulasan> =
        List(length()) { getJSONObject(it).keUlasan() }

    private fun JSONObject.keKomentar() = Komentar(
        id = getLong("id"),
        workId = getString("workId"),
        chapterIndex = getInt("chapterIndex"),
        userId = getString("userId"),
        username = getString("username"),
        displayName = getString("displayName"),
        penulis = optBoolean("isWorkOwner", false),
        isi = getString("body"),
        dibuat = getLong("createdAt")
    )

    private fun JSONArray.keDaftarKomentar(): List<Komentar> =
        List(length()) { getJSONObject(it).keKomentar() }

    companion object {
        const val BATAS_HALAMAN_ULASAN = 8
        const val BATAS_HALAMAN_KOMENTAR = 20
    }
}
