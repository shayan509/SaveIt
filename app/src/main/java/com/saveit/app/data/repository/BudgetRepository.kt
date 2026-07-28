package com.saveit.app.data.repository

import com.saveit.app.data.local.dao.CategoryBudgetDao
import com.saveit.app.data.local.dao.CategorySum
import com.saveit.app.data.local.entity.CategoryBudgetEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

data class BudgetRuleStatus(
    val monthlyIncome: Double,
    val needsTarget: Double,
    val needsActual: Double,
    val wantsTarget: Double,
    val wantsActual: Double,
    val savingsTarget: Double,
    val savingsActual: Double,
    val isNeedsExceeded: Boolean,
    val isWantsExceeded: Boolean
)

data class CategoryBudgetProgress(
    val category: String,
    val spent: Double,
    val limit: Double,
    val percentSpent: Float,
    val isWarning: Boolean, // True if >= 85% of limit
    val isExceeded: Boolean // True if >= 100% of limit
)

interface BudgetRepository {
    fun getCategoryBudgets(): Flow<List<CategoryBudgetEntity>>
    fun get503020RuleStatus(year: Int, monthZeroIndexed: Int): Flow<BudgetRuleStatus>
    fun getCategoryProgressList(year: Int, monthZeroIndexed: Int): Flow<List<CategoryBudgetProgress>>
    suspend fun setCategoryBudget(category: String, limit: Double, group: String)
}

@Singleton
class BudgetRepositoryImpl @Inject constructor(
    private val categoryBudgetDao: CategoryBudgetDao,
    private val expenseRepository: ExpenseRepository
) : BudgetRepository {

    override fun getCategoryBudgets(): Flow<List<CategoryBudgetEntity>> {
        return categoryBudgetDao.getAllCategoryBudgets()
    }

    override fun get503020RuleStatus(year: Int, monthZeroIndexed: Int): Flow<BudgetRuleStatus> {
        return combine(
            expenseRepository.getTotalIncomeForMonth(year, monthZeroIndexed),
            expenseRepository.getExpenseSumsByCategory(year, monthZeroIndexed)
        ) { income, categorySums ->
            val totalIncome = if (income <= 0.0) 1000.0 else income // Fallback baseline if zero income logged

            val needsCategories = setOf("Bills", "Food", "Transport")
            val wantsCategories = setOf("Entertainment", "Shopping", "Other")

            var needsSpent = 0.0
            var wantsSpent = 0.0

            categorySums.forEach { sum ->
                if (needsCategories.contains(sum.category)) {
                    needsSpent += sum.totalAmount
                } else if (wantsCategories.contains(sum.category)) {
                    wantsSpent += sum.totalAmount
                }
            }

            val needsTarget = totalIncome * 0.50
            val wantsTarget = totalIncome * 0.30
            val savingsTarget = totalIncome * 0.20
            val savingsActual = (totalIncome - needsSpent - wantsSpent).coerceAtLeast(0.0)

            BudgetRuleStatus(
                monthlyIncome = totalIncome,
                needsTarget = needsTarget,
                needsActual = needsSpent,
                wantsTarget = wantsTarget,
                wantsActual = wantsSpent,
                savingsTarget = savingsTarget,
                savingsActual = savingsActual,
                isNeedsExceeded = needsSpent > needsTarget,
                isWantsExceeded = wantsSpent > wantsTarget
            )
        }
    }

    override fun getCategoryProgressList(year: Int, monthZeroIndexed: Int): Flow<List<CategoryBudgetProgress>> {
        return combine(
            categoryBudgetDao.getAllCategoryBudgets(),
            expenseRepository.getExpenseSumsByCategory(year, monthZeroIndexed)
        ) { budgets, sums ->
            val sumMap = sums.associate { it.category to it.totalAmount }
            val defaultCategories = listOf("Food", "Bills", "Transport", "Shopping", "Entertainment", "Other")

            val combinedCategories = (budgets.map { it.category } + defaultCategories).distinct()

            combinedCategories.map { category ->
                val spent = sumMap[category] ?: 0.0
                val budgetEntity = budgets.find { it.category == category }
                val limit = budgetEntity?.monthlyLimit ?: when (category) {
                    "Food" -> 400.0
                    "Bills" -> 600.0
                    "Transport" -> 200.0
                    "Shopping" -> 200.0
                    "Entertainment" -> 150.0
                    else -> 300.0
                }

                val ratio = if (limit > 0) (spent / limit).toFloat() else 0f
                CategoryBudgetProgress(
                    category = category,
                    spent = spent,
                    limit = limit,
                    percentSpent = ratio,
                    isWarning = ratio >= 0.85f && ratio < 1.0f,
                    isExceeded = ratio >= 1.0f
                )
            }
        }
    }

    override suspend fun setCategoryBudget(category: String, limit: Double, group: String) {
        categoryBudgetDao.insertOrUpdateBudget(
            CategoryBudgetEntity(category = category, monthlyLimit = limit, budgetGroup = group)
        )
    }
}
