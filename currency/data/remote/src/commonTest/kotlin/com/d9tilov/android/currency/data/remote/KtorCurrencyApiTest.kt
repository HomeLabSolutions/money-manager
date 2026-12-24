package com.d9tilov.android.currency.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class KtorCurrencyApiTest {
    @Test
    fun currencyRequestEncodesPathAndPreservesExactRates() =
        runTest {
            MockEngine { request ->
                assertEquals("https://v6.exchangerate-api.com/v6/test%2Fkey/latest/GBP", request.url.toString())
                respond(
                    """
                    {"result":"success","base_code":"GBP","time_last_update_unix":42,
                    "conversion_rates":{"GBP":1.0000,"USD":1.2500000000000000010,"EUR":1.00e-7,
                    "XAU":1,"ZZZ":1},"extra":"ignored"}
                    """.trimIndent(),
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }.use { engine ->
                HttpClient(engine) { configureCurrencyClient() }.use { client ->
                    val response = KtorCurrencyApi(client).getCurrencies("GBP", "test/key")
                    assertEquals("GBP", response.base)
                    assertEquals(42L, response.date)
                    val rates = response.supportedRates()
                    val expectedRates =
                        mapOf(
                            "GBP" to "1.0000",
                            "USD" to "1.2500000000000000010",
                            "EUR" to "0.000000100",
                        )
                    assertEquals(expectedRates, rates.entries.associate { it.key.code to it.value.toPlainString() })
                }
            }
        }
}
