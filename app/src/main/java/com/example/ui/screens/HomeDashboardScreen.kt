package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.i18n.UiStrings
import com.example.data.model.AppLanguage
import com.example.data.model.NoteEntity
import com.example.data.model.StudyTaskEntity
import com.example.data.model.UserPreferences
import com.example.data.personas.Personas
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmeraldStudy
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.IndigoSurface
import com.example.ui.theme.LavenderFact
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeuralCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateSilver
import com.example.ui.theme.StarWhite

@Composable
fun HomeDashboardScreen(
    prefs: UserPreferences,
    strings: UiStrings,
    notes: List<NoteEntity>,
    tasks: List<StudyTaskEntity>,
    flashcardCount: Int,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleLofi: (Boolean) -> Unit,
    onAddTask: (String) -> Unit,
    onToggleTask: (StudyTaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onOpenScanner: () -> Unit,
    onOpenBatchSummarizer: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenAssistant: () -> Unit,
    modifier: Modifier = Modifier
) {
    var newTaskText by remember { mutableStateOf("") }
    val persona = Personas.get(prefs.persona)
    val greeting = remember(prefs.persona, prefs.bossName, prefs.language) {
        Personas.proactiveGreeting(prefs.persona, prefs.bossName, prefs.language)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Studio Header + Language & Lo-Fi Controls
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "NOTE MASTER",
                            style = MaterialTheme.typography.headlineMedium,
                            color = RoyalGold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = if (prefs.bossName.isNotBlank()) "Boss: ${prefs.bossName}" else "Offline AI Study Studio",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeuralCyan
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Lo-Fi toggle pill (min 48dp height)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(if (prefs.lofiMusicEnabled) EmeraldStudy.copy(alpha = 0.22f) else IndigoSurface)
                                .border(
                                    1.dp,
                                    if (prefs.lofiMusicEnabled) EmeraldStudy else IndigoBorder,
                                    RoundedCornerShape(24.dp)
                                )
                                .clickable { onToggleLofi(!prefs.lofiMusicEnabled) }
                                .padding(horizontal = 12.dp)
                                .testTag("lofi_toggle_home")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.MusicNote,
                                    contentDescription = strings.lofiMusic,
                                    tint = if (prefs.lofiMusicEnabled) EmeraldStudy else SlateSilver,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Lo-Fi",
                                    fontSize = 12.sp,
                                    color = if (prefs.lofiMusicEnabled) EmeraldStudy else SlateSilver,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Live 3-Language Switcher Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val active = lang == prefs.language
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) RoyalGold else IndigoSurface)
                                .border(1.dp, if (active) RoyalGold else IndigoBorder, RoundedCornerShape(14.dp))
                                .clickable { onSelectLanguage(lang) }
                                .testTag("lang_chip_${lang.code}")
                        ) {
                            Text(
                                text = lang.nativeLabel,
                                color = if (active) ObsidianVoid else StarWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }
            }

            // Studio Hero Banner + Proactive AI Greeting Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = IndigoSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, IndigoBorder, RoundedCornerShape(22.dp))
                        .clickable { onOpenAssistant() }
                        .testTag("assistant_hero_card")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_studio_banner_1797610898627),
                            contentDescription = "Note Master Study Sanctuary",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(164.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(164.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0x33070A1A), Color(0xEE0B0F29))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .align(Alignment.BottomStart)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = RoyalGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${persona.name} • Personal AI Companion",
                                    color = AmberGlow,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = greeting,
                                color = StarWhite,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Stats Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(label = "Notes", value = "${notes.size}", accent = RoyalGold, modifier = Modifier.weight(1f))
                    StatTile(label = "Flashcards", value = "$flashcardCount", accent = NeuralCyan, modifier = Modifier.weight(1f))
                    StatTile(label = "Tasks", value = "${tasks.count { !it.isCompleted }}", accent = EmeraldStudy, modifier = Modifier.weight(1f))
                }
            }

            // 2x2 Quick Studio Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickActionCard(
                            title = "Batch Scan",
                            subtitle = "1–100+ Pages & PDFs",
                            icon = Icons.Filled.DocumentScanner,
                            accent = NeuralCyan,
                            onClick = onOpenScanner,
                            modifier = Modifier.weight(1f).testTag("quick_batch_scan")
                        )
                        QuickActionCard(
                            title = "Batch AI (1–50)",
                            subtitle = "Master Study Sheet",
                            icon = Icons.Filled.Summarize,
                            accent = RoyalGold,
                            onClick = onOpenBatchSummarizer,
                            modifier = Modifier.weight(1f).testTag("quick_batch_summary")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickActionCard(
                            title = "4-Option Quiz",
                            subtitle = "Streaks & Explanations",
                            icon = Icons.Filled.Quiz,
                            accent = EmeraldStudy,
                            onClick = onOpenQuiz,
                            modifier = Modifier.weight(1f).testTag("quick_quiz")
                        )
                        QuickActionCard(
                            title = "3D Flashcards",
                            subtitle = "Spaced Repetition",
                            icon = Icons.Filled.Style,
                            accent = LavenderFact,
                            onClick = onOpenFlashcards,
                            modifier = Modifier.weight(1f).testTag("quick_flashcards")
                        )
                    }
                }
            }

            // Pomodoro Mindful Focus Tip + Tasks Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(IndigoElevated)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.pomodoroBreak,
                            color = AmberGlow,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = strings.tasksTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = StarWhite
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newTaskText,
                            onValueChange = { newTaskText = it },
                            placeholder = { Text(strings.addTaskHint, fontSize = 13.sp, color = MutedBlueGrey) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalGold,
                                unfocusedBorderColor = IndigoBorder,
                                focusedTextColor = StarWhite,
                                unfocusedTextColor = StarWhite
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("new_task_input")
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(RoyalGold)
                                .clickable {
                                    if (newTaskText.isNotBlank()) {
                                        onAddTask(newTaskText)
                                        newTaskText = ""
                                    }
                                }
                                .testTag("add_task_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Add Task", tint = ObsidianVoid)
                        }
                    }
                }
            }

            items(tasks, key = { it.id }) { task ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(IndigoSurface)
                        .border(1.dp, IndigoBorder, RoundedCornerShape(14.dp))
                        .clickable { onToggleTask(task) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    IconButton(onClick = { onToggleTask(task) }) {
                        Icon(
                            imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = "Toggle task",
                            tint = if (task.isCompleted) EmeraldStudy else SlateSilver
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            color = if (task.isCompleted) MutedBlueGrey else StarWhite,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (task.timeHint.isNotBlank()) {
                            Text(text = task.timeHint, color = NeuralCyan, fontSize = 11.5.sp)
                        }
                    }
                    IconButton(onClick = { onDeleteTask(task.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete task", tint = MutedBlueGrey)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(IndigoSurface)
            .border(1.dp, IndigoBorder, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp)
    ) {
        Text(text = value, color = accent, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text(text = label, color = SlateSilver, fontSize = 12.sp)
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(IndigoSurface)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f))
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = title, color = StarWhite, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
        Text(text = subtitle, color = MutedBlueGrey, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
