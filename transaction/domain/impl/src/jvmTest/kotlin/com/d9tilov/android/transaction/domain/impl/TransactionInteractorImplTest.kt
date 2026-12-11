package com.d9tilov.android.transaction.domain.impl

import com.d9tilov.android.budget.domain.contract.BudgetInteractor
import com.d9tilov.android.budget.domain.model.BudgetData
import com.d9tilov.android.category.domain.contract.CategoryInteractor
import com.d9tilov.android.category.domain.entity.Category
import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.ExecutionPeriod
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.core.model.TransactionType
import com.d9tilov.android.core.utils.currentDate
import com.d9tilov.android.core.utils.currentDateTime
import com.d9tilov.android.core.utils.getEndOfDay
import com.d9tilov.android.core.utils.getStartOfDay
import com.d9tilov.android.currency.domain.contract.CurrencyInteractor
import com.d9tilov.android.currency.domain.model.CurrencyMetaData
import com.d9tilov.android.currency.domain.model.CurrencyRate
import com.d9tilov.android.places.domain.model.LocationData
import com.d9tilov.android.places.domain.model.Place
import com.d9tilov.android.transaction.domain.contract.TransactionInteractor
import com.d9tilov.android.transaction.domain.contract.TransactionRepo
import com.d9tilov.android.transaction.domain.model.Transaction
import com.d9tilov.android.transaction.domain.model.TransactionDataModel
import com.d9tilov.android.transaction.domain.model.TransactionMinMaxDateModel
import com.d9tilov.android.transaction.domain.model.TransactionSpendingTodayModel
import com.d9tilov.android.transaction.regular.domain.contract.RegularTransactionInteractor
import com.d9tilov.android.transaction.regular.domain.model.RegularTransaction
import com.d9tilov.android.user.domain.contract.UserInteractor
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number
import kotlinx.datetime.plus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TransactionInteractorImplTest {
    private val transactionRepo: TransactionRepo = mockk(relaxed = true)
    private val regularTransactionInteractor: RegularTransactionInteractor = mockk(relaxed = true)
    private val categoryInteractor: CategoryInteractor = mockk(relaxed = true)
    private val userInteractor: UserInteractor = mockk(relaxed = true)
    private val currencyInteractor: CurrencyInteractor = mockk(relaxed = true)
    private val budgetInteractor: BudgetInteractor = mockk(relaxed = true)
    private val interactor: TransactionInteractor by lazy {
        TransactionInteractorImpl(
            transactionRepo = transactionRepo,
            regularTransactionInteractor = regularTransactionInteractor,
            categoryInteractor = categoryInteractor,
            userInteractor = userInteractor,
            currencyInteractor = currencyInteractor,
            budgetInteractor = budgetInteractor,
        )
    }

    private val testCurrencyMetaData =
        CurrencyMetaData(
            clientId = "test-currency-client-id",
            code = "USD",
            symbol = "$",
        )

    private val testCurrency =
        CurrencyRate(
            code = "USD",
            symbol = "$",
            value = Decimal.ONE,
            lastUpdateTime = 0L,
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

    private val testBudget =
        BudgetData(
            id = 1L,
            clientId = "test-client-id",
            sum = Money(100_000L, DEFAULT_CURRENCY),
            saveSum = Money(10_000L, DEFAULT_CURRENCY),
            createdDate = LocalDateTime(2024, 1, 1, 0, 0),
        )

    @Before
    fun setup() {
        coEvery { currencyInteractor.sumAtExchangeRates(any(), DEFAULT_CURRENCY) } answers {
            firstArg<Map<Currency, Decimal>>().getValue(DEFAULT_CURRENCY)
        }
        coEvery { currencyInteractor.getMainCurrency() } returns testCurrencyMetaData
        every { currencyInteractor.getMainCurrencyFlow() } returns flowOf(testCurrencyMetaData)
        coEvery { currencyInteractor.toUsd(any(), any()) } returns Decimal.TEN
        coEvery { currencyInteractor.toTargetCurrency(any(), any()) } returns Decimal.TEN
        coEvery { currencyInteractor.getCurrencyByCode(any()) } returns testCurrency
        coEvery { categoryInteractor.getCategoryById(any()) } returns testCategory
        coEvery { budgetInteractor.get() } returns flowOf(testBudget)
    }

    @Test
    fun `annual allowance stays uniform at start middle and end of month including leap year`() =
        runTest {
            coEvery { userInteractor.getFiscalDay() } returns 1
            every { budgetInteractor.get() } returns flowOf(testBudget.copy(saveSum = Money(0L, DEFAULT_CURRENCY)))
            every {
                transactionRepo.getTransactionsByTypeInPeriod(any(), any(), any(), true, false)
            } returns flowOf(emptyList())
            mockkStatic(::currentDateTime)
            try {
                val dates =
                    listOf(
                        LocalDateTime(2023, 1, 1, 12, 0),
                        LocalDateTime(2023, 1, 17, 12, 0),
                        LocalDateTime(2023, 1, 31, 12, 0),
                        LocalDateTime(2024, 2, 29, 12, 0),
                        LocalDateTime(2024, 12, 31, 12, 0),
                    )
                for (date in dates) {
                    every { currentDateTime() } returns date
                    every { currentDate() } returns date.date
                    val yearlyExpense = if (date.year == 2024) Decimal("3660") else Decimal("3650")
                    val template =
                        RegularTransaction.EMPTY.copy(
                            createdDate = LocalDateTime(2023, 1, 1, 0, 0),
                            executionPeriod = ExecutionPeriod.EveryYear(month = 12, dayOfMonth = 1),
                        )
                    every { regularTransactionInteractor.getAll(TransactionType.EXPENSE) } returns
                        flowOf(listOf(template.copy(sum = yearlyExpense.toMoney(DEFAULT_CURRENCY))))
                    every { regularTransactionInteractor.getAll(TransactionType.INCOME) } returns
                        flowOf(
                            listOf(
                                template.copy(
                                    type = TransactionType.INCOME,
                                    sum = (yearlyExpense * Decimal(2)).toMoney(DEFAULT_CURRENCY),
                                ),
                            ),
                        )

                    val result = interactor.ableToSpendToday().first()

                    assertTrue(result is TransactionSpendingTodayModel.NORMAL)
                    assertEquals(0, (result as TransactionSpendingTodayModel.NORMAL).trSum.compareTo(Decimal.TEN))
                }
            } finally {
                unmockkStatic(::currentDateTime)
            }
        }

    @Test
    fun `annual execution adds full payment once and preserves schedule`() =
        runTest {
            val today = currentDate()
            val yesterday = today.plus(-1, DateTimeUnit.DAY)
            val period = ExecutionPeriod.EveryYear(today.month.number, today.day, yesterday.getStartOfDay())
            val template =
                RegularTransaction.EMPTY.copy(
                    id = 1L,
                    sum = Money(365_000, DEFAULT_CURRENCY),
                    category = testCategory,
                    createdDate = yesterday.getStartOfDay(),
                    executionPeriod = period,
                )
            var persisted = template
            every { regularTransactionInteractor.getAll(TransactionType.EXPENSE) } answers {
                flow { emit(listOf(persisted)) }
            }
            coEvery { regularTransactionInteractor.update(any()) } answers { persisted = firstArg() }

            assertEquals(listOf(template), interactor.executeRegularIfNeeded(TransactionType.EXPENSE))
            assertTrue(interactor.executeRegularIfNeeded(TransactionType.EXPENSE).isEmpty())

            coVerify(exactly = 1) {
                transactionRepo.addTransaction(
                    match { it.sum == template.sum && it.date == today.getStartOfDay() && it.isRegular },
                )
            }
            assertEquals(period.copy(lastExecDate = today.getStartOfDay()), persisted.executionPeriod)
        }

    @Test
    fun `regular execution returns all added transactions`() =
        runTest {
            val yesterday = currentDate().plus(-1, DateTimeUnit.DAY)
            val template =
                RegularTransaction.EMPTY.copy(
                    id = 1L,
                    category = testCategory,
                    createdDate = yesterday.getStartOfDay(),
                    executionPeriod = ExecutionPeriod.EveryDay(yesterday.getStartOfDay()),
                )
            coEvery { regularTransactionInteractor.getAll(TransactionType.EXPENSE) } returns
                flowOf(listOf(template, template.copy(id = 2L, pushEnabled = false)))

            val addedTransactions = interactor.executeRegularIfNeeded(TransactionType.EXPENSE)

            assertEquals(listOf(template, template.copy(id = 2L, pushEnabled = false)), addedTransactions)
            coVerify(exactly = 2) { transactionRepo.addTransaction(any()) }
        }

    @Test
    fun `addTransaction should add transaction and update category usage count`() =
        runTest {
            val transaction =
                Transaction.EMPTY.copy(
                    type = TransactionType.EXPENSE,
                    category = testCategory,
                    sum = Money(10_000, DEFAULT_CURRENCY),
                )

            coEvery { categoryInteractor.getCategoryById(1L) } returns testCategory
            coEvery { categoryInteractor.update(any()) } returns Unit
            coEvery { transactionRepo.addTransaction(any()) } returns Unit

            interactor.addTransaction(transaction)

            coVerify { transactionRepo.addTransaction(any()) }
            coVerify { categoryInteractor.update(match { it.usageCount == 1 }) }
            coVerify { budgetInteractor.update(any()) }
        }

    @Test
    fun `getTransactionsGroupedByCategory should group transactions by category`() =
        runTest {
            val transactionDataModel =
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

            val from = LocalDateTime(2024, 1, 1, 0, 0)
            val to = LocalDateTime(2024, 1, 31, 23, 59)

            coEvery {
                categoryInteractor.getGroupedCategoriesByType(TransactionType.EXPENSE)
            } returns flowOf(listOf(testCategory))

            coEvery {
                transactionRepo.getTransactionsByTypeInPeriod(from, to, TransactionType.EXPENSE, true)
            } returns flowOf(listOf(transactionDataModel))

            coEvery {
                currencyInteractor.toTargetCurrency(any(), any())
            } returns Decimal(100)

            val result =
                interactor
                    .getTransactionsGroupedByCategory(
                        type = TransactionType.EXPENSE,
                        from = from,
                        to = to,
                        currencyCode = "USD",
                        inStatistics = true,
                        onlySubcategories = false,
                    ).first()

            assertEquals(1, result.size)
            assertEquals(testCategory.name, result.first().category.name)
            assertEquals(Money(10_000, DEFAULT_CURRENCY), result.first().sum)
        }

    @Test
    fun `category rounding happens after adding converted amounts`() =
        runTest {
            val from = LocalDateTime(2024, 1, 1, 0, 0)
            val to = LocalDateTime(2024, 1, 31, 23, 59)
            val transaction = transactionDataModel(id = 1L, type = TransactionType.EXPENSE, sum = Decimal.ONE)
            every { categoryInteractor.getGroupedCategoriesByType(TransactionType.EXPENSE) } returns
                flowOf(listOf(testCategory))
            every {
                transactionRepo.getTransactionsByTypeInPeriod(from, to, TransactionType.EXPENSE, true)
            } returns flowOf(listOf(transaction, transaction.copy(id = 2L)))
            coEvery { currencyInteractor.getCurrencyByCode("JPY") } returns
                CurrencyRate.EMPTY.copy(code = "JPY", value = Decimal("0.49"))

            val result =
                interactor
                    .getTransactionsGroupedByCategory(TransactionType.EXPENSE, from, to, "JPY", true, false)
                    .first()
                    .single()

            assertEquals(Money(1, Currency.JPY), result.sum)
            assertEquals(Decimal(100), result.percent)
        }

    @Test
    fun `update adjusts the budget in its own currency`() =
        runTest {
            var persistedTransaction =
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
            var persistedBudget =
                testBudget.copy(
                    sum = Money(1_000_000L, Currency.KWD),
                    saveSum = Money(0L, Currency.KWD),
                )
            coEvery { budgetInteractor.get() } returns flowOf(persistedBudget)

            val updatedTransaction =
                Transaction.EMPTY.copy(
                    id = 1L,
                    type = TransactionType.EXPENSE,
                    category = testCategory,
                    sum = Money(15_000, DEFAULT_CURRENCY),
                )

            coEvery { transactionRepo.getTransactionById(1L) } returns
                flow {
                    delay(1)
                    emit(persistedTransaction)
                }
            coEvery { transactionRepo.update(any()) } answers {
                persistedTransaction = firstArg()
            }
            coEvery { currencyInteractor.toUsd(any(), any()) } returns Decimal(150)
            coEvery { currencyInteractor.toTargetCurrency(Money(10_000L, DEFAULT_CURRENCY), "KWD") } returns
                Decimal("30.123")
            coEvery { currencyInteractor.toTargetCurrency(Money(15_000L, DEFAULT_CURRENCY), "KWD") } returns
                Decimal("45.678")
            coEvery { budgetInteractor.update(any()) } answers {
                persistedBudget = firstArg()
            }

            interactor.update(updatedTransaction)

            coVerify { transactionRepo.update(any()) }
            coVerify { budgetInteractor.update(any()) }
            assertEquals(Money(984_445L, Currency.KWD), persistedBudget.sum)
        }

    @Test
    fun `removeTransaction should remove transaction and update budget`() =
        runTest {
            val transaction =
                Transaction.EMPTY.copy(
                    id = 1L,
                    type = TransactionType.EXPENSE,
                    category = testCategory,
                    sum = Money(10_000, DEFAULT_CURRENCY),
                )

            coEvery { transactionRepo.removeTransaction(any()) } returns Unit
            coEvery { currencyInteractor.toTargetCurrency(any(), any()) } returns Decimal(100)

            interactor.removeTransaction(transaction)

            coVerify { transactionRepo.removeTransaction(any()) }
            coVerify { budgetInteractor.update(any()) }
        }

    @Test
    fun `getTransactionMinMaxDate should return min max dates`() =
        runTest {
            val minMaxDateModel =
                TransactionMinMaxDateModel(
                    minDate = LocalDateTime(2024, 1, 1, 0, 0),
                    maxDate = LocalDateTime(2024, 12, 31, 23, 59),
                )

            coEvery { transactionRepo.getTransactionMinMaxDate() } returns minMaxDateModel

            val result = interactor.getTransactionMinMaxDate()

            assertEquals(minMaxDateModel.minDate, result.minDate)
            assertEquals(minMaxDateModel.maxDate, result.maxDate)
        }

    @Test
    fun `getTransactionsByCategoryId should return transactions for category with children`() =
        runTest {
            val childCategory =
                Category(
                    id = 2L,
                    clientId = "test-child-category-client-id",
                    name = "Child Category",
                    type = TransactionType.EXPENSE,
                    icon = 1,
                    color = 1,
                    usageCount = 0,
                    children = emptyList(),
                    parent = testCategory,
                )

            val parentCategoryWithChildren = testCategory.copy(children = listOf(childCategory))

            val transactionDataModel =
                TransactionDataModel(
                    id = 1L,
                    clientId = "test-client-id",
                    type = TransactionType.EXPENSE,
                    categoryId = 2L,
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

            val from = LocalDateTime(2024, 1, 1, 0, 0)
            val to = LocalDateTime(2024, 1, 31, 23, 59)

            coEvery { categoryInteractor.getCategoryById(1L) } returns parentCategoryWithChildren
            coEvery {
                transactionRepo.getByCategoryInPeriod(childCategory, from, to, true)
            } returns flowOf(listOf(transactionDataModel))

            val result = interactor.getTransactionsByCategoryId(1L, from, to, true)

            assertEquals(1, result.size)
            assertEquals(2L, result.first().category.id)
        }

    @Test
    fun `getSumInPeriod should return sum of transactions in period`() =
        runTest {
            val transactionDataModel =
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

            val from = LocalDateTime(2024, 1, 1, 0, 0)
            val to = LocalDateTime(2024, 1, 31, 23, 59)

            coEvery {
                transactionRepo.getTransactionsByTypeInPeriod(from, to, TransactionType.EXPENSE, true, true)
            } returns flowOf(listOf(transactionDataModel))

            coEvery {
                currencyInteractor.toTargetCurrency(Money(10_000L, DEFAULT_CURRENCY), "USD")
            } returns Decimal(100)

            val result =
                interactor
                    .getSumInPeriod(
                        from = from,
                        to = to,
                        transactionType = TransactionType.EXPENSE,
                        currencyCode = "USD",
                        inStatistics = true,
                    ).first()

            assertEquals(Decimal(100), result)
        }

    @Test
    fun `removeAllByCategory should remove all transactions for category`() =
        runTest {
            val transactionDataModel =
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

            coEvery { transactionRepo.getAllByCategory(testCategory) } returns listOf(transactionDataModel)
            coEvery { transactionRepo.removeTransaction(any()) } returns Unit
            coEvery { budgetInteractor.get() } returns flowOf(testBudget)
            coEvery { currencyInteractor.toTargetCurrency(any(), any()) } returns Decimal(100)

            interactor.removeAllByCategory(testCategory)

            coVerify { transactionRepo.getAllByCategory(testCategory) }
            coVerify { transactionRepo.removeTransaction(any()) }
        }

    @Test
    fun `getApproxSumTodayCurrentCurrency should return sum for today`() =
        runTest {
            val transactionDataModel =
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

            coEvery {
                transactionRepo.getTransactionsByTypeInPeriod(any(), any(), TransactionType.EXPENSE)
            } returns flowOf(listOf(transactionDataModel))

            every { currencyInteractor.getMainCurrencyFlow() } returns flowOf(testCurrencyMetaData)
            coEvery { currencyInteractor.getCurrencyByCode("USD") } returns testCurrency

            val result = interactor.getApproxSumTodayCurrentCurrency(TransactionType.EXPENSE).first()

            assertEquals(0, result.compareTo(Decimal(100)))
        }

    @Test
    fun `getApproxSumInFiscalPeriodCurrentCurrency should return sum for fiscal period`() =
        runTest {
            val transactionDataModel =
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

            every { currencyInteractor.getMainCurrencyFlow() } returns flowOf(testCurrencyMetaData)
            coEvery { userInteractor.getFiscalDay() } returns 1
            coEvery {
                transactionRepo.getTransactionsByTypeInPeriod(any(), any(), TransactionType.EXPENSE)
            } returns flowOf(listOf(transactionDataModel))
            coEvery { currencyInteractor.getCurrencyByCode("USD") } returns testCurrency

            val result = interactor.getApproxSumInFiscalPeriodCurrentCurrency(TransactionType.EXPENSE).first()

            assertEquals(0, result.compareTo(Decimal(100)))
        }

    @Test
    fun `fiscal period subscription includes transactions added later today`() =
        runTest {
            every { currencyInteractor.getMainCurrencyFlow() } returns flowOf(testCurrencyMetaData)
            coEvery { userInteractor.getFiscalDay() } returns 1
            val endOfToday = currentDateTime().getEndOfDay()
            val laterTransaction =
                transactionDataModel(id = 1L, type = TransactionType.EXPENSE, sum = Decimal.TEN)
                    .copy(date = endOfToday)
            coEvery {
                transactionRepo.getTransactionsByTypeInPeriod(any(), any(), TransactionType.EXPENSE)
            } answers {
                val queryEnd = secondArg<LocalDateTime>()
                flow {
                    emit(emptyList())
                    emit(listOf(laterTransaction).filter { it.date <= queryEnd })
                }
            }

            val amounts = interactor.getApproxSumInFiscalPeriodCurrentCurrency(TransactionType.EXPENSE).toList()

            assertEquals(listOf("0.00", "10.00"), amounts.map { it.toPlainString() })
        }

    @Test
    fun `ableToSpendToday returns overspending when today's expenses exceed daily allowance`() =
        runTest {
            val today = currentDate()
            val fiscalDayInTenDays = today.plus(10, DateTimeUnit.DAY).day
            val income = transactionDataModel(id = 1L, type = TransactionType.INCOME, sum = Decimal(100))
            val todayExpense = transactionDataModel(id = 2L, type = TransactionType.EXPENSE, sum = Decimal(20))

            coEvery { userInteractor.getFiscalDay() } returns fiscalDayInTenDays
            every { regularTransactionInteractor.getAll(any()) } returns flowOf(emptyList())
            coEvery { budgetInteractor.get() } returns flowOf(testBudget.copy(saveSum = Money(0L, DEFAULT_CURRENCY)))
            every {
                transactionRepo.getTransactionsByTypeInPeriod(
                    any(),
                    any(),
                    TransactionType.INCOME,
                    onlyInStatistics = true,
                    withRegular = false,
                )
            } returns flowOf(listOf(income))
            every {
                transactionRepo.getTransactionsByTypeInPeriod(
                    any(),
                    any(),
                    TransactionType.EXPENSE,
                    onlyInStatistics = true,
                    withRegular = false,
                )
            } answers {
                val from = firstArg<LocalDateTime>()
                flowOf(if (from.date == today) listOf(todayExpense) else emptyList())
            }
            coEvery {
                currencyInteractor.toTargetCurrency(Money(10_000L, DEFAULT_CURRENCY), "USD")
            } returns Decimal(100)
            coEvery {
                currencyInteractor.toTargetCurrency(Money(2_000L, DEFAULT_CURRENCY), "USD")
            } returns Decimal(20)

            val result = interactor.ableToSpendToday().first()

            assertTrue(result is TransactionSpendingTodayModel.OVERSPENDING)
            assertEquals(
                0,
                (result as TransactionSpendingTodayModel.OVERSPENDING).trSum.compareTo(Decimal(-10)),
            )
        }

    private fun transactionDataModel(
        id: Long,
        type: TransactionType,
        sum: Decimal,
    ) = TransactionDataModel(
        id = id,
        clientId = "test-client-id-$id",
        type = type,
        categoryId = testCategory.id,
        sum = sum.toMoney(DEFAULT_CURRENCY),
        usdSum = sum,
        date = LocalDateTime(2024, 1, 1, 0, 0),
        description = "Test",
        qrCode = "",
        inStatistics = true,
        isRegular = false,
        place = Place(location = LocationData(0.0, 0.0)),
        photoUri = "",
    )
}
