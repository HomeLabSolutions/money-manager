package com.d9tilov.android.database

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement

internal fun String.sqlIdentifier(): String {
    val quote = '"'
    return "$quote${replace(quote.toString(), "$quote$quote")}$quote"
}

internal inline fun SQLiteConnection.execSQL(
    sql: String,
    bind: (SQLiteStatement) -> Unit,
) {
    prepare(sql).use { statement ->
        bind(statement)
        statement.step()
    }
}

internal fun SQLiteStatement.getTextOrNull(index: Int): String? = if (isNull(index)) null else getText(index)
