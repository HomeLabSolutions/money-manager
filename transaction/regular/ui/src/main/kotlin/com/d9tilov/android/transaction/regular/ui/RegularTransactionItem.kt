package com.d9tilov.android.transaction.regular.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.d9tilov.android.category.domain.entity.Category
import com.d9tilov.android.core.model.ExecutionPeriod
import com.d9tilov.android.core.utils.CurrencyUtils.getSymbolByCode
import com.d9tilov.android.designsystem.ComposeCurrencyView
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.designsystem.component.CategoryGlassBadge
import com.d9tilov.android.designsystem.component.rememberCategoryAccentColor
import com.d9tilov.android.designsystem.component.rememberCategoryLabelColor
import com.d9tilov.android.designsystem.theme.MoneyManagerTheme
import com.d9tilov.android.transaction.regular.domain.model.RegularTransaction
import com.d9tilov.android.transaction.regular.domain.model.WeekDays

@Composable
fun RegularTransactionItem(
    modifier: Modifier = Modifier,
    transaction: RegularTransaction,
    onClick: () -> Unit,
) {
    val accentColor = rememberCategoryAccentColor(transaction.category.color)
    val titleColor = rememberCategoryLabelColor(accentColor)
    val metaMargin = dimensionResource(id = com.d9tilov.android.designsystem.R.dimen.padding_extra_small)
    val contentHorizontalMargin =
        dimensionResource(id = com.d9tilov.android.designsystem.R.dimen.padding_medium)
    Card(
        onClick = onClick,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    vertical = dimensionResource(id = com.d9tilov.android.designsystem.R.dimen.padding_extra_small),
                    horizontal = dimensionResource(id = com.d9tilov.android.designsystem.R.dimen.padding_small),
                ),
    ) {
        ConstraintLayout(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = dimensionResource(id = R.dimen.regular_transaction_item_height))
                    .padding(
                        horizontal = dimensionResource(id = com.d9tilov.android.designsystem.R.dimen.padding_large),
                        vertical = dimensionResource(id = com.d9tilov.android.designsystem.R.dimen.padding_small),
                    ),
        ) {
            val (categoryIcon, notificationIcon, details, amount) = createRefs()
            CategoryGlassBadge(
                iconRes = transaction.category.icon,
                accentColor = accentColor,
                modifier =
                    Modifier.constrainAs(categoryIcon) {
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                    },
            )
            if (transaction.pushEnabled) {
                Icon(
                    modifier =
                        Modifier
                            .constrainAs(notificationIcon) {
                                top.linkTo(categoryIcon.top)
                                end.linkTo(categoryIcon.start, margin = metaMargin)
                            }.size(
                                dimensionResource(
                                    id = com.d9tilov.android.designsystem.R.dimen.transaction_meta_icon_size,
                                ),
                            ),
                    imageVector = MoneyManagerIcons.Notifications,
                    contentDescription = stringResource(R.string.regular_transaction_notify_on_add),
                    tint = MaterialTheme.colorScheme.tertiary,
                )
            }
            Column(
                modifier =
                    Modifier.constrainAs(details) {
                        start.linkTo(
                            categoryIcon.end,
                            margin = contentHorizontalMargin,
                        )
                        end.linkTo(
                            amount.start,
                            margin = contentHorizontalMargin,
                        )
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        width = Dimension.fillToConstraints
                    },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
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
                if (transaction.description.isNotBlank()) {
                    Text(
                        modifier =
                            Modifier.padding(
                                top =
                                    dimensionResource(
                                        id = com.d9tilov.android.designsystem.R.dimen.padding_extra_small,
                                    ),
                            ),
                        text = transaction.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    modifier =
                        Modifier.padding(
                            top = dimensionResource(id = com.d9tilov.android.designsystem.R.dimen.padding_extra_small),
                        ),
                    text = transaction.repeatPeriodText(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val sum = transaction.sum
            ComposeCurrencyView(
                modifier =
                    Modifier.constrainAs(amount) {
                        end.linkTo(parent.end)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    },
                value = sum.toAmountString(),
                valueStyle = MaterialTheme.typography.headlineSmall,
                symbol = sum.currency.code.getSymbolByCode(),
                symbolStyle = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun RegularTransaction.repeatPeriodText(): String =
    when (val period = executionPeriod) {
        is ExecutionPeriod.EveryDay -> {
            stringResource(R.string.regular_transaction_repeat_period_day)
        }

        is ExecutionPeriod.EveryWeek -> {
            stringResource(R.string.regular_transaction_repeat_period_week, weekDayText(period.dayOfWeek))
        }

        is ExecutionPeriod.EveryMonth -> {
            stringResource(R.string.regular_transaction_repeat_period_month, period.dayOfMonth.toString())
        }

        is ExecutionPeriod.EveryYear -> {
            stringResource(R.string.regular_transaction_repeat_period_year, period.annualDateText())
        }
    }

@Composable
private fun weekDayText(day: Int): String =
    when (day) {
        WeekDays.MONDAY.ordinal -> stringResource(R.string.regular_transaction_repeat_monday)
        WeekDays.TUESDAY.ordinal -> stringResource(R.string.regular_transaction_repeat_tuesday)
        WeekDays.WEDNESDAY.ordinal -> stringResource(R.string.regular_transaction_repeat_wednesday)
        WeekDays.THURSDAY.ordinal -> stringResource(R.string.regular_transaction_repeat_thursday)
        WeekDays.FRIDAY.ordinal -> stringResource(R.string.regular_transaction_repeat_friday)
        WeekDays.SATURDAY.ordinal -> stringResource(R.string.regular_transaction_repeat_saturday)
        WeekDays.SUNDAY.ordinal -> stringResource(R.string.regular_transaction_repeat_sunday)
        else -> throw IllegalArgumentException("Unknown day of week: $day")
    }

@Preview(showBackground = true)
@Composable
fun RegularTransactionItemPreview() {
    MoneyManagerTheme {
        Column {
            listOf(
                "",
                "Morning coffee",
                "Morning coffee and breakfast at the cafe near the office",
            ).forEach { description ->
                RegularTransactionItem(
                    onClick = {},
                    transaction =
                        RegularTransaction.EMPTY.copy(
                            id = 1L,
                            category =
                                Category.EMPTY_EXPENSE.copy(
                                    name = "Cafe",
                                    icon = com.d9tilov.android.common.android.R.drawable.ic_category_cafe,
                                    color = android.R.color.holo_blue_light,
                                ),
                            description = description,
                        ),
                )
            }
        }
    }
}
