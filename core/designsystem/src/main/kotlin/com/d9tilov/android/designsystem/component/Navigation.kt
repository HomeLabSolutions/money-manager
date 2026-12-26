/*
 * Copyright 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.d9tilov.android.designsystem.component

import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.designsystem.R
import com.d9tilov.android.designsystem.textDimensionResource
import com.d9tilov.android.designsystem.theme.MoneyManagerTheme
import android.graphics.RenderEffect as AndroidRenderEffect

private const val DARK_LUMINANCE_THRESHOLD = 0.5f
private const val LIQUID_TINT_ALPHA_LIGHT = 0.28f
private const val LIQUID_TINT_ALPHA_DARK = 0.34f
private const val LIQUID_SPECULAR_LIGHT = 0.52f
private const val LIQUID_SPECULAR_DARK = 0.28f
private const val LIQUID_DISPERSION = 0.16f
private const val LIQUID_SHEEN_TOP_ALPHA_LIGHT = 0.18f
private const val LIQUID_SHEEN_BOTTOM_ALPHA_LIGHT = 0.06f
private const val LIQUID_SHEEN_TOP_ALPHA_DARK = 0.10f
private const val LIQUID_SHEEN_BOTTOM_ALPHA_DARK = 0.14f
private const val GLASS_TOP_ALPHA_LIGHT = 0.56f
private const val GLASS_BOTTOM_ALPHA_LIGHT = 0.68f
private const val GLASS_TOP_ALPHA_DARK = 0.54f
private const val GLASS_BOTTOM_ALPHA_DARK = 0.68f
private const val GLASS_FALLBACK_ALPHA = 0.88f
private const val GLASS_SHEEN_WHITE_MIX_LIGHT = 0.35f
private const val GLASS_SHEEN_WHITE_MIX_DARK = 0.14f
private const val RIM_TOP_ALPHA_LIGHT = 0.92f
private const val RIM_MID_ALPHA_LIGHT = 0.32f
private const val RIM_BOTTOM_ALPHA_LIGHT = 0.42f
private const val RIM_TOP_ALPHA_DARK = 0.42f
private const val RIM_MID_ALPHA_DARK = 0.18f
private const val RIM_BOTTOM_ALPHA_DARK = 0.22f
private const val INDICATOR_GLASS_ALPHA_LIGHT = 0.58f
private const val INDICATOR_GLASS_ALPHA_DARK = 0.56f
private const val INDICATOR_RIM_TOP_ALPHA_LIGHT = 0.85f
private const val INDICATOR_RIM_TOP_ALPHA_DARK = 0.36f
private const val INDICATOR_RIM_BOTTOM_ALPHA = 0.20f
private const val DISABLED_CONTENT_ALPHA = 0.38f
private const val SELECTED_ICON_SCALE = 1.12f
private const val UNSELECTED_ICON_SCALE = 1.0f
private const val COLOR_ANIMATION_DURATION_MS = 220
private const val LABEL_EXIT_DURATION_MS = 150
private const val HALF_MULTIPLIER = 0.5f

private const val LIQUID_GLASS_AGSL_SHADER = """
    uniform shader content;
    uniform float2 uCenter;
    uniform float2 uHalfSize;
    uniform float uRadius;
    uniform float uRefraction;
    uniform float uDispersion;
    uniform float4 uTintColor;
    uniform float uSpecular;

    half4 main(float2 fragCoord) {
        float2 p = fragCoord - uCenter;
        float spineHalfLen = max(uHalfSize.x - uRadius, 0.0);
        float2 closestSpine = float2(clamp(p.x, -spineHalfLen, spineHalfLen), 0.0);
        float2 delta = p - closestSpine;
        float distFromSpine = length(delta);
        float2 normal = distFromSpine > 0.001 ? (delta / distFromSpine) : float2(0.0, -1.0);

        float radial = clamp(distFromSpine / max(uRadius, 1.0), 0.0, 1.0);
        float bevel = pow(smoothstep(0.24, 1.0, radial), 2.1);
        float2 refractOffset = -normal * (bevel * uRefraction);

        float rSample = float(content.eval(fragCoord + refractOffset * (1.0 - uDispersion)).r);
        float gSample = float(content.eval(fragCoord + refractOffset).g);
        float bSample = float(content.eval(fragCoord + refractOffset * (1.0 + uDispersion)).b);
        float3 glassRgb = float3(rSample, gSample, bSample);

        glassRgb = mix(glassRgb, uTintColor.rgb, uTintColor.a);

        float2 lightDir = normalize(float2(-0.32, -0.95));
        float topCatch = max(dot(normal, lightDir), 0.0);
        float bottomCaustic = max(dot(normal, -lightDir), 0.0) * 0.45;
        float fresnelRim = pow(smoothstep(0.58, 1.0, radial), 3.2);
        float rimGleam = fresnelRim * (0.35 + 0.65 * (topCatch + bottomCaustic)) * uSpecular;

        float3 finalRgb = clamp(glassRgb + float3(rimGleam), 0.0, 1.0);
        return half4(half(finalRgb.r), half(finalRgb.g), half(finalRgb.b), half(1.0));
    }
"""

/**
 * Extra bottom clearance (above system navigation bars) occupied by the floating bottom bar
 * on root tab screens. Defaults to `0.dp` when no floating bottom bar is present.
 */
