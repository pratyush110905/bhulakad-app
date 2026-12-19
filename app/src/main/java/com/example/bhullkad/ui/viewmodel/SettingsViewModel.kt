package com.example.bhullkad.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bhullkad.data.ThemeMode
import com.example.bhullkad.data.UserPreferences
import com.example.bhullkad.notifications.NotificationScheduler
import com.example.bhullkad.reset.DailyResetManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferences: UserPreferences,
    private val resetManager: DailyResetManager,
    private val notificationScheduler: NotificationScheduler,
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = preferences.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val resetHour: StateFlow<Int> = preferences.resetHour
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val resetMinute: StateFlow<Int> = preferences.resetMinute
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todoRemindersEnabled: StateFlow<Boolean> = preferences.todoRemindersEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val quietHoursEnabled: StateFlow<Boolean> = preferences.quietHoursEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val quietHoursStartHour: StateFlow<Int> = preferences.quietHoursStartHour
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 22)

    val quietHoursStartMinute: StateFlow<Int> = preferences.quietHoursStartMinute
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val quietHoursEndHour: StateFlow<Int> = preferences.quietHoursEndHour
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 7)

    val quietHoursEndMinute: StateFlow<Int> = preferences.quietHoursEndMinute
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val calendarRemindersEnabled: StateFlow<Boolean> = preferences.calendarRemindersEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun setResetTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferences.setResetTime(hour, minute)
            resetManager.syncNow()
        }
    }

    fun setTodoRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setTodoRemindersEnabled(enabled)
            notificationScheduler.syncTodoReminders(forceReplace = enabled)
        }
    }

    fun setQuietHoursEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setQuietHoursEnabled(enabled)
        }
    }

    fun setQuietHoursStart(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferences.setQuietHoursStart(hour, minute)
        }
    }

    fun setQuietHoursEnd(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferences.setQuietHoursEnd(hour, minute)
        }
    }

    fun setCalendarRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setCalendarRemindersEnabled(enabled)
            notificationScheduler.syncCalendarReminders()
        }
    }

    class Factory(
        private val preferences: UserPreferences,
        private val resetManager: DailyResetManager,
        private val notificationScheduler: NotificationScheduler,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(preferences, resetManager, notificationScheduler) as T
        }
    }
}
