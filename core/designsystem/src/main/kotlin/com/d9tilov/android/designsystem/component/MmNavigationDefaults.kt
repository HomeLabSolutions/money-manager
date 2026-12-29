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

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

private const val DARK_LUMINANCE_THRESHOLD = 0.5f
private const val LIQUID_TINT_ALPHA_LIGHT = 0.28f
private const val LIQUID_TINT_ALPHA_DARK = 0.34f
private const val LIQUID_SPECULAR_LIGHT = 0.52f
private const val LIQUID_SPECULAR_DARK = 0.28f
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
