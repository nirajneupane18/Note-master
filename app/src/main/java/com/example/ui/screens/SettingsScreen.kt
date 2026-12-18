package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.i18n.UiStrings
import com.example.data.model.AppLanguage
import com.example.data.model.ExportFormat
import com.example.data.model.NoteEntity
import com.example.data.model.PaperStyle
import com.example.data.model.UserPreferences
import com.example.ui.components.NepalFlagCanvas
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmeraldStudy
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.IndigoSurface
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeuralCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateSilver
import com.example.ui.theme.StarWhite

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    strings: UiStrings,
    notes: List<NoteEntity>,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectPaperStyle: (PaperStyle) -> Unit,
    onSetTtsSpeed: (Float) -> Unit,
    onToggleLofi: (Boolean) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onExportAllBook: (ExportFormat) -> Unit,
    onReplayIntro: () -> Unit,
    modifier: Modifier = Modifier
) {
    var apiKeyDraft by remember(prefs.geminiApiKey) { mutableStateOf(prefs.geminiApiKey) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Creator Card with Nepal Flag
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(IndigoElevated)
                        .border(1.5.dp, RoyalGold, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    NepalFlagCanvas(modifier = Modifier.size(width = 40.dp, height = 48.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "NOTE MASTER • BOSS: ${prefs.bossName.ifBlank { "Student" }}",
                            color = NeuralCyan,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = strings.creatorCredit,
                            color = RoyalGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "100% Offline-First AI Study Studio",
                            color = SlateSilver,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Language & Paper Default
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
                    Text("Language (Live Switcher)", style = MaterialTheme.typography.titleMedium, color = StarWhite)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AppLanguage.entries.forEach { lang ->
                            val active = lang == prefs.language
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) RoyalGold else IndigoElevated)
                                    .clickable { onSelectLanguage(lang) }
                            ) {
                                Text(
                                    lang.nativeLabel,
                                    color = if (active) ObsidianVoid else StarWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text("Default Note Paper", style = MaterialTheme.typography.titleMedium, color = StarWhite)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            PaperStyle.WHITE_PRINT to strings.whitePaper,
                            PaperStyle.RULED_LINED to strings.ruledPaper
                        ).forEach { (style, label) ->
                            val active = style == prefs.defaultPaperStyle
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) NeuralCyan else IndigoElevated)
                                    .clickable { onSelectPaperStyle(style) }
                            ) {
                                Text(
                                    label,
                                    color = if (active) ObsidianVoid else StarWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Voice Speed & Lo-Fi Music
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(IndigoSurface)
                        .border(1.dp, IndigoBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Read-Aloud Voice Speed: ${"%.2f".format(prefs.ttsSpeed)}x",
                        color = StarWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = prefs.ttsSpeed,
                        onValueChange = onSetTtsSpeed,
                        valueRange = 0.75f..1.75f,
                        colors = SliderDefaults.colors(thumbColor = RoyalGold, activeTrackColor = RoyalGold)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.lofiMusic, color = StarWhite, fontWeight = FontWeight.SemiBold)
                        Switch(checked = prefs.lofiMusicEnabled, onCheckedChange = onToggleLofi)
                    }
                }
            }

            // Export All Notes as One Merged Book
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(IndigoSurface)
                        .border(1.dp, IndigoBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${strings.exportAllBook} (${notes.size} notes)",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldStudy
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(ExportFormat.PDF, ExportFormat.MD, ExportFormat.HTML, ExportFormat.TXT).forEach { fmt ->
                            OutlinedButton(
                                onClick = { onExportAllBook(fmt) },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, tint = NeuralCyan, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(fmt.ext.uppercase(), color = StarWhite, fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }

            // Optional Online Gemini Plug-in
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(IndigoSurface)
                        .border(1.dp, IndigoBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Optional Online AI Plug-in (Gemini API Key)",
                        style = MaterialTheme.typography.titleMedium,
                        color = AmberGlow
                    )
                    Text(
                        text = "All core OCR, summarization, quizzes, flashcards & assistant features run 100% offline. Add an optional key only if you want deep online reasoning.",
                        color = MutedBlueGrey,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = { apiKeyDraft = it },
                        placeholder = { Text("Optional API Key...", color = MutedBlueGrey) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = IndigoBorder,
                            focusedTextColor = StarWhite,
                            unfocusedTextColor = StarWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveApiKey(apiKeyDraft) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianVoid),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Save Plug-in Setting", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Replay Marvel-Style Intro
            item {
                Button(
                    onClick = onReplayIntro,
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoElevated, contentColor = RoyalGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .border(1.dp, RoyalGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .testTag("replay_intro_btn")
                ) {
                    Icon(Icons.Filled.MovieFilter, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.replayIntro, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
