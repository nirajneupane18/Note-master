package com.example

import com.example.data.knowledge.KnowledgeBase
import com.example.data.model.AppLanguage
import com.example.data.model.ConfidenceRating
import com.example.data.model.HighlightKind
import com.example.data.model.NoteEntity
import com.example.data.model.PersonaId
import com.example.data.model.SummaryLength
import com.example.engine.AssistantEngine
import com.example.engine.NlpStudyEngine
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteMasterEngineTest {

    @Test
    fun batchSummarizerProcessesUpTo50Notes() {
        val sampleNotes = (1..55).map { idx ->
            NoteEntity(
                id = idx.toLong(),
                title = "Topic $idx",
                subject = "Physics",
                content = "Newton's Second Law defines force as F = m * a. Kinetic energy is defined as KE = 0.5 * m * v^2. In 1687, classical mechanics transformed physics."
            )
        }
        val result = NlpStudyEngine.summarizeBatch(sampleNotes, SummaryLength.MEDIUM)
        assertEquals(50, result.totalNotesProcessed)
        assertTrue(result.masterSheet.contains("MASTER STUDY SHEET (50 Notes Combined)"))
        assertEquals(50, result.individualSummaries.size)
    }

    @Test
    fun autoHighlighterDetectsFormulasDefinitionsAndDates() {
        val formulaSegs = NlpStudyEngine.autoHighlightLine("Force formula: F = m * a.")
        assertTrue(formulaSegs.any { it.kind == HighlightKind.FORMULA })

        val defSegs = NlpStudyEngine.autoHighlightLine("Inertia is defined as resistance to velocity change.")
        assertTrue(defSegs.any { it.kind == HighlightKind.DEFINITION })

        val dateSegs = NlpStudyEngine.autoHighlightLine("DNA double helix was published in 1953.")
        assertTrue(dateSegs.any { it.kind == HighlightKind.DATE_FIGURE })
    }

    @Test
    fun mcqQuizAndFlashcardsGenerateValidItems() {
        val notes = listOf(
            NoteEntity(
                id = 1L,
                title = "Physics & Bio",
                subject = "Science",
                content = "Newton's Second Law defines force as F = m * a. Photosynthesis equation is 6CO2 + 6H2O + light -> C6H12O6 + 6O2. In 1953, Watson and Crick published DNA."
            )
        )
        val quiz = NlpStudyEngine.generateMcqQuiz(notes, 5)
        assertTrue(quiz.isNotEmpty())
        quiz.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in 0..3)
        }

        val cards = NlpStudyEngine.generateFlashcards(notes)
        assertTrue(cards.isNotEmpty())
        val updated = NlpStudyEngine.applyLeitnerReview(cards.first(), ConfidenceRating.EASY)
        assertTrue(updated.boxLevel >= 3)
    }

    @Test
    fun ownerIdentityAlwaysCreditsNirajNeupaneFromDangNepal() = runTest {
        for (lang in AppLanguage.entries) {
            val prompt = when (lang) {
                AppLanguage.EN -> "Who is your owner and creator?"
                AppLanguage.HI -> "आपके मालिक और निर्माता कौन हैं?"
                AppLanguage.NE -> "तिमीलाई कसले बनायो?"
            }
            val reply = AssistantEngine.respond(
                userMessage = prompt,
                personaId = PersonaId.MYRA,
                bossName = "Boss",
                language = lang,
                notes = emptyList(),
                knowledgeEntries = KnowledgeBase.builtInEntries,
                geminiApiKey = ""
            )
            assertTrue(reply.text.contains("Niraj Neupane"))
            assertTrue(reply.text.contains("Dang") || reply.text.contains("दाङ"))
            assertTrue(reply.text.contains("Nepal") || reply.text.contains("नेपाल"))
        }
    }
}
