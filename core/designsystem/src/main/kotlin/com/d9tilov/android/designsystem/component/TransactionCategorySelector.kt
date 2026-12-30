package com.d9tilov.android.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.designsystem.R

@Composable
fun TransactionCategorySelector(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    categoryIconRes: Int? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val hasBadge = categoryIconRes != null
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = dimensionResource(R.dimen.padding_large)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (categoryIconRes != null) {
            CategoryGlassBadge(iconRes = categoryIconRes, accentColor = accentColor)
        }
        if (label != null) {
            SelectorLabel(label = label, hasBadge = hasBadge, accentColor = accentColor)
        } else if (hasBadge && enabled) {
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
        }
        if (enabled) {
            Icon(
                modifier = Modifier.size(dimensionResource(R.dimen.category_item_icon_size)),
                imageVector = MoneyManagerIcons.ArrowRight,
                contentDescription = null,
                tint = accentColor,
            )
        }
    }
}

@Composable
private fun RowScope.SelectorLabel(
    label: String,
    hasBadge: Boolean,
    accentColor: Color,
) {
    val labelPadding =
        if (hasBadge) {
            PaddingValues(horizontal = dimensionResource(R.dimen.padding_small))
        } else {
            PaddingValues(end = dimensionResource(R.dimen.padding_extra_small))
        }
    Text(
        modifier = Modifier.weight(1f, fill = false).padding(labelPadding),
        text = label,
        color = if (hasBadge) categoryLabelColor(accentColor) else accentColor,
        style = MaterialTheme.typography.bodyLarge,
    )
}
