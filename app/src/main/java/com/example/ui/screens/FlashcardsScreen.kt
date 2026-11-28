package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Flashcard
import com.example.data.model.UiState
import com.example.ui.theme.AmiriFontFamily

@Composable
fun FlashcardsScreen(
  flashcardsState: UiState<List<Flashcard>>,
  onSpeakArabic: (String) -> Unit,
  onAddFlashcard: (arabic: String, meaning: String, translit: String, note: String) -> Unit,
  onUpdateFlashcard: (cardId: String, arabic: String, meaning: String, translit: String, note: String, category: String) -> Unit,
  onReviewFlashcard: (Flashcard, known: Boolean) -> Unit,
  onDeleteFlashcard: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showEditorDialog by remember { mutableStateOf(false) }
  var editingCard by remember { mutableStateOf<Flashcard?>(null) }
  var studyIndex by remember { mutableIntStateOf(0) }
  var flipped by remember { mutableStateOf(false) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          editingCard = null
          showEditorDialog = true
        },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("add_flashcard_button"),
      ) {
        Icon(imageVector = Icons.Rounded.Add, contentDescription = "إضافة بطاقة جديدة")
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      when (flashcardsState) {
        is UiState.Loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        }

        is UiState.Error -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = flashcardsState.message,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.error,
              textAlign = TextAlign.Center,
            )
          }
        }

        is UiState.Success -> {
          val cards = flashcardsState.data
          if (cards.isEmpty()) {
            EmptyFlashcardsState(
              onCreateFirst = {
                editingCard = null
                showEditorDialog = true
              },
              modifier = Modifier.widthIn(max = 520.dp),
            )
          } else {
            val safeIndex = studyIndex.coerceIn(0, cards.lastIndex)
            val activeCard = cards[safeIndex]

            LazyColumn(
              modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
              contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              item {
                Text(
                  text = "جلسة المراجعة (${safeIndex + 1} / ${cards.size})",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                )
              }

              item {
                FlipFlashcardDeck(
                  card = activeCard,
                  flipped = flipped,
                  onToggleFlip = { flipped = !flipped },
                  onSpeak = { onSpeakArabic(activeCard.arabicText) },
                  onKnown = {
                    onReviewFlashcard(activeCard, true)
                    flipped = false
                    studyIndex = (safeIndex + 1) % cards.size
                  },
                  onNeedsPractice = {
                    onReviewFlashcard(activeCard, false)
                    flipped = false
                    studyIndex = (safeIndex + 1) % cards.size
                  },
                )
              }

              item {
                Text(
                  text = "كل البطاقات المحفوظة (${cards.size})",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(top = 6.dp),
                )
              }

              items(cards, key = { it.id }) { card ->
                FlashcardListItem(
                  card = card,
                  onSpeak = { onSpeakArabic(card.arabicText) },
                  onEdit = {
                    editingCard = card
                    showEditorDialog = true
                  },
                  onDelete = {
                    if (safeIndex >= cards.size - 1) studyIndex = 0
                    onDeleteFlashcard(card.id)
                  },
                )
              }
            }
          }
        }
      }
    }
  }

  if (showEditorDialog) {
    FlashcardEditorDialog(
      existing = editingCard,
      onDismiss = { showEditorDialog = false },
      onSave = { arabic, meaning, translit, note ->
        val current = editingCard
        if (current == null) {
          onAddFlashcard(arabic, meaning, translit, note)
        } else {
          onUpdateFlashcard(current.id, arabic, meaning, translit, note, current.category)
        }
        showEditorDialog = false
      },
    )
  }
}

