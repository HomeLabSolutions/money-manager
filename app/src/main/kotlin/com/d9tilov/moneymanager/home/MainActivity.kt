package com.d9tilov.moneymanager.home

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.d9tilov.android.designsystem.theme.MoneyManagerTheme
import com.d9tilov.moneymanager.App
import com.d9tilov.moneymanager.prepopulate.PrepopulateScreen
import com.d9tilov.moneymanager.ui.MmApp
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
class MainActivity : ComponentActivity() {
    private val metroViewModelFactory by lazy { (application as App).appGraph.metroViewModelFactory }

    override val defaultViewModelProviderFactory: ViewModelProvider.Factory
        get() = metroViewModelFactory

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        var uiState: MainActivityUiState by mutableStateOf(MainActivityUiState.Loading)
        val logoutHandler = (application as App).appGraph.logoutHandler
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                logoutHandler.restartRequests.collect { request ->
                    if (request.complete(lifecycleScope.coroutineContext.job)) {
                        startActivity(Intent.makeRestartActivityTask(componentName))
                    }
                }
            }
        }
        lifecycleScope.launch {
            logoutHandler.awaitLogout()
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiStateFlow.collectLatest { state ->
                    uiState = state
                }
            }
        }

        openScreen { uiState }

        // Keep the splash screen on-screen until the UI state is loaded. This condition is
        // evaluated each time the app needs to be redrawn so it should be fast to avoid blocking
        // the UI.
        splashScreen.setKeepOnScreenCondition {
            // Android can finish the old Activity after the replacement draws its first frame.
            uiState is MainActivityUiState.Loading && !logoutHandler.isLoggingOut
        }
    }

    @SuppressLint("MissingPermission")
    private fun openScreen(state: () -> MainActivityUiState) {
        // Turn off the decor fitting system windows, which allows us to handle insets,
        // including IME animations, and go edge-to-edge
        // This also sets up the initial system bar style based on the platform theme
        setContent {
            CompositionLocalProvider(LocalMetroViewModelFactory provides metroViewModelFactory) {
                val darkTheme = isSystemInDarkTheme()

                // Update the edge to edge configuration to match the theme
                // This is the same parameters as the default enableEdgeToEdge call, but we manually
                // resolve whether or not to show dark theme using uiState, since it can be different
                // than the configuration's dark theme value based on the user preference.
                DisposableEffect(darkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle =
                            SystemBarStyle.auto(
                                Color.TRANSPARENT,
                                Color.TRANSPARENT,
                            ) { darkTheme },
                        navigationBarStyle =
                            SystemBarStyle.auto(
                                lightScrim,
                                darkScrim,
                            ) { darkTheme },
                    )
                    onDispose {}
                }

                MoneyManagerTheme(darkTheme = darkTheme) {
                    when (val currentState = state()) {
                        is MainActivityUiState.Success.Main -> {
                            MmApp(
                                windowSizeClass = calculateWindowSizeClass(this),
                                locationCurrencyState = currentState.locationCurrencyState,
                                onLocationRequest = { viewModel.onLocationRequest(it) },
                                onConfirmClicked = { viewModel.updateCurrency(it) },
                                onDismissClicked = { viewModel.updateLocalCurrency(it) },
                            )
                        }

                        is MainActivityUiState.Success.Prepopulate -> {
                            PrepopulateScreen()
                        }

                        is MainActivityUiState.Success.Auth -> {
                            SignInScreen(
                                onSignInSuccess = {
                                    viewModel.setToLoadingState()
                                    viewModel.updateData()
                                },
                            )
                        }

                        is MainActivityUiState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Suppress("MagicNumber")
private val lightScrim = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)

@Suppress("MagicNumber")
private val darkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
