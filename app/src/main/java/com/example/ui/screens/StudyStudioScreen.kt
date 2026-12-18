package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.i18n.UiStrings
import com.example.data.knowledge.KnowledgeBase
import com.example.data.model.BatchSummaryResult
import com.example.data.model.ConfidenceRating
import com.example.data.model.FlashcardEntity
import com.example.data.model.KnowledgeEntry
import com.example.data.model.NoteEntity
import com.example.data.model.PaperStyle
import com.example.data.model.QuizScoreEntity
import com.example.data.model.SummaryLength
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmeraldStudy
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.IndigoNight
import com.example.ui.theme.IndigoSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LavenderFact
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeuralCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateSilver
import com.example.ui.theme.StarWhite
import com.example.ui.viewmodel.QuizSessionState
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun StudyStudioScreen(
    strings: UiStrings,
    activeTab: Int,
    onTabChange: (Int) -> Unit,
    notes: List<NoteEntity>,
    selectedNoteIds: Set<Long>,
    summaryLength: SummaryLength,
    batchSummary: BatchSummaryResult?,
    quizState: QuizSessionState,
    quizScores: List<QuizScoreEntity>,
    flashcards: List<FlashcardEntity>,
    knowledgeEntries: List<KnowledgeEntry>,
    isSpeaking: Boolean,
    onSetSummaryLength: (SummaryLength) -> Unit,
    onRunBatchSummary: () -> Unit,
    onStartQuiz: (timerEnabled: Boolean) -> Unit,
    onAnswerQuiz: (Int) -> Unit,
    onNextQuizQuestion: () -> Unit,
    onTickQuizTimer: () -> Unit,
    onGenerateFlashcards: () -> Unit,
    onRateFlashcard: (FlashcardEntity, ConfidenceRating) -> Unit,
    onImportKnowledgePack: (android.net.Uri) -> Unit,
    onSaveKnowledgeAsNote: (String, String, String, PaperStyle) -> Unit,
    onReadAloud: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(strings.tabSummarizer, strings.tabQuiz, strings.tabFlashcards, strings.tabKnowledge)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            TabRow(
                selectedTabIndex = activeTab.coerceIn(0, 3),
                containerColor = IndigoNight,
                contentColor = RoyalGold,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab.coerceIn(0, 3)]),
                        color = RoyalGold
                    )
                }
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = activeTab == idx,
                        onClick = { onTabChange(idx) },
                        text = {
                            Text(
                                text = title,
                                fontSize = 12.5.sp,
                                fontWeight = if (activeTab == idx) FontWeight.Bold else FontWeight.Medium,
                                color = if (activeTab == idx) RoyalGold else SlateSilver
                            )
                        },
                        modifier = Modifier.testTag("studio_tab_$idx")
                    )
                }
            }

            when (activeTab) {
                0 -> BatchSummarizerTab(
                    strings = strings,
                    notesCount = notes.size,
                    selectedCount = selectedNoteIds.size,
                    summaryLength = summaryLength,
                    batchSummary = batchSummary,
                    isSpeaking = isSpeaking,
                    onSetSummaryLength = onSetSummaryLength,
                    onRunBatchSummary = onRunBatchSummary,
                    onReadAloud = onReadAloud,
                    onStopSpeaking = onStopSpeaking
                )
                1 -> McqQuizTab(
                    quizState = quizState,
                    quizScores = quizScores,
                    isSpeaking = isSpeaking,
                    onStartQuiz = onStartQuiz,
                    onAnswer = onAnswerQuiz,
                    onNext = onNextQuizQuestion,
                    onTickTimer = onTickQuizTimer,
                    onReadAloud = onReadAloud,
                    onStopSpeaking = onStopSpeaking
                )
                2 -> FlashcardsTab(
                    flashcards = flashcards,
                    onGenerate = onGenerateFlashcards,
                    onRate = onRateFlashcard,
                    onReadAloud = onReadAloud
                )
                else -> KnowledgeBaseTab(
                    entries = knowledgeEntries,
                    onImportJsonPack = onImportKnowledgePack,
                    onSaveAsNote = { entry ->
                        val body = buildString {
                            appendLine(entry.content)
                            if (entry.formulas.isNotEmpty()) {
                                appendLine("\nKey Formulas:")
                                entry.formulas.forEach { appendLine(it) }
                            }
                        }
                        onSaveKnowledgeAsNote(entry.title, entry.subject, body, PaperStyle.WHITE_PRINT)
                    },
                    onReadAloud = onReadAloud
                )
            }
        }
    }
}

