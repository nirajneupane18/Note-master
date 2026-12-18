package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.NoteMasterDatabase
import com.example.data.local.NoteRepository
import com.example.data.local.UserPreferencesRepository
import com.example.data.knowledge.KnowledgeBase
import com.example.data.model.AppLanguage
import com.example.data.model.AvatarMood
import com.example.data.model.BatchSummaryResult
import com.example.data.model.ChatMessage
import com.example.data.model.ConfidenceRating
import com.example.data.model.ExportFormat
import com.example.data.model.FlashcardEntity
import com.example.data.model.KnowledgeEntry
import com.example.data.model.NoteEntity
import com.example.data.model.PaperStyle
import com.example.data.model.PersonaId
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizScoreEntity
import com.example.data.model.ScanJobItem
import com.example.data.model.ScanStatus
import com.example.data.model.StudyTaskEntity
import com.example.data.model.SummaryLength
import com.example.data.model.UserPreferences
import com.example.data.personas.Personas
import com.example.engine.AssistantAction
import com.example.engine.AssistantEngine
import com.example.engine.AudioAndMusicEngine
import com.example.engine.BatchOcrEngine
import com.example.engine.ExportEngine
import com.example.engine.NlpStudyEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID

data class QuizSessionState(
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val points: Int = 0,
    val isFinished: Boolean = false,
    val timerEnabled: Boolean = false,
    val secondsLeft: Int = 25,
    val title: String = "Study Quiz"
)

class NoteMasterViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val database = NoteMasterDatabase.getInstance(application)
    private val noteRepo = NoteRepository(database.noteMasterDao(), prefsRepo)

    val ocrEngine = BatchOcrEngine(application)
    val audioEngine = AudioAndMusicEngine(application)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val notes: StateFlow<List<NoteEntity>> = noteRepo.allNotes
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val flashcards: StateFlow<List<FlashcardEntity>> = noteRepo.allFlashcards
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val tasks: StateFlow<List<StudyTaskEntity>> = noteRepo.allTasks
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val quizScores: StateFlow<List<QuizScoreEntity>> = noteRepo.quizScores
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val knowledgeEntries: StateFlow<List<KnowledgeEntry>> = noteRepo.allKnowledgeEntries
        .stateIn(viewModelScope, SharingStarted.Eagerly, KnowledgeBase.builtInEntries)

    val scanJobs: StateFlow<List<ScanJobItem>> = ocrEngine.jobs
    val isScanRunning: StateFlow<Boolean> = ocrEngine.isRunning
    val isScanPaused: StateFlow<Boolean> = ocrEngine.isPaused
    val isSpeaking: StateFlow<Boolean> = audioEngine.isSpeaking
    val voiceEnergy: StateFlow<Float> = audioEngine.voiceEnergy

    private val _selectedNoteIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedNoteIds: StateFlow<Set<Long>> = _selectedNoteIds.asStateFlow()

    private val _summaryLength = MutableStateFlow(SummaryLength.MEDIUM)
    val summaryLength: StateFlow<SummaryLength> = _summaryLength.asStateFlow()

    private val _batchSummary = MutableStateFlow<BatchSummaryResult?>(null)
    val batchSummary: StateFlow<BatchSummaryResult?> = _batchSummary.asStateFlow()

    private val _quizState = MutableStateFlow(QuizSessionState())
    val quizState: StateFlow<QuizSessionState> = _quizState.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _avatarMood = MutableStateFlow(AvatarMood.HAPPY_SQUINT)
    val avatarMood: StateFlow<AvatarMood> = _avatarMood.asStateFlow()

    private val _isListeningMic = MutableStateFlow(false)
    val isListeningMic: StateFlow<Boolean> = _isListeningMic.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _requestedRouteEvent = MutableStateFlow<String?>(null)
    val requestedRouteEvent: StateFlow<String?> = _requestedRouteEvent.asStateFlow()

    private val _requestedStudioTab = MutableStateFlow<Int?>(null)
    val requestedStudioTab: StateFlow<Int?> = _requestedStudioTab.asStateFlow()

    init {
        viewModelScope.launch {
            noteRepo.seedStarterDataIfNeeded()
            val prefs = prefsRepo.preferencesFlow.first()
            if (prefs.lofiMusicEnabled) {
                audioEngine.setLofiMusic(true, viewModelScope)
            }
            postProactiveGreeting(prefs)
        }
    }

    private fun postProactiveGreeting(prefs: UserPreferences) {
        if (_chatMessages.value.isNotEmpty()) return
        val greeting = Personas.proactiveGreeting(prefs.persona, prefs.bossName, prefs.language)
        _chatMessages.value = listOf(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                senderIsUser = false,
                text = greeting,
                personaName = Personas.get(prefs.persona).name
            )
        )
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun consumeRouteEvent() {
        _requestedRouteEvent.value = null
    }

    fun consumeStudioTab() {
        _requestedStudioTab.value = null
    }

    fun saveBossNameOnce(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            prefsRepo.saveBossNameOnce(clean)
            val prefs = prefsRepo.preferencesFlow.first()
            val greet = Personas.proactiveGreeting(prefs.persona, clean, prefs.language)
            _chatMessages.value = listOf(
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    senderIsUser = false,
                    text = greet,
                    personaName = Personas.get(prefs.persona).name
                )
            )
            _avatarMood.value = AvatarMood.HAPPY_SQUINT
            audioEngine.speak(greet, prefs.persona, prefs.language, prefs.ttsSpeed, viewModelScope)
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(lang) }
    }

    fun setPersona(persona: PersonaId) {
        viewModelScope.launch {
            prefsRepo.setPersona(persona)
            val prefs = prefsRepo.preferencesFlow.first()
            val line = Personas.proactiveGreeting(persona, prefs.bossName, prefs.language)
            _chatMessages.update {
                it + ChatMessage(
                    id = UUID.randomUUID().toString(),
                    senderIsUser = false,
                    text = line,
                    personaName = Personas.get(persona).name
                )
            }
            _avatarMood.value = AvatarMood.HAPPY_SQUINT
            audioEngine.speak(line, persona, prefs.language, prefs.ttsSpeed, viewModelScope)
        }
    }

    fun setDefaultPaperStyle(style: PaperStyle) {
        viewModelScope.launch { prefsRepo.setDefaultPaperStyle(style) }
    }

    fun setTtsSpeed(speed: Float) {
        viewModelScope.launch { prefsRepo.setTtsSpeed(speed) }
    }

    fun toggleLofiMusic(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setLofiMusicEnabled(enabled)
            audioEngine.setLofiMusic(enabled, viewModelScope)
        }
    }

    fun saveGeminiApiKey(key: String) {
        viewModelScope.launch {
            prefsRepo.setGeminiApiKey(key)
            _statusBanner.value = if (key.isBlank()) "Online API key cleared (100% offline mode)" else "Optional Gemini API plug-in saved"
        }
    }

    // Notes & Selection (1 to 50)
    fun toggleNoteSelection(noteId: Long) {
        _selectedNoteIds.update { current ->
            if (noteId in current) current - noteId
            else if (current.size < 50) current + noteId
            else {
                _statusBanner.value = "Batch selection limit is 50 notes at once."
                current
            }
        }
    }

    fun selectUpTo50Notes() {
        val ids = notes.value.take(50).map { it.id }.toSet()
        _selectedNoteIds.value = ids
    }

    fun clearNoteSelection() {
        _selectedNoteIds.value = emptySet()
    }

    fun createOrUpdateNote(
        existingId: Long? = null,
        title: String,
        subject: String,
        content: String,
        paperStyle: PaperStyle,
        pinned: Boolean = false
    ) {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch {
            val cleaned = NlpStudyEngine.cleanOcrText(content)
            val summary = NlpStudyEngine.summarizeSingle(cleaned, SummaryLength.SHORT)
            val now = System.currentTimeMillis()
            val note = NoteEntity(
                id = existingId ?: 0L,
                title = title.trim().ifBlank { "Untitled Study Note" },
                subject = subject.trim().ifBlank { "General" },
                content = cleaned,
                summary = summary,
                sourceType = if (existingId == null) "Typed" else "Edited",
                paperStyle = paperStyle.id,
                createdAt = now,
                updatedAt = now,
                isPinned = pinned
            )
            if (existingId == null || existingId == 0L) {
                noteRepo.saveNote(note)
            } else {
                noteRepo.updateNote(note)
            }
            _statusBanner.value = "Saved '${note.title}'"
        }
    }

    fun updateNotePaperStyle(note: NoteEntity, style: PaperStyle) {
        viewModelScope.launch {
            noteRepo.updateNote(note.copy(paperStyle = style.id, updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            noteRepo.deleteNote(noteId)
            _selectedNoteIds.update { it - noteId }
        }
    }

    // Batch OCR
    fun enqueueScanUris(uris: List<Uri>) {
        ocrEngine.enqueueUris(uris, preferences.value.language, viewModelScope)
    }

    fun pauseScan() = ocrEngine.pause()

    fun resumeScan() = ocrEngine.resume(preferences.value.language, viewModelScope)

    fun retryFailedScans() = ocrEngine.retryFailed(preferences.value.language, viewModelScope)

    fun saveCompletedScansToNotes() {
        viewModelScope.launch {
            val done = scanJobs.value.filter { it.status == ScanStatus.DONE && it.extractedText.isNotBlank() }
            if (done.isEmpty()) {
                _statusBanner.value = "No completed scans ready to save."
                return@launch
            }
            val paper = preferences.value.defaultPaperStyle.id
            val now = System.currentTimeMillis()
            val newNotes = done.mapIndexed { idx, job ->
                val title = job.displayName.substringBeforeLast('.').ifBlank { "Scanned Page ${idx + 1}" }
                NoteEntity(
                    title = title,
                    subject = inferSubject(job.extractedText),
                    content = job.extractedText,
                    summary = NlpStudyEngine.summarizeSingle(job.extractedText, SummaryLength.SHORT),
                    sourceType = "Scanned ${job.fileType}",
                    paperStyle = paper,
                    createdAt = now + idx,
                    updatedAt = now + idx
                )
            }
            noteRepo.saveNotes(newNotes)
            ocrEngine.cancelAll()
            _statusBanner.value = "Saved ${newNotes.size} scanned note(s) with Auto-Highlights!"
            _requestedRouteEvent.value = "notes"
        }
    }

    private fun inferSubject(text: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("newton") || lower.contains("velocity") || lower.contains("ohm") -> "Physics"
            lower.contains("integral") || lower.contains("derivative") || lower.contains("sin^2") -> "Mathematics"
            lower.contains("mole") || lower.contains("ph =") || lower.contains("atom") -> "Chemistry"
            lower.contains("mitochondria") || lower.contains("dna") || lower.contains("photosynthesis") -> "Biology"
            lower.contains("algorithm") || lower.contains("binary") || lower.contains("o(log") -> "Computer Science"
            else -> "Scanned Notes"
        }
    }

    // Batch Summarizer (1-50 notes)
    fun setSummaryLength(length: SummaryLength) {
        _summaryLength.value = length
        if (_batchSummary.value != null) {
            runBatchSummary()
        }
    }

    fun runBatchSummary(customNotes: List<NoteEntity>? = null) {
        val target = customNotes ?: run {
            val selected = notes.value.filter { it.id in _selectedNoteIds.value }
            selected.ifEmpty { notes.value.take(50) }
        }
        viewModelScope.launch(Dispatchers.Default) {
            val res = NlpStudyEngine.summarizeBatch(target, _summaryLength.value)
            _batchSummary.value = res
        }
    }

    // MCQ Quiz
    fun startQuizFromSelectedOrAll(subjectFilter: String? = null, timerEnabled: Boolean = false) {
        val selected = notes.value.filter { it.id in _selectedNoteIds.value }
        val pool = when {
            subjectFilter != null -> notes.value.filter { it.subject.equals(subjectFilter, ignoreCase = true) }
            selected.isNotEmpty() -> selected
            else -> notes.value
        }.ifEmpty { notes.value }

        val qs = NlpStudyEngine.generateMcqQuiz(pool, maxQuestions = 10)
        _quizState.value = QuizSessionState(
            questions = qs,
            timerEnabled = timerEnabled,
            secondsLeft = 25,
            title = subjectFilter?.let { "$it MCQ Quiz" } ?: "Note Master Quiz (${pool.size} notes)"
        )
    }

    fun answerQuizOption(optionIndex: Int) {
        val st = _quizState.value
        if (st.selectedOptionIndex != null || st.isFinished) return
        val currentQ = st.questions.getOrNull(st.currentIndex) ?: return
        val isCorrect = optionIndex == currentQ.correctIndex
        val newStreak = if (isCorrect) st.streak + 1 else 0
        val earned = if (isCorrect) 10 + newStreak * 5 else 0

        audioEngine.playChime(isCorrect, viewModelScope)
        if (isCorrect && newStreak >= 3) {
            _avatarMood.value = AvatarMood.SURPRISED
        }

        _quizState.value = st.copy(
            selectedOptionIndex = optionIndex,
            score = if (isCorrect) st.score + 1 else st.score,
            streak = newStreak,
            bestStreak = maxOf(st.bestStreak, newStreak),
            points = st.points + earned
        )
    }

    fun nextQuizQuestion() {
        val st = _quizState.value
        val nextIdx = st.currentIndex + 1
        if (nextIdx >= st.questions.size) {
            _quizState.value = st.copy(isFinished = true)
            viewModelScope.launch {
                noteRepo.recordQuizScore(
                    QuizScoreEntity(
                        quizTitle = st.title,
                        score = st.score,
                        totalQuestions = st.questions.size,
                        bestStreak = st.bestStreak,
                        pointsEarned = st.points
                    )
                )
            }
        } else {
            _quizState.value = st.copy(
                currentIndex = nextIdx,
                selectedOptionIndex = null,
                secondsLeft = 25
            )
        }
    }

    fun tickQuizTimer() {
        val st = _quizState.value
        if (!st.timerEnabled || st.isFinished || st.selectedOptionIndex != null) return
        if (st.secondsLeft <= 1) {
            answerQuizOption(-1) // timeout marks wrong
        } else {
            _quizState.value = st.copy(secondsLeft = st.secondsLeft - 1)
        }
    }

    // Flashcards
    fun generateFlashcardsFromNotes() {
        val selected = notes.value.filter { it.id in _selectedNoteIds.value }.ifEmpty { notes.value }
        viewModelScope.launch(Dispatchers.Default) {
            val generated = NlpStudyEngine.generateFlashcards(selected)
            if (generated.isNotEmpty()) {
                noteRepo.addFlashcards(generated)
                _statusBanner.value = "Generated ${generated.size} 3D Flashcards from your notes!"
            }
        }
    }

    fun rateFlashcard(card: FlashcardEntity, rating: ConfidenceRating) {
        viewModelScope.launch {
            noteRepo.updateFlashcard(NlpStudyEngine.applyLeitnerReview(card, rating))
            audioEngine.playChime(rating == ConfidenceRating.GOOD || rating == ConfidenceRating.EASY, viewModelScope)
        }
    }

    fun deleteFlashcard(id: Long) {
        viewModelScope.launch { noteRepo.deleteFlashcard(id) }
    }

    // Tasks
    fun addTask(title: String, timeHint: String = "") {
        if (title.isBlank()) return
        viewModelScope.launch { noteRepo.addTask(title, timeHint) }
    }

    fun toggleTask(task: StudyTaskEntity) {
        viewModelScope.launch { noteRepo.toggleTask(task) }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch { noteRepo.deleteTask(id) }
    }

    // Read Aloud
    fun readAloud(text: String) {
        val prefs = preferences.value
        _avatarMood.value = AvatarMood.SPEAKING
        audioEngine.speak(text, prefs.persona, prefs.language, prefs.ttsSpeed, viewModelScope)
    }

    fun stopSpeaking() {
        audioEngine.stopSpeaking()
        _avatarMood.value = AvatarMood.IDLE
    }

    // Assistant Chat & Commands
    fun setListeningMic(listening: Boolean) {
        _isListeningMic.value = listening
        _avatarMood.value = if (listening) AvatarMood.LISTENING else AvatarMood.IDLE
    }

    fun sendAssistantMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return

        val prefs = preferences.value
        val personaName = Personas.get(prefs.persona).name
        _chatMessages.update {
            it + ChatMessage(
                id = UUID.randomUUID().toString(),
                senderIsUser = true,
                text = clean,
                personaName = personaName
            )
        }
        _avatarMood.value = AvatarMood.THINKING

        viewModelScope.launch {
            delay(220)
            val reply = AssistantEngine.respond(
                userMessage = clean,
                personaId = prefs.persona,
                bossName = prefs.bossName,
                language = prefs.language,
                notes = notes.value,
                knowledgeEntries = knowledgeEntries.value,
                geminiApiKey = prefs.geminiApiKey
            )

            _chatMessages.update {
                it + ChatMessage(
                    id = UUID.randomUUID().toString(),
                    senderIsUser = false,
                    text = reply.text,
                    personaName = personaName
                )
            }
            _avatarMood.value = AvatarMood.SPEAKING
            audioEngine.speak(reply.text, prefs.persona, prefs.language, prefs.ttsSpeed, viewModelScope)

            when (val act = reply.action) {
                is AssistantAction.AddTask -> addTask(act.title, act.timeHint)
                is AssistantAction.CreateNote -> createOrUpdateNote(
                    title = act.title,
                    subject = "Quick Note",
                    content = act.content,
                    paperStyle = prefs.defaultPaperStyle
                )
                is AssistantAction.OpenFlashcards -> {
                    _requestedStudioTab.value = 2
                    _requestedRouteEvent.value = "studio"
                }
                is AssistantAction.OpenQuiz -> {
                    startQuizFromSelectedOrAll(act.subjectFilter)
                    _requestedStudioTab.value = 1
                    _requestedRouteEvent.value = "studio"
                }
                is AssistantAction.SummarizeNotes -> {
                    runBatchSummary(notes.value.take(act.count))
                    _requestedStudioTab.value = 0
                    _requestedRouteEvent.value = "studio"
                }
                is AssistantAction.ReadLatestNote -> {
                    act.note?.let { readAloud("${it.title}. ${it.content}") }
                }
                AssistantAction.OpenNotes -> _requestedRouteEvent.value = "notes"
                AssistantAction.None -> Unit
            }
        }
    }

    // Export
    fun exportNotesAndShare(notesToExport: List<NoteEntity>, format: ExportFormat) {
        if (notesToExport.isEmpty()) {
            _statusBanner.value = "Select or create at least one note to export."
            return
        }
        viewModelScope.launch {
            runCatching {
                val file = ExportEngine.exportToTempFile(
                    getApplication(),
                    notesToExport,
                    format,
                    preferences.value.defaultPaperStyle
                )
                ExportEngine.shareFile(getApplication(), file, format)
                _statusBanner.value = "Prepared ${format.label} export!"
            }.onFailure {
                _statusBanner.value = "Export failed: ${it.localizedMessage}"
            }
        }
    }

    fun exportNotesToUri(targetUri: Uri, notesToExport: List<NoteEntity>, format: ExportFormat) {
        if (notesToExport.isEmpty()) return
        viewModelScope.launch {
            runCatching {
                ExportEngine.writeToUri(
                    getApplication(),
                    targetUri,
                    notesToExport,
                    format,
                    preferences.value.defaultPaperStyle
                )
                _statusBanner.value = "Saved ${format.label} to device!"
            }.onFailure {
                _statusBanner.value = "Save failed: ${it.localizedMessage}"
            }
        }
    }

    // JSON Knowledge Pack Importer (< 25MB expandable study packs)
    fun importKnowledgePackUri(uri: Uri) {
        viewModelScope.launch {
            val raw = withContext(Dispatchers.IO) {
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                    BufferedReader(InputStreamReader(stream)).readText()
                } ?: ""
            }
            val parsed = KnowledgeBase.parseJsonPack(raw)
            if (parsed.isEmpty()) {
                _statusBanner.value = "Could not parse JSON pack. Expected {\"entries\":[{\"subject\":...,\"title\":...,\"content\":...}]}"
            } else {
                val count = noteRepo.importKnowledgePack(parsed)
                _statusBanner.value = "Imported $count offline study entries!"
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.shutdown()
    }
}
