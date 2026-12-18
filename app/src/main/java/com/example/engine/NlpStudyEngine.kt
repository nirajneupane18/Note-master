package com.example.engine

import com.example.data.model.BatchSummaryResult
import com.example.data.model.ConfidenceRating
import com.example.data.model.FlashcardEntity
import com.example.data.model.HighlightKind
import com.example.data.model.HighlightedSegment
import com.example.data.model.NoteEntity
import com.example.data.model.NoteSummaryItem
import com.example.data.model.QuizQuestion
import com.example.data.model.SummaryLength
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

object NlpStudyEngine {

    private val stopWords = setOf(
        "the", "is", "are", "was", "were", "am", "be", "been", "being", "a", "an", "and", "or",
        "but", "if", "then", "else", "when", "where", "why", "how", "what", "which", "who",
        "whom", "this", "that", "these", "those", "in", "on", "at", "by", "for", "with", "about",
        "against", "between", "into", "through", "during", "before", "after", "above", "below",
        "to", "from", "up", "down", "of", "off", "over", "under", "again", "further", "once",
        "here", "there", "all", "any", "both", "each", "few", "more", "most", "other", "some",
        "such", "no", "nor", "not", "only", "own", "same", "so", "than", "too", "very", "can",
        "will", "just", "should", "now", "it", "its", "they", "them", "their", "we", "our", "you",
        "है", "हैं", "था", "थे", "थी", "और", "या", "के", "का", "की", "को", "में", "से", "पर",
        "एक", "यह", "वह", "इस", "उस", "लिए", "भी", "ही", "तो", "ने", "हो", "होता",
        "छ", "छन्", "थियो", "थिए", "र", "वा", "को", "का", "की", "मा", "ले", "बाट", "लागि", "यो", "त्यो", "नै", "पनि", "हो"
    )

    private val formulaRegex = Regex(
        """([A-Za-z0-9_α-ωΑ-Ωπθ()\[\]]+\s*=\s*[^.!?\n]{2,60}|[A-Za-z0-9_]+\s*->\s*[A-Za-z0-9_+\s]+)"""
    )
    private val dateYearRegex = Regex(
        """(\b(?:1[0-9]{3}|20[0-9]{2})\b|\b(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\s+\d{1,2}(?:,\s*\d{4})?\b)"""
    )
    private val definitionMarkers = listOf(
        "is defined as", "is known as", "refers to", "means", "stands for", "states that",
        "परिभाषा", "कहलाता है", "अर्थ है", "भनेको", "भनिन्छ"
    )
    private val lawMarkers = listOf(
        "law", "theorem", "principle", "rule", "formula", "equation", "important", "note:",
        "नियम", "सिद्धान्त", "सूत्र", "महत्वपूर्ण"
    )

    fun cleanOcrText(raw: String): String {
        return raw
            .replace("\r\n", "\n")
            .replace(Regex("[ \t]{2,}"), " ")
            .replace(Regex("(?<=\\S)-\n(?=\\S)"), "") // join hyphenated line wraps
            .replace(Regex("\n{3,}"), "\n\n")
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
    }

    fun splitSentences(text: String): List<String> {
        val normalized = text.replace("\n", " ").replace(Regex("\\s+"), " ").trim()
        if (normalized.isEmpty()) return emptyList()
        return normalized
            .split(Regex("(?<=[.!?।])\\s+"))
            .map { it.trim() }
            .filter { it.length >= 12 }
    }

    private fun tokenize(sentence: String): List<String> {
        return sentence
            .lowercase()
            .split(Regex("[^\\p{L}\\p{N}_]+"))
            .filter { it.length > 2 && it !in stopWords }
    }

    fun extractKeyTerms(text: String, maxTerms: Int = 6): List<String> {
        val freq = mutableMapOf<String, Int>()
        tokenize(text).forEach { token ->
            freq[token] = (freq[token] ?: 0) + 1
        }
        return freq.entries
            .sortedByDescending { it.value }
            .take(maxTerms)
            .map { it.key.replaceFirstChar { c -> c.uppercase() } }
    }

