package com.d9tilov.android.core.utils

import java.util.Currency
import java.util.Locale

internal actual fun platformCurrencyFullName(code: String): String = Currency.getInstance(code).displayName

internal actual fun platformCurrencySign(code: String): String =
    Currency.getInstance(code).getSymbol(Locale.getDefault())
