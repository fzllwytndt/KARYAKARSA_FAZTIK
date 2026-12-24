package com.scriptsmiths.karyakarsa.data.repository

import androidx.room.withTransaction
import com.scriptsmiths.karyakarsa.data.local.AppDatabase
import com.scriptsmiths.karyakarsa.data.local.BookmarkEntity
import com.scriptsmiths.karyakarsa.data.local.ReadProgressEntity
import com.scriptsmiths.karyakarsa.data.local.TransactionEntity
import com.scriptsmiths.karyakarsa.data.local.UnlockedChapterEntity
import com.scriptsmiths.karyakarsa.data.model.TransactionType
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.data.prefs.UserPreferencesRepository
import com.scriptsmiths.karyakarsa.data.remote.ApiClient
import com.scriptsmiths.karyakarsa.data.remote.ApiException
import com.scriptsmiths.karyakarsa.data.seed.SeedCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

/** Keadaan sinkronisasi yang ditampilkan di kartu "Sinkronisasi" pada halaman Profil. */
data class StatusSinkron(
    /** False untuk admin atau saat belum masuk: tidak ada data pembaca yang disinkronkan. */
    val aktif: Boolean = false,
    val sedangProses: Boolean = false,
    /** True bila ada perubahan lokal yang belum sampai ke server. */
    val adaTertunda: Boolean = false,
    /** Waktu sinkron berhasil terakhir (epoch ms); 0 bila belum pernah. */
    val terakhir: Long = 0L,
    val pesanGalat: String? = null
)

/**
 * Menyinkronkan data pembaca — koleksi, progres baca, bab terbuka, saldo, dan riwayat Kakoin —
 * antara Room di perangkat dan tabel `user_state` di server, per akun.
 *
 * Aturan yang dipakai:
 *  - Data di perangkat selalu milik satu akun ([UserPreferencesRepository.pemilikData]).
 *    Saat keluar, data itu dikosongkan agar akun berikutnya tidak melihat milik akun sebelumnya.
 *  - Saat masuk: bila server sudah punya data akun itu, server menang (data perangkat diganti);
 *    bila belum, isi perangkat diunggah sebagai data awal.
 *  - Saat aplikasi dibuka kembali dengan akun yang sama: bila ada perubahan tertunda, unggah dulu;
 *    bila tidak, ambil versi server.
 *  - Setiap perubahan lokal ditandai "tertunda" seketika lalu diunggah ±1,5 detik kemudian.
 *    Bila server tak terjangkau, tanda itu bertahan di DataStore dan dicoba lagi tiap menit.
 *
 * Batasan: dua perangkat yang mengubah data bersamaan diselesaikan dengan "yang terakhir
 * mengunggah menang" pada tingkat seluruh data, bukan penggabungan per butir.
 */
