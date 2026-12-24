package com.scriptsmiths.karyakarsa.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.scriptsmiths.karyakarsa.data.model.UserRole
import kotlinx.coroutines.flow.Flow

/**
 * Akses data akun pengguna.
 *
 * Dipakai oleh dua alur: pemeriksaan kredensial pada halaman masuk, dan pengelolaan
 * data pengguna (CRUD) pada halaman admin.
 */
@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Query("SELECT COUNT(*) FROM users WHERE role = :role")
    suspend fun countByRole(role: String): Int

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUser(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY role ASC, displayName ASC")
    fun observeUsers(): Flow<List<UserEntity>>

    /** Daftar pengguna untuk halaman admin, lengkap dengan jumlah karya yang ia unggah. */
    @Query(
        """
        SELECT users.*,
               (SELECT COUNT(*) FROM works WHERE works.ownerId = users.id) AS workCount
        FROM users
        WHERE (
            :query = ''
            OR username LIKE '%' || :query || '%'
            OR displayName LIKE '%' || :query || '%'
        )
        ORDER BY role ASC, displayName ASC
        """
    )
    fun observeUsersWithWorkCount(query: String): Flow<List<UserWithWorkCount>>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'USER'")
    fun observeUserCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    fun observeAdminCount(): Flow<Int>

    /** Melepas kepemilikan karya dari sebuah akun; karyanya tetap ada sebagai katalog aplikasi. */
    @Query("UPDATE works SET ownerId = NULL WHERE ownerId = :userId")
    suspend fun detachWorksFrom(userId: String)

    /**
     * Menghapus akun beserta melepas kepemilikan karyanya dalam satu transaksi,
     * supaya tidak pernah ada karya yang menunjuk ke akun yang sudah hilang.
     */
    @Transaction
    suspend fun deleteUserAndDetachWorks(user: UserEntity) {
        detachWorksFrom(user.id)
        deleteUser(user)
    }

    suspend fun countAdmins(): Int = countByRole(UserRole.ADMIN.name)
}
