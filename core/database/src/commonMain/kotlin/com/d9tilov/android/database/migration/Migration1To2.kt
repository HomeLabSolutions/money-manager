package com.d9tilov.android.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

private const val FROM_VERSION = 1
private const val TO_VERSION = 2

val MIGRATION_1_2 =
    object : Migration(FROM_VERSION, TO_VERSION) {
        override fun migrate(connection: SQLiteConnection) {
            connection.execSQL("ALTER TABLE users ADD COLUMN insightLanguage TEXT NOT NULL DEFAULT 'system'")
            connection.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `insights` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `clientId` TEXT NOT NULL,
                    `text` TEXT NOT NULL,
                    `createdDate` INTEGER NOT NULL
                )
                """.trimIndent(),
            )
            connection.execSQL(
                """
                CREATE INDEX IF NOT EXISTS `index_insights_clientId_createdDate`
                ON `insights` (`clientId`, `createdDate`)
                """.trimIndent(),
            )
        }
    }
