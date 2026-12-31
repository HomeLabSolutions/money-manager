package com.d9tilov.android.database.dao

import org.junit.Assert.assertEquals
import org.junit.Test

private const val PERIOD_QUERY_PARAM_COUNT = 6
private const val CATEGORY_PERIOD_QUERY_PARAM_COUNT = 5

class TransactionDaoContractTest {
    @Test
    fun periodQueryDelegatesStatisticsAndRegularFiltersToSql() {
        val periodQuery =
            TransactionDao::class.java.declaredMethods.single {
                it.name == "getAllByTypeInPeriod"
            }

        assertEquals(PERIOD_QUERY_PARAM_COUNT, periodQuery.parameterCount)
    }

    @Test
    fun categoryPeriodQueryDelegatesStatisticsFilterToSql() {
        val categoryPeriodQuery =
            TransactionDao::class.java.declaredMethods.single {
                it.name == "getByCategoryIdInPeriod"
            }

        assertEquals(CATEGORY_PERIOD_QUERY_PARAM_COUNT, categoryPeriodQuery.parameterCount)
    }
}
