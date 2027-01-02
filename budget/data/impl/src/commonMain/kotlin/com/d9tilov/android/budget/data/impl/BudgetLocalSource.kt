package com.d9tilov.android.budget.data.impl

import com.d9tilov.android.budget.data.contract.BudgetSource
import com.d9tilov.android.budget.data.impl.mapper.toDataModel
import com.d9tilov.android.budget.data.impl.mapper.toDbModel
import com.d9tilov.android.budget.domain.model.BudgetData
import com.d9tilov.android.core.exceptions.WrongUidException
import com.d9tilov.android.core.model.Currency
import com.d9tilov.android.core.model.Money
import com.d9tilov.android.database.dao.BudgetDao
import com.d9tilov.android.datastore.PreferencesStore
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.map

@Inject
class BudgetLocalSource(
    private val preferencesStore: PreferencesStore,
    private val budgetDao: BudgetDao,
) : BudgetSource {
    override suspend fun createIfNeeded(currencyCode: String): BudgetData {
        val currentUserId = preferencesStore.uid.firstOrNull()
        val dbModel =
            if (currentUserId == null) {
                throw WrongUidException()
            } else {
                val budget = budgetDao.get(currentUserId).firstOrNull()
                if (budget == null) {
                    val zero = Money(0L, Currency.fromCode(currencyCode))
                    val toBeInserted =
                        BudgetData.EMPTY
                            .copy(
                                clientId = currentUserId,
                                sum = zero,
                                saveSum = zero,
                            ).toDbModel()
                    budgetDao.insert(toBeInserted)
                    toBeInserted
                } else {
                    budget
                }
            }
        return dbModel.toDataModel()
    }

    override fun get(): Flow<BudgetData?> =
        preferencesStore.uid
            .filterNotNull()
            .flatMapMerge { uid -> budgetDao.get(uid).map { it?.toDataModel() } }

    override suspend fun update(budgetData: BudgetData) {
        val currentUserId = preferencesStore.uid.firstOrNull()
        if (currentUserId == null) {
            throw WrongUidException()
        } else {
            budgetDao.update(budgetData.toDbModel().copy(clientId = currentUserId))
        }
    }

    override suspend fun delete(budgetData: BudgetData) {
        val currentUserId = preferencesStore.uid.firstOrNull()
        if (currentUserId == null) {
            throw WrongUidException()
        } else {
            budgetDao.delete(budgetData.toDbModel())
        }
    }
}
