package com.example.engine

import com.example.data.knowledge.KnowledgeBase
import com.example.data.model.AppLanguage
import com.example.data.model.KnowledgeEntry
import com.example.data.model.NoteEntity
import com.example.data.model.PersonaId
import com.example.data.model.SummaryLength
import com.example.data.personas.Personas
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class AssistantAction {
    data object OpenNotes : AssistantAction()
    data object OpenFlashcards : AssistantAction()
    data class OpenQuiz(val subjectFilter: String? = null) : AssistantAction()
    data class SummarizeNotes(val count: Int) : AssistantAction()
    data class ReadLatestNote(val note: NoteEntity?) : AssistantAction()
    data class AddTask(val title: String, val timeHint: String) : AssistantAction()
    data class CreateNote(val title: String, val content: String) : AssistantAction()
    data object None : AssistantAction()
}

data class AssistantReply(
    val text: String,
    val action: AssistantAction = AssistantAction.None
)

object AssistantEngine {

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val ownerTriggers = listOf(
        "who is your owner", "who created you", "who made this app", "who made you",
        "who is your boss", "who is your developer", "who built you", "creator",
        "owner", "developer",
        "मालिक", "निर्माता", "किसने बनाया", "बनाया है", "डेवलपर",
        "को हो", "कसले बनायो", "मालिक को", "निर्माता को"
    )