val LocalBottomBarPadding = compositionLocalOf { 0.dp }

/**
 * Holds a recorded [GraphicsLayer] of the screen content behind [MmNavigationBar] so the
 * floating capsule can render a real-time Liquid Glass refractive lens backdrop.
 */
@Stable
class MmNavigationBackdrop internal constructor(
    internal val graphicsLayer: GraphicsLayer,
) {
    internal var originInRoot: Offset by mutableStateOf(Offset.Zero)
}

/**
 * Creates and remembers a [MmNavigationBackdrop] for Liquid Glass rendering.
 */
@Composable
fun rememberMmNavigationBackdrop(): MmNavigationBackdrop {
    val graphicsLayer = rememberGraphicsLayer()
    return remember(graphicsLayer) { MmNavigationBackdrop(graphicsLayer) }
}

/**
 * Records the modified composable hierarchy into [backdrop] while drawing it normally on screen.
 * Apply this to the background/content container placed *behind* [MmNavigationBar].
 */
fun Modifier.mmNavigationBackdropSource(backdrop: MmNavigationBackdrop): Modifier =
    this
        .onGloballyPositioned { coordinates ->
            backdrop.originInRoot = coordinates.positionInRoot()
        }.drawWithContent {
            backdrop.graphicsLayer.record {
                this@drawWithContent.drawContent()
            }
            drawLayer(backdrop.graphicsLayer)
        }

/**
 * Money Manager floating capsule navigation bar item with animated icon scale, smooth color
 * transitions, animated label reveal on selection, and optional badge slot.
 */
@Composable
fun RowScope.MmNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    selectedIcon: @Composable () -> Unit = icon,
    enabled: Boolean = true,
    label: @Composable (() -> Unit)? = null,
    alwaysShowLabel: Boolean = false,
    badge: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val contentColor = rememberNavigationItemColor(selected = selected, enabled = enabled)

    Column(
        modifier =
            modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(shape = CircleShape)
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    enabled = enabled,
                    role = Role.Tab,
                    interactionSource = interactionSource,
                    indication = null,
                ).padding(horizontal = dimensionResource(R.dimen.padding_tiny)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            MmNavigationBarItemIcon(
                selected = selected,
                icon = icon,
                selectedIcon = selectedIcon,
                badge = badge,
            )
            MmNavigationBarItemLabel(
                selected = selected,
                alwaysShowLabel = alwaysShowLabel,
                contentColor = contentColor,
                content = label,
            )
        }
    }
}

@Composable
private fun rememberNavigationItemColor(
    selected: Boolean,
    enabled: Boolean,
): Color {
    val targetColor =
        when {
            !enabled -> MmNavigationDefaults.navigationContentColor().copy(alpha = DISABLED_CONTENT_ALPHA)
            selected -> MmNavigationDefaults.navigationSelectedItemColor()
            else -> MmNavigationDefaults.navigationContentColor()
        }
    val contentColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = COLOR_ANIMATION_DURATION_MS),
        label = "navigation_item_color",
    )
    return contentColor
}

