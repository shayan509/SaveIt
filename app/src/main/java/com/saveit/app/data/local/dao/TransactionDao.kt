package com.saveit.app.data.local.dao

import androidx.room.*
import com.saveit.app.data.local.entity.TransactionEntity
import com.saveit.app.data.local.entity.TransactionType
import kotlinx.coroutines.flow.Flow

data class CategorySum(
    val category: String,
    val totalAmount: Double
)

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp ORDER BY timestamp DESC")
    fun getTransactionsForRange(startTimestamp: Long, endTimestamp: Long): Flow<List<TransactionEntity>>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = :type AND timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    fun getTotalAmountByType(type: TransactionType, startTimestamp: Long, endTimestamp: Long): Flow<Double?>

    @Query("SELECT category, SUM(amount) as totalAmount FROM transactions WHERE type = 'EXPENSE' AND timestamp >= :startTimestamp AND timestamp <= :endTimestamp GROUP BY category")
    fun getExpenseSumsByCategory(startTimestamp: Long, endTimestamp: Long): Flow<List<CategorySum>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Long)
}
