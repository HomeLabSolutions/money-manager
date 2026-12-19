package com.d9tilov.android.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.d9tilov.android.database.entity.UserDbModel
import com.d9tilov.android.database.entity.UserProfileRow
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT uid, firstName, lastName, photoUrl, fiscalDay, insightLanguage FROM users WHERE uid = :id")
    fun getById(id: String): Flow<UserProfileRow?>

    @Query("SELECT fiscalDay FROM Users WHERE uid = :id")
    suspend fun getFiscalDay(id: String): Int

    @Query("SELECT insightLanguage FROM users WHERE uid = :id")
    fun getInsightLanguage(id: String): Flow<String>

    @Query("UPDATE users SET insightLanguage = :language WHERE uid = :id")
    suspend fun updateInsightLanguage(
        id: String,
        language: String,
    )

    @Upsert
    suspend fun insert(user: UserDbModel)

    @Query("UPDATE users SET fiscalDay = :fiscalDay WHERE uid = :id")
    suspend fun updateFiscalDay(
        id: String,
        fiscalDay: Int,
    )

    @Query("DELETE FROM users WHERE uid=:uid")
    suspend fun deleteUser(uid: String)
}
