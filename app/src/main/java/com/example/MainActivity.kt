package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.i18n.AppStrings
import com.example.ui.components.MarvelIntroOverlay
import com.example.ui.components.NepalFlagCanvas
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.BatchScannerScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.NotesLibraryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudyStudioScreen
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoNight
import com.example.ui.theme.IndigoSurface
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeuralCyan
import com.example.ui.theme.NoteMasterTheme
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OutfitDisplayFamily
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateSilver
import com.example.ui.theme.StarWhite
import com.example.ui.viewmodel.NoteMasterViewModel
import kotlinx.serialization.Serializable

@Serializable data object RouteHome
@Serializable data object RouteNotes
@Serializable data object RouteScanner
@Serializable data object RouteStudio
@Serializable data object RouteAssistant
@Serializable data object RouteSettings

private data class NavTabItem(
    val route: Any,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoteMasterTheme {
                NoteMasterAppRoot()
            }
        }
    }
}

@Composable
fun NoteMasterAppRoot(
    viewModel: NoteMasterViewModel = viewModel()
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val flashcards by viewModel.flashcards.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val quizScores by viewModel.quizScores.collectAsStateWithLifecycle()
    val knowledgeEntries by viewModel.knowledgeEntries.collectAsStateWithLifecycle()
    val scanJobs by viewModel.scanJobs.collectAsStateWithLifecycle()
    val isScanRunning by viewModel.isScanRunning.collectAsStateWithLifecycle()
    val isScanPaused by viewModel.isScanPaused.collectAsStateWithLifecycle()
    val selectedIds by viewModel.selectedNoteIds.collectAsStateWithLifecycle()
    val summaryLength by viewModel.summaryLength.collectAsStateWithLifecycle()
    val batchSummary by viewModel.batchSummary.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val avatarMood by viewModel.avatarMood.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val isListeningMic by viewModel.isListeningMic.collectAsStateWithLifecycle()
    val voiceEnergy by viewModel.voiceEnergy.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val requestedRoute by viewModel.requestedRouteEvent.collectAsStateWithLifecycle()
    val requestedStudioTab by viewModel.requestedStudioTab.collectAsStateWithLifecycle()

    var showMarvelIntro by rememberSaveable { mutableStateOf(true) }
    var activeStudioTab by rememberSaveable { mutableIntStateOf(0) }

    val strings = AppStrings.forLang(prefs.language)
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        statusBanner?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusBanner()
        }
    }

    LaunchedEffect(requestedStudioTab) {
        requestedStudioTab?.let {
            activeStudioTab = it
            viewModel.consumeStudioTab()
        }
    }

    LaunchedEffect(requestedRoute) {
        val target: Any? = when (requestedRoute) {
            "notes" -> RouteNotes
            "studio" -> RouteStudio
            "scanner" -> RouteScanner
            "assistant" -> RouteAssistant
            else -> null
        }
        if (target != null) {
            navController.navigate(target) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
            viewModel.consumeRouteEvent()
        }
    }

    val navItems = listOf(
        NavTabItem(RouteHome, strings.navHome, Icons.Filled.Home, "nav_home"),
        NavTabItem(RouteNotes, strings.navNotes, Icons.Filled.Book, "nav_notes"),
        NavTabItem(RouteScanner, strings.navScanner, Icons.Filled.DocumentScanner, "nav_scanner"),
        NavTabItem(RouteStudio, strings.navStudio, Icons.Filled.School, "nav_studio"),
        NavTabItem(RouteAssistant, strings.navAssistant, Icons.Filled.AutoAwesome, "nav_assistant"),
        NavTabItem(RouteSettings, strings.navSettings, Icons.Filled.Settings, "nav_settings")
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination

    fun navigateTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(ObsidianVoid, IndigoNight, ObsidianVoid))
            )
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = IndigoNight.copy(alpha = 0.96f),
                            tonalElevation = 8.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = currentDest?.hasRoute(item.route::class) == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, fontSize = 10.sp, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianVoid,
                                        selectedTextColor = RoyalGold,
                                        indicatorColor = RoyalGold,
                                        unselectedIconColor = SlateSilver,
                                        unselectedTextColor = MutedBlueGrey
                                    ),
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = IndigoNight,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            navItems.forEach { item ->
                                val selected = currentDest?.hasRoute(item.route::class) == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, fontSize = 11.sp) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianVoid,
                                        selectedTextColor = RoyalGold,
                                        indicatorColor = RoyalGold,
                                        unselectedIconColor = SlateSilver,
                                        unselectedTextColor = MutedBlueGrey
                                    ),
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = RouteHome,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        composable<RouteHome> {
                            HomeDashboardScreen(
                                prefs = prefs,
                                strings = strings,
                                notes = notes,
                                tasks = tasks,
                                flashcardCount = flashcards.size,
                                onSelectLanguage = viewModel::setLanguage,
                                onToggleLofi = viewModel::toggleLofiMusic,
                                onAddTask = { viewModel.addTask(it) },
                                onToggleTask = viewModel::toggleTask,
                                onDeleteTask = viewModel::deleteTask,
                                onOpenScanner = { navigateTab(RouteScanner) },
                                onOpenBatchSummarizer = {
                                    activeStudioTab = 0
                                    viewModel.runBatchSummary()
                                    navigateTab(RouteStudio)
                                },
                                onOpenQuiz = {
                                    activeStudioTab = 1
                                    viewModel.startQuizFromSelectedOrAll()
                                    navigateTab(RouteStudio)
                                },
                                onOpenFlashcards = {
                                    activeStudioTab = 2
                                    navigateTab(RouteStudio)
                                },
                                onOpenAssistant = { navigateTab(RouteAssistant) }
                            )
                        }

                        composable<RouteNotes> {
                            NotesLibraryScreen(
                                strings = strings,
                                notes = notes,
                                selectedIds = selectedIds,
                                defaultPaperStyle = prefs.defaultPaperStyle,
                                isSpeaking = isSpeaking,
                                onToggleSelect = viewModel::toggleNoteSelection,
                                onSelectUpTo50 = viewModel::selectUpTo50Notes,
                                onClearSelection = viewModel::clearNoteSelection,
                                onBatchSummarize = {
                                    activeStudioTab = 0
                                    viewModel.runBatchSummary()
                                    navigateTab(RouteStudio)
                                },
                                onLaunchQuiz = {
                                    activeStudioTab = 1
                                    viewModel.startQuizFromSelectedOrAll()
                                    navigateTab(RouteStudio)
                                },
                                onGenerateFlashcards = {
                                    viewModel.generateFlashcardsFromNotes()
                                    activeStudioTab = 2
                                    navigateTab(RouteStudio)
                                },
                                onSaveNote = { id, title, subj, content, style ->
                                    viewModel.createOrUpdateNote(id, title, subj, content, style)
                                },
                                onUpdatePaperStyle = viewModel::updateNotePaperStyle,
                                onDeleteNote = viewModel::deleteNote,
                                onReadAloud = viewModel::readAloud,
                                onStopSpeaking = viewModel::stopSpeaking,
                                onShareExport = viewModel::exportNotesAndShare,
                                onSaveExportUri = viewModel::exportNotesToUri
                            )
                        }

                        composable<RouteScanner> {
                            BatchScannerScreen(
                                strings = strings,
                                jobs = scanJobs,
                                isRunning = isScanRunning,
                                isPaused = isScanPaused,
                                onEnqueueUris = viewModel::enqueueScanUris,
                                onPause = viewModel::pauseScan,
                                onResume = viewModel::resumeScan,
                                onRetryFailed = viewModel::retryFailedScans,
                                onSaveCompleted = viewModel::saveCompletedScansToNotes
                            )
                        }

                        composable<RouteStudio> {
                            StudyStudioScreen(
                                strings = strings,
                                activeTab = activeStudioTab,
                                onTabChange = { activeStudioTab = it },
                                notes = notes,
                                selectedNoteIds = selectedIds,
                                summaryLength = summaryLength,
                                batchSummary = batchSummary,
                                quizState = quizState,
                                quizScores = quizScores,
                                flashcards = flashcards,
                                knowledgeEntries = knowledgeEntries,
                                isSpeaking = isSpeaking,
                                onSetSummaryLength = viewModel::setSummaryLength,
                                onRunBatchSummary = { viewModel.runBatchSummary() },
                                onStartQuiz = { timer -> viewModel.startQuizFromSelectedOrAll(timerEnabled = timer) },
                                onAnswerQuiz = viewModel::answerQuizOption,
                                onNextQuizQuestion = viewModel::nextQuizQuestion,
                                onTickQuizTimer = viewModel::tickQuizTimer,
                                onGenerateFlashcards = viewModel::generateFlashcardsFromNotes,
                                onRateFlashcard = viewModel::rateFlashcard,
                                onImportKnowledgePack = viewModel::importKnowledgePackUri,
                                onSaveKnowledgeAsNote = { t, s, c, p ->
                                    viewModel.createOrUpdateNote(null, t, s, c, p)
                                },
                                onReadAloud = viewModel::readAloud,
                                onStopSpeaking = viewModel::stopSpeaking
                            )
                        }

                        composable<RouteAssistant> {
                            AssistantScreen(
                                prefs = prefs,
                                strings = strings,
                                messages = chatMessages,
                                avatarMood = avatarMood,
                                isSpeaking = isSpeaking,
                                isListeningMic = isListeningMic,
                                voiceEnergy = voiceEnergy,
                                onSelectPersona = viewModel::setPersona,
                                onToggleLofi = viewModel::toggleLofiMusic,
                                onSendMessage = viewModel::sendAssistantMessage,
                                onSetListeningMic = viewModel::setListeningMic,
                                onReadAloud = viewModel::readAloud,
                                onStopSpeaking = viewModel::stopSpeaking
                            )
                        }

                        composable<RouteSettings> {
                            SettingsScreen(
                                prefs = prefs,
                                strings = strings,
                                notes = notes,
                                onSelectLanguage = viewModel::setLanguage,
                                onSelectPaperStyle = viewModel::setDefaultPaperStyle,
                                onSetTtsSpeed = viewModel::setTtsSpeed,
                                onToggleLofi = viewModel::toggleLofiMusic,
                                onSaveApiKey = viewModel::saveGeminiApiKey,
                                onExportAllBook = { fmt -> viewModel.exportNotesAndShare(notes, fmt) },
                                onReplayIntro = { showMarvelIntro = true }
                            )
                        }
                    }
                }
            }
        }

        // One-Time Name Onboarding Overlay (shown once after intro if name not yet saved)
        AnimatedVisibility(
            visible = !showMarvelIntro && !prefs.hasCompletedOnboarding,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            OneTimeOnboardingOverlay(
                strings = strings,
                onConfirmName = viewModel::saveBossNameOnce
            )
        }

        // Marvel-Style Dynamic VFX Intro Overlay
        AnimatedVisibility(
            visible = showMarvelIntro,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            MarvelIntroOverlay(onFinished = { showMarvelIntro = false })
        }
    }
}

