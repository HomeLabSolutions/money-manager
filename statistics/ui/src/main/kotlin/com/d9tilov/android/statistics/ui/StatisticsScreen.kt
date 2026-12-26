package com.d9tilov.android.statistics.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.constraintlayout.compose.ConstraintLayout
import com.d9tilov.android.category.domain.entity.Category
import com.d9tilov.android.core.constants.CurrencyConstants
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.TransactionType
import com.d9tilov.android.core.utils.CurrencyUtils
import com.d9tilov.android.core.utils.CurrencyUtils.getSymbolByCode
import com.d9tilov.android.core.utils.toFloat
import com.d9tilov.android.core.utils.toLocalDateTime
import com.d9tilov.android.core.utils.toStandardStringDate
import com.d9tilov.android.designsystem.ButtonSelector
import com.d9tilov.android.designsystem.ComposeCurrencyView
import com.d9tilov.android.designsystem.DateRangePickerModal
import com.d9tilov.android.designsystem.EmptyListPlaceholder
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.designsystem.ProgressIndicator
import com.d9tilov.android.designsystem.component.CategoryGlassBadge
import com.d9tilov.android.designsystem.component.LocalBottomBarPadding
import com.d9tilov.android.designsystem.component.rememberCategoryAccentColor
import com.d9tilov.android.designsystem.component.rememberCategoryLabelColor
import com.d9tilov.android.designsystem.theme.MoneyManagerTheme
import com.d9tilov.android.statistics.data.model.StatisticsMenuType
import com.d9tilov.android.statistics.ui.charts.PieChart
import com.d9tilov.android.statistics.ui.model.StatisticsMenuInStatisticsType
import com.d9tilov.android.statistics.ui.model.StatisticsMenuTransactionType
import com.d9tilov.android.statistics.ui.model.StatisticsPeriodModel
import com.d9tilov.android.statistics.ui.model.TransactionDetailsChartModel
import com.d9tilov.android.statistics.ui.model.chart.Pie
import com.d9tilov.android.statistics.ui.vm.ChartState
import com.d9tilov.android.statistics.ui.vm.DetailsSpentInPeriodState
import com.d9tilov.android.statistics.ui.vm.DetailsTransactionListState
import com.d9tilov.android.statistics.ui.vm.PeriodUiState
import com.d9tilov.android.statistics.ui.vm.StatisticsMenuState
import com.d9tilov.android.statistics.ui.vm.StatisticsUiState
import com.d9tilov.android.statistics.ui.vm.StatisticsViewModel
import com.d9tilov.android.transaction.domain.model.TransactionChartModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.datetime.LocalDateTime
import kotlin.math.abs
import kotlin.math.roundToInt

private const val PERCENT_FRACTION_DIGITS = 2
private const val ANIMATION_DURATION = 300
private const val CHART_HEIGHT_FRACTION = 0.6f

@Composable
fun StatisticsRoute(
    viewModel: StatisticsViewModel = metroViewModel(),
    onTransactionClicked: (TransactionDetailsChartModel, LocalDateTime, LocalDateTime) -> Unit,
) {
    val uiState: StatisticsUiState by viewModel.uiState.collectAsState()
    Scaffold { paddingValues ->
        StatisticsScreen(
            modifier = Modifier.padding(top = paddingValues.calculateTopPadding()),
            state = uiState,
            onPeriodClick = { viewModel.updatePeriod(it) },
            onMenuClick = { viewModel.onMenuClick(it) },
            onTransactionClicked = {
                onTransactionClicked(
                    it,
                    uiState.periodState.selectedPeriod.from,
                    uiState.periodState.selectedPeriod.to,
                )
            },
            onPrevClicked = { viewModel.onPeriodArrowClicked(false) },
            onNextClicked = { viewModel.onPeriodArrowClicked(true) },
        )
    }
}

