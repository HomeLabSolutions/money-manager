package com.d9tilov.android.core.utils

import com.d9tilov.android.core.utils.CurrencyUtils.getSymbolByCode
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleCurrencyCode
import platform.Foundation.NSLocaleCurrencySymbol
import platform.Foundation.currentLocale

internal actual fun platformCurrencyFullName(code: String): String =
    NSLocale.currentLocale.displayNameForKey(NSLocaleCurrencyCode, code) ?: code

internal actual fun platformCurrencySign(code: String): String =
    NSLocale.currentLocale.displayNameForKey(NSLocaleCurrencySymbol, code) ?: code.getSymbolByCode()
