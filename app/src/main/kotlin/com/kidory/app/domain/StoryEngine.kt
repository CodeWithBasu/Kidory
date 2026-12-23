package com.kidory.app.domain

import com.kidory.app.domain.model.Chapter
import com.kidory.app.domain.model.EvaluatedChoice
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryProgress
import java.util.Calendar
import java.util.TimeZone

/**
 * Pure branching-narrative engine and API 24-safe date/streak utilities.
 * Zero eval() scripting — all conditions evaluate deterministically.
 */
object StoryEngine {

    fun evaluateChoices(
        chapter: Chapter,
        activeFlags: Set<String>,
        stats: Map<String, Int> = emptyMap(),
    ): List<EvaluatedChoice> =
        chapter.choices.map { choice ->
            val missingFlag = choice.requiresFlag?.takeIf { it !in activeFlags }
            val currentStat = choice.minStatKey?.let { stats[it] ?: 0 } ?: 0
            val failsStat = choice.minStatKey != null && currentStat < choice.minStatValue
            val unlocked = missingFlag == null && !failsStat
            val reason = when {
                missingFlag != null -> "Requires memory: ${humanizeKey(missingFlag)}"
                failsStat -> "Needs ${humanizeKey(choice.minStatKey.orEmpty())} ≥ ${choice.minStatValue}"
                else -> null
            }
            EvaluatedChoice(
                choice = choice,
                isUnlocked = unlocked,
                lockReason = reason,
            )
        }

    fun applyChoice(
        story: Story,
        progress: StoryProgress,
        choiceId: String,
        fromChapterId: String,
        nowMs: Long,
    ): StoryProgress {
        val currentChapter = story.chapterById(fromChapterId) ?: return progress
        val choice = currentChapter.choices.firstOrNull { it.id == choiceId } ?: return progress

        val requiredFlag = choice.requiresFlag
        if (requiredFlag != null && requiredFlag !in progress.flags) return progress
        val minKey = choice.minStatKey
        if (minKey != null && (progress.stats[minKey] ?: 0) < choice.minStatValue) return progress

        val targetChapter = story.chapterById(choice.nextChapterId) ?: return progress
        val nextFlags = if (choice.setsFlag != null) progress.flags + choice.setsFlag else progress.flags
        val nextStats = if (choice.statDeltaKey != null && choice.statDeltaValue != 0) {
            progress.stats + (choice.statDeltaKey to ((progress.stats[choice.statDeltaKey] ?: 0) + choice.statDeltaValue))
        } else {
            progress.stats
        }
        val nextEndings = if (targetChapter.endingKind != null) {
            progress.unlockedEndingIds + targetChapter.id
        } else {
            progress.unlockedEndingIds
        }

        return progress.copy(
            currentChapterId = targetChapter.id,
            currentBeatIndex = 0,
            visitedChapterIds = progress.visitedChapterIds + fromChapterId + targetChapter.id,
            flags = nextFlags,
            stats = nextStats,
            unlockedEndingIds = nextEndings,
            updatedAtMs = nowMs,
        )
    }

    fun startOrResetProgress(
        story: Story,
        nowMs: Long,
        preserveEndings: Set<String> = emptySet(),
        preserveVisited: Set<String> = emptySet(),
    ): StoryProgress {
        val start = story.chapterById(story.startChapterId)
        val initialEndings = if (start?.endingKind != null) preserveEndings + start.id else preserveEndings
        return StoryProgress(
            storyId = story.id,
            currentChapterId = story.startChapterId,
            currentBeatIndex = 0,
            visitedChapterIds = preserveVisited + story.startChapterId,
            flags = emptySet(),
            stats = emptyMap(),
            unlockedEndingIds = initialEndings,
            updatedAtMs = nowMs,
        )
    }

    fun jumpToChapter(
        story: Story,
        progress: StoryProgress,
        chapterId: String,
        nowMs: Long,
        beatIndex: Int = 0,
    ): StoryProgress {
        val target = story.chapterById(chapterId) ?: return progress
        val nextEndings = if (target.endingKind != null) {
            progress.unlockedEndingIds + target.id
        } else {
            progress.unlockedEndingIds
        }
        val clampedBeat = beatIndex.coerceIn(0, (target.beats.size - 1).coerceAtLeast(0))
        return progress.copy(
            currentChapterId = target.id,
            currentBeatIndex = clampedBeat,
            visitedChapterIds = progress.visitedChapterIds + target.id,
            unlockedEndingIds = nextEndings,
            updatedAtMs = nowMs,
        )
    }