@Composable
private fun MmNavigationBarItemIcon(
    selected: Boolean,
    icon: @Composable () -> Unit,
    selectedIcon: @Composable () -> Unit,
    badge: (@Composable () -> Unit)?,
) {
    val iconScale by animateFloatAsState(
        targetValue = if (selected) SELECTED_ICON_SCALE else UNSELECTED_ICON_SCALE,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        label = "navigation_icon_scale",
    )
    Box(
        modifier =
            Modifier.graphicsLayer {
                scaleX = iconScale
                scaleY = iconScale
            },
        contentAlignment = Alignment.Center,
    ) {
        val currentIcon: @Composable () -> Unit = if (selected) selectedIcon else icon
        if (badge != null) {
            BadgedBox(badge = { badge() }) {
                currentIcon()
            }
        } else {
            currentIcon()
        }
    }
}

@Composable
private fun MmNavigationBarItemLabel(
    selected: Boolean,
    alwaysShowLabel: Boolean,
    contentColor: Color,
    content: (@Composable () -> Unit)?,
) {
    if (content == null) return
    val shouldShowLabel = alwaysShowLabel || selected
    AnimatedVisibility(
        visible = shouldShowLabel,
        enter =
            fadeIn(animationSpec = tween(durationMillis = COLOR_ANIMATION_DURATION_MS)) +
                expandVertically(
                    expandFrom = Alignment.Top,
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                ),
        exit =
            fadeOut(animationSpec = tween(durationMillis = LABEL_EXIT_DURATION_MS)) +
                shrinkVertically(
                    shrinkTowards = Alignment.Top,
                    animationSpec = tween(durationMillis = LABEL_EXIT_DURATION_MS),
                ),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_tiny)))
            val labelFontSize = textDimensionResource(R.dimen.navigation_bar_label_font_size)
            val zeroLetterSpacing = textDimensionResource(R.dimen.typography_label_small_letter_spacing)
            ProvideTextStyle(
                value =
                    MaterialTheme.typography.labelMedium.copy(
                        color = contentColor,
                        fontSize = labelFontSize,
                        letterSpacing = zeroLetterSpacing,
                        fontWeight = FontWeight.Bold,
                    ),
            ) {
                content()
            }
        }
    }
}

/**
 * Money Manager Liquid Glass floating capsule navigation bar with an AGSL optical lens refraction
 * shader (Android 13+) and a spring-animated sliding glass pill indicator.
 */
@Composable
fun MmNavigationBar(
    modifier: Modifier = Modifier,
    selectedItemIndex: Int = 0,
    itemCount: Int = 0,
    backdrop: MmNavigationBackdrop? = null,
    content: @Composable RowScope.() -> Unit,
) {
    var capsuleOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    val shadowElevation = dimensionResource(R.dimen.navigation_bar_shadow_elevation)
    val borderWidth = dimensionResource(R.dimen.border_width_thin)
    val isLiquidGlass = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backdrop != null
    val canBlurBackdrop = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && backdrop != null
    val glassSurfaceBrush =
        if (isLiquidGlass) {
            MmNavigationDefaults.navigationLiquidSheenBrush()
        } else {
            MmNavigationDefaults.navigationGlassBrush(blurEnabled = canBlurBackdrop)
        }
    val glassBorderBrush = MmNavigationDefaults.navigationGlassBorderBrush()

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    start = dimensionResource(R.dimen.padding_medium),
                    top = dimensionResource(R.dimen.padding_small),
                    end = dimensionResource(R.dimen.padding_medium),
                    bottom = dimensionResource(R.dimen.padding_intermediate),
                ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.navigation_bar_height))
                    .onGloballyPositioned { coordinates ->
                        capsuleOriginInRoot = coordinates.positionInRoot()
                    }.graphicsLayer {
                        this.shadowElevation = shadowElevation.toPx()
                        shape = CircleShape
                        clip = true
                    }.pointerInput(Unit) {},
        ) {
            MmBackdropEffectContent(
                backdrop = backdrop,
                capsuleOriginProvider = { capsuleOriginInRoot },
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(brush = glassSurfaceBrush, shape = CircleShape)
                        .border(
                            border = BorderStroke(width = borderWidth, brush = glassBorderBrush),
                            shape = CircleShape,
                        ),
            )
            CompositionLocalProvider(
                LocalContentColor provides MmNavigationDefaults.navigationContentColor(),
            ) {
                MmNavigationBarTrack(
                    selectedItemIndex = selectedItemIndex,
                    itemCount = itemCount,
                    content = content,
                )
            }
        }
    }
}

