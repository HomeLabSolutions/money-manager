package com.d9tilov.android.billing.domain.impl

import com.d9tilov.android.billing.domain.contract.BillingInteractor
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

@Inject
class BillingInteractorImpl : BillingInteractor {
    override fun isPremium(): Flow<Boolean> = flowOf(true)
}
