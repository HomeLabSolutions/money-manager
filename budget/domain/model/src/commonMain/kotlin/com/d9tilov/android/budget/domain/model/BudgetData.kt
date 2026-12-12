package com.d9tilov.android.budget.domain.model

import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.constants.DataConstants.DEFAULT_DATA_ID
import com.d9tilov.android.core.constants.DataConstants.NO_ID
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.core.utils.currentDateTime
import kotlinx.datetime.LocalDateTime

data class BudgetData(
    val id: Long,
    val clientId: String,
    val sum: Money,
    val saveSum: Money,
    val createdDate: LocalDateTime,
) {
    val currency: Currency get() = sum.currency

    init {
        require(sum.currency == saveSum.currency) { "Budget amounts must use the same currency" }
    }

    companion object {
        val EMPTY =
            BudgetData(
                id = DEFAULT_DATA_ID,
                clientId = NO_ID.toString(),
                sum = Money(0L, DEFAULT_CURRENCY),
                saveSum = Money(0L, DEFAULT_CURRENCY),
                createdDate = currentDateTime(),
            )
    }
}
