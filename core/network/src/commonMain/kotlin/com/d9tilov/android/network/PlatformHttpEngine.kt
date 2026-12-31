package com.d9tilov.android.network

import io.ktor.client.engine.HttpClientEngine

internal expect fun createPlatformHttpEngine(): HttpClientEngine
