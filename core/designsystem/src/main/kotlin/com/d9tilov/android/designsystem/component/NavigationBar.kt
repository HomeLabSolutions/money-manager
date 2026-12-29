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

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.d9tilov.android.designsystem.R

internal const val NAVIGATION_COLOR_ANIMATION_DURATION_MS = 220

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
            MmNavigationBarBackground(
                backdrop = backdrop,
                capsuleOriginProvider = { capsuleOriginInRoot },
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
        animationSpec = tween(durationMillis = NAVIGATION_COLOR_ANIMATION_DURATION_MS),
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
