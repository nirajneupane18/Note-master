package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.i18n.UiStrings
import com.example.data.model.ExportFormat
import com.example.data.model.NoteEntity
import com.example.data.model.PaperStyle
import com.example.ui.components.AutoHighlightLegend
import com.example.ui.components.PaperPageCanvas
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
fun NotesLibraryScreen(
    strings: UiStrings,
    notes: List<NoteEntity>,
    selectedIds: Set<Long>,
    defaultPaperStyle: PaperStyle,
    isSpeaking: Boolean,
    onToggleSelect: (Long) -> Unit,
    onSelectUpTo50: () -> Unit,
    onClearSelection: () -> Unit,
    onBatchSummarize: () -> Unit,
    onLaunchQuiz: () -> Unit,
    onGenerateFlashcards: () -> Unit,
    onSaveNote: (id: Long?, title: String, subject: String, content: String, paperStyle: PaperStyle) -> Unit,
    onUpdatePaperStyle: (NoteEntity, PaperStyle) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onReadAloud: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onShareExport: (List<NoteEntity>, ExportFormat) -> Unit,
    onSaveExportUri: (android.net.Uri, List<NoteEntity>, ExportFormat) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeSubject by remember { mutableStateOf("All") }
    var viewingNoteId by remember { mutableStateOf<Long?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }

    val activeViewingNote = remember(notes, viewingNoteId) {
        notes.firstOrNull { it.id == viewingNoteId }
    }

    if (activeViewingNote != null) {
        NotePaperDetailView(
            note = activeViewingNote,
            strings = strings,
            isSpeaking = isSpeaking,
            onBack = { viewingNoteId = null },
            onEdit = {
                editingNote = activeViewingNote
                showEditorDialog = true
            },
            onTogglePaper = { style -> onUpdatePaperStyle(activeViewingNote, style) },
            onReadAloud = { onReadAloud("${activeViewingNote.title}. ${activeViewingNote.content}") },
            onStopSpeaking = onStopSpeaking,
            onShareExport = { fmt -> onShareExport(listOf(activeViewingNote), fmt) },
            onSaveExportUri = { uri, fmt -> onSaveExportUri(uri, listOf(activeViewingNote), fmt) },
            onDelete = {
                onDeleteNote(activeViewingNote.id)
                viewingNoteId = null
            }
        )
    } else {
        val subjects = remember(notes) { listOf("All") + notes.map { it.subject }.distinct().sorted() }
        val filtered = remember(notes, searchQuery, activeSubject) {
            notes.filter { n ->
                val matchSubj = activeSubject == "All" || n.subject == activeSubject
                val q = searchQuery.trim().lowercase()
                val matchQ = q.isEmpty() || n.title.lowercase().contains(q) ||
                    n.content.lowercase().contains(q) || n.subject.lowercase().contains(q)
                matchSubj && matchQ
            }
        }

        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        editingNote = null
                        showEditorDialog = true
                    },
                    containerColor = RoyalGold,
                    contentColor = ObsidianVoid,
                    modifier = Modifier.testTag("create_note_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = strings.newNote)
                }
            },
            modifier = modifier
        ) { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = RoyalGold) },
                        placeholder = { Text(strings.searchNotesHint, color = MutedBlueGrey, fontSize = 13.5.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = IndigoBorder,
                            focusedTextColor = StarWhite,
                            unfocusedTextColor = StarWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("notes_search_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Subject filter + Select All (max 50)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selectedIds.isNotEmpty()) NeuralCyan.copy(alpha = 0.2f) else IndigoSurface)
                                .border(1.dp, NeuralCyan, RoundedCornerShape(14.dp))
                                .clickable {
                                    if (selectedIds.isEmpty()) onSelectUpTo50() else onClearSelection()
                                }
                                .padding(horizontal = 12.dp)
                                .testTag("select_all_50_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (selectedIds.isNotEmpty()) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                                    contentDescription = strings.selectUpTo50,
                                    tint = NeuralCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (selectedIds.isEmpty()) strings.selectUpTo50 else "${selectedIds.size} selected",
                                    color = NeuralCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        subjects.forEach { subj ->
                            val active = subj == activeSubject
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (active) RoyalGold else IndigoSurface)
                                    .border(1.dp, if (active) RoyalGold else IndigoBorder, RoundedCornerShape(14.dp))
                                    .clickable { activeSubject = subj }
                                    .padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = subj,
                                    color = if (active) ObsidianVoid else StarWhite,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Batch Action Strip when notes are selected (1..50)
                    if (selectedIds.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(IndigoElevated)
                                .border(1.dp, RoyalGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onBatchSummarize,
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianVoid),
                                modifier = Modifier.height(48.dp).testTag("batch_summarize_btn")
                            ) {
                                Text("${strings.summarizeSelected} (${selectedIds.size})", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onLaunchQuiz,
                                modifier = Modifier.height(48.dp).testTag("batch_quiz_btn")
                            ) {
                                Text(strings.makeQuiz, color = EmeraldStudy)
                            }
                            OutlinedButton(
                                onClick = onGenerateFlashcards,
                                modifier = Modifier.height(48.dp).testTag("batch_cards_btn")
                            ) {
                                Text(strings.makeFlashcards, color = NeuralCyan)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 88.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered, key = { it.id }) { note ->
                            val isSelected = note.id in selectedIds
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) IndigoElevated else IndigoSurface)
                                    .border(
                                        1.dp,
                                        if (isSelected) RoyalGold else IndigoBorder,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable { viewingNoteId = note.id }
                                    .padding(10.dp)
                                    .testTag("note_card_${note.id}")
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { onToggleSelect(note.id) },
                                    colors = CheckboxDefaults.colors(checkedColor = RoyalGold, uncheckedColor = SlateSilver)
                                )
                                Column(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = note.subject.uppercase(),
                                            color = NeuralCyan,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "• ${note.sourceType}",
                                            color = MutedBlueGrey,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                    Text(
                                        text = note.title,
                                        color = StarWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = note.summary.ifBlank { note.content },
                                        color = SlateSilver,
                                        fontSize = 12.5.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        NoteEditorDialog(
            initialNote = editingNote,
            defaultPaperStyle = defaultPaperStyle,
            onDismiss = { showEditorDialog = false },
            onSave = { title, subj, content, style ->
                onSaveNote(editingNote?.id, title, subj, content, style)
                showEditorDialog = false
            }
        )
    }
}

@Composable
private fun NotePaperDetailView(
    note: NoteEntity,
    strings: UiStrings,
    isSpeaking: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onTogglePaper: (PaperStyle) -> Unit,
    onReadAloud: () -> Unit,
    onStopSpeaking: () -> Unit,
    onShareExport: (ExportFormat) -> Unit,
    onSaveExportUri: (android.net.Uri, ExportFormat) -> Unit,
    onDelete: () -> Unit
) {
    BackHandler { onBack() }

    val paperStyle = PaperStyle.entries.firstOrNull { it.id == note.paperStyle } ?: PaperStyle.WHITE_PRINT
    var showShareMenu by remember { mutableStateOf(false) }
    var showSaveMenu by remember { mutableStateOf(false) }
    var pendingSaveFormat by remember { mutableStateOf(ExportFormat.PDF) }

    val safLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        if (uri != null) onSaveExportUri(uri, pendingSaveFormat)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Toolbar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("note_detail_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = StarWhite)
                    }
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = StarWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 180.dp)
                    )
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("note_edit_button")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Note", tint = RoyalGold)
                    }
                    Box {
                        IconButton(onClick = { showSaveMenu = true }, modifier = Modifier.testTag("note_save_export_button")) {
                            Icon(Icons.Filled.Download, contentDescription = "Save to device", tint = EmeraldStudy)
                        }
                        DropdownMenu(expanded = showSaveMenu, onDismissRequest = { showSaveMenu = false }) {
                            ExportFormat.entries.forEach { fmt ->
                                DropdownMenuItem(
                                    text = { Text("Save ${fmt.label}") },
                                    onClick = {
                                        showSaveMenu = false
                                        pendingSaveFormat = fmt
                                        val cleanTitle = note.title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(24)
                                        safLauncher.launch("${cleanTitle.ifBlank { "Note" }}.${fmt.ext}")
                                    }
                                )
                            }
                        }
                    }
                    Box {
                        IconButton(onClick = { showShareMenu = true }, modifier = Modifier.testTag("note_share_export_button")) {
                            Icon(Icons.Filled.Share, contentDescription = "Share Note", tint = NeuralCyan)
                        }
                        DropdownMenu(expanded = showShareMenu, onDismissRequest = { showShareMenu = false }) {
                            ExportFormat.entries.forEach { fmt ->
                                DropdownMenuItem(
                                    text = { Text("Share ${fmt.label}") },
                                    onClick = {
                                        showShareMenu = false
                                        onShareExport(fmt)
                                    }
                                )
                            }
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete Note", tint = MutedBlueGrey)
                    }
                }
            }

            // Paper Style & Read Aloud Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (paperStyle == PaperStyle.WHITE_PRINT) RoyalGold else IndigoSurface)
                        .clickable { onTogglePaper(PaperStyle.WHITE_PRINT) }
                        .testTag("paper_white_btn")
                ) {
                    Text(
                        text = strings.whitePaper,
                        color = if (paperStyle == PaperStyle.WHITE_PRINT) ObsidianVoid else StarWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (paperStyle == PaperStyle.RULED_LINED) RoyalGold else IndigoSurface)
                        .clickable { onTogglePaper(PaperStyle.RULED_LINED) }
                        .testTag("paper_ruled_btn")
                ) {
                    Text(
                        text = strings.ruledPaper,
                        color = if (paperStyle == PaperStyle.RULED_LINED) ObsidianVoid else StarWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSpeaking) Color(0xFFFB7185) else NeuralCyan)
                        .clickable { if (isSpeaking) onStopSpeaking() else onReadAloud() }
                        .testTag("note_read_aloud_btn")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                            contentDescription = strings.readAloud,
                            tint = ObsidianVoid,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isSpeaking) strings.stopReading else strings.readAloud,
                            color = ObsidianVoid,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            AutoHighlightLegend(strings = strings)

            PaperPageCanvas(
                title = note.title,
                subject = note.subject,
                content = note.content,
                summary = note.summary,
                paperStyle = paperStyle
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun NoteEditorDialog(
    initialNote: NoteEntity?,
    defaultPaperStyle: PaperStyle,
    onDismiss: () -> Unit,
    onSave: (String, String, String, PaperStyle) -> Unit
) {
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var subject by remember { mutableStateOf(initialNote?.subject ?: "Physics") }
    var content by remember { mutableStateOf(initialNote?.content ?: "") }
    val paperStyle = initialNote?.let {
        PaperStyle.entries.firstOrNull { s -> s.id == it.paperStyle }
    } ?: defaultPaperStyle

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = IndigoSurface,
        title = {
            Text(
                text = if (initialNote == null) "Create Study Note" else "Edit Note",
                color = RoyalGold,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("editor_title_input")
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject (Physics, Math, Biology...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("editor_subject_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Note Content (Formulas & definitions auto-highlight!)") },
                    minLines = 5,
                    maxLines = 9,
                    modifier = Modifier.fillMaxWidth().testTag("editor_content_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, subject, content, paperStyle) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = ObsidianVoid),
                modifier = Modifier.testTag("editor_save_btn")
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SlateSilver)
            }
        }
    )
}
