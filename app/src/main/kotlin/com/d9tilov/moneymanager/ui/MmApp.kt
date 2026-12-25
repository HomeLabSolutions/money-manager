package com.d9tilov.moneymanager.ui

import android.Manifest
import androidx.annotation.RequiresPermission
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import com.d9tilov.android.common.android.ui.permissions.PermissionBox
import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.utils.CurrencyUtils
import com.d9tilov.android.designsystem.SimpleDialog
import com.d9tilov.android.designsystem.component.LocalBottomBarPadding
import com.d9tilov.android.designsystem.component.MmBackground
import com.d9tilov.android.designsystem.component.MmNavigationBackdrop
import com.d9tilov.android.designsystem.component.MmNavigationBar
import com.d9tilov.android.designsystem.component.MmNavigationBarItem
import com.d9tilov.android.designsystem.component.mmNavigationBackdropSource
import com.d9tilov.android.designsystem.component.rememberMmNavigationBackdrop
import com.d9tilov.moneymanager.R
import com.d9tilov.moneymanager.home.LocationCurrencyState
import com.d9tilov.moneymanager.navigation.MmNavHost
import com.d9tilov.moneymanager.navigation.TopLevelDestination
import com.d9tilov.android.designsystem.R as DesignSystemR

private const val BOTTOM_BAR_FADE_DURATION_MS = 200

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
        MmFloatingBottomBarOverlay(
            visible = showBottomBar,
            destinations = appState.topLevelDestinations,
            onNavigateToDestination = appState::navigateToTopLevelDestination,
            currentDestination = appState.currentDestination,
            backdrop = navigationBackdrop,
            modifier = Modifier.align(Alignment.BottomCenter),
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

@Composable
private fun MmFloatingBottomBarOverlay(
    visible: Boolean,
    destinations: List<TopLevelDestination>,
    onNavigateToDestination: (TopLevelDestination) -> Unit,
    currentDestination: NavDestination?,
    backdrop: MmNavigationBackdrop,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter =
            slideInVertically(
                initialOffsetY = { fullHeight -> fullHeight },
                animationSpec =
                    spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
            ) + fadeIn(animationSpec = tween(durationMillis = BOTTOM_BAR_FADE_DURATION_MS)),
        exit =
            slideOutVertically(
                targetOffsetY = { fullHeight -> fullHeight },
                animationSpec = tween(durationMillis = BOTTOM_BAR_FADE_DURATION_MS),
            ) + fadeOut(animationSpec = tween(durationMillis = BOTTOM_BAR_FADE_DURATION_MS)),
        content = {
            MmBottomBar(
                destinations = destinations,
                onNavigateToDestination = onNavigateToDestination,
                currentDestination = currentDestination,
                backdrop = backdrop,
                modifier = Modifier.testTag("MmBottomBar"),
            )
        },
    )
}

@Composable
private fun MmBottomBar(
    destinations: List<TopLevelDestination>,
    onNavigateToDestination: (TopLevelDestination) -> Unit,
    currentDestination: NavDestination?,
    backdrop: MmNavigationBackdrop,
    modifier: Modifier = Modifier,
) {
    val currentIndex =
        destinations.indexOfFirst { destination ->
            currentDestination.isTopLevelDestinationInHierarchy(destination)
        }
    var selectedItemIndex by remember {
        mutableIntStateOf(if (currentIndex >= 0) currentIndex else 0)
    }
    if (currentIndex >= 0) {
        selectedItemIndex = currentIndex
    }
    MmNavigationBar(
        modifier = modifier,
        selectedItemIndex = selectedItemIndex,
        itemCount = destinations.size,
        backdrop = backdrop,
        content = {
            destinations.forEachIndexed { index, destination ->
                MmNavigationBarItem(
                    selected = index == selectedItemIndex,
                    onClick = { onNavigateToDestination(destination) },
                    icon = {
                        Icon(
                            imageVector = destination.unselectedIcon,
                            contentDescription = null,
                        )
                    },
                    selectedIcon = {
                        Icon(
                            imageVector = destination.selectedIcon,
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(destination.iconTextId),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    alwaysShowLabel = false,
                    modifier = Modifier,
                )
            }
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
