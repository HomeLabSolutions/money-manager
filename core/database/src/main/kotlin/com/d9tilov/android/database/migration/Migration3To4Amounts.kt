package com.d9tilov.android.database.migration

import androidx.sqlite.db.SupportSQLiteDatabase
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.database.sqlIdentifier

internal fun migrateAmountTables(
    db: SupportSQLiteDatabase,
    toMinorUnits: (String, Currency) -> Long?,
) {
    migrateAmounts(db, "budget", CREATE_BUDGET, listOf("sum", "saveSum"), toMinorUnits)
    migrateAmounts(db, "goal", CREATE_GOAL, listOf("targetSum"), toMinorUnits)
    migrateAmounts(db, "regularTransaction", CREATE_REGULAR_TRANSACTION, listOf("sum"), toMinorUnits)
}

private fun migrateAmounts(
    db: SupportSQLiteDatabase,
    table: String,
    createTable: String,
    amounts: List<String>,
    toMinorUnits: (String, Currency) -> Long?,
) {
    val oldTable = "${table}_v3"
    db.execSQL("ALTER TABLE $table RENAME TO $oldTable")
    db.execSQL(createTable)
    val columns = db.query("SELECT * FROM $oldTable LIMIT 0").use { it.columnNames }
    val destinationColumns = columns.joinToString { it.sqlIdentifier() }
    val convertedColumns = columns.joinToString { if (it in amounts) "?" else it.sqlIdentifier() }
    val copyRow = "INSERT INTO $table ($destinationColumns) SELECT $convertedColumns FROM $oldTable WHERE id = ?"
    val monetaryColumns = columns.filter { it in amounts }.joinToString { it.sqlIdentifier() }
    db.query("SELECT id, currency, $monetaryColumns FROM $oldTable").use { rows ->
        while (rows.moveToNext()) {
            val currency = Currency.fromCodeOrNull(rows.getString(1)) ?: continue
            val values = amounts.indices.mapNotNull { toMinorUnits(rows.getString(it + 2), currency) }
            if (values.size == amounts.size) db.execSQL(copyRow, (values + rows.getLong(0)).toTypedArray())
        }
    }
    finishAmountTableMigration(db, table)
}

internal fun finishAmountTableMigration(
    db: SupportSQLiteDatabase,
    table: String,
) {
    val oldTable = "${table}_v3"
    db.execSQL("DELETE FROM sqlite_sequence WHERE name = ?", arrayOf(table))
    db.execSQL("UPDATE sqlite_sequence SET name = ? WHERE name = ?", arrayOf(table, oldTable))
    db.execSQL("DROP TABLE $oldTable")
    db.execSQL("CREATE INDEX index_${table}_clientId ON $table (clientId)")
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
