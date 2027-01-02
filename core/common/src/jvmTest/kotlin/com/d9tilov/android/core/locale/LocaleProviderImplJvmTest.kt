package com.d9tilov.android.core.locale

import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class LocaleProviderImplJvmTest {
    private val initialLocale = Locale.getDefault()
    private val provider = LocaleProviderImpl()

    @AfterTest
    fun tearDown() {
        Locale.setDefault(initialLocale)
    }

    @Test
    fun returnsDefaultJvmLocaleLanguageCode() {
        Locale.setDefault(Locale.ROOT)
        assertEquals("", provider.languageCode)

        Locale.setDefault(Locale.forLanguageTag("fil-PH"))
        assertEquals("fil", provider.languageCode)

        Locale.setDefault(Locale.forLanguageTag("ru-RU"))
        assertEquals("ru", provider.languageCode)
    }
}
