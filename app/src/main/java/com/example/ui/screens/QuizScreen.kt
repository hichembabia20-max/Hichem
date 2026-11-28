package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuizMode
import com.example.data.model.QuizResult
import com.example.data.model.UiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.viewmodel.QuizSessionState

@Composable
fun QuizScreen(
  session: QuizSessionState,
  quizResultsState: UiState<List<QuizResult>>,
  onStartQuiz: (QuizMode) -> Unit,
  onSelectOption: (Int) -> Unit,
  onNextQuestion: () -> Unit,
  onExitQuiz: () -> Unit,
  onSpeakArabic: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    if (!session.isActive) {
      QuizModeHub(
        quizResultsState = quizResultsState,
        onStartQuiz = onStartQuiz,
        modifier = Modifier.widthIn(max = 760.dp),
      )
    } else if (session.isFinished) {
      BackHandler { onExitQuiz() }
      QuizResultSummary(
        session = session,
        onRetry = { onStartQuiz(session.mode) },
        onDone = onExitQuiz,
        modifier = Modifier.widthIn(max = 600.dp),
      )
    } else {
      BackHandler { onExitQuiz() }
      ActiveQuizView(
        session = session,
        onSelectOption = onSelectOption,
        onNextQuestion = onNextQuestion,
        onExitQuiz = onExitQuiz,
        onSpeakArabic = onSpeakArabic,
        modifier = Modifier.widthIn(max = 640.dp),
      )
    }
  }
}

