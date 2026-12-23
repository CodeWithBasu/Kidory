package com.kidory.app.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class StoryMapNode(
    val chapter: Chapter,
    val depth: Int,
    val lane: Int,
    val laneCount: Int,
    val xUnit: Float,
    val yUnit: Float,
)

@Immutable
data class StoryMapEdge(
    val fromChapterId: String,
    val toChapterId: String,
    val isSecretRoute: Boolean,
    val requiresFlag: String?,
)

@Immutable
data class StoryMapGraph(
    val nodes: List<StoryMapNode>,
    val edges: List<StoryMapEdge>,
    val maxDepth: Int,
    val maxLaneCount: Int,
)

object StoryMapLayout {
    fun build(story: Story): StoryMapGraph {
        val depths = mutableMapOf<String, Int>()
        val queue = ArrayDeque<String>()
        depths[story.startChapterId] = 0
        queue.add(story.startChapterId)

        while (queue.isNotEmpty()) {
            val currentId = queue.removeFirst()
            val currentDepth = depths[currentId] ?: 0
            val chapter = story.chapterById(currentId) ?: continue
            for (choice in chapter.choices) {
                if (choice.nextChapterId !in depths && story.chapterById(choice.nextChapterId) != null) {
                    depths[choice.nextChapterId] = currentDepth + 1
                    queue.add(choice.nextChapterId)
                }
            }
        }

        val maxReachableDepth = depths.values.maxOrNull() ?: 0
        for (chapter in story.chapters) {
            depths.putIfAbsent(chapter.id, maxReachableDepth + 1)
        }

        val byDepth = story.chapters.groupBy { depths[it.id] ?: 0 }.toSortedMap()
        val maxLaneCount = byDepth.values.maxOfOrNull { it.size } ?: 1
        val finalMaxDepth = byDepth.keys.maxOrNull() ?: 0

        val nodes = buildList {
            for ((depth, chaptersAtDepth) in byDepth) {
                val ordered = chaptersAtDepth.sortedWith(compareBy({ it.isSecret }, { it.endingKind != null }))
                val count = ordered.size
                ordered.forEachIndexed { lane, chapter ->
                    val yUnit = (lane + 1f) / (count + 1f)
                    val xUnit = if (finalMaxDepth == 0) 0.5f else depth.toFloat() / finalMaxDepth.toFloat()
                    add(
                        StoryMapNode(
                            chapter = chapter,
                            depth = depth,
                            lane = lane,
                            laneCount = count,
                            xUnit = xUnit,
                            yUnit = yUnit,
                        ),
                    )
                }
            }
        }

        val edges = story.chapters.flatMap { chapter ->
            chapter.choices.mapNotNull { choice ->
                if (story.chapterById(choice.nextChapterId) == null) {
                    null
                } else {
                    StoryMapEdge(
                        fromChapterId = chapter.id,
                        toChapterId = choice.nextChapterId,
                        isSecretRoute = choice.isSecretRoute,
                        requiresFlag = choice.requiresFlag,
                    )
                }
            }
        }

        return StoryMapGraph(
            nodes = nodes,
            edges = edges,
            maxDepth = finalMaxDepth,
            maxLaneCount = maxLaneCount,
        )
    }
}