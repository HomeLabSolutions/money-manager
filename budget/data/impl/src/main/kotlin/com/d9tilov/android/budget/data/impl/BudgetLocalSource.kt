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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

@Inject
@OptIn(ExperimentalCoroutinesApi::class)
class BudgetLocalSource(
    private val preferencesStore: PreferencesStore,
    private val budgetDao: BudgetDao,
) : BudgetSource {
    override suspend fun createIfNeeded(
        uid: String,
        currencyCode: String,
    ) {
        if (budgetDao.budgetExists(uid)) return
        val zero = Money(0L, Currency.fromCode(currencyCode))
        val candidate = BudgetData.EMPTY.copy(clientId = uid, sum = zero, saveSum = zero).toDbModel()
        budgetDao.insert(candidate)
    }

    override fun get(): Flow<BudgetData?> =
        preferencesStore.uid
            .distinctUntilChanged()
            .flatMapLatest { uid ->
                if (uid == null) {
                    emptyFlow()
                } else {
                    budgetDao.get(uid).map { it?.toDataModel() }
                }
            }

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
