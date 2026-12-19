package com.d9tilov.android.budget.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.d9tilov.android.analytics.domain.AnalyticsSender
import com.d9tilov.android.analytics.model.AnalyticsEvent
import com.d9tilov.android.analytics.model.AnalyticsParams
import com.d9tilov.android.budget.domain.contract.BudgetInteractor
import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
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
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BudgetAmountInput(
    val amount: String = "",
    val currency: Currency = DEFAULT_CURRENCY,
) {
    val outOfRange: Boolean
        get() {
            val value = amount.toDecimalOrNull() ?: return false
            return value !in Money(Long.MIN_VALUE, currency).toDecimal()..Money(Long.MAX_VALUE, currency).toDecimal()
        }

    constructor(money: Money) : this(money.toAmountString(), money.currency)

    fun toMoney(): Money = amount.moneyOrNull(currency) ?: Money(0L, currency)
}

data class BudgetUiState(
    val budget: BudgetAmountInput = BudgetAmountInput(),
    val savings: BudgetAmountInput = BudgetAmountInput(),
    val isLoaded: Boolean = false,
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
            val budget = budgetInteractor.get().firstOrNull() ?: return@launch
            _uiState.value =
                BudgetUiState(BudgetAmountInput(budget.sum), BudgetAmountInput(budget.saveSum), isLoaded = true)
        }
    }

    fun changeBudgetAmount(amount: String) {
        _uiState.update { it.copy(budget = it.budget.withAmount(amount)) }
    }

    fun changeAmountToSave(amount: String) {
        _uiState.update { it.copy(savings = it.savings.withAmount(amount)) }
    }

    fun changeCurrency(
        field: BudgetField,
        code: String,
    ) {
        val currency = Currency.fromCode(code)
        _uiState.update { state ->
            when (field) {
                BudgetField.BUDGET -> state.copy(budget = state.budget.withCurrency(currency))
                BudgetField.SAVINGS -> state.copy(savings = state.savings.withCurrency(currency))
            }
        }
    }

    fun saveBudgetAmount(onSaved: () -> Unit = {}) =
        viewModelScope.launch {
            val state = _uiState.value
            if (!state.isLoaded) return@launch
            if (state.budget.outOfRange || state.savings.outOfRange) return@launch
            val budget = budgetInteractor.get().firstOrNull() ?: return@launch
            budgetInteractor.update(
                budget.copy(
                    sum = state.budget.toMoney(),
                    saveSum = state.savings.toMoney(),
                ),
            )
            onSaved()
        }

    private fun BudgetAmountInput.withAmount(input: String): BudgetAmountInput =
        if (MainPriceFieldParser.allowsAmountInput(input, currency.precision)) copy(amount = input) else this

    private fun BudgetAmountInput.withCurrency(selected: Currency): BudgetAmountInput {
        val value =
            if (MainPriceFieldParser.allowsAmountInput(amount, selected.precision)) {
                amount
            } else {
                amount.toDecimalOrNull()?.toAmountString(selected.code).orEmpty()
            }
        return BudgetAmountInput(value, selected)
    }
}
