package com.d9tilov.android.currency.domain.model

import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.utils.currencySymbol
import kotlin.time.Clock

data class DomainCurrency(
    val code: String,
    val symbol: String,
    val value: Decimal,
    val isBase: Boolean = false,
    val lastUpdateTime: Long,
) {
    companion object {
        val EMPTY =
            DomainCurrency(
                code = DEFAULT_CURRENCY.code,
                symbol = currencySymbol(DEFAULT_CURRENCY.code),
                value = Decimal.ZERO,
                isBase = false,
                lastUpdateTime = Clock.System.now().toEpochMilliseconds(),
            )
    }
}
