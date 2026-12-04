package com.d9tilov.android.budget.domain.impl

import com.d9tilov.android.budget.domain.contract.BudgetInteractor
import com.d9tilov.android.budget.domain.contract.BudgetRepo
import com.d9tilov.android.budget.domain.model.BudgetData
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.currency.domain.contract.CurrencyInteractor
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull

@Inject
@SingleIn(AppScope::class)
class BudgetInteractorImpl(
    private val budgetRepo: BudgetRepo,
    private val currencyInteractor: CurrencyInteractor,
) : BudgetInteractor {
    override fun get() = budgetRepo.get().filterNotNull()

    override suspend fun createIfNeeded(uid: String) {
        val currencyCode = currencyInteractor.getMainCurrency().code
        budgetRepo.createIfNeeded(uid, currencyCode)
    }

    override suspend fun update(budgetData: BudgetData) = budgetRepo.update(budgetData)

    override suspend fun updateBudgetWithCurrency(currency: String) {
        val budget = budgetRepo.get().firstOrNull()
        budget?.let {
            val targetCurrency = Currency.fromCode(currency)
            val newAmount = currencyInteractor.toTargetCurrency(it.sum, currency)
            val newSavedAmount = currencyInteractor.toTargetCurrency(it.saveSum, currency)
            budgetRepo.update(
                it.copy(
                    sum = newAmount.toMoney(targetCurrency),
                    saveSum = newSavedAmount.toMoney(targetCurrency),
                ),
            )
        }
    }

    override suspend fun delete(budgetData: BudgetData) = budgetRepo.delete(budgetData)
}
