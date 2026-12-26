package com.d9tilov.android.billing.domain.contract

import kotlinx.coroutines.flow.Flow

interface BillingInteractor {
    fun isPremium(): Flow<Boolean>
}
