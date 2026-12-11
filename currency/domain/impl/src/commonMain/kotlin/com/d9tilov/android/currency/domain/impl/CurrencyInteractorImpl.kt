package com.d9tilov.android.currency.domain.impl

import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.currency.domain.contract.CurrencyInteractor
import com.d9tilov.android.currency.domain.contract.CurrencyRepo
import com.d9tilov.android.currency.domain.contract.mapper.toDomain
import com.d9tilov.android.currency.domain.model.CurrencyMetaData
import com.d9tilov.android.currency.domain.model.CurrencyRate
import com.d9tilov.android.currency.domain.model.DomainCurrency
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.map

@Inject
class CurrencyInteractorImpl(
    private val currencyRepo: CurrencyRepo,
) : CurrencyInteractor {
    override fun getCurrencies(): Flow<List<DomainCurrency>> =
        currencyRepo
            .getMainCurrency()
            .flatMapMerge { baseCurrency ->
                currencyRepo
                    .getCurrencies()
                    .map { list -> list.map { item -> item.toDomain(baseCurrency.code == item.code) } }
            }

    override fun getMainCurrencyFlow(): Flow<CurrencyMetaData> = currencyRepo.getMainCurrency()

    override suspend fun getMainCurrency(): CurrencyMetaData =
        currencyRepo.getMainCurrency().firstOrNull() ?: CurrencyMetaData.EMPTY

    override suspend fun getCurrencyByCode(code: String): CurrencyRate = currencyRepo.getCurrencyByCode(code)

    override suspend fun toTargetCurrency(
        amount: Money,
        targetCurrencyCode: String,
    ): Decimal {
        val sourceCurrencyCode = amount.currency.code
        if (sourceCurrencyCode == targetCurrencyCode) return amount.toDecimal()
        val targetRate = getCurrencyByCode(targetCurrencyCode).value
        val sourceRate = getCurrencyByCode(sourceCurrencyCode).value
        return (amount.toDecimal() * targetRate).divide(sourceRate, Currency.fromCode(targetCurrencyCode).precision)
    }

    override suspend fun toUsd(
        amount: Decimal,
        currencyCode: String,
    ): Decimal {
        if (currencyCode == Currency.USD.code) return amount.roundTo(Currency.USD.precision)
        return amount.divide(getCurrencyByCode(currencyCode).value, Currency.USD.precision)
    }

    override suspend fun sumAtExchangeRates(
        totalsByCurrency: Map<Currency, Decimal>,
        targetCurrency: Currency,
    ): Decimal {
        val targetAmount = totalsByCurrency[targetCurrency] ?: Decimal.ZERO
        val sourceTotals = totalsByCurrency - targetCurrency
        if (sourceTotals.isEmpty()) return targetAmount

        val targetRate = getCurrencyByCode(targetCurrency.code).value
        var numerator = Decimal.ZERO
        var denominator = Decimal.ONE
        // Keep the USD total as a fraction until all source currencies have been added.
        for ((currency, subtotal) in sourceTotals) {
            val sourceRate = getCurrencyByCode(currency.code).value
            numerator = numerator * sourceRate + subtotal * denominator
            denominator *= sourceRate
        }
        return (targetAmount * denominator + numerator * targetRate).divide(denominator, targetCurrency.precision)
    }

    override suspend fun updateCurrencyRates(): Result<Boolean> =
        try {
            currencyRepo.updateCurrencies()
            Result.success(true)
        } catch (ex: CancellationException) {
            throw ex
        } catch (ex: Exception) {
            Result.failure(ex)
        }

    override suspend fun updateMainCurrency(code: String) = currencyRepo.updateMainCurrency(code)
}