    fun reachableChapterIds(story: Story): Set<String> {
        val visited = linkedSetOf<String>()
        val queue = ArrayDeque<String>()
        queue.add(story.startChapterId)
        while (queue.isNotEmpty()) {
            val id = queue.removeFirst()
            if (!visited.add(id)) continue
            val chapter = story.chapterById(id) ?: continue
            chapter.choices.forEach { choice ->
                if (choice.nextChapterId !in visited) {
                    queue.add(choice.nextChapterId)
                }
            }
        }
        return visited
    }

    fun todayIso(nowMs: Long = System.currentTimeMillis(), tz: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
        return formatIso(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    }

    fun recentDaysIso(days: Int = 7, todayIso: String = todayIso()): List<Pair<String, String>> {
        val todayDay = isoToEpochDay(todayIso) ?: return emptyList()
        return ((days - 1) downTo 0).map { offset ->
            val d = todayDay - offset
            epochDayToIso(d) to weekdayInitial(d)
        }
    }

    fun computeStreak(activeDatesIso: Set<String>, todayIso: String = todayIso()): Pair<Int, Int> {
        if (activeDatesIso.isEmpty()) return 0 to 0
        val todayDay = isoToEpochDay(todayIso) ?: return 0 to 0
        val sortedDays = activeDatesIso.mapNotNull(::isoToEpochDay).distinct().sorted()
        if (sortedDays.isEmpty()) return 0 to 0

        var longest = 1
        var run = 1
        for (i in 1 until sortedDays.size) {
            if (sortedDays[i - 1] + 1L == sortedDays[i]) {
                run++
                if (run > longest) longest = run
            } else {
                run = 1
            }
        }

        val latest = sortedDays.last()
        val isActive = latest == todayDay || latest == todayDay - 1L
        var current = 0
        if (isActive) {
            val daySet = sortedDays.toSet()
            current = 1
            var cursor = latest
            while ((cursor - 1L) in daySet) {
                current++
                cursor--
            }
        }
        return current to longest
    }

    // Howard Hinnant civil-from-days / days-from-civil Gregorian conversion (API-independent)
    fun isoToEpochDay(iso: String): Long? {
        val parts = iso.split('-')
        if (parts.size != 3) return null
        val y = parts[0].toLongOrNull() ?: return null
        val m = parts[1].toLongOrNull() ?: return null
        val d = parts[2].toLongOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        val adjY = if (m <= 2) y - 1 else y
        val era = (if (adjY >= 0) adjY else adjY - 399) / 400
        val yoe = adjY - era * 400
        val doy = (153 * (m + (if (m > 2) -3 else 9)) + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146_097 + doe - 719_468
    }

    fun epochDayToIso(epochDay: Long): String {
        val z = epochDay + 719_468
        val era = (if (z >= 0) z else z - 146_096) / 146_097
        val doe = z - era * 146_097
        val yoe = (doe - doe / 1_460 + doe / 36_524 - doe / 146_096) / 365
        var y = yoe + era * 400
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = doy - (153 * mp + 2) / 5 + 1
        val m = mp + (if (mp < 10) 3 else -9)
        if (m <= 2) y++
        return formatIso(y.toInt(), m.toInt(), d.toInt())
    }

    private fun weekdayInitial(epochDay: Long): String {
        // 1970-01-01 was Thursday (index 4 where Sun=0)
        val idx = (((epochDay + 4) % 7) + 7).toInt() % 7
        return arrayOf("S", "M", "T", "W", "T", "F", "S")[idx]
    }

    private fun formatIso(year: Int, month: Int, day: Int): String =
        "%04d-%02d-%02d".format(year, month, day)

    private fun humanizeKey(key: String): String =
        key.replace('_', ' ')
            .replace(Regex("([a-z])([A-Z])"), "$1 $2")
            .lowercase()
            .replaceFirstChar { it.uppercase() }
}