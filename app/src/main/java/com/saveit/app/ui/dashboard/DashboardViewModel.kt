package com.saveit.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saveit.app.data.local.entity.TransactionEntity
import com.saveit.app.data.local.entity.TransactionType
import com.saveit.app.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netBalance: Double = 0.0,
    val recentTransactions: List<TransactionEntity> = emptyList()
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val calendar = Calendar.getInstance()
    private val currentYear = calendar.get(Calendar.YEAR)
    private val currentMonth = calendar.get(Calendar.MONTH)

    val uiState: StateFlow<DashboardUiState> = combine(
        expenseRepository.getTotalIncomeForMonth(currentYear, currentMonth),
        expenseRepository.getTotalExpenseForMonth(currentYear, currentMonth),
        expenseRepository.getTransactionsForMonth(currentYear, currentMonth)
    ) { income, expense, transactions ->
        DashboardUiState(
            isLoading = false,
            totalIncome = income,
            totalExpense = expense,
            netBalance = income - expense,
            recentTransactions = transactions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState(isLoading = true)
    )

    fun predictCategory(note: String): String {
        return expenseRepository.predictCategory(note)
    }

    fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        note: String
    ) {
        viewModelScope.launch {
            expenseRepository.addTransaction(
                TransactionEntity(
                    title = if (title.isBlank()) category else title,
                    amount = amount,
                    type = type,
                    category = category,
                    note = note
                )
            )
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            expenseRepository.deleteTransaction(transaction)
        }
    }
}
