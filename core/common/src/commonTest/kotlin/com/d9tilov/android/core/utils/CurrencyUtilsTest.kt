package com.d9tilov.android.core.utils

import com.d9tilov.android.core.utils.CurrencyUtils.getSymbolByCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CurrencyUtilsTest {
    @Test
    fun symbolLookupReturnsMappedSignOrFallsBackToCode() {
        assertEquals("$", "USD".getSymbolByCode())
        assertEquals("€", "EUR".getSymbolByCode())
        assertEquals("₽", "RUB".getSymbolByCode())
        assertEquals("CLF", "CLF".getSymbolByCode())
    }

    @Test
    fun currencyIconBuildsFlagEmojiFromCountryPrefix() {
        assertEquals("\uD83C\uDDFA\uD83C\uDDF8", CurrencyUtils.getCurrencyIcon("USD"))
        assertEquals("\uD83C\uDDEA\uD83C\uDDFA", CurrencyUtils.getCurrencyIcon("EUR"))
        assertEquals("\uD83C\uDDFF\uD83C\uDDFC", CurrencyUtils.getCurrencyIcon("ZWL"))
    }

    @Test
    fun localizedCurrencyNameAndSignReturnNonBlankValues() {
        assertTrue(CurrencyUtils.getCurrencyFullName("USD").isNotBlank())
        assertTrue(CurrencyUtils.getCurrencySignBy("USD").isNotBlank())
    }
}
