package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.data.model.ArabicLetter
import com.example.ui.theme.AmiriFontFamily

private enum class LetterFilter(val labelAr: String) {
  ALL("الكل (٢٨)"),
  SUN("حروف شمسية"),
  MOON("حروف قمرية"),
  MASTERED("متقنة"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlphabetScreen(
  masteredLetterIds: List<String>,
  onSpeakArabic: (String) -> Unit,
  onToggleMastered: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedFilter by remember { mutableStateOf(LetterFilter.ALL) }
  var selectedLetter by remember { mutableStateOf<ArabicLetter?>(null) }

  val filteredLetters = remember(selectedFilter, masteredLetterIds) {
    when (selectedFilter) {
      LetterFilter.ALL -> ArabicCurriculum.letters
      LetterFilter.SUN -> ArabicCurriculum.letters.filter { it.sunOrMoon == "شمسية" }
      LetterFilter.MOON -> ArabicCurriculum.letters.filter { it.sunOrMoon == "قمرية" }
      LetterFilter.MASTERED -> ArabicCurriculum.letters.filter { masteredLetterIds.contains(it.id) }
    }
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isExpanded = maxWidth >= 700.dp

    if (isExpanded && selectedLetter == null && filteredLetters.isNotEmpty()) {
      selectedLetter = filteredLetters.first()
    }

    Row(modifier = Modifier.fillMaxSize()) {
      Column(
        modifier = Modifier
          .weight(if (isExpanded) 1.1f else 1f)
          .fillMaxHeight(),
      ) {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(LetterFilter.entries) { filter ->
            FilterChip(
              selected = selectedFilter == filter,
              onClick = { selectedFilter = filter },
              label = { Text(filter.labelAr) },
              modifier = Modifier.testTag("letter_filter_${filter.name.lowercase()}"),
            )
          }
        }

        if (filteredLetters.isEmpty()) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(32.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "لم تتقن أي حرف ضمن هذا التصنيف بعد. اضغط على أي حرف لتعلّمه!",
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        } else {
          LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 96.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
          ) {
            items(filteredLetters, key = { it.id }) { letter ->
              val mastered = masteredLetterIds.contains(letter.id)
              val isSelected = selectedLetter?.id == letter.id && isExpanded
              LetterGridCard(
                letter = letter,
                mastered = mastered,
                isSelected = isSelected,
                onClick = {
                  selectedLetter = letter
                  onSpeakArabic(letter.nameAr)
                },
              )
            }
          }
        }
      }

      if (isExpanded && selectedLetter != null) {
        Surface(
          tonalElevation = 2.dp,
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier
            .weight(0.95f)
            .fillMaxHeight()
            .padding(16.dp)
            .clip(MaterialTheme.shapes.large),
        ) {
          LetterDetailContent(
            letter = selectedLetter!!,
            mastered = masteredLetterIds.contains(selectedLetter!!.id),
            onSpeakArabic = onSpeakArabic,
            onToggleMastered = { onToggleMastered(selectedLetter!!.id) },
          )
        }
      }
    }

    if (!isExpanded && selectedLetter != null) {
      BackHandler { selectedLetter = null }
      val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
      ModalBottomSheet(
        onDismissRequest = { selectedLetter = null },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
      ) {
        LetterDetailContent(
          letter = selectedLetter!!,
          mastered = masteredLetterIds.contains(selectedLetter!!.id),
          onSpeakArabic = onSpeakArabic,
          onToggleMastered = { onToggleMastered(selectedLetter!!.id) },
        )
      }
    }
  }
}

