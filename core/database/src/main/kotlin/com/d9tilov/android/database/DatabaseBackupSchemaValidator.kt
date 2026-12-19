package com.d9tilov.android.database

import android.database.Cursor

internal object DatabaseBackupSchemaValidator {
    fun columnsToRestore(
        table: String,
        sourceQuery: (String) -> Cursor,
        destinationQuery: (String) -> Cursor,
        ignoredColumn: String? = null,
    ): Set<String> {
        val source = columns(sourceQuery, table).filterKeys { it != ignoredColumn }
        val destination = columns(destinationQuery, table)
        check(source.isNotEmpty() && destination.isNotEmpty()) { "Backup table is missing: $table" }

        val typesMatch = source.all { (name, column) -> destination[name]?.type == column.type }
        val requiredColumnsPresent = destination.all { (name, column) -> !column.required || name in source }
        check(typesMatch && requiredColumnsPresent) { "Backup table columns are not compatible: $table" }
        return source.keys
    }

    private fun columns(
        query: (String) -> Cursor,
        table: String,
    ): Map<String, Column> =
        query("PRAGMA table_info(${table.sqlIdentifier()})").use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow("name")
            val typeIndex = cursor.getColumnIndexOrThrow("type")
            val notNullIndex = cursor.getColumnIndexOrThrow("notnull")
            val defaultIndex = cursor.getColumnIndexOrThrow("dflt_value")
            val primaryKeyIndex = cursor.getColumnIndexOrThrow("pk")
            buildMap {
                while (cursor.moveToNext()) {
                    val requiresValue = cursor.getInt(notNullIndex) != 0 && cursor.isNull(defaultIndex)
                    val required = cursor.getInt(primaryKeyIndex) != 0 || requiresValue
                    put(cursor.getString(nameIndex), Column(cursor.getString(typeIndex), required))
                }
            }
        }

    private data class Column(
        val type: String,
        val required: Boolean,
    )
}

internal fun String.sqlIdentifier(): String {
    val quote = '"'
    return "$quote${replace(quote.toString(), "$quote$quote")}$quote"
}
