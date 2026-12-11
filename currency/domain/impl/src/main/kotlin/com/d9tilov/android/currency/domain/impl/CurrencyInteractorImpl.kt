package com.d9tilov.android.currency.domain.impl

import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.core.utils.convertTo
import com.d9tilov.android.core.utils.convertToUsd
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
        return amount.convertTo(Currency.fromCode(targetCurrencyCode), sourceRate, targetRate)
    }

    override suspend fun toUsd(
        amount: Decimal,
        currencyCode: String,
    ): Decimal {
        val sourceRate = if (currencyCode == Currency.USD.code) Decimal.ONE else getCurrencyByCode(currencyCode).value
        return amount.convertToUsd(sourceRate)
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
