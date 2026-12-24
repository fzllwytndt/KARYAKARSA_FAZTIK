package com.scriptsmiths.karyakarsa.data.repository

import com.scriptsmiths.karyakarsa.data.local.ChapterEntity
import com.scriptsmiths.karyakarsa.data.local.KakoinDao
import com.scriptsmiths.karyakarsa.data.local.TransactionEntity
import com.scriptsmiths.karyakarsa.data.local.UnlockedChapterEntity
import com.scriptsmiths.karyakarsa.data.model.TransactionType
import com.scriptsmiths.karyakarsa.data.seed.SeedCatalog
import kotlinx.coroutines.flow.Flow

/** Paket pembelian Kakoin pada simulasi. */
data class KakoinPackage(
    val id: String,
    val name: String,
    val amount: Int,
    val priceLabel: String,
    val bonus: Int = 0,
    val isBestValue: Boolean = false
) {
    val totalAmount: Int get() = amount + bonus
}

/** Hasil satu transaksi simulasi. */
sealed interface TransactionResult {
    data class Success(val message: String, val newBalance: Int) : TransactionResult
    data class InsufficientFunds(val needed: Int, val balance: Int) : TransactionResult
    data object AlreadyUnlocked : TransactionResult
}

/**
 * Penyimpan saldo Kakoin. Dipisahkan menjadi antarmuka agar logika transaksi dapat diuji
 * di JVM tanpa DataStore; implementasi sebenarnya adalah [UserPreferencesRepository].
 */
interface PenyimpanSaldo {
    val kakoinBalance: Flow<Int>
    suspend fun currentBalance(): Int
    suspend fun changeBalance(delta: Int)
    suspend fun setBalance(value: Int)
}

/**
 * Logika simulasi Kakoin: saldo, pembelian paket, dan pembukaan bab premium.
 *
 * Catatan penting: seluruh transaksi di sini adalah SIMULASI. Tidak ada pembayaran
 * sungguhan, tidak ada koneksi ke penyedia pembayaran, dan tidak ada data finansial nyata.
 */
class KakoinRepository(
    private val kakoinDao: KakoinDao,
    private val preferences: PenyimpanSaldo
) {

    val balance: Flow<Int> = preferences.kakoinBalance

    val transactions: Flow<List<TransactionEntity>> = kakoinDao.observeTransactions()

    val unlockedCount: Flow<Int> = kakoinDao.observeUnlockedCount()

    fun unlockedKeys(workId: String): Flow<List<String>> = kakoinDao.observeUnlockedKeys(workId)

    suspend fun isUnlocked(chapterKey: String): Boolean = kakoinDao.isUnlocked(chapterKey)

    /** Membeli paket Kakoin (simulasi). Saldo bertambah dan transaksi dicatat. */
    suspend fun buyPackage(paket: KakoinPackage, now: Long): TransactionResult {
        preferences.changeBalance(paket.totalAmount)
        kakoinDao.insertTransaction(
            TransactionEntity(
                type = TransactionType.TOPUP,
                amount = paket.totalAmount,
                description = "Pembelian paket ${paket.name} (simulasi)",
                createdAt = now
            )
        )
        return TransactionResult.Success(
            message = "Berhasil menambah ${paket.totalAmount} Kakoin",
            newBalance = preferences.currentBalance()
        )
    }

    /**
     * Membuka satu bab premium memakai Kakoin.
     *
     * Urutan pemeriksaan: bab sudah terbuka → saldo cukup → potong saldo, catat transaksi,
     * dan tandai bab terbuka secara permanen.
     */
    suspend fun unlockChapter(
        chapter: ChapterEntity,
        workTitle: String,
        now: Long
    ): TransactionResult {
        if (kakoinDao.isUnlocked(chapter.chapterKey)) return TransactionResult.AlreadyUnlocked

        val saldo = preferences.currentBalance()
        if (saldo < chapter.priceKakoin) {
            return TransactionResult.InsufficientFunds(needed = chapter.priceKakoin, balance = saldo)
        }

        preferences.changeBalance(-chapter.priceKakoin)
        kakoinDao.insertUnlocked(
            UnlockedChapterEntity(
                chapterKey = chapter.chapterKey,
                workId = chapter.workId,
                chapterIndex = chapter.chapterIndex,
                unlockedAt = now
            )
        )
        kakoinDao.insertTransaction(
            TransactionEntity(
                type = TransactionType.SPEND,
                amount = -chapter.priceKakoin,
                description = "Buka bab premium: $workTitle — Bab ${chapter.chapterIndex}",
                createdAt = now
            )
        )
        return TransactionResult.Success(
            message = "Bab ${chapter.chapterIndex} terbuka",
            newBalance = preferences.currentBalance()
        )
    }

    /** Mengembalikan simulasi ke kondisi awal: saldo awal, riwayat dummy, tanpa bab terbuka. */
    suspend fun resetSimulation(now: Long) {
        kakoinDao.clearUnlocked()
        kakoinDao.clearTransactions()
        kakoinDao.insertTransactions(SeedCatalog.dummyTransactions(now))
        preferences.setBalance(SeedCatalog.SALDO_AWAL)
    }

    companion object {
        /** Daftar paket pada halaman Kakoin. Harga hanya label — tidak ada transaksi nyata. */
        val PACKAGES = listOf(
            KakoinPackage(
                id = "p1",
                name = "Coba Dulu",
                amount = 20,
                priceLabel = "Rp 5.000"
            ),
            KakoinPackage(
                id = "p2",
                name = "Hemat",
                amount = 50,
                priceLabel = "Rp 12.000",
                bonus = 5
            ),
            KakoinPackage(
                id = "p3",
                name = "Pembaca Rutin",
                amount = 100,
                priceLabel = "Rp 22.000",
                bonus = 15,
                isBestValue = true
            ),
            KakoinPackage(
                id = "p4",
                name = "Pendukung Kreator",
                amount = 250,
                priceLabel = "Rp 50.000",
                bonus = 50
            )
        )
    }
}
