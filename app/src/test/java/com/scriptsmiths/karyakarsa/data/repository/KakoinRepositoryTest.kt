package com.scriptsmiths.karyakarsa.data.repository

import com.scriptsmiths.karyakarsa.data.local.ChapterEntity
import com.scriptsmiths.karyakarsa.data.local.KakoinDao
import com.scriptsmiths.karyakarsa.data.local.TransactionEntity
import com.scriptsmiths.karyakarsa.data.local.UnlockedChapterEntity
import com.scriptsmiths.karyakarsa.data.model.TransactionType
import com.scriptsmiths.karyakarsa.data.seed.SeedCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Saldo palsu di memori; meniru perilaku DataStore (saldo tidak pernah di bawah nol). */
private class SaldoPalsu(awal: Int) : PenyimpanSaldo {
    private val nilai = MutableStateFlow(awal)
    override val kakoinBalance: Flow<Int> = nilai.map { it.coerceAtLeast(0) }
    override suspend fun currentBalance(): Int = nilai.value.coerceAtLeast(0)
    override suspend fun changeBalance(delta: Int) {
        nilai.value = (nilai.value + delta).coerceAtLeast(0)
    }
    override suspend fun setBalance(value: Int) {
        nilai.value = value.coerceAtLeast(0)
    }
}

/** DAO Kakoin palsu di memori. Hanya fungsi yang dipakai KakoinRepository yang berisi. */
private class KakoinDaoPalsu : KakoinDao {
    val transaksi = mutableListOf<TransactionEntity>()
    val terbuka = mutableMapOf<String, UnlockedChapterEntity>()

    override suspend fun insertTransaction(transaction: TransactionEntity) {
        transaksi += transaction
    }
    override suspend fun insertTransactions(transactions: List<TransactionEntity>) {
        transaksi += transactions
    }
    override fun observeTransactions(): Flow<List<TransactionEntity>> =
        MutableStateFlow(transaksi.toList())
    override suspend fun countTransactions(): Int = transaksi.size
    override suspend fun clearTransactions() = transaksi.clear()
    override suspend fun insertUnlocked(unlocked: UnlockedChapterEntity) {
        terbuka[unlocked.chapterKey] = unlocked
    }
    override suspend fun isUnlocked(chapterKey: String): Boolean = chapterKey in terbuka
    override fun observeUnlockedKeys(workId: String): Flow<List<String>> =
        MutableStateFlow(terbuka.values.filter { it.workId == workId }.map { it.chapterKey })
    override fun observeUnlockedCount(): Flow<Int> = MutableStateFlow(terbuka.size)
    override suspend fun clearUnlocked() = terbuka.clear()
    override fun observeAllUnlocked(): Flow<List<UnlockedChapterEntity>> =
        MutableStateFlow(terbuka.values.toList())
    override suspend fun getAllUnlocked(): List<UnlockedChapterEntity> = terbuka.values.toList()
    override suspend fun insertUnlockedList(unlocked: List<UnlockedChapterEntity>) {
        unlocked.forEach { terbuka[it.chapterKey] = it }
    }
    override suspend fun getAllTransactions(): List<TransactionEntity> = transaksi.toList()
    override suspend fun clearUnlockedOfWork(workId: String) {
        terbuka.values.removeAll { it.workId == workId }
    }
    override suspend fun clearUnlockedFrom(workId: String, fromIndex: Int) {
        terbuka.values.removeAll { it.workId == workId && it.chapterIndex >= fromIndex }
    }
}

/** Logika Kakoin: pembelian paket, pembukaan bab premium, dan perlindungan saldo. */
class KakoinRepositoryTest {

    private lateinit var dao: KakoinDaoPalsu
    private lateinit var saldo: SaldoPalsu
    private lateinit var repo: KakoinRepository

    private val babPremium = ChapterEntity(
        workId = "k-uji",
        chapterIndex = 4,
        title = "Bab Premium",
        body = "isi",
        isPremium = true,
        priceKakoin = 20
    )

    @Before
    fun siapkan() {
        dao = KakoinDaoPalsu()
        saldo = SaldoPalsu(100)
        repo = KakoinRepository(dao, saldo)
    }

    // ----- Pembelian paket -----

    @Test
    fun beliPaket_saldoBertambahSebesarTotalTermasukBonus() = runBlocking {
        val paket = KakoinRepository.PACKAGES.first { it.id == "p3" } // 100 + bonus 15
        val hasil = repo.buyPackage(paket, now = 1L) as TransactionResult.Success

        assertEquals(215, hasil.newBalance)
        assertEquals(215, saldo.currentBalance())
    }

