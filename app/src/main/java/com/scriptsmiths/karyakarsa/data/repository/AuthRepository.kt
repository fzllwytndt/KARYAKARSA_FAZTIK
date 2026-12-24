package com.scriptsmiths.karyakarsa.data.repository

import com.scriptsmiths.karyakarsa.data.local.UserDao
import com.scriptsmiths.karyakarsa.data.local.UserEntity
import com.scriptsmiths.karyakarsa.data.local.UserWithWorkCount
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.data.remote.ApiClient
import com.scriptsmiths.karyakarsa.data.remote.ApiException
import com.scriptsmiths.karyakarsa.data.prefs.UserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import org.json.JSONObject

/** Hasil percobaan masuk pada halaman login. */
sealed interface LoginResult {
    data class Success(val user: UserEntity) : LoginResult

    /** Nama akun tidak terdaftar. */
    data object NotFound : LoginResult

    /** Kata sandi salah. */
    data object WrongPassword : LoginResult

    /** Akun ada, tetapi perannya bukan peran yang dipilih di halaman masuk. */
    data class WrongRole(val actual: UserRole) : LoginResult

    /** Akun dinonaktifkan oleh admin. */
    data object Inactive : LoginResult

    /** Server tidak terjangkau atau membalas galat yang tidak dikenal. */
    data class Failure(val message: String) : LoginResult
}

/** Hasil operasi pengelolaan akun: pendaftaran, penambahan, penyuntingan, dan penghapusan. */
sealed interface AccountResult {
    data class Success(val user: UserEntity, val message: String) : AccountResult
    data class Failure(val message: String) : AccountResult
}

/** Hasil ganti atau atur ulang kata sandi. */
sealed interface HasilSandi {
    data object Berhasil : HasilSandi
    data class Gagal(val pesan: String) : HasilSandi
}

/**
 * Hasil permintaan kode atur ulang kata sandi.
 *
 * [kodeDemo] hanya terisi saat server berjalan dalam mode simulasi: aplikasi ini tidak punya
 * email/WhatsApp pengguna, sehingga kode ditampilkan di layar sebagai pengganti pesan yang
 * seharusnya dikirim. Di produksi nilainya selalu null.
 */
sealed interface HasilMintaKode {
    data class Berhasil(val kodeDemo: String?, val berlakuDetik: Int) : HasilMintaKode
    data class Gagal(val pesan: String) : HasilMintaKode
}

/**
 * Aturan penulisan data akun.
 *
 * Diletakkan di lapisan data agar halaman masuk, halaman daftar, dan halaman admin
 * memakai aturan yang sama persis — tidak ada validasi yang berbeda di satu tempat saja.
 */
object ValidasiAkun {
    const val MIN_USERNAME = 4
    const val MAX_USERNAME = 16
    const val MIN_SANDI = 6
    const val MIN_NAMA = 3

    private val POLA_USERNAME = Regex("^[a-z0-9._]+$")

    /** Mengembalikan pesan kesalahan, atau null bila nama akun sudah benar. */
    fun periksaUsername(nilai: String): String? {
        val bersih = nilai.trim().lowercase()
        return when {
            bersih.isEmpty() -> "Nama akun belum diisi"
            bersih.length < MIN_USERNAME -> "Nama akun minimal $MIN_USERNAME karakter"
            bersih.length > MAX_USERNAME -> "Nama akun maksimal $MAX_USERNAME karakter"
            !POLA_USERNAME.matches(bersih) ->
                "Nama akun hanya boleh huruf kecil, angka, titik, dan garis bawah"
            else -> null
        }
    }

    fun periksaSandi(nilai: String): String? = when {
        nilai.isEmpty() -> "Kata sandi belum diisi"
        nilai.length < MIN_SANDI -> "Kata sandi minimal $MIN_SANDI karakter"
        nilai.contains(' ') -> "Kata sandi tidak boleh memakai spasi"
        else -> null
    }

    fun periksaNama(nilai: String): String? = when {
        nilai.trim().isEmpty() -> "Nama tampilan belum diisi"
        nilai.trim().length < MIN_NAMA -> "Nama tampilan minimal $MIN_NAMA karakter"
        else -> null
    }
}