@Composable
fun StatisticsScreen(
    modifier: Modifier,
    state: StatisticsUiState,
    onPeriodClick: (period: StatisticsPeriodModel) -> Unit,
    onMenuClick: (type: StatisticsMenuType) -> Unit,
    onTransactionClicked: (TransactionDetailsChartModel) -> Unit,
    onPrevClicked: () -> Unit,
    onNextClicked: () -> Unit,
) {
    val showDatePicker = remember { mutableStateOf(false) }
    Column(
        modifier
            .fillMaxSize()
            .statisticsPeriodSwipe(state.periodState, onPrevClicked, onNextClicked),
    ) {
        StatisticsPeriodSelector(
            state = state.periodState,
            onPeriodClick = { period: StatisticsPeriodModel ->
                if (period == StatisticsPeriodModel.CUSTOM()) {
                    showDatePicker.value = true
                }
                onPeriodClick(period)
            },
        )
        StatisticsMenuSelector(state = state.statisticsMenuState, onClick = onMenuClick)
        Text(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_large)),
            text = getPeriodString(state.periodState.selectedPeriod),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center,
        )

        if (state.chartState.pieData.isEmpty()) {
            val bottomInset =
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                    LocalBottomBarPadding.current
            StatisticsChartContent(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(bottom = bottomInset),
                periodState = state.periodState,
                pieData = state.chartState.pieData,
                onPrevClicked = onPrevClicked,
                onNextClicked = onNextClicked,
            )
        } else {
            CollapsingStatisticsContent(
                modifier = Modifier.weight(1f),
                chart = {
                    StatisticsChartContent(
                        modifier = Modifier.fillMaxSize(),
                        periodState = state.periodState,
                        pieData = state.chartState.pieData,
                        onPrevClicked = onPrevClicked,
                        onNextClicked = onNextClicked,
                    )
                },
                list = {
                    StatisticsList(
                        modifier = it,
                        state = state.detailsTransactionListState,
                        transactionType = state.statisticsMenuState.transactionType,
                        onItemClick = { transaction ->
                            onTransactionClicked(
                                TransactionDetailsChartModel(
                                    transaction.category.id,
                                    state.statisticsMenuState.inStatistics ==
                                        StatisticsMenuInStatisticsType.InStatisticsType,
                                ),
                            )
                        },
                    )
                },
            )
        }
    }

    if (showDatePicker.value) {
        DateRangePickerModal(
            onDateRangeSelected = { pairPeriod ->
                onPeriodClick(
                    StatisticsPeriodModel.CUSTOM(
                        pairPeriod.first.toLocalDateTime(),
                        pairPeriod.second.toLocalDateTime(),
                    ),
                )
            },
            onDismiss = { showDatePicker.value = false },
        )
    }
}

@Composable
private fun CollapsingStatisticsContent(
    modifier: Modifier,
    chart: @Composable () -> Unit,
    list: @Composable (Modifier) -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val chartHeightPx = constraints.maxHeight * CHART_HEIGHT_FRACTION
        var chartOffset by rememberSaveable(chartHeightPx) { mutableFloatStateOf(0f) }
        val scrollConnection =
            remember(chartHeightPx) {
                object : NestedScrollConnection {
                    fun consumeScroll(delta: Float): Offset {
                        val previousOffset = chartOffset
                        chartOffset = (chartOffset + delta).coerceIn(-chartHeightPx, 0f)
                        return Offset(0f, chartOffset - previousOffset)
                    }

                    override fun onPreScroll(
                        available: Offset,
                        source: NestedScrollSource,
                    ): Offset = if (available.y < 0f) consumeScroll(available.y) else Offset.Zero

                    override fun onPostScroll(
                        consumed: Offset,
                        available: Offset,
                        source: NestedScrollSource,
                    ): Offset = if (available.y > 0f) consumeScroll(available.y) else Offset.Zero
                }
            }
        Column(Modifier.fillMaxSize().nestedScroll(scrollConnection)) {
            CollapsingStatisticsChart(chartHeightPx, { chartOffset }, chart)
            val collapseFraction = (-chartOffset / chartHeightPx).coerceIn(0f, 1f)
            val listTopPadding = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_small)
            list(Modifier.weight(1f).padding(top = listTopPadding * collapseFraction))
        }
    }
}

@Composable
private fun CollapsingStatisticsChart(
    expandedHeightPx: Float,
    offset: () -> Float,
    content: @Composable () -> Unit,
) {
    Layout(
        modifier = Modifier.fillMaxWidth().clipToBounds(),
        content = content,
    ) { measurables, constraints ->
        val expandedHeight = expandedHeightPx.roundToInt()
        val visibleHeight = (expandedHeightPx + offset()).roundToInt().coerceAtLeast(0)
        val placeable =
            measurables.single().measure(
                Constraints.fixed(constraints.maxWidth, expandedHeight),
            )
        layout(constraints.maxWidth, visibleHeight) {
            placeable.placeWithLayer(0, 0) {
                val fraction = if (expandedHeightPx > 0f) visibleHeight / expandedHeightPx else 0f
                scaleX = fraction
                scaleY = fraction
                alpha = fraction
                translationY = offset() / 2f
            }
        }
    }
}

