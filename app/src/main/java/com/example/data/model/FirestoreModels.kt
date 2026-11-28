package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProgress(
  val userId: String = "",
  val displayName: String = "متعلم",
  val xp: Long = 0L,
  val streakDays: Long = 1L,
  val quizzesCompleted: Long = 0L,
  val totalCorrectAnswers: Long = 0L,
  val masteredLetters: List<String> = emptyList(),
  val learnedWords: List<String> = emptyList(),
  val lastPracticeDate: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun learnerLevelTitle(): String = when {
    xp >= 1000 -> "بليغ"
    xp >= 500 -> "فصيح"
    xp >= 200 -> "قارئ"
    xp >= 50 -> "مثابر"
    else -> "مبتدئ"
  }
}

@Keep
@IgnoreExtraProperties
data class Flashcard(
  @DocumentId val id: String = "",
  val userId: String = "",
  val arabicText: String = "",
  val meaning: String = "",
  val transliteration: String = "",
  val exampleNote: String = "",
  val category: String = "custom",
  val masteryLevel: Long = 0L,
  val reviewCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class QuizResult(
  @DocumentId val id: String = "",
  val userId: String = "",
  val mode: String = "letters",
  val score: Long = 0L,
  val totalQuestions: Long = 1L,
  val xpEarned: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun resolvedMode(): QuizMode =
    QuizMode.entries.firstOrNull { it.key == mode } ?: QuizMode.LETTERS
}
