package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

enum class AppLanguage(val code: String, val nativeLabel: String, val localeTag: String) {
    EN("en", "English", "en-US"),
    HI("hi", "हिन्दी", "hi-IN"),
    NE("ne", "नेपाली", "ne-NP")
}

enum class PersonaId(val id: String, val displayName: String, val rate: Float, val pitch: Float) {
    MYRA("myra", "Myra", 1.02f, 1.15f),
    SARINA("sarina", "Sarina", 0.96f, 1.02f),
    MARIA("maria", "Maria", 1.08f, 1.22f)
}

enum class PaperStyle(val id: String) {
    WHITE_PRINT("white_print"),
    RULED_LINED("ruled_lined")
}

enum class SummaryLength(val ratio: Float, val minSentences: Int, val maxSentences: Int) {
    SHORT(0.22f, 2, 4),
    MEDIUM(0.38f, 4, 7),
    DETAILED(0.58f, 7, 12)
}

enum class ExportFormat(val ext: String, val mimeType: String, val label: String) {
    PDF("pdf", "application/pdf", "PDF Book/Page"),
    PNG("png", "image/png", "PNG Page Snapshot"),
    TXT("txt", "text/plain", "Plain Text (.txt)"),
    MD("md", "text/markdown", "Markdown (.md)"),
    HTML("html", "text/html", "Print HTML (.html)")
}

enum class HighlightKind {
    NORMAL,
    DEFINITION,
    FORMULA,
    FACT_LAW,
    DATE_FIGURE
}

enum class ConfidenceRating(val intervalDays: Int) {
    AGAIN(0),
    HARD(1),
    GOOD(3),
    EASY(7)
}

enum class ScanStatus {
    QUEUED,
    SCANNING,
    FORMATTING,
    DONE,
    RETRY
}

enum class AvatarMood {
    IDLE,
    HAPPY_SQUINT,
    THINKING,
    LISTENING,
    SURPRISED,
    SPEAKING
}

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subject: String,
    val content: String,
    val summary: String = "",
    val sourceType: String = "Typed",
    val paperStyle: String = PaperStyle.WHITE_PRINT.id,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val noteId: Long = 0L,
    val subject: String,
    val front: String,
    val back: String,
    val boxLevel: Int = 1,
    val nextReviewAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val timeHint: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_scores")
data class QuizScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val quizTitle: String,
    val score: Int,
    val totalQuestions: Int,
    val bestStreak: Int,
    val pointsEarned: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "knowledge_items")
data class KnowledgePackItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subject: String,
    val title: String,
    val content: String,
    val formulas: String = "",
    val tags: String = ""
)

data class HighlightedSegment(
    val text: String,
    val kind: HighlightKind
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val sourceNoteTitle: String
)

data class NoteSummaryItem(
    val noteId: Long,
    val title: String,
    val subject: String,
    val summary: String,
    val keyTerms: List<String>
)

data class BatchSummaryResult(
    val masterSheet: String,
    val individualSummaries: List<NoteSummaryItem>,
    val totalNotesProcessed: Int,
    val totalWordsReducedFrom: Int,
    val totalWordsReducedTo: Int
)

data class ChatMessage(
    val id: String,
    val senderIsUser: Boolean,
    val text: String,
    val personaName: String = "Myra",
    val timestamp: Long = System.currentTimeMillis()
)

data class ScanJobItem(
    val id: String,
    val uriString: String,
    val displayName: String,
    val fileType: String,
    val status: ScanStatus = ScanStatus.QUEUED,
    val progress: Float = 0f,
    val extractedText: String = "",
    val errorMessage: String? = null
)

data class KnowledgeEntry(
    val subject: String,
    val title: String,
    val content: String,
    val formulas: List<String> = emptyList(),
    val tags: List<String> = emptyList()
)

@Serializable
data class ImportedKnowledgePack(
    val entries: List<ImportedKnowledgeEntry> = emptyList()
)

@Serializable
data class ImportedKnowledgeEntry(
    val subject: String = "General",
    val title: String = "",
    val content: String = "",
    val formulas: List<String> = emptyList(),
    val tags: List<String> = emptyList()
)

data class UserPreferences(
    val bossName: String = "",
    val hasCompletedOnboarding: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val persona: PersonaId = PersonaId.MYRA,
    val defaultPaperStyle: PaperStyle = PaperStyle.WHITE_PRINT,
    val ttsSpeed: Float = 1.0f,
    val lofiMusicEnabled: Boolean = false,
    val geminiApiKey: String = ""
)
