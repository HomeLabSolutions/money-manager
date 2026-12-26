package com.d9tilov.android.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.vectorResource
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.designsystem.R
import com.d9tilov.android.designsystem.theme.MoneyManagerTheme

private const val DARK_SURFACE_LUMINANCE_THRESHOLD = 0.5f
private const val LOW_ICON_LUMINANCE_THRESHOLD = 0.08f
private const val BADGE_GLASS_TOP_ALPHA = 0.24f
private const val BADGE_GLASS_TOP_PRESSED_ALPHA = 0.38f
private const val BADGE_GLASS_BOTTOM_ALPHA = 0.10f
private const val BADGE_GLASS_BOTTOM_PRESSED_ALPHA = 0.24f
private const val BADGE_GLASS_SHEEN_MIX = 0.32f
private const val BADGE_RIM_WHITE_MIX_LIGHT = 0.55f
private const val BADGE_RIM_WHITE_MIX_DARK = 0.25f
private const val BADGE_RIM_TOP_ALPHA_LIGHT = 0.72f
private const val BADGE_RIM_TOP_ALPHA_DARK = 0.48f
private const val BADGE_RIM_BOTTOM_ALPHA = 0.24f
private const val CATEGORY_LABEL_COLOR_MIX = 0.38f

/**
 * Resolves a category accent [Color] from a color resource ID while ensuring visibility
 * against dark surfaces when a near-black color resource is used.
 */
@Composable
fun rememberCategoryAccentColor(colorRes: Int): Color {
    val rawColor = colorResource(id = colorRes)
    val colors = MaterialTheme.colorScheme
    val isDark = colors.surface.luminance() < DARK_SURFACE_LUMINANCE_THRESHOLD
    return if (isDark && rawColor.luminance() < LOW_ICON_LUMINANCE_THRESHOLD) {
        colors.primary
    } else {
        rawColor
    }
}

/**
 * Blends [accentColor] with `MaterialTheme.colorScheme.onSurface` so category titles stay
 * crisp and readable across both light and dark themes regardless of hue brightness.
 */
@Composable
fun rememberCategoryLabelColor(accentColor: Color): Color =
    lerp(MaterialTheme.colorScheme.onSurface, accentColor, CATEGORY_LABEL_COLOR_MIX)

/**
 * Tinted frosted-glass squircle medallion for category icons with a specular top rim highlight.
 *
 * @param iconRes Vector drawable resource ID of the category icon.
 * @param accentColor Category accent color used to tint the glass fill, rim, and icon.
 * @param modifier Modifier applied to the outer badge container.
 * @param compact When `true`, renders a `40.dp` compact badge instead of the standard `48.dp` size.
 * @param isPressed Highlights the glass fill when actively pressed.
 * @param contentDescription Optional accessibility description for the icon.
 */
@Composable
fun CategoryGlassBadge(
    iconRes: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    isPressed: Boolean = false,
    contentDescription: String? = null,
) {
    val badgeSize =
        dimensionResource(
            if (compact) R.dimen.category_glass_badge_compact_size else R.dimen.category_item_icon_size,
        )
    val cornerRadius =
        dimensionResource(
            if (compact) {
                R.dimen.category_glass_badge_compact_corner_radius
            } else {
                R.dimen.category_glass_badge_corner_radius
            },
        )
    val iconSize =
        dimensionResource(
            if (compact) R.dimen.category_glass_badge_compact_icon_size else R.dimen.category_glass_badge_icon_size,
        )
    val badgeShape = RoundedCornerShape(cornerRadius)
    val fillBrush = rememberCategoryBadgeFillBrush(accentColor = accentColor, isPressed = isPressed)
    val rimBrush = rememberCategoryBadgeRimBrush(accentColor = accentColor)
    val borderWidth = dimensionResource(R.dimen.border_width_thin)

    Box(
        modifier =
            modifier
                .size(badgeSize)
                .clip(badgeShape)
                .background(brush = fillBrush, shape = badgeShape)
                .border(
                    border = BorderStroke(width = borderWidth, brush = rimBrush),
                    shape = badgeShape,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(id = iconRes),
            modifier = Modifier.size(iconSize),
            contentDescription = contentDescription,
            tint = accentColor,
        )
    }
}

@Composable
private fun rememberCategoryBadgeFillBrush(
    accentColor: Color,
    isPressed: Boolean,
): Brush {
    val topAlpha = if (isPressed) BADGE_GLASS_TOP_PRESSED_ALPHA else BADGE_GLASS_TOP_ALPHA
    val bottomAlpha = if (isPressed) BADGE_GLASS_BOTTOM_PRESSED_ALPHA else BADGE_GLASS_BOTTOM_ALPHA
    return Brush.verticalGradient(
        colors =
            listOf(
                lerp(accentColor, Color.White, BADGE_GLASS_SHEEN_MIX).copy(alpha = topAlpha),
                accentColor.copy(alpha = bottomAlpha),
            ),
    )
}

@Composable
private fun rememberCategoryBadgeRimBrush(accentColor: Color): Brush {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < DARK_SURFACE_LUMINANCE_THRESHOLD
    val rimWhiteMix = if (isDark) BADGE_RIM_WHITE_MIX_DARK else BADGE_RIM_WHITE_MIX_LIGHT
    val rimTopAlpha = if (isDark) BADGE_RIM_TOP_ALPHA_DARK else BADGE_RIM_TOP_ALPHA_LIGHT
    return Brush.verticalGradient(
        colors =
            listOf(
                lerp(accentColor, Color.White, rimWhiteMix).copy(alpha = rimTopAlpha),
                accentColor.copy(alpha = BADGE_RIM_BOTTOM_ALPHA),
            ),
    )
}

@ThemePreviews
@Composable
fun CategoryGlassBadgePreview() {
    MoneyManagerTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Row(
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_intermediate)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CategoryGlassBadge(
                    iconRes = MoneyManagerIcons.InStatisticsTransaction,
                    accentColor = MaterialTheme.colorScheme.primary,
                )
                CategoryGlassBadge(
                    iconRes = MoneyManagerIcons.InStatisticsTransaction,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    compact = true,
                )
            }
        }
    }
}
