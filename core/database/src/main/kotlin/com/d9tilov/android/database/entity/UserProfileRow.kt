package com.d9tilov.android.database.entity

data class UserProfileRow(
    val uid: String,
    val firstName: String?,
    val lastName: String?,
    val photoUrl: String?,
    val fiscalDay: Int,
    val insightLanguage: String,
)
