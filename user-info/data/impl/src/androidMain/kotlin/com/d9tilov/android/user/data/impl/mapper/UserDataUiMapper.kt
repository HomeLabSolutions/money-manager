package com.d9tilov.android.user.data.impl.mapper

import com.d9tilov.android.user.domain.model.UserProfile
import com.google.firebase.auth.FirebaseUser

fun FirebaseUser?.toDataModel(): UserProfile =
    this?.let { mapAuthUserToDataModel(displayName = displayName, photoUrl = photoUrl.toString()) }
        ?: defaultAuthUserProfile()
