package com.d9tilov.android.transaction.domain.impl

import com.d9tilov.android.places.domain.model.LocationData
import com.d9tilov.android.places.domain.model.Place
import com.d9tilov.android.transaction.domain.impl.mapper.toDataModel
import com.d9tilov.android.transaction.domain.impl.mapper.toDomainModel
import com.d9tilov.android.transaction.domain.model.Transaction
import kotlin.test.Test
import kotlin.test.assertEquals

class TransactionPlaceMapperTest {
    @Test
    fun placeDecisionSurvivesDomainMapping() {
        listOf(null, "", "My cafe").forEach { name ->
            val original =
                Transaction.EMPTY.copy(
                    place = Place(location = LocationData(51.5, -0.1), name = name, address = "High Street"),
                )
            val restored = original.toDataModel().toDomainModel(original.category)
            assertEquals(original.place, restored.place)
        }
    }
}
