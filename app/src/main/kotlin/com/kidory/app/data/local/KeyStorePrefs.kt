package com.kidory.app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.kidory.app.domain.model.AgeWorld
import com.kidory.app.domain.model.ReaderSettings
import com.kidory.app.domain.model.ReadingTheme
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.domain.model.TextAlignMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
private data class StoredPrefs(
    val theme: String = ReadingTheme.DAYLIGHT.name,
    val followSystemTheme: Boolean = true,
    val fontSizeSp: Int = 18,
    val brightness: Float = 0.92f,
    val textAlign: String = TextAlignMode.START.name,
    val ambientVolume: Float = 0.55f,
    val narrationVolume: Float = 0.85f,
    val narrationSpeed: Float = 0.92f,
    val ambientMuted: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val onboardingDone: Boolean = false,
    val preferredWorld: String = AgeWorld.MYTHIC_EPICS.name,
    val activeLanguage: String = StoryLanguage.EN.name,
    val preferredLanguages: Set<String> = setOf(StoryLanguage.EN.name, StoryLanguage.HI.name),
    val kidModeEnabled: Boolean = false,
    val beatByBeatMode: Boolean = false,
    val coReadingMode: Boolean = false,
    val reducedMotion: Boolean = false,
    val bedtimeMode: Boolean = false,
)

class KeyStorePrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<ReaderSettings> = _settings.asStateFlow()

    fun update(transform: (ReaderSettings) -> ReaderSettings) {
        val next = transform(_settings.value).let { s ->
            s.copy(
                fontSizeSp = s.fontSizeSp.coerceIn(15, 26),
                brightness = s.brightness.coerceIn(0.25f, 1f),
                ambientVolume = s.ambientVolume.coerceIn(0f, 1f),
                narrationVolume = s.narrationVolume.coerceIn(0f, 1f),
                narrationSpeed = s.narrationSpeed.coerceIn(0.75f, 1.50f),
                preferredLanguages = s.preferredLanguages.ifEmpty { setOf(StoryLanguage.EN) },
            )
        }
        _settings.value = next
        val blob = json.encodeToString(
            StoredPrefs(
                theme = next.theme.name,
                followSystemTheme = next.followSystemTheme,
                fontSizeSp = next.fontSizeSp,
                brightness = next.brightness,
                textAlign = next.textAlign.name,
                ambientVolume = next.ambientVolume,
                narrationVolume = next.narrationVolume,
                narrationSpeed = next.narrationSpeed,
                ambientMuted = next.ambientMuted,
                hapticsEnabled = next.hapticsEnabled,
                onboardingDone = next.onboardingDone,
                preferredWorld = next.preferredWorld.name,
                activeLanguage = next.activeLanguage.name,
                preferredLanguages = next.preferredLanguages.map { it.name }.toSet(),
                kidModeEnabled = next.kidModeEnabled,
                beatByBeatMode = next.beatByBeatMode,
                coReadingMode = next.coReadingMode,
                reducedMotion = next.reducedMotion,
                bedtimeMode = next.bedtimeMode,
            ),
        )
        val encrypted = KeyStoreCrypto.encrypt(blob)
        if (encrypted.isNotEmpty()) {
            prefs.edit().putString(KEY_SETTINGS, encrypted).apply()
        }
    }

    private fun loadSettings(): ReaderSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return ReaderSettings()
        val decrypted = KeyStoreCrypto.decrypt(raw)
        if (decrypted.isEmpty()) return ReaderSettings()
        return runCatching {
            val dto = json.decodeFromString<StoredPrefs>(decrypted)
            val languages = dto.preferredLanguages.mapNotNull { name ->
                StoryLanguage.entries.firstOrNull { it.name == name }
            }.toSet().ifEmpty { setOf(StoryLanguage.EN) }
            ReaderSettings(
                theme = ReadingTheme.entries.firstOrNull { it.name == dto.theme } ?: ReadingTheme.DAYLIGHT,
                followSystemTheme = dto.followSystemTheme,
                fontSizeSp = dto.fontSizeSp.coerceIn(15, 26),
                brightness = dto.brightness.coerceIn(0.25f, 1f),
                textAlign = TextAlignMode.entries.firstOrNull { it.name == dto.textAlign } ?: TextAlignMode.START,
                ambientVolume = dto.ambientVolume.coerceIn(0f, 1f),
                narrationVolume = dto.narrationVolume.coerceIn(0f, 1f),
                narrationSpeed = dto.narrationSpeed.coerceIn(0.75f, 1.50f),
                ambientMuted = dto.ambientMuted,
                hapticsEnabled = dto.hapticsEnabled,
                onboardingDone = dto.onboardingDone,
                preferredWorld = AgeWorld.entries.firstOrNull { it.name == dto.preferredWorld } ?: AgeWorld.MYTHIC_EPICS,
                activeLanguage = StoryLanguage.entries.firstOrNull { it.name == dto.activeLanguage } ?: StoryLanguage.EN,
                preferredLanguages = languages,
                kidModeEnabled = dto.kidModeEnabled,
                beatByBeatMode = dto.beatByBeatMode,
                coReadingMode = dto.coReadingMode,
                reducedMotion = dto.reducedMotion,
                bedtimeMode = dto.bedtimeMode,
            )
        }.getOrDefault(ReaderSettings())
    }

    companion object {
        private const val PREFS_FILE = "kidory_secure_prefs"
        private const val KEY_SETTINGS = "encrypted_reader_settings"
    }
}