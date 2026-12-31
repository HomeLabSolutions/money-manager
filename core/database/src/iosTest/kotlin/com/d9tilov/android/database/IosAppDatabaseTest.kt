package com.d9tilov.android.database

import androidx.paging.PagingSource
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.d9tilov.android.database.entity.CategoryDbModel
import com.d9tilov.android.database.entity.TransactionDbModel
import com.d9tilov.android.database.entity.UserDbModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class IosAppDatabaseTest {
    @Test
    fun inMemoryAppDatabaseInsertsAndSearchesTransactionsViaRoomRawQuery() =
        runTest {
            val database =
                Room
                    .inMemoryDatabaseBuilder<AppDatabase>()
                    .setDriver(BundledSQLiteDriver())
                    .configureAppDatabase()
                    .build()
            try {
                val uid = "ios-user"
                database.userDao().insert(
                    UserDbModel(
                        uid = uid,
                        firstName = "Test",
                        lastName = "User",
                        photoUrl = null,
                        fiscalDay = 1,
                        insightLanguage = "en",
                    ),
                )
                database.categoryDao().create(
                    CategoryDbModel(
                        id = 1L,
                        uid = uid,
                        parentId = -1L,
                        type = 0,
                        name = "Coffee",
                        iconNameOrdinal = 0,
                        colorNameOrdinal = 0,
                        usageCount = 0,
                    ),
                )
                database.transactionDao().insert(
                    TransactionDbModel(
                        id = 10L,
                        clientId = uid,
                        type = 0,
                        categoryId = 1L,
                        currency = "USD",
                        sum = 1250L,
                        usdSum = 1250L,
                        date = LocalDateTime(2026, 5, 1, 12, 0),
                        description = "Morning Espresso",
                        qrCode = null,
                        isRegular = false,
                        inStatistics = true,
                        latitude = 0.0,
                        longitude = 0.0,
                        photoUri = null,
                        placeName = "Specialty Cafe",
                        placeAddress = "Main St",
                    ),
                )

                val stored = database.transactionDao().getById(uid, 10L).first()
                assertEquals("Morning Espresso", stored.description)

                val pagingSource =
                    database.transactionDao().searchByTypeQuery(
                        clientId = uid,
                        from = LocalDateTime(2026, 1, 1, 0, 0),
                        to = LocalDateTime(2026, 12, 31, 23, 59),
                        type = 0,
                        textPattern = "*missing*",
                        amountQuery = "12.5",
                    )
                val result =
                    pagingSource.load(
                        PagingSource.LoadParams.Refresh(
                            key = null,
                            loadSize = 10,
                            placeholdersEnabled = false,
                        ),
                    )
                val ids = (result as PagingSource.LoadResult.Page).data.map { it.id }
                assertEquals(listOf(10L), ids)
            } finally {
                database.close()
            }
        }
}
