package com.d9tilov.android.currency.domain.model

import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.constants.DataConstants
import com.d9tilov.android.core.utils.CurrencyUtils.getSymbolByCode

data class CurrencyMetaData(
    val clientId: String,
    val code: String,
    val symbol: String,
) {
    companion object {
        val EMPTY =
            CurrencyMetaData(
                clientId = DataConstants.NO_ID.toString(),
                code = DEFAULT_CURRENCY.code,
                symbol = DEFAULT_CURRENCY.code.getSymbolByCode(),
            )
    }
}
