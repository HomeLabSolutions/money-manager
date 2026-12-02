package com.d9tilov.android.statistics.ui.model

import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY_CODE

sealed class StatisticsMenuCurrencyType(
    val currencyCode: String,
) {
    data object Default : StatisticsMenuCurrencyType(DEFAULT_CURRENCY_CODE)

    data class Current(
        val code: String,
    ) : StatisticsMenuCurrencyType(code)
}