    /**
     * TextRank + TF-IDF Extractive Summarizer
     */
    fun summarizeSingle(text: String, length: SummaryLength): String {
        val sentences = splitSentences(text)
        if (sentences.isEmpty()) return text.trim()
        if (sentences.size <= length.minSentences) return sentences.joinToString(" ")

        val n = sentences.size
        val tokensPerSentence = sentences.map { tokenize(it).toSet() }

        // Build TF-IDF weight map
        val docFreq = mutableMapOf<String, Int>()
        tokensPerSentence.forEach { set ->
            set.forEach { word -> docFreq[word] = (docFreq[word] ?: 0) + 1 }
        }

        // Similarity matrix
        val sim = Array(n) { DoubleArray(n) }
        for (i in 0 until n) {
            for (j in i + 1 until n) {
                val a = tokensPerSentence[i]
                val b = tokensPerSentence[j]
                if (a.isEmpty() || b.isEmpty()) continue
                val overlap = a.intersect(b).sumOf { word ->
                    1.0 + ln((n + 1.0) / ((docFreq[word] ?: 1) + 1.0))
                }
                val norm = sqrt(a.size.toDouble()) * sqrt(b.size.toDouble())
                val weight = if (norm > 0.0) overlap / norm else 0.0
                sim[i][j] = weight
                sim[j][i] = weight
            }
        }

        // TextRank power iteration
        var scores = DoubleArray(n) { 1.0 }
        val damping = 0.85
        repeat(12) {
            val next = DoubleArray(n) { 1.0 - damping }
            for (i in 0 until n) {
                var sum = 0.0
                for (j in 0 until n) {
                    if (i == j) continue
                    val outSum = sim[j].sum()
                    if (outSum > 0.0) {
                        sum += (sim[j][i] / outSum) * scores[j]
                    }
                }
                next[i] += damping * sum
            }
            scores = next
        }

        // Domain salience boost (formulas, definitions, laws, position)
        val finalScores = DoubleArray(n) { i ->
            var boost = 1.0
            val lower = sentences[i].lowercase()
            if (formulaRegex.containsMatchIn(sentences[i])) boost += 0.35
            if (definitionMarkers.any { lower.contains(it) }) boost += 0.30
            if (lawMarkers.any { lower.contains(it) }) boost += 0.25
            if (i == 0) boost += 0.18
            scores[i] * boost
        }

        val targetCount = min(
            length.maxSentences,
            max(length.minSentences, (n * length.ratio).toInt())
        ).coerceAtMost(n)

        val selectedIndices = finalScores.indices
            .sortedByDescending { finalScores[it] }
            .take(targetCount)
            .sorted()

        return selectedIndices.joinToString(" ") { sentences[it] }
    }

    /**
     * Batch Summarizer for 1 to 50 notes simultaneously
     */
    fun summarizeBatch(notes: List<NoteEntity>, length: SummaryLength): BatchSummaryResult {
        val capped = notes.take(50)
        if (capped.isEmpty()) {
            return BatchSummaryResult(
                masterSheet = "",
                individualSummaries = emptyList(),
                totalNotesProcessed = 0,
                totalWordsReducedFrom = 0,
                totalWordsReducedTo = 0
            )
        }

        val individual = capped.map { note ->
            val summary = summarizeSingle(note.content, length)
            NoteSummaryItem(
                noteId = note.id,
                title = note.title,
                subject = note.subject,
                summary = summary,
                keyTerms = extractKeyTerms("${note.title} ${note.content}", 5)
            )
        }

        val combinedText = individual.joinToString("\n") { "${it.title}: ${it.summary}" }
        val masterLength = when (length) {
            SummaryLength.SHORT -> SummaryLength.MEDIUM
            SummaryLength.MEDIUM -> SummaryLength.DETAILED
            SummaryLength.DETAILED -> SummaryLength.DETAILED
        }
        val masterRanked = summarizeSingle(combinedText, masterLength)

        val headerLines = buildString {
            appendLine("MASTER STUDY SHEET (${capped.size} Notes Combined)")
            appendLine("Subjects: ${capped.map { it.subject }.distinct().joinToString(", ")}")
            appendLine()
            appendLine("Core Synthesis:")
            appendLine(masterRanked)
            appendLine()
            appendLine("Key Takeaways by Note:")
            individual.forEachIndexed { idx, item ->
                appendLine("${idx + 1}. [${item.subject}] ${item.title}")
                appendLine("   • ${item.summary}")
            }
        }.trim()

        val wordsFrom = capped.sumOf { it.content.split(Regex("\\s+")).size }
        val wordsTo = headerLines.split(Regex("\\s+")).size

        return BatchSummaryResult(
            masterSheet = headerLines,
            individualSummaries = individual,
            totalNotesProcessed = capped.size,
            totalWordsReducedFrom = wordsFrom,
            totalWordsReducedTo = wordsTo
        )
    }

