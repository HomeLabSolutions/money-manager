package com.d9tilov.android.budget.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.d9tilov.android.designsystem.BottomActionButton
import com.d9tilov.android.designsystem.CurrencyAmountField
import com.d9tilov.android.designsystem.MmTopAppBar

@Composable
fun BudgetRoute(
    viewModel: BudgetAmountViewModel,
    onChooseCurrency: (BudgetField, String) -> Unit,
    clickBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BudgetScreen(
        onCurrencyClick = onChooseCurrency,
        uiState = uiState,
        onBudgetInputChanged = viewModel::changeBudgetAmount,
        onAmountToSaveInputChanged = viewModel::changeAmountToSave,
        onSave = { viewModel.saveBudgetAmount(clickBack) },
        onClickBack = clickBack,
    )
}

@Composable
fun BudgetScreen(
    uiState: BudgetUiState,
    onBudgetInputChanged: (String) -> Unit,
    onAmountToSaveInputChanged: (String) -> Unit,
    onCurrencyClick: (BudgetField, String) -> Unit,
    onSave: () -> Unit = {},
    onClickBack: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            MmTopAppBar(
                titleRes = R.string.budget_screen_title,
                onNavigationClick = onClickBack,
            )
        },
    ) { padding ->
        val typography = MaterialTheme.typography
        Column(modifier = Modifier.padding(top = padding.calculateTopPadding())) {
            Text(
                text = stringResource(R.string.budget_sum_title),
                modifier =
                    Modifier.padding(
                        start = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_large),
                        top = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_large),
                    ),
                style = typography.headlineLarge.copy(color = MaterialTheme.colorScheme.secondary),
            )
            CurrencyAmountField(
                amount = uiState.budgetSum,
                currency = uiState.budgetData.budgetCurrency,
                onCurrencyClicked = { onCurrencyClick(BudgetField.BUDGET, it) },
                onSumChanged = onBudgetInputChanged,
            )
            Text(
                text = stringResource(R.string.budget_amount_to_save_title),
                modifier =
                    Modifier.padding(
                        start = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_large),
                        top = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_large),
                    ),
                style = typography.headlineSmall.copy(color = MaterialTheme.colorScheme.secondary),
            )
            CurrencyAmountField(
                amount = uiState.savingSum,
                currency = uiState.budgetData.saveSum.currency,
                onCurrencyClicked = { onCurrencyClick(BudgetField.SAVINGS, it) },
                onSumChanged = onAmountToSaveInputChanged,
                fontSizeScale = typography.headlineSmall.fontSize.value / typography.headlineLarge.fontSize.value,
            )
            Spacer(modifier = Modifier.weight(1f))
            BottomActionButton(
                modifier =
                    Modifier
                        .navigationBarsPadding()
                        .imePadding(),
                onClick = onSave,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreviewBudget() {
    BudgetScreen(uiState = BudgetUiState(), onBudgetInputChanged = {
    }, onAmountToSaveInputChanged = {}, onCurrencyClick = {
        _,
        _,
        ->
    })
}
