package com.d9tilov.android.designsystem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.input.KeyboardType
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.utils.CurrencyUtils.getSymbolByCode
import com.d9tilov.android.core.utils.MainPriceFieldParser

@Composable
fun CurrencyAmountField(
    amount: String,
    currency: Currency,
    onCurrencyClicked: (String) -> Unit,
    onSumChanged: (String) -> Unit,
    readOnly: Boolean = false,
    fontSizeScale: Float = 1f,
    content: @Composable () -> Unit = {},
) {
    Row(
        modifier =
            Modifier.padding(
                horizontal = dimensionResource(id = R.dimen.padding_large),
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier =
                Modifier
                    .alignByBaseline()
                    .clickable(
                        enabled = !readOnly,
                        onClick = { onCurrencyClicked(currency.code) },
                    ),
            text = currency.code.getSymbolByCode(),
            style = MaterialTheme.typography.displaySmall,
            fontSize = MaterialTheme.typography.displaySmall.fontSize * fontSizeScale,
            color = MaterialTheme.colorScheme.primary,
        )
        AutoSizeTextField(
            modifier = Modifier.alignByBaseline(),
            inputValue = amount,
            fontSize = textDimensionResource(R.dimen.amount_input_text_size) * fontSizeScale,
            inputValueChanged = { input ->
                if (MainPriceFieldParser.allowsAmountInput(input, currency.precision)) onSumChanged(input)
            },
            content = content,
            autoFocus = false,
            readOnly = readOnly,
            keyboardType = if (currency.precision == 0) KeyboardType.Number else KeyboardType.Decimal,
        )
    }
}
