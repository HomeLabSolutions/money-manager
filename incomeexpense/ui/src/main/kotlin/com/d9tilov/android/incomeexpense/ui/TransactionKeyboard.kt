package com.d9tilov.android.incomeexpense.ui

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.d9tilov.android.core.utils.CurrencyUtils.getSymbolByCode
import com.d9tilov.android.core.utils.KeyPress
import com.d9tilov.android.core.utils.MainPriceFieldParser.MAX_PRICE_LENGTH
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.designsystem.component.MmNavigationDefaults
import com.d9tilov.android.incomeexpense.ui.vm.MainPrice
import com.d9tilov.android.designsystem.R as DesignSystemR

private const val KEYBOARD_COLUMN_COUNT = 3
private const val DARK_LUMINANCE_THRESHOLD = 0.5f
private const val PRICE_DISPERSION = 0.16f
private const val PRICE_SPECULAR_LIGHT = 0.55f
private const val PRICE_SPECULAR_DARK = 0.30f
private const val PRICE_DOME_SHEEN_LIGHT = 0.22f
private const val PRICE_DOME_SHEEN_DARK = 0.08f
private const val PRICE_AURA_MIX_LIGHT = 0.65f
private const val PRICE_AURA_MIX_DARK = 0.48f
private const val PRICE_PRESSED_SCALE = 0.985f
private const val DIGIT_ENTER_SCALE = 0.62f
private const val DIGIT_EXIT_SCALE = 0.65f
private const val DIGIT_EXIT_DURATION_MS = 150
private const val DIGIT_SLIDE_DIVISOR = 3
private const val DIGIT_SLIDE_MULTIPLIER = 2
private const val KEY_GLOW_ALPHA_LIGHT = 0.30f
private const val KEY_GLOW_ALPHA_DARK = 0.38f
private const val KEY_GLOW_RADIUS_FACTOR = 0.62f
private const val KEY_GLOW_EDGE_FACTOR = 0.55f
private const val KEY_GLOW_RIM_ALPHA = 0.42f
private const val KEY_GLOW_RIM_RADIUS_FACTOR = 0.86f
private const val KEY_CONTENT_BLOOM_SCALE = 0.14f
private const val KEY_BLOOM_RELEASE_MS = 320

