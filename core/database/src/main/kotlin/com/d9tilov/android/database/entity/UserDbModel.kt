package com.d9tilov.android.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserDbModel(
    @PrimaryKey
    @ColumnInfo(name = "uid")
    val uid: String,
    @ColumnInfo(name = "firstName") val firstName: String?,
    @ColumnInfo(name = "lastName") val lastName: String?,
    @ColumnInfo(name = "photoUrl") val photoUrl: String?,
    @ColumnInfo(name = "showPrepopulate") val showPrepopulate: Boolean = false,
    @ColumnInfo(name = "fiscalDay") val fiscalDay: Int,
    @ColumnInfo(name = "insightLanguage") val insightLanguage: String,
)
