package com.d9tilov.android.database.migration

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.database.execSQL
import com.d9tilov.android.database.getTextOrNull
import com.d9tilov.android.database.sqlIdentifier

private const val AMOUNT_COLUMN_OFFSET = 2

internal fun migrateAmountTables(
    connection: SQLiteConnection,
    toMinorUnits: (String, Currency) -> Long?,
) {
    migrateAmounts(connection, "budget", CREATE_BUDGET, listOf("sum", "saveSum"), toMinorUnits)
    migrateAmounts(connection, "goal", CREATE_GOAL, listOf("targetSum"), toMinorUnits)
    migrateAmounts(connection, "regularTransaction", CREATE_REGULAR_TRANSACTION, listOf("sum"), toMinorUnits)
}

private fun migrateAmounts(
    connection: SQLiteConnection,
    table: String,
    createTable: String,
    amounts: List<String>,
    toMinorUnits: (String, Currency) -> Long?,
) {
    val oldTable = "${table}_v3"
    connection.execSQL("ALTER TABLE $table RENAME TO $oldTable")
    connection.execSQL(createTable)
    val columns = connection.prepare("SELECT * FROM $oldTable LIMIT 0").use { it.getColumnNames() }
    val destinationColumns = columns.joinToString { it.sqlIdentifier() }
    val convertedColumns = columns.joinToString { if (it in amounts) "?" else it.sqlIdentifier() }
    val copyRow = "INSERT INTO $table ($destinationColumns) SELECT $convertedColumns FROM $oldTable WHERE id = ?"
    val orderedAmounts = columns.filter { it in amounts }
    val monetaryColumns = orderedAmounts.joinToString { it.sqlIdentifier() }
    val rowsToCopy =
        connection.prepare("SELECT id, currency, $monetaryColumns FROM $oldTable").use { rows ->
            buildList {
                while (rows.step()) {
                    val currency = rows.getTextOrNull(1)?.let(Currency::fromCodeOrNull) ?: continue
                    val values =
                        orderedAmounts.indices.mapNotNull { index ->
                            rows.getTextOrNull(index + AMOUNT_COLUMN_OFFSET)?.let { toMinorUnits(it, currency) }
                        }
                    if (values.size == orderedAmounts.size) {
                        add(rows.getLong(0) to values)
                    }
                }
            }
        }
    rowsToCopy.forEach { (id, values) ->
        connection.execSQL(copyRow) { statement ->
            values.forEachIndexed { index, value -> statement.bindLong(index + 1, value) }
            statement.bindLong(values.size + 1, id)
        }
    }
    finishAmountTableMigration(connection, table)
}

internal fun finishAmountTableMigration(
    connection: SQLiteConnection,
    table: String,
) {
    val oldTable = "${table}_v3"
    connection.execSQL("DELETE FROM sqlite_sequence WHERE name = ?") { it.bindText(1, table) }
    connection.execSQL("UPDATE sqlite_sequence SET name = ? WHERE name = ?") { statement ->
        statement.bindText(1, table)
        statement.bindText(2, oldTable)
    }
    connection.execSQL("DROP TABLE $oldTable")
    connection.execSQL("CREATE INDEX index_${table}_clientId ON $table (clientId)")
}

private const val CREATE_BUDGET = """
    CREATE TABLE budget (
        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        clientId TEXT NOT NULL,
        currency TEXT NOT NULL,
        sum INTEGER NOT NULL,
        saveSum INTEGER NOT NULL,
        createdDate INTEGER NOT NULL,
        FOREIGN KEY(clientId) REFERENCES users(uid) ON UPDATE NO ACTION ON DELETE CASCADE
    )
"""

private const val CREATE_GOAL = """
    CREATE TABLE goal (
        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        clientId TEXT NOT NULL,
        currency TEXT NOT NULL,
        name TEXT NOT NULL,
        targetSum INTEGER NOT NULL,
        createdDate INTEGER NOT NULL,
        description TEXT NOT NULL,
        FOREIGN KEY(clientId) REFERENCES users(uid) ON UPDATE NO ACTION ON DELETE CASCADE
    )
"""

private const val CREATE_REGULAR_TRANSACTION = """
    CREATE TABLE regularTransaction (
        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        clientId TEXT NOT NULL,
        type INTEGER NOT NULL,
        sum INTEGER NOT NULL,
        categoryId INTEGER NOT NULL,
        currency TEXT NOT NULL,
        createdDate INTEGER NOT NULL,
        executionPeriod TEXT NOT NULL,
        description TEXT NOT NULL,
        pushEnable INTEGER NOT NULL,
        autoAdd INTEGER NOT NULL,
        FOREIGN KEY(clientId) REFERENCES users(uid) ON UPDATE NO ACTION ON DELETE CASCADE
    )
"""
