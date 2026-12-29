package com.d9tilov.android.incomeexpense.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.d9tilov.android.core.utils.CurrencyUtils.getSymbolByCode
import com.d9tilov.android.core.utils.MainPriceFieldParser.MAX_PRICE_LENGTH
import com.d9tilov.android.designsystem.component.MmNavigationDefaults
import com.d9tilov.android.incomeexpense.ui.vm.MainPrice
import com.d9tilov.android.designsystem.R as DesignSystemR

private const val PRICE_PRESSED_SCALE = 0.985f
private const val DIGIT_ENTER_SCALE = 0.62f
private const val DIGIT_EXIT_SCALE = 0.65f
private const val DIGIT_EXIT_DURATION_MS = 150
private const val DIGIT_SLIDE_DIVISOR = 3
private const val DIGIT_SLIDE_MULTIPLIER = 2

@Composable
fun MainPriceInput(
    price: MainPrice,
    modifier: Modifier,
    onCurrencyClicked: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) PRICE_PRESSED_SCALE else 1f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "price_press_scale",
    )
    val shadowElevation = dimensionResource(DesignSystemR.dimen.navigation_bar_shadow_elevation)
    val borderWidth = dimensionResource(DesignSystemR.dimen.border_width_thin)
    val borderBrush = MmNavigationDefaults.navigationGlassBorderBrush()

    Box(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                    this.shadowElevation = shadowElevation.toPx()
                    shape = CircleShape
                    clip = true
                }.clip(CircleShape)
                .priceGlassBackground()
                .border(
                    border = BorderStroke(width = borderWidth, brush = borderBrush),
                    shape = CircleShape,
                ).clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onCurrencyClicked,
                ),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedPriceCurrencyRow(
            symbol = price.currencyCode.getSymbolByCode(),
            value = price.value,
            modifier =
                Modifier.padding(
                    horizontal = dimensionResource(DesignSystemR.dimen.padding_expanded),
                    vertical = dimensionResource(DesignSystemR.dimen.padding_small),
                ),
        )
    }
}

@Composable
private fun AnimatedPriceCurrencyRow(
    symbol: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center,
    ) {
        AnimatedContent(
            targetState = symbol,
            transitionSpec = {
                (
                    fadeIn(animationSpec = tween(DIGIT_EXIT_DURATION_MS)) +
                        scaleIn(initialScale = DIGIT_ENTER_SCALE)
                ).togetherWith(
                    fadeOut(animationSpec = tween(DIGIT_EXIT_DURATION_MS)) +
                        scaleOut(targetScale = DIGIT_EXIT_SCALE),
                )
            },
            label = "currency_symbol_animation",
        ) { currentSymbol ->
            Text(
                modifier =
                    Modifier.padding(
                        bottom = dimensionResource(DesignSystemR.dimen.padding_tiny),
                        end = dimensionResource(DesignSystemR.dimen.padding_extra_small),
                    ),
                text = currentSymbol,
                color = primaryColor,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 1,
            )
        }
        Row(verticalAlignment = Alignment.Bottom) {
            for (slotIndex in 0 until MAX_PRICE_LENGTH) {
                AnimatedPriceDigitSlot(
                    char = value.getOrNull(slotIndex),
                    color = primaryColor,
                )
            }
        }
    }
}

@Composable
private fun AnimatedPriceDigitSlot(
    char: Char?,
    color: Color,
) {
    var lastChar by remember { mutableStateOf(char ?: '0') }
    if (char != null) {
        lastChar = char
    }
    AnimatedVisibility(
        visible = char != null,
        enter =
            expandHorizontally(
                expandFrom = Alignment.Start,
                animationSpec =
                    spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
            ) +
                slideInVertically(
                    initialOffsetY = { fullHeight ->
                        fullHeight * DIGIT_SLIDE_MULTIPLIER / DIGIT_SLIDE_DIVISOR
                    },
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                ) +
                scaleIn(
                    initialScale = DIGIT_ENTER_SCALE,
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                ) +
                fadeIn(animationSpec = tween(durationMillis = DIGIT_EXIT_DURATION_MS)),
        exit =
            shrinkHorizontally(
                shrinkTowards = Alignment.Start,
                animationSpec = tween(durationMillis = DIGIT_EXIT_DURATION_MS),
            ) +
                slideOutVertically(
                    targetOffsetY = { fullHeight -> fullHeight / 2 },
                    animationSpec = tween(durationMillis = DIGIT_EXIT_DURATION_MS),
                ) +
                scaleOut(
                    targetScale = DIGIT_EXIT_SCALE,
                    animationSpec = tween(durationMillis = DIGIT_EXIT_DURATION_MS),
                ) +
                fadeOut(animationSpec = tween(durationMillis = DIGIT_EXIT_DURATION_MS)),
    ) {
        AnimatedSlotCharacter(
            displayedChar = lastChar,
            color = color,
        )
    }
}

@Composable
private fun AnimatedSlotCharacter(
    displayedChar: Char,
    color: Color,
) {
    AnimatedContent(
        targetState = displayedChar,
        transitionSpec = {
            val isResetToZero = targetState == '0' && initialState != '0'
            val enterOffset: (Int) -> Int = { height ->
                if (isResetToZero) {
                    -height * DIGIT_SLIDE_MULTIPLIER / DIGIT_SLIDE_DIVISOR
                } else {
                    height * DIGIT_SLIDE_MULTIPLIER / DIGIT_SLIDE_DIVISOR
                }
            }
            val exitOffset: (Int) -> Int = { height ->
                if (isResetToZero) {
                    height * DIGIT_SLIDE_MULTIPLIER / DIGIT_SLIDE_DIVISOR
                } else {
                    -height * DIGIT_SLIDE_MULTIPLIER / DIGIT_SLIDE_DIVISOR
                }
            }
            (
                slideInVertically(
                    initialOffsetY = enterOffset,
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                ) +
                    scaleIn(
                        initialScale = DIGIT_ENTER_SCALE,
                        animationSpec =
                            spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMedium,
                            ),
                    ) +
                    fadeIn(animationSpec = tween(durationMillis = DIGIT_EXIT_DURATION_MS))
            ).togetherWith(
                slideOutVertically(
                    targetOffsetY = exitOffset,
                    animationSpec = tween(durationMillis = DIGIT_EXIT_DURATION_MS),
                ) + fadeOut(animationSpec = tween(durationMillis = DIGIT_EXIT_DURATION_MS)),
            )
        },
        label = "price_digit_char_roll",
    ) { targetChar ->
        Text(
            text = targetChar.toString(),
            color = color,
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
        )
    }
}
