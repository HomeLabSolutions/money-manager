package com.d9tilov.android.currency.domain.model

import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.utils.CurrencyUtils.getSymbolByCode
import kotlin.time.Clock

data class CurrencyRate(
    val code: String = DEFAULT_CURRENCY.code,
    val symbol: String,
    val value: Decimal,
    val lastUpdateTime: Long,
) {
    companion object {
        val EMPTY =
            CurrencyRate(
                code = DEFAULT_CURRENCY.code,
                symbol = DEFAULT_CURRENCY.code.getSymbolByCode(),
                value = Decimal.ZERO,
                lastUpdateTime = Clock.System.now().toEpochMilliseconds(),
            )
    }
}
