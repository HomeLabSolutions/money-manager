package com.d9tilov.android.core.locale

import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleLanguageCode
import platform.Foundation.componentsFromLocaleIdentifier
import platform.Foundation.currentLocale
import platform.Foundation.languageCode
import platform.Foundation.preferredLanguages

internal actual fun platformLanguageCode(): String {
    val preferredLocaleId = NSLocale.preferredLanguages.firstOrNull() as? String
    val preferredLanguage =
        preferredLocaleId?.let { localeId ->
            NSLocale.componentsFromLocaleIdentifier(localeId)[NSLocaleLanguageCode] as? String
        }
    return preferredLanguage ?: NSLocale.currentLocale.languageCode
}
