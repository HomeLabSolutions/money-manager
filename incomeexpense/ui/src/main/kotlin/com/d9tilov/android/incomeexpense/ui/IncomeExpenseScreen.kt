package com.d9tilov.android.incomeexpense.ui

import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.d9tilov.android.category.domain.entity.Category
import com.d9tilov.android.category.domain.entity.Category.Companion.ALL_ITEMS_ID
import com.d9tilov.android.category.domain.entity.CategoryDestination
import com.d9tilov.android.core.constants.CurrencyConstants.ZERO
import com.d9tilov.android.core.model.TransactionType
import com.d9tilov.android.core.utils.KeyPress
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.designsystem.component.CategoryButton
import com.d9tilov.android.designsystem.component.CategoryTile
import com.d9tilov.android.designsystem.component.LocalBottomBarPadding
import com.d9tilov.android.incomeexpense.ui.vm.EditMode
import com.d9tilov.android.incomeexpense.ui.vm.IncomeExpenseScreenState
import com.d9tilov.android.incomeexpense.ui.vm.IncomeExpenseUiState
import com.d9tilov.android.incomeexpense.ui.vm.IncomeExpenseViewModel
import com.d9tilov.android.incomeexpense.ui.vm.ScreenType
import com.d9tilov.android.incomeexpense.ui.vm.ScreenType.EXPENSE
import com.d9tilov.android.incomeexpense.ui.vm.ScreenType.INCOME
import com.d9tilov.android.incomeexpense.ui.vm.SearchStatus
import com.d9tilov.android.incomeexpense.ui.vm.screenTypes
import com.d9tilov.android.incomeexpense.ui.vm.toScreenType
import com.d9tilov.android.transaction.ui.model.TransactionUiModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.launch

@Composable
fun IncomeExpenseRoute(
    viewModel: IncomeExpenseViewModel = metroViewModel(),
    consumeSelectedCategory: () -> Long?,
    consumeSelectedCurrency: () -> String?,
    onTransactionClicked: (TransactionUiModel) -> Unit,
    onCurrencyClicked: (String) -> Unit,
    onAllCategoryClicked: (ScreenType, CategoryDestination) -> Unit,
) {
    val uiState by viewModel.uiStateFlow.collectAsStateWithLifecycle()
    ReportDrawnWhen { uiState is IncomeExpenseScreenState.Ready }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.errorMessageFlow
            .collect { message ->
                Toast
                    .makeText(context, message, Toast.LENGTH_SHORT)
                    .show()
            }
    }
    val view = LocalView.current
    val expenseListState = rememberLazyListState()
    val incomeListState = rememberLazyListState()

    fun addTransaction(categoryId: Long) {
        viewModel.addTransaction(categoryId) { type ->
            val listState = if (type == TransactionType.INCOME) incomeListState else expenseListState
            listState.requestScrollToItem(0)
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        consumeSelectedCategory()?.let(::addTransaction)
        consumeSelectedCurrency()?.let(viewModel::updateCurrencyCode)
    }

    val state = (uiState as? IncomeExpenseScreenState.Ready)?.uiState ?: return
    IncomeExpenseScreen(
        uiState = state,
        expenseListState = expenseListState,
        incomeListState = incomeListState,
        onTransactionClicked = onTransactionClicked,
        onNumberClicked = viewModel::addNumber,
        onCategoryClicked = { addTransaction(it.id) },
        onEditModeChanged = viewModel::updateMode,
        onCurrencyClicked = { onCurrencyClicked(state.price.currencyCode) },
        onAllCategoryClicked = onAllCategoryClicked,
        onDeleteTransactionConfirmClicked = viewModel::deleteTransaction,
        onScreenTypeClicked = viewModel::onTabClicked,
        onSearchQueryChanged = viewModel::updateSearchQuery,
        onSearchOpened = viewModel::onSearchOpened,
        onSearchClosed = viewModel::onSearchClosed,
    )
}

