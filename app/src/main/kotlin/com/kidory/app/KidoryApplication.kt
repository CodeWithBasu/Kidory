package com.kidory.app

import android.app.Application
import com.kidory.app.data.StoryRepository
import com.kidory.app.data.local.KeyStorePrefs
import com.kidory.app.data.local.KidoryDatabase
import com.kidory.app.data.pack.StoryPackLoader
import com.kidory.app.engine.AmbientAudioEngine
import com.kidory.app.engine.HapticEngine
import com.kidory.app.engine.NarrationEngine

/** Lightweight manual DI container wiring offline storage, dual-track audio, narration ducking, and haptics. */
class KidoryApplication : Application() {
    lateinit var repository: StoryRepository
        private set
    lateinit var audioEngine: AmbientAudioEngine
        private set
    lateinit var narrationEngine: NarrationEngine
        private set
    lateinit var hapticEngine: HapticEngine
        private set

    override fun onCreate() {
        super.onCreate()
        val db = KidoryDatabase.getInstance(this)
        val prefs = KeyStorePrefs(this)
        val packLoader = StoryPackLoader(this)
        repository = StoryRepository(packLoader, db.dao(), prefs)
        audioEngine = AmbientAudioEngine(this)
        narrationEngine = NarrationEngine(this) { speaking ->
            audioEngine.setNarrationDucking(speaking)
        }
        audioEngine.onSleepTimerExpired = {
            narrationEngine.stop()
        }
        hapticEngine = HapticEngine(this).apply {
            enabled = prefs.settings.value.hapticsEnabled
            bedtimeSilent = prefs.settings.value.bedtimeMode
        }
    }
}
