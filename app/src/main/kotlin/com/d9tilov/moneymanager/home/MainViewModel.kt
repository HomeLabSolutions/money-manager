package com.d9tilov.moneymanager.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.d9tilov.android.analytics.domain.AnalyticsSender
import com.d9tilov.android.analytics.model.AnalyticsEvent
import com.d9tilov.android.analytics.model.AnalyticsParams
import com.d9tilov.android.common.android.location.LocationProvider
import com.d9tilov.android.core.constants.DataConstants.TAG
import com.d9tilov.android.core.constants.DiConstants.DISPATCHER_IO
import com.d9tilov.android.currency.domain.contract.CurrencyInteractor
import com.d9tilov.android.currency.domain.contract.GeocodingInteractor
import com.d9tilov.android.currency.observer.contract.CurrencyUpdateObserver
import com.d9tilov.android.datastore.PreferencesStore
import com.d9tilov.android.places.domain.model.LocationData
import com.d9tilov.android.user.data.impl.mapper.toDataModel
import com.d9tilov.android.user.domain.contract.UserInteractor
import com.d9tilov.android.widget.domain.contract.SpendingWidgetStateObserver
import com.d9tilov.moneymanager.account.PrepareAccountInteractor
import com.google.firebase.auth.FirebaseAuth
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

@ViewModelKey
@ContributesIntoMap(AppScope::class, binding<ViewModel>())
@Inject
class MainViewModel(
    @param:Named(DISPATCHER_IO) private val ioDispatcher: CoroutineDispatcher,
    private val analyticsSender: AnalyticsSender,
    private val preferencesStore: PreferencesStore,
    private val prepareAccountInteractor: PrepareAccountInteractor,
    private val userInteractor: Lazy<UserInteractor>,
    private val spendingWidgetStateObserver: SpendingWidgetStateObserver,
    private val currencyUpdateObserver: Lazy<CurrencyUpdateObserver>,
    private val currencyInteractor: Lazy<CurrencyInteractor>,
    private val geocodingInteractor: Lazy<GeocodingInteractor>,
    private val locationProvider: Lazy<LocationProvider>,
) : ViewModel() {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val updateCurrencyExceptionHandler =
        CoroutineExceptionHandler { _, exception ->
            Timber.tag(TAG).d("Unable to update currency: $exception")
        }

    private val uiState: MutableStateFlow<MainActivityUiState> =
        MutableStateFlow(MainActivityUiState.Loading)
    private val localCurrencyState = MutableStateFlow(LocationCurrencyState())
    val uiStateFlow: StateFlow<MainActivityUiState> = uiState

    private val restoreFailureEvents = Channel<Unit>(Channel.CONFLATED)
    val restoreFailures = restoreFailureEvents.receiveAsFlow()

    init {
        viewModelScope.launch {
            preferencesStore.uid
                .distinctUntilChanged()
                .collectLatest { uid ->
                    val state = loadSession(uid)
                    if (state == null) {
                        auth.signOut()
                        restoreFailureEvents.trySend(Unit)
                        preferencesStore.clearUid()
                    } else {
                        uiState.value = state
                    }
                }
        }
    }

    private suspend fun loadSession(uid: String?): MainActivityUiState? {
        val firebaseUser = auth.currentUser ?: return MainActivityUiState.Success.Auth
        if (firebaseUser.uid != uid) {
            if (uid != null) userInteractor.value.deleteUser()
            auth.signOut()
            return MainActivityUiState.Success.Auth
        }

        if (!prepareAccountInteractor.prepare(firebaseUser.uid) { firebaseUser.toDataModel() }) return null
        spendingWidgetStateObserver.notifyStateChanged()
        return MainActivityUiState.Success.Main(localCurrencyState.value)
    }

    fun updateData() {
        Timber.tag(TAG).d("Update data")
        viewModelScope.launch(ioDispatcher) {
            auth.currentUser?.let { firebaseUser ->
                uiState.value = MainActivityUiState.Loading
                analyticsSender.send(
                    AnalyticsEvent.Client.Auth,
                    mapOf(AnalyticsParams.Auth.Provider to firebaseUser.providerData.firstOrNull()?.providerId),
                )
                preferencesStore.updateUid(firebaseUser.uid)
            }
        }
    }

    fun onLocationRequest(permissions: List<String>) =
        viewModelScope.launch(updateCurrencyExceptionHandler) {
            val location = locationProvider.value.getCurrentLocation(permissions) ?: return@launch
            updateLocationCurrencyCode(location)
        }

    private fun updateLocationCurrencyCode(location: LocationData) =
        viewModelScope.launch(ioDispatcher + updateCurrencyExceptionHandler) {
            if (uiState.value !is MainActivityUiState.Success.Main) return@launch
            val locationCurrency = geocodingInteractor.value.getCurrencyByCoords(location)
            val newState =
                when (locationCurrency.code) {
                    preferencesStore.getLocalCurrency().firstOrNull() -> {
                        LocationCurrencyState(showDialog = false, currencyCode = locationCurrency.code)
                    }

                    currencyInteractor.value.getMainCurrency().code -> {
                        geocodingInteractor.value.resetLocalCurrency()
                        LocationCurrencyState(
                            showDialog = false,
                            currencyCode = currencyInteractor.value.getMainCurrency().code,
                        )
                    }

                    else -> {
                        LocationCurrencyState(showDialog = true, currencyCode = locationCurrency.code)
                    }
                }
            localCurrencyState.update { newState }
            uiState.update { MainActivityUiState.Success.Main(newState) }
        }

    fun updateCurrency(currencyCode: String?) =
        viewModelScope.launch {
            if (currencyCode == null) return@launch
            if (uiState.value !is MainActivityUiState.Success.Main) return@launch
            launch { currencyUpdateObserver.value.updateMainCurrency(currencyCode) }
            launch { geocodingInteractor.value.resetLocalCurrency() }
            val newState = LocationCurrencyState(showDialog = false, currencyCode = currencyCode)
            localCurrencyState.update { newState }
            uiState.update { MainActivityUiState.Success.Main(newState) }
        }

    fun updateLocalCurrency(currencyCode: String?) =
        viewModelScope.launch {
            if (currencyCode == null) return@launch
            geocodingInteractor.value.updateLocalCurrency(currencyCode)
            val newState = LocationCurrencyState(showDialog = false, currencyCode = currencyCode)
            localCurrencyState.update { newState }
            uiState.update { MainActivityUiState.Success.Main(newState) }
        }
}

sealed interface MainActivityUiState {
    data object Loading : MainActivityUiState

    sealed interface Success : MainActivityUiState {
        data object Auth : Success

        data object Prepopulate : Success

        data class Main(
            val locationCurrencyState: LocationCurrencyState,
        ) : Success
    }
}

data class LocationCurrencyState(
    val showDialog: Boolean = false,
    val currencyCode: String? = null,
)
