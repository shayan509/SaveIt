package com.saveit.app.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saveit.app.data.repository.BudgetRepository
import com.saveit.app.data.repository.BudgetRuleStatus
import com.saveit.app.data.repository.CategoryBudgetProgress
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class InsightsUiState(
    val isLoading: Boolean = true,
    val ruleStatus: BudgetRuleStatus? = null,
    val categoryProgressList: List<CategoryBudgetProgress> = emptyList()
)

@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository
) : ViewModel() {

    private val calendar = Calendar.getInstance()
    private val currentYear = calendar.get(Calendar.YEAR)
    private val currentMonth = calendar.get(Calendar.MONTH)

    val uiState: StateFlow<InsightsUiState> = combine(
        budgetRepository.get503020RuleStatus(currentYear, currentMonth),
        budgetRepository.getCategoryProgressList(currentYear, currentMonth)
    ) { status, progressList ->
        InsightsUiState(
            isLoading = false,
            ruleStatus = status,
            categoryProgressList = progressList
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = InsightsUiState(isLoading = true)
    )

    fun updateCategoryLimit(category: String, newLimit: Double) {
        viewModelScope.launch {
            val group = when (category) {
                "Bills", "Food", "Transport" -> "Needs"
                "Entertainment", "Shopping", "Other" -> "Wants"
                else -> "Savings"
            }
            budgetRepository.setCategoryBudget(category, newLimit, group)
        }
    }
}
