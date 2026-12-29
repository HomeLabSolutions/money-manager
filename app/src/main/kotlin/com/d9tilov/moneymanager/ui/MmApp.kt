package com.d9tilov.moneymanager.ui

import android.Manifest
import androidx.annotation.RequiresPermission
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import com.d9tilov.android.common.android.ui.permissions.PermissionBox
import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.utils.CurrencyUtils
import com.d9tilov.android.designsystem.SimpleDialog
import com.d9tilov.android.designsystem.component.LocalBottomBarPadding
import com.d9tilov.android.designsystem.component.MmBackground
import com.d9tilov.android.designsystem.component.MmBottomBarItem
import com.d9tilov.android.designsystem.component.MmFloatingBottomBar
import com.d9tilov.android.designsystem.component.mmNavigationBackdropSource
import com.d9tilov.android.designsystem.component.rememberMmNavigationBackdrop
import com.d9tilov.moneymanager.R
import com.d9tilov.moneymanager.home.LocationCurrencyState
import com.d9tilov.moneymanager.navigation.MmNavHost
import com.d9tilov.moneymanager.navigation.TopLevelDestination
import com.d9tilov.android.designsystem.R as DesignSystemR

@Composable
@RequiresPermission(anyOf = [Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION])
fun MmApp(
    windowSizeClass: WindowSizeClass,
    appState: MmAppState = rememberMmAppState(windowSizeClass = windowSizeClass),
    locationCurrencyState: LocationCurrencyState,
    onLocationRequest: (permissions: List<String>) -> Unit,
    onDismissClicked: (currencyCode: String?) -> Unit,
    onConfirmClicked: (currencyCode: String?) -> Unit,
) {
    val snackBarHostState = remember { SnackbarHostState() }
    val navigationBackdrop = rememberMmNavigationBackdrop()
    val showBottomBar = appState.shouldShowBottomBar
    val bottomBarItems =
        remember(appState.topLevelDestinations) {
            appState.topLevelDestinations.map { destination ->
                MmBottomBarItem(
                    icon = destination.unselectedIcon,
                    selectedIcon = destination.selectedIcon,
                    labelRes = destination.iconTextId,
                )
            }
        }
    val selectedBottomBarIndex =
        appState.topLevelDestinations.indexOfFirst { destination ->
            appState.currentDestination.isTopLevelDestinationInHierarchy(destination)
        }
    val floatingBarClearance =
        dimensionResource(DesignSystemR.dimen.navigation_bar_height) +
            dimensionResource(DesignSystemR.dimen.padding_intermediate) +
            dimensionResource(DesignSystemR.dimen.padding_small)
    val zeroDp = dimensionResource(DesignSystemR.dimen.dimension_zero)
    val rootBottomBarPadding = if (appState.isCompactWidth) floatingBarClearance else zeroDp
    val snackbarBottomPadding by animateDpAsState(
        targetValue = if (showBottomBar) floatingBarClearance else zeroDp,
        label = "snackbar_bottom_padding",
    )

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
    ) {
        MmBackground(modifier = Modifier.mmNavigationBackdropSource(navigationBackdrop)) {
            Scaffold(
                contentColor = MaterialTheme.colorScheme.onBackground,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackBarHostState,
                        modifier =
                            Modifier
                                .navigationBarsPadding()
                                .padding(bottom = snackbarBottomPadding),
                    )
                },
            ) { padding ->
                CompositionLocalProvider(LocalBottomBarPadding provides rootBottomBarPadding) {
                    Row(
                        Modifier
                            .fillMaxSize()
                            .consumeWindowInsets(padding)
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Horizontal,
                                ),
                            ),
                    ) {
                        Column(Modifier.fillMaxSize()) {
                            MmNavHost(
                                appState = appState,
                                onShowSnackBar = { message, action ->
                                    showAppSnackBar(snackBarHostState, message, action)
                                },
                            )
                        }
                    }
                    MmAppDialogs(
                        locationCurrencyState = locationCurrencyState,
                        onLocationRequest = onLocationRequest,
                        onDismissClicked = onDismissClicked,
                        onConfirmClicked = onConfirmClicked,
                    )
                }
            }
        }
        MmFloatingBottomBar(
            visible = showBottomBar,
            items = bottomBarItems,
            selectedIndex = selectedBottomBarIndex,
            onItemClick = { index -> appState.navigateToTopLevelDestination(appState.topLevelDestinations[index]) },
            backdrop = navigationBackdrop,
            modifier = Modifier.align(Alignment.BottomCenter),
            barModifier = Modifier.testTag("MmBottomBar"),
        )
    }
}

@Composable
@RequiresPermission(anyOf = [Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION])
private fun MmAppDialogs(
    locationCurrencyState: LocationCurrencyState,
    onLocationRequest: (permissions: List<String>) -> Unit,
    onDismissClicked: (currencyCode: String?) -> Unit,
    onConfirmClicked: (currencyCode: String?) -> Unit,
) {
    val currencyCode = locationCurrencyState.currencyCode
    val currencyLabel = "$currencyCode ${CurrencyUtils.getCurrencyIcon(currencyCode ?: DEFAULT_CURRENCY.code)}"
    SimpleDialog(
        show = locationCurrencyState.showDialog,
        title = stringResource(R.string.location_currency_dialog_title),
        subtitle = stringResource(R.string.location_currency_dialog_subtitle, currencyLabel),
        dismissButton = stringResource(com.d9tilov.android.common.android.R.string.dismiss),
        confirmButton = stringResource(com.d9tilov.android.common.android.R.string.change),
        onConfirm = { onConfirmClicked(currencyCode) },
        onDismiss = { onDismissClicked(currencyCode) },
    )
    PermissionBox(
        permissions = listOf(Manifest.permission.ACCESS_COARSE_LOCATION),
        requiredPermissions = listOf(Manifest.permission.ACCESS_COARSE_LOCATION),
        permissionTitle = stringResource(R.string.permissions_location),
        permissionExplanation = stringResource(R.string.permissions_location_explanation),
        content = { permissions ->
            LaunchedEffect(permissions) { onLocationRequest(permissions) }
        },
    )
}

private suspend fun showAppSnackBar(
    snackBarHostState: SnackbarHostState,
    message: String,
    action: String?,
): Boolean {
    val duration = if (action != null) SnackbarDuration.Indefinite else SnackbarDuration.Short
    return snackBarHostState.showSnackbar(
        message = message,
        actionLabel = action,
        duration = duration,
    ) == SnackbarResult.ActionPerformed
}

private fun NavDestination?.isTopLevelDestinationInHierarchy(destination: TopLevelDestination) =
    this?.hierarchy?.any {
        it.route?.contains(destination.name, true) ?: false
    } ?: false
