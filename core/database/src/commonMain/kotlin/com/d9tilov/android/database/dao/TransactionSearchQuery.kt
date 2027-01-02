package com.d9tilov.android.database.dao

import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Decimal

data class TransactionSearchQuery(
    val amountQuery: Decimal?,
    val textPattern: String,
)

internal fun amountSearchPattern(amount: String?): String? =
    when {
        amount == null -> null
        '.' in amount -> amount.trimEnd('0').trimEnd('.')
        else -> "$amount*"
    }

private val transactionAmountText =
    Currency.entries
        .groupBy(Currency::precision)
        .entries
        .joinToString(separator = " ", prefix = "CASE ", postfix = " END") { (precision, currencies) ->
            val codes = currencies.joinToString { "'${it.code}'" }
            val factor = "1" + "0".repeat(precision)
            val amount =
                if (precision == 0) {
                    "CAST(t.sum AS TEXT)"
                } else {
                    """
                    (CASE WHEN t.sum < 0 THEN '-' ELSE '' END) ||
                    ltrim(CAST(t.sum / $factor AS TEXT), '-') ||
                    rtrim(rtrim('.' || printf('%0*d', $precision, abs(t.sum % $factor)), '0'), '.')
                    """.trimIndent()
                }
            "WHEN t.currency IN ($codes) THEN ($amount)"
        }

internal val TRANSACTION_SEARCH_QUERY =
    """
    SELECT t.* FROM transactions AS t
    WHERE t.clientId = :clientId AND t.type = :type AND t.date >= :from AND t.date <= :to
        AND (
            t.description GLOB :textPattern
            OR t.placeName GLOB :textPattern
            OR t.placeAddress GLOB :textPattern
            OR EXISTS (
                SELECT 1 FROM categories AS c
                WHERE c.id = t.categoryId AND c.clientId = t.clientId AND c.name GLOB :textPattern
            )
            OR (:amountPattern IS NOT NULL AND ($transactionAmountText) GLOB :amountPattern)
        )
    ORDER BY t.date DESC, t.id DESC
    """.trimIndent()
