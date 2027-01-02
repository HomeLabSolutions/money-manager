package com.d9tilov.android.transaction.data.impl

import androidx.paging.PagingData
import com.d9tilov.android.category.domain.entity.Category
import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.core.model.TransactionType
import com.d9tilov.android.places.domain.model.LocationData
import com.d9tilov.android.places.domain.model.Place
import com.d9tilov.android.transaction.data.contract.TransactionSource
import com.d9tilov.android.transaction.domain.contract.TransactionRepo
import com.d9tilov.android.transaction.domain.model.TransactionDataModel
import com.d9tilov.android.transaction.domain.model.TransactionMinMaxDateModel
import com.d9tilov.android.widget.domain.contract.SpendingWidgetStateObserver
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class TransactionDataRepoTest {
    private val transactionSource = FakeTransactionSource()
    private var widgetNotificationsCount = 0
    private val spendingWidgetStateObserver =
        SpendingWidgetStateObserver {
            widgetNotificationsCount++
        }
    private val repository: TransactionRepo =
        TransactionDataRepo(
            transactionSource,
            spendingWidgetStateObserver,
        )

    private val testCategory =
        Category(
            id = 1L,
            clientId = "test-category-client-id",
            name = "Test Category",
            type = TransactionType.EXPENSE,
            icon = 1,
            color = 1,
            usageCount = 0,
            children = emptyList(),
            parent = null,
        )

    private val testTransaction =
        TransactionDataModel(
            id = 1L,
            clientId = "test-client-id",
            type = TransactionType.EXPENSE,
            categoryId = 1L,
            sum = Money(10_000, DEFAULT_CURRENCY),
            usdSum = Decimal(100),
            date = LocalDateTime(2024, 1, 1, 0, 0),
            description = "Test",
            qrCode = "",
            inStatistics = true,
            isRegular = false,
            place = Place(location = LocationData(0.0, 0.0)),
            photoUri = "",
        )

    @Test
    fun addTransactionShouldDelegateToTransactionSourceInsert() =
        runTest {
            repository.addTransaction(testTransaction)

            assertEquals(listOf(testTransaction), transactionSource.insertedTransactions)
            assertEquals(1, widgetNotificationsCount)
        }

    @Test
    fun getTransactionByIdShouldReturnTransactionFromSource() =
        runTest {
            transactionSource.transactionsById[1L] = testTransaction

            val result = repository.getTransactionById(1L).first()

            assertEquals(testTransaction.id, result.id)
            assertEquals(testTransaction.sum, result.sum)
            assertEquals(listOf(1L), transactionSource.requestedIds)
        }

    @Test
    fun getTransactionsByTypeInPeriodShouldReturnTransactionsFromSource() =
        runTest {
            val from = LocalDateTime(2024, 1, 1, 0, 0)
            val to = LocalDateTime(2024, 1, 31, 23, 59)
            transactionSource.periodTransactions = listOf(testTransaction)

            val result = repository.getTransactionsByTypeInPeriod(from, to, TransactionType.EXPENSE, true, true).first()

            assertEquals(1, result.size)
            assertEquals(testTransaction.id, result.first().id)
            assertEquals(
                listOf(TypeInPeriodRequest(from, to, TransactionType.EXPENSE, true, true)),
                transactionSource.typeInPeriodRequests,
            )
        }

    @Test
    fun getAllByCategoryShouldReturnTransactionsForCategory() =
        runTest {
            transactionSource.categoryTransactions[testCategory] = listOf(testTransaction)

            val result = repository.getAllByCategory(testCategory)

            assertEquals(1, result.size)
            assertEquals(testTransaction.id, result.first().id)
            assertEquals(listOf(testCategory), transactionSource.requestedCategories)
        }

    @Test
    fun getByCategoryInPeriodShouldReturnTransactionsForCategoryInPeriod() =
        runTest {
            val from = LocalDateTime(2024, 1, 1, 0, 0)
            val to = LocalDateTime(2024, 1, 31, 23, 59)
            transactionSource.categoryInPeriodTransactions = listOf(testTransaction)

            val result = repository.getByCategoryInPeriod(testCategory, from, to, true).first()

            assertEquals(1, result.size)
            assertEquals(testTransaction.id, result.first().id)
            assertEquals(
                listOf(CategoryInPeriodRequest(testCategory, from, to, true)),
                transactionSource.categoryInPeriodRequests,
            )
        }

    @Test
    fun getTransactionMinMaxDateShouldReturnMinMaxDatesFromSource() =
        runTest {
            val minMaxDate =
                TransactionMinMaxDateModel(
                    minDate = LocalDateTime(2024, 1, 1, 0, 0),
                    maxDate = LocalDateTime(2024, 12, 31, 23, 59),
                )
            transactionSource.minMaxDateResult = minMaxDate

            val result = repository.getTransactionMinMaxDate()

            assertEquals(minMaxDate.minDate, result.minDate)
            assertEquals(minMaxDate.maxDate, result.maxDate)
            assertEquals(1, transactionSource.minMaxDateCalls)
        }

    @Test
    fun updateShouldDelegateToTransactionSourceUpdate() =
        runTest {
            repository.update(testTransaction)

            assertEquals(listOf(testTransaction), transactionSource.updatedTransactions)
            assertEquals(1, widgetNotificationsCount)
        }

    @Test
    fun removeTransactionShouldDelegateToTransactionSourceRemove() =
        runTest {
            repository.removeTransaction(testTransaction)

            assertEquals(listOf(testTransaction), transactionSource.removedTransactions)
            assertEquals(1, widgetNotificationsCount)
        }

    private data class TypeInPeriodRequest(
        val from: LocalDateTime,
        val to: LocalDateTime,
        val transactionType: TransactionType,
        val onlyInStatistics: Boolean,
        val withRegular: Boolean,
    )

    private data class CategoryInPeriodRequest(
        val category: Category,
        val from: LocalDateTime,
        val to: LocalDateTime,
        val onlyInStatistics: Boolean,
    )

    private class FakeTransactionSource : TransactionSource {
        val insertedTransactions = mutableListOf<TransactionDataModel>()
        val updatedTransactions = mutableListOf<TransactionDataModel>()
        val removedTransactions = mutableListOf<TransactionDataModel>()
        val requestedIds = mutableListOf<Long>()
        val requestedCategories = mutableListOf<Category>()
        val typeInPeriodRequests = mutableListOf<TypeInPeriodRequest>()
        val categoryInPeriodRequests = mutableListOf<CategoryInPeriodRequest>()
        val transactionsById = mutableMapOf<Long, TransactionDataModel>()
        val categoryTransactions = mutableMapOf<Category, List<TransactionDataModel>>()
        var periodTransactions: List<TransactionDataModel> = emptyList()
        var categoryInPeriodTransactions: List<TransactionDataModel> = emptyList()
        var minMaxDateCalls = 0
        var minMaxDateResult =
            TransactionMinMaxDateModel(
                minDate = LocalDateTime(2024, 1, 1, 0, 0),
                maxDate = LocalDateTime(2024, 1, 1, 0, 0),
            )

        override suspend fun insert(transaction: TransactionDataModel) {
            insertedTransactions += transaction
        }

        override fun getById(id: Long): Flow<TransactionDataModel> {
            requestedIds += id
            return flowOf(requireNotNull(transactionsById[id]))
        }

        override fun getAllByTypePaging(transactionType: TransactionType): Flow<PagingData<TransactionDataModel>> =
            emptyFlow()

        override fun searchByTypePaging(
            transactionType: TransactionType,
            query: String,
        ): Flow<PagingData<TransactionDataModel>> = emptyFlow()

        override fun getAllByTypeInPeriod(
            from: LocalDateTime,
            to: LocalDateTime,
            transactionType: TransactionType,
            onlyInStatistics: Boolean,
            withRegular: Boolean,
        ): Flow<List<TransactionDataModel>> {
            typeInPeriodRequests += TypeInPeriodRequest(from, to, transactionType, onlyInStatistics, withRegular)
            return flowOf(periodTransactions)
        }

        override fun getByCategoryInPeriod(
            category: Category,
            from: LocalDateTime,
            to: LocalDateTime,
            onlyInStatistics: Boolean,
        ): Flow<List<TransactionDataModel>> {
            categoryInPeriodRequests += CategoryInPeriodRequest(category, from, to, onlyInStatistics)
            return flowOf(categoryInPeriodTransactions)
        }

        override suspend fun getAllByCategory(category: Category): List<TransactionDataModel> {
            requestedCategories += category
            return categoryTransactions[category].orEmpty()
        }

        override suspend fun getMinMaxDate(): TransactionMinMaxDateModel {
            minMaxDateCalls++
            return minMaxDateResult
        }

        override suspend fun update(transaction: TransactionDataModel) {
            updatedTransactions += transaction
        }

        override suspend fun remove(transaction: TransactionDataModel) {
            removedTransactions += transaction
        }
    }
}
