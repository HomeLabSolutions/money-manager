package com.d9tilov.android.transaction.domain.impl.mapper

import com.d9tilov.android.category.domain.entity.Category
import com.d9tilov.android.transaction.domain.model.Transaction
import com.d9tilov.android.transaction.domain.model.TransactionDataModel

fun Transaction.toDataModel(): TransactionDataModel =
    TransactionDataModel(
        id,
        clientId,
        type,
        category.id,
        sum,
        usdSum,
        date,
        description,
        qrCode,
        isRegular,
        inStatistics,
        place,
        photoUri,
    )

fun TransactionDataModel.toDomainModel(category: Category): Transaction =
    Transaction.EMPTY.copy(
        id = id,
        clientId = clientId,
        type = type,
        category = category,
        sum = sum,
        usdSum = usdSum,
        date = date,
        description = description,
        qrCode = qrCode,
        isRegular = isRegular,
        inStatistics = inStatistics,
        place = place,
        photoUri = photoUri,
    )