@Composable
fun IncomeExpenseScreen(
    uiState: IncomeExpenseUiState,
    onNumberClicked: (KeyPress) -> Unit,
    onTransactionClicked: (TransactionUiModel) -> Unit,
    onCategoryClicked: (Category) -> Unit,
    onEditModeChanged: (EditMode) -> Unit,
    onCurrencyClicked: () -> Unit,
    onDeleteTransactionConfirmClicked: (TransactionUiModel) -> Unit,
    onAllCategoryClicked: (ScreenType, CategoryDestination) -> Unit,
    onScreenTypeClicked: (ScreenType) -> Unit,
    onSearchQueryChanged: (ScreenType, String) -> Unit = { _, _ -> },
    onSearchOpened: (ScreenType) -> Unit = {},
    onSearchClosed: (ScreenType) -> Unit = {},
    expenseListState: LazyListState = rememberLazyListState(),
    incomeListState: LazyListState = rememberLazyListState(),
) {
    val pagerState =
        rememberPagerState(
            initialPage = 0,
            initialPageOffsetFraction = 0f,
        ) { screenTypes.size }
    val currentListState =
        when (pagerState.currentPage.toScreenType()) {
            EXPENSE -> expenseListState
            INCOME -> incomeListState
        }
    Scaffold(
        modifier = Modifier.testTag("IncomeExpenseReady"),
        floatingActionButton = {
            if (uiState.mode == EditMode.LIST) {
                AnimatedFloatingActionButton(
                    currentListState,
                    onClick = { onEditModeChanged(EditMode.KEYBOARD) },
                )
            }
        },
    ) { paddingValues ->
        HomeTabs(
            expenseListState = expenseListState,
            incomeListState = incomeListState,
            pagerState = pagerState,
            uiState = uiState,
            modifier = Modifier.padding(top = paddingValues.calculateTopPadding()),
            onNumberClicked = onNumberClicked,
            onCategoryClicked = onCategoryClicked,
            onKeyboardClicked = { onEditModeChanged(EditMode.LIST) },
            onCurrencyClicked = onCurrencyClicked,
            onAllCategoryClicked = onAllCategoryClicked,
            onTransactionClicked = onTransactionClicked,
            onDeleteTransactionConfirmClicked = onDeleteTransactionConfirmClicked,
            onScreenTypeClicked = onScreenTypeClicked,
            onSearchQueryChanged = onSearchQueryChanged,
            onSearchOpened = onSearchOpened,
            onSearchClosed = onSearchClosed,
        )
    }
}

@Composable
fun LazyListState.isScrollingUp(): Boolean {
    var prevIndex by remember(this) { mutableIntStateOf(firstVisibleItemIndex) }
    var prevScrollOffset by remember(this) { mutableIntStateOf(firstVisibleItemScrollOffset) }
    return remember(this) {
        derivedStateOf {
            if (prevIndex != firstVisibleItemIndex) {
                prevIndex > firstVisibleItemIndex
            } else {
                prevScrollOffset >= firstVisibleItemScrollOffset
            }.also {
                prevIndex = firstVisibleItemIndex
                prevScrollOffset = firstVisibleItemScrollOffset
            }
        }
    }.value
}

@Composable
fun AnimatedFloatingActionButton(
    listState: LazyListState,
    onClick: () -> Unit,
) {
    AnimatedVisibility(
        visible = listState.isScrollingUp(),
        enter = scaleIn(),
        exit = scaleOut(),
    ) {
        FloatingActionButton(
            onClick = onClick,
            modifier = Modifier.padding(bottom = LocalBottomBarPadding.current),
            containerColor = MaterialTheme.colorScheme.secondary,
        ) {
            Icon(
                imageVector = MoneyManagerIcons.AddCircle,
                contentDescription = "Add transaction",
                tint = MaterialTheme.colorScheme.onSecondary,
            )
        }
    }
}

