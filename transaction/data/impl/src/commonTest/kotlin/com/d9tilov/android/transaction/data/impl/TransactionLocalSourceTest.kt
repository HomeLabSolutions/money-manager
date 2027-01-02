package com.d9tilov.android.transaction.data.impl

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.room.RoomRawQuery
import com.d9tilov.android.category.domain.entity.Category
import com.d9tilov.android.core.model.TransactionType
import com.d9tilov.android.core.utils.getEndOfDay
import com.d9tilov.android.core.utils.getStartOfDay
import com.d9tilov.android.database.dao.TransactionDao
import com.d9tilov.android.database.entity.TransactionDbModel
import com.d9tilov.android.database.entity.TransactionMinMaxDateDbModel
import com.d9tilov.android.datastore.PreferencesStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class TransactionLocalSourceTest {
    private val preferencesStore = PreferencesStore(FakePreferencesDataStore())
    private val transactionDao = FakeTransactionDao()

    @Test
    fun ordinaryPagerUsesTheUnfilteredDaoMethod() =
        runTest {
            preferencesStore.updateUid(CURRENT_USER_ID)
            val pagingSource =
                TransactionLocalSource(
                    ioDispatcher = StandardTestDispatcher(testScheduler),
                    preferencesStore = preferencesStore,
                    transactionDao = transactionDao,
                )

            pagingSource.getAllByTypePaging(TransactionType.EXPENSE).first()

            assertEquals(1, transactionDao.getAllByTypeCalls.size)
            val call = transactionDao.getAllByTypeCalls.single()
            assertEquals(CURRENT_USER_ID, call.clientId)
            assertEquals(TransactionType.EXPENSE.value, call.type)
        }

    @Test
    fun searchPagerPassesTheCurrentUserAndDecimalQueryToTheSearchDaoMethod() =
        runTest {
            preferencesStore.updateUid(CURRENT_USER_ID)
            val pagingSource =
                TransactionLocalSource(
                    ioDispatcher = StandardTestDispatcher(testScheduler),
                    preferencesStore = preferencesStore,
                    transactionDao = transactionDao,
                )

            pagingSource.searchByTypePaging(TransactionType.EXPENSE, " 1 234,50 ").first()

            assertEquals(1, transactionDao.searchByTypeQueryCalls.size)
            val call = transactionDao.searchByTypeQueryCalls.single()
            assertEquals(CURRENT_USER_ID, call.clientId)
            assertEquals(TransactionType.EXPENSE.value, call.type)
            assertEquals("*1 234,50*", call.textPattern)
            assertEquals("1234.50", call.amountQuery)
        }

    @Test
    fun getMinMaxDateReturnsDatesOnlyForTheCurrentUser() =
        runTest {
            val currentUserDates =
                TransactionMinMaxDateDbModel(
                    minDate = LocalDateTime(2025, 1, 1, 0, 0),
                    maxDate = LocalDateTime(2025, 12, 31, 0, 0),
                )
            preferencesStore.updateUid(CURRENT_USER_ID)
            transactionDao.minMaxDateByUid[CURRENT_USER_ID] = currentUserDates
            val source =
                TransactionLocalSource(
                    ioDispatcher = StandardTestDispatcher(testScheduler),
                    preferencesStore = preferencesStore,
                    transactionDao = transactionDao,
                )

            val result = source.getMinMaxDate()

            assertEquals(currentUserDates.minDate, result.minDate)
            assertEquals(currentUserDates.maxDate, result.maxDate)
            assertEquals(listOf(CURRENT_USER_ID), transactionDao.minMaxDateUids)
        }

    @Test
    fun getAllByTypeInPeriodDelegatesAllFilterCombinationsToDao() =
        runTest {
            preferencesStore.updateUid(CURRENT_USER_ID)
            val source =
                TransactionLocalSource(
                    ioDispatcher = StandardTestDispatcher(testScheduler),
                    preferencesStore = preferencesStore,
                    transactionDao = transactionDao,
                )
            val filterCombinations =
                listOf(
                    false to false,
                    false to true,
                    true to false,
                    true to true,
                )

            filterCombinations.forEach { (onlyInStatistics, withRegular) ->
                source
                    .getAllByTypeInPeriod(
                        FROM,
                        TO,
                        TransactionType.EXPENSE,
                        onlyInStatistics,
                        withRegular,
                    ).first()
            }

            assertEquals(
                filterCombinations.map { (onlyInStatistics, withRegular) ->
                    AllByTypeInPeriodCall(
                        clientId = CURRENT_USER_ID,
                        from = FROM.getStartOfDay(),
                        to = TO.getEndOfDay(),
                        type = TransactionType.EXPENSE.value,
                        onlyInStatistics = onlyInStatistics,
                        withRegular = withRegular,
                    )
                },
                transactionDao.allByTypeInPeriodCalls,
            )
        }

    @Test
    fun getByCategoryInPeriodDelegatesStatisticsFilterToDao() =
        runTest {
            preferencesStore.updateUid(CURRENT_USER_ID)
            val source =
                TransactionLocalSource(
                    ioDispatcher = StandardTestDispatcher(testScheduler),
                    preferencesStore = preferencesStore,
                    transactionDao = transactionDao,
                )

            listOf(false, true).forEach { onlyInStatistics ->
                source.getByCategoryInPeriod(CATEGORY, FROM, TO, onlyInStatistics).first()
            }

            assertEquals(
                listOf(false, true).map { onlyInStatistics ->
                    ByCategoryIdInPeriodCall(
                        uid = CURRENT_USER_ID,
                        categoryId = CATEGORY.id,
                        from = FROM,
                        to = TO,
                        onlyInStatistics = onlyInStatistics,
                    )
                },
                transactionDao.byCategoryIdInPeriodCalls,
            )
        }

    private class FakePreferencesDataStore(
        initialPreferences: Preferences = emptyPreferences(),
    ) : DataStore<Preferences> {
        private val state = MutableStateFlow(initialPreferences)
        override val data: Flow<Preferences> = state

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            transform(state.value).also { state.value = it }
    }

    private data class GetAllByTypeCall(
        val clientId: String,
        val from: LocalDateTime,
        val to: LocalDateTime,
        val type: Int,
    )

    private data class SearchByTypeQueryCall(
        val clientId: String,
        val from: LocalDateTime,
        val to: LocalDateTime,
        val type: Int,
        val textPattern: String,
        val amountQuery: String?,
    )

    private data class AllByTypeInPeriodCall(
        val clientId: String,
        val from: LocalDateTime,
        val to: LocalDateTime,
        val type: Int,
        val onlyInStatistics: Boolean,
        val withRegular: Boolean,
    )

    private data class ByCategoryIdInPeriodCall(
        val uid: String,
        val categoryId: Long,
        val from: LocalDateTime,
        val to: LocalDateTime,
        val onlyInStatistics: Boolean,
    )

    private class EmptyTransactionPagingSource : PagingSource<Int, TransactionDbModel>() {
        override fun getRefreshKey(state: PagingState<Int, TransactionDbModel>): Int? = null

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TransactionDbModel> =
            LoadResult.Page(
                data = emptyList(),
                prevKey = null,
                nextKey = null,
            )
    }

    private class FakeTransactionDao : TransactionDao {
        val getAllByTypeCalls = mutableListOf<GetAllByTypeCall>()
        val searchByTypeQueryCalls = mutableListOf<SearchByTypeQueryCall>()
        val allByTypeInPeriodCalls = mutableListOf<AllByTypeInPeriodCall>()
        val byCategoryIdInPeriodCalls = mutableListOf<ByCategoryIdInPeriodCall>()
        val minMaxDateUids = mutableListOf<String>()
        val minMaxDateByUid = mutableMapOf<String, TransactionMinMaxDateDbModel>()

        override fun getAllByType(
            clientId: String,
            from: LocalDateTime,
            to: LocalDateTime,
            type: Int,
        ): PagingSource<Int, TransactionDbModel> {
            getAllByTypeCalls += GetAllByTypeCall(clientId, from, to, type)
            return EmptyTransactionPagingSource()
        }

        override fun searchByTypeQuery(
            clientId: String,
            from: LocalDateTime,
            to: LocalDateTime,
            type: Int,
            textPattern: String,
            amountQuery: String?,
        ): PagingSource<Int, TransactionDbModel> {
            searchByTypeQueryCalls += SearchByTypeQueryCall(clientId, from, to, type, textPattern, amountQuery)
            return EmptyTransactionPagingSource()
        }

        override fun searchTransactions(query: RoomRawQuery): PagingSource<Int, TransactionDbModel> =
            EmptyTransactionPagingSource()

        override fun getAllByTypeInPeriod(
            clientId: String,
            from: LocalDateTime,
            to: LocalDateTime,
            type: Int,
            onlyInStatistics: Boolean,
            withRegular: Boolean,
        ): Flow<List<TransactionDbModel>> {
            allByTypeInPeriodCalls +=
                AllByTypeInPeriodCall(
                    clientId = clientId,
                    from = from,
                    to = to,
                    type = type,
                    onlyInStatistics = onlyInStatistics,
                    withRegular = withRegular,
                )
            return flowOf(emptyList())
        }

        override fun getById(
            uid: String,
            id: Long,
        ): Flow<TransactionDbModel> = emptyFlow()

        override suspend fun getByCategoryId(
            uid: String,
            categoryId: Long,
        ): List<TransactionDbModel> = emptyList()

        override fun getByCategoryIdInPeriod(
            uid: String,
            categoryId: Long,
            from: LocalDateTime,
            to: LocalDateTime,
            onlyInStatistics: Boolean,
        ): Flow<List<TransactionDbModel>> {
            byCategoryIdInPeriodCalls += ByCategoryIdInPeriodCall(uid, categoryId, from, to, onlyInStatistics)
            return flowOf(emptyList())
        }

        override suspend fun insert(transaction: TransactionDbModel) = Unit

        override suspend fun getItemsCountInDay(
            uid: String,
            type: Int,
            from: LocalDateTime,
            to: LocalDateTime,
        ): Int = 0

        override suspend fun getCountByCurrencyCode(
            uid: String,
            code: String,
        ): Int = 0

        override suspend fun getMinMaxDate(uid: String): TransactionMinMaxDateDbModel {
            minMaxDateUids += uid
            return requireNotNull(minMaxDateByUid[uid])
        }

        override suspend fun update(transaction: TransactionDbModel) = Unit

        override suspend fun delete(
            clientId: String,
            id: Long,
        ) = Unit

        override suspend fun deleteByCategoryId(
            clientId: String,
            categoryId: Long,
        ) = Unit
    }

    private companion object {
        const val CURRENT_USER_ID = "current-user"
        val FROM = LocalDateTime(2025, 1, 1, 0, 0)
        val TO = LocalDateTime(2025, 1, 31, 23, 59, 59)
        val CATEGORY =
            Category(
                id = 1,
                clientId = CURRENT_USER_ID,
                name = "Food",
                type = TransactionType.EXPENSE,
                icon = 0,
                color = 0,
                usageCount = 0,
                children = emptyList(),
                parent = null,
            )
    }
}
