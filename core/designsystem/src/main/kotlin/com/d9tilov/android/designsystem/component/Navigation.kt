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

import android.os.Build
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

private const val DARK_LUMINANCE_THRESHOLD = 0.5f
private const val GLASS_TOP_ALPHA_LIGHT = 0.56f
private const val GLASS_BOTTOM_ALPHA_LIGHT = 0.68f
private const val GLASS_TOP_ALPHA_DARK = 0.54f
private const val GLASS_BOTTOM_ALPHA_DARK = 0.68f
private const val GLASS_FALLBACK_ALPHA = 0.88f
private const val GLASS_SHEEN_WHITE_MIX_LIGHT = 0.35f
private const val GLASS_SHEEN_WHITE_MIX_DARK = 0.14f
private const val RIM_TOP_ALPHA_LIGHT = 0.85f
private const val RIM_MID_ALPHA_LIGHT = 0.34f
private const val RIM_BOTTOM_ALPHA_LIGHT = 0.20f
private const val RIM_TOP_ALPHA_DARK = 0.34f
private const val RIM_MID_ALPHA_DARK = 0.20f
private const val RIM_BOTTOM_ALPHA_DARK = 0.10f
private const val INDICATOR_GLASS_ALPHA_LIGHT = 0.72f
private const val INDICATOR_GLASS_ALPHA_DARK = 0.68f
private const val INDICATOR_RIM_TOP_ALPHA_LIGHT = 0.75f
private const val INDICATOR_RIM_TOP_ALPHA_DARK = 0.28f
private const val INDICATOR_RIM_BOTTOM_ALPHA = 0.14f
private const val DISABLED_CONTENT_ALPHA = 0.38f
private const val SELECTED_ICON_SCALE = 1.12f
private const val UNSELECTED_ICON_SCALE = 1.0f
private const val COLOR_ANIMATION_DURATION_MS = 220
private const val LABEL_EXIT_DURATION_MS = 150

/**
 * Extra bottom clearance (above system navigation bars) occupied by the floating bottom bar
 * on root tab screens. Defaults to `0.dp` when no floating bottom bar is present.
 */
val LocalBottomBarPadding = compositionLocalOf { 0.dp }

/**
 * Holds a recorded [GraphicsLayer] of the screen content behind [MmNavigationBar] so the
 * floating capsule can render a real-time frosted-glass backdrop blur.
 */
@Stable
class MmNavigationBackdrop internal constructor(
    internal val graphicsLayer: GraphicsLayer,
) {
    internal var originInRoot: Offset by mutableStateOf(Offset.Zero)
}

/**
 * Creates and remembers a [MmNavigationBackdrop] for frosted-glass rendering.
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
                label = label,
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
    label: (@Composable () -> Unit)?,
) {
    if (label == null) return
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
                label()
            }
        }
    }
}

/**
 * Money Manager frosted-glass floating capsule navigation bar with a spring-animated sliding
 * glass pill indicator.
 *
 * Uses a compact `60.dp` capsule height while floating above the system navigation bar with
 * real-time backdrop blur on Android 12+ (API 31+) and a translucent specular-rim fallback on
 * older Android versions.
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
    val canBlurBackdrop = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && backdrop != null
    val glassSurfaceBrush = MmNavigationDefaults.navigationGlassBrush(blurEnabled = canBlurBackdrop)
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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && backdrop != null) {
                MmFrostedBackdropLayer(
                    backdrop = backdrop,
                    capsuleOriginProvider = { capsuleOriginInRoot },
                )
            }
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
 * Money Manager frosted-glass navigation default values.
 */
object MmNavigationDefaults {
    @Composable
    private fun isDarkColorScheme() = MaterialTheme.colorScheme.surface.luminance() < DARK_LUMINANCE_THRESHOLD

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
                MaterialTheme.colorScheme.outline.copy(alpha = RIM_BOTTOM_ALPHA_LIGHT)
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
