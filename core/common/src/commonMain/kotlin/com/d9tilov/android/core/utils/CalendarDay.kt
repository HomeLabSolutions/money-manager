package com.d9tilov.android.core.utils

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

private const val NANOSECONDS_MINUS_ONE = 999_999_999
private const val SECONDS_MINUS_ONE = 59
private const val HOURS_MINUS_ONE = 23

fun currentDateTime(): LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

fun currentDate(): LocalDate = currentDateTime().date

fun LocalDate.getStartOfDay(): LocalDateTime = atTime(0, 0, 0, 0)

fun LocalDateTime.getStartOfDay(): LocalDateTime = date.atTime(0, 0, 0, 0)

fun LocalDate.getEndOfDay(): LocalDateTime =
    atTime(HOURS_MINUS_ONE, SECONDS_MINUS_ONE, SECONDS_MINUS_ONE, NANOSECONDS_MINUS_ONE)

fun LocalDateTime.getEndOfDay(): LocalDateTime =
    date.atTime(HOURS_MINUS_ONE, SECONDS_MINUS_ONE, SECONDS_MINUS_ONE, NANOSECONDS_MINUS_ONE)
