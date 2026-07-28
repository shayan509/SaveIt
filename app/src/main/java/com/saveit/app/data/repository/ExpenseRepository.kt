package com.saveit.app.data.repository

import com.saveit.app.data.local.dao.CategorySum
import com.saveit.app.data.local.dao.TransactionDao
import com.saveit.app.data.local.entity.TransactionEntity
import com.saveit.app.data.local.entity.TransactionType
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

interface ExpenseRepository {
    fun getAllTransactions(): Flow<List<TransactionEntity>>
    fun getTransactionsForMonth(year: Int, monthZeroIndexed: Int): Flow<List<TransactionEntity>>
    fun getTotalIncomeForMonth(year: Int, monthZeroIndexed: Int): Flow<Double>
    fun getTotalExpenseForMonth(year: Int, monthZeroIndexed: Int): Flow<Double>
    fun getExpenseSumsByCategory(year: Int, monthZeroIndexed: Int): Flow<List<CategorySum>>
    suspend fun addTransaction(transaction: TransactionEntity): Long
    suspend fun deleteTransaction(transaction: TransactionEntity)
    fun predictCategory(noteOrTitle: String): String
}

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao
) : ExpenseRepository {

    override fun getAllTransactions(): Flow<List<TransactionEntity>> {
        return transactionDao.getAllTransactions()
    }

    override fun getTransactionsForMonth(year: Int, monthZeroIndexed: Int): Flow<List<TransactionEntity>> {
        val (start, end) = getMonthBounds(year, monthZeroIndexed)
        return transactionDao.getTransactionsForRange(start, end)
    }

    override fun getTotalIncomeForMonth(year: Int, monthZeroIndexed: Int): Flow<Double> {
        val (start, end) = getMonthBounds(year, monthZeroIndexed)
        return kotlinx.coroutines.flow.map(
            transactionDao.getTotalAmountByType(TransactionType.INCOME, start, end)
        ) { sum -> sum ?: 0.0 }
    }

    override fun getTotalExpenseForMonth(year: Int, monthZeroIndexed: Int): Flow<Double> {
        val (start, end) = getMonthBounds(year, monthZeroIndexed)
        return kotlinx.coroutines.flow.map(
            transactionDao.getTotalAmountByType(TransactionType.EXPENSE, start, end)
        ) { sum -> sum ?: 0.0 }
    }

    override fun getExpenseSumsByCategory(year: Int, monthZeroIndexed: Int): Flow<List<CategorySum>> {
        val (start, end) = getMonthBounds(year, monthZeroIndexed)
        return transactionDao.getExpenseSumsByCategory(start, end)
    }

    override suspend fun addTransaction(transaction: TransactionEntity): Long {
        return transactionDao.insertTransaction(transaction)
    }

    override suspend fun deleteTransaction(transaction: TransactionEntity) {
        transactionDao.deleteTransaction(transaction)
    }

    override fun predictCategory(noteOrTitle: String): String {
        val lower = noteOrTitle.lowercase().trim()
        if (lower.isEmpty()) return "Other"

        return when {
            containsAny(lower, "uber", "lyft", "bus", "train", "metro", "taxi", "gas", "fuel", "parking", "flight") -> "Transport"
            containsAny(lower, "walmart", "grocery", "groceries", "supermarket", "food", "burger", "pizza", "coffee", "starbucks", "dinner", "lunch", "restaurant", "cafe") -> "Food"
            containsAny(lower, "rent", "electric", "water", "wifi", "internet", "utility", "bill", "phone", "insurance") -> "Bills"
            containsAny(lower, "movie", "netflix", "spotify", "game", "cinema", "concert", "ticket", "pub") -> "Entertainment"
            containsAny(lower, "amazon", "clothes", "shoes", "mall", "shopping", "store") -> "Shopping"
            containsAny(lower, "salary", "paycheck", "freelance", "stipend", "bonus", "dividend", "interest") -> "Salary"
            else -> "Other"
        }
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean {
        return keywords.any { text.contains(it) }
    }

    private fun getMonthBounds(year: Int, monthZeroIndexed: Int): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.set(year, monthZeroIndexed, 1, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.MILLISECOND, -1)
        val end = calendar.timeInMillis

        return Pair(start, end)
    }
}
