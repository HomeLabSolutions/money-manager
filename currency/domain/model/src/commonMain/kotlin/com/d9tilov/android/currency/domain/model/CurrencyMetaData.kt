package com.d9tilov.android.currency.domain.model

import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.constants.DataConstants
import com.d9tilov.android.core.utils.currencySymbol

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
                symbol = currencySymbol(DEFAULT_CURRENCY.code),
            )
    }
}
