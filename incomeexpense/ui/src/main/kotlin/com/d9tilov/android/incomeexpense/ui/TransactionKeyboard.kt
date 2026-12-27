package com.d9tilov.android.incomeexpense.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.d9tilov.android.core.utils.KeyPress
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.designsystem.R as DesignSystemR

private const val KEYBOARD_COLUMN_COUNT = 3
private const val KEY_GLOW_ALPHA_LIGHT = 0.30f
private const val KEY_GLOW_ALPHA_DARK = 0.38f
private const val KEY_GLOW_RADIUS_FACTOR = 0.62f
private const val KEY_GLOW_EDGE_FACTOR = 0.55f
private const val KEY_GLOW_RIM_ALPHA = 0.42f
private const val KEY_GLOW_RIM_RADIUS_FACTOR = 0.86f
private const val KEY_CONTENT_BLOOM_SCALE = 0.14f
private const val KEY_BLOOM_RELEASE_MS = 320

@Composable
fun KeyBoardLayout(
    modifier: Modifier,
    onKeyboardClicked: () -> Unit,
    onNumberClicked: (KeyPress) -> Unit,
) {
    val rowSpacing = dimensionResource(R.dimen.keyboard_grid_vertical_spacing)
    Box(
        modifier = modifier.padding(bottom = dimensionResource(DesignSystemR.dimen.padding_small)),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(DesignSystemR.dimen.padding_extra_large)),
            verticalArrangement = Arrangement.spacedBy(rowSpacing),
        ) {
            KeyPress.entries.chunked(KEYBOARD_COLUMN_COUNT).forEach { keys ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    keys.forEach { keyPress ->
                        AnimatedKeyboardButton(
                            keyPress = keyPress,
                            item = keyPress.value,
                            onNumberClicked = onNumberClicked,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        HideKeyboardButton(
            onClick = onKeyboardClicked,
            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = dimensionResource(DesignSystemR.dimen.padding_compact),
                        bottom = dimensionResource(DesignSystemR.dimen.padding_compact),
                    ),
        )
    }
}

@Composable
fun AnimatedKeyboardButton(
    keyPress: KeyPress,
    item: String,
    onNumberClicked: (KeyPress) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val bloom = rememberKeyBloom(isPressed)
    val isActionKey = keyPress == KeyPress.Del
    val glowColor = MaterialTheme.colorScheme.primary
    val restColor = MaterialTheme.colorScheme.onSurface
    val contentColor = lerp(restColor, glowColor, bloom)
    val isDark = MaterialTheme.colorScheme.surface.luminance() < DARK_LUMINANCE_THRESHOLD
    val glowAlpha = if (isDark) KEY_GLOW_ALPHA_DARK else KEY_GLOW_ALPHA_LIGHT

    Box(
        modifier =
            modifier
                .height(dimensionResource(R.dimen.keyboard_key_height))
                .keyBloomGlow(progress = { bloom }, color = glowColor, alpha = glowAlpha)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = { onNumberClicked(keyPress) },
                ),
        contentAlignment = Alignment.Center,
    ) {
        val contentScale = 1f + KEY_CONTENT_BLOOM_SCALE * bloom
        if (isActionKey) {
            Icon(
                modifier =
                    Modifier.graphicsLayer {
                        scaleX = contentScale
                        scaleY = contentScale
                    },
                imageVector = MoneyManagerIcons.BackSpace,
                contentDescription = "BackSpace",
                tint = lerp(MaterialTheme.colorScheme.onSurfaceVariant, glowColor, bloom),
            )
        } else {
            Text(
                modifier =
                    Modifier.graphicsLayer {
                        scaleX = contentScale
                        scaleY = contentScale
                    },
                text = item,
                style =
                    MaterialTheme.typography.headlineMedium.copy(
                        color = contentColor,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.Center,
                    ),
            )
        }
    }
}

@Composable
private fun HideKeyboardButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val bloom = rememberKeyBloom(isPressed)
    val glowColor = MaterialTheme.colorScheme.secondary

    Box(
        modifier =
            modifier
                .size(dimensionResource(R.dimen.keyboard_hide_button_size))
                .keyBloomGlow(progress = { bloom }, color = glowColor, alpha = KEY_GLOW_ALPHA_LIGHT)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier.size(dimensionResource(R.dimen.keyboard_hide_button_icon_size)),
            imageVector = MoneyManagerIcons.HideKeyboard,
            tint = glowColor,
            contentDescription = "HideKeyboard",
        )
    }
}

@Composable
private fun rememberKeyBloom(isPressed: Boolean): Float {
    val bloom = remember { Animatable(0f) }
    LaunchedEffect(isPressed) {
        if (isPressed) {
            bloom.animateTo(
                targetValue = 1f,
                animationSpec =
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
            )
        } else {
            bloom.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = KEY_BLOOM_RELEASE_MS),
            )
        }
    }
    return bloom.value
}

private fun Modifier.keyBloomGlow(
    progress: () -> Float,
    color: Color,
    alpha: Float,
): Modifier =
    drawBehind {
        val bloom = progress()
        if (bloom > 0f) {
            val radius = size.minDimension * KEY_GLOW_RADIUS_FACTOR * bloom
            drawCircle(
                brush =
                    Brush.radialGradient(
                        colors =
                            listOf(
                                color.copy(alpha = alpha * bloom),
                                color.copy(alpha = alpha * KEY_GLOW_EDGE_FACTOR * bloom),
                                Color.Transparent,
                            ),
                        center = center,
                        radius = radius.coerceAtLeast(1f),
                    ),
                radius = radius,
                center = center,
            )
            drawCircle(
                color = Color.White.copy(alpha = KEY_GLOW_RIM_ALPHA * bloom),
                radius = radius * KEY_GLOW_RIM_RADIUS_FACTOR,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
        }
    }
