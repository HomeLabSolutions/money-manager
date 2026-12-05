package com.d9tilov.android.common.android.location

import android.Manifest
import android.content.Context
import android.location.Location
import androidx.annotation.RequiresPermission
import com.d9tilov.android.core.constants.DiConstants.DISPATCHER_IO
import com.d9tilov.android.places.domain.model.LocationData
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dev.zacsweers.metro.Named
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.tasks.await

interface LocationProvider {
    suspend fun getCurrentLocation(permissions: List<String>): LocationData?

    suspend fun getAvailableLocations(
        permissions: List<String> = listOf(Manifest.permission.ACCESS_COARSE_LOCATION),
    ): Flow<LocationData>
}

internal class LocationProviderImpl(
    val context: Context,
    @param:Named(DISPATCHER_IO) private val ioDispatcher: CoroutineDispatcher,
) : LocationProvider {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    @RequiresPermission(
        anyOf = [
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ],
    )
    override suspend fun getCurrentLocation(permissions: List<String>): LocationData? =
        requestLocation(permissions, freshOnly = true)

    @RequiresPermission(anyOf = [Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION])
    private suspend fun requestLocation(
        permissions: List<String>,
        freshOnly: Boolean,
    ): LocationData? {
        val token = CancellationTokenSource()
        val request =
            CurrentLocationRequest
                .Builder()
                .setPriority(priority(permissions))
                .apply { if (freshOnly) setMaxUpdateAgeMillis(0) }
                .build()
        return try {
            fusedLocationClient.getCurrentLocation(request, token.token).await()?.let {
                LocationData(it.latitude, it.longitude)
            }
        } finally {
            token.cancel()
        }
    }

    @RequiresPermission(anyOf = [Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION])
    override suspend fun getAvailableLocations(permissions: List<String>): Flow<LocationData> {
        val freshLocationFlow =
            flow {
                emit(requestLocation(permissions, freshOnly = false) ?: LocationData.EMPTY)
            }
        val lastKnownLocationFlow =
            flow {
                val location: Location? = fusedLocationClient.lastLocation.await()
                emit(location?.let { LocationData(location.latitude, location.longitude) } ?: LocationData.EMPTY)
            }
        return merge(freshLocationFlow, lastKnownLocationFlow)
            .flowOn(ioDispatcher)
            .catch { emit(LocationData.EMPTY) }
    }

    private fun priority(permissions: List<String>): Int =
        if (Manifest.permission.ACCESS_FINE_LOCATION in permissions) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }
}
