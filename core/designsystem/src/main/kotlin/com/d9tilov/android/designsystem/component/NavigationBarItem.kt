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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.d9tilov.android.designsystem.R
import com.d9tilov.android.designsystem.textDimensionResource

private const val DISABLED_CONTENT_ALPHA = 0.38f
private const val SELECTED_ICON_SCALE = 1.12f
private const val UNSELECTED_ICON_SCALE = 1.0f
private const val LABEL_EXIT_DURATION_MS = 150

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
        animationSpec = tween(durationMillis = NAVIGATION_COLOR_ANIMATION_DURATION_MS),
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
            fadeIn(animationSpec = tween(durationMillis = NAVIGATION_COLOR_ANIMATION_DURATION_MS)) +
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
