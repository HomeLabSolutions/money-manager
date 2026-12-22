package com.d9tilov.android.budget.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.d9tilov.android.analytics.domain.AnalyticsSender
import com.d9tilov.android.analytics.model.AnalyticsEvent
import com.d9tilov.android.analytics.model.AnalyticsParams
import com.d9tilov.android.budget.domain.contract.BudgetInteractor
import com.d9tilov.android.budget.domain.model.BudgetData
import com.d9tilov.android.core.constants.CurrencyConstants.ZERO
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.core.utils.MainPriceFieldParser
import com.d9tilov.android.core.utils.moneyOrNull
import com.d9tilov.android.core.utils.toAmountString
import com.d9tilov.android.core.utils.toDecimalOrNull
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BudgetUiState(
    val budgetSum: String = ZERO,
    val savingSum: String = ZERO,
    val budgetData: BudgetData = BudgetData.EMPTY,
)

enum class BudgetField { BUDGET, SAVINGS }

@ViewModelKey
@ContributesIntoMap(AppScope::class, binding<ViewModel>())
@Inject
class BudgetAmountViewModel(
    analyticsSender: AnalyticsSender,
    private val budgetInteractor: BudgetInteractor,
) : ViewModel() {
    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState = _uiState.asStateFlow()

    init {
        analyticsSender.send(
            AnalyticsEvent.Internal.Screen,
            mapOf(AnalyticsParams.Screen.Name to "budget"),
        )
        viewModelScope.launch {
            budgetInteractor.get().collect { budget ->
                _uiState.update {
                    it.copy(
                        budgetSum = budget.sum.toAmountString(),
                        savingSum = budget.saveSum.toAmountString(),
                        budgetData = budget,
                    )
                }
            }
        }
    }

    fun changeBudgetAmount(amount: String) =
        _uiState.update { state ->
            state.copy(
                budgetSum = amount,
                budgetData = state.budgetData.copy(sum = amount.toMoney(state.budgetData.sum.currency)),
            )
        }

    fun changeAmountToSave(amount: String) =
        _uiState.update { state ->
            state.copy(
                savingSum = amount,
                budgetData = state.budgetData.copy(saveSum = amount.toMoney(state.budgetData.saveSum.currency)),
            )
        }

    internal fun changeCurrency(
        field: BudgetField,
        code: String,
    ) {
        val currency = Currency.fromCodeOrNull(code) ?: return
        _uiState.update { state ->
            when (field) {
                BudgetField.BUDGET -> {
                    val amount = state.budgetSum.forCurrency(currency)
                    state.copy(
                        budgetSum = amount,
                        budgetData = state.budgetData.copy(sum = amount.toMoney(currency)),
                    )
                }

                BudgetField.SAVINGS -> {
                    val amount = state.savingSum.forCurrency(currency)
                    state.copy(
                        savingSum = amount,
                        budgetData = state.budgetData.copy(saveSum = amount.toMoney(currency)),
                    )
                }
            }
        }
    }

    fun saveBudgetAmount(onSaved: () -> Unit = {}) =
        viewModelScope.launch {
            val budget = _uiState.value.budgetData
            if (budget == BudgetData.EMPTY) return@launch
            budgetInteractor.update(budget)
            onSaved()
        }

    private fun String.toMoney(currency: Currency): Money = moneyOrNull(currency) ?: Money(0L, currency)

    private fun String.forCurrency(currency: Currency): String =
        if (MainPriceFieldParser.allowsAmountInput(this, currency.precision)) {
            this
        } else {
            replace(',', '.').toDecimalOrNull().toAmountString(currency.code)
        }
}
