package com.d9tilov.android.core.locale

import dev.zacsweers.metro.Inject

interface LocaleProvider {
    val languageCode: String
}

@Inject
class LocaleProviderImpl : LocaleProvider {
    override val languageCode: String
        get() = platformLanguageCode()
}

internal expect fun platformLanguageCode(): String
