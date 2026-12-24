package com.kidory.app.engine

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.kidory.app.domain.model.StoryBeat
import com.kidory.app.domain.model.StoryLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Zero-bloat read-aloud narration engine powered by Android TextToSpeech.
 * Tracks active beat index for real-time highlight glow and drives AmbientAudioEngine ducking.
 */
class NarrationEngine(
    context: Context,
    private val onSpeakingChanged: (Boolean) -> Unit,
) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = runCatching { TextToSpeech(context.applicationContext, this) }.getOrNull()
    private var ready = false

    private var queueBeats: List<StoryBeat> = emptyList()
    private var queueLang: StoryLanguage = StoryLanguage.EN
    private var queueIndex = 0
    private var narrationVolume = 0.85f
    private var speechRate = 0.92f
    private var pendingStart = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeBeatIndex = MutableStateFlow<Int?>(null)
    val activeBeatIndex: StateFlow<Int?> = _activeBeatIndex.asStateFlow()

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (!ready) return
        tts?.setSpeechRate(speechRate)
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
                onSpeakingChanged(true)
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId == null || !_isSpeaking.value) return
                val next = queueIndex + 1
                if (next < queueBeats.size) {
                    queueIndex = next
                    speakCurrentBeat()
                } else {
                    stopInternal()
                }
            }

            @Deprecated("Deprecated in Android API")
            override fun onError(utteranceId: String?) {
                stopInternal()
            }
        })
        if (pendingStart && queueBeats.isNotEmpty()) {
            pendingStart = false
            speakCurrentBeat()
        }
    }

    fun setVolume(volume: Float) {
        narrationVolume = volume.coerceIn(0f, 1f)
    }

    fun setSpeed(speed: Float) {
        speechRate = speed.coerceIn(0.75f, 1.50f)
        tts?.setSpeechRate(speechRate)
        if (_isSpeaking.value && ready) {
            speakCurrentBeat()
        }
    }

    fun start(beats: List<StoryBeat>, language: StoryLanguage, startBeatIndex: Int = 0) {
        if (beats.isEmpty()) return
        queueBeats = beats
        queueLang = language
        queueIndex = startBeatIndex.coerceIn(0, beats.lastIndex)
        if (!ready) {
            pendingStart = true
            _isSpeaking.value = true
            _activeBeatIndex.value = queueIndex
            onSpeakingChanged(true)
            return
        }
        speakCurrentBeat()
    }

    fun skipDelta(delta: Int) {
        if (queueBeats.isEmpty()) return
        queueIndex = (queueIndex + delta).coerceIn(0, queueBeats.lastIndex)
        if (_isSpeaking.value) speakCurrentBeat() else _activeBeatIndex.value = queueIndex
    }

    fun stop() {
        pendingStart = false
        tts?.stop()
        stopInternal()
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
    }

    private fun speakCurrentBeat() {
        val beat = queueBeats.getOrNull(queueIndex) ?: return stopInternal()
        _activeBeatIndex.value = queueIndex
        _isSpeaking.value = true
        onSpeakingChanged(true)

        val locale = Locale.forLanguageTag(queueLang.bcp47)
        val availability = tts?.isLanguageAvailable(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
        tts?.language = if (availability >= TextToSpeech.LANG_AVAILABLE) locale else Locale.US

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, narrationVolume)
        }
        tts?.speak(
            beat.text.resolve(queueLang),
            TextToSpeech.QUEUE_FLUSH,
            params,
            "kidory_beat_${beat.id}_$queueIndex",
        )
    }

    private fun stopInternal() {
        _isSpeaking.value = false
        _activeBeatIndex.value = null
        onSpeakingChanged(false)
    }
}
