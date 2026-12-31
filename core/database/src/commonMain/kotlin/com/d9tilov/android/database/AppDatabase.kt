package com.d9tilov.android.database

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.DeleteColumn
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.room.migration.AutoMigrationSpec
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.d9tilov.android.database.AppDatabase.Companion.VERSION_NUMBER
import com.d9tilov.android.database.converters.CurrencyConverter
import com.d9tilov.android.database.converters.DateConverter
import com.d9tilov.android.database.converters.ModelTypeConverter
import com.d9tilov.android.database.dao.BudgetDao
import com.d9tilov.android.database.dao.CategoryDao
import com.d9tilov.android.database.dao.CurrencyListDao
import com.d9tilov.android.database.dao.GoalDao
import com.d9tilov.android.database.dao.InsightDao
import com.d9tilov.android.database.dao.MainCurrencyDao
import com.d9tilov.android.database.dao.RegularTransactionDao
import com.d9tilov.android.database.dao.TransactionDao
import com.d9tilov.android.database.dao.UserDao
import com.d9tilov.android.database.entity.BudgetDbModel
import com.d9tilov.android.database.entity.CategoryDbModel
import com.d9tilov.android.database.entity.CurrencyDbModel
import com.d9tilov.android.database.entity.GoalDbModel
import com.d9tilov.android.database.entity.InsightDbModel
import com.d9tilov.android.database.entity.MainCurrencyDbModel
import com.d9tilov.android.database.entity.RegularTransactionDbModel
import com.d9tilov.android.database.entity.TransactionDbModel
import com.d9tilov.android.database.entity.UserDbModel
import com.d9tilov.android.database.migration.MIGRATION_1_2
import com.d9tilov.android.database.migration.MIGRATION_2_3
import com.d9tilov.android.database.migration.MIGRATION_3_4

@Database(
    entities = [
        UserDbModel::class,
        CategoryDbModel::class,
        TransactionDbModel::class,
        BudgetDbModel::class,
        CurrencyDbModel::class,
        MainCurrencyDbModel::class,
        RegularTransactionDbModel::class,
        GoalDbModel::class,
        InsightDbModel::class,
    ],
    autoMigrations = [
        AutoMigration(from = 4, to = 5, spec = AppDatabase.RemoveSetupFlag::class),
        AutoMigration(from = 5, to = 6, spec = AppDatabase.InitializeSavingsCurrency::class),
    ],
    version = VERSION_NUMBER,
    exportSchema = true,
)
@ConstructedBy(AppDatabaseConstructor::class)
@TypeConverters(
    CurrencyConverter::class,
    DateConverter::class,
    ModelTypeConverter::class,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    abstract fun categoryDao(): CategoryDao

    abstract fun transactionDao(): TransactionDao

    abstract fun budgetDao(): BudgetDao

    abstract fun currencyDao(): CurrencyListDao

    abstract fun mainCurrencyDao(): MainCurrencyDao

    abstract fun regularTransactionDao(): RegularTransactionDao

    abstract fun goalDao(): GoalDao

    abstract fun insightDao(): InsightDao

    @DeleteColumn(tableName = "users", columnName = "showPrepopulate")
    class RemoveSetupFlag : AutoMigrationSpec

    class InitializeSavingsCurrency : AutoMigrationSpec {
        override fun onPostMigrate(connection: SQLiteConnection) {
            connection.execSQL(INITIALIZE_SAVINGS_CURRENCY_SQL)
        }
    }

    companion object {
        const val VERSION_NUMBER = 6
    }
}

internal expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase>

internal const val INITIALIZE_SAVINGS_CURRENCY_SQL = "UPDATE budget SET saveCurrency = currency"

fun RoomDatabase.Builder<AppDatabase>.configureAppDatabase(): RoomDatabase.Builder<AppDatabase> =
    addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
