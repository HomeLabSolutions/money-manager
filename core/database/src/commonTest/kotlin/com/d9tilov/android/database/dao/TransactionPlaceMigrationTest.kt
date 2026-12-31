package com.d9tilov.android.database.dao

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.d9tilov.android.database.getTextOrNull
import com.d9tilov.android.database.migration.MIGRATION_2_3
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TransactionPlaceMigrationTest {
    @Test
    fun migrationFrom2To3PreservesExpensesAndAddsNullablePlaceNameAndAddress() {
        BundledSQLiteDriver().open(":memory:").use { connection ->
            connection.execSQL("CREATE TABLE transactions (id INTEGER PRIMARY KEY, description TEXT NOT NULL)")
            connection.execSQL("INSERT INTO transactions VALUES (1, 'Existing expense')")

            MIGRATION_2_3.migrate(connection)

            connection
                .prepare("SELECT description, placeName, placeAddress FROM transactions WHERE id = 1")
                .use { row ->
                    assertTrue(row.step())
                    assertEquals("Existing expense", row.getText(0))
                    assertNull(row.getTextOrNull(1))
                    assertNull(row.getTextOrNull(2))
                }
            connection.execSQL(
                "UPDATE transactions SET placeName = 'My cafe', placeAddress = 'High Street' WHERE id = 1",
            )
            connection.prepare("SELECT placeName, placeAddress FROM transactions WHERE id = 1").use { row ->
                assertTrue(row.step())
                assertEquals("My cafe", row.getText(0))
                assertEquals("High Street", row.getText(1))
            }
        }
    }
}
