package com.kidory.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate

/** Multi-layered Canvas storybook art delivering 120Hz parallax depth at ~0 KB raster bloat. */
@Composable
fun StoryCardArtwork(
    illustrationKey: String,
    modifier: Modifier = Modifier,
    parallaxPx: Float = 0f,
) {
    Canvas(modifier = modifier) {
        when (illustrationKey) {
            "lantern_cuttack" -> drawLanternCuttackScene(parallaxPx)
            "yamuna_flute" -> drawYamunaFluteScene(parallaxPx)
            "mountain_bear" -> drawMountainBearScene(parallaxPx)
            "little_hippo" -> drawLittleHippoScene(parallaxPx)
            "forest_bird" -> drawForestBirdScene(parallaxPx)
            "clockwork_door" -> drawClockworkDoorScene(parallaxPx)
            else -> drawLanternCuttackScene(parallaxPx)
        }
    }
}

@Composable
fun ChapterSceneBanner(
    sceneKey: String,
    parallaxPx: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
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

private fun DrawScope.drawLanternCuttackScene(parallaxPx: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF171329), Color(0xFF472742), Color(0xFF9C4E3E))))
    // Full Kartik Purnima moon
    translate(top = parallaxPx * 0.12f) {
        drawCircle(Color(0xFFFFD878).copy(alpha = 0.20f), w * 0.24f, Offset(w * 0.52f, h * 0.28f))
        drawCircle(Color(0xFFFFECC0), w * 0.12f, Offset(w * 0.52f, h * 0.28f))
    }
    // Distant temple spire silhouette
    translate(top = parallaxPx * 0.24f) {
        val spire = Path().apply {
            moveTo(w * 0.10f, h * 0.60f)
            lineTo(w * 0.18f, h * 0.30f)
            lineTo(w * 0.26f, h * 0.60f)
            close()
        }
        drawPath(spire, Color(0xFF28192A))
        drawRect(Color(0xFF28192A), Offset(0f, h * 0.56f), Size(w, h * 0.08f))
    }
    // Shimmering Mahanadi water
    translate(top = parallaxPx * 0.30f) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF2B2240), Color(0xFF161326))), Offset(0f, h * 0.58f), Size(w, h * 0.45f))
        drawOval(Color(0xFFFFD066).copy(alpha = 0.25f), Offset(w * 0.32f, h * 0.61f), Size(w * 0.38f, h * 0.06f))
        drawOval(Color(0xFFFFD066).copy(alpha = 0.18f), Offset(w * 0.38f, h * 0.70f), Size(w * 0.26f, h * 0.04f))
    }
    // Glowing floating paper boats (boita) & clay diyas
    translate(top = parallaxPx * 0.46f) {
        listOf(Triple(0.28f, 0.72f, 1.0f), Triple(0.58f, 0.68f, 0.85f), Triple(0.74f, 0.79f, 1.15f)).forEach { (fx, fy, sc) ->
            val cx = w * fx; val cy = h * fy
            val bw = w * 0.14f * sc
            val boat = Path().apply {
                moveTo(cx - bw * 0.5f, cy)
                lineTo(cx + bw * 0.5f, cy)
                lineTo(cx + bw * 0.32f, cy + h * 0.05f)
                lineTo(cx - bw * 0.32f, cy + h * 0.05f)
                close()
            }
            drawPath(boat, Color(0xFFE08E45))
            drawCircle(Color(0xFFFFB74D).copy(alpha = 0.36f), w * 0.06f * sc, Offset(cx, cy - h * 0.02f))
            drawCircle(Color(0xFFFFF2B0), w * 0.022f * sc, Offset(cx, cy - h * 0.02f))
        }
    }
}