@Composable
private fun Modifier.statisticsPeriodSwipe(
    periodState: PeriodUiState,
    onPrevClicked: () -> Unit,
    onNextClicked: () -> Unit,
): Modifier {
    val density = LocalDensity.current
    val showPrevArrow = periodState.showPrevArrow
    val showNextArrow = periodState.showNextArrow
    val swipeThreshold =
        with(
            density,
        ) { dimensionResource(com.d9tilov.android.designsystem.R.dimen.statistics_period_swipe_threshold).toPx() }
    return pointerInput(showPrevArrow, showNextArrow, swipeThreshold, onPrevClicked, onNextClicked) {
        var totalDrag = 0f
        detectHorizontalDragGestures(
            onDragEnd = {
                if (abs(totalDrag) >= swipeThreshold) {
                    if (totalDrag > 0 && showPrevArrow) {
                        onPrevClicked()
                    } else if (totalDrag < 0 && showNextArrow) {
                        onNextClicked()
                    }
                }
                totalDrag = 0f
            },
            onHorizontalDrag = { _, dragAmount -> totalDrag += dragAmount },
        )
    }
}

@Composable
private fun StatisticsChartContent(
    modifier: Modifier = Modifier,
    periodState: PeriodUiState,
    pieData: List<Pie>,
    onPrevClicked: () -> Unit,
    onNextClicked: () -> Unit,
) {
    Column(modifier = modifier) {
        Spacer(modifier = Modifier.weight(1f))

        var selectedIndex by remember { mutableIntStateOf(-1) }
        StatisticsChart(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            periodUiState = periodState,
            pieData =
                pieData.mapIndexed { index, pie ->
                    pie.copy(selected = index == selectedIndex)
                },
            { selectedIndex = it },
            onPrevClicked,
            onNextClicked,
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}

private fun getPeriodString(period: StatisticsPeriodModel): String =
    if (period is StatisticsPeriodModel.DAY) {
        period.from.toStandardStringDate()
    } else {
        "${period.from.toStandardStringDate()} - ${period.to.toStandardStringDate()}"
    }

@Composable
fun StatisticsPeriodSelector(
    modifier: Modifier = Modifier,
    state: PeriodUiState,
    onPeriodClick: (period: StatisticsPeriodModel) -> Unit = {},
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    vertical = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_small),
                    horizontal = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_small),
                ),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        for (item: StatisticsPeriodModel in state.periods) {
            ButtonSelector(
                selected = state.selectedPeriod.name == item.name,
                content = { Text(text = stringResource(item.name)) },
                onClick = { onPeriodClick(item) },
            )
        }
    }
}

@Composable
fun StatisticsMenuSelector(
    modifier: Modifier = Modifier,
    state: StatisticsMenuState,
    onClick: (type: StatisticsMenuType) -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        Text(
            text = CurrencyUtils.getCurrencyIcon(state.currency.currencyCode),
            modifier =
                Modifier
                    .size(dimensionResource(R.dimen.statistics_menu_item_icon_size))
                    .clickable { onClick(StatisticsMenuType.CURRENCY) },
            style = MaterialTheme.typography.headlineMedium,
        )
        StatisticMenuIcon(state.transactionType.iconId) { onClick(StatisticsMenuType.TRANSACTION_TYPE) }
        StatisticMenuIcon(state.inStatistics.iconId) { onClick(StatisticsMenuType.STATISTICS) }
    }
}

@Composable
fun StatisticMenuIcon(
    iconId: Int,
    onClick: () -> Unit,
) {
    Icon(
        modifier =
            Modifier
                .size(dimensionResource(R.dimen.statistics_menu_item_icon_size))
                .clickable { onClick() },
        imageVector = ImageVector.vectorResource(iconId),
        tint = Color.Unspecified,
        contentDescription = null,
    )
}

