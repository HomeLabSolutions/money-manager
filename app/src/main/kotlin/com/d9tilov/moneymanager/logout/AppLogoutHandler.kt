package com.d9tilov.moneymanager.logout

import android.app.Application
import android.content.ComponentName
import android.content.Intent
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
import com.d9tilov.moneymanager.home.MainActivity
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Inject
class AppLogoutHandler(
    private val application: Application,
    private val notificationManager: MoneyManagerNotificationManager<AndroidNotificationData>,
    private val userInfoInteractor: UserInteractor,
    private val spendingWidgetStateObserver: SpendingWidgetStateObserver,
    private val analyticsSender: AnalyticsSender,
    @param:Named(DISPATCHER_IO) private val ioDispatcher: CoroutineDispatcher,
) : LogoutHandler {
    override suspend fun onLogout() {
        withContext(ioDispatcher) {
            userInfoInteractor.deleteUser()
            spendingWidgetStateObserver.notifyStateChanged()
            analyticsSender.send(
                AnalyticsEvent.Client.Auth,
                mapOf(AnalyticsParams.Auth.Action to "logout"),
            )
            PeriodicBackupWorker.stopPeriodicJob(application)
            RegularTransactionSyncWorker.stopPeriodicJob(application)
            WeeklyInsightWorker.stopPeriodicJob(application)
            notificationManager.cancelAll()
            val componentName = ComponentName(application, MainActivity::class.java)
            application.startActivity(Intent.makeRestartActivityTask(componentName))
        }
    }
}
