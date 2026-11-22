package com.d9tilov.android.designsystem

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.ParagraphIntrinsics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.TextUnit
import com.d9tilov.android.core.utils.MainPriceFieldParser

private const val TEXT_SCALE_REDUCTION_INTERVAL = 0.8f

@Composable
fun AutoSizeTextField(
    inputValue: String,
    inputValueChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = textDimensionResource(R.dimen.amount_input_text_size),
    fontColor: Color = MaterialTheme.colorScheme.primary,
    autoFocus: Boolean = true,
    readOnly: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Number,
    content: @Composable () -> Unit,
) {
    var amount by remember { mutableStateOf(TextFieldValue()) }
    amount = amount.copy(text = inputValue, selection = TextRange(inputValue.length))
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        var shrunkFontSize = fontSize
        val calculateIntrinsics = @ReadOnlyComposable @Composable {
            ParagraphIntrinsics(
                text = inputValue,
                style = TextStyle(fontSize = shrunkFontSize),
                annotations = emptyList(),
                density = LocalDensity.current,
                fontFamilyResolver = createFontFamilyResolver(LocalContext.current),
            )
        }

        var intrinsics = calculateIntrinsics()
        with(LocalDensity.current) {
            // Account for the horizontal content padding of the text field.
            val textFieldDefaultHorizontalPadding =
                dimensionResource(
                    R.dimen.padding_medium,
                ).toPx()
            val maxInputWidth = maxWidth.toPx() - 2 * textFieldDefaultHorizontalPadding

            while (intrinsics.maxIntrinsicWidth > maxInputWidth) {
                shrunkFontSize *= TEXT_SCALE_REDUCTION_INTERVAL
                intrinsics = calculateIntrinsics()
            }
        }
        val focusRequester = remember { FocusRequester() }
        OutlinedTextField(
            readOnly = readOnly,
            value = amount,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .width(IntrinsicSize.Min)
                    .focusProperties { canFocus = !readOnly }
                    .focusRequester(focusRequester)
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(id = R.dimen.padding_extra_small),
                        vertical = dimensionResource(id = R.dimen.padding_medium),
                    ),
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = keyboardType),
            maxLines = 1,
            textStyle = TextStyle.Default.copy(fontSize = shrunkFontSize, color = fontColor),
            singleLine = true,
            onValueChange = { text ->
                val newText = text.text.replace(',', '.')
                val hasMultipleDots = newText.count { it == '.' } > 1
                if (newText.length <= MainPriceFieldParser.MAX_PRICE_LENGTH && !hasMultipleDots) {
                    inputValueChanged(newText)
                }
            },
            supportingText = content,
        )
        if (autoFocus && !readOnly) {
            LaunchedEffect(Unit) { focusRequester.requestFocus() }
        }
    }
}
