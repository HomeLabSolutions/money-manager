package com.d9tilov.android.budget.domain.impl

import com.d9tilov.android.budget.domain.contract.BudgetInteractor
import com.d9tilov.android.budget.domain.contract.BudgetRepo
import com.d9tilov.android.budget.domain.model.BudgetData
import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.currency.domain.contract.CurrencyInteractor
import com.d9tilov.android.currency.domain.model.CurrencyMetaData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class BudgetInteractorImplTest {
    private val budgetRepo: BudgetRepo = mockk(relaxed = true)
    private val currencyInteractor: CurrencyInteractor = mockk(relaxed = true)
    private val interactor: BudgetInteractor by lazy {
        BudgetInteractorImpl(budgetRepo, currencyInteractor)
    }

    private val testCurrency =
        CurrencyMetaData(
            clientId = "test-currency-client-id",
            code = "USD",
            symbol = "$",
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
        coEvery { currencyInteractor.getMainCurrency() } returns testCurrency
    }

    @Test
    fun `get should return existing budget from repo`() =
        runTest {
            coEvery { budgetRepo.get() } returns flowOf(testBudget)

            val budget = interactor.get().first()

            assertEquals(testBudget.sum, budget.sum)
            assertEquals(testBudget.saveSum, budget.saveSum)
            assertEquals(testBudget.currency, budget.currency)
        }

    @Test
    fun `get should skip missing budget without creating one`() =
        runTest {
            coEvery { budgetRepo.get() } returns flowOf(null)

            assertEquals(null, interactor.get().firstOrNull())
            coVerify(exactly = 0) { budgetRepo.createIfNeeded(any(), any()) }
        }

    @Test
    fun `createIfNeeded should use the main currency`() =
        runTest {
            val uid = "new-client-id"
            coEvery { budgetRepo.createIfNeeded(uid, "USD") } returns Unit

            interactor.createIfNeeded(uid)

            coVerify(exactly = 1) { budgetRepo.createIfNeeded(uid, "USD") }
        }

    @Test
    fun `update should delegate to budgetRepo update`() =
        runTest {
            coEvery { budgetRepo.update(testBudget) } returns Unit

            interactor.update(testBudget)

            coVerify(exactly = 1) { budgetRepo.update(testBudget) }
        }

    @Test
    fun `updateBudgetWithCurrency should convert currency and update budget`() =
        runTest {
            coEvery { budgetRepo.get() } returns flowOf(testBudget)
            coEvery { currencyInteractor.toTargetCurrency(testBudget.sum, "EUR") } returns Decimal(850)
            coEvery { currencyInteractor.toTargetCurrency(testBudget.saveSum, "EUR") } returns Decimal(85)
            coEvery { budgetRepo.update(any()) } returns Unit

            interactor.updateBudgetWithCurrency("EUR")

            coVerify {
                budgetRepo.update(
                    match {
                        it.currency == Currency.EUR &&
                            it.sum == Money(85_000L, Currency.EUR) &&
                            it.saveSum == Money(8_500L, Currency.EUR)
                    },
                )
            }
        }

    @Test
    fun `updateBudgetWithCurrency should do nothing if budget is null`() =
        runTest {
            coEvery { budgetRepo.get() } returns flowOf(null)

            interactor.updateBudgetWithCurrency("EUR")

            coVerify(exactly = 0) { budgetRepo.update(any()) }
        }

    @Test
    fun `delete should delegate to budgetRepo delete`() =
        runTest {
            coEvery { budgetRepo.delete(testBudget) } returns Unit

            interactor.delete(testBudget)

            coVerify(exactly = 1) { budgetRepo.delete(testBudget) }
        }
}