@Composable
private fun MmBackdropEffectContent(
    backdrop: MmNavigationBackdrop?,
    capsuleOriginProvider: () -> Offset,
) {
    if (backdrop == null) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        MmLiquidGlassBackdropLayer(
            backdrop = backdrop,
            capsuleOriginProvider = capsuleOriginProvider,
        )
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MmFrostedBackdropLayer(
            backdrop = backdrop,
            capsuleOriginProvider = capsuleOriginProvider,
        )
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun MmLiquidGlassBackdropLayer(
    backdrop: MmNavigationBackdrop,
    capsuleOriginProvider: () -> Offset,
) {
    val overscan = dimensionResource(R.dimen.navigation_bar_blur_radius)
    val softBlurRadius = dimensionResource(R.dimen.navigation_bar_liquid_blur_radius)
    val refractionDepth = dimensionResource(R.dimen.navigation_bar_liquid_refraction)
    val tintColor = MmNavigationDefaults.navigationLiquidTintColor()
    val specularIntensity = MmNavigationDefaults.navigationLiquidSpecularIntensity()
    val runtimeShader = remember { RuntimeShader(LIQUID_GLASS_AGSL_SHADER) }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .layout { measurable, constraints ->
                    val overscanPx = overscan.roundToPx()
                    val expandedWidth = constraints.maxWidth + overscanPx * 2
                    val expandedHeight = constraints.maxHeight + overscanPx * 2
                    val placeable =
                        measurable.measure(Constraints.fixed(expandedWidth, expandedHeight))
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.place(-overscanPx, -overscanPx)
                    }
                }.graphicsLayer {
                    val overscanPx = overscan.toPx()
                    val capsuleWidth = (size.width - overscanPx * 2f).coerceAtLeast(1f)
                    val capsuleHeight = (size.height - overscanPx * 2f).coerceAtLeast(1f)
                    val halfW = capsuleWidth * HALF_MULTIPLIER
                    val halfH = capsuleHeight * HALF_MULTIPLIER
                    runtimeShader.setFloatUniform(
                        "uCenter",
                        overscanPx + halfW,
                        overscanPx + halfH,
                    )
                    runtimeShader.setFloatUniform("uHalfSize", halfW, halfH)
                    runtimeShader.setFloatUniform("uRadius", halfH)
                    runtimeShader.setFloatUniform("uRefraction", refractionDepth.toPx())
                    runtimeShader.setFloatUniform("uDispersion", LIQUID_DISPERSION)
                    runtimeShader.setFloatUniform(
                        "uTintColor",
                        tintColor.red,
                        tintColor.green,
                        tintColor.blue,
                        tintColor.alpha,
                    )
                    runtimeShader.setFloatUniform("uSpecular", specularIntensity)
                    val blurPx = softBlurRadius.toPx()
                    val blurEffect =
                        AndroidRenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                    val lensEffect =
                        AndroidRenderEffect.createRuntimeShaderEffect(runtimeShader, "content")
                    renderEffect =
                        AndroidRenderEffect
                            .createChainEffect(lensEffect, blurEffect)
                            .asComposeRenderEffect()
                }.drawBehind {
                    if (backdrop.graphicsLayer.size != IntSize.Zero) {
                        val overscanPx = overscan.toPx()
                        val capsuleOrigin = capsuleOriginProvider()
                        val dx = backdrop.originInRoot.x - (capsuleOrigin.x - overscanPx)
                        val dy = backdrop.originInRoot.y - (capsuleOrigin.y - overscanPx)
                        translate(left = dx, top = dy) {
                            drawLayer(backdrop.graphicsLayer)
                        }
                    }
                },
    )
}

@Composable
private fun MmFrostedBackdropLayer(
    backdrop: MmNavigationBackdrop,
    capsuleOriginProvider: () -> Offset,
) {
    val blurRadius = dimensionResource(R.dimen.navigation_bar_blur_radius)
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .layout { measurable, constraints ->
                    val overscanPx = blurRadius.roundToPx()
                    val expandedWidth = constraints.maxWidth + overscanPx * 2
                    val expandedHeight = constraints.maxHeight + overscanPx * 2
                    val placeable =
                        measurable.measure(Constraints.fixed(expandedWidth, expandedHeight))
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.place(-overscanPx, -overscanPx)
                    }
                }.graphicsLayer {
                    val radiusPx = blurRadius.toPx()
                    renderEffect = BlurEffect(radiusPx, radiusPx, TileMode.Clamp)
                }.drawBehind {
                    if (backdrop.graphicsLayer.size != IntSize.Zero) {
                        val overscanPx = blurRadius.toPx()
                        val capsuleOrigin = capsuleOriginProvider()
                        val dx = backdrop.originInRoot.x - (capsuleOrigin.x - overscanPx)
                        val dy = backdrop.originInRoot.y - (capsuleOrigin.y - overscanPx)
                        translate(left = dx, top = dy) {
                            drawLayer(backdrop.graphicsLayer)
                        }
                    }
                },
    )
}