    /**
     * Auto-Highlighter: detects Formulas, Definitions, Laws/Facts, and Dates/Figures
     */
    fun autoHighlightLine(line: String): List<HighlightedSegment> {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return emptyList()

        val lower = trimmed.lowercase()

        // First classify if line contains embedded formula segments
        val formulaMatches = formulaRegex.findAll(trimmed).toList()
        if (formulaMatches.isNotEmpty()) {
            val segments = mutableListOf<HighlightedSegment>()
            var cursor = 0
            for (match in formulaMatches) {
                if (match.range.first > cursor) {
                    val prefix = trimmed.substring(cursor, match.range.first)
                    segments += classifyPlainText(prefix, lower)
                }
                segments += HighlightedSegment(match.value, HighlightKind.FORMULA)
                cursor = match.range.last + 1
            }
            if (cursor < trimmed.length) {
                segments += classifyPlainText(trimmed.substring(cursor), lower)
            }
            return segments
        }

        // Check date/year inline highlights inside a sentence
        val dateMatches = dateYearRegex.findAll(trimmed).toList()
        if (dateMatches.isNotEmpty()) {
            val baseKind = baseSentenceKind(lower)
            val segments = mutableListOf<HighlightedSegment>()
            var cursor = 0
            for (match in dateMatches) {
                if (match.range.first > cursor) {
                    segments += HighlightedSegment(trimmed.substring(cursor, match.range.first), baseKind)
                }
                segments += HighlightedSegment(match.value, HighlightKind.DATE_FIGURE)
                cursor = match.range.last + 1
            }
            if (cursor < trimmed.length) {
                segments += HighlightedSegment(trimmed.substring(cursor), baseKind)
            }
            return segments
        }

        return listOf(HighlightedSegment(trimmed, baseSentenceKind(lower)))
    }

    private fun classifyPlainText(chunk: String, fullLower: String): HighlightedSegment {
        return HighlightedSegment(chunk, baseSentenceKind(fullLower))
    }

    private fun baseSentenceKind(lower: String): HighlightKind {
        return when {
            definitionMarkers.any { lower.contains(it) } -> HighlightKind.DEFINITION
            lawMarkers.any { lower.contains(it) } -> HighlightKind.FACT_LAW
            else -> HighlightKind.NORMAL
        }
    }

    /**
     * 4-Option MCQ Quiz Generator with plausible distractors and source explanations
     */
    fun generateMcqQuiz(notes: List<NoteEntity>, maxQuestions: Int = 10): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        val fallbackPool = listOf(
            "Constant Acceleration", "Conservation of Momentum", "Electromagnetic Induction",
            "Cellular Mitosis", "Thermodynamic Equilibrium", "Gravitational Potential",
            "Covalent Bonding", "Binary Complexity", "Spaced Repetition", "Fiscal Policy",
            "Isaac Newton", "Dmitri Mendeleev", "Rosalind Franklin", "Alan Turing",
            "1768", "1885", "1945", "1953", "9.8 m/s^2", "6.022 × 10^23"
        )

        val candidateTerms = notes.flatMap { extractKeyTerms(it.content, 8) }.distinct()

        for (note in notes) {
            val sentences = splitSentences(note.content)
            for (sentence in sentences) {
                if (questions.size >= maxQuestions) break
                val formulaMatch = formulaRegex.find(sentence)
                val yearMatch = Regex("""\b(1[0-9]{3}|20[0-9]{2})\b""").find(sentence)

                when {
                    formulaMatch != null -> {
                        val formula = formulaMatch.value.trim()
                        val parts = formula.split("=", "->")
                        if (parts.size == 2 && parts[0].trim().isNotEmpty() && parts[1].trim().length >= 2) {
                            val lhs = parts[0].trim()
                            val rhs = parts[1].trim()
                            val distractors = buildDistractors(
                                correct = rhs,
                                pool = listOf("m * v^2", "V / R", "2 * π * r", "0.5 * k * x^2", "n * R * T", "m * g / h") +
                                    candidateTerms,
                                count = 3
                            )
                            val options = (listOf(rhs) + distractors).shuffled()
                            questions += QuizQuestion(
                                id = questions.size + 1,
                                question = "In ${note.subject} (${note.title}), what does '$lhs' equal?",
                                options = options,
                                correctIndex = options.indexOf(rhs),
                                explanation = sentence,
                                sourceNoteTitle = note.title
                            )
                        }
                    }

                    yearMatch != null -> {
                        val year = yearMatch.value
                        val masked = sentence.replaceFirst(year, "____")
                        val yInt = year.toIntOrNull() ?: 1900
                        val distractors = listOf(
                            (yInt - 12).toString(),
                            (yInt + 8).toString(),
                            (yInt + 25).toString()
                        )
                        val options = (listOf(year) + distractors).shuffled()
                        questions += QuizQuestion(
                            id = questions.size + 1,
                            question = "Fill in the correct year from ${note.title}:\n\"$masked\"",
                            options = options,
                            correctIndex = options.indexOf(year),
                            explanation = sentence,
                            sourceNoteTitle = note.title
                        )
                    }

                    definitionMarkers.any { sentence.lowercase().contains(it) } -> {
                        val marker = definitionMarkers.first { sentence.lowercase().contains(it) }
                        val idx = sentence.lowercase().indexOf(marker)
                        val subjectPart = sentence.substring(0, idx).trim()
                        val predicatePart = sentence.substring(idx).trim()
                        if (subjectPart.length in 3..45 && predicatePart.length > 15) {
                            val distractors = buildDistractors(
                                correct = subjectPart,
                                pool = candidateTerms + fallbackPool,
                                count = 3
                            )
                            val options = (listOf(subjectPart) + distractors).shuffled()
                            questions += QuizQuestion(
                                id = questions.size + 1,
                                question = "Which concept $predicatePart",
                                options = options,
                                correctIndex = options.indexOf(subjectPart),
                                explanation = sentence,
                                sourceNoteTitle = note.title
                            )
                        }
                    }
                }
            }
        }

