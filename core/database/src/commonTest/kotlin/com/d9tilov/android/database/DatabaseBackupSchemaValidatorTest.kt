package com.d9tilov.android.database

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val CREATE_ENTRIES_ID_NAME_NOT_NULL =
    "CREATE TABLE entries (id INTEGER PRIMARY KEY, name TEXT NOT NULL)"
private const val CREATE_ENTRIES_ID_ONLY = "CREATE TABLE entries (id INTEGER PRIMARY KEY)"

class DatabaseBackupSchemaValidatorTest {
    private val source = BundledSQLiteDriver().open(":memory:")
    private val destination = BundledSQLiteDriver().open(":memory:")

    @AfterTest
    fun tearDown() {
        source.close()
        destination.close()
    }

    @Test
    fun missingNullableAndDefaultedColumnsAreCompatibleWithoutVersionExceptions() {
        source.execSQL(CREATE_ENTRIES_ID_NAME_NOT_NULL)
        source.execSQL("INSERT INTO entries VALUES (1, 'Existing entry')")
        destination.execSQL(
            """
            CREATE TABLE entries (
                id INTEGER PRIMARY KEY, name TEXT NOT NULL, note TEXT, active INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent(),
        )

        validate()

        destination.execSQL("INSERT INTO entries (id, name) VALUES (1, 'Existing entry')")
        destination.prepare("SELECT note, active FROM entries").use { row ->
            assertTrue(row.step())
            assertNull(row.getTextOrNull(0))
            assertEquals(1, row.getInt(1))
        }
    }

    @Test
    fun differentIndicesAndForeignKeyDefinitionsDoNotPreventRestoringCompatibleColumns() {
        source.execSQL(CREATE_ENTRIES_ID_NAME_NOT_NULL)
        source.execSQL("CREATE INDEX backup_name_index ON entries(name)")
        destination.execSQL("CREATE TABLE names (name TEXT PRIMARY KEY)")
        destination.execSQL(
            "CREATE TABLE entries (id INTEGER PRIMARY KEY, name TEXT NOT NULL REFERENCES names(name))",
        )

        validate()
    }

    @Test
    fun missingTableIsRejectedEvenWhenItHasNoRowsToCopy() {
        destination.execSQL(CREATE_ENTRIES_ID_ONLY)

        assertFailsWith<IllegalStateException> { validate() }
    }

    @Test
    fun missingRequiredColumnIsRejectedEvenWhenTheSourceHasNoRows() {
        source.execSQL(CREATE_ENTRIES_ID_ONLY)
        destination.execSQL(CREATE_ENTRIES_ID_NAME_NOT_NULL)

        assertFailsWith<IllegalStateException> { validate() }
    }

    @Test
    fun missingPrimaryKeyIsRejectedRatherThanGeneratingNewIds() {
        source.execSQL("CREATE TABLE entries (name TEXT)")
        destination.execSQL("CREATE TABLE entries (id INTEGER PRIMARY KEY, name TEXT)")

        assertFailsWith<IllegalStateException> { validate() }
    }

    @Test
    fun incompatibleTypesAndUnknownColumnsAreRejectedBeforeCopying() {
        source.execSQL("CREATE TABLE entries (id INTEGER PRIMARY KEY, name INTEGER)")
        destination.execSQL("CREATE TABLE entries (id INTEGER PRIMARY KEY, name TEXT)")

        assertFailsWith<IllegalStateException> { validate() }

        source.execSQL("DROP TABLE entries")
        source.execSQL("CREATE TABLE entries (id INTEGER PRIMARY KEY, name TEXT, extra TEXT)")

        assertFailsWith<IllegalStateException> { validate() }
    }

    @Test
    fun onlyTheExplicitlyRetiredColumnIsSkipped() {
        source.execSQL("CREATE TABLE entries (id INTEGER PRIMARY KEY, retired INTEGER)")
        destination.execSQL(CREATE_ENTRIES_ID_ONLY)

        assertFailsWith<IllegalStateException> { validate() }
        assertEquals(setOf("id"), validate(ignoredColumn = "retired"))

        source.execSQL("ALTER TABLE entries ADD COLUMN unexpected TEXT")
        assertFailsWith<IllegalStateException> { validate(ignoredColumn = "retired") }
    }

    private fun validate(ignoredColumn: String? = null) =
        DatabaseBackupSchemaValidator.columnsToRestore(
            sourceColumns = { DatabaseBackupSchemaValidator.columns(source, it) },
            destinationColumns = { DatabaseBackupSchemaValidator.columns(destination, it) },
            table = "entries",
            ignoredColumn = ignoredColumn,
        )
}
