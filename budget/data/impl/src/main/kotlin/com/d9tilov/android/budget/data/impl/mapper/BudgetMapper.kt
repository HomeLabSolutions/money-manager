package com.d9tilov.android.budget.data.impl.mapper

import com.d9tilov.android.budget.domain.model.BudgetData
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.database.entity.BudgetDbModel

fun BudgetDbModel.toDataModel(): BudgetData {
    val budgetCurrency = Currency.fromCode(currency)
    return BudgetData(
        id,
        clientId,
        Money(sum, budgetCurrency),
        Money(saveSum, Currency.fromCode(saveCurrency ?: currency)),
        createdDate,
    )
}

fun BudgetData.toDbModel(): BudgetDbModel =
    BudgetDbModel(
        id,
        clientId,
        currency.code,
        sum.value,
        saveSum.value,
        createdDate,
        saveSum.currency.code,
    )
