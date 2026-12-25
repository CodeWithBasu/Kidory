package com.kidory.app.ui.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kidory.app.domain.model.EndingKind
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.domain.model.StoryMapLayout
import com.kidory.app.domain.model.StoryProgress
import com.kidory.app.ui.components.AmbientGlowPulse
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.theme.KidoryThemeTokens
import kotlin.math.roundToInt

@Composable
fun StoryMapScreen(
    stories: List<Story>,
    progressByStory: Map<String, StoryProgress>,
    activeLanguage: StoryLanguage,
    initialStoryId: String?,
    onBack: () -> Unit,
    onJumpToChapter: (storyId: String, chapterId: String) -> Unit,
) {
    val palette = KidoryThemeTokens.palette
    var selectedStoryId by remember(initialStoryId) {
        mutableStateOf(initialStoryId ?: stories.firstOrNull()?.id.orEmpty())
    }
    val story = stories.firstOrNull { it.id == selectedStoryId } ?: stories.firstOrNull() ?: return
    val progress = progressByStory[story.id]
    val graph = remember(story.id) { StoryMapLayout.build(story) }
    var focusedChapterId by remember(story.id) {
        mutableStateOf(progress?.currentChapterId ?: story.startChapterId)
    }

    val visitedIds = progress?.visitedChapterIds.orEmpty()
    val unlockedEndings = progress?.unlockedEndingIds.orEmpty()
    val focusedNode = graph.nodes.firstOrNull { it.chapter.id == focusedChapterId } ?: graph.nodes.firstOrNull()

    val canvasWidthDp = maxOf(500, (graph.maxDepth + 1) * 150).dp
    val canvasHeightDp = maxOf(340, graph.maxLaneCount * 116 + 80).dp
    val density = LocalDensity.current
    val horizontalPadPx = with(density) { 64.dp.toPx() }
    val verticalPadPx = with(density) { 52.dp.toPx() }
    val canvasWidthPx = with(density) { canvasWidthDp.toPx() }
    val canvasHeightPx = with(density) { canvasHeightDp.toPx() }

    Column(modifier = Modifier.fillMaxSize().background(palette.surfaceBase).statusBarsPadding().navigationBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(KidoryIcons.Back, contentDescription = "Back", tint = palette.textPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Story Map", style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
                Text("${unlockedEndings.size} / ${story.totalEndings} Endings unlocked", style = MaterialTheme.typography.labelMedium, color = palette.accentPrimary)
            }
        }

        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(stories, key = { it.id }) { item ->
                val active = item.id == story.id
                Surface(
                    onClick = { selectedStoryId = item.id },
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) palette.accentPrimary else palette.surfaceCard,
                    border = BorderStroke(1.dp, SolidColor(if (active) palette.accentPrimary else palette.dividerSubtle)),
                ) {
                    Text(
                        item.title.resolve(activeLanguage),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) palette.onAccent else palette.textSecondary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
                .background(palette.surfaceCard, RoundedCornerShape(24.dp))
                .horizontalScroll(rememberScrollState()),
        ) {
            Box(modifier = Modifier.size(width = canvasWidthDp, height = canvasHeightDp)) {
                val nodeCoords = remember(story.id, canvasWidthPx, canvasHeightPx) {
                    graph.nodes.associate { node ->
                        val x = horizontalPadPx + node.xUnit * (canvasWidthPx - horizontalPadPx * 2)
                        val y = verticalPadPx + node.yUnit * (canvasHeightPx - verticalPadPx * 2)
                        node.chapter.id to Offset(x, y)
                    }
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    graph.edges.forEach { edge ->
                        val from = nodeCoords[edge.fromChapterId] ?: return@forEach
                        val to = nodeCoords[edge.toChapterId] ?: return@forEach
                        val bothVisited = edge.fromChapterId in visitedIds && edge.toChapterId in visitedIds
                        val color = when {
                            edge.isSecretRoute -> palette.accentPrimary
                            bothVisited -> palette.successMint
                            else -> palette.textSecondary.copy(alpha = 0.35f)
                        }
                        val midX = (from.x + to.x) / 2f
                        val path = Path().apply {
                            moveTo(from.x, from.y)
                            cubicTo(midX, from.y, midX, to.y, to.x, to.y)
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = if (bothVisited || edge.isSecretRoute) 5f else 3.5f, cap = StrokeCap.Round, pathEffect = if (edge.isSecretRoute && !bothVisited) dash else null),
                        )
                    }
                }

                val nodeSize = 44.dp
                val halfNodePx = with(density) { (nodeSize / 2).toPx() }
                graph.nodes.forEach { node ->
                    val chapter = node.chapter
                    val center = nodeCoords[chapter.id] ?: return@forEach
                    val visited = chapter.id in visitedIds
                    val isCurrent = chapter.id == progress?.currentChapterId
                    val isSelected = chapter.id == focusedChapterId
                    val fill = when {
                        isCurrent -> palette.accentSecondary
                        chapter.endingKind == EndingKind.SECRET && visited -> palette.accentPrimary
                        visited -> palette.successMint
                        chapter.isSecret -> palette.surfaceElevated
                        else -> palette.surfaceBase
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .offset { IntOffset((center.x - halfNodePx - 36f).roundToInt(), (center.y - halfNodePx).roundToInt()) }
                            .width(92.dp)
                            .clickable { focusedChapterId = chapter.id },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
                            if (isCurrent || (chapter.endingKind != null && visited)) {
                                AmbientGlowPulse(
                                    color = if (isCurrent) palette.accentSecondary else palette.accentPrimary,
                                    radiusDp = 40.dp,
                                    doubleRing = true,
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = fill,
                                border = BorderStroke(
                                    if (isSelected) 2.5.dp else 1.5.dp,
                                    SolidColor(if (isSelected) palette.textPrimary else if (chapter.isSecret) palette.accentPrimary else palette.dividerSubtle),
                                ),
                                modifier = Modifier.size(nodeSize),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when {
                                        chapter.endingKind != null -> Icon(KidoryIcons.Sparkle, null, tint = if (visited) palette.onAccent else palette.textSecondary, modifier = Modifier.size(18.dp))
                                        chapter.isSecret && !visited -> Icon(KidoryIcons.Lock, null, tint = palette.accentPrimary, modifier = Modifier.size(16.dp))
                                        visited -> Icon(KidoryIcons.Check, null, tint = palette.onAccent, modifier = Modifier.size(18.dp))
                                        else -> Text("${node.depth + 1}", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (chapter.isSecret && !visited) "Secret" else chapter.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium),
                            color = if (isSelected) palette.textPrimary else palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        if (focusedNode != null) {
            val chapter = focusedNode.chapter
            val visited = chapter.id in visitedIds
            val hiddenSecret = chapter.isSecret && !visited
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.surfaceElevated,
                border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            when {
                                hiddenSecret -> "LOCKED SECRET"
                                chapter.endingKind != null -> chapter.endingKind.displayName.uppercase()
                                visited -> "VISITED"
                                else -> "BRANCH"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.accentPrimary,
                        )
                        Text(
                            if (hiddenSecret) "Unlock this branch while reading" else chapter.title.resolve(activeLanguage),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = { onJumpToChapter(story.id, chapter.id) },
                        enabled = !hiddenSecret,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccent),
                    ) {
                        Text(if (visited) "Revisit" else "Read")
                    }
                }
            }
        }
    }
}
