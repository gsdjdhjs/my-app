package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TimeBlock(val key: String, val titleAr: String, val titleEn: String) {
    MORNING("morning", "الصباح", "Morning"),
    AFTERNOON("afternoon", "بعد الظهر", "Afternoon"),
    EVENING("evening", "المساء", "Evening"),
    NIGHT("night", "الليل", "Night");

    fun localizedTitle(isArabic: Boolean): String = if (isArabic) titleAr else titleEn

    companion object {
        fun fromKey(key: String): TimeBlock = entries.firstOrNull { it.key == key } ?: MORNING
    }
}

enum class TaskPriority(val key: String, val titleAr: String, val titleEn: String) {
    HIGH("high", "عالية", "High"),
    MEDIUM("medium", "متوسطة", "Medium"),
    LOW("low", "منخفضة", "Low");

    fun localizedTitle(isArabic: Boolean): String = if (isArabic) titleAr else titleEn

    companion object {
        fun fromKey(key: String): TaskPriority = entries.firstOrNull { it.key == key } ?: MEDIUM
    }
}

enum class TaskCategory(val key: String, val titleAr: String, val titleEn: String) {
    WORK("work", "عمل", "Work"),
    STUDY("study", "دراسة", "Study"),
    HEALTH("health", "صحة ورياضة", "Health & Fitness"),
    PERSONAL("personal", "شخصي", "Personal"),
    SPIRITUAL("spiritual", "عبادة وروحانيات", "Spiritual"),
    OTHER("other", "عام", "General");

    fun localizedTitle(isArabic: Boolean): String = if (isArabic) titleAr else titleEn

    companion object {
        fun fromKey(key: String): TaskCategory = entries.firstOrNull { it.key == key } ?: OTHER
    }
}

@IgnoreExtraProperties
data class DailyTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val date: String = "", // YYYY-MM-DD
    val timeBlock: String = TimeBlock.MORNING.key,
    val startTime: String = "", // HH:mm
    val durationMinutes: Long = 30L,
    val priority: String = TaskPriority.MEDIUM.key,
    val category: String = TaskCategory.OTHER.key,
    val completed: Boolean = false,
    @ServerTimestamp val completedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class Habit(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val icon: String = "check_circle",
    val category: String = "عام",
    val completedDates: List<String> = emptyList(), // YYYY-MM-DD
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class DayNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val date: String = "", // YYYY-MM-DD
    val topPriorities: List<String> = emptyList(),
    val reflection: String = "",
    val mood: String = "good", // great, good, neutral, tired
    val waterGlasses: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val dailyTargetTasks: Long = 5L,
    val wakeUpTime: String = "06:00",
    val bedTime: String = "23:00",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
