package com.d9tilov.android.database

import androidx.sqlite.SQLiteConnection

internal object DatabaseBackupSchemaValidator {
    fun columnsToRestore(
        table: String,
        sourceColumns: (String) -> Map<String, Column>,
        destinationColumns: (String) -> Map<String, Column>,
        ignoredColumn: String? = null,
    ): Set<String> {
        val source = sourceColumns(table).filterKeys { it != ignoredColumn }
        val destination = destinationColumns(table)
        check(source.isNotEmpty() && destination.isNotEmpty()) { "Backup table is missing: $table" }

        val typesMatch = source.all { (name, column) -> destination[name]?.type == column.type }
        val requiredColumnsPresent = destination.all { (name, column) -> !column.required || name in source }
        check(typesMatch && requiredColumnsPresent) { "Backup table columns are not compatible: $table" }
        return source.keys
    }

    fun columns(
        connection: SQLiteConnection,
        table: String,
    ): Map<String, Column> =
        connection.prepare("PRAGMA table_info(${table.sqlIdentifier()})").use { statement ->
            val names = statement.getColumnNames()
            val nameIndex = names.indexOf("name").also { check(it >= 0) }
            val typeIndex = names.indexOf("type").also { check(it >= 0) }
            val notNullIndex = names.indexOf("notnull").also { check(it >= 0) }
            val defaultIndex = names.indexOf("dflt_value").also { check(it >= 0) }
            val primaryKeyIndex = names.indexOf("pk").also { check(it >= 0) }
            buildMap {
                while (statement.step()) {
                    val requiresValue = statement.getInt(notNullIndex) != 0 && statement.isNull(defaultIndex)
                    val required = statement.getInt(primaryKeyIndex) != 0 || requiresValue
                    put(statement.getText(nameIndex), Column(statement.getText(typeIndex), required))
                }
            }
        }

    internal data class Column(
        val type: String,
        val required: Boolean,
    )
}
