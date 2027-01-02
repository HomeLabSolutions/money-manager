package com.d9tilov.android.core.locale

import kotlin.test.Test
import kotlin.test.assertTrue

class LocaleProviderImplIosTest {
    @Test
    fun returnsNonBlankIosLocaleLanguageCode() {
        assertTrue(LocaleProviderImpl().languageCode.isNotBlank())
    }
}
