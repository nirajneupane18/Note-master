package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.i18n.UiStrings
import com.example.data.model.AppLanguage
import com.example.data.model.AvatarMood
import com.example.data.model.ChatMessage
import com.example.data.model.PersonaId
import com.example.data.model.UserPreferences
import com.example.data.personas.Personas
import com.example.ui.components.AiAvatarEyesAndWave
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmeraldStudy
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.IndigoSurface
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeuralCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SlateSilver
import com.example.ui.theme.StarWhite

@Composable
fun AssistantScreen(
    prefs: UserPreferences,
    strings: UiStrings,
    messages: List<ChatMessage>,
    avatarMood: AvatarMood,
    isSpeaking: Boolean,
    isListeningMic: Boolean,
    voiceEnergy: Float,
    onSelectPersona: (PersonaId) -> Unit,
    onToggleLofi: (Boolean) -> Unit,
    onSendMessage: (String) -> Unit,
    onSetListeningMic: (Boolean) -> Unit,
    onReadAloud: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        onSetListeningMic(false)
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            onSendMessage(spoken)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSetListeningMic(true)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, prefs.language.localeTag)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to ${Personas.get(prefs.persona).name}...")
            }
            runCatching { speechLauncher.launch(intent) }.onFailure { onSetListeningMic(false) }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val commandChips = remember(prefs.language) {
        when (prefs.language) {
            AppLanguage.EN -> listOf(
                "Who created you?",
                "Summarize 10 notes",
                "Make a Physics quiz",
                "Open flashcards",
                "Read my latest note aloud",
                "Add a task: Revise Calculus 7 PM"
            )
            AppLanguage.HI -> listOf(
                "आपको किसने बनाया?",
                "सारांश बनाएं",
                "क्विज़ शुरू करें",
                "फ्लैशकार्ड खोलें",
                "नोट पढ़कर सुनाएं"
            )
            AppLanguage.NE -> listOf(
                "तिमीलाई कसले बनायो?",
                "सारांश बनाऊ",
                "क्विज बनाऊ",
                "फ्ल्यासकार्ड खोल",
                "नोट पढेर सुनाऊ"
            )
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Animated Blinking AI Eyes + Real-time Voice Waveform Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(IndigoSurface)
                    .border(1.dp, NeuralCyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AiAvatarEyesAndWave(
                    mood = avatarMood,
                    isSpeaking = isSpeaking,
                    isListening = isListeningMic,
                    voiceEnergy = voiceEnergy
                )

                Spacer(modifier = Modifier.height(6.dp))

                // 3 Selectable Female Personas + Lo-Fi toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Personas.all.forEach { p ->
                        val active = p.id == prefs.persona
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) RoyalGold else IndigoElevated)
                                .border(1.dp, if (active) RoyalGold else IndigoBorder, RoundedCornerShape(12.dp))
                                .clickable { onSelectPersona(p.id) }
                                .testTag("persona_${p.id.id}")
                        ) {
                            Text(
                                text = p.name,
                                color = if (active) ObsidianVoid else StarWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (prefs.lofiMusicEnabled) EmeraldStudy.copy(alpha = 0.25f) else IndigoElevated)
                            .border(1.dp, if (prefs.lofiMusicEnabled) EmeraldStudy else IndigoBorder, RoundedCornerShape(12.dp))
                            .clickable { onToggleLofi(!prefs.lofiMusicEnabled) }
                            .testTag("assistant_lofi_btn")
                    ) {
                        Icon(
                            Icons.Filled.MusicNote,
                            contentDescription = strings.lofiMusic,
                            tint = if (prefs.lofiMusicEnabled) EmeraldStudy else SlateSilver
                        )
                    }
                }
            }

            // Quick Command Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                commandChips.forEachIndexed { idx, chip ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(IndigoElevated)
                            .border(1.dp, IndigoBorder, RoundedCornerShape(24.dp))
                            .clickable { onSendMessage(chip) }
                            .padding(horizontal = 14.dp)
                            .testTag("assistant_chip_$idx")
                    ) {
                        Text(chip, color = AmberGlow, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Chat Messages Stream
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.senderIsUser) Arrangement.End else Arrangement.Start
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 320.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 18.dp,
                                        topEnd = 18.dp,
                                        bottomStart = if (msg.senderIsUser) 18.dp else 4.dp,
                                        bottomEnd = if (msg.senderIsUser) 4.dp else 18.dp
                                    )
                                )
                                .background(if (msg.senderIsUser) RoyalGold else IndigoElevated)
                                .border(
                                    1.dp,
                                    if (msg.senderIsUser) RoyalGold else NeuralCyan.copy(alpha = 0.35f),
                                    RoundedCornerShape(18.dp)
                                )
                                .padding(12.dp)
                        ) {
                            if (!msg.senderIsUser) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = msg.personaName,
                                        color = NeuralCyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    IconButton(
                                        onClick = {
                                            if (isSpeaking) onStopSpeaking() else onReadAloud(msg.text)
                                        }
                                    ) {
                                        Icon(
                                            if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                            contentDescription = "Speak reply",
                                            tint = AmberGlow,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = msg.text,
                                color = if (msg.senderIsUser) ObsidianVoid else StarWhite,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }

            // Input Bar with Mic + Send
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (isListeningMic) RoseAlert else IndigoElevated)
                        .border(1.dp, NeuralCyan, CircleShape)
                        .clickable {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                onSetListeningMic(true)
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, prefs.language.localeTag)
                                }
                                runCatching { speechLauncher.launch(intent) }.onFailure { onSetListeningMic(false) }
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                        .testTag("assistant_mic_btn")
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = "Voice Input", tint = StarWhite)
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text(strings.askAssistantHint, color = MutedBlueGrey, fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeuralCyan,
                        unfocusedBorderColor = IndigoBorder,
                        focusedTextColor = StarWhite,
                        unfocusedTextColor = StarWhite
                    ),
                    modifier = Modifier.weight(1f).testTag("assistant_chat_input")
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(RoyalGold)
                        .clickable {
                            if (inputText.isNotBlank()) {
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        }
                        .testTag("assistant_send_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = ObsidianVoid)
                }
            }
        }
    }
}
