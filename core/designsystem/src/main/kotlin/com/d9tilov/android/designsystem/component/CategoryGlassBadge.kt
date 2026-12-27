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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.vectorResource
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.designsystem.R
import com.d9tilov.android.designsystem.theme.MoneyManagerTheme
import com.d9tilov.android.designsystem.theme.isDark

private const val BADGE_GLASS_TOP_ALPHA = 0.24f
private const val BADGE_GLASS_BOTTOM_ALPHA = 0.10f
private const val BADGE_GLASS_SHEEN_MIX = 0.32f
private const val BADGE_RIM_WHITE_MIX_LIGHT = 0.55f
private const val BADGE_RIM_WHITE_MIX_DARK = 0.25f
private const val BADGE_RIM_TOP_ALPHA_LIGHT = 0.72f
private const val BADGE_RIM_TOP_ALPHA_DARK = 0.48f
private const val BADGE_RIM_BOTTOM_ALPHA = 0.24f

/** Decorative category icon with a tinted glass background. */
@Composable
fun CategoryGlassBadge(
    iconRes: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val badgeSize = dimensionResource(R.dimen.category_item_icon_size)
    val cornerRadius = dimensionResource(R.dimen.category_glass_badge_corner_radius)
    val iconSize = dimensionResource(R.dimen.category_glass_badge_icon_size)
    val badgeShape = RoundedCornerShape(cornerRadius)
    val isDark = MaterialTheme.colorScheme.isDark
    val fillBrush = remember(accentColor) { categoryBadgeFillBrush(accentColor) }
    val rimBrush = remember(accentColor, isDark) { categoryBadgeRimBrush(accentColor, isDark) }
    val borderWidth = dimensionResource(R.dimen.border_width_thin)

    Box(
        modifier =
            modifier
                .size(badgeSize)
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
            contentDescription = null,
            tint = accentColor,
        )
    }
}

private fun categoryBadgeFillBrush(accentColor: Color): Brush =
    Brush.verticalGradient(
        colors =
            listOf(
                lerp(accentColor, Color.White, BADGE_GLASS_SHEEN_MIX).copy(alpha = BADGE_GLASS_TOP_ALPHA),
                accentColor.copy(alpha = BADGE_GLASS_BOTTOM_ALPHA),
            ),
    )

private fun categoryBadgeRimBrush(
    accentColor: Color,
    isDark: Boolean,
): Brush {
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
fun CategoryIconsPreview() {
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
                CategoryIcon(
                    iconRes = MoneyManagerIcons.InStatisticsTransaction,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                )
            }
        }
    }
}
