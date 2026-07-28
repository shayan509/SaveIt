package com.saveit.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "category_budgets")
data class CategoryBudgetEntity(
    @PrimaryKey
    val category: String,
    val monthlyLimit: Double,
    val budgetGroup: String = "Needs" // "Needs", "Wants", "Savings"
)