private const val PRICE_LIQUID_GLASS_AGSL = """
    uniform float2 uSize;
    uniform float uRefraction;
    uniform float uDispersion;
    uniform float uSpecular;
    uniform float uDomeSheen;
    uniform float3 uBaseColor;
    uniform float3 uPrimaryAura;
    uniform float3 uTertiaryAura;
    uniform float3 uMeniscusShade;

    float3 sampleAura(float2 uv) {
        float2 orbA = float2(0.24, 0.32);
        float2 orbB = float2(0.76, 0.68);
        float glowA = exp(-dot(uv - orbA, uv - orbA) * 5.2);
        float glowB = exp(-dot(uv - orbB, uv - orbB) * 5.2);
        float3 col = mix(uBaseColor, uPrimaryAura, clamp(glowA * 0.72, 0.0, 1.0));
        col = mix(col, uTertiaryAura, clamp(glowB * 0.62, 0.0, 1.0));
        return col;
    }

    half4 main(float2 fragCoord) {
        float2 halfSize = uSize * 0.5;
        float radius = max(halfSize.y, 1.0);
        float2 p = fragCoord - halfSize;
        float spineHalf = max(halfSize.x - radius, 0.0);
        float2 closest = float2(clamp(p.x, -spineHalf, spineHalf), 0.0);
        float2 delta = p - closest;
        float dist = length(delta);
        float2 normal = dist > 0.001 ? (delta / dist) : float2(0.0, -1.0);

        float radial = clamp(dist / radius, 0.0, 1.0);
        float bevel = pow(smoothstep(0.20, 1.0, radial), 2.1);
        float2 refractOffset = -normal * (bevel * uRefraction);
        float2 safeSize = max(uSize, float2(1.0, 1.0));

        float rCol = sampleAura((fragCoord + refractOffset * (1.0 - uDispersion)) / safeSize).r;
        float gCol = sampleAura((fragCoord + refractOffset) / safeSize).g;
        float bCol = sampleAura((fragCoord + refractOffset * (1.0 + uDispersion)) / safeSize).b;
        float3 glassRgb = float3(rCol, gCol, bCol);

        float meniscus = smoothstep(0.72, 0.88, radial) * (1.0 - smoothstep(0.88, 1.0, radial));
        glassRgb = mix(glassRgb, uMeniscusShade, meniscus * 0.16);

        float dome = smoothstep(0.25, -0.95, p.y / radius) * (1.0 - bevel * 0.45);
        glassRgb = clamp(glassRgb + float3(dome * uDomeSheen), 0.0, 1.0);

        float2 lightDir = normalize(float2(-0.35, -0.92));
        float topCatch = max(dot(normal, lightDir), 0.0);
        float bottomCaustic = max(dot(normal, -lightDir), 0.0) * 0.48;
        float fresnel = pow(smoothstep(0.55, 1.0, radial), 3.0);
        float rimGleam = fresnel * (0.36 + 0.64 * (topCatch + bottomCaustic)) * uSpecular;

        float3 finalRgb = clamp(glassRgb + float3(rimGleam), 0.0, 1.0);
        return half4(half(finalRgb.r), half(finalRgb.g), half(finalRgb.b), half(1.0));
    }
"""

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
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Modifier.liquidGlassPriceBackground()
                    } else {
                        Modifier.background(
                            brush = MmNavigationDefaults.navigationGlassBrush(blurEnabled = false),
                            shape = CircleShape,
                        )
                    },
                ).border(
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
                    vertical = dimensionResource(DesignSystemR.dimen.padding_intermediate),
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

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun Modifier.liquidGlassPriceBackground(): Modifier {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.surface.luminance() < DARK_LUMINANCE_THRESHOLD
    val baseSurface = if (isDark) colors.surfaceContainerHigh else colors.surfaceContainerLowest
    val auraMix = if (isDark) PRICE_AURA_MIX_DARK else PRICE_AURA_MIX_LIGHT
    val primaryAura = lerp(baseSurface, colors.primaryContainer, auraMix)
    val tertiaryAura = lerp(baseSurface, colors.tertiaryContainer, auraMix)
    val meniscusShade = colors.primary
    val specular = if (isDark) PRICE_SPECULAR_DARK else PRICE_SPECULAR_LIGHT
    val domeSheen = if (isDark) PRICE_DOME_SHEEN_DARK else PRICE_DOME_SHEEN_LIGHT
    val refractionDepth = dimensionResource(DesignSystemR.dimen.navigation_bar_liquid_refraction)
    val runtimeShader = remember { RuntimeShader(PRICE_LIQUID_GLASS_AGSL) }
    val shaderBrush = remember(runtimeShader) { ShaderBrush(runtimeShader) }

    return this.drawBehind {
        runtimeShader.setFloatUniform("uSize", size.width, size.height)
        runtimeShader.setFloatUniform("uRefraction", refractionDepth.toPx())
        runtimeShader.setFloatUniform("uDispersion", PRICE_DISPERSION)
        runtimeShader.setFloatUniform("uSpecular", specular)
        runtimeShader.setFloatUniform("uDomeSheen", domeSheen)
        runtimeShader.setFloatUniform("uBaseColor", baseSurface.red, baseSurface.green, baseSurface.blue)
        runtimeShader.setFloatUniform("uPrimaryAura", primaryAura.red, primaryAura.green, primaryAura.blue)
        runtimeShader.setFloatUniform("uTertiaryAura", tertiaryAura.red, tertiaryAura.green, tertiaryAura.blue)
        runtimeShader.setFloatUniform(
            "uMeniscusShade",
            meniscusShade.red,
            meniscusShade.green,
            meniscusShade.blue,
        )
        drawRect(brush = shaderBrush)
    }
}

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
