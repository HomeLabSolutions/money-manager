package com.d9tilov.android.billing.domain.model

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class PremiumEmailsTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun remoteConfigEmailsRemainCompatibleAndUnknownPropertiesAreIgnored() {
        val result =
            json.decodeFromString<PremiumEmails>(
                """{"emails":["one@example.com","two@example.com"],"extra":true}""",
            )
        assertEquals(listOf("one@example.com", "two@example.com"), result.emails)
    }

    @Test
    fun nullConfigRetainsTheEmptyListFallback() {
        assertNull(json.decodeFromString<PremiumEmails?>("null"))
    }

    @Test
    fun invalidAndMissingEmailListsAreRejected() {
        listOf("", "{}", "{bad}", """{"emails":null}""").forEach { value ->
            assertFailsWith<SerializationException> { json.decodeFromString<PremiumEmails>(value) }
        }
    }
}
