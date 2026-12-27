package com.d9tilov.android.designsystem.component

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.Dp
import com.d9tilov.android.designsystem.R

private const val CATEGORY_LABEL_COLOR_MIX = 0.38f

/** Tints the theme's text color with the category accent. */
@Composable
fun categoryLabelColor(accentColor: Color): Color =
    lerp(MaterialTheme.colorScheme.onSurface, accentColor, CATEGORY_LABEL_COLOR_MIX)

/** Decorative icon for rows that already show the category name. */
@Composable
fun CategoryIcon(
    iconRes: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    containerSize: Dp = dimensionResource(R.dimen.category_item_icon_size),
) {
    Icon(
        imageVector = ImageVector.vectorResource(id = iconRes),
        modifier =
            modifier
                .size(containerSize)
                .wrapContentSize()
                .size(dimensionResource(R.dimen.category_icon_size)),
        contentDescription = null,
        tint = accentColor,
    )
}