@Composable
fun HomeTabs(
    expenseListState: LazyListState,
    incomeListState: LazyListState,
    pagerState: PagerState,
    uiState: IncomeExpenseUiState,
    modifier: Modifier,
    onTransactionClicked: (TransactionUiModel) -> Unit,
    onNumberClicked: (KeyPress) -> Unit,
    onCategoryClicked: (Category) -> Unit,
    onKeyboardClicked: () -> Unit,
    onCurrencyClicked: () -> Unit,
    onDeleteTransactionConfirmClicked: (TransactionUiModel) -> Unit,
    onAllCategoryClicked: (ScreenType, CategoryDestination) -> Unit,
    onScreenTypeClicked: (ScreenType) -> Unit,
    onSearchQueryChanged: (ScreenType, String) -> Unit = { _, _ -> },
    onSearchOpened: (ScreenType) -> Unit = {},
    onSearchClosed: (ScreenType) -> Unit = {},
) {
    val focusManager = LocalFocusManager.current
    val closeSearch: (ScreenType) -> Unit = { screenType ->
        focusManager.clearFocus()
        onSearchClosed(screenType)
    }
    HomeTransactionSearchBackHandler(pagerState, uiState, closeSearch)
    Column(modifier = modifier.fillMaxSize()) {
        HomeTabRow(pagerState, onScreenTypeClicked)
        if (uiState.mode == EditMode.KEYBOARD) {
            MainPriceInput(
                price = uiState.price,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_large),
                            vertical = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_small),
                        ),
                onCurrencyClicked = onCurrencyClicked,
            )
        }
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { tabIndex: Int ->
            if (uiState.mode == EditMode.KEYBOARD) {
                HomeKeyboardPage(uiState, tabIndex.toScreenType(), onCategoryClicked, onAllCategoryClicked)
            } else {
                val screenType = tabIndex.toScreenType()
                HomeTransactionPage(
                    uiState = uiState,
                    screenType = screenType,
                    listState = if (screenType == INCOME) incomeListState else expenseListState,
                    onTransactionClicked = onTransactionClicked,
                    onDeleteTransactionConfirmClicked = onDeleteTransactionConfirmClicked,
                    onSearchQueryChanged = { query -> onSearchQueryChanged(screenType, query) },
                    onSearchOpened = { onSearchOpened(screenType) },
                    onSearchClosed = { closeSearch(screenType) },
                )
            }
        }
        if (uiState.mode == EditMode.KEYBOARD) {
            KeyBoardLayout(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = LocalBottomBarPadding.current),
                onNumberClicked = onNumberClicked,
                onKeyboardClicked = onKeyboardClicked,
            )
        }
    }
}

@Composable
private fun HomeTransactionSearchBackHandler(
    pagerState: PagerState,
    uiState: IncomeExpenseUiState,
    onSearchClosed: (ScreenType) -> Unit,
) {
    val screenType = pagerState.currentPage.toScreenType()
    val searchState =
        when (screenType) {
            EXPENSE -> uiState.expenseUiState.searchState
            INCOME -> uiState.incomeUiState.searchState
        }
    BackHandler(enabled = uiState.mode == EditMode.LIST && searchState.status == SearchStatus.OPEN) {
        onSearchClosed(screenType)
    }
}

@Composable
private fun HomeTransactionPage(
    uiState: IncomeExpenseUiState,
    screenType: ScreenType,
    listState: LazyListState,
    onTransactionClicked: (TransactionUiModel) -> Unit,
    onDeleteTransactionConfirmClicked: (TransactionUiModel) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onSearchOpened: () -> Unit,
    onSearchClosed: () -> Unit,
) {
    val transactions =
        when (screenType) {
            INCOME -> uiState.incomeUiState.incomeTransactions
            EXPENSE -> uiState.expenseUiState.expenseTransactions
        }
    val searchState =
        when (screenType) {
            INCOME -> uiState.incomeUiState.searchState
            EXPENSE -> uiState.expenseUiState.searchState
        }
    TransactionListLayout(
        listState = listState,
        modifier = Modifier.fillMaxSize(),
        transactions = transactions,
        screenType = screenType,
        onTransactionClicked = onTransactionClicked,
        onDeleteTransactionConfirmClicked = onDeleteTransactionConfirmClicked,
        searchState = searchState,
        onSearchQueryChanged = onSearchQueryChanged,
        onSearchOpened = onSearchOpened,
        onSearchClosed = onSearchClosed,
    )
}

