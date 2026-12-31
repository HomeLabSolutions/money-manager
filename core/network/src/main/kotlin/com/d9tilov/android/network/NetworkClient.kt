package com.d9tilov.android.network

import co.touchlab.kermit.Logger
import com.d9tilov.android.core.constants.DataConstants.TAG
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

private const val NETWORK_TIMEOUT_MILLIS = 15_000L

private val networkLogging =
    createClientPlugin("NetworkLogging") {
        onRequest { request, _ ->
            Logger.withTag(TAG).d { "HTTP REQUEST: ${request.method.value} ${request.url.host}" }
        }
        onResponse { response ->
            Logger.withTag(TAG).d { "HTTP RESPONSE: ${response.status.value} ${response.call.request.url.host}" }
        }
    }

fun createNetworkClient(
    engine: HttpClientEngine,
    baseUrl: String,
    json: Json,
): HttpClient =
    HttpClient(engine) {
        expectSuccess = true
        defaultRequest { url(baseUrl) }
        install(ContentNegotiation) {
            json(json)
        }
        install(HttpTimeout) {
            connectTimeoutMillis = NETWORK_TIMEOUT_MILLIS
            socketTimeoutMillis = NETWORK_TIMEOUT_MILLIS
        }
        if (BuildConfig.DEBUG) install(networkLogging)
    }
