package com.example.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.AppLanguage
import com.example.data.model.PersonaId
import com.example.data.personas.Personas
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import kotlin.math.PI
import kotlin.math.sin

class AudioAndMusicEngine(context: Context) {

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _voiceEnergy = MutableStateFlow(0f)
    val voiceEnergy: StateFlow<Float> = _voiceEnergy.asStateFlow()

    private var lofiJob: Job? = null
    private var waveJob: Job? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isTtsReady = status == TextToSpeech.SUCCESS
            if (isTtsReady) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        _voiceEnergy.value = 0f
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        _voiceEnergy.value = 0f
                    }
                })
            }
        }
    }

    fun speak(
        text: String,
        personaId: PersonaId,
        language: AppLanguage,
        speedMultiplier: Float,
        scope: CoroutineScope
    ) {
        if (!isTtsReady || text.isBlank()) return
        val persona = Personas.get(personaId)
        val locale = when (language) {
            AppLanguage.EN -> Locale.US
            AppLanguage.HI -> Locale("hi", "IN")
            AppLanguage.NE -> Locale("ne", "NP")
        }

        val engine = tts ?: return
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (language == AppLanguage.NE) {
                engine.setLanguage(Locale("hi", "IN"))
            } else {
                engine.setLanguage(Locale.US)
            }
        }

        // Select closest matching female voice available on device
        runCatching {
            val voices = engine.voices ?: emptySet()
            val targetLang = engine.voice?.locale?.language ?: locale.language
            val femaleVoice = voices.firstOrNull { v ->
                v.locale.language == targetLang &&
                    (v.name.contains("female", ignoreCase = true) ||
                        v.name.contains("-f-", ignoreCase = true) ||
                        v.name.contains("sfg", ignoreCase = true) ||
                        v.name.contains("neural", ignoreCase = true))
            } ?: voices.firstOrNull { it.locale.language == targetLang }
            if (femaleVoice != null) engine.voice = femaleVoice
        }

        engine.setPitch(persona.pitch)
        engine.setSpeechRate((persona.rate * speedMultiplier).coerceIn(0.6f, 2.0f))

        val params = Bundle()
        val id = UUID.randomUUID().toString()
        _isSpeaking.value = true
        startWaveformPulse(scope)
        engine.speak(text.take(3800), TextToSpeech.QUEUE_FLUSH, params, id)
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
        _voiceEnergy.value = 0f
        waveJob?.cancel()
    }

    private fun startWaveformPulse(scope: CoroutineScope) {
        waveJob?.cancel()
        waveJob = scope.launch(Dispatchers.Default) {
            var phase = 0f
            while (isActive && _isSpeaking.value) {
                phase += 0.45f
                val pulse = ((sin(phase.toDouble()) * 0.4 + 0.6) * (0.65 + Math.random() * 0.35)).toFloat()
                _voiceEnergy.value = pulse.coerceIn(0.15f, 1f)
                delay(75)
            }
            _voiceEnergy.value = 0f
        }
    }

    fun setLofiMusic(enabled: Boolean, scope: CoroutineScope) {
        if (!enabled) {
            lofiJob?.cancel()
            lofiJob = null
            return
        }
        if (lofiJob?.isActive == true) return
        lofiJob = scope.launch(Dispatchers.IO) {
            val sampleRate = 22050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            // Warm ambient Lo-Fi chord progression (Fmaj7 - Em7 - Dm7 - Cmaj7)
            val chords = listOf(
                doubleArrayOf(174.61, 220.00, 261.63, 329.63),
                doubleArrayOf(164.81, 196.00, 246.94, 293.66),
                doubleArrayOf(146.83, 174.61, 220.00, 261.63),
                doubleArrayOf(130.81, 164.81, 196.00, 246.94)
            )
            val buffer = ShortArray(2048)
            var sampleCounter = 0L

            try {
                track.play()
                while (isActive) {
                    val chordIdx = ((sampleCounter / (sampleRate * 3)) % chords.size).toInt()
                    val chord = chords[chordIdx]
                    for (i in buffer.indices) {
                        val t = sampleCounter.toDouble() / sampleRate
                        val env = 0.75 + 0.25 * sin(2.0 * PI * 0.25 * t)
                        var sum = 0.0
                        for (freq in chord) {
                            sum += sin(2.0 * PI * freq * t)
                        }
                        val sample = (sum / chord.size) * env * 1400.0
                        buffer[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        sampleCounter++
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun playChime(success: Boolean, scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            val sampleRate = 22050
            val durationSamples = (sampleRate * 0.18).toInt()
            val buf = ShortArray(durationSamples)
            val f1 = if (success) 587.33 else 261.63
            val f2 = if (success) 880.0 else 220.0
            for (i in buf.indices) {
                val t = i.toDouble() / sampleRate
                val freq = if (i < durationSamples / 2) f1 else f2
                val decay = 1.0 - (i.toDouble() / durationSamples)
                buf[i] = (sin(2.0 * PI * freq * t) * decay * 4500.0).toInt().toShort()
            }
            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buf.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            }.getOrNull() ?: return@launch

            runCatching {
                track.write(buf, 0, buf.size)
                track.play()
                delay(220)
                track.release()
            }
        }
    }

    fun shutdown() {
        lofiJob?.cancel()
        waveJob?.cancel()
        tts?.stop()
        tts?.shutdown()
    }
}
