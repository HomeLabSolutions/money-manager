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
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import com.d9tilov.android.designsystem.R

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

@Composable
internal fun MmNavigationBarBackground(
    backdrop: MmNavigationBackdrop?,
    capsuleOriginProvider: () -> Offset,
) {
    val surfaceBrush =
        when {
            backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                MmLiquidGlassBackdropLayer(backdrop, capsuleOriginProvider)
                MmNavigationDefaults.navigationLiquidSheenBrush()
            }

            backdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                MmFrostedBackdropLayer(backdrop, capsuleOriginProvider)
                MmNavigationDefaults.navigationGlassBrush(blurEnabled = true)
            }

            else -> {
                MmNavigationDefaults.navigationGlassBrush(blurEnabled = false)
            }
        }
    val borderWidth = dimensionResource(R.dimen.border_width_thin)
    val borderBrush = MmNavigationDefaults.navigationGlassBorderBrush()
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(brush = surfaceBrush, shape = CircleShape)
                .border(
                    border = BorderStroke(width = borderWidth, brush = borderBrush),
                    shape = CircleShape,
                ),
    )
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
    val shader = remember { LiquidGlassShader() }
    MmBackdropLayer(backdrop, capsuleOriginProvider, overscan) {
        shader.createEffect(
            size = size,
            overscanPx = overscan.toPx(),
            refractionPx = refractionDepth.toPx(),
            tintColor = tintColor,
            specularIntensity = specularIntensity,
            blurPx = softBlurRadius.toPx(),
        )
    }
}

@Composable
private fun MmFrostedBackdropLayer(
    backdrop: MmNavigationBackdrop,
    capsuleOriginProvider: () -> Offset,
) {
    val blurRadius = dimensionResource(R.dimen.navigation_bar_blur_radius)
    MmBackdropLayer(backdrop, capsuleOriginProvider, overscan = blurRadius) {
        val radiusPx = blurRadius.toPx()
        BlurEffect(radiusPx, radiusPx, TileMode.Clamp)
    }
}

@Composable
private fun MmBackdropLayer(
    backdrop: MmNavigationBackdrop,
    capsuleOriginProvider: () -> Offset,
    overscan: Dp,
    createEffect: GraphicsLayerScope.() -> RenderEffect,
) {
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
                    renderEffect = createEffect()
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
