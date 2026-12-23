package com.kidory.app

import com.kidory.app.domain.StoryEngine
import com.kidory.app.domain.model.AgeWorld
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.domain.model.StoryMapLayout
import com.kidory.app.domain.model.StoryPack
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class StorySchemaValidationTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun loadPack(): StoryPack {
        val candidates = listOf(
            File("src/main/assets/stories_pack.json"),
            File("app/src/main/assets/stories_pack.json"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate stories_pack.json from ${File(".").absolutePath}")
        return json.decodeFromString<StoryPack>(file.readText(Charsets.UTF_8))
    }

    @Test
    fun starterPackCoversAllFourAgeWorldsAndThreeLanguages() {
        val pack = loadPack()
        assertTrue("Expected at least 6 stories, got ${pack.stories.size}", pack.stories.size >= 6)
        assertEquals(
            "Every AgeWorld must have at least one story",
            AgeWorld.entries.toSet(),
            pack.stories.map { it.world }.toSet(),
        )
        pack.stories.forEach { story ->
            assertTrue("${story.id} missing English title", story.title.en.isNotBlank())
            assertTrue("${story.id} missing Hindi title", !story.title.hi.isNullOrBlank())
            assertTrue("${story.id} missing Odia title", !story.title.or.isNullOrBlank())
            assertEquals(
                "${story.id} must support EN, HI, and OR",
                StoryLanguage.entries.toSet(),
                story.supportedLanguages,
            )
            assertTrue("${story.id} missing contentRights", story.contentRights.isNotBlank())
        }
    }

    @Test
    fun everyStoryGraphIsValidConnectedAndHasNoBrokenLinks() {
        val pack = loadPack()
        val seenIds = mutableSetOf<String>()
        pack.stories.forEach { story ->
            assertTrue("Duplicate story id: ${story.id}", seenIds.add(story.id))
            assertTrue("Missing start chapter in ${story.id}", story.chapterById(story.startChapterId) != null)
            assertTrue("${story.id} needs >= 2 endings", story.totalEndings >= 2)

            val chapterIds = story.chapters.map { it.id }
            assertEquals("Duplicate chapter id in ${story.id}", chapterIds.size, chapterIds.toSet().size)

            story.chapters.forEach { ch ->
                assertTrue("Chapter ${ch.id} has no beats", ch.beats.isNotEmpty())
                ch.beats.forEach { beat ->
                    assertTrue("Beat ${beat.id} missing EN text", beat.text.en.isNotBlank())
                    assertTrue("Beat ${beat.id} missing HI text", !beat.text.hi.isNullOrBlank())
                    assertTrue("Beat ${beat.id} missing OR text", !beat.text.or.isNullOrBlank())
                }
                if (ch.endingKind == null) {
                    assertTrue("Non-ending chapter ${ch.id} must have choices", ch.choices.isNotEmpty())
                }
                ch.choices.forEach { c ->
                    assertTrue("Broken target ${c.nextChapterId} in ${ch.id}", story.chapterById(c.nextChapterId) != null)
                }
            }

            val reachable = StoryEngine.reachableChapterIds(story)
            assertEquals("Unreachable chapters in ${story.id}: ${chapterIds.toSet() - reachable}", chapterIds.toSet(), reachable)

            val graph = StoryMapLayout.build(story)
            assertEquals(story.chapters.size, graph.nodes.size)
            assertEquals(0, graph.nodes.first { it.chapter.id == story.startChapterId }.depth)
            assertTrue(graph.nodes.all { it.xUnit in 0f..1f && it.yUnit in 0f..1f })
        }
    }
}
