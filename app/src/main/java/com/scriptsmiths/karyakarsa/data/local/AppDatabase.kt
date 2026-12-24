package com.scriptsmiths.karyakarsa.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Basis data lokal aplikasi.
 *
 * Seluruh data KaryaKarsa Clone hidup di sini sehingga aplikasi tetap berfungsi penuh
 * tanpa koneksi internet, dan koleksi serta transaksi pengguna bertahan setelah aplikasi ditutup.
 */
@Database(
    entities = [
        UserEntity::class,
        WorkEntity::class,
        ChapterEntity::class,
        BookmarkEntity::class,
        ReadProgressEntity::class,
        UnlockedChapterEntity::class,
        TransactionEntity::class
    ],
    // Versi 2 menambahkan tabel akun pengguna serta kolom pemilik karya.
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    abstract fun workDao(): WorkDao
    abstract fun libraryDao(): LibraryDao
    abstract fun kakoinDao(): KakoinDao

    companion object {
        private const val DATABASE_NAME = "karyakarsa.db"

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also { instance = it }
            }

        private fun build(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                // Skema MVP masih berkembang; untuk tugas ini cukup bangun ulang bila berubah.
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
