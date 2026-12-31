package com.d9tilov.android.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.execSQL
import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.database.execSQL
import com.d9tilov.android.database.getTextOrNull

private const val FROM_VERSION = 3
private const val TO_VERSION = 4
private const val TEXT_ENCODING_SHIFT = 2
private const val COL_TRANSACTION_ID = 0
private const val COL_TRANSACTION_CURRENCY = 1
private const val COL_TRANSACTION_SUM = 2
private const val COL_TRANSACTION_USD_SUM = 3
private const val PARAM_SUM = 1
private const val PARAM_USD_SUM = 2
private const val PARAM_TRANSACTION_ID = 3

val MIGRATION_3_4 =
    object : Migration(FROM_VERSION, TO_VERSION) {
        override fun migrate(connection: SQLiteConnection) {
            connection.execSQL("ALTER TABLE transactions RENAME TO transactions_v3")
            connection.execSQL(CREATE_TRANSACTIONS)
            val rowsToCopy = readMigratedTransactions(connection)
            rowsToCopy.forEach { row ->
                connection.execSQL(COPY_TRANSACTION) { statement ->
                    statement.bindLong(PARAM_SUM, row.sum)
                    statement.bindLong(PARAM_USD_SUM, row.usdCents)
                    statement.bindLong(PARAM_TRANSACTION_ID, row.id)
                }
            }
            finishAmountTableMigration(connection, "transactions")
            migrateAmountTables(connection) { stored, currency ->
                decodeLegacyAmount(stored)?.roundTo(currency.precision)?.toMoney(currency)?.value
            }
            removeUnsupportedCurrencies(connection)
            migrateCurrencyRates(connection)
        }

        private fun readMigratedTransactions(connection: SQLiteConnection): List<MigratedTransactionRow> =
            connection.prepare("SELECT id, currency, sum, usd_sum FROM transactions_v3").use { rows ->
                buildList {
                    while (rows.step()) {
                        toMigratedTransactionRow(rows)?.let(::add)
                    }
                }
            }

        private fun toMigratedTransactionRow(rows: SQLiteStatement): MigratedTransactionRow? {
            val currency = rows.getTextOrNull(COL_TRANSACTION_CURRENCY)?.let(Currency::fromCodeOrNull)
            val money =
                currency?.let {
                    decodeLegacyAmount(rows.getTextOrNull(COL_TRANSACTION_SUM))
                        ?.roundTo(it.precision)
                        ?.toMoney(it)
                }
            val usdPrecision = Currency.USD.precision
            val usdCents =
                decodeLegacyAmount(rows.getTextOrNull(COL_TRANSACTION_USD_SUM))
                    ?.roundTo(usdPrecision)
                    ?.toLongExact(usdPrecision)
            return if (money != null && usdCents != null) {
                MigratedTransactionRow(id = rows.getLong(COL_TRANSACTION_ID), sum = money.value, usdCents = usdCents)
            } else {
                null
            }
        }

        private fun removeUnsupportedCurrencies(connection: SQLiteConnection) {
            val codes = Currency.entries.map(Currency::code)
            val parameters = codes.joinToString { "?" }
            connection.execSQL("DELETE FROM currency WHERE id NOT IN ($parameters)") { statement ->
                codes.forEachIndexed { index, code -> statement.bindText(index + 1, code) }
            }
            connection.execSQL("UPDATE main_currency SET code = ? WHERE code NOT IN ($parameters)") { statement ->
                statement.bindText(1, DEFAULT_CURRENCY.code)
                codes.forEachIndexed { index, code -> statement.bindText(index + 2, code) }
            }
        }

        private fun migrateCurrencyRates(connection: SQLiteConnection) {
            val rates =
                connection.prepare("SELECT id, value FROM currency").use { rows ->
                    buildMap {
                        while (rows.step()) {
                            val rate = decodeLegacyAmount(rows.getTextOrNull(1)) ?: continue
                            put(rows.getText(0), rate.toPlainString())
                        }
                    }
                }
            rates.forEach { (code, rate) ->
                connection.execSQL("UPDATE currency SET value = ? WHERE id = ?") { statement ->
                    statement.bindText(1, rate)
                    statement.bindText(2, code)
                }
            }
        }
    }

private data class MigratedTransactionRow(
    val id: Long,
    val sum: Long,
    val usdCents: Long,
)

internal fun decodeLegacyAmount(stored: String?): Decimal? {
    if (stored == null) return null
    return try {
        Decimal(stored).movePoint(-TEXT_ENCODING_SHIFT).withoutTrailingFractionZeros()
    } catch (_: IllegalArgumentException) {
        null
    }
}

private const val CREATE_TRANSACTIONS = """
    CREATE TABLE transactions (
        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        clientId TEXT NOT NULL,
        type INTEGER NOT NULL,
        categoryId INTEGER NOT NULL,
        currency TEXT NOT NULL,
        sum INTEGER NOT NULL,
        usd_sum INTEGER NOT NULL,
        date INTEGER NOT NULL,
        description TEXT NOT NULL,
        qrCode TEXT,
        isRegular INTEGER NOT NULL,
        inStatistics INTEGER NOT NULL,
        latitude REAL NOT NULL,
        longitude REAL NOT NULL,
        photo TEXT,
        placeName TEXT,
        placeAddress TEXT,
        FOREIGN KEY(clientId) REFERENCES users(uid) ON UPDATE NO ACTION ON DELETE CASCADE
    )
"""

private const val COPY_TRANSACTION = """
    INSERT INTO transactions (
        id, clientId, type, categoryId, currency, sum, usd_sum,
        date, description, qrCode, isRegular, inStatistics, latitude, longitude, photo, placeName, placeAddress
    )
    SELECT id, clientId, type, categoryId, currency, ?, ?,
        date, description, qrCode, isRegular, inStatistics, latitude, longitude, photo, placeName, placeAddress
    FROM transactions_v3
    WHERE id = ?
"""