/**
 * Sumber kebenaran tunggal untuk akun dan sesi masuk.
 *
 * Akun disimpan di database MySQL pada server (lewat [ApiClient]); sandi di sana berupa hash
 * bcrypt dan tidak pernah dikirim balik ke aplikasi. Di perangkat hanya tersimpan:
 *  - token sesi + id akun aktif di DataStore, dan
 *  - salinan data akun (tanpa sandi) di Room, supaya jumlah karya per pemilik tetap bisa
 *    dihitung dan aliran data tampilan tidak berubah.
 * Bila admin menghapus atau menonaktifkan sebuah akun, token-nya ditolak server dan sesinya
 * berakhir pada pengecekan berikutnya ([validasiSesi]).
 */
class AuthRepository(
    private val userDao: UserDao,
    private val preferences: UserPreferencesRepository,
    private val api: ApiClient
) {

    /** Akun yang sedang masuk; null berarti aplikasi harus menampilkan halaman masuk. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val sessionUser: Flow<UserEntity?> = preferences.activeUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else userDao.observeUser(id)
    }

    val users: Flow<List<UserEntity>> = userDao.observeUsers()

    val readerCount: Flow<Int> = userDao.observeUserCount()

    val adminCount: Flow<Int> = userDao.observeAdminCount()

    fun usersWithWorkCount(query: String): Flow<List<UserWithWorkCount>> =
        userDao.observeUsersWithWorkCount(query.trim())

    suspend fun user(userId: String): UserEntity? = userDao.getUser(userId)

    // ----- Masuk, daftar, keluar -----

    /**
     * Memeriksa kredensial beserta peran yang dipilih pengguna ke server.
     *
     * Peran sengaja diperiksa: akun pembaca yang mencoba masuk lewat pilihan Admin ditolak
     * dengan pesan yang jelas, bukan diberi hak akses admin.
     */
    suspend fun login(username: String, password: String, role: UserRole): LoginResult {
        val badan = JSONObject()
            .put("username", username.trim().lowercase())
            .put("password", password)
            .put("role", role.name)
        return try {
            val data = api.post("/api/auth/login", badan, withAuth = false).getJSONObject("data")
            val akun = data.getJSONObject("user").keAkun()
            userDao.insertUsers(listOf(akun))
            preferences.setSession(akun.id, akun.displayName, data.getString("token"))
            LoginResult.Success(akun)
        } catch (e: ApiException) {
            when (e.code) {
                "NOT_FOUND" -> LoginResult.NotFound
                "WRONG_PASSWORD" -> LoginResult.WrongPassword
                "INACTIVE" -> LoginResult.Inactive
                "WRONG_ROLE" -> LoginResult.WrongRole(
                    UserRole.entries.firstOrNull { it.name == e.body?.optString("actualRole") }
                        ?: UserRole.USER
                )
                else -> LoginResult.Failure(e.message)
            }
        }
    }

    /** Pendaftaran akun pembaca baru dari halaman masuk. Akun admin hanya dibuat oleh admin. */
    suspend fun register(
        username: String,
        password: String,
        displayName: String,
        now: Long
    ): AccountResult {
        val namaAkun = username.trim().lowercase()
        periksaMasukan(namaAkun, password, displayName)?.let { return AccountResult.Failure(it) }
        val badan = JSONObject()
            .put("username", namaAkun)
            .put("password", password)
            .put("displayName", displayName.trim())
        return try {
            val data = api.post("/api/auth/register", badan, withAuth = false).getJSONObject("data")
            val akun = data.getJSONObject("user").keAkun()
            userDao.insertUsers(listOf(akun))
            preferences.setSession(akun.id, akun.displayName, data.getString("token"))
            AccountResult.Success(akun, "Akun $namaAkun dibuat")
        } catch (e: ApiException) {
            AccountResult.Failure(e.message)
        }
    }

    /**
     * Dipasang oleh [com.scriptsmiths.karyakarsa.di.AppContainer]: dijalankan sebelum sesi
     * diakhiri agar perubahan koleksi/saldo yang belum terkirim sempat diunggah dulu.
     */
    var sebelumKeluar: suspend () -> Unit = {}

    suspend fun logout() {
        // Unggah dulu data yang belum tersinkron — setelah token dicabut, tidak bisa lagi.
        runCatching { sebelumKeluar() }
        // Token dicabut di server; bila server tidak terjangkau, sesi lokal tetap diakhiri.
        runCatching { api.post("/api/auth/logout") }
        preferences.clearActiveUser()
    }

    // ----- Kata sandi -----

    /** Mengganti kata sandi akun yang sedang masuk. Sesi di perangkat lain otomatis berakhir. */
    suspend fun gantiSandi(lama: String, baru: String): HasilSandi {
        if (lama.isEmpty()) return HasilSandi.Gagal("Kata sandi lama belum diisi")
        ValidasiAkun.periksaSandi(baru)?.let { return HasilSandi.Gagal(it) }
        if (lama == baru) return HasilSandi.Gagal("Kata sandi baru tidak boleh sama dengan yang lama")
        val badan = JSONObject().put("oldPassword", lama).put("newPassword", baru)
        return try {
            api.post("/api/auth/change-password", badan)
            HasilSandi.Berhasil
        } catch (e: ApiException) {
            if (e.sesiBerakhir) preferences.clearActiveUser()
            HasilSandi.Gagal(if (e.code == "WRONG_PASSWORD") "Kata sandi lama salah" else e.message)
        }
    }

    /** Langkah 1 lupa kata sandi: meminta kode pemulihan untuk nama akun tertentu. */
    suspend fun mintaKodeReset(username: String): HasilMintaKode {
        val nama = username.trim().lowercase()
        if (nama.isEmpty()) return HasilMintaKode.Gagal("Nama akun belum diisi")
        return try {
            val data = api.post(
                "/api/auth/forgot-password",
                JSONObject().put("username", nama),
                withAuth = false
            ).getJSONObject("data")
            HasilMintaKode.Berhasil(
                kodeDemo = if (data.isNull("demoCode")) null else data.optString("demoCode"),
                berlakuDetik = data.optInt("expiresInSeconds", 600)
            )
        } catch (e: ApiException) {
            HasilMintaKode.Gagal(e.message)
        }
    }

    /** Langkah 2 lupa kata sandi: memasukkan kode dan menetapkan kata sandi baru. */
    suspend fun aturUlangSandi(username: String, kode: String, baru: String): HasilSandi {
        val nama = username.trim().lowercase()
        if (kode.trim().length != 6) return HasilSandi.Gagal("Kode terdiri dari 6 angka")
        ValidasiAkun.periksaSandi(baru)?.let { return HasilSandi.Gagal(it) }
        val badan = JSONObject()
            .put("username", nama)
            .put("code", kode.trim())
            .put("newPassword", baru)
        return try {
            api.post("/api/auth/reset-password", badan, withAuth = false)
            HasilSandi.Berhasil
        } catch (e: ApiException) {
            HasilSandi.Gagal(e.message)
        }
    }

    /**
     * Memastikan sesi tersimpan masih berlaku di server. Dipanggil saat aplikasi dibuka.
     *
     * Token ditolak (akun dihapus, dinonaktifkan, atau kedaluwarsa) → sesi lokal diakhiri.
     * Server tidak terjangkau → sesi dibiarkan, supaya aplikasi tetap bisa dibuka.
     */
    suspend fun validasiSesi() {
        val id = preferences.activeUserId.first() ?: return
        if (preferences.token() == null) {
            // Sesi lama dari versi sebelum ada server: wajib masuk ulang.
            preferences.clearActiveUser()
            return
        }
        try {
            val akun = api.get("/api/auth/me").getJSONObject("data").keAkun()
            if (akun.id == id) userDao.insertUsers(listOf(akun))
        } catch (e: ApiException) {
            if (e.sesiBerakhir) preferences.clearActiveUser()
        }
    }

    // ----- Pengelolaan akun oleh admin -----

    /**
     * Menyelaraskan salinan akun di Room dengan database server (dipanggil halaman admin).
     * Akun yang sudah tidak ada di server dihapus dari salinan beserta kepemilikan karyanya.
     */
    suspend fun refreshUsers(): Boolean {
        return try {
            val larik = api.get("/api/users").getJSONArray("data")
            val daftar = List(larik.length()) { larik.getJSONObject(it).keAkun() }
            userDao.insertUsers(daftar)
            val idServer = daftar.map { it.id }.toSet()
            userDao.observeUsers().first()
                .filter { it.id !in idServer }
                .forEach { userDao.deleteUserAndDetachWorks(it) }
            true
        } catch (e: ApiException) {
            if (e.sesiBerakhir) preferences.clearActiveUser()
            false
        }
    }

    suspend fun createUser(
        username: String,
        password: String,
        displayName: String,
        role: UserRole,
        now: Long
    ): AccountResult {
        val namaAkun = username.trim().lowercase()
        periksaMasukan(namaAkun, password, displayName)?.let { return AccountResult.Failure(it) }
        val badan = JSONObject()
            .put("username", namaAkun)
            .put("password", password)
            .put("displayName", displayName.trim())
            .put("role", role.name)
        return kelolaAkun {
            val akun = api.post("/api/users", badan).getJSONObject("data").keAkun()
            userDao.insertUsers(listOf(akun))
            AccountResult.Success(akun, "Akun ${akun.username} dibuat")
        }
    }

    /**
     * Menyunting akun.
     *
     * [password] kosong berarti kata sandi lama dipertahankan — admin tidak perlu
     * mengetahui kata sandi seseorang hanya untuk mengubah namanya.
     */
    suspend fun updateUser(
        asal: UserEntity,
        username: String,
        password: String,
        displayName: String,
        role: UserRole,
        isActive: Boolean
    ): AccountResult {
        val namaAkun = username.trim().lowercase()
        ValidasiAkun.periksaUsername(namaAkun)?.let { return AccountResult.Failure(it) }
        ValidasiAkun.periksaNama(displayName)?.let { return AccountResult.Failure(it) }
        if (password.isNotEmpty()) {
            ValidasiAkun.periksaSandi(password)?.let { return AccountResult.Failure(it) }
        }

        val badan = JSONObject()
            .put("username", namaAkun)
            .put("password", password)
            .put("displayName", displayName.trim())
            .put("role", role.name)
            .put("isActive", isActive)
        return kelolaAkun {
            val baru = api.put("/api/users/${asal.id}", badan).getJSONObject("data").keAkun()
            userDao.insertUsers(listOf(baru))
            // Sapaan di beranda dibaca dari preferensi, jadi ikut disegarkan bila akun yang
            // disunting adalah akun yang sedang masuk.
            if (baru.displayName != asal.displayName &&
                preferences.activeUserId.first() == baru.id
            ) {
                preferences.setActiveUser(baru.id, baru.displayName)
            }
            AccountResult.Success(baru, "Akun ${baru.username} diperbarui")
        }
    }

    /**
     * Menghapus akun.
     *
     * Akun yang sedang masuk dan akun admin terakhir tidak boleh dihapus (diputuskan server).
     * Karya milik akun yang dihapus tidak ikut hilang — kepemilikannya dilepas agar katalog
     * tetap utuh.
     */
    suspend fun deleteUser(target: UserEntity, currentUserId: String?): AccountResult {
        if (target.id == currentUserId) {
            return AccountResult.Failure("Akun yang sedang dipakai tidak dapat dihapus")
        }
        return kelolaAkun {
            api.delete("/api/users/${target.id}")
            userDao.deleteUserAndDetachWorks(target)
            AccountResult.Success(target, "Akun ${target.username} dihapus")
        }
    }

    /** Mengubah nama tampilan akun yang sedang masuk (dipakai halaman Profil). */
    suspend fun updateDisplayName(userId: String, displayName: String): AccountResult {
        ValidasiAkun.periksaNama(displayName)?.let { return AccountResult.Failure(it) }
        return kelolaAkun {
            val baru = api.put(
                "/api/auth/me",
                JSONObject().put("displayName", displayName.trim())
            ).getJSONObject("data").keAkun()
            userDao.insertUsers(listOf(baru))
            preferences.setActiveUser(baru.id, baru.displayName)
            AccountResult.Success(baru, "Nama tampilan diperbarui")
        }
    }

    // ----- Bantuan -----

    private fun periksaMasukan(username: String, password: String, displayName: String): String? =
        ValidasiAkun.periksaUsername(username)
            ?: ValidasiAkun.periksaSandi(password)
            ?: ValidasiAkun.periksaNama(displayName)

    /** Menjalankan operasi ke server dan mengubah galat jaringan/server menjadi pesan untuk layar. */
    private suspend fun kelolaAkun(aksi: suspend () -> AccountResult): AccountResult = try {
        aksi()
    } catch (e: ApiException) {
        if (e.sesiBerakhir) {
            preferences.clearActiveUser()
            AccountResult.Failure("Sesi berakhir. Silakan masuk lagi.")
        } else {
            AccountResult.Failure(e.message)
        }
    }

    /** Mengubah JSON akun dari server menjadi entity Room. Sandi tidak pernah disimpan di perangkat. */
    private fun JSONObject.keAkun(): UserEntity = UserEntity(
        id = getString("id"),
        username = getString("username"),
        password = "",
        displayName = getString("displayName"),
        role = UserRole.entries.firstOrNull { it.name == getString("role") } ?: UserRole.USER,
        isActive = getBoolean("isActive"),
        createdAt = getLong("createdAt")
    )
}