@Composable
private fun HomeTabRow(
    pagerState: PagerState,
    onScreenTypeClicked: (ScreenType) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    PrimaryTabRow(
        selectedTabIndex = pagerState.currentPage,
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.background,
        indicator = {
            HomeTabIndicator(
                Modifier.tabIndicatorOffset(pagerState.currentPage),
            )
        },
    ) {
        screenTypes.forEachIndexed { index, type ->
            Tab(
                selected = pagerState.currentPage == index,
                onClick = {
                    val screenType = index.toScreenType()
                    onScreenTypeClicked(screenType)
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                },
                text = {
                    Text(
                        text =
                            when (type) {
                                EXPENSE -> stringResource(R.string.tab_expense)
                                INCOME -> stringResource(R.string.tab_income)
                            },
                    )
                },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
            )
        }
    }
}

@Composable
private fun HomeKeyboardPage(
    uiState: IncomeExpenseUiState,
    screenType: ScreenType,
    onCategoryClicked: (Category) -> Unit,
    onAllCategoryClicked: (ScreenType, CategoryDestination) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            val infoModifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_large))
            when (screenType) {
                INCOME -> uiState.incomeUiState.incomeInfo?.let { info -> IncomeInfoBlock(infoModifier, info) }
                EXPENSE -> uiState.expenseUiState.expenseInfo?.let { info -> ExpenseInfoBlock(infoModifier, info) }
            }
        }
        CategoryListLayout(
            categoryList =
                when (screenType) {
                    INCOME -> uiState.incomeUiState.incomeCategoryList
                    EXPENSE -> uiState.expenseUiState.expenseCategoryList
                },
            modifier = Modifier.fillMaxWidth(),
            onItemClicked = onCategoryClicked,
            onAllCategoryClicked = {
                onAllCategoryClicked(
                    screenType,
                    if (uiState.price.value == ZERO) {
                        CategoryDestination.MAIN_SCREEN
                    } else {
                        CategoryDestination.MAIN_WITH_SUM_SCREEN
                    },
                )
            },
        )
    }
}

@Composable
fun HomeTabIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Spacer(
        modifier
            .padding(horizontal = dimensionResource(R.dimen.home_tab_indicator_horizontal_padding))
            .height(dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_extra_small))
            .background(color, RoundedCornerShape(topStartPercent = 100, topEndPercent = 100)),
    )
}

private const val CATEGORY_ROW_COUNT = 2

@Composable
fun CategoryListLayout(
    categoryList: List<Category>,
    modifier: Modifier,
    onItemClicked: (Category) -> Unit,
    onAllCategoryClicked: () -> Unit,
) {
    val spacing = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_small)
    val verticalPadding = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_intermediate)
    LazyRow(
        modifier = modifier,
        contentPadding =
            PaddingValues(
                horizontal = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_medium),
                vertical = verticalPadding,
            ),
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        items(categoryList.chunked(CATEGORY_ROW_COUNT), key = { it.first().id }) { categories ->
            Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                categories.forEach { category ->
                    HomeCategoryItem(category, onItemClicked, onAllCategoryClicked)
                }
            }
        }
    }
}

@Composable
private fun HomeCategoryItem(
    category: Category,
    onItemClicked: (Category) -> Unit,
    onAllCategoryClicked: () -> Unit,
) {
    val isAll = category.id == ALL_ITEMS_ID
    CategoryButton(
        modifier = Modifier.width(dimensionResource(R.dimen.category_item_width)),
        onClick = { if (isAll) onAllCategoryClicked() else onItemClicked(category) },
    ) {
        CategoryTile(
            iconRes = category.icon,
            accentColor = if (isAll) MaterialTheme.colorScheme.primary else colorResource(category.color),
            label = if (isAll) stringResource(R.string.category_all) else category.name,
            modifier = Modifier.padding(dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_tiny)),
        )
    }
}
