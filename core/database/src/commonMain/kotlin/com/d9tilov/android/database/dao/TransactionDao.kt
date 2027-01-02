package com.d9tilov.android.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.RoomRawQuery
import androidx.room.Update
import androidx.room.Upsert
import com.d9tilov.android.database.converters.DateConverter
import com.d9tilov.android.database.entity.CategoryDbModel
import com.d9tilov.android.database.entity.TransactionDbModel
import com.d9tilov.android.database.entity.TransactionMinMaxDateDbModel
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

private const val SEARCH_PARAM_CLIENT_ID = 1
private const val SEARCH_PARAM_TYPE = 2
private const val SEARCH_PARAM_FROM = 3
private const val SEARCH_PARAM_TO = 4
private const val SEARCH_PARAM_TEXT_PATTERN = 5
private const val SEARCH_PARAM_AMOUNT_PATTERN = 6

@Dao
interface TransactionDao {
    @Query(TRANSACTION_LIST_QUERY)
    fun getAllByType(
        clientId: String,
        from: LocalDateTime,
        to: LocalDateTime,
        type: Int,
    ): PagingSource<Int, TransactionDbModel>

    fun searchByTypeQuery(
        clientId: String,
        from: LocalDateTime,
        to: LocalDateTime,
        type: Int,
        textPattern: String,
        amountQuery: String?,
    ): PagingSource<Int, TransactionDbModel> {
        val amountPattern = amountSearchPattern(amountQuery)
        return searchTransactions(
            RoomRawQuery(TRANSACTION_SEARCH_QUERY) { statement ->
                statement.bindText(SEARCH_PARAM_CLIENT_ID, clientId)
                statement.bindInt(SEARCH_PARAM_TYPE, type)
                statement.bindLong(SEARCH_PARAM_FROM, DateConverter.fromOffsetDateTime(from))
                statement.bindLong(SEARCH_PARAM_TO, DateConverter.fromOffsetDateTime(to))
                statement.bindText(SEARCH_PARAM_TEXT_PATTERN, textPattern)
                if (amountPattern == null) {
                    statement.bindNull(SEARCH_PARAM_AMOUNT_PATTERN)
                } else {
                    statement.bindText(SEARCH_PARAM_AMOUNT_PATTERN, amountPattern)
                }
            },
        )
    }

    @RawQuery(observedEntities = [TransactionDbModel::class, CategoryDbModel::class])
    fun searchTransactions(query: RoomRawQuery): PagingSource<Int, TransactionDbModel>

    @Query(
        """
        SELECT * FROM transactions
        WHERE clientId = :clientId
            AND type = :type
            AND date >= :from
            AND date <= :to
            AND (:onlyInStatistics = 0 OR inStatistics = 1)
            AND (:withRegular = 1 OR isRegular = 0)
        """,
    )
    fun getAllByTypeInPeriod(
        clientId: String,
        from: LocalDateTime,
        to: LocalDateTime,
        type: Int,
        onlyInStatistics: Boolean,
        withRegular: Boolean,
    ): Flow<List<TransactionDbModel>>

    @Query("SELECT * FROM transactions WHERE clientId =:uid AND id = :id")
    fun getById(
        uid: String,
        id: Long,
    ): Flow<TransactionDbModel>

    @Query("SELECT * FROM transactions WHERE clientId =:uid AND categoryId =:categoryId")
    suspend fun getByCategoryId(
        uid: String,
        categoryId: Long,
    ): List<TransactionDbModel>

    @Query(
        """
        SELECT * FROM transactions
        WHERE clientId = :uid
            AND categoryId = :categoryId
            AND date >= :from
            AND date <= :to
            AND (:onlyInStatistics = 0 OR inStatistics = 1)
        """,
    )
    fun getByCategoryIdInPeriod(
        uid: String,
        categoryId: Long,
        from: LocalDateTime,
        to: LocalDateTime,
        onlyInStatistics: Boolean,
    ): Flow<List<TransactionDbModel>>

    @Upsert
    suspend fun insert(transaction: TransactionDbModel)

    @Query(
        """
        SELECT count(*) FROM transactions
        WHERE clientId=:uid AND type=:type AND date >= :from AND date <= :to
        """,
    )
    suspend fun getItemsCountInDay(
        uid: String,
        type: Int,
        from: LocalDateTime,
        to: LocalDateTime,
    ): Int

    @Query("SELECT count(*) FROM transactions WHERE clientId=:uid AND currency=:code")
    suspend fun getCountByCurrencyCode(
        uid: String,
        code: String,
    ): Int

    @Query(
        """
        SELECT MIN(date) as minDate, MAX(date) as maxDate FROM transactions
        WHERE clientId=:uid
        """,
    )
    suspend fun getMinMaxDate(uid: String): TransactionMinMaxDateDbModel

    @Update
    suspend fun update(transaction: TransactionDbModel)

    @Query("DELETE FROM transactions WHERE clientId=:clientId AND id=:id")
    suspend fun delete(
        clientId: String,
        id: Long,
    )

    @Query(
        """
        DELETE FROM transactions WHERE rowId in(
            SELECT rowId FROM transactions WHERE clientId=:clientId AND categoryId=:categoryId LIMIT 1
        )
        """,
    )
    suspend fun deleteByCategoryId(
        clientId: String,
        categoryId: Long,
    )
}

internal const val TRANSACTION_LIST_QUERY = """
    SELECT * FROM transactions
    WHERE clientId = :clientId AND type = :type AND date >= :from AND date <= :to
    ORDER BY date DESC, id DESC
"""
