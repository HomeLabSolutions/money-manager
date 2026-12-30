package com.d9tilov.android.insights.data.contract

import com.d9tilov.android.insights.domain.model.Insight
import kotlinx.coroutines.flow.Flow

interface InsightSource {
    fun history(): Flow<List<Insight>>

    suspend fun isDailyLimitReached(): Boolean

    suspend fun save(insight: Insight)
}