@Composable
fun StatisticsChart(
    modifier: Modifier,
    periodUiState: PeriodUiState,
    pieData: List<Pie>,
    onPieSelected: (Int) -> Unit,
    onPrevClicked: () -> Unit,
    onNextClicked: () -> Unit,
) {
    val floatSpec =
        spring<Float>(
            dampingRatio = .3f,
            stiffness = Spring.StiffnessLow,
        )
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onPrevClicked,
            enabled = periodUiState.showPrevArrow,
            modifier = Modifier.alpha(if (periodUiState.showPrevArrow) 1f else 0f),
        ) {
            Icon(
                imageVector = MoneyManagerIcons.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(dimensionResource(R.dimen.statistics_item_icon_size)),
            )
        }

        val chartModifier =
            Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(top = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_large))
        if (pieData.isEmpty()) {
            EmptyListPlaceholder(
                modifier = chartModifier,
                icon = painterResource(id = MoneyManagerIcons.EmptyStatisticsPlaceholder),
                title = stringResource(id = R.string.statistics_no_data),
            )
        } else {
            PieChart(
                modifier = chartModifier,
                data = pieData,
                onPieClick = {
                    println("${it.label} Clicked")
                    val pieIndex = pieData.indexOf(it)
                    onPieSelected(pieIndex)
                },
                selectedScale = 1.2f,
                spaceDegreeAnimEnterSpec = floatSpec,
                colorAnimEnterSpec = tween(ANIMATION_DURATION),
                scaleAnimEnterSpec = floatSpec,
                colorAnimExitSpec = tween(ANIMATION_DURATION),
                scaleAnimExitSpec = tween(ANIMATION_DURATION),
                spaceDegreeAnimExitSpec = tween(ANIMATION_DURATION),
                selectedPaddingDegree = 0f,
                style =
                    Pie.Style.Stroke(
                        dimensionResource(com.d9tilov.android.designsystem.R.dimen.statistics_pie_stroke_width),
                    ),
            )
        }
        IconButton(
            onClick = onNextClicked,
            enabled = periodUiState.showNextArrow,
            modifier = Modifier.alpha(if (periodUiState.showNextArrow) 1f else 0f),
        ) {
            Icon(
                imageVector = MoneyManagerIcons.ArrowForward,
                contentDescription = "Forward",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(dimensionResource(R.dimen.statistics_item_icon_size)),
            )
        }
    }
}

@Composable
fun StatisticsList(
    modifier: Modifier = Modifier,
    state: DetailsTransactionListState,
    transactionType: StatisticsMenuTransactionType,
    onItemClick: (currency: TransactionChartModel) -> Unit,
) {
    Column(modifier = modifier) {
        val stateList = rememberLazyListState()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text =
                    if (transactionType == StatisticsMenuTransactionType.Expense) {
                        stringResource(R.string.statistics_expense_info_period_title)
                    } else {
                        stringResource(R.string.statistics_income_info_period_title)
                    },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier =
                    Modifier
                        .padding(end = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_small))
                        .alignByBaseline(),
            )
            ComposeCurrencyView(
                modifier = Modifier.alignByBaseline(),
                value = state.amount.value,
                symbol = state.amount.currencySymbol,
                valueStyle = MaterialTheme.typography.headlineSmall,
                symbolStyle = MaterialTheme.typography.labelLarge,
            )
        }

        Spacer(
            modifier = Modifier.height(dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_medium)),
        )
        val bottomInset =
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                LocalBottomBarPadding.current
        LazyColumn(
            modifier = Modifier.weight(1f),
            state = stateList,
            contentPadding = PaddingValues(bottom = bottomInset),
        ) {
            items(items = state.transactions, key = { item -> item.category.id }) { item ->
                TransactionStatisticsItem(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onItemClick(item) },
                    item,
                )
            }
        }
    }
}

@Composable
@Suppress("MagicNumber")
fun TransactionStatisticsItem(
    modifier: Modifier,
    transaction: TransactionChartModel,
) {
    val accentColor = rememberCategoryAccentColor(transaction.category.color)
    val titleColor = rememberCategoryLabelColor(accentColor)
    val progressValue by remember { mutableFloatStateOf(transaction.percent.toFloat()) }
    ConstraintLayout(
        modifier =
            modifier
                .height(dimensionResource(com.d9tilov.android.designsystem.R.dimen.transaction_list_item_height))
                .padding(horizontal = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_medium)),
    ) {
        val (idIcon, idTitle, idSum, progress, idDivider) = createRefs()
        CategoryGlassBadge(
            iconRes = transaction.category.icon,
            accentColor = accentColor,
            compact = true,
            contentDescription = "Transaction",
            modifier =
                Modifier.constrainAs(idIcon) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                },
        )
        ProgressIndicator(
            indicatorProgress = progressValue,
            modifier =
                Modifier
                    .fillMaxWidth(0.4f)
                    .constrainAs(progress) {
                        top.linkTo(idIcon.bottom)
                        bottom.linkTo(parent.bottom)
                        start.linkTo(idIcon.start)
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
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            color = titleColor,
            overflow = TextOverflow.Ellipsis,
        )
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
            Text(
                text = "${transaction.percent.roundTo(PERCENT_FRACTION_DIGITS).withoutTrailingFractionZeros()}${
                    stringResource(
                        com.d9tilov.android.common.android.R.string.percent_sign,
                    )
                }",
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.titleSmall,
            )
        }
        HorizontalDivider(
            modifier =
                Modifier
                    .constrainAs(idDivider) {
                        end.linkTo(parent.end)
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                    },
        )
    }
}

