package com.scriptsmiths.karyakarsa.data.local

import androidx.room.TypeConverter
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.TransactionType
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.data.model.WorkType

/** Mengubah enum aplikasi menjadi teks agar dapat disimpan di SQLite dan sebaliknya. */
class Converters {

    @TypeConverter
    fun workTypeToString(value: WorkType): String = value.name

    @TypeConverter
    fun stringToWorkType(value: String): WorkType = WorkType.valueOf(value)

    @TypeConverter
    fun genreToString(value: Genre): String = value.name

    @TypeConverter
    fun stringToGenre(value: String): Genre = Genre.valueOf(value)

    @TypeConverter
    fun userRoleToString(value: UserRole): String = value.name

    @TypeConverter
    fun stringToUserRole(value: String): UserRole = UserRole.valueOf(value)

    @TypeConverter
    fun transactionTypeToString(value: TransactionType): String = value.name

    @TypeConverter
    fun stringToTransactionType(value: String): TransactionType = TransactionType.valueOf(value)
}
