package com.d9tilov.android.transaction.regular.data.impl.mapper

import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.database.entity.RegularTransactionDbModel
import com.d9tilov.android.transaction.regular.domain.model.RegularTransactionData

fun RegularTransactionDbModel.toDataModel(): RegularTransactionData =
    RegularTransactionData(
        id,
        clientId,
        type,
        Money(sum, Currency.fromCode(currency)),
        categoryId,
        createdDate,
        executionPeriod,
        description,
        pushEnable,
        autoAdd,
    )

fun RegularTransactionData.toDbModel(): RegularTransactionDbModel =
    RegularTransactionDbModel(
        id,
        clientId,
        type,
        sum.value,
        categoryId,
        sum.currency.code,
        createdDate,
        executionPeriod,
        description,
        pushEnable,
        autoAdd,
    )
