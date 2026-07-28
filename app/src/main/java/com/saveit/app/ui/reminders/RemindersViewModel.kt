package com.saveit.app.ui.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saveit.app.data.local.entity.TaskReminderEntity
import com.saveit.app.data.repository.ReminderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RemindersUiState(
    val isLoading: Boolean = true,
    val reminders: List<TaskReminderEntity> = emptyList()
)

@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository
) : ViewModel() {

    val uiState: StateFlow<RemindersUiState> = reminderRepository.getAllReminders()
        .map { list -> RemindersUiState(isLoading = false, reminders = list) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = RemindersUiState(isLoading = true)
        )

    fun addReminder(title: String, amount: Double?, dueTimestamp: Long) {
        viewModelScope.launch {
            reminderRepository.addReminder(
                TaskReminderEntity(
                    title = title,
                    amount = amount,
                    dueDateTimestamp = dueTimestamp
                )
            )
        }
    }

    fun toggleReminderStatus(reminder: TaskReminderEntity) {
        viewModelScope.launch {
            reminderRepository.updateReminderStatus(reminder.id, !reminder.isCompleted)
        }
    }

    fun deleteReminder(reminder: TaskReminderEntity) {
        viewModelScope.launch {
            reminderRepository.deleteReminder(reminder)
        }
    }
}
