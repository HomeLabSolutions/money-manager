package com.d9tilov.moneymanager.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.incomeexpense.navigation.INCOME_EXPENSE_NAVIGATION_ROUTE
import com.d9tilov.android.insights.presentation.navigation.INSIGHTS_NAVIGATION_ROUTE
import com.d9tilov.android.profile.ui.navigation.PROFILE_NAVIGATION_ROUTE
import com.d9tilov.android.statistics.ui.navigation.STATISTICS_NAVIGATION_ROUTE
import com.d9tilov.moneymanager.R

enum class TopLevelDestination(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val iconTextId: Int,
    val route: String,
) {
    INCOME_EXPENSE(
        selectedIcon = MoneyManagerIcons.FormatList,
        unselectedIcon = MoneyManagerIcons.FormatList,
        iconTextId = R.string.bottom_menu_income_expense,
        route = INCOME_EXPENSE_NAVIGATION_ROUTE,
    ),
    STATISTICS(
        selectedIcon = MoneyManagerIcons.Chart,
        unselectedIcon = MoneyManagerIcons.Chart,
        iconTextId = R.string.bottom_menu_chart,
        route = STATISTICS_NAVIGATION_ROUTE,
    ),
    INSIGHTS(
        selectedIcon = MoneyManagerIcons.Insights,
        unselectedIcon = MoneyManagerIcons.Insights,
        iconTextId = R.string.bottom_menu_insights,
        route = INSIGHTS_NAVIGATION_ROUTE,
    ),
    PROFILE(
        selectedIcon = MoneyManagerIcons.Profile,
        unselectedIcon = MoneyManagerIcons.Profile,
        iconTextId = R.string.bottom_menu_profile,
        route = PROFILE_NAVIGATION_ROUTE,
    ),
}