private fun DrawScope.drawYamunaFluteScene(parallaxPx: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF141838), Color(0xFF283A63), Color(0xFF47627E))))
    translate(top = parallaxPx * 0.12f) {
        drawCircle(Color(0xFFFFF2BE), w * 0.11f, Offset(w * 0.72f, h * 0.24f))
        drawCircle(Color(0xFF1D284D), w * 0.095f, Offset(w * 0.68f, h * 0.21f))
    }
    translate(top = parallaxPx * 0.24f) {
        drawCircle(Color(0xFF1D3E42), w * 0.28f, Offset(w * 0.14f, h * 0.28f))
        drawCircle(Color(0xFF255052), w * 0.22f, Offset(w * 0.30f, h * 0.34f))
        drawRect(Color(0xFF172738), Offset(0f, h * 0.62f), Size(w, h * 0.42f))
    }
    translate(top = parallaxPx * 0.42f) {
        // Golden glowing bansuri silhouette across twilight water
        drawLine(Color(0xFFF5B041), Offset(w * 0.18f, h * 0.62f), Offset(w * 0.80f, h * 0.44f), strokeWidth = 10f, cap = StrokeCap.Round)
        listOf(0.38f to 0.56f, 0.48f to 0.53f, 0.58f to 0.50f).forEach { (fx, fy) ->
            drawCircle(Color(0xFF2E1E12), 4f, Offset(w * fx, h * fy))
        }
        drawCircle(Color(0xFFFFE599).copy(alpha = 0.55f), 6f, Offset(w * 0.80f, h * 0.34f))
        drawCircle(Color(0xFFFFE599).copy(alpha = 0.40f), 4f, Offset(w * 0.62f, h * 0.28f))
        drawOval(Color(0xFF3E9E6E), Offset(w * 0.24f, h * 0.78f), Size(w * 0.26f, h * 0.08f))
        drawCircle(Color(0xFFF7A8B8), w * 0.04f, Offset(w * 0.37f, h * 0.77f))
    }
}

private fun DrawScope.drawMountainBearScene(parallaxPx: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF2896D3), Color(0xFF7FD1EC), Color(0xFFD9F3F2))))
    translate(top = parallaxPx * 0.12f) {
        val cloud = Color.White.copy(alpha = 0.86f)
        drawCircle(cloud, w * 0.11f, Offset(w * 0.26f, h * 0.34f))
        drawCircle(cloud, w * 0.13f, Offset(w * 0.39f, h * 0.30f))
        drawCircle(cloud, w * 0.09f, Offset(w * 0.80f, h * 0.16f))
    }
    translate(top = parallaxPx * 0.24f) {
        drawRect(Color(0xFF6B3E54), Offset(w * 0.06f, h * 0.15f), Size(w * 0.12f, h * 0.68f))
        drawCircle(Color(0xFF3E9C5C), w * 0.22f, Offset(w * 0.16f, h * 0.14f))
        drawCircle(Color(0xFF68B968), w * 0.19f, Offset(w * 0.88f, h * 0.20f))
    }
    translate(top = parallaxPx * 0.38f) {
        drawCircle(Color(0xFF2B222A), w * 0.075f, Offset(w * 0.63f, h * 0.31f))
        drawCircle(Color(0xFFC47A52), w * 0.055f, Offset(w * 0.63f, h * 0.35f))
        drawRoundRect(Color(0xFF357DED), Offset(w * 0.59f, h * 0.39f), Size(w * 0.11f, h * 0.09f), CornerRadius(14f, 14f))
        val bear = Path().apply {
            moveTo(w * 0.28f, h * 0.76f)
            cubicTo(w * 0.28f, h * 0.50f, w * 0.36f, h * 0.34f, w * 0.50f, h * 0.34f)
            cubicTo(w * 0.67f, h * 0.34f, w * 0.76f, h * 0.52f, w * 0.74f, h * 0.76f); close()
        }
        drawPath(bear, Color(0xFFF39C2E))
        drawOval(Color(0xFFF8BC5C), Offset(w * 0.36f, h * 0.49f), Size(w * 0.22f, h * 0.23f))
        drawCircle(Color(0xFFF39C2E), w * 0.11f, Offset(w * 0.48f, h * 0.42f))
        drawCircle(Color(0xFF1F1B18), w * 0.018f, Offset(w * 0.38f, h * 0.42f))
        drawCircle(Color(0xFF1F1B18), w * 0.013f, Offset(w * 0.45f, h * 0.40f))
        drawRoundRect(Color(0xFFD9534F), Offset(w * 0.36f, h * 0.53f), Size(w * 0.09f, h * 0.11f), CornerRadius(12f, 12f))
    }
    translate(top = parallaxPx * 0.52f) {
        val slope = Path().apply { moveTo(0f, h * 0.79f); lineTo(w, h * 0.58f); lineTo(w, h + 80f); lineTo(0f, h + 80f); close() }
        drawPath(slope, Color(0xFF61C067))
    }
}

