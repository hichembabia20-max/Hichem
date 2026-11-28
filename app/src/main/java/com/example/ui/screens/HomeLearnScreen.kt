package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ArabicCurriculum
import com.example.data.model.Flashcard
import com.example.data.model.QuizMode
import com.example.data.model.QuizResult
import com.example.data.model.UiState
import com.example.data.model.UserProgress

@Composable
fun HomeLearnScreen(
  progressState: UiState<UserProgress>,
  flashcardsState: UiState<List<Flashcard>>,
  quizResultsState: UiState<List<QuizResult>>,
  onNavigateToAlphabet: () -> Unit,
  onNavigateToVocabulary: () -> Unit,
  onNavigateToQuiz: (QuizMode?) -> Unit,
  onNavigateToFlashcards: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val progress = (progressState as? UiState.Success)?.data ?: UserProgress()
  val flashcardsCount = (flashcardsState as? UiState.Success)?.data?.size ?: 0
  val recentQuizzes = (quizResultsState as? UiState.Success)?.data.orEmpty().take(3)

  val masteredLettersCount = progress.masteredLetters.size
  val totalLetters = ArabicCurriculum.letters.size
  val learnedWordsCount = progress.learnedWords.size
  val totalWords = ArabicCurriculum.words.size

  val lettersProgress = masteredLettersCount.toFloat() / totalLetters.coerceAtLeast(1)
  val wordsProgress = learnedWordsCount.toFloat() / totalWords.coerceAtLeast(1)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 840.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // 1. Clean Dashboard Greeting Header Banner
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(164.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_hero_banner),
              contentDescription = "بانر لوحة التعلم الرئيسية",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(
                      Color.Black.copy(alpha = 0.22f),
                      MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                    )
                  )
                )
            )
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = MaterialTheme.colorScheme.tertiaryContainer,
                  contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.AutoAwesome,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "المستوى: ${progress.learnerLevelTitle()}",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }

                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = Color.Black.copy(alpha = 0.35f),
                  contentColor = Color.White,
                ) {
                  Text(
                    text = "لوحة التعلّم",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }

              Column {
                Text(
                  text = "مرحباً بك، ${progress.displayName}",
                  style = MaterialTheme.typography.headlineMedium,
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "اختر قسماً للبدء أو واصل تقدّمك اليومي في اللغة العربية",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color.White.copy(alpha = 0.92f),
                )
              }
            }
          }
        }
      }

      // Error banner if progress failed to sync
      if (progressState is UiState.Error) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = progressState.message,
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(14.dp),
            )
          }
        }
      }

      // 2. Dashboard KPI Row (Streak, XP, Completed Quizzes)
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          DashboardMetricTile(
            icon = Icons.Rounded.LocalFireDepartment,
            value = "${progress.streakDays}",
            label = "سلسلة الأيام",
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f),
          )
          DashboardMetricTile(
            icon = Icons.Rounded.Bolt,
            value = "${progress.xp}",
            label = "نقاط الخبرة",
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
          )
          DashboardMetricTile(
            icon = Icons.Rounded.EmojiEvents,
            value = "${progress.quizzesCompleted}",
            label = "اختبارات مكتملة",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // 3. Learning Categories Navigation Cards (Alphabet, Vocab, Flashcards, Quizzes)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "أقسام التعلّم",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "اختر مسارك",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          }

          BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val fourColumns = maxWidth >= 680.dp
            if (fourColumns) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                CategoryNavigationCard(
                  title = "الحروف الأبجدية",
                  englishTag = "Alphabet",
                  description = "٢٨ حرفاً بأشكالها وحركاتها",
                  metricText = "$masteredLettersCount / $totalLetters متقن",
                  progress = lettersProgress,
                  icon = Icons.Rounded.Spellcheck,
                  iconBg = MaterialTheme.colorScheme.primaryContainer,
                  iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                  onClick = onNavigateToAlphabet,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("module_alphabet_card"),
                )
                CategoryNavigationCard(
                  title = "المفردات",
                  englishTag = "Vocab",
                  description = "كلمات مصنّفة مع النطق",
                  metricText = "$learnedWordsCount / $totalWords كلمة",
                  progress = wordsProgress,
                  icon = Icons.AutoMirrored.Rounded.MenuBook,
                  iconBg = MaterialTheme.colorScheme.secondaryContainer,
                  iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                  onClick = onNavigateToVocabulary,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("module_vocab_card"),
                )
                CategoryNavigationCard(
                  title = "البطاقات",
                  englishTag = "Flashcards",
                  description = "مراجعة سريعة وحفظ ذكي",
                  metricText = "$flashcardsCount بطاقة",
                  progress = null,
                  icon = Icons.Rounded.Style,
                  iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                  iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                  onClick = onNavigateToFlashcards,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("module_flashcards_card"),
                )
                CategoryNavigationCard(
                  title = "الاختبارات",
                  englishTag = "Quizzes",
                  description = "تحديات الحروف والاستماع",
                  metricText = "${progress.quizzesCompleted} مكتمل",
                  progress = null,
                  icon = Icons.Rounded.Quiz,
                  iconBg = MaterialTheme.colorScheme.surfaceVariant,
                  iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                  onClick = { onNavigateToQuiz(null) },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("module_quiz_card"),
                )
              }
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  CategoryNavigationCard(
                    title = "الحروف الأبجدية",
                    englishTag = "Alphabet",
                    description = "٢٨ حرفاً بأشكالها وحركاتها",
                    metricText = "$masteredLettersCount / $totalLetters متقن",
                    progress = lettersProgress,
                    icon = Icons.Rounded.Spellcheck,
                    iconBg = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onNavigateToAlphabet,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("module_alphabet_card"),
                  )
                  CategoryNavigationCard(
                    title = "المفردات",
                    englishTag = "Vocab",
                    description = "كلمات مصنّفة مع النطق",
                    metricText = "$learnedWordsCount / $totalWords كلمة",
                    progress = wordsProgress,
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    iconBg = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onNavigateToVocabulary,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("module_vocab_card"),
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  CategoryNavigationCard(
                    title = "البطاقات",
                    englishTag = "Flashcards",
                    description = "مراجعة سريعة وحفظ ذكي",
                    metricText = "$flashcardsCount بطاقة",
                    progress = null,
                    icon = Icons.Rounded.Style,
                    iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = onNavigateToFlashcards,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("module_flashcards_card"),
                  )
                  CategoryNavigationCard(
                    title = "الاختبارات",
                    englishTag = "Quizzes",
                    description = "تحديات الحروف والاستماع",
                    metricText = "${progress.quizzesCompleted} مكتمل",
                    progress = null,
                    icon = Icons.Rounded.Quiz,
                    iconBg = MaterialTheme.colorScheme.surfaceVariant,
                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = { onNavigateToQuiz(null) },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("module_quiz_card"),
                  )
                }
              }
            }
          }
        }
      }

      // 4. Daily Quick Challenge Card
      item {
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.primaryContainer,
          tonalElevation = 1.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "تحدّي اليوم السريع",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "٥ أسئلة سريعة لتثبيت المفردات (+95 XP)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
              onClick = { onNavigateToQuiz(QuizMode.VOCABULARY) },
              shape = MaterialTheme.shapes.medium,
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
              modifier = Modifier
                .height(48.dp)
                .testTag("start_daily_quiz_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(text = "ابدأ")
            }
          }
        }
      }

      // 5. Recent Quiz Activity Card
      item {
        OutlinedCard(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
              )
              Text(
                text = "آخر نتائج الاختبارات",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
            if (recentQuizzes.isEmpty()) {
              Text(
                text = "لم تُكمل أي اختبار بعد — جرّب قسم الاختبارات لتظهر نتائجك هنا.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            } else {
              recentQuizzes.forEach { result ->
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = result.resolvedMode().titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "${result.score}/${result.totalQuestions}",
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.Bold,
                    )
                    Surface(
                      shape = RoundedCornerShape(999.dp),
                      color = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                      Text(
                        text = "+${result.xpEarned} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DashboardMetricTile(
  icon: ImageVector,
  value: String,
  label: String,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
    modifier = modifier,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = tint,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun CategoryNavigationCard(
  title: String,
  englishTag: String,
  description: String,
  metricText: String,
  progress: Float?,
  icon: ImageVector,
  iconBg: Color,
  iconTint: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    onClick = onClick,
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surface,
    ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(iconBg),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(24.dp),
          )
        }

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        ) {
          Text(
            text = englishTag,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (progress != null) {
        LinearProgressIndicator(
          progress = { progress.coerceIn(0f, 1f) },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(999.dp)),
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
      } else {
        Spacer(modifier = Modifier.height(6.dp))
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = metricText,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}
