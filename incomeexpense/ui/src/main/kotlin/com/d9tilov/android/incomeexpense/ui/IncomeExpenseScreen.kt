package com.d9tilov.android.incomeexpense.ui

import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.d9tilov.android.category.domain.entity.Category
import com.d9tilov.android.category.domain.entity.Category.Companion.ALL_ITEMS_ID
import com.d9tilov.android.category.domain.entity.CategoryDestination
import com.d9tilov.android.core.constants.CurrencyConstants.ZERO
import com.d9tilov.android.core.utils.KeyPress
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.designsystem.component.CategoryGlassBadge
import com.d9tilov.android.designsystem.component.LocalBottomBarPadding
import com.d9tilov.android.designsystem.component.rememberCategoryAccentColor
import com.d9tilov.android.designsystem.component.rememberCategoryLabelColor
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
    when (val state = uiState) {
        IncomeExpenseScreenState.Loading -> {}

        is IncomeExpenseScreenState.Ready -> {
            IncomeExpenseContent(
                uiState = state.uiState,
                viewModel = viewModel,
                onTransactionClicked = onTransactionClicked,
                onCurrencyClicked = onCurrencyClicked,
                onAllCategoryClicked = onAllCategoryClicked,
            )
        }
    }
}

@Composable
private fun IncomeExpenseContent(
    uiState: IncomeExpenseUiState,
    viewModel: IncomeExpenseViewModel,
    onTransactionClicked: (TransactionUiModel) -> Unit,
    onCurrencyClicked: (String) -> Unit,
    onAllCategoryClicked: (ScreenType, CategoryDestination) -> Unit,
) {
    val view = LocalView.current
    IncomeExpenseScreen(
        uiState = uiState,
        onTransactionClicked = onTransactionClicked,
        onNumberClicked = { viewModel.addNumber(it) },
        onCategoryClicked = { category ->
            viewModel.addTransaction(category.id) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }
        },
        onEditModeChanged = { mode -> viewModel.updateMode(mode) },
        onCurrencyClicked = { onCurrencyClicked(uiState.price.currencyCode) },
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
) {
    val expenseListState = rememberLazyListState()
    val incomeListState = rememberLazyListState()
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
private const val CATEGORY_PRESSED_SCALE = 0.91f

@Composable
fun CategoryListLayout(
    categoryList: List<Category>,
    modifier: Modifier,
    onItemClicked: (Category) -> Unit,
    onAllCategoryClicked: () -> Unit,
) {
    val horizontalSpacing = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_small)
    val verticalPadding = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_intermediate)
    LazyRow(
        modifier = modifier,
        contentPadding =
            PaddingValues(
                start = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_medium),
                top = verticalPadding,
                end = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_medium),
                bottom = verticalPadding,
            ),
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
    ) {
        items(categoryList.chunked(CATEGORY_ROW_COUNT), key = { it.first().id }) { categories ->
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_small)),
            ) {
                categories.forEach { category ->
                    HomeCategoryItem(
                        category = category,
                        onClick = {
                            if (category.id == ALL_ITEMS_ID) {
                                onAllCategoryClicked()
                            } else {
                                onItemClicked(category)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeCategoryItem(
    category: Category,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) CATEGORY_PRESSED_SCALE else 1f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "category_item_scale",
    )
    val accentColor =
        if (category.id == ALL_ITEMS_ID) {
            MaterialTheme.colorScheme.primary
        } else {
            rememberCategoryAccentColor(category.color)
        }
    val tileCorner =
        RoundedCornerShape(
            dimensionResource(com.d9tilov.android.designsystem.R.dimen.category_glass_badge_corner_radius),
        )
    val labelText =
        if (category.id == ALL_ITEMS_ID) stringResource(R.string.category_all) else category.name
    val labelColor = rememberCategoryLabelColor(accentColor)

    Column(
        modifier =
            Modifier
                .width(dimensionResource(R.dimen.category_item_width))
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(tileCorner)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                ).padding(dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_tiny)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CategoryGlassBadge(
            iconRes = category.icon,
            accentColor = accentColor,
            isPressed = isPressed,
        )
        Spacer(
            modifier =
                Modifier.height(
                    dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_extra_small),
                ),
        )
        Text(
            text = labelText,
            color = labelColor,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
