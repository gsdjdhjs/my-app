package com.example.data

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.DailyTask
import com.example.data.model.TimeBlock
import com.example.data.repository.DayRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class DayRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun createTask_validPayload_createsDocumentAndReturnsId() = runBlocking {
        val aliceUid: String = signInTestUser(ALICE_EMAIL)
        val repository = DayRepository(firestore)

        val task = DailyTask(
            title = "جلسة قراءة وتنظيم 30 دقيقة",
            date = "2026-11-08",
            timeBlock = TimeBlock.MORNING.key,
            startTime = "07:00",
            durationMinutes = 30,
            priority = "high",
            category = "study",
            completed = false
        )

        val createResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.createTask(aliceUid, task)
        }
        assertTrue(createResult.isSuccess)
        val taskId = createResult.getOrThrow()
        assertTrue(taskId.isNotEmpty())
    }

    @Test
    fun observeTasksForDate_authenticatedOwner_emitsMatchingTasks() = runBlocking {
        val aliceUid: String = signInTestUser(ALICE_EMAIL)
        val repository = DayRepository(firestore)

        val uniqueDate = "2026-11-" + (10 + (System.currentTimeMillis() % 15))
        val task = DailyTask(
            title = "مراجعة جدول الأعمال",
            date = uniqueDate,
            timeBlock = TimeBlock.MORNING.key,
            startTime = "08:00",
            durationMinutes = 45,
            priority = "medium",
            category = "work",
            completed = false
        )

        val taskId = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.createTask(aliceUid, task).getOrThrow()
        }

        val emittedTasks = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeTasksForDate(aliceUid, uniqueDate).first { list ->
                list.any { it.id == taskId }
            }
        }
        assertTrue(emittedTasks.map { it.id }.contains(taskId))
    }

    @Test
    fun crossUserAccess_bobCannotReadAliceTask_failsWithPermissionDenied() = runBlocking {
        val aliceUid: String = signInTestUser(ALICE_EMAIL)
        val aliceRepo = DayRepository(firestore)

        val task = DailyTask(
            title = "مهمة خاصة بأليس",
            date = "2026-11-08",
            timeBlock = TimeBlock.EVENING.key,
            priority = "high",
            category = "personal",
            completed = false
        )
        val taskId = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.createTask(aliceUid, task).getOrThrow()
        }

        // Switch to Bob
        signInTestUser(BOB_EMAIL)
        val docRef = firestore.collection("users").document(aliceUid).collection("tasks").document(taskId)
        try {
            withTimeout(DEFAULT_TIMEOUT_MS) {
                docRef.get().await()
            }
            fail("Expected FirebaseFirestoreException PERMISSION_DENIED")
        } catch (e: FirebaseFirestoreException) {
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, e.code)
        }
    }

    @Test
    fun observeTasks_unauthenticatedUser_failsWithPermissionDenied() = runBlocking {
        auth.signOut()
        val repository = DayRepository(firestore)

        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repository.observeTasksForDate("fake_user_id", "2026-11-08").first()
            }
            fail("Expected Flow cancellation with PERMISSION_DENIED")
        } catch (e: Exception) {
            val firestoreException = checkNotNull(e.unwrapFirestoreException()) {
                "Expected nested FirebaseFirestoreException, got $e"
            }
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreException.code)
        }
    }

    private companion object {
        const val ALICE_EMAIL = "alice@daytest.com"
        const val BOB_EMAIL = "bob@daytest.com"
        const val DEFAULT_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 3000L
    }
}
