package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DailyTask
import com.example.data.model.DayNote
import com.example.data.model.Habit
import com.example.data.model.TaskCategory
import com.example.data.model.TaskPriority
import com.example.data.model.TimeBlock
import com.example.data.repository.DayRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DayItem(
    val dateString: String,      // YYYY-MM-DD
    val dayOfWeekAr: String,     // الأحد، الإثنين...
    val dayOfWeekEn: String,     // Sun, Mon...
    val dayNumber: String,       // 8
    val monthNameAr: String,     // نوفمبر
    val monthNameEn: String,     // Nov
    val isToday: Boolean
) {
    fun localizedDayOfWeek(isArabic: Boolean): String = if (isArabic) dayOfWeekAr else dayOfWeekEn
    fun localizedMonthName(isArabic: Boolean): String = if (isArabic) monthNameAr else monthNameEn
}

@OptIn(ExperimentalCoroutinesApi::class)
class DayViewModel(
    private val repository: DayRepository,
    private val currentUserId: String
) : ViewModel() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

    private val _selectedDate = MutableStateFlow(dateFormat.format(Date()))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _selectedTimeBlock = MutableStateFlow<TimeBlock?>(null)
    val selectedTimeBlock: StateFlow<TimeBlock?> = _selectedTimeBlock.asStateFlow()

    private val _selectedCategory = MutableStateFlow<TaskCategory?>(null)
    val selectedCategory: StateFlow<TaskCategory?> = _selectedCategory.asStateFlow()

    // Days strip around today
    val availableDays: List<DayItem> = generateDaysStrip()

    // Tasks for selected date
    val tasksState: StateFlow<UiState<List<DailyTask>>> = _selectedDate
        .flatMapLatest { date ->
            repository.observeTasksForDate(currentUserId, date)
        }
        .map<List<DailyTask>, UiState<List<DailyTask>>> { UiState.Success(it) }
        .catch { error ->
            val rootError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull() ?: error
            if (rootError is CancellationException) throw rootError
            emit(UiState.Error(rootError.message ?: "Failed to load tasks"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    // Habits
    val habitsState: StateFlow<UiState<List<Habit>>> = repository.observeHabits(currentUserId)
        .map<List<Habit>, UiState<List<Habit>>> { UiState.Success(it) }
        .catch { error ->
            val rootError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull() ?: error
            if (rootError is CancellationException) throw rootError
            emit(UiState.Error(rootError.message ?: "Failed to load habits"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    // Day note for selected date
    val dayNoteState: StateFlow<UiState<DayNote?>> = _selectedDate
        .flatMapLatest { date ->
            repository.observeDayNote(currentUserId, date)
        }
        .map<DayNote?, UiState<DayNote?>> { UiState.Success(it) }
        .catch { error ->
            val rootError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull() ?: error
            if (rootError is CancellationException) throw rootError
            emit(UiState.Error(rootError.message ?: "Failed to load day notes"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun selectTimeBlock(timeBlock: TimeBlock?) {
        _selectedTimeBlock.value = if (_selectedTimeBlock.value == timeBlock) null else timeBlock
    }

    fun selectCategory(category: TaskCategory?) {
        _selectedCategory.value = if (_selectedCategory.value == category) null else category
    }

    fun addTask(
        title: String,
        description: String,
        timeBlock: TimeBlock,
        startTime: String,
        durationMinutes: Long,
        priority: TaskPriority,
        category: TaskCategory
    ) {
        viewModelScope.launch {
            val task = DailyTask(
                userId = currentUserId,
                title = title.trim(),
                description = description.trim(),
                date = _selectedDate.value,
                timeBlock = timeBlock.key,
                startTime = startTime.trim(),
                durationMinutes = durationMinutes,
                priority = priority.key,
                category = category.key,
                completed = false
            )
            repository.createTask(currentUserId, task)
        }
    }

    fun updateTask(task: DailyTask) {
        viewModelScope.launch {
            repository.updateTask(currentUserId, task)
        }
    }

    fun toggleTask(task: DailyTask) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(currentUserId, task)
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(currentUserId, taskId)
        }
    }

    fun addHabit(title: String, icon: String, category: String) {
        viewModelScope.launch {
            val habit = Habit(
                userId = currentUserId,
                title = title.trim(),
                icon = icon,
                category = category.trim(),
                completedDates = emptyList()
            )
            repository.createHabit(currentUserId, habit)
        }
    }

    fun toggleHabitToday(habit: Habit) {
        viewModelScope.launch {
            repository.toggleHabitDate(currentUserId, habit, _selectedDate.value)
        }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            repository.deleteHabit(currentUserId, habitId)
        }
    }

    fun updateWaterIntake(delta: Long, currentNote: DayNote?) {
        viewModelScope.launch {
            val currentGlasses = currentNote?.waterGlasses ?: 0L
            val newGlasses = (currentGlasses + delta).coerceIn(0L, 20L)
            val note = (currentNote ?: DayNote(
                userId = currentUserId,
                date = _selectedDate.value
            )).copy(waterGlasses = newGlasses)
            repository.saveDayNote(currentUserId, note)
        }
    }

    fun updateDayPriorities(priorities: List<String>, currentNote: DayNote?) {
        viewModelScope.launch {
            val note = (currentNote ?: DayNote(
                userId = currentUserId,
                date = _selectedDate.value
            )).copy(topPriorities = priorities)
            repository.saveDayNote(currentUserId, note)
        }
    }

    fun saveDayReflection(reflection: String, mood: String, currentNote: DayNote?) {
        viewModelScope.launch {
            val note = (currentNote ?: DayNote(
                userId = currentUserId,
                date = _selectedDate.value
            )).copy(
                reflection = reflection.trim(),
                mood = mood
            )
            repository.saveDayNote(currentUserId, note)
        }
    }

    private fun generateDaysStrip(): List<DayItem> {
        val calendar = Calendar.getInstance()
        val todayStr = dateFormat.format(calendar.time)

        // Start 3 days before today
        calendar.add(Calendar.DAY_OF_YEAR, -3)

        val days = mutableListOf<DayItem>()
        val dayOfWeekFormatAr = SimpleDateFormat("EEEE", Locale("ar"))
        val dayOfWeekFormatEn = SimpleDateFormat("EEE", Locale.ENGLISH)
        val dayNumberFormat = SimpleDateFormat("d", Locale.ENGLISH)
        val monthFormatAr = SimpleDateFormat("MMM", Locale("ar"))
        val monthFormatEn = SimpleDateFormat("MMM", Locale.ENGLISH)

        for (i in 0..14) {
            val dateStr = dateFormat.format(calendar.time)
            days.add(
                DayItem(
                    dateString = dateStr,
                    dayOfWeekAr = dayOfWeekFormatAr.format(calendar.time),
                    dayOfWeekEn = dayOfWeekFormatEn.format(calendar.time),
                    dayNumber = dayNumberFormat.format(calendar.time),
                    monthNameAr = monthFormatAr.format(calendar.time),
                    monthNameEn = monthFormatEn.format(calendar.time),
                    isToday = dateStr == todayStr
                )
            )
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return days
    }
}