@Composable
private fun MmNavigationBarTrack(
    selectedItemIndex: Int,
    itemCount: Int,
    content: @Composable RowScope.() -> Unit,
) {
    val indicatorInset = dimensionResource(R.dimen.padding_extra_small)
    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(indicatorInset),
    ) {
        if (itemCount > 0) {
            MmSlidingPillIndicator(
                selectedItemIndex = selectedItemIndex,
                itemCount = itemCount,
                trackWidth = maxWidth,
            )
        }

        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .selectableGroup(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
private fun MmSlidingPillIndicator(
    selectedItemIndex: Int,
    itemCount: Int,
    trackWidth: Dp,
) {
    val hasSelection = selectedItemIndex in 0 until itemCount
    var targetIndex by remember {
        mutableIntStateOf(if (hasSelection) selectedItemIndex else 0)
    }
    if (hasSelection) {
        targetIndex = selectedItemIndex
    }
    val tabWidth = trackWidth / itemCount
    val indicatorOffset by animateDpAsState(
        targetValue = tabWidth * targetIndex,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        label = "navigation_indicator_offset",
    )
    val indicatorAlpha by animateFloatAsState(
        targetValue = if (hasSelection) 1f else 0f,
        animationSpec = tween(durationMillis = COLOR_ANIMATION_DURATION_MS),
        label = "navigation_indicator_alpha",
    )
    val borderWidth = dimensionResource(R.dimen.border_width_thin)

    Box(
        modifier =
            Modifier
                .width(tabWidth)
                .fillMaxHeight()
                .offset { IntOffset(x = indicatorOffset.roundToPx(), y = 0) }
                .graphicsLayer { alpha = indicatorAlpha }
                .background(
                    color = MmNavigationDefaults.navigationIndicatorColor(),
                    shape = CircleShape,
                ).border(
                    border =
                        BorderStroke(
                            width = borderWidth,
                            brush = MmNavigationDefaults.navigationIndicatorBorderBrush(),
                        ),
                    shape = CircleShape,
                ),
    )
}

@ThemePreviews
@Composable
fun MmNavigationPreview() {
    val items = listOf("Transactions", "Chart", "Insights", "Profile")
    val icons =
        listOf(
            MoneyManagerIcons.FormatList,
            MoneyManagerIcons.Chart,
            MoneyManagerIcons.Insights,
            MoneyManagerIcons.Profile,
        )
    var selectedIndex by remember { mutableIntStateOf(0) }
    val backdrop = rememberMmNavigationBackdrop()

    MoneyManagerTheme(dynamicColor = false) {
        val colors = MaterialTheme.colorScheme
        Box(contentAlignment = Alignment.BottomCenter) {
            Surface(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.empty_placeholder_icon_size))
                        .mmNavigationBackdropSource(backdrop),
                color = colors.background,
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors =
                                        listOf(
                                            colors.primaryContainer,
                                            colors.tertiaryContainer,
                                            colors.secondaryContainer,
                                        ),
                                ),
                            ),
                )
            }
            MmNavigationBar(
                selectedItemIndex = selectedIndex,
                itemCount = items.size,
                backdrop = backdrop,
            ) {
                items.forEachIndexed { index, item ->
                    MmNavigationBarItem(
                        selected = index == selectedIndex,
                        onClick = { selectedIndex = index },
                        icon = {
                            Icon(
                                imageVector = icons[index],
                                contentDescription = item,
                            )
                        },
                        selectedIcon = {
                            Icon(
                                imageVector = icons[index],
                                contentDescription = item,
                            )
                        },
                        label = {
                            Text(
                                text = item,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        alwaysShowLabel = false,
                    )
                }
            }
        }
    }
}

/**
 * Money Manager Liquid Glass & Frosted Glass navigation default values.
 */
