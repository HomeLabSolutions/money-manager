package com.d9tilov.android.currency.ui.navigation

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.d9tilov.android.currency.domain.model.CurrencyArgs.CURRENCY_CODE_ARGS
import com.d9tilov.android.currency.domain.model.CurrencyArgs.CURRENCY_FIELD_ARGS
import com.d9tilov.android.currency.ui.CurrencyListRoute

const val CURRENCY_LIST_NAVIGATION_ROUTE = "currency_list_route"

internal sealed class CurrencyArgs {
    data class CurrencyScreenArgs(
        val currencyCode: String?,
    ) {
        constructor(savedStateHandle: SavedStateHandle) :
            this(savedStateHandle.get(CURRENCY_CODE_ARGS) as? String)
    }
}

fun NavGraphBuilder.currencyScreen(navController: NavController) {
    composable(
        route =
            "$CURRENCY_LIST_NAVIGATION_ROUTE?" +
                "$CURRENCY_CODE_ARGS={$CURRENCY_CODE_ARGS}&" +
                "$CURRENCY_FIELD_ARGS={$CURRENCY_FIELD_ARGS}",
        arguments =
            listOf(
                navArgument(CURRENCY_CODE_ARGS) {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument(CURRENCY_FIELD_ARGS) {
                    type = NavType.StringType
                    nullable = true
                },
            ),
    ) { entry ->
        val field = entry.arguments?.getString(CURRENCY_FIELD_ARGS)
        CurrencyListRoute(
            clickBack = navController::popBackStack,
            onChooseCurrency = { code ->
                navController.previousBackStackEntry?.savedStateHandle?.set(CURRENCY_CODE_ARGS, code)
                navController.previousBackStackEntry?.savedStateHandle?.set(CURRENCY_FIELD_ARGS, field)
                navController.popBackStack()
            },
        )
    }
}

fun NavController.navigateToCurrencyListScreen(
    currencyCode: String? = null,
    currencyField: String? = null,
    navOptions: NavOptions? = null,
) {
    val query =
        listOfNotNull(
            currencyCode?.let { "$CURRENCY_CODE_ARGS=$it" },
            currencyField?.let { "$CURRENCY_FIELD_ARGS=$it" },
        ).joinToString("&")
    this.navigate("$CURRENCY_LIST_NAVIGATION_ROUTE?$query", navOptions)
}