    @Test
    fun beliPaket_dicatatSebagaiTopupBernilaiPositif() = runBlocking {
        val paket = KakoinRepository.PACKAGES.first { it.id == "p1" }
        repo.buyPackage(paket, now = 7L)

        val catatan = dao.transaksi.single()
        assertEquals(TransactionType.TOPUP, catatan.type)
        assertEquals(20, catatan.amount)
        assertEquals(7L, catatan.createdAt)
        assertTrue(catatan.description.contains("simulasi"))
    }

    @Test
    fun paket_totalAmountSelaluAmountDitambahBonus() {
        KakoinRepository.PACKAGES.forEach { assertEquals(it.amount + it.bonus, it.totalAmount) }
    }

    @Test
    fun paket_hanyaSatuYangDitandaiTerbaik() {
        assertEquals(1, KakoinRepository.PACKAGES.count { it.isBestValue })
    }

    // ----- Membuka bab premium -----

    @Test
    fun bukaBab_saldoCukup_saldoDipotongDanBabTerbuka() = runBlocking {
        val hasil = repo.unlockChapter(babPremium, "Judul Uji", now = 5L)

        assertTrue(hasil is TransactionResult.Success)
        assertEquals(80, (hasil as TransactionResult.Success).newBalance)
        assertEquals(80, saldo.currentBalance())
        assertTrue(repo.isUnlocked(babPremium.chapterKey))
    }

    @Test
    fun bukaBab_dicatatSebagaiPengeluaranBernilaiNegatif() = runBlocking {
        repo.unlockChapter(babPremium, "Judul Uji", now = 5L)

        val catatan = dao.transaksi.single()
        assertEquals(TransactionType.SPEND, catatan.type)
        assertEquals(-20, catatan.amount)
        assertTrue(catatan.description.contains("Judul Uji"))
        assertTrue(catatan.description.contains("Bab 4"))
    }

    @Test
    fun bukaBab_samaDuaKali_tidakDipungutLagi() = runBlocking {
        repo.unlockChapter(babPremium, "Judul Uji", now = 5L)
        val kedua = repo.unlockChapter(babPremium, "Judul Uji", now = 6L)

        assertEquals(TransactionResult.AlreadyUnlocked, kedua)
        assertEquals(80, saldo.currentBalance())
        assertEquals(1, dao.transaksi.size)
    }

    @Test
    fun bukaBab_saldoTidakCukup_ditolakTanpaMengubahApaPun() = runBlocking {
        saldo.setBalance(19)
        val hasil = repo.unlockChapter(babPremium, "Judul Uji", now = 5L)

        assertEquals(
            TransactionResult.InsufficientFunds(needed = 20, balance = 19),
            hasil
        )
        assertEquals(19, saldo.currentBalance())
        assertFalse(repo.isUnlocked(babPremium.chapterKey))
        assertTrue(dao.transaksi.isEmpty())
    }

    @Test
    fun bukaBab_saldoPasHargaBab_berhasilDanSaldoNol() = runBlocking {
        saldo.setBalance(20)
        val hasil = repo.unlockChapter(babPremium, "Judul Uji", now = 5L)

        assertEquals(0, (hasil as TransactionResult.Success).newBalance)
    }

    @Test
    fun bukaBab_babBerbedaPadaKaryaSama_dihitungTerpisah() = runBlocking {
        repo.unlockChapter(babPremium, "Judul Uji", now = 5L)
        val babLain = babPremium.copy(chapterIndex = 5)
        val hasil = repo.unlockChapter(babLain, "Judul Uji", now = 6L)

        assertEquals(60, (hasil as TransactionResult.Success).newBalance)
        assertEquals(2, dao.terbuka.size)
    }

    // ----- Reset simulasi -----

    @Test
    fun resetSimulasi_mengembalikanSaldoAwalDanMenghapusBabTerbuka() = runBlocking {
        repo.unlockChapter(babPremium, "Judul Uji", now = 5L)
        repo.resetSimulation(now = 9L)

        assertEquals(SeedCatalog.SALDO_AWAL, saldo.currentBalance())
        assertTrue(dao.terbuka.isEmpty())
        assertEquals(SeedCatalog.dummyTransactions(9L).size, dao.transaksi.size)
    }
}
