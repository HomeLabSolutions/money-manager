package com.d9tilov.android.transaction.regular.domain.model

import com.d9tilov.android.category.domain.entity.Category
import com.d9tilov.android.core.constants.CurrencyConstants.DEFAULT_CURRENCY
import com.d9tilov.android.core.constants.DataConstants
import com.d9tilov.android.core.constants.DataConstants.DEFAULT_DATA_ID
import com.d9tilov.android.core.model.ExecutionPeriod
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.core.model.TransactionType
import com.d9tilov.android.core.utils.currentDate
import com.d9tilov.android.core.utils.currentDateTime
import kotlinx.datetime.LocalDateTime

data class RegularTransaction(
    val id: Long,
    val clientId: String,
    val type: TransactionType,
    val sum: Money,
    val category: Category,
    val createdDate: LocalDateTime,
    val executionPeriod: ExecutionPeriod,
    val description: String,
    val pushEnabled: Boolean,
    val autoAdd: Boolean,
) {
    companion object {
        val EMPTY =
            RegularTransaction(
                id = DEFAULT_DATA_ID,
                clientId = DataConstants.NO_ID.toString(),
                type = TransactionType.EXPENSE,
                sum = Money(0L, DEFAULT_CURRENCY),
                category = Category.EMPTY_EXPENSE,
                createdDate = currentDateTime(),
                executionPeriod =
                    ExecutionPeriod.EveryMonth(
                        currentDate().day,
                        currentDateTime(),
                    ),
                description = "",
                pushEnabled = true,
                autoAdd = true,
            )
    }
}