private fun DrawScope.drawLittleHippoScene(parallaxPx: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF6ED3B6), Color(0xFF9DF0C8))))
    translate(top = parallaxPx * 0.22f) {
        drawOval(Color(0xFF338FC4), Offset(-w * 0.12f, h * 0.40f), Size(w * 1.24f, h * 0.90f))
    }
    translate(top = parallaxPx * 0.38f) {
        drawCircle(Color(0xFF8392C9), w * 0.065f, Offset(w * 0.36f, h * 0.28f))
        drawCircle(Color(0xFF8392C9), w * 0.065f, Offset(w * 0.58f, h * 0.26f))
        drawOval(Color(0xFF8FA1DB), Offset(w * 0.22f, h * 0.34f), Size(w * 0.56f, h * 0.46f))
        drawOval(Color(0xFFB3C0EB), Offset(w * 0.20f, h * 0.28f), Size(w * 0.32f, h * 0.26f))
        drawOval(Color(0xFFD96D75), Offset(w * 0.25f, h * 0.36f), Size(w * 0.16f, h * 0.12f))
        drawCircle(Color(0xFF1E1B24), w * 0.025f, Offset(w * 0.44f, h * 0.34f))
        drawCircle(Color(0xFF1E1B24), w * 0.025f, Offset(w * 0.54f, h * 0.32f))
    }
    translate(top = parallaxPx * 0.50f) {
        drawOval(Color(0xFFFFFFFF).copy(alpha = 0.38f), Offset(w * 0.16f, h * 0.68f), Size(w * 0.68f, h * 0.10f), style = Stroke(4f))
        drawOval(Color(0xFF3E9E6E), Offset(w * 0.08f, h * 0.72f), Size(w * 0.30f, h * 0.15f))
    }
}

private fun DrawScope.drawForestBirdScene(parallaxPx: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFF69E2C), Color(0xFFFAD15A))))
    translate(top = parallaxPx * 0.26f) {
        drawLine(Color(0xFF6B3E2E), Offset(-w * 0.08f, h * 0.76f), Offset(w * 1.05f, h * 0.60f), strokeWidth = w * 0.11f, cap = StrokeCap.Round)
    }
    translate(top = parallaxPx * 0.40f) {
        drawOval(Color(0xFF1F78B4), Offset(w * 0.52f, h * 0.46f), Size(w * 0.26f, h * 0.30f))
        drawCircle(Color(0xFF2FA4DF), w * 0.23f, Offset(w * 0.48f, h * 0.47f))
        drawCircle(Color(0xFF2FA4DF), w * 0.08f, Offset(w * 0.44f, h * 0.25f))
        drawOval(Color(0xFF87D3F5), Offset(w * 0.32f, h * 0.44f), Size(w * 0.24f, h * 0.24f))
        val beak = Path().apply { moveTo(w * 0.31f, h * 0.38f); lineTo(w * 0.20f, h * 0.42f); lineTo(w * 0.31f, h * 0.46f); close() }
        drawPath(beak, Color(0xFF2E2926))
        drawCircle(Color.White, w * 0.055f, Offset(w * 0.39f, h * 0.38f))
        drawCircle(Color(0xFF1A1A1A), w * 0.028f, Offset(w * 0.38f, h * 0.38f))
    }
}

private fun DrawScope.drawClockworkDoorScene(parallaxPx: Float) {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF151226), Color(0xFF332952), Color(0xFF5D4B7D))))
    translate(top = parallaxPx * 0.16f) {
        drawCircle(Color(0xFF8B9DFF).copy(alpha = 0.24f), w * 0.24f, Offset(w * 0.22f, h * 0.28f), style = Stroke(10f))
        drawCircle(Color(0xFFF5B041).copy(alpha = 0.22f), w * 0.18f, Offset(w * 0.78f, h * 0.22f), style = Stroke(8f))
    }
    translate(top = parallaxPx * 0.36f) {
        val door = Path().apply {
            moveTo(w * 0.30f, h * 0.84f); lineTo(w * 0.30f, h * 0.44f)
            cubicTo(w * 0.30f, h * 0.22f, w * 0.70f, h * 0.22f, w * 0.70f, h * 0.44f)
            lineTo(w * 0.70f, h * 0.84f); close()
        }
        drawPath(door, Brush.verticalGradient(listOf(Color(0xFFFFE599), Color(0xFFF5A956))))
        drawPath(door, Color(0xFF312442), style = Stroke(14f))
        drawCircle(Color(0xFF312442), w * 0.042f, Offset(w * 0.50f, h * 0.52f))
    }
}
