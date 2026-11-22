package com.d9tilov.android.transaction.regular.ui.vm

import androidx.lifecycle.SavedStateHandle
import com.d9tilov.android.category.domain.contract.CategoryInteractor
import com.d9tilov.android.category.domain.entity.Category
import com.d9tilov.android.core.constants.NavigationConstants
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.ExecutionPeriod
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.core.model.TransactionType
import com.d9tilov.android.core.utils.currentDate
import com.d9tilov.android.core.utils.getStartOfDay
import com.d9tilov.android.currency.domain.contract.CurrencyInteractor
import com.d9tilov.android.transaction.regular.domain.contract.RegularTransactionInteractor
import com.d9tilov.android.transaction.regular.domain.model.RegularTransaction
import com.d9tilov.android.transaction.regular.ui.navigator.REGULAR_TRANSACTION_ID_ARGS
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegularTransactionCreationViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val regularTransactionInteractor: RegularTransactionInteractor = mockk(relaxed = true)
    private val categoryInteractor: CategoryInteractor = mockk(relaxed = true)
    private val currencyInteractor: CurrencyInteractor = mockk(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `changing currency resets the amount even when it fits the new currency`() =
        runTest(testDispatcher) {
            coEvery { regularTransactionInteractor.getById(TRANSACTION_ID) } returns
                transaction(ExecutionPeriod.EveryMonth(14))
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.updateCurrencyCode("USD")
            assertEquals("0", viewModel.uiState.value.amount)
            viewModel.updateAmount("12.34")
            viewModel.updateAmount("12.345")
            viewModel.updateCurrencyCode("USD")
            assertEquals("12.34", viewModel.uiState.value.amount)
        }

    @Test
    fun `annual schedule can be selected edited and saved`() =
        runTest(testDispatcher) {
            coEvery { regularTransactionInteractor.getById(TRANSACTION_ID) } returns
                transaction(ExecutionPeriod.EveryMonth(14))
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.updateCurPeriodItem(PeriodMenuItem.YEAR)
            val selectedPeriod =
                viewModel.uiState.value.transaction.executionPeriod
                    .toPeriodMenuItem()
            assertEquals(PeriodMenuItem.YEAR, selectedPeriod)
            viewModel.updateYearDate(LocalDate(2024, 2, 29))
            viewModel.saveOrUpdate()

            coVerify(exactly = 1) {
                regularTransactionInteractor.insert(
                    match {
                        it.executionPeriod == ExecutionPeriod.EveryYear(2, 29, currentDate().getStartOfDay())
                    },
                )
            }
        }

    @Test
    fun `reselecting annual date preserves last execution watermark`() =
        runTest(testDispatcher) {
            val period = ExecutionPeriod.EveryYear(2, 29, LocalDateTime(2024, 2, 29, 0, 0))
            coEvery { regularTransactionInteractor.getById(TRANSACTION_ID) } returns transaction(period)
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.updateCurPeriodItem(PeriodMenuItem.YEAR)
            viewModel.updateYearDate(LocalDate(2028, 2, 29))
            viewModel.updateDescription("Annual subscription")
            viewModel.saveOrUpdate()

            coVerify(exactly = 1) {
                regularTransactionInteractor.insert(match { it.executionPeriod == period })
            }
        }

    @Test
    fun `saving an unchanged schedule preserves its last execution date`() =
        runTest(testDispatcher) {
            val lastExecutionDate = LocalDateTime(2026, 8, 14, 0, 0)
            val transaction = transaction(ExecutionPeriod.EveryWeek(DaysInWeek.FRIDAY.ordinal, lastExecutionDate))
            coEvery { regularTransactionInteractor.getById(TRANSACTION_ID) } returns transaction
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.updateDescription("Updated description")
            viewModel.saveOrUpdate()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                regularTransactionInteractor.insert(
                    match {
                        it.description == "Updated description" &&
                            it.executionPeriod ==
                            ExecutionPeriod.EveryWeek(DaysInWeek.FRIDAY.ordinal, lastExecutionDate)
                    },
                )
            }
        }

    @Test
    fun `changing the schedule updates the transaction and resets its execution watermark`() =
        runTest(testDispatcher) {
            val lastExecutionDate = LocalDateTime(2026, 8, 14, 0, 0)
            val transaction = transaction(ExecutionPeriod.EveryWeek(DaysInWeek.FRIDAY.ordinal, lastExecutionDate))
            coEvery { regularTransactionInteractor.getById(TRANSACTION_ID) } returns transaction
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.updateWeekDay(DaysInWeek.MONDAY)
            val editedPeriod = viewModel.uiState.value.transaction.executionPeriod
            assertEquals(
                ExecutionPeriod.EveryWeek(DaysInWeek.MONDAY.ordinal, currentDate().getStartOfDay()),
                editedPeriod,
            )

            viewModel.saveOrUpdate()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                regularTransactionInteractor.insert(
                    match {
                        it.executionPeriod ==
                            ExecutionPeriod.EveryWeek(
                                DaysInWeek.MONDAY.ordinal,
                                currentDate().getStartOfDay(),
                            )
                    },
                )
            }
        }

    @Test
    fun `changing period type keeps the schedule in the transaction`() =
        runTest(testDispatcher) {
            val lastExecutionDate = LocalDateTime(2026, 8, 14, 0, 0)
            val transaction = transaction(ExecutionPeriod.EveryMonth(14, lastExecutionDate))
            coEvery { regularTransactionInteractor.getById(TRANSACTION_ID) } returns transaction
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.updateCurPeriodItem(PeriodMenuItem.DAY)

            assertEquals(
                ExecutionPeriod.EveryDay(currentDate().getStartOfDay()),
                viewModel.uiState.value.transaction.executionPeriod,
            )
        }

    @Test
    fun `save becomes successful only after insert completes`() =
        runTest(testDispatcher) {
            val allowInsert = CompletableDeferred<Unit>()
            coEvery { regularTransactionInteractor.getById(TRANSACTION_ID) } returns
                transaction(ExecutionPeriod.EveryDay(LocalDateTime(2026, 8, 14, 0, 0)))
            coEvery { regularTransactionInteractor.insert(any()) } coAnswers { allowInsert.await() }
            val viewModel = createViewModel()
            runCurrent()

            val saveJob =
                launch {
                    viewModel.saveOrUpdate()
                }
            runCurrent()

            assertFalse(saveJob.isCompleted)

            allowInsert.complete(Unit)
            saveJob.join()
        }

    @Test
    fun `save exposes an error when insert fails`() =
        runTest(testDispatcher) {
            coEvery { regularTransactionInteractor.getById(TRANSACTION_ID) } returns
                transaction(ExecutionPeriod.EveryDay(LocalDateTime(2026, 8, 14, 0, 0)))
            coEvery { regularTransactionInteractor.insert(any()) } throws IllegalStateException("DB failure")
            val viewModel = createViewModel()
            runCurrent()

            val result = runCatching { viewModel.saveOrUpdate() }

            assertEquals("DB failure", result.exceptionOrNull()?.message)
        }

    private fun createViewModel() =
        RegularTransactionCreationViewModel(
            savedStateHandle =
                SavedStateHandle(
                    mapOf(
                        NavigationConstants.TRANSACTION_TYPE_ARG to TransactionType.EXPENSE.value,
                        REGULAR_TRANSACTION_ID_ARGS to TRANSACTION_ID,
                    ),
                ),
            regularTransactionInteractor = regularTransactionInteractor,
            categoryInteractor = categoryInteractor,
            currencyInteractor = currencyInteractor,
        )

    private fun transaction(executionPeriod: ExecutionPeriod) =
        RegularTransaction(
            id = TRANSACTION_ID,
            clientId = "client-id",
            type = TransactionType.EXPENSE,
            sum = Money(2_550, Currency.GBP),
            category = Category.EMPTY_EXPENSE,
            createdDate = LocalDateTime(2026, 1, 1, 0, 0),
            executionPeriod = executionPeriod,
            description = "Description",
            pushEnabled = true,
            autoAdd = true,
        )

    private companion object {
        const val TRANSACTION_ID = 42L
    }
}