@Composable
private fun LetterGridCard(
  letter: ArabicLetter,
  mastered: Boolean,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(
      containerColor = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        mastered -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.surface
      },
    ),
    border = if (isSelected || mastered) {
      BorderStroke(
        width = if (isSelected) 2.dp else 1.dp,
        color = MaterialTheme.colorScheme.primary.copy(alpha = if (isSelected) 1f else 0.4f),
      )
    } else null,
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.medium)
      .clickable(onClick = onClick)
      .testTag("letter_card_${letter.id}"),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
    ) {
      if (mastered) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = "حرف متقن",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier
            .size(16.dp)
            .align(Alignment.TopEnd),
        )
      }
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = letter.isolated,
          fontFamily = AmiriFontFamily,
          fontSize = 38.sp,
          lineHeight = 46.sp,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = letter.nameAr,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = letter.nameEn,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun LetterDetailContent(
  letter: ArabicLetter,
  mastered: Boolean,
  onSpeakArabic: (String) -> Unit,
  onToggleMastered: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Header with Big Calligraphic Letter + Audio
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(76.dp)
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.primaryContainer),
        ) {
          Text(
            text = letter.isolated,
            fontFamily = AmiriFontFamily,
            fontSize = 46.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
        Column {
          Text(
            text = "${letter.nameAr} (${letter.nameEn})",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "الصوت: /${letter.phonetic}/ • لام ${letter.sunOrMoon}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      FilledTonalIconButton(
        onClick = { onSpeakArabic(letter.nameAr) },
        modifier = Modifier
          .size(48.dp)
          .testTag("speak_letter_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
          contentDescription = "استمع لنطق الحرف",
        )
      }
    }

    // 4 Positional Forms
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "أشكال الحرف في الكلمة",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PositionalFormBox(label = "منفصل", glyph = letter.isolated, modifier = Modifier.weight(1f))
        PositionalFormBox(label = "أول", glyph = letter.initial, modifier = Modifier.weight(1f))
        PositionalFormBox(label = "وسط", glyph = letter.medial, modifier = Modifier.weight(1f))
        PositionalFormBox(label = "آخر", glyph = letter.finalForm, modifier = Modifier.weight(1f))
      }
    }

    // Harakat Strip (Fatha, Kasra, Damma)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "الحركات القصيرة (اضغط للاستماع)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        HarakaChip(
          label = "فَتْحَة",
          syllable = letter.harakatFatha,
          onClick = { onSpeakArabic(letter.harakatFatha) },
          modifier = Modifier.weight(1f),
        )
        HarakaChip(
          label = "كَسْرَة",
          syllable = letter.harakatKasra,
          onClick = { onSpeakArabic(letter.harakatKasra) },
          modifier = Modifier.weight(1f),
        )
        HarakaChip(
          label = "ضَمَّة",
          syllable = letter.harakatDamma,
          onClick = { onSpeakArabic(letter.harakatDamma) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Pronunciation Tip + Example Word
    Surface(
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "مخرج الحرف",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = letter.pronunciationTipAr,
          style = MaterialTheme.typography.bodyMedium,
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onSpeakArabic(letter.exampleWord) }
            .padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = letter.exampleWord,
              fontFamily = AmiriFontFamily,
              fontSize = 26.sp,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${letter.exampleMeaning} (${letter.exampleTranslit})",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "نطق المثال",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }

    Button(
      onClick = onToggleMastered,
      shape = MaterialTheme.shapes.medium,
      colors = if (mastered) {
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      } else {
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        )
      },
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .testTag("master_letter_button"),
    ) {
      Icon(
        imageVector = if (mastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
        contentDescription = null,
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = if (mastered) "تم إتقان الحرف ✓" else "تحديد كحرف مُتقَن (+10 XP)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
  }
}

@Composable
private fun PositionalFormBox(
  label: String,
  glyph: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    modifier = modifier,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
    ) {
      Text(
        text = glyph,
        fontFamily = AmiriFontFamily,
        fontSize = 30.sp,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun HarakaChip(
  label: String,
  syllable: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
    modifier = modifier
      .clip(MaterialTheme.shapes.medium)
      .clickable(onClick = onClick),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 10.dp),
    ) {
      Text(
        text = syllable,
        fontFamily = AmiriFontFamily,
        fontSize = 30.sp,
        color = MaterialTheme.colorScheme.onTertiaryContainer,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onTertiaryContainer,
      )
    }
  }
}
