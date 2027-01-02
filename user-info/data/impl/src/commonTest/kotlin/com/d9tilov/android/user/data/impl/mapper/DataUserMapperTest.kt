package com.d9tilov.android.user.data.impl.mapper

import com.d9tilov.android.core.constants.DataConstants.DEFAULT_DATA_ID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DataUserMapperTest {
    @Test
    fun splitsDisplayNameIntoFirstAndLastName() {
        val profile = mapAuthUserToDataModel(displayName = "Jane Doe", photoUrl = "https://example.com/p.png")

        assertEquals("Jane Doe", profile.displayedName)
        assertEquals("Jane", profile.firstName)
        assertEquals("Doe", profile.lastName)
        assertEquals("https://example.com/p.png", profile.photoUrl)
    }

    @Test
    fun handlesSingleWordAndNullDisplayName() {
        val singleName = mapAuthUserToDataModel(displayName = "Jane", photoUrl = null)
        assertEquals("Jane", singleName.firstName)
        assertEquals("", singleName.lastName)
        assertNull(singleName.photoUrl)

        val nullName = mapAuthUserToDataModel(displayName = null, photoUrl = "null")
        assertNull(nullName.displayedName)
        assertEquals("", nullName.firstName)
        assertEquals("", nullName.lastName)
    }

    @Test
    fun buildsDefaultFallbackProfileForMissingAuthUser() {
        val fallback = defaultAuthUserProfile()

        assertEquals(DEFAULT_DATA_ID.toString(), fallback.uid)
        assertEquals("Name Surname", fallback.displayedName)
        assertEquals("Name", fallback.firstName)
        assertEquals("Surname", fallback.lastName)
    }
}
