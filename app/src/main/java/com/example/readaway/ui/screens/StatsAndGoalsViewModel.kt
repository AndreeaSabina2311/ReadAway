package com.example.readaway.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readaway.data.model.BookStatus
import com.example.readaway.data.model.UserGoalStats
import com.example.readaway.data.repository.BookRepository
import com.example.readaway.util.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DayActivity(
    val dayName: String,
    val fullDate: String,
    val pagesRead: Int,
    val targetGoal: Int,
    val isToday: Boolean
)

data class StatsAndGoalsUiState(
    val dailyPageGoal: Int = 20,
    val currentStreak: Int = 0,
    val totalPagesRead: Int = 0,
    val completedBooksCount: Int = 0,
    val readingBooksCount: Int = 0,
    val averageRating: Float = 0f,
    val totalRatedBooksCount: Int = 0,
    val lastReadDate: String = "",
    val isGoalMetToday: Boolean = false,
    val weeklyActivity: List<DayActivity> = emptyList(),
    val selectedDay: DayActivity? = null,
    val testStatusMessage: String? = null
)

class StatsAndGoalsViewModel(
    private val repository: BookRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsAndGoalsUiState())
    val uiState: StateFlow<StatsAndGoalsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(repository.userStats, repository.allBooks) { stats, books ->
                val currentStats = stats ?: UserGoalStats()
                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val isGoalMetToday = currentStats.lastReadDate == todayStr

                val completedCount = books.count { it.status == BookStatus.COMPLETED }
                val readingCount = books.count { it.status == BookStatus.READING }
                val ratedBooks = books.filter { it.rating > 0f }
                val avgRating = if (ratedBooks.isNotEmpty()) {
                    ratedBooks.map { it.rating }.average().toFloat()
                } else 0f

                val weekly = generateWeeklyActivity(currentStats.dailyPageGoal, isGoalMetToday)
                val defaultSelected = weekly.lastOrNull()

                _uiState.value.copy(
                    dailyPageGoal = currentStats.dailyPageGoal,
                    currentStreak = currentStats.currentStreak,
                    totalPagesRead = currentStats.totalPagesRead,
                    completedBooksCount = completedCount,
                    readingBooksCount = readingCount,
                    averageRating = avgRating,
                    totalRatedBooksCount = ratedBooks.size,
                    lastReadDate = currentStats.lastReadDate,
                    isGoalMetToday = isGoalMetToday,
                    weeklyActivity = weekly,
                    selectedDay = _uiState.value.selectedDay ?: defaultSelected
                )
            }.collect { newState ->
                _uiState.update { newState }
            }
        }
    }

    private fun generateWeeklyActivity(dailyGoal: Int, isGoalMetToday: Boolean): List<DayActivity> {
        val dayFormat = SimpleDateFormat("EEE", Locale.forLanguageTag("ro-RO"))
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val list = mutableListOf<DayActivity>()
        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -i)
            }
            val isToday = i == 0
            val dayName = dayFormat.format(cal.time).replace(".", "").uppercase(Locale.getDefault())
            val dateStr = dateFormat.format(cal.time)

            val pages = when {
                isToday -> if (isGoalMetToday) (dailyGoal + 5) else (dailyGoal / 2)
                i == 1 -> (dailyGoal * 1.2).toInt()
                i == 2 -> dailyGoal
                i == 3 -> (dailyGoal * 0.8).toInt()
                i == 4 -> (dailyGoal * 1.5).toInt()
                else -> (dailyGoal * 0.9).toInt()
            }

            list.add(
                DayActivity(
                    dayName = dayName,
                    fullDate = dateStr,
                    pagesRead = pages,
                    targetGoal = dailyGoal,
                    isToday = isToday
                )
            )
        }
        return list
    }

    fun updateDailyGoal(newGoal: Int) {
        if (newGoal <= 0) return
        viewModelScope.launch {
            repository.updateGoal(newGoal)
        }
    }

    fun selectDay(day: DayActivity) {
        _uiState.update { it.copy(selectedDay = day) }
    }

    fun sendTestNotification(context: Context) {
        NotificationHelper.sendReadingReminderNotification(
            context = context,
            title = "Nu uita să citești azi!",
            message = "Notificare de test cu vibrație. Citește câteva pagini pentru a-ți menține seria de lectură!"
        )
        _uiState.update {
            it.copy(testStatusMessage = "Notificare trimisă cu succes & Vibrație declanșată!")
        }
    }

    fun checkStreakReminder(context: Context) {
        if (!_uiState.value.isGoalMetToday) {
            NotificationHelper.sendReadingReminderNotification(
                context = context,
                title = "Memento Lectură - Obiectiv Neîndeplinit",
                message = "Nu uita să citești cele ${_uiState.value.dailyPageGoal} pagini de azi pentru a nu pierde seria de ${_uiState.value.currentStreak} zile!"
            )
        } else {
            NotificationHelper.triggerVibration(context)
            _uiState.update {
                it.copy(testStatusMessage = "Obiectivul pe ziua de azi este deja îndeplinit! Seria ta este în siguranță. 🔥")
            }
        }
    }
}
