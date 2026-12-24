package com.d9tilov.android.currency.domain.model

import com.d9tilov.android.core.model.Decimal

data class DomainCurrency(
    val code: String,
    val symbol: String,
    val value: Decimal,
    val isBase: Boolean = false,
    val lastUpdateTime: Long,
)
