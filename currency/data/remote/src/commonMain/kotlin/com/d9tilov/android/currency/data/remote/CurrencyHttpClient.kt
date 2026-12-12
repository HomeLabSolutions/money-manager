package com.d9tilov.android.currency.data.remote

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

private const val TIMEOUT_MILLIS = 15_000L

internal fun HttpClientConfig<*>.configureCurrencyClient() {
    expectSuccess = true
    defaultRequest { url("https://v6.exchangerate-api.com/") }
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    install(HttpTimeout) { requestTimeoutMillis = TIMEOUT_MILLIS }
}
