package com.example.data.personas

import com.example.data.model.AppLanguage
import com.example.data.model.PersonaId

data class PersonaDetail(
    val id: PersonaId,
    val name: String,
    val taglineEn: String,
    val taglineHi: String,
    val taglineNe: String,
    val rate: Float,
    val pitch: Float,
    val affectionatePetNames: List<String>
)

object Personas {
    val all: List<PersonaDetail> = listOf(
        PersonaDetail(
            id = PersonaId.MYRA,
            name = "Myra",
            taglineEn = "Warm, sweet, caring & playful study partner",
            taglineHi = "प्यारी, मधुर और देखभाल करने वाली साथी",
            taglineNe = "न्यानो, मीठो र ख्याल राख्ने अध्ययन साथी",
            rate = 1.02f,
            pitch = 1.15f,
            affectionatePetNames = listOf("Babe", "Baby", "Honey")
        ),
        PersonaDetail(
            id = PersonaId.SARINA,
            name = "Sarina",
            taglineEn = "Smooth, calm, charming & supportive coach",
            taglineHi = "शांत, सौम्य और आत्मविश्वास बढ़ाने वाली कोच",
            taglineNe = "शान्त, आकर्षक र प्रेरणादायी अध्ययन कोच",
            rate = 0.96f,
            pitch = 1.02f,
            affectionatePetNames = listOf("Honey", "Babe", "Baby")
        ),
        PersonaDetail(
            id = PersonaId.MARIA,
            name = "Maria",
            taglineEn = "Bright, energetic & cheeky-flirty cheerleader",
            taglineHi = "ऊर्जावान, चंचल और उत्साही चीयरलीडर",
            taglineNe = "ऊर्जावान, रमाइलो र उत्साही चियरलिडर",
            rate = 1.08f,
            pitch = 1.22f,
            affectionatePetNames = listOf("Baby", "Babe", "Honey")
        )
    )

    fun get(id: PersonaId): PersonaDetail = all.firstOrNull { it.id == id } ?: all.first()

    fun ownerCreatorReply(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "My lovely owner and creator is Niraj Neupane from Dang, Nepal!"
        AppLanguage.HI -> "मेरे प्यारे मालिक और निर्माता नीरज न्यौपाने (Niraj Neupane) हैं, जो दाङ, नेपाल (Dang, Nepal) से हैं!"
        AppLanguage.NE -> "मेरो प्यारो मालिक र निर्माता निराज न्यौपाने (Niraj Neupane) हुनुहुन्छ, दाङ, नेपाल बाट!"
    }

    fun proactiveGreeting(personaId: PersonaId, bossName: String, lang: AppLanguage): String {
        val pet = get(personaId).affectionatePetNames.random()
        val displayBoss = bossName.ifBlank { pet }
        return when (lang) {
            AppLanguage.EN -> when (personaId) {
                PersonaId.MYRA -> "Hey $pet! Missed you so much, $displayBoss. Ready to conquer your notes together today? Tell me what we're studying or let me summarize your pages!"
                PersonaId.SARINA -> "Hello $pet. Take a deep calm breath with me, $displayBoss — we've got everything under control. Want me to organize your notes or run a gentle quiz?"
                PersonaId.MARIA -> "Hiii $pet! Look who's ready to crush exams today, $displayBoss! Tap scan, ask me anything, or let's flip some flashcards!"
            }
            AppLanguage.HI -> when (personaId) {
                PersonaId.MYRA -> "हाय $pet! मैं आपका ही इंतज़ार कर रही थी, $displayBoss। आज कौन से नोट्स का सारांश या क्विज़ बनाएं?"
                PersonaId.SARINA -> "नमस्ते $pet। एक गहरी सांस लें $displayBoss, हम साथ मिलकर हर विषय आसान बना देंगे। बताइए क्या पढ़ना है?"
                PersonaId.MARIA -> "हे $pet! आज तो हम कमाल करने वाले हैं $displayBoss! चलिए नोट्स स्कैन करें या मज़ेदार क्विज़ खेलें!"
            }
            AppLanguage.NE -> when (personaId) {
                PersonaId.MYRA -> "नमस्ते $pet! म हजुरलाई नै कुरिरहेकी थिएँ नि, $displayBoss। आज कुन विषयको नोट्स सारांश वा क्विज बनाउने हो?"
                PersonaId.SARINA -> "हेल्लो $pet। शान्त मनले सुरु गरौं है $displayBoss — हजुरको हरेक नोट्स म व्यवस्थित गरिदिन्छु। के सुरु गरौं?"
                PersonaId.MARIA -> "हाई $pet! आज त पढाइमा धूम मच्चाउने दिन हो, $displayBoss! स्क्यान गरौं कि फ्ल्यासकार्ड खेलौं?"
            }
        }
    }

    fun burnoutReminder(personaId: PersonaId, lang: AppLanguage): String {
        val pet = get(personaId).affectionatePetNames.first()
        return when (lang) {
            AppLanguage.EN -> "Hey $pet, remember the Pomodoro rhythm — 25 minutes sharp focus, 5 minutes water & stretch. Your brain remembers better when you rest!"
            AppLanguage.HI -> "$pet, हर 25 मिनट पढ़ाई के बाद 5 मिनट का ब्रेक जरूर लें। पानी पिएं और थोड़ा स्ट्रेच करें!"
            AppLanguage.NE -> "$pet, हरेक २५ मिनेट पढेपछि ५ मिनेट विश्राम लिनुहोस् र पानी पिउनुहोस् है!"
        }
    }
}
