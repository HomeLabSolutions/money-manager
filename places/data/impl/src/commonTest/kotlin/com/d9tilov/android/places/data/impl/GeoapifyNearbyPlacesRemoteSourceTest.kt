package com.d9tilov.android.places.data.impl

import com.d9tilov.android.core.constants.DataConstants.DEFAULT_LANGUAGE_CODE
import com.d9tilov.android.core.locale.LocaleProvider
import com.d9tilov.android.places.data.contract.model.GeoapifyPlacesResponse
import com.d9tilov.android.places.data.impl.api.GeoapifyApi
import com.d9tilov.android.places.domain.model.LocationData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class GeoapifyNearbyPlacesRemoteSourceTest {
    private val localeProvider = FakeLocaleProvider()
    private val location = LocationData(51.5, -0.1)
    private val api = RecordingGeoapifyApi()
    private val source = GeoapifyNearbyPlacesRemoteSource(api, localeProvider)

    @Test
    fun emptyAndThreeLetterLocaleLanguagesUseEnglish() =
        runTest {
            listOf("", "fil", "haw").forEach { languageCode ->
                localeProvider.languageCode = languageCode
                source.getNearbyPlaces(location)
            }
            assertEquals(listOf("en", "en", "en"), api.requests.map { it["lang"] })
        }

    @Test
    fun requestFixesCategoriesRadiusLimitAndLongitudeFirstOrdering() =
        runTest {
            localeProvider.languageCode = "ru"
            assertTrue(source.getNearbyPlaces(location).features.isEmpty())
            assertEquals(
                mapOf(
                    "categories" to
                        "catering,commercial,service,healthcare,entertainment,parking,pet,rental",
                    "conditions" to "named",
                    "filter" to "circle:-0.1,51.5,200",
                    "bias" to "proximity:-0.1,51.5",
                    "limit" to "20",
                    "lang" to "ru",
                ),
                api.requests.single(),
            )
        }

    @Test
    fun serviceFailuresAndCancellationPropagateForViewModelRetryAndCancellationHandling() =
        runTest {
            listOf(IOException("Unavailable"), CancellationException("Cancelled")).forEach { error ->
                api.error = error
                val failure = runCatching { source.getNearbyPlaces(location) }.exceptionOrNull()
                assertSame(error, failure)
            }
        }

    private class FakeLocaleProvider(
        override var languageCode: String = DEFAULT_LANGUAGE_CODE,
    ) : LocaleProvider

    private class RecordingGeoapifyApi : GeoapifyApi {
        val requests = mutableListOf<Map<String, String>>()
        var error: Exception? = null

        override suspend fun getPlaces(
            filter: String,
            bias: String,
            language: String,
            limit: Int,
            categories: String,
            conditions: String,
            key: String,
        ): GeoapifyPlacesResponse {
            requests.add(
                mapOf(
                    "categories" to categories,
                    "conditions" to conditions,
                    "filter" to filter,
                    "bias" to bias,
                    "limit" to limit.toString(),
                    "lang" to language,
                ),
            )
            error?.let { throw it }
            return GeoapifyPlacesResponse(emptyList())
        }
    }
}
