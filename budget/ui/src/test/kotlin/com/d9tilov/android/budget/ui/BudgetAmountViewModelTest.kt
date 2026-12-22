package com.d9tilov.android.budget.ui

import com.d9tilov.android.analytics.domain.AnalyticsSender
import com.d9tilov.android.budget.domain.contract.BudgetInteractor
import com.d9tilov.android.budget.domain.model.BudgetData
import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Money
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDateTime
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetAmountViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private val analyticsSender: AnalyticsSender = mockk(relaxed = true)
    private val budgetInteractor: BudgetInteractor = mockk(relaxed = true)

    private val testBudget =
        BudgetData(
            id = 1L,
            clientId = "test-budget-id",
            sum = Money(100_000L, DEFAULT_CURRENCY),
            saveSum = Money(20_000L, DEFAULT_CURRENCY),
            createdDate = LocalDateTime(2024, 1, 1, 0, 0),
        )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { budgetInteractor.get() } returns flowOf(testBudget)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init should load budget and update UI state`() =
        runTest {
            coEvery { budgetInteractor.get() } returns flowOf(testBudget)

            val viewModel = BudgetAmountViewModel(analyticsSender, budgetInteractor)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals("1000", state.budgetSum)
            assertEquals("200", state.savingSum)
            assertEquals(Currency.USD, state.budgetData.budgetCurrency)
            assertEquals(Currency.USD, state.budgetData.saveSum.currency)
        }

    @Test
    fun `budget state preserves three fractional digits for KWD`() =
        runTest {
            val budget = testBudget.copy(sum = Money(12_345L, Currency.KWD), saveSum = Money(123L, Currency.JPY))
            every { budgetInteractor.get() } returns flowOf(budget)

            val viewModel = BudgetAmountViewModel(analyticsSender, budgetInteractor)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals("12.345", state.budgetSum)
            assertEquals("123", state.savingSum)
            assertEquals(Currency.KWD, state.budgetData.budgetCurrency)
            assertEquals(Currency.JPY, state.budgetData.saveSum.currency)
        }

    @Test
    fun `the same currency can be selected for each field independently`() =
        runTest {
            val viewModel = BudgetAmountViewModel(analyticsSender, budgetInteractor)
            advanceUntilIdle()

            viewModel.changeCurrency(BudgetField.SAVINGS, "JPY")
            assertEquals(Currency.JPY, viewModel.uiState.value.budgetData.saveSum.currency)
            assertEquals(Currency.USD, viewModel.uiState.value.budgetData.budgetCurrency)

            viewModel.changeAmountToSave("75")
            viewModel.changeCurrency(BudgetField.SAVINGS, "JPY")
            viewModel.changeCurrency(BudgetField.BUDGET, "JPY")
            assertEquals("75", viewModel.uiState.value.savingSum)
            assertEquals("1000", viewModel.uiState.value.budgetSum)
            assertEquals(Currency.JPY, viewModel.uiState.value.budgetData.budgetCurrency)
            assertEquals(Currency.JPY, viewModel.uiState.value.budgetData.saveSum.currency)
        }

    @Test
    fun `changing the savings currency rounds to the available precision`() =
        runTest {
            val viewModel = BudgetAmountViewModel(analyticsSender, budgetInteractor)
            advanceUntilIdle()

            viewModel.changeAmountToSave("300.75")
            viewModel.changeCurrency(BudgetField.SAVINGS, "JPY")

            val state = viewModel.uiState.value
            assertEquals("301", state.savingSum)
            assertEquals(Money(301L, Currency.JPY), state.budgetData.saveSum)
            assertEquals(Currency.JPY, state.budgetData.saveSum.currency)
            assertEquals("1000", state.budgetSum)
            assertEquals(Currency.USD, state.budgetData.budgetCurrency)
        }

    @Test
    fun `currency change saves the displayed amounts at the new precision`() =
        runTest {
            val viewModel = BudgetAmountViewModel(analyticsSender, budgetInteractor)
            advanceUntilIdle()

            viewModel.changeBudgetAmount("10.00")
            viewModel.changeAmountToSave("3.25")
            viewModel.changeCurrency(BudgetField.BUDGET, "JPY")
            viewModel.changeCurrency(BudgetField.SAVINGS, "KWD")

            val state = viewModel.uiState.value
            assertEquals("10", state.budgetSum)
            assertEquals("3.25", state.savingSum)
            viewModel.saveBudgetAmount()
            advanceUntilIdle()
            val expected = testBudget.copy(sum = Money(10L, Currency.JPY), saveSum = Money(3250L, Currency.KWD))
            coVerify { budgetInteractor.update(expected) }
        }

    @Test
    fun `changeBudgetAmount should update budget sum in UI state`() =
        runTest {
            val viewModel = BudgetAmountViewModel(analyticsSender, budgetInteractor)
            advanceUntilIdle()

            viewModel.changeBudgetAmount("1500.50")

            assertEquals("1500.50", viewModel.uiState.value.budgetSum)
        }

    @Test
    fun `changeAmountToSave should update amount to save in UI state`() =
        runTest {
            val viewModel = BudgetAmountViewModel(analyticsSender, budgetInteractor)
            advanceUntilIdle()

            viewModel.changeAmountToSave("300.75")

            assertEquals("300.75", viewModel.uiState.value.savingSum)
        }

    @Test
    fun `saveBudgetAmount should update budget with new values`() =
        runTest {
            coEvery { budgetInteractor.get() } returns flowOf(testBudget)
            coEvery { budgetInteractor.update(any()) } returns Unit

            val viewModel = BudgetAmountViewModel(analyticsSender, budgetInteractor)
            advanceUntilIdle()

            viewModel.changeCurrency(BudgetField.BUDGET, "JPY")
            viewModel.changeCurrency(BudgetField.SAVINGS, "KWD")
            viewModel.changeBudgetAmount("1500")
            viewModel.changeAmountToSave("3.125")
            viewModel.saveBudgetAmount()
            advanceUntilIdle()

            coVerify {
                budgetInteractor.update(
                    match { budget ->
                        budget.sum == Money(1500L, Currency.JPY) &&
                            budget.saveSum == Money(3125L, Currency.KWD)
                    },
                )
            }
        }

    @Test
    fun `saveBudgetAmount with cleared amounts should save zero`() =
        runTest {
            coEvery { budgetInteractor.get() } returns flowOf(testBudget)
            coEvery { budgetInteractor.update(any()) } returns Unit

            val viewModel = BudgetAmountViewModel(analyticsSender, budgetInteractor)
            advanceUntilIdle()

            viewModel.changeBudgetAmount("")
            viewModel.changeAmountToSave("")
            viewModel.saveBudgetAmount()
            advanceUntilIdle()

            coVerify {
                budgetInteractor.update(
                    match { budget ->
                        budget.sum == Money(0L, DEFAULT_CURRENCY) &&
                            budget.saveSum == Money(0L, DEFAULT_CURRENCY)
                    },
                )
            }
        }

    @Test
    fun `saveBudgetAmount when budget is null should not call update`() =
        runTest {
            coEvery { budgetInteractor.get() } returns flowOf()

            val viewModel = BudgetAmountViewModel(analyticsSender, budgetInteractor)
            advanceUntilIdle()

            viewModel.saveBudgetAmount()
            advanceUntilIdle()

            coVerify(exactly = 0) { budgetInteractor.update(any()) }
        }
}
