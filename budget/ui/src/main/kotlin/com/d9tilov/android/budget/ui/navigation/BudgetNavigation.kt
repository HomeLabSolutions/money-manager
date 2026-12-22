package com.d9tilov.android.budget.ui.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.d9tilov.android.budget.ui.BudgetAmountViewModel
import com.d9tilov.android.budget.ui.BudgetField
import com.d9tilov.android.budget.ui.BudgetRoute
import com.d9tilov.android.currency.domain.model.CurrencyArgs.CURRENCY_CODE_ARGS
import com.d9tilov.android.currency.domain.model.CurrencyArgs.CURRENCY_FIELD_ARGS
import dev.zacsweers.metrox.viewmodel.metroViewModel

const val BUDGET_NAVIGATION_ROUTE = "budget_route"

fun NavController.navigateToBudgetScreen(navOptions: NavOptions? = null) {
    this.navigate(BUDGET_NAVIGATION_ROUTE, navOptions)
}

fun NavGraphBuilder.budgetScreen(
    route: String,
    onChooseCurrency: (currencyCode: String, currencyField: String) -> Unit,
    clickBack: () -> Unit,
) {
    composable(route = route) { entry ->
        val viewModel: BudgetAmountViewModel = metroViewModel()
        val currencyCode = entry.savedStateHandle.get<String>(CURRENCY_CODE_ARGS)
        val currencyField = entry.savedStateHandle.get<String>(CURRENCY_FIELD_ARGS)
        if (currencyCode != null && currencyField != null) {
            viewModel.changeCurrency(BudgetField.valueOf(currencyField), currencyCode)
            entry.savedStateHandle.remove<String>(CURRENCY_CODE_ARGS)
            entry.savedStateHandle.remove<String>(CURRENCY_FIELD_ARGS)
        }
        BudgetRoute(
            viewModel = viewModel,
            onChooseCurrency = { field, code -> onChooseCurrency(code, field.name) },
            clickBack = clickBack,
        )
    }
}
