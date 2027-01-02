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
        Money(saveSum, Currency.fromCode(saveCurrency)),
        createdDate,
    )
}

fun BudgetData.toDbModel(): BudgetDbModel =
    BudgetDbModel(
        id = id,
        clientId = clientId,
        currency = budgetCurrency.code,
        sum = sum.value,
        saveSum = saveSum.value,
        saveCurrency = saveSum.currency.code,
        createdDate = createdDate,
    )