@Preview(showBackground = true)
@Composable
@Suppress("MagicNumber")
fun DefaultCategoryIconGridPreview() {
    MoneyManagerTheme {
        StatisticsScreen(
            Modifier,
            StatisticsUiState(
                chartState =
                    ChartState(
                        pieData = listOf(Pie.EMPTY),
                    ),
                detailsTransactionListState =
                    DetailsTransactionListState(
                        amount = DetailsSpentInPeriodState(),
                        transactions =
                            listOf(
                                TransactionChartModel(
                                    type = TransactionType.EXPENSE,
                                    category =
                                        Category.EMPTY_EXPENSE.copy(
                                            id = 1,
                                            name = "Category1",
                                            icon = MoneyManagerIcons.InStatisticsTransaction,
                                            color = android.R.color.holo_red_dark,
                                        ),
                                    sum = Decimal.TEN.toMoney(CurrencyConstants.DEFAULT_CURRENCY),
                                    percent = Decimal("0.4"),
                                ),
                                TransactionChartModel(
                                    type = TransactionType.EXPENSE,
                                    category =
                                        Category.EMPTY_EXPENSE.copy(
                                            id = 2,
                                            name = "Category2",
                                            icon = MoneyManagerIcons.InStatisticsTransaction,
                                            color = android.R.color.holo_blue_dark,
                                        ),
                                    sum = Decimal.TEN.toMoney(CurrencyConstants.DEFAULT_CURRENCY),
                                    percent = Decimal("0.2"),
                                ),
                                TransactionChartModel(
                                    type = TransactionType.EXPENSE,
                                    category =
                                        Category.EMPTY_EXPENSE.copy(
                                            id = 3,
                                            name = "Category3",
                                            icon = MoneyManagerIcons.InStatisticsTransaction,
                                            color = android.R.color.holo_orange_dark,
                                        ),
                                    sum = Decimal.TEN.toMoney(CurrencyConstants.DEFAULT_CURRENCY),
                                    percent = Decimal("0.2"),
                                ),
                                TransactionChartModel(
                                    type = TransactionType.EXPENSE,
                                    category =
                                        Category.EMPTY_EXPENSE.copy(
                                            id = 4,
                                            name = "Category4",
                                            icon = MoneyManagerIcons.InStatisticsTransaction,
                                            color = android.R.color.holo_orange_dark,
                                        ),
                                    sum = Decimal.TEN.toMoney(CurrencyConstants.DEFAULT_CURRENCY),
                                    percent = Decimal("1.0"),
                                ),
                                TransactionChartModel(
                                    type = TransactionType.EXPENSE,
                                    category =
                                        Category.EMPTY_EXPENSE.copy(
                                            id = 5,
                                            name = "Category5",
                                            icon = MoneyManagerIcons.InStatisticsTransaction,
                                            color = android.R.color.holo_orange_dark,
                                        ),
                                    sum = Decimal.TEN.toMoney(CurrencyConstants.DEFAULT_CURRENCY),
                                    percent = Decimal("0.8"),
                                ),
                                TransactionChartModel(
                                    type = TransactionType.EXPENSE,
                                    category =
                                        Category.EMPTY_EXPENSE.copy(
                                            id = 6,
                                            name = "Category6",
                                            icon = MoneyManagerIcons.InStatisticsTransaction,
                                            color = android.R.color.holo_orange_dark,
                                        ),
                                    sum = Decimal.TEN.toMoney(CurrencyConstants.DEFAULT_CURRENCY),
                                    percent = Decimal("0.7"),
                                ),
                            ),
                    ),
            ),
            onPeriodClick = {},
            onMenuClick = {},
            onTransactionClicked = {},
            onPrevClicked = {},
            onNextClicked = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
@Suppress("MagicNumber")
fun TransactionItemPreview() {
    MoneyManagerTheme {
        TransactionStatisticsItem(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable { },
            TransactionChartModel(
                type = TransactionType.EXPENSE,
                category =
                    Category.EMPTY_EXPENSE.copy(
                        name = "Category1",
                        icon = MoneyManagerIcons.InStatisticsTransaction,
                        color = android.R.color.black,
                    ),
                sum = Decimal.TEN.toMoney(CurrencyConstants.DEFAULT_CURRENCY),
                percent = Decimal("0.2"),
            ),
        )
    }
}