        // Fallback cloze questions if notes were short
        if (questions.isEmpty()) {
            for (note in notes.take(maxQuestions)) {
                val terms = extractKeyTerms(note.content, 4)
                val answer = terms.firstOrNull() ?: note.subject
                val firstSentence = splitSentences(note.content).firstOrNull() ?: note.content
                val masked = firstSentence.replace(answer, "____", ignoreCase = true)
                val distractors = buildDistractors(answer, fallbackPool + candidateTerms, 3)
                val options = (listOf(answer) + distractors).shuffled()
                questions += QuizQuestion(
                    id = questions.size + 1,
                    question = "Complete this study statement from ${note.title}:\n\"$masked\"",
                    options = options,
                    correctIndex = options.indexOf(answer),
                    explanation = firstSentence,
                    sourceNoteTitle = note.title
                )
            }
        }

        return questions.take(maxQuestions)
    }

    private fun buildDistractors(correct: String, pool: List<String>, count: Int): List<String> {
        val result = pool
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals(correct, ignoreCase = true) }
            .distinct()
            .shuffled()
            .take(count)
            .toMutableList()
        var filler = 1
        while (result.size < count) {
            result += "Concept Option ${filler++}"
        }
        return result
    }

    /**
     * Flashcard Generator from notes
     */
    fun generateFlashcards(notes: List<NoteEntity>): List<FlashcardEntity> {
        val cards = mutableListOf<FlashcardEntity>()
        for (note in notes) {
            val sentences = splitSentences(note.content)
            for (sentence in sentences) {
                val formulaMatch = formulaRegex.find(sentence)
                when {
                    formulaMatch != null -> {
                        val f = formulaMatch.value.trim()
                        val lhs = f.substringBefore("=").substringBefore("->").trim()
                        if (lhs.isNotEmpty()) {
                            cards += FlashcardEntity(
                                noteId = note.id,
                                subject = note.subject,
                                front = "Formula for $lhs (${note.title})",
                                back = f,
                                boxLevel = 1
                            )
                        }
                    }
                    definitionMarkers.any { sentence.lowercase().contains(it) } -> {
                        val marker = definitionMarkers.first { sentence.lowercase().contains(it) }
                        val idx = sentence.lowercase().indexOf(marker)
                        val term = sentence.substring(0, idx).trim()
                        if (term.length in 3..55) {
                            cards += FlashcardEntity(
                                noteId = note.id,
                                subject = note.subject,
                                front = "Define: $term",
                                back = sentence,
                                boxLevel = 1
                            )
                        }
                    }
                }
                if (cards.size >= 24) break
            }
            if (cards.isEmpty() && note.content.isNotBlank()) {
                cards += FlashcardEntity(
                    noteId = note.id,
                    subject = note.subject,
                    front = "Key Summary of ${note.title}",
                    back = summarizeSingle(note.content, SummaryLength.SHORT),
                    boxLevel = 1
                )
            }
        }
        return cards.distinctBy { it.front }.take(24)
    }

    fun applyLeitnerReview(card: FlashcardEntity, rating: ConfidenceRating): FlashcardEntity {
        val nextBox = when (rating) {
            ConfidenceRating.AGAIN -> 1
            ConfidenceRating.HARD -> max(1, card.boxLevel)
            ConfidenceRating.GOOD -> min(5, card.boxLevel + 1)
            ConfidenceRating.EASY -> min(5, card.boxLevel + 2)
        }
        val millisPerDay = 86_400_000L
        val nextDue = System.currentTimeMillis() + rating.intervalDays * millisPerDay
        return card.copy(boxLevel = nextBox, nextReviewAt = nextDue)
    }
}
