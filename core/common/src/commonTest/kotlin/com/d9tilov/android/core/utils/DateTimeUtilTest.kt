package com.d9tilov.android.core.utils

import com.d9tilov.android.core.constants.DataConstants.UNKNOWN_BACKUP_DATE
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class DateTimeUtilTest {
    @Test
    fun formattersPadSingleDigitComponentsAndHandleUnknownBackupDate() {
        val dateTime = LocalDateTime(2026, 4, 5, 8, 7)

        assertEquals("05.04.2026", dateTime.toStandardStringDate())
        assertEquals("05.04.2026 08:07", dateTime.toMillis().toBackupDate())
        assertEquals("-", UNKNOWN_BACKUP_DATE.toBackupDate())
    }

    @Test
    fun bothEndOfDayOverloadsIncludeTheLastMillisecond() {
        val date = LocalDate(2026, 10, 4)
        val nextDayStart = LocalDateTime(2026, 10, 5, 0, 0).toMillis()
        val ends = listOf(date.getEndOfDay(), LocalDateTime(2026, 10, 4, 12, 30).getEndOfDay())

        ends.forEach { end ->
            assertEquals(date, end.date)
            assertEquals(nextDayStart - 1, end.toMillis())
        }
    }

    @Test
    fun fiscalPeriodStartsOnTheLastAvailableDayOfTheMonth() {
        val cases =
            listOf(
                FiscalPeriodStartCase(LocalDate(2025, 2, 15), 31, LocalDate(2025, 1, 31)),
                FiscalPeriodStartCase(LocalDate(2025, 2, 28), 31, LocalDate(2025, 2, 28)),
                FiscalPeriodStartCase(LocalDate(2025, 2, 28), 30, LocalDate(2025, 2, 28)),
                FiscalPeriodStartCase(LocalDate(2025, 2, 28), 29, LocalDate(2025, 2, 28)),
                FiscalPeriodStartCase(LocalDate(2024, 2, 29), 31, LocalDate(2024, 2, 29)),
                FiscalPeriodStartCase(LocalDate(2025, 3, 1), 31, LocalDate(2025, 2, 28)),
                FiscalPeriodStartCase(LocalDate(2025, 4, 30), 31, LocalDate(2025, 4, 30)),
            )

        cases.forEach { case ->
            assertEquals(
                case.expectedStartDate,
                getStartDateOfFiscalPeriod(case.fiscalDay, case.currentDate).date,
            )
        }
    }

    @Test
    fun fiscalPeriodEndsBeforeTheLastAvailableDayOfTheNextBoundary() {
        val cases =
            listOf(
                FiscalPeriodEndCase(
                    currentDate = LocalDateTime(2025, 2, 15, 0, 0),
                    fiscalDay = 31,
                    expectedEndDate = LocalDate(2025, 2, 27),
                ),
                FiscalPeriodEndCase(
                    currentDate = LocalDateTime(2025, 2, 28, 0, 0),
                    fiscalDay = 31,
                    expectedEndDate = LocalDate(2025, 3, 30),
                ),
                FiscalPeriodEndCase(
                    currentDate = LocalDateTime(2025, 2, 28, 0, 0),
                    fiscalDay = 30,
                    expectedEndDate = LocalDate(2025, 3, 29),
                ),
                FiscalPeriodEndCase(
                    currentDate = LocalDateTime(2025, 2, 28, 0, 0),
                    fiscalDay = 29,
                    expectedEndDate = LocalDate(2025, 3, 28),
                ),
                FiscalPeriodEndCase(
                    currentDate = LocalDateTime(2024, 2, 29, 0, 0),
                    fiscalDay = 31,
                    expectedEndDate = LocalDate(2024, 3, 30),
                ),
                FiscalPeriodEndCase(
                    currentDate = LocalDateTime(2025, 4, 30, 0, 0),
                    fiscalDay = 31,
                    expectedEndDate = LocalDate(2025, 5, 30),
                ),
            )

        cases.forEach { case ->
            assertEquals(
                case.expectedEndDate,
                case.currentDate.getEndDateOfFiscalPeriod(case.fiscalDay).date,
            )
        }
    }

    @Test
    fun remainingDaysUseTheLastAvailableFiscalDayOfEachMonth() {
        val cases =
            listOf(
                RemainingDaysCase(LocalDateTime(2025, 2, 15, 0, 0), 31, 13),
                RemainingDaysCase(LocalDateTime(2025, 2, 28, 0, 0), 31, 31),
                RemainingDaysCase(LocalDateTime(2025, 2, 28, 0, 0), 30, 30),
                RemainingDaysCase(LocalDateTime(2025, 2, 28, 0, 0), 29, 29),
                RemainingDaysCase(LocalDateTime(2024, 2, 28, 0, 0), 31, 1),
                RemainingDaysCase(LocalDateTime(2024, 2, 29, 0, 0), 31, 31),
                RemainingDaysCase(LocalDateTime(2025, 4, 30, 0, 0), 31, 31),
            )

        cases.forEach { case ->
            assertEquals(
                case.expectedDays,
                case.currentDate.countDaysRemainingNextFiscalDate(case.fiscalDay),
            )
        }
    }
}

private data class FiscalPeriodStartCase(
    val currentDate: LocalDate,
    val fiscalDay: Int,
    val expectedStartDate: LocalDate,
)

private data class FiscalPeriodEndCase(
    val currentDate: LocalDateTime,
    val fiscalDay: Int,
    val expectedEndDate: LocalDate,
)

private data class RemainingDaysCase(
    val currentDate: LocalDateTime,
    val fiscalDay: Int,
    val expectedDays: Int,
)