@Composable
private fun OneTimeOnboardingOverlay(
    strings: com.example.data.i18n.UiStrings,
    onConfirmName: (String) -> Unit
) {
    var nameInput by remember { mutableStateOf("") }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.94f))
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(IndigoSurface)
                .border(1.5.dp, RoyalGold, RoundedCornerShape(26.dp))
                .padding(24.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_notemaster_emblem_1797610897783),
                contentDescription = "Note Master Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .border(2.dp, NeuralCyan, CircleShape)
            )
            Text(
                text = strings.onboardingTitle,
                fontFamily = OutfitDisplayFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = RoyalGold,
                textAlign = TextAlign.Center
            )
            Text(
                text = strings.onboardingSubtitle,
                color = SlateSilver,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                placeholder = { Text(strings.onboardingHint, color = MutedBlueGrey) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalGold,
                    unfocusedBorderColor = IndigoBorder,
                    focusedTextColor = StarWhite,
                    unfocusedTextColor = StarWhite
                ),
                modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
            )
            Button(
                onClick = { if (nameInput.isNotBlank()) onConfirmName(nameInput) },
                enabled = nameInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianVoid),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("onboarding_save_btn")
            ) {
                Text(strings.onboardingConfirm, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                NepalFlagCanvas(modifier = Modifier.size(width = 20.dp, height = 24.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Crafted by Niraj Neupane • Dang, Nepal",
                    color = NeuralCyan,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
