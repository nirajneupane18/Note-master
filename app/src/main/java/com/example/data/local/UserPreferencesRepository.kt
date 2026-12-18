package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.PaperStyle
import com.example.data.model.PersonaId
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.noteMasterDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "note_master_prefs"
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val BOSS_NAME = stringPreferencesKey("boss_name")
        val ONBOARDED = booleanPreferencesKey("has_completed_onboarding")
        val SEEDED = booleanPreferencesKey("has_seeded_starter")
        val LANGUAGE = stringPreferencesKey("app_language")
        val PERSONA = stringPreferencesKey("assistant_persona")
        val PAPER_STYLE = stringPreferencesKey("default_paper_style")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val LOFI_MUSIC = booleanPreferencesKey("lofi_music_enabled")
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key_plugin")
    }

    val preferencesFlow: Flow<UserPreferences> = context.noteMasterDataStore.data.map { prefs ->
        UserPreferences(
            bossName = prefs[Keys.BOSS_NAME] ?: "",
            hasCompletedOnboarding = prefs[Keys.ONBOARDED] ?: false,
            language = AppLanguage.entries.firstOrNull { it.code == prefs[Keys.LANGUAGE] } ?: AppLanguage.EN,
            persona = PersonaId.entries.firstOrNull { it.id == prefs[Keys.PERSONA] } ?: PersonaId.MYRA,
            defaultPaperStyle = PaperStyle.entries.firstOrNull { it.id == prefs[Keys.PAPER_STYLE] }
                ?: PaperStyle.WHITE_PRINT,
            ttsSpeed = prefs[Keys.TTS_SPEED] ?: 1.0f,
            lofiMusicEnabled = prefs[Keys.LOFI_MUSIC] ?: false,
            geminiApiKey = prefs[Keys.GEMINI_API_KEY] ?: ""
        )
    }

    val hasSeededStarter: Flow<Boolean> = context.noteMasterDataStore.data.map { prefs ->
        prefs[Keys.SEEDED] ?: false
    }

    suspend fun saveBossNameOnce(name: String) {
        context.noteMasterDataStore.edit { prefs ->
            if (!(prefs[Keys.ONBOARDED] ?: false)) {
                prefs[Keys.BOSS_NAME] = name.trim()
                prefs[Keys.ONBOARDED] = true
            }
        }
    }

    suspend fun markStarterSeeded() {
        context.noteMasterDataStore.edit { prefs ->
            prefs[Keys.SEEDED] = true
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.noteMasterDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setPersona(persona: PersonaId) {
        context.noteMasterDataStore.edit { it[Keys.PERSONA] = persona.id }
    }

    suspend fun setDefaultPaperStyle(style: PaperStyle) {
        context.noteMasterDataStore.edit { it[Keys.PAPER_STYLE] = style.id }
    }

    suspend fun setTtsSpeed(speed: Float) {
        context.noteMasterDataStore.edit { it[Keys.TTS_SPEED] = speed.coerceIn(0.75f, 1.75f) }
    }

    suspend fun setLofiMusicEnabled(enabled: Boolean) {
        context.noteMasterDataStore.edit { it[Keys.LOFI_MUSIC] = enabled }
    }

    suspend fun setGeminiApiKey(key: String) {
        context.noteMasterDataStore.edit { it[Keys.GEMINI_API_KEY] = key.trim() }
    }
}
