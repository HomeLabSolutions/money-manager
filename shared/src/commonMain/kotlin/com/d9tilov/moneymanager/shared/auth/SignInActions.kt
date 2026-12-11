package com.d9tilov.moneymanager.shared.auth

interface SignInActions {
    fun signInWithGoogle(completion: (String?) -> Unit)

    fun signInWithEmail(
        email: String,
        password: String,
        completion: (String?) -> Unit,
    )

    fun sendSmsCode(
        phoneNumber: String,
        completion: (String?) -> Unit,
    )

    fun verifySmsCode(
        code: String,
        completion: (String?) -> Unit,
    )
}
