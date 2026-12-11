package com.d9tilov.android.currency.data.impl.api

import com.d9tilov.android.network.createNetworkClient
import com.d9tilov.android.network.di.NetworkModule
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class KtorGeocodeApiTest {
    private val json = NetworkModule.provideJson()

    @Test
    fun `geocoding preserves coordinates plus signs and query credentials`() =
        runTest {
            MockEngine { request ->
                assertEquals("/geocode/v1/json", request.url.encodedPath)
                assertEquals("51.5+-0.1", request.url.parameters["q"])
                assertEquals("test+key&value", request.url.parameters["key"])
                respond(
                    """{"results":[{"annotations":{"currency":{"iso_code":"GBP"}}}],"status":{"code":200}}""",
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }.use { engine ->
                createNetworkClient(engine, "https://api.opencagedata.com/", json = json).use { client ->
                    val response = KtorGeocodeApi(client).getCurrencies("51.5+-0.1", "test+key&value")
                    assertEquals(
                        "GBP",
                        response.results
                            .single()
                            .annotations.currency.isoCode,
                    )
                }
            }
        }
}
