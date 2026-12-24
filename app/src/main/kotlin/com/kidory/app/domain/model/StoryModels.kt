package com.kidory.app.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class LocalizedText(
    val en: String,
    val hi: String? = null,
    val or: String? = null,
) {
    fun resolve(lang: StoryLanguage): String = when (lang) {
        StoryLanguage.HI -> hi?.takeIf { it.isNotBlank() } ?: en
        StoryLanguage.OR -> or?.takeIf { it.isNotBlank() } ?: en
        StoryLanguage.EN -> en
    }

    fun availableLanguages(): Set<StoryLanguage> = buildSet {
        add(StoryLanguage.EN)
        if (!hi.isNullOrBlank()) add(StoryLanguage.HI)
        if (!or.isNullOrBlank()) add(StoryLanguage.OR)
    }
}

@Serializable
enum class AgeWorld(val label: String, val ageRange: String, val isKidSafe: Boolean) {
    TINY_TALES("Tiny Tales", "3–7", true),
    WONDER_SHELF("Wonder Shelf", "8–12", true),
    MYTHIC_EPICS("Mythic Epics", "13+ / Family", true),
    AFTER_DARK("After Dark", "16+ / Adults", false),
}

@Serializable
enum class StoryLanguage(val nativeLabel: String, val shortCode: String, val bcp47: String) {
    EN("English", "EN", "en-US"),
    HI("हिन्दी", "HI", "hi-IN"),
    OR("ଓଡ଼ିଆ", "OR", "or-IN"),
}

@Serializable
enum class SpeakerRole(val displayName: String) {
    NARRATOR("Narrator"),
    ELDER("Parent / Elder"),
    CHILD("Child"),
    CHARACTER("Character"),
}

@Serializable
enum class BeatHaptic {
    NONE,
    SOFT_TICK,
    CONFIRM,
    DOUBLE_PULSE,
}

@Serializable
enum class ParticleKind {
    NONE,
    FIREFLIES,
    RAIN,
    DUST_MOTES,
    EMBERS,
    SNOW,
}

@Immutable
@Serializable
data class StoryPack(
    val version: Int = 2,
    val stories: List<Story>,
)

@Immutable
@Serializable
data class Story(
    val id: String,
    val title: LocalizedText,
    val author: String,
    val world: AgeWorld,
    val ageRatingLabel: String,
    val synopsis: LocalizedText,
    val genres: List<String>,
    val illustrationKey: String,
    val readMinutes: Int,
    val contentRights: String,
    val isPublicDomainAdaptation: Boolean = false,
    val accentHex: String,
    val surfaceHex: String,
    val defaultAmbient: AmbientMood,
    val startChapterId: String,
    val chapters: List<Chapter>,
) {
    val totalEndings: Int get() = chapters.count { it.endingKind != null }
    val secretChapterCount: Int get() = chapters.count { it.isSecret }
    val supportedLanguages: Set<StoryLanguage>
        get() = title.availableLanguages() + chapters.flatMap { ch -> ch.beats.flatMap { it.text.availableLanguages() } }

    fun chapterById(id: String): Chapter? = chapters.firstOrNull { it.id == id }
}

@Immutable
@Serializable
data class StoryBeat(
    val id: String,
    val speakerRole: SpeakerRole = SpeakerRole.NARRATOR,
    val text: LocalizedText,
    val haptic: BeatHaptic = BeatHaptic.SOFT_TICK,
)

@Immutable
@Serializable
data class Chapter(
    val id: String,
    val title: LocalizedText,
    val shortLabel: String,
    val ambient: AmbientMood,
    val particle: ParticleKind = ParticleKind.NONE,
    val sceneKey: String,
    val beats: List<StoryBeat>,
    val choices: List<Choice> = emptyList(),
    val endingKind: EndingKind? = null,
    val endingTitle: LocalizedText? = null,
    val endingNote: LocalizedText? = null,
    val isSecret: Boolean = false,
)

