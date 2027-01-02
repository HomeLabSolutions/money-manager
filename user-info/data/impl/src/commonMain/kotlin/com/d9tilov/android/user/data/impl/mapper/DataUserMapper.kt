package com.d9tilov.android.user.data.impl.mapper

import com.d9tilov.android.core.constants.DataConstants.DEFAULT_DATA_ID
import com.d9tilov.android.database.entity.UserDbModel
import com.d9tilov.android.user.domain.model.UserProfile

fun UserDbModel.toDataModel(): UserProfile =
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

internal fun mapAuthUserToDataModel(
    displayName: String?,
    photoUrl: String?,
): UserProfile {
    val nameParts = displayName?.split(" ") ?: listOf("", "")
    val parsedFirstName = nameParts.getOrElse(0) { "" }
    val parsedSecondName = nameParts.getOrElse(1) { "" }
    return UserProfile.EMPTY.copy(
        displayedName = displayName,
        firstName = parsedFirstName,
        lastName = parsedSecondName,
        photoUrl = photoUrl,
    )
}

internal fun defaultAuthUserProfile(): UserProfile =
    UserProfile.EMPTY.copy(
        uid = DEFAULT_DATA_ID.toString(),
        displayedName = DEFAULT_DISPLAY_NAME,
        firstName = DEFAULT_FIRST_NAME,
        lastName = DEFAULT_LAST_NAME,
    )

private const val DEFAULT_FIRST_NAME = "Name"
private const val DEFAULT_LAST_NAME = "Surname"
private const val DEFAULT_DISPLAY_NAME = "$DEFAULT_FIRST_NAME $DEFAULT_LAST_NAME"
