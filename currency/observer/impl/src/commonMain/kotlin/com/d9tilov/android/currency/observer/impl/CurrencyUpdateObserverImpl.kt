package com.d9tilov.android.currency.observer.impl

import com.d9tilov.android.currency.domain.contract.CurrencyInteractor
import com.d9tilov.android.currency.observer.contract.CurrencyUpdateObserver
import dev.zacsweers.metro.Inject

@Inject
class CurrencyUpdateObserverImpl(
    private val currencyInteractor: CurrencyInteractor,
) : CurrencyUpdateObserver {
    override suspend fun updateMainCurrency(code: String) {
        currencyInteractor.updateMainCurrency(code)
    }
}