@Immutable
@Serializable
data class Choice(
    val id: String,
    val label: LocalizedText,
    val subtitle: LocalizedText = LocalizedText(""),
    val nextChapterId: String,
    val requiresFlag: String? = null,
    val minStatKey: String? = null,
    val minStatValue: Int = 0,
    val setsFlag: String? = null,
    val statDeltaKey: String? = null,
    val statDeltaValue: Int = 0,
    val badge: String? = null,
    val isSecretRoute: Boolean = false,
)

@Serializable
enum class AmbientMood(val displayName: String, val tagline: String) {
    RAIN("Monsoon Rain", "Gentle roof drops & distant drizzle"),
    FIRE("Hearth Fire", "Warm crackling embers in quiet dusk"),
    FOREST("Night Forest", "Rustling canopy & twilight stillness"),
    OCEAN("Moonlit Tide", "Slow rolling waves across pebbles"),
    FLUTE("Temple Flute", "Soft pentatonic bansuri & river breeze"),
    VINTAGE("Clockwork Study", "Warm parchment air & muted ticking"),
}

@Serializable
enum class EndingKind(val displayName: String) {
    GOLDEN("Golden Ending"),
    SECRET("Secret Ending"),
    BITTERSWEET("Quiet Ending"),
}

enum class ReadingTheme(val displayName: String) {
    OBSIDIAN("Obsidian"),
    SEPIA("Sepia"),
    DAYLIGHT("Daylight"),
    OLED("OLED"),
}

enum class TextAlignMode(val displayName: String) {
    START("Left"),
    CENTER("Center"),
    JUSTIFY("Justify"),
}

enum class SleepTimerOption(val label: String, val minutes: Int?) {
    OFF("Off", null),
    MIN_5("5m", 5),
    MIN_15("15m", 15),
    MIN_30("30m", 30),
    MIN_45("45m", 45),
    END_OF_CHAPTER("Ch. End", -1),
}

@Immutable
data class ReaderSettings(
    val theme: ReadingTheme = ReadingTheme.DAYLIGHT,
    val followSystemTheme: Boolean = true,
    val fontSizeSp: Int = 18,
    val brightness: Float = 0.92f,
    val textAlign: TextAlignMode = TextAlignMode.START,
    val ambientVolume: Float = 0.55f,
    val narrationVolume: Float = 0.85f,
    val narrationSpeed: Float = 0.92f,
    val ambientMuted: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val onboardingDone: Boolean = false,
    val preferredWorld: AgeWorld = AgeWorld.MYTHIC_EPICS,
    val activeLanguage: StoryLanguage = StoryLanguage.EN,
    val preferredLanguages: Set<StoryLanguage> = setOf(StoryLanguage.EN, StoryLanguage.HI),
    val kidModeEnabled: Boolean = false,
    val beatByBeatMode: Boolean = false,
    val coReadingMode: Boolean = false,
    val reducedMotion: Boolean = false,
    val bedtimeMode: Boolean = false,
)

@Immutable
data class StoryProgress(
    val storyId: String,
    val currentChapterId: String,
    val currentBeatIndex: Int = 0,
    val visitedChapterIds: Set<String> = emptySet(),
    val flags: Set<String> = emptySet(),
    val stats: Map<String, Int> = emptyMap(),
    val unlockedEndingIds: Set<String> = emptySet(),
    val updatedAtMs: Long = 0L,
)

@Immutable
data class Bookmark(
    val storyId: String,
    val chapterId: String,
    val beatIndex: Int,
    val storyTitle: String,
    val chapterTitle: String,
    val illustrationKey: String,
    val excerpt: String,
    val savedAtMs: Long,
)

@Immutable
data class SavedQuote(
    val id: String,
    val storyId: String,
    val storyTitle: String,
    val author: String,
    val quoteText: String,
    val language: StoryLanguage,
    val tintHex: String,
    val createdAtMs: Long,
)

@Immutable
data class ReadingStats(
    val streakDays: Int = 0,
    val longestStreakDays: Int = 0,
    val chaptersReadTotal: Int = 0,
    val endingsUnlockedTotal: Int = 0,
    val totalEndingsAvailable: Int = 0,
    val activeDatesIso: Set<String> = emptySet(),
)

@Immutable
data class EvaluatedChoice(
    val choice: Choice,
    val isUnlocked: Boolean,
    val lockReason: String? = null,
)