package com.d9tilov.moneymanager.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.moneymanager.R

enum class TopLevelDestination(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val iconTextId: Int,
) {
    INCOME_EXPENSE(
        selectedIcon = MoneyManagerIcons.FormatList,
        unselectedIcon = MoneyManagerIcons.FormatList,
        iconTextId = R.string.bottom_menu_income_expense,
    ),
    STATISTICS(
        selectedIcon = MoneyManagerIcons.Chart,
        unselectedIcon = MoneyManagerIcons.Chart,
        iconTextId = R.string.bottom_menu_chart,
    ),
    INSIGHTS(
        selectedIcon = MoneyManagerIcons.Insights,
        unselectedIcon = MoneyManagerIcons.Insights,
        iconTextId = R.string.bottom_menu_insights,
    ),
    PROFILE(
        selectedIcon = MoneyManagerIcons.Profile,
        unselectedIcon = MoneyManagerIcons.Profile,
        iconTextId = R.string.bottom_menu_profile,
    ),
}
