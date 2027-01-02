package com.d9tilov.android.places.data.impl

import com.d9tilov.android.places.data.contract.NearbyPlacesRemoteSource
import com.d9tilov.android.places.data.contract.model.GeoapifyPlaceFeature
import com.d9tilov.android.places.data.contract.model.GeoapifyPlaceProperties
import com.d9tilov.android.places.data.contract.model.GeoapifyPlacesResponse
import com.d9tilov.android.places.domain.model.LocationData
import com.d9tilov.android.places.domain.model.NearbyPlace
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class NearbyPlacesDataRepoTest {
    private val location = LocationData(51.5, -0.1)
    private val source = RecordingNearbyPlacesRemoteSource()
    private val repo = NearbyPlacesDataRepo(source)

    @Test
    fun repositoryPassesCoordinatesToSourceAndMapsTheResponse() =
        runTest {
            source.response =
                GeoapifyPlacesResponse(
                    listOf(
                        GeoapifyPlaceFeature(
                            GeoapifyPlaceProperties(
                                id = "cafe",
                                name = "Cafe",
                                address = "High Street",
                                distance = 10.5,
                            ),
                        ),
                    ),
                )
            assertEquals(listOf(NearbyPlace("cafe", "Cafe", "High Street", 10)), repo.getNearbyPlaces(location))
            assertEquals(listOf(location), source.requests)
        }

    @Test
    fun coordinatesAreForwardedToSourceWithoutValidation() =
        runTest {
            val coordinates =
                listOf(
                    LocationData(Double.NaN, 0.0),
                    LocationData(0.0, Double.POSITIVE_INFINITY),
                    LocationData(91.0, 0.0),
                    LocationData(0.0, -181.0),
                )
            coordinates.forEach { repo.getNearbyPlaces(it) }
            assertEquals(coordinates, source.requests)
        }

    @Test
    fun serviceFailuresAndCancellationPropagateForViewModelRetryAndCancellationHandling() =
        runTest {
            listOf(IOException("Unavailable"), CancellationException("Cancelled")).forEach { error ->
                source.error = error
                val failure = runCatching { repo.getNearbyPlaces(location) }.exceptionOrNull()
                assertSame(error, failure)
            }
        }

    private class RecordingNearbyPlacesRemoteSource : NearbyPlacesRemoteSource {
        val requests = mutableListOf<LocationData>()
        var response = GeoapifyPlacesResponse(emptyList())
        var error: Exception? = null

        override suspend fun getNearbyPlaces(location: LocationData): GeoapifyPlacesResponse {
            requests.add(location)
            error?.let { throw it }
            return response
        }
    }
}
