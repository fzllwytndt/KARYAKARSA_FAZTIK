package com.scriptsmiths.karyakarsa.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Akses riwayat transaksi Kakoin dan daftar bab premium yang sudah dibuka. */
@Dao
interface KakoinDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC, id DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun countTransactions(): Int

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnlocked(unlocked: UnlockedChapterEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM unlocked_chapters WHERE chapterKey = :chapterKey)")
    suspend fun isUnlocked(chapterKey: String): Boolean

    @Query("SELECT chapterKey FROM unlocked_chapters WHERE workId = :workId")
    fun observeUnlockedKeys(workId: String): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM unlocked_chapters")
    fun observeUnlockedCount(): Flow<Int>

    @Query("DELETE FROM unlocked_chapters")
    suspend fun clearUnlocked()
}
