package com.d9tilov.android.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.d9tilov.android.database.entity.UserDbModel
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM Users WHERE uid = :id")
    fun getById(id: String): Flow<UserDbModel?>

    @Query("SELECT fiscalDay FROM Users WHERE uid = :id")
    suspend fun getFiscalDay(id: String): Int

    @Query("SELECT insightLanguage FROM users WHERE uid = :id")
    fun getInsightLanguage(id: String): Flow<String>

    @Query("UPDATE users SET insightLanguage = :language WHERE uid = :id")
    suspend fun updateInsightLanguage(
        id: String,
        language: String,
    )

    @Query("SELECT showPrepopulate FROM Users WHERE uid = :id")
    suspend fun showPrepopulate(id: String): Boolean

    @Upsert
    suspend fun insert(user: UserDbModel)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfMissing(user: UserDbModel)

    @Update
    suspend fun update(user: UserDbModel)

    @Query("DELETE FROM users WHERE uid=:uid")
    suspend fun deleteUser(uid: String)
}
