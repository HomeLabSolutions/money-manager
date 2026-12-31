package com.d9tilov.android.database

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.paging.PagingSource
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.platform.app.InstrumentationRegistry
import com.d9tilov.android.database.di.buildAppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File

class MoneyMigrationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    @Test
    fun onDeviceUpgradeMigratesOnceAndIgnoresUnrepresentableRows() =
        runTest {
            withTemporaryDatabase { path ->
                createVersion3(path)
                withRoom(path) { database ->
                    assertMigratedDatabase(database)
                    assertSequencePreserved(database)
                    assertOnlyRepresentableRows(database)
                    assertSearchByCurrencyPrecision(database)
                }
                withRoom(path, ::assertMigratedDatabase)
            }
        }

    private fun assertSequencePreserved(database: AppDatabase) {
        val sql = "SELECT seq FROM sqlite_sequence WHERE name = 'transactions'"
        database.openHelper.readableDatabase.query(sql).use { cursor ->
            cursor.moveToFirst()
            assertEquals(EXPECTED_SEQUENCE, cursor.getLong(0))
        }
    }

    private suspend fun assertSearchByCurrencyPrecision(database: AppDatabase) {
        suspend fun search(amount: String): List<Long> {
            val search =
                database.transactionDao().searchByTypeQuery(
                    clientId = UID,
                    from = MIN_SEARCH_DATE,
                    to = MAX_SEARCH_DATE,
                    type = 0,
                    textPattern = "*missing*",
                    amountQuery = amount,
                )
            val page =
                search.load(
                    PagingSource.LoadParams.Refresh(
                        null,
                        loadSize = PAGE_LOAD_SIZE,
                        placeholdersEnabled = false,
                    ),
                )
            return (page as PagingSource.LoadResult.Page).data.map { it.id }
        }

        assertEquals(listOf(NEGATIVE_KWD_ROW_ID), search("-1.234"))
        assertEquals(listOf(1L), search("123"))
    }

    private suspend fun assertOnlyRepresentableRows(database: AppDatabase) {
        val dao = database.transactionDao()
        val rows =
            dao
                .getAllByTypeInPeriod(
                    UID,
                    MIN_SEARCH_DATE,
                    MAX_SEARCH_DATE,
                    0,
                    false,
                    true,
                ).first()
        assertEquals(EXPECTED_REPRESENTABLE_IDS, rows.map { it.id }.toSet())
    }

    @Test
    fun restoresCurrentBackupsAndRejectsV3Backups() =
        withTemporaryDatabase { source ->
            withTemporaryDatabase { destination ->
                withTemporaryDatabase { snapshot ->
                    createVersion3(source)
                    withRoom(destination) { database ->
                        val store = DatabaseBackupStore(database)
                        val error = assertThrows(IllegalStateException::class.java) { store.restore(source, UID) }
                        assertEquals("Backup database version is not supported", error.message)

                        withRoom(source) { DatabaseBackupStore(it).snapshot(snapshot) }
                        store.restore(snapshot, UID)
                        assertMigratedDatabase(database)

                        SQLiteDatabase.openDatabase(snapshot.path, null, SQLiteDatabase.OPEN_READWRITE).use { backup ->
                            backup.execSQL("ALTER TABLE users ADD COLUMN showPrepopulate INTEGER NOT NULL DEFAULT 1")
                        }
                        store.restore(snapshot, UID)
                        assertMigratedDatabase(database)
                    }
                }
            }
        }

    @Test
    fun upgradesAndRestoresV4WithTheSetupFlagSet() =
        runTest {
            withTemporaryDatabase { source ->
                createSchema(source, version = SCHEMA_VERSION_4)
                SQLiteDatabase.openDatabase(source.path, null, SQLiteDatabase.OPEN_READWRITE).use { sqlite ->
                    sqlite.execSQL(
                        "INSERT INTO users (uid, showPrepopulate, fiscalDay, insightLanguage) VALUES (?, 1, 15, 'ru')",
                        arrayOf(UID),
                    )
                    sqlite.execSQL(
                        "INSERT INTO budget (id, clientId, currency, sum, saveSum, createdDate) " +
                            "VALUES (1, ?, 'JPY', 15000, 3125, 0)",
                        arrayOf(UID),
                    )
                }
                assertUpgradeAndRestore(source)
            }
        }

    @Test
    fun upgradesAndRestoresV5WithTheOriginalBudgetCurrency() =
        runTest {
            withTemporaryDatabase { source ->
                createSchema(source, version = SCHEMA_VERSION_5)
                SQLiteDatabase.openDatabase(source.path, null, SQLiteDatabase.OPEN_READWRITE).use { sqlite ->
                    sqlite.execSQL(
                        "INSERT INTO users (uid, fiscalDay, insightLanguage) VALUES (?, 15, 'ru')",
                        arrayOf(UID),
                    )
                    sqlite.execSQL("INSERT INTO budget VALUES (1, ?, 'JPY', 15000, 3125, 0)", arrayOf(UID))
                }
                assertUpgradeAndRestore(source)
            }
        }

    @Test
    fun restoresV6WithIndependentSavingsCurrency() =
        runTest {
            withTemporaryDatabase { source ->
                createSchema(source, version = SCHEMA_VERSION_6)
                SQLiteDatabase.openDatabase(source.path, null, SQLiteDatabase.OPEN_READWRITE).use { sqlite ->
                    sqlite.execSQL(
                        "INSERT INTO users (uid, fiscalDay, insightLanguage) VALUES (?, 15, 'ru')",
                        arrayOf(UID),
                    )
                    sqlite.execSQL(
                        "INSERT INTO budget (id, clientId, currency, sum, saveSum, saveCurrency, createdDate) " +
                            "VALUES (1, ?, 'JPY', 15000, 3125, 'KWD', 0)",
                        arrayOf(UID),
                    )
                }
                assertUpgradeAndRestore(source, savingsCurrency = "KWD")
            }
        }

    private suspend fun assertUpgradeAndRestore(
        source: File,
        savingsCurrency: String = "JPY",
    ) {
        suspend fun assertUserAndBudget(database: AppDatabase) {
            val user = checkNotNull(database.userDao().getById(UID).first())
            assertEquals(EXPECTED_FISCAL_DAY, user.fiscalDay)
            assertEquals("ru", user.insightLanguage)
            val budget = checkNotNull(database.budgetDao().get(UID).first())
            assertEquals("JPY", budget.currency)
            assertEquals(savingsCurrency, budget.saveCurrency)
            assertEquals(EXPECTED_UPGRADED_BUDGET_SUM, budget.sum)
            assertEquals(EXPECTED_UPGRADED_SAVE_SUM, budget.saveSum)
        }

        withTemporaryDatabase { destination ->
            withRoom(destination) { database ->
                DatabaseBackupStore(database).restore(source, UID)
                assertUserAndBudget(database)
            }
        }
        withRoom(source) { assertUserAndBudget(it) }
    }

    private fun assertMigratedDatabase(database: AppDatabase) {
        val sqlite = database.openHelper.readableDatabase
        assertEquals(AppDatabase.VERSION_NUMBER, sqlite.version)
        assertCurrencyCache(sqlite)
        assertOtherAmounts(sqlite)
        val select =
            """
            SELECT sum, typeof(sum), usd_sum, typeof(usd_sum)
            FROM transactions ORDER BY id
            """.trimIndent()
        val rows =
            sqlite.query(select).use { cursor ->
                buildList {
                    while (cursor.moveToNext()) add(readStoredAmount(cursor))
                }
            }
        assertEquals(EXPECTED_MIGRATED_AMOUNTS, rows)
    }

    private fun assertOtherAmounts(database: SupportSQLiteDatabase) {
        database.query("SELECT sum, saveSum, typeof(sum), typeof(saveSum) FROM budget").use { row ->
            row.moveToFirst()
            assertEquals(EXPECTED_V3_BUDGET_SUM, row.getLong(0))
            assertEquals(EXPECTED_V3_BUDGET_SAVE_SUM, row.getLong(1))
            assertEquals(SQLITE_INTEGER_TYPE, row.getString(COL_BUDGET_SUM_TYPE))
            assertEquals(SQLITE_INTEGER_TYPE, row.getString(COL_BUDGET_SAVE_SUM_TYPE))
        }
        database.query("SELECT targetSum, typeof(targetSum) FROM goal").use { row ->
            row.moveToFirst()
            assertEquals(EXPECTED_V3_GOAL_SUM, row.getLong(0))
            assertEquals(SQLITE_INTEGER_TYPE, row.getString(1))
        }
        database.query("SELECT sum, typeof(sum) FROM regularTransaction").use { row ->
            row.moveToFirst()
            assertEquals(EXPECTED_V3_REGULAR_SUM, row.getLong(0))
            assertEquals(SQLITE_INTEGER_TYPE, row.getString(1))
        }
    }

    private fun assertCurrencyCache(database: SupportSQLiteDatabase) {
        database.query("SELECT id, value FROM currency ORDER BY id").use { cursor ->
            val rates =
                buildMap {
                    while (cursor.moveToNext()) put(cursor.getString(0), cursor.getString(1))
                }
            assertEquals(mapOf("JPY" to "150.12345", "KWD" to "0.307456", "USD" to "1"), rates)
        }
        database.query("SELECT code FROM main_currency").use { cursor ->
            cursor.moveToFirst()
            assertEquals("USD", cursor.getString(0))
        }
    }

    private fun readStoredAmount(cursor: Cursor): Long {
        assertEquals(SQLITE_INTEGER_TYPE, cursor.getString(1))
        assertEquals(EXPECTED_USD_CENTS, cursor.getLong(COL_USD_SUM))
        assertEquals(SQLITE_INTEGER_TYPE, cursor.getString(COL_USD_SUM_TYPE))
        return cursor.getLong(0)
    }

    private fun createVersion3(path: File) {
        createSchema(path, version = SCHEMA_VERSION_3)
        SQLiteDatabase.openDatabase(path.path, null, SQLiteDatabase.OPEN_READWRITE).use { database ->
            seedVersion3(database)
            database.execSQL("UPDATE sqlite_sequence SET seq = 20 WHERE name = 'transactions'")
        }
    }

    private fun createSchema(
        path: File,
        version: Int,
    ) {
        val schema =
            instrumentation.context.assets
                .open("${AppDatabase::class.java.name}/$version.json")
                .bufferedReader()
                .use { JSONObject(it.readText()).getJSONObject("database") }
        SQLiteDatabase.openOrCreateDatabase(path, null).use { database ->
            val entities = schema.getJSONArray("entities")
            repeat(entities.length()) { index ->
                val entity = entities.getJSONObject(index)

                fun String.withTableName() = replace("\${TABLE_NAME}", entity.getString("tableName"))
                database.execSQL(entity.getString("createSql").withTableName())
                val indices = entity.optJSONArray("indices")
                repeat(indices?.length() ?: 0) { indexOfIndex ->
                    val indexSql = checkNotNull(indices).getJSONObject(indexOfIndex).getString("createSql")
                    database.execSQL(indexSql.withTableName())
                }
            }
            val setup = schema.getJSONArray("setupQueries")
            repeat(setup.length()) { index ->
                database.execSQL(setup.getString(index).replace("\${ROOM_MASTER_TABLE_NAME}", "room_master_table"))
            }
            database.version = schema.getInt("version")
        }
    }

    private fun seedVersion3(database: SQLiteDatabase) {
        database.execSQL(
            "INSERT INTO users (uid, showPrepopulate, fiscalDay, insightLanguage) VALUES (?, 0, 1, 'en')",
            arrayOf(UID),
        )
        database.execSQL("INSERT INTO currency VALUES ('USD', '$', '100', 1)")
        database.execSQL("INSERT INTO currency VALUES ('JPY', '¥', '15012.345', 1)")
        database.execSQL("INSERT INTO currency VALUES ('KWD', 'KWD', '30.7456', 1)")
        database.execSQL("INSERT INTO currency VALUES ('XDR', 'XDR', '123', 1)")
        database.execSQL("INSERT INTO main_currency VALUES (1, ?, 'XDR')", arrayOf(UID))
        database.execSQL("INSERT INTO budget VALUES (1, ?, 'KWD', '123.4', '2.5', 0)", arrayOf(UID))
        database.execSQL("INSERT INTO goal VALUES (1, ?, 'JPY', 'test', '4200', 0, '')", arrayOf(UID))
        database.execSQL(
            """
            INSERT INTO regularTransaction VALUES (1, ?, 0, '12.34', 1, 'CLF', 0, 'DAY:1:0', '', 0, 0)
            """.trimIndent(),
            arrayOf(UID),
        )
        val oldAmounts =
            listOf(
                "JPY" to "12300",
                "KRW" to "80100",
                "USD" to "1234.00",
                "KWD" to "-123.400",
                "CLF" to "12.3400",
                "JPY" to "-922337203685477580800",
                "XDR" to "500",
                "USD" to "invalid",
                "USD" to "0.00",
                "JPY" to "5649.00",
                "JPY" to "5650.00",
            )
        oldAmounts.forEach { (currency, amount) ->
            database.execSQL(
                """
                INSERT INTO transactions (
                    clientId, type, categoryId, currency, sum, usd_sum, date,
                    description, isRegular, inStatistics, latitude, longitude
                )
                VALUES (?, 0, 1, ?, ?, ?, 0, 'test', 0, 1, 0, 0)
                """.trimIndent(),
                arrayOf(UID, currency, amount, USD_RAW),
            )
        }
    }

    private inline fun withRoom(
        file: File,
        test: (AppDatabase) -> Unit,
    ) {
        val database = buildAppDatabase(context, file.path)
        try {
            test(database)
        } finally {
            database.close()
        }
    }

    private inline fun withTemporaryDatabase(test: (File) -> Unit) {
        val file = File.createTempFile("money-migration-", ".db", context.cacheDir)
        try {
            test(file)
        } finally {
            SQLiteDatabase.deleteDatabase(file)
        }
    }

    private companion object {
        const val UID = "money-test-user"
        const val USD_RAW = "77.57438153351307885200"
        const val SQLITE_INTEGER_TYPE = "integer"
        const val EXPECTED_SEQUENCE = 20L
        const val PAGE_LOAD_SIZE = 10
        const val NEGATIVE_KWD_ROW_ID = 4L
        const val SCHEMA_VERSION_3 = 3
        const val SCHEMA_VERSION_4 = 4
        const val SCHEMA_VERSION_5 = 5
        const val SCHEMA_VERSION_6 = 6
        const val EXPECTED_FISCAL_DAY = 15
        const val EXPECTED_UPGRADED_BUDGET_SUM = 15000L
        const val EXPECTED_UPGRADED_SAVE_SUM = 3125L
        const val EXPECTED_V3_BUDGET_SUM = 1234L
        const val EXPECTED_V3_BUDGET_SAVE_SUM = 25L
        const val EXPECTED_V3_GOAL_SUM = 42L
        const val EXPECTED_V3_REGULAR_SUM = 1234L
        const val EXPECTED_USD_CENTS = 78L
        const val COL_BUDGET_SUM_TYPE = 2
        const val COL_BUDGET_SAVE_SUM_TYPE = 3
        const val COL_USD_SUM = 2
        const val COL_USD_SUM_TYPE = 3
        const val MIN_SEARCH_YEAR = 1900
        const val MAX_SEARCH_YEAR = 2100
        const val ROW_ID_1 = 1L
        const val ROW_ID_2 = 2L
        const val ROW_ID_3 = 3L
        const val ROW_ID_4 = 4L
        const val ROW_ID_5 = 5L
        const val ROW_ID_6 = 6L
        const val ROW_ID_9 = 9L
        const val ROW_ID_10 = 10L
        const val ROW_ID_11 = 11L
        const val AMOUNT_JPY_123 = 123L
        const val AMOUNT_KRW_801 = 801L
        const val AMOUNT_USD_1234 = 1234L
        const val AMOUNT_KWD_NEG_1234 = -1234L
        const val AMOUNT_CLF_1234 = 1234L
        const val AMOUNT_JPY_56 = 56L
        const val AMOUNT_JPY_57 = 57L
        val MIN_SEARCH_DATE = LocalDateTime(MIN_SEARCH_YEAR, 1, 1, 0, 0)
        val MAX_SEARCH_DATE = LocalDateTime(MAX_SEARCH_YEAR, 1, 1, 0, 0)
        val EXPECTED_REPRESENTABLE_IDS =
            setOf(
                ROW_ID_1,
                ROW_ID_2,
                ROW_ID_3,
                ROW_ID_4,
                ROW_ID_5,
                ROW_ID_6,
                ROW_ID_9,
                ROW_ID_10,
                ROW_ID_11,
            )
        val EXPECTED_MIGRATED_AMOUNTS =
            listOf(
                AMOUNT_JPY_123,
                AMOUNT_KRW_801,
                AMOUNT_USD_1234,
                AMOUNT_KWD_NEG_1234,
                AMOUNT_CLF_1234,
                Long.MIN_VALUE,
                0L,
                AMOUNT_JPY_56,
                AMOUNT_JPY_57,
            )
    }
}
