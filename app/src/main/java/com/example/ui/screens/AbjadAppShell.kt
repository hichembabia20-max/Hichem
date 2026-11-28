package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.audio.ArabicTtsHelper
import com.example.data.model.UiState
import com.example.data.model.UserProgress
import com.example.ui.auth.signOut
import com.example.ui.viewmodel.LearningViewModel
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_ALPHABET = "alphabet"
const val ROUTE_VOCAB = "vocab"
const val ROUTE_QUIZ = "quiz"
const val ROUTE_FLASHCARDS = "flashcards"

private data class NavDestinationItem(
  val route: String,
  val labelAr: String,
  val icon: ImageVector,
  val testTag: String,
)

private val navDestinations = listOf(
  NavDestinationItem(ROUTE_HOME, "الرئيسية", Icons.Rounded.Home, "nav_home"),
  NavDestinationItem(ROUTE_ALPHABET, "الحروف", Icons.Rounded.Spellcheck, "nav_alphabet"),
  NavDestinationItem(ROUTE_VOCAB, "المفردات", Icons.AutoMirrored.Rounded.MenuBook, "nav_vocab"),
  NavDestinationItem(ROUTE_QUIZ, "الاختبارات", Icons.Rounded.Quiz, "nav_quiz"),
  NavDestinationItem(ROUTE_FLASHCARDS, "بطاقاتي", Icons.Rounded.Style, "nav_flashcards"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbjadAppShell(
  viewModel: LearningViewModel,
  ttsHelper: ArabicTtsHelper,
  userEmail: String?,
  onSignedOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val progressState by viewModel.progressState.collectAsStateWithLifecycle()
  val flashcardsState by viewModel.flashcardsState.collectAsStateWithLifecycle()
  val quizResultsState by viewModel.quizResultsState.collectAsStateWithLifecycle()
  val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
  val arabicVoiceReady by ttsHelper.isArabicVoiceAvailable.collectAsStateWithLifecycle()

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

  val snackbarHostState = remember { SnackbarHostState() }
  var showProfileDialog by remember { mutableStateOf(false) }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  val speakWithFeedback: (String) -> Unit = { text ->
    val spoke = ttsHelper.speak(text)
    if (!spoke) {
      scope.launch {
        snackbarHostState.showSnackbar("النطق الصوتي غير متاح حالياً على هذا الجهاز؛ راجع النطق التقريبي المكتوب.")
      }
    }
  }

  val navigateToRoute: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  val currentTitle = navDestinations.firstOrNull { it.route == currentRoute }?.labelAr ?: "أبجد"

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      topBar = {
        CenterAlignedTopAppBar(
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = if (currentRoute == ROUTE_HOME) "أبجد لتعلّم العربية" else currentTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              if (arabicVoiceReady) {
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                  Text(
                    text = "صوت",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  )
                }
              }
            }
          },
          actions = {
            IconButton(
              onClick = { showProfileDialog = true },
              modifier = Modifier
                .size(48.dp)
                .testTag("profile_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.AccountCircle,
                contentDescription = "الملف الشخصي والحساب",
              )
            }
          },
          colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
          ),
          windowInsets = WindowInsets.statusBars,
        )
      },
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            windowInsets = WindowInsets.navigationBars,
          ) {
            navDestinations.forEach { dest ->
              NavigationBarItem(
                selected = currentRoute == dest.route,
                onClick = { navigateToRoute(dest.route) },
                icon = { Icon(imageVector = dest.icon, contentDescription = dest.labelAr) },
                label = {
                  Text(
                    text = dest.labelAr,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                  )
                },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useNavRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            Spacer(modifier = Modifier.height(12.dp))
            navDestinations.forEach { dest ->
              NavigationRailItem(
                selected = currentRoute == dest.route,
                onClick = { navigateToRoute(dest.route) },
                icon = { Icon(imageVector = dest.icon, contentDescription = dest.labelAr) },
                label = { Text(text = dest.labelAr) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }

        val progress = (progressState as? UiState.Success)?.data ?: UserProgress()
        val flashcards = (flashcardsState as? UiState.Success)?.data.orEmpty()
        val savedArabicSet = remember(flashcards) { flashcards.map { it.arabicText }.toSet() }

        NavHost(
          navController = navController,
          startDestination = ROUTE_HOME,
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        ) {
          composable(ROUTE_HOME) {
            HomeLearnScreen(
              progressState = progressState,
              flashcardsState = flashcardsState,
              quizResultsState = quizResultsState,
              onNavigateToAlphabet = { navigateToRoute(ROUTE_ALPHABET) },
              onNavigateToVocabulary = { navigateToRoute(ROUTE_VOCAB) },
              onNavigateToQuiz = { mode ->
                if (mode != null) viewModel.startQuiz(mode)
                navigateToRoute(ROUTE_QUIZ)
              },
              onNavigateToFlashcards = { navigateToRoute(ROUTE_FLASHCARDS) },
            )
          }

          composable(ROUTE_ALPHABET) {
            AlphabetScreen(
              masteredLetterIds = progress.masteredLetters,
              onSpeakArabic = speakWithFeedback,
              onToggleMastered = { letterId -> viewModel.toggleMasteredLetter(letterId) },
            )
          }

          composable(ROUTE_VOCAB) {
            VocabularyScreen(
              learnedWordIds = progress.learnedWords,
              savedArabicTexts = savedArabicSet,
              onSpeakArabic = speakWithFeedback,
              onToggleLearned = { wordId -> viewModel.toggleLearnedWord(wordId) },
              onSaveFlashcard = { word -> viewModel.saveWordAsFlashcard(word) },
            )
          }

          composable(ROUTE_QUIZ) {
            QuizScreen(
              session = quizSession,
              quizResultsState = quizResultsState,
              onStartQuiz = { mode -> viewModel.startQuiz(mode) },
              onSelectOption = { idx -> viewModel.selectQuizOption(idx) },
              onNextQuestion = { viewModel.advanceQuiz() },
              onExitQuiz = { viewModel.exitQuiz() },
              onSpeakArabic = speakWithFeedback,
            )
          }

          composable(ROUTE_FLASHCARDS) {
            FlashcardsScreen(
              flashcardsState = flashcardsState,
              onSpeakArabic = speakWithFeedback,
              onAddFlashcard = { arabic, meaning, translit, note ->
                viewModel.addCustomFlashcard(arabic, meaning, translit, note)
              },
              onUpdateFlashcard = { id, arabic, meaning, translit, note, cat ->
                viewModel.updateFlashcard(id, arabic, meaning, translit, note, cat)
              },
              onReviewFlashcard = { card, known -> viewModel.reviewFlashcard(card, known) },
              onDeleteFlashcard = { id -> viewModel.deleteFlashcard(id) },
            )
          }
        }
      }
    }
  }

  if (showProfileDialog) {
    val progress = (progressState as? UiState.Success)?.data ?: UserProgress()
    AlertDialog(
      onDismissRequest = { showProfileDialog = false },
      title = {
        Text(
          text = "حساب المتعلّم",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = progress.displayName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          if (!userEmail.isNullOrBlank()) {
            Text(
              text = userEmail,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text("المستوى: ${progress.learnerLevelTitle()}", style = MaterialTheme.typography.bodyMedium)
              Text("نقاط الخبرة: ${progress.xp} XP", style = MaterialTheme.typography.bodyMedium)
              Text("السلسلة اليومية: ${progress.streakDays} يوم", style = MaterialTheme.typography.bodyMedium)
              Text("الحروف المتقنة: ${progress.masteredLetters.size} / 28", style = MaterialTheme.typography.bodyMedium)
              Text("الكلمات المكتسبة: ${progress.learnedWords.size} / 40", style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showProfileDialog = false
            signOut(
              credentialManager = credentialManager,
              scope = scope,
              onSignOutComplete = onSignedOut,
            )
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
          modifier = Modifier.testTag("sign_out_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Logout,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = "تسجيل الخروج")
        }
      },
      dismissButton = {
        TextButton(onClick = { showProfileDialog = false }) {
          Text(text = "إغلاق")
        }
      },
    )
  }
}
