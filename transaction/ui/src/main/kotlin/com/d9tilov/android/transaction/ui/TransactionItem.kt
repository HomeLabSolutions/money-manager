package com.d9tilov.android.transaction.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.d9tilov.android.category.domain.entity.Category
import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.TransactionType
import com.d9tilov.android.core.utils.CurrencyUtils.getSymbolByCode
import com.d9tilov.android.core.utils.toAmountString
import com.d9tilov.android.core.utils.toStandardStringDate
import com.d9tilov.android.designsystem.ComposeCurrencyView
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.designsystem.component.CategoryGlassBadge
import com.d9tilov.android.designsystem.component.rememberCategoryAccentColor
import com.d9tilov.android.designsystem.component.rememberCategoryLabelColor
import com.d9tilov.android.designsystem.theme.MoneyManagerTheme
import com.d9tilov.android.transaction.ui.model.TransactionUiModel

@Composable
fun TransactionItem(
    modifier: Modifier,
    transaction: TransactionUiModel,
) {
    val descriptionMargin = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_medium)
    val metaMargin = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_extra_small)
    val accentColor = rememberCategoryAccentColor(transaction.category.color)
    val titleColor = rememberCategoryLabelColor(accentColor)
    ConstraintLayout(
        modifier =
            modifier
                .height(dimensionResource(com.d9tilov.android.designsystem.R.dimen.transaction_list_item_height))
                .padding(horizontal = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_large)),
    ) {
        val (idIcon, idTitle, idDescription, idMetadata, idSum) = createRefs()
        val idTime = createRef()
        CategoryGlassBadge(
            iconRes = transaction.category.icon,
            accentColor = accentColor,
            contentDescription = "Transaction",
            modifier =
                Modifier.constrainAs(idIcon) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                },
        )
        Text(
            modifier =
                Modifier
                    .padding(start = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_medium))
                    .constrainAs(idTitle) {
                        top.linkTo(idIcon.top)
                        bottom.linkTo(idIcon.bottom)
                        start.linkTo(idIcon.end)
                    },
            text = transaction.category.name,
            style = MaterialTheme.typography.displayLarge,
            fontSize =
                dimensionResource(
                    id = com.d9tilov.android.designsystem.R.dimen.income_expense_name_text_size,
                ).value.sp,
            maxLines = 1,
            color = titleColor,
            overflow = TextOverflow.Ellipsis,
        )
        if (transaction.description.isNotEmpty()) {
            Text(
                modifier =
                    Modifier
                        .padding(
                            start = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_medium),
                            bottom = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_extra_small),
                        ).constrainAs(idDescription) {
                            top.linkTo(idTitle.bottom)
                            bottom.linkTo(parent.bottom)
                            start.linkTo(idTitle.start)
                            end.linkTo(idSum.start, margin = descriptionMargin)
                            width = Dimension.fillToConstraints
                        },
                text = transaction.description,
                style = MaterialTheme.typography.bodySmall,
                fontSize =
                    dimensionResource(
                        id = com.d9tilov.android.designsystem.R.dimen.income_expense_name_description_text_size,
                    ).value.sp,
                color = MaterialTheme.colorScheme.tertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TransactionMetadataIcons(
            transaction = transaction,
            modifier =
                Modifier.constrainAs(idMetadata) {
                    top.linkTo(idIcon.top)
                    end.linkTo(idIcon.start, margin = metaMargin)
                },
        )
        if (transaction.showTime) {
            Text(
                modifier =
                    Modifier
                        .padding(start = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_medium))
                        .constrainAs(idTime) {
                            top.linkTo(
                                if (transaction.description.isNotEmpty()) idDescription.bottom else idTitle.bottom,
                            )
                            bottom.linkTo(parent.bottom)
                            start.linkTo(idTitle.start)
                        },
                text = transaction.date.toStandardStringDate(),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
        Column(
            modifier =
                Modifier
                    .fillMaxHeight()
                    .constrainAs(idSum) {
                        end.linkTo(parent.end)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    },
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.End,
        ) {
            val sum = transaction.sum
            ComposeCurrencyView(
                value = sum.toAmountString(),
                valueStyle = MaterialTheme.typography.headlineSmall,
                symbol = sum.currency.code.getSymbolByCode(),
                symbolStyle = MaterialTheme.typography.labelLarge,
            )
            if (transaction.usdSum != null) {
                ComposeCurrencyView(
                    value = transaction.usdSum.toAmountString(DEFAULT_CURRENCY.code),
                    valueStyle = MaterialTheme.typography.bodyLarge,
                    symbol = DEFAULT_CURRENCY.code.getSymbolByCode(),
                    symbolStyle = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        HorizontalDivider()
    }
}

@Composable
private fun TransactionMetadataIcons(
    transaction: TransactionUiModel,
    modifier: Modifier = Modifier,
) {
    val iconModifier =
        Modifier.size(
            dimensionResource(com.d9tilov.android.designsystem.R.dimen.transaction_meta_icon_size),
        )
    Column(
        modifier = modifier,
        verticalArrangement =
            Arrangement.spacedBy(
                dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_extra_small),
            ),
    ) {
        if (transaction.isRegular) {
            Icon(
                modifier = iconModifier,
                imageVector = MoneyManagerIcons.Repeat,
                contentDescription = "RegularTransaction",
                tint = MaterialTheme.colorScheme.tertiary,
            )
        }
        if (!transaction.inStatistics) {
            Icon(
                modifier = iconModifier,
                imageVector = ImageVector.vectorResource(MoneyManagerIcons.InStatisticsTransaction),
                contentDescription = "InStatisticsTransaction",
                tint = MaterialTheme.colorScheme.error,
            )
        }
        if (transaction.hasPlace) {
            Icon(
                modifier = iconModifier,
                imageVector = MoneyManagerIcons.Location,
                contentDescription = stringResource(R.string.transaction_place_saved),
                tint = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TransactionItemPreview() {
    MoneyManagerTheme {
        TransactionItem(
            modifier = Modifier,
            transaction =
                TransactionUiModel.EMPTY.copy(
                    id = 1,
                    category =
                        Category.EMPTY_EXPENSE.copy(
                            name = "Category1",
                            icon = MoneyManagerIcons.InStatisticsTransaction,
                            color = android.R.color.black,
                        ),
                    sum = Decimal.ONE.toMoney(DEFAULT_CURRENCY),
                    type = TransactionType.EXPENSE,
                    showTime = true,
                    isRegular = true,
                ),
        )
    }
}
