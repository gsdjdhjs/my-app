package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.DailyTask
import com.example.data.model.DayNote
import com.example.data.model.Habit
import com.example.data.model.UserProfile
import com.example.data.util.OperationType
import com.example.data.util.handleFirestoreError
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DayRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    // ================== TASKS ==================

    fun observeTasksForDate(userId: String, date: String): Flow<List<DailyTask>> {
        return db.collection("users").document(userId).collection("tasks")
            .whereEqualTo("date", date)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(DailyTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy<DailyTask> { it.completed }.thenBy { it.startTime.ifEmpty { "99:99" } })
            }
    }

    fun observeAllTasks(userId: String): Flow<List<DailyTask>> {
        return db.collection("users").document(userId).collection("tasks")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(DailyTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.date }
            }
    }

    suspend fun createTask(userId: String, task: DailyTask): Result<String> {
        val docRef = db.collection("users").document(userId).collection("tasks").document()
        val payload = mutableMapOf<String, Any>(
            "userId" to userId,
            "title" to task.title,
            "date" to task.date,
            "timeBlock" to task.timeBlock,
            "priority" to task.priority,
            "category" to task.category,
            "completed" to task.completed,
            "durationMinutes" to task.durationMinutes,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (task.description.isNotBlank()) payload["description"] = task.description
        if (task.startTime.isNotBlank()) payload["startTime"] = task.startTime
        if (task.completed) payload["completedAt"] = FieldValue.serverTimestamp()

        return try {
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateTask(userId: String, task: DailyTask): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("tasks").document(task.id)
        val payload = mutableMapOf<String, Any>(
            "title" to task.title,
            "date" to task.date,
            "timeBlock" to task.timeBlock,
            "priority" to task.priority,
            "category" to task.category,
            "completed" to task.completed,
            "durationMinutes" to task.durationMinutes,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (task.description.isNotBlank()) payload["description"] = task.description
        if (task.startTime.isNotBlank()) payload["startTime"] = task.startTime
        if (task.completed) {
            payload["completedAt"] = task.completedAt ?: FieldValue.serverTimestamp()
        }

        return try {
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleTaskCompleted(userId: String, task: DailyTask): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("tasks").document(task.id)
        val newCompleted = !task.completed
        val payload = mutableMapOf<String, Any>(
            "completed" to newCompleted,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (newCompleted) {
            payload["completedAt"] = FieldValue.serverTimestamp()
        }

        return try {
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("tasks").document(taskId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // ================== HABITS ==================

    fun observeHabits(userId: String): Flow<List<Habit>> {
        return db.collection("users").document(userId).collection("habits")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Habit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.title }
            }
    }

    suspend fun createHabit(userId: String, habit: Habit): Result<String> {
        val docRef = db.collection("users").document(userId).collection("habits").document()
        val payload = mutableMapOf<String, Any>(
            "userId" to userId,
            "title" to habit.title,
            "completedDates" to habit.completedDates,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (habit.icon.isNotBlank()) payload["icon"] = habit.icon
        if (habit.category.isNotBlank()) payload["category"] = habit.category

        return try {
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleHabitDate(userId: String, habit: Habit, date: String): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("habits").document(habit.id)
        val updatedDates = if (habit.completedDates.contains(date)) {
            habit.completedDates.filter { it != date }
        } else {
            habit.completedDates + date
        }
        val payload = mapOf(
            "completedDates" to updatedDates,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteHabit(userId: String, habitId: String): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("habits").document(habitId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // ================== DAY NOTE ==================

    fun observeDayNote(userId: String, date: String): Flow<DayNote?> {
        return db.collection("users").document(userId).collection("day_notes")
            .document(date)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(DayNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }
    }

    suspend fun saveDayNote(userId: String, note: DayNote): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("day_notes").document(note.date)
        val snapshot = docRef.get().await()
        return try {
            if (snapshot.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "date" to note.date,
                    "topPriorities" to note.topPriorities,
                    "waterGlasses" to note.waterGlasses,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (note.reflection.isNotBlank()) payload["reflection"] = note.reflection
                if (note.mood.isNotBlank()) payload["mood"] = note.mood
                docRef.update(payload).await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to userId,
                    "date" to note.date,
                    "topPriorities" to note.topPriorities,
                    "waterGlasses" to note.waterGlasses,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (note.reflection.isNotBlank()) payload["reflection"] = note.reflection
                if (note.mood.isNotBlank()) payload["mood"] = note.mood
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    // ================== USER PROFILE ==================

    suspend fun getUserProfile(userId: String): Result<UserProfile?> {
        val docRef = db.collection("users").document(userId)
        return try {
            val snapshot = docRef.get().await()
            Result.success(snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveUserProfile(userId: String, profile: UserProfile): Result<Unit> {
        val docRef = db.collection("users").document(userId)
        val snapshot = docRef.get().await()
        return try {
            if (snapshot.exists()) {
                val payload = mapOf(
                    "displayName" to profile.displayName,
                    "email" to profile.email,
                    "dailyTargetTasks" to profile.dailyTargetTasks,
                    "wakeUpTime" to profile.wakeUpTime,
                    "bedTime" to profile.bedTime,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(payload).await()
            } else {
                val payload = mapOf(
                    "userId" to userId,
                    "displayName" to profile.displayName,
                    "email" to profile.email,
                    "dailyTargetTasks" to profile.dailyTargetTasks,
                    "wakeUpTime" to profile.wakeUpTime,
                    "bedTime" to profile.bedTime,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }
}
