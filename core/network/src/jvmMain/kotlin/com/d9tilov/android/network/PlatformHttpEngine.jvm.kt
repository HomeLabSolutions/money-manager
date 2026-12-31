package com.d9tilov.android.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.android.Android

internal actual fun createPlatformHttpEngine(): HttpClientEngine = Android.create()
