package com.d9tilov.android.database.converters

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.TimeZone as JavaTimeZone

private const val SAMPLE_YEAR = 2026
private const val SAMPLE_MONTH = 9
private const val SAMPLE_DAY = 10
private const val SAMPLE_HOUR = 12

class DateConverterTest {
    private var originalTimeZone: JavaTimeZone = JavaTimeZone.getDefault()
    private val sampleLocalDateTime = LocalDateTime(SAMPLE_YEAR, SAMPLE_MONTH, SAMPLE_DAY, SAMPLE_HOUR, 0)

    @Before
    fun setUp() {
        originalTimeZone = JavaTimeZone.getDefault()
        JavaTimeZone.setDefault(JavaTimeZone.getTimeZone("GMT+03:00"))
    }

    @After
    fun tearDown() {
        JavaTimeZone.setDefault(originalTimeZone)
    }

    @Test
    fun storesLocalDateTimeAsUtcEpochMilliseconds() {
        val expectedUtcMillis =
            sampleLocalDateTime
                .toInstant(TimeZone.of("UTC+03:00"))
                .toEpochMilliseconds()

        assertEquals(expectedUtcMillis, DateConverter.fromOffsetDateTime(sampleLocalDateTime))
    }

    @Test
    fun readsUtcEpochMillisecondsInCurrentTimeZone() {
        val utcMillis =
            sampleLocalDateTime
                .toInstant(TimeZone.of("UTC+03:00"))
                .toEpochMilliseconds()

        assertEquals(sampleLocalDateTime, DateConverter.toOffsetDateTime(utcMillis))
    }
}
