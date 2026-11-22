package com.d9tilov.android.transaction.domain.model

import com.d9tilov.android.core.constants.DataConstants.DEFAULT_DATA_ID
import com.d9tilov.android.core.constants.DataConstants.NO_ID
import com.d9tilov.android.core.model.Decimal
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.core.model.TransactionType
import com.d9tilov.android.core.utils.currentDateTime
import com.d9tilov.android.places.domain.model.Place
import kotlinx.datetime.LocalDateTime

data class TransactionDataModel(
    val id: Long = DEFAULT_DATA_ID,
    val clientId: String = NO_ID.toString(),
    val type: TransactionType,
    val categoryId: Long,
    val sum: Money,
    val usdSum: Decimal,
    val date: LocalDateTime = currentDateTime(),
    val description: String = "",
    val qrCode: String? = null,
    val isRegular: Boolean,
    val inStatistics: Boolean,
    val place: Place,
    val photoUri: String? = null,
)
