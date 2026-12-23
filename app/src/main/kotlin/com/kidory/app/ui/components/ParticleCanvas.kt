package com.kidory.app.ui.components

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import com.kidory.app.domain.model.ParticleKind
import kotlin.math.sin
import kotlin.random.Random

private class ParticleSeed(
    val x: Float,
    val y: Float,
    val speed: Float,
    val radius: Float,
    val phase: Float,
)

/**
 * Zero-allocation GPU Canvas particle layer for ambient fireflies, rain streaks,
 * embers, dust motes, and snow. Automatically honors Reduced Motion settings.
 */
@Composable
fun ParticleCanvas(
    kind: ParticleKind,
    reducedMotionOverride: Boolean,
    modifier: Modifier = Modifier,
) {
    if (kind == ParticleKind.NONE || reducedMotionOverride) return

    val context = LocalContext.current
    val systemScale = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
    }
    if (systemScale == 0f) return

    val count = if (kind == ParticleKind.RAIN) 28 else 18
    val seeds = remember(kind) {
        val rng = Random(kind.ordinal * 313 + 7)
        Array(count) {
            ParticleSeed(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                speed = 0.25f + rng.nextFloat() * 0.75f,
                radius = 2f + rng.nextFloat() * 3.5f,
                phase = rng.nextFloat() * 6.283f,
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "particles")
    val clock by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "particleClock",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val color = when (kind) {
            ParticleKind.FIREFLIES -> Color(0xFFFFE599)
            ParticleKind.EMBERS -> Color(0xFFFF9F43)
            ParticleKind.RAIN -> Color(0xFFBFE7F5)
            ParticleKind.SNOW -> Color(0xFFF5F2EB)
            ParticleKind.DUST_MOTES -> Color(0xFFF8E8C8)
            ParticleKind.NONE -> Color.Transparent
        }

        for (i in seeds.indices) {
            val s = seeds[i]
            when (kind) {
                ParticleKind.RAIN -> {
                    val py = ((s.y + clock * s.speed * 4f) % 1f) * h
                    val px = ((s.x - clock * s.speed * 0.45f + 2f) % 1f) * w
                    drawLine(
                        color = color.copy(alpha = 0.28f),
                        start = Offset(px, py),
                        end = Offset(px - 6f, py + 18f),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round,
                    )
                }
                ParticleKind.SNOW -> {
                    val py = ((s.y + clock * s.speed * 1.1f) % 1f) * h
                    val px = (s.x * w + sin(clock * 6.283f + s.phase) * 18f)
                    drawCircle(color.copy(alpha = 0.48f), s.radius, Offset(px, py))
                }
                ParticleKind.EMBERS -> {
                    val py = ((s.y - clock * s.speed * 1.2f + 2f) % 1f) * h
                    val px = (s.x * w + sin(clock * 6.283f * 2f + s.phase) * 14f)
                    val twinkle = 0.30f + 0.55f * (0.5f + 0.5f * sin(clock * 12.56f + s.phase))
                    drawCircle(color.copy(alpha = twinkle), s.radius, Offset(px, py))
                }
                else -> {
                    val py = ((s.y - clock * s.speed * 0.35f + 2f) % 1f) * h
                    val px = (s.x * w + sin(clock * 6.283f + s.phase) * 20f)
                    val alpha = 0.16f + 0.46f * (0.5f + 0.5f * sin(clock * 12.56f + s.phase))
                    drawCircle(color.copy(alpha = alpha * 0.4f), s.radius * 2.2f, Offset(px, py))
                    drawCircle(color.copy(alpha = alpha), s.radius * 0.9f, Offset(px, py))
                }
            }
        }
    }
}
