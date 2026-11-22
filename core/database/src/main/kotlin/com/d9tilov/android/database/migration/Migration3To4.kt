package com.d9tilov.android.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Decimal

private const val FROM_VERSION = 3
private const val TO_VERSION = 4
private const val TEXT_ENCODING_SHIFT = 2

val MIGRATION_3_4 =
    object : Migration(FROM_VERSION, TO_VERSION) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE transactions RENAME TO transactions_v3")
            db.execSQL(CREATE_TRANSACTIONS)
            val usdPrecision = Currency.USD.precision
            db.query("SELECT id, currency, sum, usd_sum FROM transactions_v3").use { rows ->
                val usdSumIndex = rows.getColumnIndexOrThrow("usd_sum")
                while (rows.moveToNext()) {
                    val id = rows.getLong(0)
                    val currency = Currency.fromCodeOrNull(rows.getString(1))
                    val money =
                        currency?.let {
                            decodeLegacyAmount(rows.getString(2))
                                ?.roundTo(it.precision)
                                ?.toMoney(it)
                        } ?: continue
                    val usdCents =
                        decodeLegacyAmount(rows.getString(usdSumIndex))
                            ?.roundTo(usdPrecision)
                            ?.toLongExact(usdPrecision)
                    if (usdCents != null) {
                        db.execSQL(COPY_TRANSACTION, arrayOf(money.value, usdCents, id))
                    }
                }
            }
            finishAmountTableMigration(db, "transactions")
            migrateAmountTables(db) { stored, currency ->
                decodeLegacyAmount(stored)?.roundTo(currency.precision)?.toMoney(currency)?.value
            }
            removeUnsupportedCurrencies(db)
            migrateCurrencyRates(db)
        }

        private fun removeUnsupportedCurrencies(db: SupportSQLiteDatabase) {
            val codes = Currency.entries.map(Currency::code)
            val parameters = codes.joinToString { "?" }
            db.execSQL("DELETE FROM currency WHERE id NOT IN ($parameters)", codes.toTypedArray())
            db.execSQL(
                "UPDATE main_currency SET code = ? WHERE code NOT IN ($parameters)",
                (listOf(DEFAULT_CURRENCY.code) + codes).toTypedArray(),
            )
        }

        private fun migrateCurrencyRates(db: SupportSQLiteDatabase) {
            val rates =
                db.query("SELECT id, value FROM currency").use { rows ->
                    buildMap {
                        while (rows.moveToNext()) {
                            val rate = decodeLegacyAmount(rows.getString(1)) ?: continue
                            put(rows.getString(0), rate.toPlainString())
                        }
                    }
                }
            rates.forEach { (code, rate) ->
                db.execSQL("UPDATE currency SET value = ? WHERE id = ?", arrayOf(rate, code))
            }
        }
    }

internal fun decodeLegacyAmount(stored: String): Decimal? =
    try {
        Decimal(stored).movePoint(-TEXT_ENCODING_SHIFT).withoutTrailingFractionZeros()
    } catch (_: IllegalArgumentException) {
        null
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
