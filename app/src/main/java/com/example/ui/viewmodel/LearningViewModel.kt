package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ArabicCurriculum
import com.example.data.model.ArabicWord
import com.example.data.model.Flashcard
import com.example.data.model.QuizMode
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizResult
import com.example.data.model.UiState
import com.example.data.model.UserProgress
import com.example.data.repository.LearningRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuizSessionState(
  val isActive: Boolean = false,
  val mode: QuizMode = QuizMode.LETTERS,
  val questions: List<QuizQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val isAnswerRevealed: Boolean = false,
  val score: Int = 0,
  val isFinished: Boolean = false,
  val lastEarnedXp: Long = 0L,
  val isSavingResult: Boolean = false,
)

class LearningViewModel(
  private val repository: LearningRepository,
  private val currentUserId: String,
  private val displayName: String,
) : ViewModel() {

  private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val events: SharedFlow<String> = _events.asSharedFlow()

  private val _quizSession = MutableStateFlow(QuizSessionState())
  val quizSession: StateFlow<QuizSessionState> = _quizSession.asStateFlow()

  val progressState: StateFlow<UiState<UserProgress>> =
    repository.observeUserProgress(currentUserId)
      .map<UserProgress, UiState<UserProgress>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing user progress", rootError)
        emit(UiState.Error(rootError.message ?: "تعذّر تحميل بيانات التقدّم"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val flashcardsState: StateFlow<UiState<List<Flashcard>>> =
    repository.observeFlashcards(currentUserId)
      .map<List<Flashcard>, UiState<List<Flashcard>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing flashcards", rootError)
        emit(UiState.Error(rootError.message ?: "تعذّر تحميل البطاقات التعليمية"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val quizResultsState: StateFlow<UiState<List<QuizResult>>> =
    repository.observeQuizResults(currentUserId)
      .map<List<QuizResult>, UiState<List<QuizResult>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing quiz results", rootError)
        emit(UiState.Error(rootError.message ?: "تعذّر تحميل سجل الاختبارات"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  init {
    viewModelScope.launch {
      repository.ensureUserProfile(currentUserId, displayName)
        .onFailure {
          _events.tryEmit("تعذّر تهيئة الملف الشخصي، تحقّق من الاتصال بالإنترنت.")
        }
    }
  }

  private fun currentProgressOrDefault(): UserProgress =
    (progressState.value as? UiState.Success)?.data
      ?: UserProgress(userId = currentUserId, displayName = displayName)

  fun toggleMasteredLetter(letterId: String) {
    val progress = currentProgressOrDefault()
    viewModelScope.launch {
      repository.toggleMasteredLetter(currentUserId, letterId, progress)
        .onSuccess { mastered ->
          val msg = if (mastered) "أحسنت! تم تسجيل إتقان الحرف (+10 XP)" else "تمت إزالة علامة الإتقان"
          _events.tryEmit(msg)
        }
        .onFailure {
          _events.tryEmit("تعذّر حفظ التقدّم، حاول مجدداً.")
        }
    }
  }

  fun toggleLearnedWord(wordId: String) {
    val progress = currentProgressOrDefault()
    viewModelScope.launch {
      repository.toggleLearnedWord(currentUserId, wordId, progress)
        .onSuccess { learned ->
          val msg = if (learned) "رائع! أُضيفت الكلمة إلى حصيلتك (+10 XP)" else "تمت إزالة الكلمة من المحفوظات"
          _events.tryEmit(msg)
        }
        .onFailure {
          _events.tryEmit("تعذّر تحديث حالة الكلمة.")
        }
    }
  }

  fun saveWordAsFlashcard(word: ArabicWord) {
    val existing = (flashcardsState.value as? UiState.Success)?.data.orEmpty()
    if (existing.any { it.arabicText == word.arabic }) {
      _events.tryEmit("هذه الكلمة محفوظة بالفعل في بطاقاتك.")
      return
    }
    viewModelScope.launch {
      repository.addFlashcard(
        userId = currentUserId,
        arabicText = word.arabic,
        meaning = "${word.meaningAr} (${word.meaningEn})",
        transliteration = word.transliteration,
        exampleNote = word.exampleSentence,
        category = word.category.key,
      ).onSuccess {
        _events.tryEmit("تمت إضافة «${word.arabic}» إلى بطاقاتك التعليمية.")
      }.onFailure {
        _events.tryEmit("تعذّر حفظ البطاقة.")
      }
    }
  }

  fun addCustomFlashcard(
    arabicText: String,
    meaning: String,
    transliteration: String,
    exampleNote: String,
  ) {
    if (arabicText.isBlank() || meaning.isBlank()) {
      _events.tryEmit("يرجى إدخال الكلمة العربية والمعنى.")
      return
    }
    viewModelScope.launch {
      repository.addFlashcard(
        userId = currentUserId,
        arabicText = arabicText,
        meaning = meaning,
        transliteration = transliteration,
        exampleNote = exampleNote,
        category = "custom",
      ).onSuccess {
        _events.tryEmit("تم إنشاء البطاقة بنجاح.")
      }.onFailure {
        _events.tryEmit("تعذّر إنشاء البطاقة.")
      }
    }
  }

  fun updateFlashcard(
    cardId: String,
    arabicText: String,
    meaning: String,
    transliteration: String,
    exampleNote: String,
    category: String,
  ) {
    if (arabicText.isBlank() || meaning.isBlank()) {
      _events.tryEmit("يرجى إدخال النص العربي والمعنى.")
      return
    }
    viewModelScope.launch {
      repository.updateFlashcard(
        userId = currentUserId,
        cardId = cardId,
        arabicText = arabicText,
        meaning = meaning,
        transliteration = transliteration,
        exampleNote = exampleNote,
        category = category,
      ).onSuccess {
        _events.tryEmit("تم تحديث البطاقة.")
      }.onFailure {
        _events.tryEmit("تعذّر تعديل البطاقة.")
      }
    }
  }

  fun reviewFlashcard(card: Flashcard, known: Boolean) {
    viewModelScope.launch {
      repository.recordFlashcardReview(
        userId = currentUserId,
        cardId = card.id,
        known = known,
        currentMastery = card.masteryLevel,
        currentReviews = card.reviewCount,
      ).onFailure {
        _events.tryEmit("تعذّر حفظ نتيجة المراجعة.")
      }
    }
  }

  fun deleteFlashcard(cardId: String) {
    viewModelScope.launch {
      repository.deleteFlashcard(currentUserId, cardId)
        .onSuccess { _events.tryEmit("تم حذف البطاقة.") }
        .onFailure { _events.tryEmit("تعذّر حذف البطاقة.") }
    }
  }

  fun startQuiz(mode: QuizMode) {
    val questions = ArabicCurriculum.generateQuizQuestions(mode = mode, count = 5)
    _quizSession.value = QuizSessionState(
      isActive = true,
      mode = mode,
      questions = questions,
      currentIndex = 0,
      selectedOptionIndex = null,
      isAnswerRevealed = false,
      score = 0,
      isFinished = false,
    )
  }

  fun selectQuizOption(optionIndex: Int) {
    val current = _quizSession.value
    if (!current.isActive || current.isAnswerRevealed || current.isFinished) return
    val question = current.questions.getOrNull(current.currentIndex) ?: return
    val isCorrect = optionIndex == question.correctIndex
    _quizSession.value = current.copy(
      selectedOptionIndex = optionIndex,
      isAnswerRevealed = true,
      score = if (isCorrect) current.score + 1 else current.score,
    )
  }

  fun advanceQuiz() {
    val current = _quizSession.value
    if (!current.isActive) return
    if (current.currentIndex + 1 < current.questions.size) {
      _quizSession.value = current.copy(
        currentIndex = current.currentIndex + 1,
        selectedOptionIndex = null,
        isAnswerRevealed = false,
      )
    } else {
      val progress = currentProgressOrDefault()
      _quizSession.value = current.copy(isFinished = true, isSavingResult = true)
      viewModelScope.launch {
        repository.saveQuizCompletion(
          userId = currentUserId,
          mode = current.mode,
          score = current.score,
          totalQuestions = current.questions.size,
          currentProgress = progress,
        ).onSuccess { xp ->
          _quizSession.value = _quizSession.value.copy(
            isSavingResult = false,
            lastEarnedXp = xp,
          )
        }.onFailure {
          _quizSession.value = _quizSession.value.copy(isSavingResult = false)
          _events.tryEmit("تم إنهاء الاختبار، لكن تعذّر حفظ النتيجة سحابياً.")
        }
      }
    }
  }

  fun exitQuiz() {
    _quizSession.value = QuizSessionState()
  }

  private companion object {
    const val TAG = "LearningVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
