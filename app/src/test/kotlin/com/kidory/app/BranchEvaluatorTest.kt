package com.kidory.app

import com.kidory.app.domain.ParentalGate
import com.kidory.app.domain.StoryEngine
import com.kidory.app.domain.model.StoryPack
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BranchEvaluatorTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun loadLanternStory() =
        json.decodeFromString<StoryPack>(
            (File("src/main/assets/stories_pack.json").takeIf { it.exists() }
                ?: File("app/src/main/assets/stories_pack.json")).readText(Charsets.UTF_8),
        ).stories.first { it.id == "lantern_cuttack" }

    @Test
    fun courageStatUnlocksSecretGoldenBoitaEndingAndPreservesOnReplay() {
        val story = loadLanternStory()
        var progress = StoryEngine.startOrResetProgress(story, nowMs = 1L)

        // Secret ending requires courage >= 1
        val boatChapter = story.chapterById("lc_ch2_boat")!!
        val locked = StoryEngine.evaluateChoices(boatChapter, progress.flags, progress.stats)
            .first { it.choice.id == "lc_c2b_shrine" }
        assertFalse(locked.isUnlocked)

        // Following bronze bell grants courage +1
        progress = StoryEngine.applyChoice(story, progress, "lc_c1_bell", "lc_ch1", 2L)
        assertEquals(1, progress.stats["courage"])
        val unlocked = StoryEngine.evaluateChoices(boatChapter, progress.flags, progress.stats)
            .first { it.choice.id == "lc_c2b_shrine" }
        assertTrue(unlocked.isUnlocked)

        progress = StoryEngine.applyChoice(story, progress, "lc_c2b_shrine", "lc_ch2_boat", 3L)
        assertEquals("lc_end_secret", progress.currentChapterId)
        assertTrue("lc_end_secret" in progress.unlockedEndingIds)

        val replayed = StoryEngine.startOrResetProgress(story, 4L, progress.unlockedEndingIds, progress.visitedChapterIds)
        assertTrue(replayed.stats.isEmpty())
        assertTrue(replayed.flags.isEmpty())
        assertTrue("lc_end_secret" in replayed.unlockedEndingIds)
    }

    @Test
    fun api24SafeEpochDayStreakAndParentalGateWorkCorrectly() {
        val today = "2026-12-23"
        assertEquals(0 to 0, StoryEngine.computeStreak(emptySet(), today))
        assertEquals(3 to 3, StoryEngine.computeStreak(setOf("2026-12-21", "2026-12-22", "2026-12-23"), today))
        assertEquals(2 to 2, StoryEngine.computeStreak(setOf("2026-12-21", "2026-12-22"), today))
        assertEquals(0 to 4, StoryEngine.computeStreak(setOf("2026-12-10", "2026-12-11", "2026-12-12", "2026-12-13", "2026-12-20"), today))

        val day = StoryEngine.isoToEpochDay("2026-12-23")!!
        assertEquals("2026-12-23", StoryEngine.epochDayToIso(day))

        val gate = ParentalGate.generate(seed = 99L)
        assertTrue(gate.verify(gate.answer.toString()))
        assertFalse(gate.verify((gate.answer + 1).toString()))
        assertFalse(gate.verify("abc"))
    }
}
