package com.d9tilov.android.currency.data.remote

import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Decimal
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

@Serializable
data class CurrencyResponse(
    @SerialName("result") val result: String,
    @SerialName("base_code") val base: String,
    @SerialName("time_last_update_unix") val date: Long,
    @SerialName("conversion_rates") val rates: Map<String, JsonPrimitive>,
)

fun CurrencyResponse.supportedRates(): Map<Currency, Decimal> =
    buildMap {
        for ((code, rate) in rates) {
            val currency = Currency.fromCodeOrNull(code) ?: continue
            put(currency, Decimal(rate.content))
        }
    }