@Composable
private fun BatchSummarizerTab(
    strings: UiStrings,
    notesCount: Int,
    selectedCount: Int,
    summaryLength: SummaryLength,
    batchSummary: BatchSummaryResult?,
    isSpeaking: Boolean,
    onSetSummaryLength: (SummaryLength) -> Unit,
    onRunBatchSummary: () -> Unit,
    onReadAloud: (String) -> Unit,
    onStopSpeaking: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(IndigoSurface)
                    .border(1.dp, RoyalGold.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Batch AI Summarizer (1–50 Notes)",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalGold
                )
                Text(
                    text = if (selectedCount > 0) "$selectedCount notes selected in Library" else "Will summarize up to ${minOf(50, notesCount)} notes automatically",
                    color = SlateSilver,
                    fontSize = 13.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SummaryLength.entries.forEach { len ->
                        val active = len == summaryLength
                        val label = when (len) {
                            SummaryLength.SHORT -> strings.shortSummary
                            SummaryLength.MEDIUM -> strings.mediumSummary
                            SummaryLength.DETAILED -> strings.detailedSummary
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) NeuralCyan else IndigoElevated)
                                .clickable { onSetSummaryLength(len) }
                                .testTag("summary_len_${len.name.lowercase()}")
                        ) {
                            Text(
                                text = label,
                                color = if (active) ObsidianVoid else StarWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
                Button(
                    onClick = onRunBatchSummary,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianVoid),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("run_batch_summary_btn")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Master Study Sheet", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (batchSummary != null && batchSummary.totalNotesProcessed > 0) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(IndigoElevated)
                        .border(1.dp, NeuralCyan.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Compressed ${batchSummary.totalWordsReducedFrom} -> ${batchSummary.totalWordsReducedTo} words",
                            color = EmeraldStudy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                        IconButton(
                            onClick = {
                                if (isSpeaking) onStopSpeaking() else onReadAloud(batchSummary.masterSheet)
                            }
                        ) {
                            Icon(
                                if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                contentDescription = "Read Master Sheet",
                                tint = RoyalGold
                            )
                        }
                    }
                    Text(
                        text = batchSummary.masterSheet,
                        color = StarWhite,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp
                    )
                }
            }

            items(batchSummary.individualSummaries) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(IndigoSurface)
                        .border(1.dp, IndigoBorder, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "[${item.subject}] ${item.title}",
                        color = RoyalGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(text = item.summary, color = StarWhite, fontSize = 13.sp, lineHeight = 19.sp)
                    if (item.keyTerms.isNotEmpty()) {
                        Text(
                            text = "Keywords: ${item.keyTerms.joinToString(" • ")}",
                            color = NeuralCyan,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun McqQuizTab(
    quizState: QuizSessionState,
    quizScores: List<QuizScoreEntity>,
    isSpeaking: Boolean,
    onStartQuiz: (Boolean) -> Unit,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onTickTimer: () -> Unit,
    onReadAloud: (String) -> Unit,
    onStopSpeaking: () -> Unit
) {
    var timerToggle by remember { mutableStateOf(false) }

    LaunchedEffect(quizState.currentIndex, quizState.timerEnabled, quizState.selectedOptionIndex, quizState.isFinished) {
        while (quizState.timerEnabled && !quizState.isFinished && quizState.selectedOptionIndex == null && quizState.questions.isNotEmpty()) {
            delay(1000L)
            onTickTimer()
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (quizState.questions.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(IndigoSurface)
                        .border(1.dp, EmeraldStudy.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "4-Option MCQ Quiz Generator",
                        style = MaterialTheme.typography.titleLarge,
                        color = EmeraldStudy
                    )
                    Text(
                        text = "Generates A / B / C / D questions with source explanations, points & streak tracking from your selected or all notes.",
                        color = SlateSilver,
                        fontSize = 13.5.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Timer, contentDescription = null, tint = RoyalGold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("25s Question Timer", color = StarWhite)
                        }
                        Switch(checked = timerToggle, onCheckedChange = { timerToggle = it })
                    }
                    Button(
                        onClick = { onStartQuiz(timerToggle) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldStudy, contentColor = ObsidianVoid),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_quiz_btn")
                    ) {
                        Text("Start Interactive MCQ Quiz", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else if (quizState.isFinished) {
            item {
                val pct = if (quizState.questions.isNotEmpty()) {
                    (quizState.score * 100) / quizState.questions.size
                } else 0
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(IndigoElevated)
                        .border(1.5.dp, RoyalGold, RoundedCornerShape(20.dp))
                ) {
                    if (pct >= 60) {
                        ConfettiBurstCanvas(modifier = Modifier.matchParentSize())
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (pct >= 80) "GENIUS MILESTONE!" else "Quiz Complete!",
                            color = RoyalGold,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${quizState.score} / ${quizState.questions.size} Correct ($pct%)",
                            color = StarWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Points: ${quizState.points} • Best Streak: ${quizState.bestStreak}🔥",
                            color = NeuralCyan,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { onStartQuiz(timerToggle) },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianVoid),
                            modifier = Modifier.height(48.dp).testTag("retry_quiz_btn")
                        ) {
                            Text("Play New Quiz", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            val q = quizState.questions[quizState.currentIndex]
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(IndigoSurface)
                        .border(1.dp, IndigoBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Q${quizState.currentIndex + 1}/${quizState.questions.size} • Streak ${quizState.streak}🔥",
                            color = NeuralCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (quizState.timerEnabled) {
                                Text(
                                    text = "${quizState.secondsLeft}s",
                                    color = if (quizState.secondsLeft <= 6) RoseAlert else RoyalGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            }
                            IconButton(
                                onClick = { if (isSpeaking) onStopSpeaking() else onReadAloud(q.question) }
                            ) {
                                Icon(
                                    if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                    contentDescription = "Read question",
                                    tint = RoyalGold
                                )
                            }
                        }
                    }

                    Text(
                        text = q.question,
                        color = StarWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 23.sp
                    )

                    val letters = listOf("A", "B", "C", "D")
                    q.options.forEachIndexed { idx, opt ->
                        val answered = quizState.selectedOptionIndex != null
                        val isSelected = quizState.selectedOptionIndex == idx
                        val isRight = q.correctIndex == idx
                        val bg = when {
                            !answered -> IndigoElevated
                            isRight -> EmeraldStudy.copy(alpha = 0.28f)
                            isSelected -> RoseAlert.copy(alpha = 0.28f)
                            else -> IndigoElevated.copy(alpha = 0.5f)
                        }
                        val borderCol = when {
                            !answered -> IndigoBorder
                            isRight -> EmeraldStudy
                            isSelected -> RoseAlert
                            else -> IndigoBorder
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(bg)
                                .border(1.5.dp, borderCol, RoundedCornerShape(14.dp))
                                .clickable(enabled = !answered) { onAnswer(idx) }
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                                .testTag("quiz_option_$idx")
                        ) {
                            Text(
                                text = "${letters.getOrElse(idx) { "?" }}.",
                                color = RoyalGold,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.width(26.dp)
                            )
                            Text(text = opt, color = StarWhite, fontSize = 14.5.sp)
                        }
                    }

                    if (quizState.selectedOptionIndex != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(IndigoNight)
                                .padding(12.dp)
                        ) {
                            Text("Source Explanation:", color = AmberGlow, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(text = q.explanation, color = SlateSilver, fontSize = 13.sp)
                        }
                        Button(
                            onClick = onNext,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianVoid),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("quiz_next_btn")
                        ) {
                            Text(
                                if (quizState.currentIndex + 1 >= quizState.questions.size) "Finish Quiz" else "Next Question",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (quizScores.isNotEmpty()) {
            item {
                Text("Score History", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            items(quizScores.take(5)) { score ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(IndigoSurface)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(score.quizTitle, color = StarWhite, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text(
                        "${score.score}/${score.totalQuestions} • ${score.pointsEarned} pts",
                        color = EmeraldStudy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FlashcardsTab(
    flashcards: List<FlashcardEntity>,
    onGenerate: () -> Unit,
    onRate: (FlashcardEntity, ConfidenceRating) -> Unit,
    onReadAloud: (String) -> Unit
) {
    var cardIndex by remember(flashcards.size) { mutableIntStateOf(0) }
    var isFlipped by remember(cardIndex) { mutableStateOf(false) }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "card_flip"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "3D Flip Flashcards (${flashcards.size})",
                color = LavenderFact,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            OutlinedButton(
                onClick = onGenerate,
                modifier = Modifier.height(48.dp).testTag("generate_flashcards_btn")
            ) {
                Text("Generate from Notes", color = RoyalGold, fontSize = 12.sp)
            }
        }

        if (flashcards.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                Text("Tap 'Generate from Notes' to create 3D study cards!", color = SlateSilver)
            }
        } else {
            val safeIdx = cardIndex.coerceIn(0, flashcards.lastIndex)
            val card = flashcards[safeIdx]

            Text(
                text = "Card ${safeIdx + 1} of ${flashcards.size} • Leitner Box ${card.boxLevel}",
                color = NeuralCyan,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )

            // 3D Flip Card
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (rotation <= 90f) IndigoSurface else IndigoElevated)
                    .border(
                        2.dp,
                        if (rotation <= 90f) RoyalGold else NeuralCyan,
                        RoundedCornerShape(24.dp)
                    )
                    .clickable { isFlipped = !isFlipped }
                    .padding(24.dp)
                    .testTag("flashcard_3d_card")
            ) {
                if (rotation <= 90f) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(card.subject.uppercase(), color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = card.front,
                            color = StarWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 28.sp
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Flip, contentDescription = null, tint = MutedBlueGrey, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tap to flip", color = MutedBlueGrey, fontSize = 12.sp)
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.graphicsLayer { rotationY = 180f }
                    ) {
                        Text("ANSWER", color = NeuralCyan, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = card.back,
                            color = StarWhite,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 26.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        IconButton(onClick = { onReadAloud(card.back) }) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = "Speak answer", tint = RoyalGold)
                        }
                    }
                }
            }

            // Leitner Spaced Repetition Rating Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple(ConfidenceRating.AGAIN, "Again", RoseAlert),
                    Triple(ConfidenceRating.HARD, "Hard", RoyalGold),
                    Triple(ConfidenceRating.GOOD, "Good", NeuralCyan),
                    Triple(ConfidenceRating.EASY, "Easy", EmeraldStudy)
                ).forEach { (rating, label, color) ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(color.copy(alpha = 0.2f))
                            .border(1.dp, color, RoundedCornerShape(12.dp))
                            .clickable {
                                onRate(card, rating)
                                isFlipped = false
                                cardIndex = (safeIdx + 1) % flashcards.size
                            }
                            .testTag("flashcard_rate_${rating.name.lowercase()}")
                    ) {
                        Text(label, color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun KnowledgeBaseTab(
    entries: List<KnowledgeEntry>,
    onImportJsonPack: (android.net.Uri) -> Unit,
    onSaveAsNote: (KnowledgeEntry) -> Unit,
    onReadAloud: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("All") }

    val jsonPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportJsonPack(uri)
    }

    val subjects = remember(entries) { listOf("All") + entries.map { it.subject }.distinct() }
    val filtered = remember(entries, query, selectedSubject) {
        KnowledgeBase.search(query, entries).filter {
            selectedSubject == "All" || it.subject == selectedSubject
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NeuralCyan) },
                    placeholder = { Text("Search offline study library...", color = MutedBlueGrey, fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeuralCyan,
                        unfocusedBorderColor = IndigoBorder,
                        focusedTextColor = StarWhite,
                        unfocusedTextColor = StarWhite
                    ),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(IndigoElevated)
                        .border(1.dp, RoyalGold, RoundedCornerShape(14.dp))
                        .clickable { jsonPicker.launch(arrayOf("application/json", "text/*")) }
                        .testTag("import_json_pack_btn")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = "Import JSON Study Pack", tint = RoyalGold)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subjects.forEach { subj ->
                    val active = subj == selectedSubject
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) RoyalGold else IndigoSurface)
                            .clickable { selectedSubject = subj }
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = subj,
                            color = if (active) ObsidianVoid else StarWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        items(filtered) { entry ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(IndigoSurface)
                    .border(1.dp, IndigoBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.subject.uppercase(), color = NeuralCyan, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        Text(entry.title, color = RoyalGold, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Row {
                        IconButton(onClick = { onReadAloud("${entry.title}. ${entry.content}") }) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = "Read aloud", tint = NeuralCyan)
                        }
                        IconButton(onClick = { onSaveAsNote(entry) }) {
                            Icon(Icons.Filled.AddCircleOutline, contentDescription = "Save to Notes", tint = EmeraldStudy)
                        }
                    }
                }
                Text(entry.content, color = StarWhite, fontSize = 13.sp, lineHeight = 19.sp)
                if (entry.formulas.isNotEmpty()) {
                    Text(
                        text = entry.formulas.joinToString("  |  "),
                        fontFamily = JetBrainsMonoFamily,
                        color = AmberGlow,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(IndigoNight)
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfettiBurstCanvas(modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    val specks = remember {
        List(36) {
            Triple(
                Random.nextFloat(),
                Random.nextFloat() * 0.6f + 0.2f,
                listOf(RoyalGold, NeuralCyan, EmeraldStudy, LavenderFact, RoseAlert)[it % 5]
            )
        }
    }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(1600, easing = FastOutSlowInEasing))
    }
    Canvas(modifier = modifier) {
        specks.forEachIndexed { idx, (xFrac, speed, col) ->
            val x = size.width * xFrac + kotlin.math.sin(progress.value * 8f + idx) * 18f
            val y = size.height * progress.value * speed
            drawCircle(
                color = col.copy(alpha = (1f - progress.value).coerceIn(0f, 1f)),
                radius = 6f,
                center = Offset(x, y)
            )
        }
    }
}
