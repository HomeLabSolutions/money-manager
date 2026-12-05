package com.d9tilov.moneymanager.logout

import android.app.Application
import com.d9tilov.android.analytics.domain.AnalyticsSender
import com.d9tilov.android.analytics.model.AnalyticsEvent
import com.d9tilov.android.analytics.model.AnalyticsParams
import com.d9tilov.android.backup.data.impl.PeriodicBackupWorker
import com.d9tilov.android.common.android.ui.logout.LogoutHandler
import com.d9tilov.android.core.constants.DiConstants.DISPATCHER_IO
import com.d9tilov.android.insights.presentation.worker.WeeklyInsightWorker
import com.d9tilov.android.notification.AndroidNotificationData
import com.d9tilov.android.notification.domain.MoneyManagerNotificationManager
import com.d9tilov.android.transaction.regular.data.impl.worker.RegularTransactionSyncWorker
import com.d9tilov.android.user.domain.contract.UserInteractor
import com.d9tilov.android.widget.domain.contract.SpendingWidgetStateObserver
import com.google.firebase.auth.FirebaseAuth
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

@Inject
@SingleIn(AppScope::class)
class AppLogoutHandler(
    private val application: Application,
    private val notificationManager: MoneyManagerNotificationManager<AndroidNotificationData>,
    private val userInfoInteractor: UserInteractor,
    private val spendingWidgetStateObserver: SpendingWidgetStateObserver,
    private val analyticsSender: AnalyticsSender,
    @param:Named(DISPATCHER_IO) private val ioDispatcher: CoroutineDispatcher,
) : LogoutHandler {
    private val pendingRestart = MutableStateFlow<CompletableDeferred<Job>?>(null)
    val restartRequests = pendingRestart.filterNotNull()

    val isLoggingOut: Boolean get() = pendingRestart.value != null

    suspend fun awaitLogout() {
        pendingRestart.first { it == null }
    }

    override suspend fun onLogout() {
        val previousActivity = CompletableDeferred<Job>()
        if (!pendingRestart.compareAndSet(null, previousActivity)) return
        try {
            // Finishing MainActivity cancels the screen coroutine that requested logout.
            withContext(NonCancellable + ioDispatcher) {
                previousActivity.await().join()
                FirebaseAuth.getInstance().signOut()
                PeriodicBackupWorker.stopPeriodicJob(application)
                RegularTransactionSyncWorker.stopPeriodicJob(application)
                WeeklyInsightWorker.stopPeriodicJob(application)
                userInfoInteractor.deleteUser()
                spendingWidgetStateObserver.notifyStateChanged()
                analyticsSender.send(
                    AnalyticsEvent.Client.Auth,
                    mapOf(AnalyticsParams.Auth.Action to "logout"),
                )
                notificationManager.cancelAll()
            }
        } finally {
            pendingRestart.value = null
        }
    }
}