@Composable
private fun FlipFlashcardDeck(
  card: Flashcard,
  flipped: Boolean,
  onToggleFlip: () -> Unit,
  onSpeak: () -> Unit,
  onKnown: () -> Unit,
  onNeedsPractice: () -> Unit,
) {
  val rotation by animateFloatAsState(
    targetValue = if (flipped) 180f else 0f,
    animationSpec = tween(durationMillis = 360),
    label = "card_flip",
  )

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Card(
      shape = MaterialTheme.shapes.extraLarge,
      colors = CardDefaults.cardColors(
        containerColor = if (rotation <= 90f) {
          MaterialTheme.colorScheme.surface
        } else {
          MaterialTheme.colorScheme.primaryContainer
        },
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(220.dp)
        .graphicsLayer {
          rotationY = rotation
          cameraDistance = 12f * density
        }
        .clip(MaterialTheme.shapes.extraLarge)
        .clickable(onClick = onToggleFlip)
        .testTag("study_flip_card"),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(20.dp),
      ) {
        if (rotation <= 90f) {
          Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Text(
              text = card.arabicText,
              fontFamily = AmiriFontFamily,
              fontSize = 44.sp,
              lineHeight = 56.sp,
              color = MaterialTheme.colorScheme.primary,
              textAlign = TextAlign.Center,
            )
            if (card.transliteration.isNotBlank()) {
              Text(
                text = card.transliteration,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Flip,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "اضغط لقلب البطاقة",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          FilledTonalIconButton(
            onClick = onSpeak,
            modifier = Modifier
              .align(Alignment.TopEnd)
              .size(48.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = "استمع للنطق",
            )
          }
        } else {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .graphicsLayer { rotationY = 180f },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Text(
              text = card.meaning,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              textAlign = TextAlign.Center,
            )
            if (card.exampleNote.isNotBlank()) {
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = card.exampleNote,
                fontFamily = AmiriFontFamily,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "مستوى الإتقان: ${card.masteryLevel}/5 • المراجعات: ${card.reviewCount}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      OutlinedButton(
        onClick = onNeedsPractice,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("card_review_again_button"),
      ) {
        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "تحتاج مراجعة")
      }
      Button(
        onClick = onKnown,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("card_known_button"),
      ) {
        Icon(imageVector = Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "أعرفها جيداً")
      }
    }
  }
}

@Composable
private fun FlashcardListItem(
  card: Flashcard,
  onSpeak: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = card.arabicText,
          fontFamily = AmiriFontFamily,
          fontSize = 26.sp,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = card.meaning,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
        )
        if (card.transliteration.isNotBlank()) {
          Text(
            text = card.transliteration,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onSpeak, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "نطق البطاقة",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
        IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = "تعديل البطاقة",
          )
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.Rounded.Delete,
            contentDescription = "حذف البطاقة",
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}

@Composable
private fun EmptyFlashcardsState(
  onCreateFirst: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(76.dp)
        .clip(RoundedCornerShape(24.dp))
        .background(MaterialTheme.colorScheme.primaryContainer),
    ) {
      Icon(
        imageVector = Icons.Rounded.Style,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.size(38.dp),
      )
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = "مجموعة بطاقاتك فارغة",
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = "احفظ كلمات من قسم المفردات أو أضف بطاقاتك الخاصة لمراجعتها يومياً.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(20.dp))
    FilledTonalButton(
      onClick = onCreateFirst,
      modifier = Modifier.height(48.dp),
    ) {
      Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
      Spacer(modifier = Modifier.width(6.dp))
      Text(text = "إنشاء أول بطاقة")
    }
  }
}

@Composable
private fun FlashcardEditorDialog(
  existing: Flashcard?,
  onDismiss: () -> Unit,
  onSave: (arabic: String, meaning: String, translit: String, note: String) -> Unit,
) {
  var arabicText by remember(existing) { mutableStateOf(existing?.arabicText.orEmpty()) }
  var meaning by remember(existing) { mutableStateOf(existing?.meaning.orEmpty()) }
  var translit by remember(existing) { mutableStateOf(existing?.transliteration.orEmpty()) }
  var note by remember(existing) { mutableStateOf(existing?.exampleNote.orEmpty()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (existing == null) "إضافة بطاقة تعليمية" else "تعديل البطاقة",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = arabicText,
          onValueChange = { if (it.length <= 120) arabicText = it },
          label = { Text("الكلمة أو العبارة العربية *") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("flashcard_arabic_input"),
        )
        OutlinedTextField(
          value = meaning,
          onValueChange = { if (it.length <= 160) meaning = it },
          label = { Text("المعنى أو الترجمة *") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("flashcard_meaning_input"),
        )
        OutlinedTextField(
          value = translit,
          onValueChange = { if (it.length <= 120) translit = it },
          label = { Text("النطق التقريبي (اختياري)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = note,
          onValueChange = { if (it.length <= 240) note = it },
          label = { Text("مثال أو ملاحظة (اختياري)") },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(arabicText, meaning, translit, note) },
        enabled = arabicText.isNotBlank() && meaning.isNotBlank(),
        modifier = Modifier.testTag("flashcard_save_button"),
      ) {
        Text(text = "حفظ")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(text = "إلغاء")
      }
    },
  )
}
