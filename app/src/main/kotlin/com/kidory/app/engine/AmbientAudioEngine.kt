package com.kidory.app.engine

import android.content.Context
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.kidory.app.domain.model.AmbientMood
import com.kidory.app.domain.model.SleepTimerOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Dual-deck Media3 ExoPlayer ambient controller with 1800ms equal-power crossfades,
 * smart -4 dB narration voice ducking, sleep timer with 10s linear fade, and LoudnessEnhancer.
 */
class AmbientAudioEngine(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var deckA: ExoPlayer? = null
    private var deckB: ExoPlayer? = null
    private var enhancerA: LoudnessEnhancer? = null
    private var enhancerB: LoudnessEnhancer? = null
    private var activeIsA = true
    private var fadeJob: Job? = null
    private var sleepJob: Job? = null

    private var targetVolume = 0.55f
    private var muted = false
    private var ducked = false
    private var sleepFadeMultiplier = 1f
    private var wantPlaying = false
    private var activeMood: AmbientMood? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentMood = MutableStateFlow<AmbientMood?>(null)
    val currentMood: StateFlow<AmbientMood?> = _currentMood.asStateFlow()

    private val _sleepOption = MutableStateFlow(SleepTimerOption.OFF)
    val sleepOption: StateFlow<SleepTimerOption> = _sleepOption.asStateFlow()

    private val _sleepSecondsRemaining = MutableStateFlow<Int?>(null)
    val sleepSecondsRemaining: StateFlow<Int?> = _sleepSecondsRemaining.asStateFlow()

    var onSleepTimerExpired: (() -> Unit)? = null

    private fun effectiveVolume(): Float {
        if (muted) return 0f
        val duckGain = if (ducked) DUCK_MULTIPLIER else 1f
        return (targetVolume * duckGain * sleepFadeMultiplier).coerceIn(0f, 1f)
    }

    fun setNarrationDucking(isSpeaking: Boolean) {
        if (ducked == isSpeaking) return
        ducked = isSpeaking
        if (fadeJob?.isActive != true) {
            currentActivePlayer()?.volume = effectiveVolume()
        }
    }

    fun setVolumeAndMute(volume: Float, isMuted: Boolean) {
        targetVolume = volume.coerceIn(0f, 1f)
        muted = isMuted
        if (fadeJob?.isActive != true) {
            currentActivePlayer()?.volume = effectiveVolume()
        }
        if (muted) {
            pauseInternal()
        } else if (wantPlaying && activeMood != null && !_isPlaying.value) {
            currentActivePlayer()?.play()
            _isPlaying.value = true
        }
    }

    fun setSleepTimer(option: SleepTimerOption) {
        sleepJob?.cancel()
        _sleepOption.value = option
        sleepFadeMultiplier = 1f
        if (option == SleepTimerOption.OFF || option == SleepTimerOption.END_OF_CHAPTER) {
            _sleepSecondsRemaining.value = null
            if (fadeJob?.isActive != true) currentActivePlayer()?.volume = effectiveVolume()
            return
        }
        val totalSeconds = (option.minutes ?: return) * 60
        _sleepSecondsRemaining.value = totalSeconds
        sleepJob = scope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1_000L)
                remaining--
                _sleepSecondsRemaining.value = remaining
                if (remaining in 1..10) {
                    sleepFadeMultiplier = remaining / 10f
                    currentActivePlayer()?.volume = effectiveVolume()
                }
            }
            sleepFadeMultiplier = 1f
            _sleepSecondsRemaining.value = null
            _sleepOption.value = SleepTimerOption.OFF
            stop()
            onSleepTimerExpired?.invoke()
        }
    }

    fun notifyChapterEnded() {
        if (_sleepOption.value == SleepTimerOption.END_OF_CHAPTER) {
            _sleepOption.value = SleepTimerOption.OFF
            stop()
            onSleepTimerExpired?.invoke()
        }
    }

    fun playMood(mood: AmbientMood, crossfadeMs: Long = 1_800L) {
        wantPlaying = true
        _currentMood.value = mood

        if (activeMood == mood && _isPlaying.value && !muted) return
        if (muted) {
            activeMood = mood
            _isPlaying.value = false
            return
        }

        ensurePlayers()
        val sameMoodPaused = activeMood == mood && currentActivePlayer()?.playbackState == Player.STATE_READY
        if (sameMoodPaused) {
            currentActivePlayer()?.apply {
                volume = effectiveVolume()
                play()
            }
            _isPlaying.value = true
            return
        }

        activeMood = mood
        fadeJob?.cancel()
        fadeJob = scope.launch {
            val wavFile = withContext(Dispatchers.IO) {
                AmbientSynth.writeWavIfMissing(mood, context.cacheDir)
            }
            if (activeMood != mood || muted || !wantPlaying) return@launch

            val outgoing = currentActivePlayer()
            activeIsA = !activeIsA
            val incoming = currentActivePlayer() ?: return@launch

            incoming.stop()
            incoming.setMediaItem(MediaItem.fromUri(Uri.fromFile(wavFile)))
            incoming.repeatMode = Player.REPEAT_MODE_ONE
            incoming.volume = 0f
            incoming.prepare()
            incoming.play()
            attachLoudnessNormalization(incoming, activeIsA)
            _isPlaying.value = true

            val steps = 30
            val stepMs = (crossfadeMs / steps).coerceAtLeast(16L)
            for (step in 1..steps) {
                val (outGain, inGain) = AmbientSynth.equalPowerGains(step.toFloat() / steps)
                val target = effectiveVolume()
                incoming.volume = inGain * target
                if (outgoing?.isPlaying == true) outgoing.volume = outGain * target
                delay(stepMs)
            }
            incoming.volume = effectiveVolume()
            outgoing?.pause()
            outgoing?.volume = 0f
        }
    }

    fun stop() {
        wantPlaying = false
        fadeJob?.cancel()
        fadeJob = scope.launch {
            val active = currentActivePlayer()
            val startVol = active?.volume ?: 0f
            if (active?.isPlaying == true && startVol > 0.01f) {
                for (step in 1..10) {
                    active.volume = startVol * (1f - step / 10f)
                    delay(28L)
                }
            }
            pauseInternal()
        }
    }

    fun onHostPause() {
        fadeJob?.cancel()
        deckA?.pause()
        deckB?.pause()
        _isPlaying.value = false
    }

    fun onHostResume() {
        if (wantPlaying && !muted && activeMood != null) {
            currentActivePlayer()?.apply {
                volume = effectiveVolume()
                play()
            }
            _isPlaying.value = true
        }
    }

    fun release() {
        fadeJob?.cancel()
        sleepJob?.cancel()
        enhancerA?.release()
        enhancerB?.release()
        deckA?.release()
        deckB?.release()
        enhancerA = null
        enhancerB = null
        deckA = null
        deckB = null
        _isPlaying.value = false
        scope.cancel()
    }

    private fun pauseInternal() {
        deckA?.pause()
        deckB?.pause()
        _isPlaying.value = false
    }

    private fun currentActivePlayer(): ExoPlayer? = if (activeIsA) deckA else deckB

    private fun ensurePlayers() {
        if (deckA != null && deckB != null) return
        val attrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()
        deckA = ExoPlayer.Builder(context).setAudioAttributes(attrs, true).build()
        deckB = ExoPlayer.Builder(context).setAudioAttributes(attrs, true).build()
    }

    private fun attachLoudnessNormalization(player: ExoPlayer, isDeckA: Boolean) {
        runCatching {
            val sessionId = player.audioSessionId
            if (sessionId == C.AUDIO_SESSION_ID_UNSET || sessionId <= 0) return
            val existing = if (isDeckA) enhancerA else enhancerB
            existing?.release()
            val enhancer = LoudnessEnhancer(sessionId).apply {
                setTargetGain(200)
                enabled = true
            }
            if (isDeckA) enhancerA = enhancer else enhancerB = enhancer
        }
    }

    companion object {
        private const val DUCK_MULTIPLIER = 0.63f // ~ -4 dB ducking during narration
    }
}
