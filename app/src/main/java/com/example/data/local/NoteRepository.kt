package com.example.data.local

import com.example.data.knowledge.KnowledgeBase
import com.example.data.model.FlashcardEntity
import com.example.data.model.KnowledgeEntry
import com.example.data.model.KnowledgePackItemEntity
import com.example.data.model.NoteEntity
import com.example.data.model.PaperStyle
import com.example.data.model.QuizScoreEntity
import com.example.data.model.StudyTaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class NoteRepository(
    private val dao: NoteMasterDao,
    private val prefsRepo: UserPreferencesRepository
) {
    val allNotes: Flow<List<NoteEntity>> = dao.observeAllNotes()
    val allFlashcards: Flow<List<FlashcardEntity>> = dao.observeAllFlashcards()
    val allTasks: Flow<List<StudyTaskEntity>> = dao.observeAllTasks()
    val quizScores: Flow<List<QuizScoreEntity>> = dao.observeQuizScores()

    val allKnowledgeEntries: Flow<List<KnowledgeEntry>> = dao.observeImportedKnowledge().map { imported ->
        KnowledgeBase.builtInEntries + imported.map {
            KnowledgeEntry(
                subject = it.subject,
                title = it.title,
                content = it.content,
                formulas = it.formulas.split("|").filter { f -> f.isNotBlank() },
                tags = it.tags.split(",").filter { t -> t.isNotBlank() }
            )
        }
    }

    suspend fun seedStarterDataIfNeeded() {
        val seeded = prefsRepo.hasSeededStarter.first()
        if (seeded) return

        val now = System.currentTimeMillis()
        val starterNotes = listOf(
            NoteEntity(
                title = "Newton's Laws & Energy Formulas",
                subject = "Physics",
                content = "Newton's First Law (Law of Inertia) states that an object remains at rest or in uniform motion unless acted upon by a net external force.\n" +
                    "Newton's Second Law defines force as F = m * a.\n" +
                    "Kinetic Energy is the energy of motion, defined as KE = 0.5 * m * v^2.\n" +
                    "Potential Energy near Earth is PE = m * g * h where g = 9.8 m/s^2.\n" +
                    "In 1687, Isaac Newton published Principia Mathematica establishing classical mechanics.",
                summary = "Force equals mass times acceleration (F = m * a); Kinetic Energy is KE = 0.5 * m * v^2 and Potential Energy is PE = m * g * h.",
                sourceType = "Starter",
                paperStyle = PaperStyle.RULED_LINED.id,
                createdAt = now - 3600_000L,
                updatedAt = now - 3600_000L,
                isPinned = true
            ),
            NoteEntity(
                title = "Cell Respiration, DNA & Photosynthesis",
                subject = "Biology",
                content = "Mitochondria are known as the powerhouse of the cell because they synthesize ATP through cellular respiration.\n" +
                    "Photosynthesis converts light energy, water, and carbon dioxide into glucose and oxygen: 6CO2 + 6H2O + light -> C6H12O6 + 6O2.\n" +
                    "In 1953, James Watson and Francis Crick published the double-helix DNA structure based on Rosalind Franklin's X-ray data.",
                summary = "Mitochondria synthesize ATP; photosynthesis follows 6CO2 + 6H2O + light -> C6H12O6 + 6O2; DNA double helix published in 1953.",
                sourceType = "Starter",
                paperStyle = PaperStyle.WHITE_PRINT.id,
                createdAt = now - 1800_000L,
                updatedAt = now - 1800_000L
            ),
            NoteEntity(
                title = "Memory Science & Active Recall",
                subject = "Psychology",
                content = "Hermann Ebbinghaus discovered the Forgetting Curve in 1885, showing memory decays exponentially without review.\n" +
                    "Spaced Repetition is defined as scheduling reviews at expanding intervals (1, 3, 7, 21 days) to maximize long-term retention.\n" +
                    "Pomodoro Technique = 25m deep focus + 5m restorative break.",
                summary = "Ebbinghaus (1885) showed forgetting decays exponentially; spaced repetition & Pomodoro (25m + 5m) lock memories.",
                sourceType = "Starter",
                paperStyle = PaperStyle.WHITE_PRINT.id,
                createdAt = now - 900_000L,
                updatedAt = now - 900_000L
            )
        )
        dao.insertNotes(starterNotes)

        val starterCards = listOf(
            FlashcardEntity(
                subject = "Physics",
                front = "What is Newton's Second Law formula?",
                back = "F = m * a (Force equals mass times acceleration)",
                boxLevel = 1
            ),
            FlashcardEntity(
                subject = "Biology",
                front = "What is the chemical equation for Photosynthesis?",
                back = "6CO2 + 6H2O + light -> C6H12O6 + 6O2",
                boxLevel = 1
            ),
            FlashcardEntity(
                subject = "Chemistry",
                front = "What is the Ideal Gas Law?",
                back = "P * V = n * R * T",
                boxLevel = 2
            ),
            FlashcardEntity(
                subject = "Psychology",
                front = "Who discovered the Forgetting Curve in 1885?",
                back = "Hermann Ebbinghaus",
                boxLevel = 1
            )
        )
        dao.insertFlashcards(starterCards)

        dao.insertTask(StudyTaskEntity(title = "Revise Physics Laws of Motion", timeHint = "7:00 PM"))
        dao.insertTask(StudyTaskEntity(title = "Review 4 Flashcards (Spaced Repetition)", timeHint = "Today"))

        prefsRepo.markStarterSeeded()
    }

    suspend fun getNoteById(id: Long): NoteEntity? = dao.getNoteById(id)

    suspend fun saveNote(note: NoteEntity): Long = dao.insertNote(note)

    suspend fun saveNotes(notes: List<NoteEntity>) = dao.insertNotes(notes)

    suspend fun updateNote(note: NoteEntity) = dao.updateNote(note)

    suspend fun deleteNote(id: Long) = dao.deleteNoteById(id)

    suspend fun addFlashcards(cards: List<FlashcardEntity>) = dao.insertFlashcards(cards)

    suspend fun updateFlashcard(card: FlashcardEntity) = dao.updateFlashcard(card)

    suspend fun deleteFlashcard(id: Long) = dao.deleteFlashcardById(id)

    suspend fun addTask(title: String, timeHint: String = ""): Long =
        dao.insertTask(StudyTaskEntity(title = title.trim(), timeHint = timeHint.trim()))

    suspend fun toggleTask(task: StudyTaskEntity) =
        dao.updateTask(task.copy(isCompleted = !task.isCompleted))

    suspend fun deleteTask(id: Long) = dao.deleteTaskById(id)

    suspend fun recordQuizScore(score: QuizScoreEntity) = dao.insertQuizScore(score)

    suspend fun importKnowledgePack(entries: List<KnowledgeEntry>): Int {
        val entities = entries.map {
            KnowledgePackItemEntity(
                subject = it.subject,
                title = it.title,
                content = it.content,
                formulas = it.formulas.joinToString("|"),
                tags = it.tags.joinToString(",")
            )
        }
        dao.insertKnowledgeItems(entities)
        return entities.size
    }
}
