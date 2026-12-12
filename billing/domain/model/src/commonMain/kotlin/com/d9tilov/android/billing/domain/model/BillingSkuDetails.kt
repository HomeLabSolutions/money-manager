package com.d9tilov.android.billing.domain.model

import com.d9tilov.android.currency.domain.model.CurrencyRate

data class BillingSkuDetails(
    val tag: String,
    val offerToken: String,
    val price: CurrencyRate,
)