@Composable
private fun QuizModeHub(
  quizResultsState: UiState<List<QuizResult>>,
  onStartQuiz: (QuizMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  val history = (quizResultsState as? UiState.Success)?.data.orEmpty()

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "اختر نوع الاختبار",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "كل اختبار يتكون من ٥ أسئلة سريعة ويكسبك نقاط خبرة إضافية",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    item {
      QuizModeCard(
        mode = QuizMode.LETTERS,
        icon = Icons.Rounded.Spellcheck,
        badgeText = "الحروف والأصوات",
        onClick = { onStartQuiz(QuizMode.LETTERS) },
      )
    }

    item {
      QuizModeCard(
        mode = QuizMode.VOCABULARY,
        icon = Icons.Rounded.AutoStories,
        badgeText = "المفردات والمعاني",
        onClick = { onStartQuiz(QuizMode.VOCABULARY) },
      )
    }

    item {
      QuizModeCard(
        mode = QuizMode.LISTENING,
        icon = Icons.Rounded.Headphones,
        badgeText = "استماع ونطق",
        onClick = { onStartQuiz(QuizMode.LISTENING) },
      )
    }

    item {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "سجل اختباراتك السابقة",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
    }

    if (history.isEmpty()) {
      item {
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 1.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "لا توجد نتائج مسجلة حتى الآن. اختر أحد المسارات أعلاه للبدء!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(18.dp),
          )
        }
      }
    } else {
      items(history, key = { it.id }) { item ->
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 1.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = item.resolvedMode().titleAr,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "الإجابات الصحيحة: ${item.score} من ${item.totalQuestions}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.tertiaryContainer,
            ) {
              Text(
                text = "+${item.xpEarned} XP",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun QuizModeCard(
  mode: QuizMode,
  icon: ImageVector,
  badgeText: String,
  onClick: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.large)
      .clickable(onClick = onClick)
      .testTag("quiz_mode_${mode.key}"),
  ) {
    Row(
      modifier = Modifier.padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(54.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(28.dp),
        )
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = badgeText,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = mode.titleAr,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = mode.subtitleAr,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun ActiveQuizView(
  session: QuizSessionState,
  onSelectOption: (Int) -> Unit,
  onNextQuestion: () -> Unit,
  onExitQuiz: () -> Unit,
  onSpeakArabic: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val question = session.questions.getOrNull(session.currentIndex) ?: return
  val total = session.questions.size
  val progress = (session.currentIndex + 1).toFloat() / total.coerceAtLeast(1)

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(
        onClick = onExitQuiz,
        modifier = Modifier.size(48.dp),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "الخروج من الاختبار",
        )
      }
      Text(
        text = "السؤال ${session.currentIndex + 1} من $total",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Text(
          text = "النقاط: ${session.score}",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
      }
    }

    LinearProgressIndicator(
      progress = { progress },
      modifier = Modifier
        .fillMaxWidth()
        .height(8.dp)
        .clip(RoundedCornerShape(999.dp)),
    )

    Card(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
      ) {
        Text(
          text = question.promptAr,
          style = MaterialTheme.typography.titleLarge,
          textAlign = TextAlign.Center,
        )
        Text(
          text = question.promptHighlight,
          fontFamily = AmiriFontFamily,
          fontSize = 44.sp,
          lineHeight = 56.sp,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center,
        )
        Text(
          text = question.promptSubtext,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        FilledTonalButton(
          onClick = { onSpeakArabic(question.audioText) },
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier
            .height(48.dp)
            .testTag("quiz_speak_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = null,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "استمع للنطق")
        }
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      question.options.forEachIndexed { idx, optionText ->
        val isSelected = session.selectedOptionIndex == idx
        val isCorrect = idx == question.correctIndex
        val containerColor = when {
          !session.isAnswerRevealed -> MaterialTheme.colorScheme.surface
          isCorrect -> MaterialTheme.colorScheme.primaryContainer
          isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
          else -> MaterialTheme.colorScheme.surface
        }
        val borderColor = when {
          !session.isAnswerRevealed -> MaterialTheme.colorScheme.outline
          isCorrect -> MaterialTheme.colorScheme.primary
          isSelected && !isCorrect -> MaterialTheme.colorScheme.error
          else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        }

        Surface(
          shape = MaterialTheme.shapes.medium,
          color = containerColor,
          border = BorderStroke(if (isSelected || (session.isAnswerRevealed && isCorrect)) 2.dp else 1.dp, borderColor),
          modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = !session.isAnswerRevealed) { onSelectOption(idx) }
            .testTag("quiz_option_$idx"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = optionText,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.weight(1f),
            )
            if (session.isAnswerRevealed) {
              if (isCorrect) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = "إجابة صحيحة",
                  tint = MaterialTheme.colorScheme.primary,
                )
              } else if (isSelected) {
                Icon(
                  imageVector = Icons.Rounded.Cancel,
                  contentDescription = "إجابة خاطئة",
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          }
        }
      }
    }

    AnimatedVisibility(visible = session.isAnswerRevealed) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = question.explanationAr,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(14.dp),
          )
        }

        Button(
          onClick = onNextQuestion,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("quiz_next_button"),
        ) {
          Text(
            text = if (session.currentIndex + 1 < total) "السؤال التالي" else "عرض النتيجة النهائية",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
private fun QuizResultSummary(
  session: QuizSessionState,
  onRetry: () -> Unit,
  onDone: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val total = session.questions.size.coerceAtLeast(1)
  val percent = (session.score * 100) / total

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(92.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.tertiaryContainer),
    ) {
      Icon(
        imageVector = Icons.Rounded.EmojiEvents,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = Modifier.size(48.dp),
      )
    }

    Spacer(modifier = Modifier.height(18.dp))

    Text(
      text = if (percent >= 80) "أداء رائع ومميّز!" else "أحسنت المحاولة!",
      style = MaterialTheme.typography.headlineMedium,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = "أجبت بشكل صحيح على ${session.score} من $total أسئلة ($percent%)",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(18.dp))

    Surface(
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.primaryContainer,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(18.dp),
      ) {
        if (session.isSavingResult) {
          CircularProgressIndicator(modifier = Modifier.size(28.dp))
          Spacer(modifier = Modifier.height(8.dp))
          Text(text = "جارٍ حفظ نتيجتك في السحابة...")
        } else {
          Text(
            text = "+${session.lastEarnedXp} نقطة خبرة (XP)",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "تم تحديث مستواك وسلسلتك اليومية",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      OutlinedButton(
        onClick = onRetry,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
          .weight(1f)
          .height(52.dp),
      ) {
        Text(text = "إعادة المحاولة")
      }
      Button(
        onClick = onDone,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
          .weight(1f)
          .height(52.dp)
          .testTag("quiz_done_button"),
      ) {
        Text(text = "إنهاء")
      }
    }
  }
}