class SinkronRepository(
    private val database: AppDatabase,
    private val api: ApiClient,
    private val preferences: UserPreferencesRepository,
    private val authRepository: AuthRepository,
    private val karyaRepository: KaryaRepository
) {

    private val libraryDao = database.libraryDao()
    private val kakoinDao = database.kakoinDao()
    private val workDao = database.workDao()

    private val kunci = Mutex()
    private val _status = MutableStateFlow(StatusSinkron())
    val status: StateFlow<StatusSinkron> = _status.asStateFlow()

    /** Isi data terakhir yang diketahui identik dengan server; dipakai agar tidak mengunggah ulang. */
    @Volatile
    private var jsonTersinkron: String? = null

    @Volatile
    private var idAktif: String? = null

    /** Mulai memantau sesi dan perubahan data. Dipanggil sekali dari Application. */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun mulai(scope: CoroutineScope) {
        authRepository.sebelumKeluar = { dorongSebelumKeluar() }
        scope.launch {
            authRepository.sessionUser
                .map { akun -> akun?.takeIf { it.isActive && it.role == UserRole.USER }?.id }
                .distinctUntilChanged()
                .collectLatest { id ->
                    if (id == null) sesiBerakhir() else sesiBerjalan(id)
                }
        }
    }

    // ----- Siklus sesi -----

    private suspend fun sesiBerjalan(id: String) {
        idAktif = id
        _status.value = StatusSinkron(
            aktif = true,
            adaTertunda = preferences.isSinkronKotor(),
            terakhir = preferences.sinkronTerakhirSekarang()
        )

        // 1. Penyelarasan awal; diulang tiap 30 detik bila server belum terjangkau.
        var awalSelesai = false
        while (!awalSelesai) {
            awalSelesai = coba { sinkronAwal(id) }
            if (!awalSelesai) delay(JEDA_ULANG_AWAL_MS)
        }

        // 2. Pantau perubahan lokal; unggah setelah jeda singkat, dan ulangi tiap menit bila tertunda.
        kotlinx.coroutines.coroutineScope {
            launch {
                aliranSnapshot().collectLatest { isi ->
                    if (isi == jsonTersinkron) return@collectLatest
                    preferences.setSinkronKotor(true)
                    _status.value = _status.value.copy(adaTertunda = true)
                    delay(JEDA_UNGGAH_MS)
                    coba { dorong() }
                }
            }
            launch {
                while (isActive) {
                    delay(JEDA_ULANG_TERTUNDA_MS)
                    if (preferences.isSinkronKotor()) coba { dorong() }
                }
            }
        }
    }

    /** Keluar atau sesi dicabut: data pembaca di perangkat dikosongkan dan dikembalikan ke awal. */
    private suspend fun sesiBerakhir() {
        idAktif = null
        kunci.withLock {
            if (preferences.pemilikData() != null) {
                kosongkanLokal()
                preferences.setPemilikData(null)
                preferences.setSinkronKotor(false)
            }
            jsonTersinkron = null
        }
        _status.value = StatusSinkron()
    }

    private suspend fun sinkronAwal(id: String) {
        if (!karyaRepository.syncCatalog()) {
            throw ApiException(0, "NETWORK", "Server tidak terjangkau")
        }
        val pemilik = preferences.pemilikData()
        if (pemilik == id) {
            if (preferences.isSinkronKotor()) dorong() else tarik()
            return
        }
        // Akun baru di perangkat ini.
        val dataServer = ambilDataServer()
        if (dataServer != null) {
            kunci.withLock {
                terapkan(dataServer)
                preferences.setPemilikData(id)
                preferences.setSinkronKotor(false)
                val sekarang = System.currentTimeMillis()
                preferences.setSinkronTerakhir(sekarang)
                jsonTersinkron = snapshotSaatIni()
                _status.value = _status.value.copy(
                    sedangProses = false,
                    adaTertunda = false,
                    terakhir = sekarang,
                    pesanGalat = null
                )
            }
        } else {
            // Server belum punya data akun ini: isi perangkat (data lama atau data awal) jadi data awal.
            preferences.setPemilikData(id)
            preferences.setSinkronKotor(true)
            dorong()
        }
    }

    // ----- Operasi dasar -----

    /** Menyinkronkan sekarang juga (tombol di Profil): unggah bila tertunda, selain itu ambil dari server. */
    suspend fun sinkronkanSekarang(): Boolean = coba {
        if (idAktif == null) return@coba
        if (preferences.isSinkronKotor()) dorong() else tarik()
    }

    private suspend fun dorongSebelumKeluar() {
        if (idAktif != null && preferences.isSinkronKotor()) {
            withTimeoutOrNull(WAKTU_TUNGGU_KELUAR_MS) { coba { dorong() } }
        }
    }

    private suspend fun dorong() {
        kunci.withLock {
            _status.value = _status.value.copy(sedangProses = true)
            val isi = snapshotSaatIni()
            val badan = JSONObject(isi)
            try {
                api.put("/api/me/state", badan)
                jsonTersinkron = isi
                val sekarang = System.currentTimeMillis()
                preferences.setSinkronKotor(false)
                preferences.setSinkronTerakhir(sekarang)
                _status.value = _status.value.copy(
                    sedangProses = false,
                    adaTertunda = false,
                    terakhir = sekarang,
                    pesanGalat = null
                )
            } catch (e: ApiException) {
                _status.value = _status.value.copy(
                    sedangProses = false,
                    pesanGalat = if (e.tidakTerhubung) "Server tidak terjangkau" else e.message
                )
                throw e
            }
        }
    }

    private suspend fun tarik() {
        val dataServer = ambilDataServer()
        kunci.withLock {
            if (dataServer != null && !preferences.isSinkronKotor()) {
                terapkan(dataServer)
                jsonTersinkron = snapshotSaatIni()
            }
            val sekarang = System.currentTimeMillis()
            preferences.setSinkronTerakhir(sekarang)
            _status.value = _status.value.copy(
                sedangProses = false,
                terakhir = sekarang,
                pesanGalat = null
            )
        }
    }

    private suspend fun ambilDataServer(): JSONObject? {
        _status.value = _status.value.copy(sedangProses = true)
        try {
            val data = api.get("/api/me/state").opt("data")
            return data as? JSONObject
        } catch (e: ApiException) {
            _status.value = _status.value.copy(
                sedangProses = false,
                pesanGalat = if (e.tidakTerhubung) "Server tidak terjangkau" else e.message
            )
            throw e
        }
    }

    /** Mengganti data lokal dengan isi dari server. Harus dipanggil dalam [kunci]. */
    private suspend fun terapkan(data: JSONObject) {
        val idKarya = workDao.allWorkIds().toSet()
        val tanda = data.optJSONArray("bookmarks") ?: JSONArray()
        val progres = data.optJSONArray("progress") ?: JSONArray()
        val terbuka = data.optJSONArray("unlocked") ?: JSONArray()
        val transaksi = data.optJSONArray("transactions") ?: JSONArray()

        database.withTransaction {
            libraryDao.clearBookmarks()
            libraryDao.clearProgress()
            kakoinDao.clearUnlocked()
            kakoinDao.clearTransactions()

            // Koleksi dan progres terikat ke karya lewat foreign key, jadi karya yang sudah
            // dihapus dari katalog dilewati.
            libraryDao.saveBookmarks(
                List(tanda.length()) { tanda.getJSONObject(it) }
                    .filter { it.getString("workId") in idKarya }
                    .map { BookmarkEntity(it.getString("workId"), it.getLong("savedAt")) }
            )
            libraryDao.saveProgressList(
                List(progres.length()) { progres.getJSONObject(it) }
                    .filter { it.getString("workId") in idKarya }
                    .map {
                        ReadProgressEntity(
                            workId = it.getString("workId"),
                            lastChapterIndex = it.getInt("lastChapterIndex"),
                            updatedAt = it.getLong("updatedAt")
                        )
                    }
            )
            kakoinDao.insertUnlockedList(
                List(terbuka.length()) { terbuka.getJSONObject(it) }.map {
                    val workId = it.getString("workId")
                    val nomor = it.getInt("chapterIndex")
                    UnlockedChapterEntity(
                        chapterKey = "$workId#$nomor",
                        workId = workId,
                        chapterIndex = nomor,
                        unlockedAt = it.getLong("unlockedAt")
                    )
                }
            )
            kakoinDao.insertTransactions(
                List(transaksi.length()) { transaksi.getJSONObject(it) }.map {
                    TransactionEntity(
                        type = TransactionType.fromName(it.getString("type")),
                        amount = it.getInt("amount"),
                        description = it.getString("description"),
                        createdAt = it.getLong("createdAt")
                    )
                }
            )
        }
        preferences.setBalance(data.optInt("balance", SeedCatalog.SALDO_AWAL))
    }

    /** Mengembalikan data pembaca di perangkat ke kondisi awal. Harus dipanggil dalam [kunci]. */
    private suspend fun kosongkanLokal() {
        database.withTransaction {
            libraryDao.clearBookmarks()
            libraryDao.clearProgress()
            kakoinDao.clearUnlocked()
            kakoinDao.clearTransactions()
            kakoinDao.insertTransactions(SeedCatalog.dummyTransactions(System.currentTimeMillis()))
        }
        preferences.setBalance(SeedCatalog.SALDO_AWAL)
    }

    // ----- Snapshot -----

    private fun aliranSnapshot(): Flow<String> = combine(
        libraryDao.observeAllBookmarks(),
        libraryDao.observeAllProgress(),
        kakoinDao.observeAllUnlocked(),
        kakoinDao.observeTransactions(),
        preferences.kakoinBalance
    ) { tanda, progres, terbuka, transaksi, saldo ->
        bangun(tanda, progres, terbuka, transaksi, saldo)
    }.distinctUntilChanged()

    private suspend fun snapshotSaatIni(): String = bangun(
        libraryDao.getAllBookmarks(),
        libraryDao.getAllProgress(),
        kakoinDao.getAllUnlocked(),
        kakoinDao.getAllTransactions(),
        preferences.currentBalance()
    )

    /** Susunan JSON dibuat deterministik (urutan tetap) supaya dua snapshot yang sama persis berteks sama. */
    private fun bangun(
        tanda: List<BookmarkEntity>,
        progres: List<ReadProgressEntity>,
        terbuka: List<UnlockedChapterEntity>,
        transaksi: List<TransactionEntity>,
        saldo: Int
    ): String {
        val larikTanda = JSONArray()
        tanda.sortedBy { it.workId }.forEach {
            larikTanda.put(JSONObject().put("workId", it.workId).put("savedAt", it.savedAt))
        }
        val larikProgres = JSONArray()
        progres.sortedBy { it.workId }.forEach {
            larikProgres.put(
                JSONObject()
                    .put("workId", it.workId)
                    .put("lastChapterIndex", it.lastChapterIndex)
                    .put("updatedAt", it.updatedAt)
            )
        }
        val larikTerbuka = JSONArray()
        terbuka.sortedWith(compareBy({ it.workId }, { it.chapterIndex })).forEach {
            larikTerbuka.put(
                JSONObject()
                    .put("workId", it.workId)
                    .put("chapterIndex", it.chapterIndex)
                    .put("unlockedAt", it.unlockedAt)
            )
        }
        val larikTransaksi = JSONArray()
        transaksi
            .sortedWith(compareByDescending<TransactionEntity> { it.createdAt }.thenByDescending { it.id })
            .take(MAKS_TRANSAKSI)
            .forEach {
                larikTransaksi.put(
                    JSONObject()
                        .put("type", it.type.name)
                        .put("amount", it.amount)
                        .put("description", it.description)
                        .put("createdAt", it.createdAt)
                )
            }
        return JSONObject()
            .put("balance", saldo)
            .put("bookmarks", larikTanda)
            .put("progress", larikProgres)
            .put("unlocked", larikTerbuka)
            .put("transactions", larikTransaksi)
            .toString()
    }

    /** Menjalankan satu langkah sinkronisasi; galat jaringan/server diubah jadi false, bukan crash. */
    private suspend fun coba(langkah: suspend () -> Unit): Boolean = try {
        langkah()
        true
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        if (_status.value.pesanGalat == null) {
            _status.value = _status.value.copy(sedangProses = false, pesanGalat = e.message)
        }
        false
    } catch (e: org.json.JSONException) {
        _status.value = _status.value.copy(sedangProses = false, pesanGalat = "Data dari server tidak lengkap")
        false
    }

    private companion object {
        const val JEDA_UNGGAH_MS = 1_500L
        const val JEDA_ULANG_AWAL_MS = 30_000L
        const val JEDA_ULANG_TERTUNDA_MS = 60_000L
        const val WAKTU_TUNGGU_KELUAR_MS = 6_000L
        const val MAKS_TRANSAKSI = 300
    }
}
