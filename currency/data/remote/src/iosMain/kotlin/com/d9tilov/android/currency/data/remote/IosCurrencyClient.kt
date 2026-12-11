package com.d9tilov.android.currency.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

fun createIosCurrencyClient(): HttpClient = HttpClient(Darwin) { configureCurrencyClient() }
