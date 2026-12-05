package com.d9tilov.android.budget.data.impl

import com.d9tilov.android.budget.data.contract.BudgetSource
import com.d9tilov.android.budget.domain.contract.BudgetRepo
import com.d9tilov.android.budget.domain.model.BudgetData
import dev.zacsweers.metro.Inject

@Inject
class BudgetDataRepo(
    private val budgetSource: BudgetSource,
) : BudgetRepo {
    override fun get() = budgetSource.get()

    override suspend fun createIfNeeded(
        uid: String,
        currencyCode: String,
    ) = budgetSource.createIfNeeded(uid, currencyCode)

    override suspend fun update(budgetData: BudgetData) = budgetSource.update(budgetData)

    override suspend fun delete(budgetData: BudgetData) = budgetSource.delete(budgetData)
}