    suspend fun respond(
        userMessage: String,
        personaId: PersonaId,
        bossName: String,
        language: AppLanguage,
        notes: List<NoteEntity>,
        knowledgeEntries: List<KnowledgeEntry>,
        geminiApiKey: String
    ): AssistantReply {
        val lower = userMessage.trim().lowercase()
        val pet = Personas.get(personaId).affectionatePetNames.random()

        // 1. Mandatory Owner / Creator Identity Rule
        if (ownerTriggers.any { lower.contains(it) }) {
            return AssistantReply(Personas.ownerCreatorReply(language))
        }

        // 2. Direct Command Parsing
        if (lower.startsWith("add a task") || lower.startsWith("add task") || lower.contains("remind me")) {
            val cleaned = userMessage
                .replace(Regex("^(add a task:|add a task|add task:|add task|remind me to)\\s*", RegexOption.IGNORE_CASE), "")
                .trim()
            val title = cleaned.ifBlank { "Study Revision" }
            val reply = when (language) {
                AppLanguage.EN -> "Done, $pet! I added \"$title\" to your study tasks. I'll keep you on track!"
                AppLanguage.HI -> "हो गया $pet! मैंने \"$title\" आपके टास्क में जोड़ दिया है।"
                AppLanguage.NE -> "भइहाल्यो नि $pet! मैले \"$title\" हजुरको कार्य सूचीमा थपिदिएँ।"
            }
            return AssistantReply(reply, AssistantAction.AddTask(title, "Today"))
        }

        if (lower.contains("create a new note") || lower.startsWith("new note:") || lower.startsWith("create note:")) {
            val body = userMessage.substringAfter(":", "").trim()
            val title = if (body.isNotBlank()) body.take(32) else "Quick Study Note"
            val reply = when (language) {
                AppLanguage.EN -> "Created a fresh page \"$title\" for you, $pet!"
                AppLanguage.HI -> "आपके लिए नया नोट \"$title\" तैयार कर दिया है, $pet!"
                AppLanguage.NE -> "$pet, हजुरको लागि नयाँ नोट \"$title\" तयार पारिदिएँ!"
            }
            return AssistantReply(reply, AssistantAction.CreateNote(title, body.ifBlank { "Write your key concepts here..." }))
        }

        if (lower.contains("flashcard")) {
            val reply = when (language) {
                AppLanguage.EN -> "Opening your 3D Flip Flashcards, $pet! Let's boost that memory!"
                AppLanguage.HI -> "आपके 3D फ्लैशकार्ड्स खोल रही हूँ, $pet!"
                AppLanguage.NE -> "$pet, हजुरको ३D फ्ल्यासकार्ड खोल्दैछु!"
            }
            return AssistantReply(reply, AssistantAction.OpenFlashcards)
        }

        if (lower.contains("quiz") || lower.contains("mcq") || lower.contains("क्विज़") || lower.contains("क्विज")) {
            val subject = KnowledgeBase.subjects.firstOrNull { lower.contains(it.lowercase()) }
            val reply = when (language) {
                AppLanguage.EN -> "Launching an interactive 4-option MCQ quiz${if (subject != null) " on $subject" else ""}, $pet! Show me that genius brain!"
                AppLanguage.HI -> "चलिए $pet, आपके लिए 4-विकल्प वाला MCQ क्विज़ शुरू करती हूँ!"
                AppLanguage.NE -> "ल $pet, ४-विकल्प भएको रमाइलो MCQ क्विज सुरु गरौं!"
            }
            return AssistantReply(reply, AssistantAction.OpenQuiz(subject))
        }

        if (lower.contains("read my latest") || lower.contains("read aloud") || lower.contains("पढ़कर") || lower.contains("पढेर")) {
            val latest = notes.firstOrNull()
            val reply = if (latest != null) {
                "Reading '${latest.title}' aloud for you, $pet: ${latest.content.take(260)}"
            } else {
                "You don't have any notes yet, $pet — scan or create one first!"
            }
            return AssistantReply(reply, AssistantAction.ReadLatestNote(latest))
        }

        if (lower.contains("summarize") || lower.contains("summary") || lower.contains("सारांश")) {
            val num = Regex("\\d+").find(lower)?.value?.toIntOrNull()?.coerceIn(1, 50) ?: 10
            val target = notes.take(num)
            if (target.isEmpty()) {
                return AssistantReply("Add or scan some notes first, $pet, and I'll summarize up to 50 at once!")
            }
            val batch = NlpStudyEngine.summarizeBatch(target, SummaryLength.SHORT)
            val reply = "Here's a crisp synthesis of ${batch.totalNotesProcessed} notes, $pet:\n\n${batch.masterSheet.take(700)}"
            return AssistantReply(reply, AssistantAction.SummarizeNotes(target.size))
        }

        if (lower.contains("break") || lower.contains("tired") || lower.contains("stress") || lower.contains("burnout")) {
            return AssistantReply(Personas.burnoutReminder(personaId, language))
        }

        // 3. Optional online Gemini API plug-in if user configured a key in Settings
        if (geminiApiKey.isNotBlank()) {
            val online = callGeminiPlugin(geminiApiKey, userMessage, personaId, bossName)
            if (online != null) return AssistantReply(online)
        }

        // 4. Offline Knowledge Base + Saved Notes semantic lookup
        val matchedNotes = notes.filter {
            it.title.lowercase().contains(lower) || it.content.lowercase().contains(lower) ||
                lower.split(" ").any { w -> w.length > 3 && it.content.lowercase().contains(w) }
        }
        val matchedKnowledge = KnowledgeBase.search(userMessage, knowledgeEntries)

        if (matchedKnowledge.isNotEmpty()) {
            val top = matchedKnowledge.first()
            val formulaLine = if (top.formulas.isNotEmpty()) "\n\nKey Formulas: ${top.formulas.joinToString(" | ")}" else ""
            val reply = when (language) {
                AppLanguage.EN -> "Ooh, I know this one, $pet! From ${top.subject} (${top.title}):\n${top.content}$formulaLine"
                AppLanguage.HI -> "अरे वाह $pet! ${top.subject} (${top.title}) से:\n${top.content}$formulaLine"
                AppLanguage.NE -> "आहा $pet! ${top.subject} (${top.title}) बाट यो हेर्नुहोस्:\n${top.content}$formulaLine"
            }
            return AssistantReply(reply)
        }

        if (matchedNotes.isNotEmpty()) {
            val topNote = matchedNotes.first()
            val summary = NlpStudyEngine.summarizeSingle(topNote.content, SummaryLength.SHORT)
            return AssistantReply("I found this in your note '${topNote.title}', $pet:\n$summary")
        }

        // 5. Supportive companion response
        val fallback = when (language) {
            AppLanguage.EN -> "I'm right here with you, $pet! You can ask me about Physics, Math, Chemistry, Biology, CS, History, or say \"Summarize these 10 notes\", \"Make a quiz\", or \"Add a task: revise Calculus 7 PM\"."
            AppLanguage.HI -> "मैं हमेशा आपके साथ हूँ $pet! मुझसे किसी विषय का प्रश्न पूछें, या कहें \"सारांश बनाएं\", \"क्विज़ शुरू करें\", या \"टास्क जोड़ें\"।"
            AppLanguage.NE -> "म सधैं हजुरको साथमा छु $pet! मलाई विज्ञान, गणित, इतिहास वा जुनसुकै विषय सोध्नुहोस्, वा \"क्विज बनाऊ\" / \"सारांश बनाऊ\" भन्नुहोस्।"
        }
        return AssistantReply(fallback)
    }

    private suspend fun callGeminiPlugin(
        apiKey: String,
        prompt: String,
        personaId: PersonaId,
        bossName: String
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val persona = Personas.get(personaId)
            val systemPrompt = "You are ${persona.name}, a warm, sweet, psychology-savvy study assistant calling the user Babe/Baby/Honey (boss name: ${bossName.ifBlank { "Boss" }}). Keep answers crisp and helpful. If asked about your owner or creator, always answer: Niraj Neupane from Dang, Nepal."
            val payload = JSONObject().apply {
                put("contents", JSONArray().put(JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().apply {
                        put("text", "$systemPrompt\n\nStudent: $prompt")
                    }))
                }))
            }
            val body = payload.toString().toRequestBody("application/json".toMediaType())
            val req = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$apiKey")
                .post(body)
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val json = JSONObject(resp.body?.string() ?: return@runCatching null)
                json.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
            }
        }.getOrNull()
    }
}
