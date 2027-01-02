package com.d9tilov.android.network

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import com.d9tilov.android.network.di.NetworkModule
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NetworkLoggingTest {
    private val json = NetworkModule.provideJson()

    @Test
    fun `network logging respects logger writers and excludes credentials`() =
        runTest {
            val messages = mutableListOf<String>()
            val writer =
                object : LogWriter() {
                    override fun log(
                        severity: Severity,
                        message: String,
                        tag: String,
                        throwable: Throwable?,
                    ) {
                        messages.add(message)
                    }
                }
            Logger.setLogWriters(writer)
            Logger.setMinSeverity(Severity.Debug)
            try {
                MockEngine { respond("body-secret", HttpStatusCode.OK) }.use { engine ->
                    createNetworkClient(engine, "https://api.geoapify.com/", json = json).use { client ->
                        client.get("v6/path-secret/latest/USD?apiKey=query-secret&key=other-secret")
                    }
                }
                val output = messages.joinToString("\n")
                assertTrue(output.contains("HTTP REQUEST: GET api.geoapify.com"))
                assertTrue(output.contains("HTTP RESPONSE: 200 api.geoapify.com"))
                listOf("path-secret", "query-secret", "other-secret", "body-secret").forEach {
                    assertFalse(output.contains(it))
                }

                messages.clear()
                Logger.setLogWriters(emptyList())
                MockEngine { respond("body-secret", HttpStatusCode.OK) }.use { engine ->
                    createNetworkClient(engine, "https://api.geoapify.com/", json = json).use { client ->
                        client.get("v6/path-secret/latest/USD?apiKey=query-secret&key=other-secret")
                    }
                }
                assertEquals(emptyList(), messages)
            } finally {
                Logger.setLogWriters(emptyList())
            }
        }
}
