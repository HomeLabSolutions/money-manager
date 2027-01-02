package com.d9tilov.android.places.data.impl

import com.d9tilov.android.core.constants.DataConstants.DEFAULT_LANGUAGE_CODE
import com.d9tilov.android.core.locale.LocaleProvider
import com.d9tilov.android.places.data.contract.NearbyPlacesRemoteSource
import com.d9tilov.android.places.data.contract.model.GeoapifyPlacesResponse
import com.d9tilov.android.places.data.impl.api.GeoapifyApi
import com.d9tilov.android.places.domain.model.LocationData
import com.d9tilov.android.places.domain.model.NEARBY_PLACES_RADIUS_METERS
import dev.zacsweers.metro.Inject

@Inject
class GeoapifyNearbyPlacesRemoteSource(
    private val geoapifyApi: GeoapifyApi,
    private val localeProvider: LocaleProvider,
) : NearbyPlacesRemoteSource {
    override suspend fun getNearbyPlaces(location: LocationData): GeoapifyPlacesResponse {
        val language =
            localeProvider.languageCode.takeIf { it.length == LANGUAGE_CODE_LENGTH } ?: DEFAULT_LANGUAGE_CODE
        return geoapifyApi.getPlaces(
            filter = "circle:${location.longitude},${location.latitude},$NEARBY_PLACES_RADIUS_METERS",
            bias = "proximity:${location.longitude},${location.latitude}",
            language = language,
            limit = NEARBY_PLACES_LIMIT,
            categories = PLACE_CATEGORIES.joinToString(","),
            conditions = "named",
        )
    }

    private companion object {
        const val LANGUAGE_CODE_LENGTH = 2
        val PLACE_CATEGORIES =
            setOf(
                "catering",
                "commercial",
                "service",
                "healthcare",
                "entertainment",
                "parking",
                "pet",
                "rental",
            )
    }
}

internal const val NEARBY_PLACES_LIMIT = 20