object MmNavigationDefaults {
    @Composable
    private fun isDarkColorScheme() = MaterialTheme.colorScheme.surface.luminance() < DARK_LUMINANCE_THRESHOLD

    @Composable
    fun navigationLiquidTintColor(): Color {
        val dark = isDarkColorScheme()
        val base =
            if (dark) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        val alpha = if (dark) LIQUID_TINT_ALPHA_DARK else LIQUID_TINT_ALPHA_LIGHT
        return base.copy(alpha = alpha)
    }

    @Composable
    fun navigationLiquidSpecularIntensity() = if (isDarkColorScheme()) LIQUID_SPECULAR_DARK else LIQUID_SPECULAR_LIGHT

    @Composable
    fun navigationLiquidSheenBrush(): Brush {
        val dark = isDarkColorScheme()
        val topSheen =
            Color.White.copy(
                alpha = if (dark) LIQUID_SHEEN_TOP_ALPHA_DARK else LIQUID_SHEEN_TOP_ALPHA_LIGHT,
            )
        val bottomTint =
            MaterialTheme.colorScheme.surfaceContainer.copy(
                alpha = if (dark) LIQUID_SHEEN_BOTTOM_ALPHA_DARK else LIQUID_SHEEN_BOTTOM_ALPHA_LIGHT,
            )
        return Brush.verticalGradient(colors = listOf(topSheen, Color.Transparent, bottomTint))
    }

    @Composable
    fun navigationGlassBrush(blurEnabled: Boolean = true): Brush {
        val dark = isDarkColorScheme()
        val baseSurface =
            if (dark) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        val topMix = if (dark) GLASS_SHEEN_WHITE_MIX_DARK else GLASS_SHEEN_WHITE_MIX_LIGHT
        val topAlpha =
            when {
                !blurEnabled -> GLASS_FALLBACK_ALPHA
                dark -> GLASS_TOP_ALPHA_DARK
                else -> GLASS_TOP_ALPHA_LIGHT
            }
        val bottomAlpha =
            when {
                !blurEnabled -> GLASS_FALLBACK_ALPHA
                dark -> GLASS_BOTTOM_ALPHA_DARK
                else -> GLASS_BOTTOM_ALPHA_LIGHT
            }
        return Brush.verticalGradient(
            colors =
                listOf(
                    lerp(baseSurface, Color.White, topMix).copy(alpha = topAlpha),
                    baseSurface.copy(alpha = bottomAlpha),
                ),
        )
    }

    @Composable
    fun navigationGlassBorderBrush(): Brush {
        val dark = isDarkColorScheme()
        val topRim =
            Color.White.copy(alpha = if (dark) RIM_TOP_ALPHA_DARK else RIM_TOP_ALPHA_LIGHT)
        val midRim =
            MaterialTheme.colorScheme.outlineVariant.copy(
                alpha = if (dark) RIM_MID_ALPHA_DARK else RIM_MID_ALPHA_LIGHT,
            )
        val bottomRim =
            if (dark) {
                Color.White.copy(alpha = RIM_BOTTOM_ALPHA_DARK)
            } else {
                Color.White.copy(alpha = RIM_BOTTOM_ALPHA_LIGHT)
            }
        return Brush.verticalGradient(colors = listOf(topRim, midRim, bottomRim))
    }

    @Composable
    fun navigationIndicatorBorderBrush(): Brush {
        val dark = isDarkColorScheme()
        val topHighlight =
            Color.White.copy(
                alpha = if (dark) INDICATOR_RIM_TOP_ALPHA_DARK else INDICATOR_RIM_TOP_ALPHA_LIGHT,
            )
        val bottomEdge =
            MaterialTheme.colorScheme.primary.copy(alpha = INDICATOR_RIM_BOTTOM_ALPHA)
        return Brush.verticalGradient(colors = listOf(topHighlight, bottomEdge))
    }

    @Composable
    fun navigationContentColor() = MaterialTheme.colorScheme.onSurfaceVariant

    @Composable
    fun navigationSelectedItemColor() = MaterialTheme.colorScheme.onPrimaryContainer

    @Composable
    fun navigationIndicatorColor(): Color {
        val alpha =
            if (isDarkColorScheme()) INDICATOR_GLASS_ALPHA_DARK else INDICATOR_GLASS_ALPHA_LIGHT
        return MaterialTheme.colorScheme.primaryContainer.copy(alpha = alpha)
    }
}
