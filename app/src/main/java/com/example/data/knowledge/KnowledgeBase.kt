package com.example.data.knowledge

import com.example.data.model.ImportedKnowledgePack
import com.example.data.model.KnowledgeEntry
import kotlinx.serialization.json.Json

object KnowledgeBase {
    private val jsonParser = Json { ignoreUnknownKeys = true; isLenient = true }

    val builtInEntries: List<KnowledgeEntry> = listOf(
        KnowledgeEntry(
            subject = "Physics",
            title = "Laws of Motion & Kinematics",
            content = "Newton's First Law (Law of Inertia) states that an object remains at rest or in uniform motion unless acted upon by a net external force. Newton's Second Law defines force as the rate of change of momentum: F = m * a. Newton's Third Law states every action has an equal and opposite reaction. Kinetic energy is the energy of motion, defined as KE = 0.5 * m * v^2. Potential energy near Earth is PE = m * g * h where g = 9.8 m/s^2.",
            formulas = listOf("F = m * a", "v = u + a * t", "s = u * t + 0.5 * a * t^2", "KE = 0.5 * m * v^2", "PE = m * g * h"),
            tags = listOf("Newton", "Force", "Energy", "Kinematics")
        ),
        KnowledgeEntry(
            subject = "Physics",
            title = "Electricity, Ohm's Law & Circuits",
            content = "Ohm's Law states that the electric current through a conductor between two points is directly proportional to the voltage across the two points at constant temperature. Electrical power is the rate of electrical energy transfer: P = V * I. Resistors in series add directly: R_total = R1 + R2. In 1827, Georg Simon Ohm published his landmark treatise on electrical circuits.",
            formulas = listOf("V = I * R", "P = V * I = I^2 * R", "R_series = R1 + R2", "1/R_parallel = 1/R1 + 1/R2"),
            tags = listOf("Ohm", "Voltage", "Current", "Circuits")
        ),
        KnowledgeEntry(
            subject = "Mathematics",
            title = "Quadratic Equations & Calculus Basics",
            content = "A quadratic equation has the standard form a*x^2 + b*x + c = 0 where a != 0. The discriminant D = b^2 - 4*a*c determines the nature of roots. The derivative represents the instantaneous rate of change of a function f(x). The Fundamental Theorem of Calculus links differentiation and integration, established rigorously in the 17th century by Isaac Newton and Gottfried Leibniz.",
            formulas = listOf("x = (-b ± sqrt(b^2 - 4ac)) / (2a)", "d/dx (x^n) = n * x^(n-1)", "∫ x^n dx = x^(n+1)/(n+1) + C"),
            tags = listOf("Algebra", "Calculus", "Derivatives", "Integrals")
        ),
        KnowledgeEntry(
            subject = "Mathematics",
            title = "Trigonometry & Geometry Essentials",
            content = "The Pythagorean Theorem states that in a right-angled triangle, the square of the hypotenuse equals the sum of squares of the other two sides: a^2 + b^2 = c^2. Fundamental trigonometric identity: sin^2(θ) + cos^2(θ) = 1. Area of a circle is A = π * r^2 and circumference is C = 2 * π * r.",
            formulas = listOf("a^2 + b^2 = c^2", "sin^2(θ) + cos^2(θ) = 1", "A = π * r^2", "tan(θ) = sin(θ)/cos(θ)"),
            tags = listOf("Trigonometry", "Geometry", "Pythagoras")
        ),
        KnowledgeEntry(
            subject = "Chemistry",
            title = "Atomic Structure, Mole Concept & Gas Laws",
            content = "Avogadro's Constant equals 6.022 × 10^23 particles per mole. One mole of any substance contains Avogadro's number of entities. The Ideal Gas Law relates pressure, volume, moles, and temperature: P * V = n * R * T. pH measures acidity on a logarithmic scale: pH = -log10[H+]. In 1869, Dmitri Mendeleev arranged the Periodic Table by atomic weights and recurring properties.",
            formulas = listOf("n = mass / molar_mass", "P * V = n * R * T", "pH = -log10[H+]", "N_A = 6.022e23 mol^-1"),
            tags = listOf("Mole", "Ideal Gas", "pH", "Periodic Table")
        ),
        KnowledgeEntry(
            subject = "Biology",
            title = "Cell Biology, DNA & Photosynthesis",
            content = "Mitochondria are known as the powerhouse of the cell because they synthesize ATP through cellular respiration. Photosynthesis converts light energy, water, and carbon dioxide into glucose and oxygen inside chloroplasts. DNA replication is semi-conservative; in 1953, James Watson and Francis Crick published the double-helix DNA structure based on Rosalind Franklin's X-ray diffraction data.",
            formulas = listOf("6CO2 + 6H2O + light -> C6H12O6 + 6O2", "C6H12O6 + 6O2 -> 6CO2 + 6H2O + ATP"),
            tags = listOf("Cell", "Mitochondria", "DNA", "Photosynthesis")
        ),
        KnowledgeEntry(
            subject = "Computer Science",
            title = "Algorithms, Big-O & Data Structures",
            content = "Big-O notation describes the upper bound of an algorithm's time or space complexity as input size n grows. Binary Search operates on sorted arrays in O(log n) time by halving the search interval each step. Hash tables provide average O(1) lookup. Dijkstra's Algorithm finds shortest paths in weighted graphs with non-negative edges. Alan Turing formalized computability in 1936.",
            formulas = listOf("Binary Search = O(log n)", "Merge Sort = O(n log n)", "Hash Lookup = O(1) avg"),
            tags = listOf("Algorithms", "Big-O", "Graphs", "Turing")
        ),
        KnowledgeEntry(
            subject = "History",
            title = "World Civilizations & Modern Milestones",
            content = "The Industrial Revolution began in Britain around 1760, shifting economies from agrarian handcraft to mechanized factory production. In 1789, the French Revolution proclaimed universal rights of citizens. The United Nations was founded on October 24, 1945 to promote international peace. In Nepal, the unification campaign led by King Prithvi Narayan Shah culminated in 1768.",
            formulas = listOf("1760: Industrial Revolution", "1768: Unification of Nepal", "1945: UN Founded"),
            tags = listOf("History", "Nepal", "Revolutions", "UN")
        ),
        KnowledgeEntry(
            subject = "Geography",
            title = "Earth Systems, Himalayas & Nepal Geography",
            content = "Plate tectonics describes the movement of Earth's lithospheric plates; the collision of the Indian and Eurasian plates formed the Himalayas. Mount Everest (Sagarmatha) stands at 8,848.86 meters, the highest peak on Earth. Dang Valley in Lumbini Province, western Nepal, is one of the largest inner Terai valleys in Asia, bordered by the Mahabharat and Siwalik ranges.",
            formulas = listOf("Mount Everest = 8,848.86 m", "Earth Radius ≈ 6,371 km"),
            tags = listOf("Geography", "Himalayas", "Dang", "Tectonics")
        ),
        KnowledgeEntry(
            subject = "Economics",
            title = "Supply, Demand & Macroeconomics",
            content = "The Law of Demand states that, ceteris paribus, as price increases, quantity demanded decreases. Market equilibrium occurs where quantity demanded equals quantity supplied. Gross Domestic Product (GDP) measures total market value of final goods and services produced within a country: GDP = C + I + G + (X - M). Inflation erodes purchasing power over time.",
            formulas = listOf("GDP = C + I + G + (X - M)", "Profit = Total Revenue - Total Cost"),
            tags = listOf("Supply", "Demand", "GDP", "Inflation")
        ),
        KnowledgeEntry(
            subject = "Psychology",
            title = "Memory, Spaced Repetition & Focus",
            content = "Hermann Ebbinghaus discovered the Forgetting Curve in 1885, showing memory decays exponentially without review. Spaced repetition interrupts forgetting by scheduling reviews at expanding intervals (1, 3, 7, 21 days). Active recall—testing yourself via flashcards and MCQs—creates stronger neural pathways than passive rereading. The Pomodoro Technique pairs 25-minute deep focus blocks with 5-minute restorative breaks.",
            formulas = listOf("Retention = Active Recall + Spaced Repetition", "Pomodoro = 25m focus + 5m rest"),
            tags = listOf("Memory", "Ebbinghaus", "Active Recall", "Pomodoro")
        ),
        KnowledgeEntry(
            subject = "Grammar & Study Skills",
            title = "Academic Writing & Cornell Note Method",
            content = "Active voice places the subject performing the action first, creating clear and concise academic prose. The Cornell Note-Taking System divides a page into three zones: main notes on the right, cue questions/keywords on the left, and a 3-sentence synthesis summary at the bottom.SQ3R stands for Survey, Question, Read, Recite, and Review.",
            formulas = listOf("SQ3R = Survey, Question, Read, Recite, Review"),
            tags = listOf("Grammar", "Cornell", "Writing", "Study Skills")
        )
    )

    val subjects: List<String> = builtInEntries.map { it.subject }.distinct()

    fun search(query: String, allEntries: List<KnowledgeEntry>): List<KnowledgeEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allEntries
        return allEntries.filter { entry ->
            entry.title.lowercase().contains(q) ||
                entry.subject.lowercase().contains(q) ||
                entry.content.lowercase().contains(q) ||
                entry.formulas.any { it.lowercase().contains(q) } ||
                entry.tags.any { it.lowercase().contains(q) }
        }
    }

    fun parseJsonPack(rawJson: String): List<KnowledgeEntry> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return emptyList()
        return try {
            val pack = if (trimmed.startsWith("[")) {
                ImportedKnowledgePack(jsonParser.decodeFromString(trimmed))
            } else {
                jsonParser.decodeFromString<ImportedKnowledgePack>(trimmed)
            }
            pack.entries.filter { it.title.isNotBlank() && it.content.isNotBlank() }.map {
                KnowledgeEntry(
                    subject = it.subject.ifBlank { "General" },
                    title = it.title,
                    content = it.content,
                    formulas = it.formulas,
                    tags = it.tags
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
