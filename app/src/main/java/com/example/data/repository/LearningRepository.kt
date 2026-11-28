package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.Flashcard
import com.example.data.model.QuizMode
import com.example.data.model.QuizResult
import com.example.data.model.UserProgress
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LearningRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {

  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  private fun todayIso(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

  suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val docRef = db.collection("users").document(uid)
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val safeName = displayName.trim().ifBlank { "متعلم" }.take(80)
        val payload = mapOf(
          "userId" to uid,
          "displayName" to safeName,
          "xp" to 0L,
          "streakDays" to 1L,
          "quizzesCompleted" to 0L,
          "totalCorrectAnswers" to 0L,
          "masteredLetters" to emptyList<String>(),
          "learnedWords" to emptyList<String>(),
          "lastPracticeDate" to todayIso(),
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  fun observeUserProgress(userId: String): Flow<UserProgress> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch." }
    val path = "users/$uid"
    emitAll(
      db.collection("users").document(uid)
        .snapshots()
        .map { snapshot ->
          snapshot.toObject(
            UserProgress::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          ) ?: UserProgress(userId = uid)
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  suspend fun toggleMasteredLetter(
    userId: String,
    letterId: String,
    currentProgress: UserProgress,
  ): Result<Boolean> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(letterId.isNotBlank()) { "Letter ID must not be blank." }
      val currentlyMastered = currentProgress.masteredLetters.contains(letterId)
      val updatedList = if (currentlyMastered) {
        currentProgress.masteredLetters.filterNot { it == letterId }
      } else {
        (currentProgress.masteredLetters + letterId).distinct().take(28)
      }
      val xpDelta = if (currentlyMastered) 0L else 10L
      val newXp = (currentProgress.xp + xpDelta).coerceIn(0L, 1_000_000L)
      val nextStreak = computeUpdatedStreak(currentProgress)

      db.collection("users").document(uid).update(
        mapOf(
          "masteredLetters" to updatedList,
          "xp" to newXp,
          "streakDays" to nextStreak,
          "lastPracticeDate" to todayIso(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(!currentlyMastered)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun toggleLearnedWord(
    userId: String,
    wordId: String,
    currentProgress: UserProgress,
  ): Result<Boolean> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(wordId.isNotBlank()) { "Word ID must not be blank." }
      val currentlyLearned = currentProgress.learnedWords.contains(wordId)
      val updatedList = if (currentlyLearned) {
        currentProgress.learnedWords.filterNot { it == wordId }
      } else {
        (currentProgress.learnedWords + wordId).distinct().take(200)
      }
      val xpDelta = if (currentlyLearned) 0L else 10L
      val newXp = (currentProgress.xp + xpDelta).coerceIn(0L, 1_000_000L)
      val nextStreak = computeUpdatedStreak(currentProgress)

      db.collection("users").document(uid).update(
        mapOf(
          "learnedWords" to updatedList,
          "xp" to newXp,
          "streakDays" to nextStreak,
          "lastPracticeDate" to todayIso(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(!currentlyLearned)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  fun observeFlashcards(userId: String): Flow<List<Flashcard>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch." }
    val path = "users/$uid/flashcards"
    emitAll(
      db.collection("users").document(uid).collection("flashcards")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            Flashcard::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun addFlashcard(
    userId: String,
    arabicText: String,
    meaning: String,
    transliteration: String,
    exampleNote: String,
    category: String,
  ): Result<Unit> {
    var path = "users/$userId/flashcards"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val cleanArabic = arabicText.trim()
      val cleanMeaning = meaning.trim()
      val cleanTranslit = transliteration.trim().take(120)
      val cleanNote = exampleNote.trim().take(240)
      val cleanCategory = category.trim().ifBlank { "custom" }.take(40)
      require(cleanArabic.isNotEmpty() && cleanArabic.length <= 120) {
        "Arabic text must be 1..120 characters."
      }
      require(cleanMeaning.isNotEmpty() && cleanMeaning.length <= 160) {
        "Meaning must be 1..160 characters."
      }
      val docRef = db.collection("users").document(uid).collection("flashcards").document()
      path = docRef.path
      val payload = mapOf(
        "userId" to uid,
        "arabicText" to cleanArabic,
        "meaning" to cleanMeaning,
        "transliteration" to cleanTranslit,
        "exampleNote" to cleanNote,
        "category" to cleanCategory,
        "masteryLevel" to 0L,
        "reviewCount" to 0L,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateFlashcard(
    userId: String,
    cardId: String,
    arabicText: String,
    meaning: String,
    transliteration: String,
    exampleNote: String,
    category: String,
  ): Result<Unit> {
    val path = "users/$userId/flashcards/$cardId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(cardId.isNotBlank()) { "Card ID must not be blank." }
      val cleanArabic = arabicText.trim()
      val cleanMeaning = meaning.trim()
      require(cleanArabic.isNotEmpty() && cleanArabic.length <= 120)
      require(cleanMeaning.isNotEmpty() && cleanMeaning.length <= 160)
      db.collection("users").document(uid)
        .collection("flashcards").document(cardId)
        .update(
          mapOf(
            "arabicText" to cleanArabic,
            "meaning" to cleanMeaning,
            "transliteration" to transliteration.trim().take(120),
            "exampleNote" to exampleNote.trim().take(240),
            "category" to category.trim().ifBlank { "custom" }.take(40),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun recordFlashcardReview(
    userId: String,
    cardId: String,
    known: Boolean,
    currentMastery: Long,
    currentReviews: Long,
  ): Result<Unit> {
    val path = "users/$userId/flashcards/$cardId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(cardId.isNotBlank()) { "Card ID must not be blank." }
      val nextMastery = if (known) {
        (currentMastery + 1L).coerceAtMost(5L)
      } else {
        (currentMastery - 1L).coerceAtLeast(0L)
      }
      val nextReviews = (currentReviews + 1L).coerceAtMost(10_000L)
      db.collection("users").document(uid)
        .collection("flashcards").document(cardId)
        .update(
          mapOf(
            "masteryLevel" to nextMastery,
            "reviewCount" to nextReviews,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteFlashcard(userId: String, cardId: String): Result<Unit> {
    val path = "users/$userId/flashcards/$cardId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(cardId.isNotBlank()) { "Card ID must not be blank." }
      db.collection("users").document(uid)
        .collection("flashcards").document(cardId)
        .delete()
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  fun observeQuizResults(userId: String): Flow<List<QuizResult>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch." }
    val path = "users/$uid/quiz_results"
    emitAll(
      db.collection("users").document(uid).collection("quiz_results")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(20)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            QuizResult::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun saveQuizCompletion(
    userId: String,
    mode: QuizMode,
    score: Int,
    totalQuestions: Int,
    currentProgress: UserProgress,
  ): Result<Long> {
    var path = "users/$userId/quiz_results"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(totalQuestions in 1..100)
      require(score in 0..totalQuestions)
      val xpEarned = (score * 15L + if (score == totalQuestions) 20L else 5L).coerceIn(0L, 1000L)
      val resultRef = db.collection("users").document(uid).collection("quiz_results").document()
      path = resultRef.path
      val resultPayload = mapOf(
        "userId" to uid,
        "mode" to mode.key,
        "score" to score.toLong(),
        "totalQuestions" to totalQuestions.toLong(),
        "xpEarned" to xpEarned,
        "createdAt" to FieldValue.serverTimestamp(),
      )
      resultRef.set(resultPayload).await()

      val newXp = (currentProgress.xp + xpEarned).coerceIn(0L, 1_000_000L)
      val newQuizzes = (currentProgress.quizzesCompleted + 1L).coerceAtMost(100_000L)
      val newCorrect = (currentProgress.totalCorrectAnswers + score.toLong()).coerceAtMost(1_000_000L)
      val nextStreak = computeUpdatedStreak(currentProgress)

      db.collection("users").document(uid).update(
        mapOf(
          "xp" to newXp,
          "quizzesCompleted" to newQuizzes,
          "totalCorrectAnswers" to newCorrect,
          "streakDays" to nextStreak,
          "lastPracticeDate" to todayIso(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(xpEarned)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  private fun computeUpdatedStreak(progress: UserProgress): Long {
    val today = todayIso()
    if (progress.lastPracticeDate == today) return progress.streakDays.coerceAtLeast(1L)
    if (progress.lastPracticeDate.isBlank()) return 1L
    return (progress.streakDays + 1L).coerceAtMost(10_000L)
  }
}
