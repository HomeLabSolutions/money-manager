package com.d9tilov.android.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin

internal actual fun createPlatformHttpEngine(): HttpClientEngine = Darwin.create()
