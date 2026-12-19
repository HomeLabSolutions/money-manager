package com.d9tilov.android.user.data.impl.mapper

import com.d9tilov.android.database.entity.UserDbModel
import com.d9tilov.android.database.entity.UserProfileRow
import com.d9tilov.android.user.domain.model.UserProfile

fun UserProfileRow.toDataModel(): UserProfile =
    UserProfile(
        uid = uid,
        displayedName = "$firstName $lastName",
        photoUrl = photoUrl,
        firstName = firstName,
        lastName = lastName,
        fiscalDay = fiscalDay,
        insightLanguage = insightLanguage,
    )

fun UserProfile.toDbModel(): UserDbModel =
    UserDbModel(
        uid = uid,
        firstName = firstName,
        lastName = lastName,
        photoUrl = photoUrl,
        fiscalDay = fiscalDay,
        insightLanguage = insightLanguage,
    )
