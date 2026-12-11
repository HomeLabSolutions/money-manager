package com.d9tilov.android.core.utils

import com.d9tilov.android.core.constants.DataConstants.UNKNOWN_BACKUP_DATE
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.offsetAt
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.time.Instant

const val DATE_FORMAT = "dd.MM.yyyy"
const val BACKUP_DATE = "dd.MM.yyyy HH:mm"
private const val MILLISECONDS_IN_SECOND = 1000L

fun Long.toBackupDate(): String =
    if (this == UNKNOWN_BACKUP_DATE) {
        "-"
    } else {
        SimpleDateFormat(
            BACKUP_DATE,
            Locale.getDefault(),
        ).format(Date(this))
    }

fun LocalDateTime.toStandardStringDate(): String =
    SimpleDateFormat(DATE_FORMAT, Locale.getDefault()).format(Date(this.toMillis()))

fun LocalDateTime.toUTC(): LocalDateTime =
    Instant.fromEpochMilliseconds(this.toMillis()).toLocalDateTime(
        TimeZone.UTC,
    )

fun Instant.toLocal() = this.toLocalDateTime(TimeZone.currentSystemDefault())

fun LocalDateTime.toMillis(timeZone: TimeZone = TimeZone.currentSystemDefault()): Long =
    this.toInstant(timeZone).toEpochMilliseconds()

fun Long.toLocalDateTime(): LocalDateTime =
    Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.currentSystemDefault())

fun Long.fromUTCToLocalDateTime(): LocalDateTime {
    val timeZone = TimeZone.currentSystemDefault()
    val newMillis =
        this + timeZone.offsetAt(Instant.fromEpochMilliseconds(this)).totalSeconds * MILLISECONDS_IN_SECOND
    return Instant.fromEpochMilliseconds(newMillis).toLocal()
}

fun Long.toLocalDate(timeZone: TimeZone = TimeZone.currentSystemDefault()): LocalDate =
    Instant.fromEpochMilliseconds(this).toLocalDateTime(timeZone).date

fun LocalDateTime.isSameDay(date: LocalDateTime): Boolean = this.year == date.year && this.dayOfYear == date.dayOfYear

fun LocalDate.isSameDay(date: LocalDate): Boolean = this.year == date.year && this.dayOfYear == date.dayOfYear
