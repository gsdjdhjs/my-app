package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Today
import com.example.alarm.AlarmManagerBottomSheet
import com.example.alarm.AlarmStorage
import com.example.ui.version.VersionHistoryBottomSheet
import com.example.ui.version.VersionManager
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DailyTask
import com.example.data.model.DayNote
import com.example.data.model.Habit
import com.example.data.model.TaskCategory
import com.example.data.model.TaskPriority
import com.example.data.model.TimeBlock
import com.example.ui.components.DailyProgressCard
import com.example.ui.components.DaysStripRow
import com.example.ui.components.HabitItemCard
import com.example.ui.components.TaskItemCard
import com.example.ui.components.TopPrioritiesCard
import com.example.ui.components.WaterTrackerCard
import com.example.ui.locale.AppLanguage
import com.example.ui.locale.AppStrings
import com.example.ui.locale.LocalAppLanguage
import com.example.ui.viewmodel.DayViewModel
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayScreen(
    viewModel: DayViewModel,
    userDisplayName: String,
    isOfflineMode: Boolean = false,
    onSignOutClicked: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val isArabic = language == AppLanguage.ARABIC

    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val selectedTimeBlock by viewModel.selectedTimeBlock.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val habitsState by viewModel.habitsState.collectAsStateWithLifecycle()
    val dayNoteState by viewModel.dayNoteState.collectAsStateWithLifecycle()

    var showAddTaskSheet by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<DailyTask?>(null) }
    var showAddHabitDialog by remember { mutableStateOf(false) }
    var showEditPrioritiesDialog by remember { mutableStateOf(false) }
    var showReflectionDialog by remember { mutableStateOf(false) }
    var showSignOutConfirmDialog by remember { mutableStateOf(false) }
    var showVersionSheet by remember { mutableStateOf(false) }
    var showAlarmSheet by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val alarmStorage = remember { AlarmStorage(context) }

    val currentDayNote = (dayNoteState as? UiState.Success)?.data
    val allTasks = (tasksState as? UiState.Success)?.data ?: emptyList()
    val habits = (habitsState as? UiState.Success)?.data ?: emptyList()

    val filteredTasks = allTasks.filter { task ->
        selectedTimeBlock == null || task.timeBlock == selectedTimeBlock?.key
    }

    val completedTasksCount = allTasks.count { it.completed }
    val habitsDoneTodayCount = habits.count { it.completedDates.contains(selectedDate) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = AppStrings.appName(language),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            // Elegant subtitle chip
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = if (isOfflineMode) AppStrings.offlineBadge(language) else AppStrings.appSubtitle(language),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isOfflineMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = AppStrings.welcome(language, userDisplayName),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    // Alarm / Clock Button (Customized for Samsung A01 Core)
                    IconButton(
                        onClick = { showAlarmSheet = true },
                        modifier = Modifier.testTag("open_alarms_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = AppStrings.alarmsTitle(language),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Minimal clickable version chip
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showVersionSheet = true }
                            .testTag("app_version_badge")
                    ) {
                        Text(
                            text = "v${VersionManager.currentVersionName}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Language Switcher Button (Clean, subtle outlined style)
                    OutlinedButton(
                        onClick = onToggleLanguage,
                        modifier = Modifier
                            .testTag("toggle_language_topbar"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Language",
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isArabic) "EN" else "عربي",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Sign Out Button
                    IconButton(
                        onClick = { showSignOutConfirmDialog = true },
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = AppStrings.signOut(language),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    taskToEdit = null
                    showAddTaskSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("add_task_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.newTaskButton(language),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Offline Mode Banner
            if (isOfflineMode) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = AppStrings.offlineBanner(language),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Horizontal Days Strip
            item {
                Spacer(modifier = Modifier.height(4.dp))
                DaysStripRow(
                    days = viewModel.availableDays,
                    selectedDate = selectedDate,
                    onDateSelected = { date -> viewModel.selectDate(date) }
                )
            }

            // Daily Progress Summary Card
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    DailyProgressCard(
                        totalTasks = allTasks.size,
                        completedTasks = completedTasksCount,
                        habitsCompleted = habitsDoneTodayCount,
                        waterGlasses = currentDayNote?.waterGlasses ?: 0L
                    )
                }
            }

            // Top Priorities Card
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    TopPrioritiesCard(
                        priorities = currentDayNote?.topPriorities ?: emptyList(),
                        onEditClicked = { showEditPrioritiesDialog = true }
                    )
                }
            }

            // Habits Section
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.habitsTitle(language),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(onClick = { showAddHabitDialog = true }) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(AppStrings.addHabit(language), style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (habits.isEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = AppStrings.habitsEmpty(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            items(habits, key = { it.id }) { habit ->
                                HabitItemCard(
                                    habit = habit,
                                    selectedDate = selectedDate,
                                    onToggle = { viewModel.toggleHabitToday(habit) },
                                    onDelete = { viewModel.deleteHabit(habit.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Water Tracker & Reflection Row
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WaterTrackerCard(
                        glasses = currentDayNote?.waterGlasses ?: 0L,
                        onAdd = { viewModel.updateWaterIntake(1L, currentDayNote) },
                        onRemove = { viewModel.updateWaterIntake(-1L, currentDayNote) }
                    )

                    // Daily Reflection Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showReflectionDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mood,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = AppStrings.reflectionTitle(language),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (currentDayNote?.reflection?.isNotBlank() == true)
                                            currentDayNote.reflection
                                        else AppStrings.reflectionPlaceholder(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                            Text(
                                text = AppStrings.moodLabel(language, currentDayNote?.mood),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Tasks Section Title & TimeBlock Filter Chips
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = AppStrings.tasksHeader(language, filteredTasks.size),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedTimeBlock == null,
                                onClick = { viewModel.selectTimeBlock(null) },
                                label = { Text(AppStrings.allFilter(language)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                        items(TimeBlock.entries.toTypedArray()) { block ->
                            FilterChip(
                                selected = selectedTimeBlock == block,
                                onClick = { viewModel.selectTimeBlock(block) },
                                label = { Text(block.localizedTitle(isArabic)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            // Tasks List
            if (tasksState is UiState.Loading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else if (filteredTasks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Today,
                                contentDescription = null,
                                modifier = Modifier.size(44.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = AppStrings.noTasksForPeriod(language),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = AppStrings.noTasksForPeriodHint(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredTasks, key = { it.id }) { task ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        TaskItemCard(
                            task = task,
                            onToggle = { viewModel.toggleTask(task) },
                            onEdit = {
                                taskToEdit = task
                                showAddTaskSheet = true
                            },
                            onDelete = { viewModel.deleteTask(task.id) }
                        )
                    }
                }
            }
        }
    }

    // Add / Edit Task BottomSheet
    if (showAddTaskSheet) {
        AddTaskBottomSheet(
            taskToEdit = taskToEdit,
            onDismiss = { showAddTaskSheet = false },
            onSave = { title, desc, timeBlock, startTime, duration, priority, category ->
                if (taskToEdit == null) {
                    viewModel.addTask(title, desc, timeBlock, startTime, duration, priority, category)
                } else {
                    viewModel.updateTask(
                        taskToEdit!!.copy(
                            title = title,
                            description = desc,
                            timeBlock = timeBlock.key,
                            startTime = startTime,
                            durationMinutes = duration,
                            priority = priority.key,
                            category = category.key
                        )
                    )
                }
                showAddTaskSheet = false
            }
        )
    }

    // Add Habit Dialog
    if (showAddHabitDialog) {
        AddHabitDialog(
            onDismiss = { showAddHabitDialog = false },
            onConfirm = { title, category ->
                viewModel.addHabit(title, "check_circle", category)
                showAddHabitDialog = false
            }
        )
    }

    // Edit Top 3 Priorities Dialog
    if (showEditPrioritiesDialog) {
        EditPrioritiesDialog(
            initialPriorities = currentDayNote?.topPriorities ?: emptyList(),
            onDismiss = { showEditPrioritiesDialog = false },
            onSave = { priorities ->
                viewModel.updateDayPriorities(priorities, currentDayNote)
                showEditPrioritiesDialog = false
            }
        )
    }

    // Daily Reflection & Mood Dialog
    if (showReflectionDialog) {
        DailyReflectionDialog(
            initialReflection = currentDayNote?.reflection ?: "",
            initialMood = currentDayNote?.mood ?: "good",
            onDismiss = { showReflectionDialog = false },
            onSave = { reflection, mood ->
                viewModel.saveDayReflection(reflection, mood, currentDayNote)
                showReflectionDialog = false
            }
        )
    }

    // Sign out confirmation dialog
    if (showSignOutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirmDialog = false },
            title = { Text(AppStrings.signOutConfirmTitle(language)) },
            text = { Text(AppStrings.signOutConfirmMessage(language)) },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirmDialog = false
                        onSignOutClicked()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(AppStrings.signOut(language))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirmDialog = false }) {
                    Text(AppStrings.cancel(language))
                }
            }
        )
    }

    // Version & Changelog BottomSheet
    if (showVersionSheet) {
        VersionHistoryBottomSheet(
            onDismiss = { showVersionSheet = false }
        )
    }

    // Samsung A01 Core Customized Alarm BottomSheet
    if (showAlarmSheet) {
        AlarmManagerBottomSheet(
            alarmStorage = alarmStorage,
            onDismiss = { showAlarmSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskBottomSheet(
    taskToEdit: DailyTask?,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, timeBlock: TimeBlock, startTime: String, duration: Long, priority: TaskPriority, category: TaskCategory) -> Unit
) {
    val language = LocalAppLanguage.current
    val isArabic = language == AppLanguage.ARABIC
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(taskToEdit?.title ?: "") }
    var description by remember { mutableStateOf(taskToEdit?.description ?: "") }
    var selectedTimeBlock by remember { mutableStateOf(TimeBlock.fromKey(taskToEdit?.timeBlock ?: TimeBlock.MORNING.key)) }
    var startTime by remember { mutableStateOf(taskToEdit?.startTime ?: "") }
    var durationMinutes by remember { mutableLongStateOf(taskToEdit?.durationMinutes ?: 30L) }
    var priority by remember { mutableStateOf(TaskPriority.fromKey(taskToEdit?.priority ?: TaskPriority.MEDIUM.key)) }
    var category by remember { mutableStateOf(TaskCategory.fromKey(taskToEdit?.category ?: TaskCategory.OTHER.key)) }

    val presetSuggestions = AppStrings.presetSuggestions(language)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (taskToEdit == null) AppStrings.addTaskTitle(language) else AppStrings.editTaskTitle(language),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Preset suggestions
            if (taskToEdit == null) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presetSuggestions) { suggestion ->
                        SuggestionChip(
                            onClick = { title = suggestion },
                            label = { Text(suggestion, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(AppStrings.taskTitleLabel(language)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input"),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            // Time Block
            Column {
                Text(
                    text = AppStrings.timeBlockLabel(language),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TimeBlock.entries.toTypedArray()) { block ->
                        FilterChip(
                            selected = selectedTimeBlock == block,
                            onClick = { selectedTimeBlock = block },
                            label = { Text(block.localizedTitle(isArabic)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            // Start time and duration row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text(AppStrings.startTimeLabel(language)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = if (durationMinutes > 0) durationMinutes.toString() else "",
                    onValueChange = { str -> durationMinutes = str.filter { it.isDigit() }.toLongOrNull() ?: 0L },
                    label = { Text(AppStrings.durationLabel(language)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }

            // Quick duration chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val durations = listOf(15L, 30L, 45L, 60L, 90L, 120L)
                items(durations) { dur ->
                    FilterChip(
                        selected = durationMinutes == dur,
                        onClick = { durationMinutes = dur },
                        label = { Text(AppStrings.durationMin(language, dur)) }
                    )
                }
            }

            // Priority
            Column {
                Text(
                    text = AppStrings.priorityLabel(language),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p.localizedTitle(isArabic)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                            )
                        )
                    }
                }
            }

            // Category
            Column {
                Text(
                    text = AppStrings.categoryLabel(language),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TaskCategory.entries.toTypedArray()) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.localizedTitle(isArabic)) }
                        )
                    }
                }
            }

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(AppStrings.taskNotesLabel(language)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp)
            )

            // Save Button
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title, description, selectedTimeBlock, startTime, durationMinutes, priority, category)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_task_button"),
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (taskToEdit == null) AppStrings.saveTask(language) else AppStrings.updateTask(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
fun AddHabitDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, category: String) -> Unit
) {
    val language = LocalAppLanguage.current
    var title by remember { mutableStateOf("") }
    val categories = AppStrings.habitCategories(language)
    var category by remember { mutableStateOf(categories.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(AppStrings.addHabitTitle(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(AppStrings.habitNameLabel(language)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_title_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Text(
                    text = AppStrings.categoryLabel(language),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title, category)
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("confirm_add_habit_button")
            ) {
                Text(AppStrings.add(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.cancel(language))
            }
        }
    )
}

@Composable
fun EditPrioritiesDialog(
    initialPriorities: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val language = LocalAppLanguage.current
    var p1 by remember { mutableStateOf(initialPriorities.getOrNull(0) ?: "") }
    var p2 by remember { mutableStateOf(initialPriorities.getOrNull(1) ?: "") }
    var p3 by remember { mutableStateOf(initialPriorities.getOrNull(2) ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(AppStrings.topPrioritiesTitle(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = AppStrings.priorityPrompt(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = p1,
                    onValueChange = { p1 = it },
                    label = { Text(AppStrings.priorityFirst(language)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = p2,
                    onValueChange = { p2 = it },
                    label = { Text(AppStrings.prioritySecond(language)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = p3,
                    onValueChange = { p3 = it },
                    label = { Text(AppStrings.priorityThird(language)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val list = listOf(p1.trim(), p2.trim(), p3.trim()).filter { it.isNotBlank() }
                    onSave(list)
                }
            ) {
                Text(AppStrings.save(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.cancel(language))
            }
        }
    )
}

@Composable
fun DailyReflectionDialog(
    initialReflection: String,
    initialMood: String,
    onDismiss: () -> Unit,
    onSave: (reflection: String, mood: String) -> Unit
) {
    val language = LocalAppLanguage.current
    var reflection by remember { mutableStateOf(initialReflection) }
    var mood by remember { mutableStateOf(initialMood) }

    val moods = listOf(
        "great" to if (language == AppLanguage.ARABIC) "ممتاز 😄" else "Great 😄",
        "good" to if (language == AppLanguage.ARABIC) "جيد 🙂" else "Good 🙂",
        "neutral" to if (language == AppLanguage.ARABIC) "عادي 😐" else "Neutral 😐",
        "tired" to if (language == AppLanguage.ARABIC) "مرهق 🥱" else "Tired 🥱"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(AppStrings.reflectionDialogTitle(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = AppStrings.reflectionPrompt(language),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    moods.forEach { (key, label) ->
                        FilterChip(
                            selected = mood == key,
                            onClick = { mood = key },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = reflection,
                    onValueChange = { reflection = it },
                    label = { Text(AppStrings.reflectionInputLabel(language)) },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(reflection, mood) }
            ) {
                Text(AppStrings.save(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.cancel(language))
            }
        }
    )
}
