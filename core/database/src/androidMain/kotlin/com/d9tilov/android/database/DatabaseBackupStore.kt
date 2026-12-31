package com.d9tilov.android.database

import android.database.Cursor
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.io.File

private const val MIN_BACKUP_VERSION = 4

@SingleIn(AppScope::class)
@Inject
class DatabaseBackupStore(
    private val database: AppDatabase,
) {
    fun restore(
        file: File,
        uid: String,
    ) {
        SQLiteDatabase.openDatabase(file.absolutePath, null, SQLiteDatabase.OPEN_READONLY).use { source ->
            validateBackup(source, uid)
            database.runInTransaction {
                val destination = database.openHelper.writableDatabase
                val columnsByTable =
                    backupTables().associateWith { table ->
                        DatabaseBackupSchemaValidator.columnsToRestore(
                            table = table,
                            sourceColumns = { source.rawQuery(tableInfoSql(it), null).readColumns() },
                            destinationColumns = { destination.query(tableInfoSql(it)).readColumns() },
                            ignoredColumn = if (table == "users") "showPrepopulate" else null,
                        )
                    }
                destination.execSQL("PRAGMA defer_foreign_keys = ON")
                columnsByTable.keys.forEach { table -> destination.execSQL("DELETE FROM ${table.sqlIdentifier()}") }
                columnsByTable.forEach { (table, columns) ->
                    val projection = columns.joinToString { it.sqlIdentifier() }
                    source.rawQuery("SELECT $projection FROM ${table.sqlIdentifier()}", null).use { cursor ->
                        while (cursor.moveToNext()) {
                            val values = android.content.ContentValues()
                            DatabaseUtils.cursorRowToContentValues(cursor, values)
                            destination.insert(table.sqlIdentifier(), SQLiteDatabase.CONFLICT_ABORT, values)
                        }
                    }
                }
                if ("saveCurrency" !in columnsByTable.getValue("budget")) {
                    destination.execSQL(INITIALIZE_SAVINGS_CURRENCY_SQL)
                }
            }
        }
    }

    fun snapshot(file: File) {
        // The app uses TRUNCATE journaling. Hold a write transaction so the main
        // database file cannot change while it is copied for upload.
        database.runInTransaction {
            val source = database.openHelper.writableDatabase
            check(!source.isWriteAheadLoggingEnabled) { "A file snapshot requires rollback journaling" }
            File(source.path).copyTo(file, overwrite = true)
        }
    }

    private fun validateBackup(
        backup: SQLiteDatabase,
        uid: String,
    ) {
        check(
            backup.version in MIN_BACKUP_VERSION..AppDatabase.VERSION_NUMBER,
        ) { "Backup database version is not supported" }
        check(backup.isDatabaseIntegrityOk) { "Backup database is corrupted" }
        backup.rawQuery("PRAGMA foreign_key_check", null).use { cursor ->
            check(!cursor.moveToFirst()) { "Backup database contains broken references" }
        }
        backup.rawQuery("SELECT uid FROM users WHERE uid = ?", arrayOf(uid)).use { cursor ->
            check(cursor.moveToFirst()) { "Backup does not contain the current user" }
        }
    }

    private fun backupTables(): List<String> =
        database.openHelper.writableDatabase
            .query(
                """
                SELECT name FROM sqlite_master
                WHERE type = 'table'
                  AND name NOT GLOB 'sqlite_*'
                  AND name NOT IN ('android_metadata', 'room_master_table')
                ORDER BY name
                """.trimIndent(),
            ).use { cursor ->
                buildList {
                    while (cursor.moveToNext()) add(cursor.getString(0))
                }
            }

    private fun tableInfoSql(table: String): String = "PRAGMA table_info(${table.sqlIdentifier()})"

    private fun Cursor.readColumns(): Map<String, DatabaseBackupSchemaValidator.Column> =
        use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow("name")
            val typeIndex = cursor.getColumnIndexOrThrow("type")
            val notNullIndex = cursor.getColumnIndexOrThrow("notnull")
            val defaultIndex = cursor.getColumnIndexOrThrow("dflt_value")
            val primaryKeyIndex = cursor.getColumnIndexOrThrow("pk")
            buildMap {
                while (cursor.moveToNext()) {
                    val requiresValue = cursor.getInt(notNullIndex) != 0 && cursor.isNull(defaultIndex)
                    val required = cursor.getInt(primaryKeyIndex) != 0 || requiresValue
                    put(
                        cursor.getString(nameIndex),
                        DatabaseBackupSchemaValidator.Column(cursor.getString(typeIndex), required),
                    )
                }
            }
        }
}
