package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.ArabicCurriculum
import com.example.data.model.ArabicWord
import com.example.data.model.VocabCategory
import com.example.ui.theme.AmiriFontFamily

@Composable
fun VocabularyScreen(
  learnedWordIds: List<String>,
  savedArabicTexts: Set<String>,
  onSpeakArabic: (String) -> Unit,
  onToggleLearned: (String) -> Unit,
  onSaveFlashcard: (ArabicWord) -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf<VocabCategory?>(null) }

  val filteredWords = remember(searchQuery, selectedCategory) {
    val q = searchQuery.trim().lowercase()
    ArabicCurriculum.words.filter { word ->
      val matchesCat = selectedCategory == null || word.category == selectedCategory
      val matchesQuery = q.isEmpty() ||
        word.arabic.contains(q) ||
        word.meaningAr.contains(q) ||
        word.meaningEn.lowercase().contains(q) ||
        word.transliteration.lowercase().contains(q)
      matchesCat && matchesQuery
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 760.dp)
        .fillMaxSize(),
    ) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        singleLine = true,
        placeholder = { Text("ابحث عن كلمة عربية أو معناها...") },
        leadingIcon = {
          Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(imageVector = Icons.Rounded.Close, contentDescription = "مسح البحث")
            }
          }
        },
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp)
          .testTag("vocab_search_input"),
      )

      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        item {
          FilterChip(
            selected = selectedCategory == null,
            onClick = { selectedCategory = null },
            label = { Text("الكل (${ArabicCurriculum.words.size})") },
          )
        }
        items(VocabCategory.entries) { category ->
          FilterChip(
            selected = selectedCategory == category,
            onClick = { selectedCategory = if (selectedCategory == category) null else category },
            label = { Text(category.titleAr) },
          )
        }
      }

      if (filteredWords.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "لا توجد كلمات مطابقة لبحثك. جرّب تصنيفاً آخر.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(filteredWords, key = { it.id }) { word ->
            val learned = learnedWordIds.contains(word.id)
            val saved = savedArabicTexts.contains(word.arabic)
            VocabularyWordCard(
              word = word,
              isLearned = learned,
              isSavedAsCard = saved,
              onSpeak = onSpeakArabic,
              onToggleLearned = { onToggleLearned(word.id) },
              onSaveFlashcard = { onSaveFlashcard(word) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun VocabularyWordCard(
  word: ArabicWord,
  isLearned: Boolean,
  isSavedAsCard: Boolean,
  onSpeak: (String) -> Unit,
  onToggleLearned: () -> Unit,
  onSaveFlashcard: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = if (isLearned) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
      } else {
        MaterialTheme.colorScheme.surface
      },
    ),
    border = if (isLearned) {
      BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    } else null,
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("vocab_card_${word.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          ) {
            Text(
              text = word.category.titleAr,
              style = MaterialTheme.typography.labelSmall,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = word.arabic,
            fontFamily = AmiriFontFamily,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${word.meaningAr} • ${word.meaningEn}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = word.transliteration,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        FilledTonalIconButton(
          onClick = { onSpeak(word.arabic) },
          modifier = Modifier
            .size(48.dp)
            .testTag("speak_word_${word.id}"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "استمع لنطق ${word.arabic}",
          )
        }
      }

      // Example Sentence Row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(MaterialTheme.shapes.small)
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
          .clickable { onSpeak(word.exampleSentence) }
          .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = word.exampleSentence,
            fontFamily = AmiriFontFamily,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = word.exampleMeaningAr,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
          contentDescription = "استمع للمثال",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }

      // Action Buttons Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onSaveFlashcard,
          enabled = !isSavedAsCard,
          shape = MaterialTheme.shapes.small,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("save_card_${word.id}"),
        ) {
          Icon(
            imageVector = if (isSavedAsCard) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = if (isSavedAsCard) "في بطاقاتي" else "حفظ كبطاقة")
        }

        FilledTonalButton(
          onClick = onToggleLearned,
          shape = MaterialTheme.shapes.small,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("learn_word_${word.id}"),
        ) {
          Icon(
            imageVector = if (isLearned) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = if (isLearned) "تعلّمتها ✓" else "تعلّمتها (+10)")
        }
      }
    }
  }
}
