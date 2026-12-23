package com.kidory.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.kidory.app.R

@DrawableRes
fun storyCoverRes(illustrationKey: String): Int = when (illustrationKey) {
    "lantern_cuttack" -> R.drawable.cover_lantern_cuttack
    "mountain_bear" -> R.drawable.cover_mountain_bear
    "yamuna_flute" -> R.drawable.cover_yamuna_flute
    "little_hippo" -> R.drawable.cover_little_hippo
    "forest_bird" -> R.drawable.cover_forest_bird
    "clockwork_door" -> R.drawable.cover_observatory
    else -> R.drawable.cover_lantern_cuttack
}

/**
 * Renders compressed painted WebP story illustrations with GPU-only parallax shifting.
 * Zero Canvas placeholder shapes on cards — pure magazine-grade artwork.
 */
@Composable
fun StoryCardArtwork(
    illustrationKey: String,
    modifier: Modifier = Modifier,
    parallaxPx: Float = 0f,
) {
    Image(
        painter = painterResource(storyCoverRes(illustrationKey)),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.graphicsLayer {
            if (parallaxPx != 0f) {
                scaleX = 1.08f
                scaleY = 1.08f
                translationY = parallaxPx
            }
        },
    )
}

@Composable
fun ChapterSceneBanner(
    sceneKey: String,
    parallaxPx: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        val (topColor, bottomColor, orbColor, hillFar, hillNear) = when (sceneKey) {
            "camp_ember" -> ScenePalette(Color(0xFF4A2A22), Color(0xFF9C593A), Color(0xFFFBD377), Color(0xFF6B3E2E), Color(0xFF3A2018))
            "rain_cavern" -> ScenePalette(Color(0xFF1F3847), Color(0xFF436A78), Color(0xFFA7D9E4), Color(0xFF28434F), Color(0xFF162830))
            "starlight_den" -> ScenePalette(Color(0xFF1B1A38), Color(0xFF4A3B70), Color(0xFFFFE599), Color(0xFF2A244D), Color(0xFF14122B))
            "river_day" -> ScenePalette(Color(0xFF3D9EC7), Color(0xFF8CD6EB), Color(0xFFFFF3B0), Color(0xFF429173), Color(0xFF246A8A))
            "ridge_sunset" -> ScenePalette(Color(0xFF9E3A36), Color(0xFFE89B4C), Color(0xFFFFE7A0), Color(0xFF662E32), Color(0xFF381C22))
            "vintage_hall" -> ScenePalette(Color(0xFF2A2440), Color(0xFF5D4B73), Color(0xFFF5D185), Color(0xFF382C4C), Color(0xFF1F182B))
            else -> ScenePalette(Color(0xFF2E5E48), Color(0xFF63A681), Color(0xFFFFF0BE), Color(0xFF234D3A), Color(0xFF163326))
        }
        drawRect(Brush.verticalGradient(listOf(topColor, bottomColor)))
        translate(top = parallaxPx * 0.14f) {
            drawCircle(orbColor.copy(alpha = 0.22f), h * 0.34f, Offset(w * 0.78f, h * 0.36f))
            drawCircle(orbColor, h * 0.15f, Offset(w * 0.78f, h * 0.36f))
        }
        translate(top = parallaxPx * 0.28f) {
            val ridge = Path().apply {
                moveTo(0f, h * 0.78f)
                cubicTo(w * 0.26f, h * 0.48f, w * 0.52f, h * 0.74f, w * 0.76f, h * 0.56f)
                lineTo(w, h * 0.62f); lineTo(w, h + 40f); lineTo(0f, h + 40f); close()
            }
            drawPath(ridge, hillFar)
        }
        translate(top = parallaxPx * 0.42f) {
            val near = Path().apply {
                moveTo(0f, h * 0.86f)
                cubicTo(w * 0.34f, h * 0.72f, w * 0.66f, h * 0.92f, w, h * 0.76f)
                lineTo(w, h + 60f); lineTo(0f, h + 60f); close()
            }
            drawPath(near, hillNear)
        }
    }
}

private data class ScenePalette(val top: Color, val bottom: Color, val orb: Color, val far: Color, val near: Color)
