package com.kidory.app.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/** Physical spring bounce modifier (1.0 -> 0.96 -> 1.0) on touch press. */
fun Modifier.tactilePress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "tactileScale",
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Immutable
data class MenuPopAction(
    val label: String,
    val icon: ImageVector,
    val tint: Color = Color.White,
    val onClick: () -> Unit,
)

/**
 * Inspired by Apple Books Menu Pop (21ar/open-ui: apple-books-2a8541d6).
 * Multi-layered floating pill actions smoothly pop out from and shrink back into
 * the circular trigger button with spring timing.
 */
@Composable
fun AppleBooksMenuPop(
    expanded: Boolean,
    onToggle: () -> Unit,
    onDismiss: () -> Unit,
    actions: List<MenuPopAction>,
    triggerBg: Color,
    triggerIcon: ImageVector = KidoryIcons.MoreVert,
    triggerTint: Color = Color.White,
    popupSurface: Color = Color(0xE81C1628),
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.72f),
        label = "menuPopRotate",
    )

    Column(
        horizontalAlignment = Alignment.End,
        modifier = modifier,
    ) {
        Surface(
            onClick = onToggle,
            shape = CircleShape,
            color = triggerBg,
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (expanded) KidoryIcons.Close else triggerIcon,
                    contentDescription = "Menu",
                    tint = triggerTint,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = rotation },
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(150)) +
                scaleIn(
                    initialScale = 0.65f,
                    transformOrigin = TransformOrigin(0.9f, 0f),
                    animationSpec = spring(dampingRatio = 0.70f, stiffness = 460f),
                ) +
                slideInVertically(
                    initialOffsetY = { -it / 4 },
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 460f),
                ),
            exit = fadeOut(tween(120)) +
                scaleOut(
                    targetScale = 0.72f,
                    transformOrigin = TransformOrigin(0.9f, 0f),
                    animationSpec = tween(130),
                ) +
                slideOutVertically(targetOffsetY = { -it / 5 }, animationSpec = tween(130)),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = popupSurface,
                border = BorderStroke(1.dp, SolidColor(Color.White.copy(alpha = 0.16f))),
                shadowElevation = 12.dp,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp)) {
                    actions.forEach { action ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onDismiss()
                                    action.onClick()
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = null,
                                tint = action.tint,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Inspired by Spotify Speed Slider (21ar/open-ui).
 * Ruler-style horizontal tick picker (0.75x - 1.50x) with crisp haptic ticks
 * on every step crossing and smooth spring-centered needle.
 */
@Composable
fun RulerSpeedSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onStepTick: () -> Unit,
    accentColor: Color,
    inkColor: Color,
    modifier: Modifier = Modifier,
    minSpeed: Float = 0.75f,
    maxSpeed: Float = 1.50f,
    step: Float = 0.05f,
) {
    val totalSteps = ((maxSpeed - minSpeed) / step).roundToInt()
    var widthPx by remember { mutableFloatStateOf(1f) }
    val selectedIdx = ((value - minSpeed) / step).roundToInt().coerceIn(0, totalSteps)
    var lastStepIdx by remember { mutableStateOf(selectedIdx) }
    val snappedNormalized = (selectedIdx.toFloat() / totalSteps).coerceIn(0f, 1f)
    val animatedPos by animateFloatAsState(
        targetValue = snappedNormalized,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
        label = "rulerNeedle",
    )

    fun emitFromX(xPx: Float) {
        val ratio = (xPx / widthPx).coerceIn(0f, 1f)
        val idx = (ratio * totalSteps).roundToInt().coerceIn(0, totalSteps)
        if (idx != lastStepIdx) {
            lastStepIdx = idx
            onStepTick()
        }
        val snapped = (minSpeed + idx * step).coerceIn(minSpeed, maxSpeed)
        onValueChange(snapped)
    }

    val displaySpeed = (minSpeed + selectedIdx * step).coerceIn(minSpeed, maxSpeed)
    val speedLabel = "%.2f".format(displaySpeed).trimEnd('0').trimEnd('.') + "×"

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Narration Speed",
                style = MaterialTheme.typography.labelLarge,
                color = inkColor,
            )
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.18f),
            ) {
                Text(
                    text = speedLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(totalSteps) {
                    detectTapGestures { offset -> emitFromX(offset.x) }
                }
                .pointerInput(totalSteps) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        emitFromX(change.position.x)
                    }
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val midY = size.height / 2f
                // Subtle baseline track
                drawLine(
                    color = inkColor.copy(alpha = 0.12f),
                    start = Offset(0f, midY),
                    end = Offset(w, midY),
                    strokeWidth = 2f,
                )
                // Ruler ticks
                for (i in 0..totalSteps) {
                    val tx = (i.toFloat() / totalSteps) * w
                    val isMajor = i % 5 == 0
                    val isSelected = i == selectedIdx
                    val halfTick = when {
                        isSelected -> 16.dp.toPx()
                        isMajor -> 11.dp.toPx()
                        else -> 5.5.dp.toPx()
                    }
                    drawLine(
                        color = when {
                            isSelected -> accentColor
                            isMajor -> inkColor.copy(alpha = 0.52f)
                            else -> inkColor.copy(alpha = 0.24f)
                        },
                        start = Offset(tx, midY - halfTick),
                        end = Offset(tx, midY + halfTick),
                        strokeWidth = if (isSelected) 3.5.dp.toPx() else if (isMajor) 2.dp.toPx() else 1.2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
                // Glowing spring-tracked needle
                val nx = animatedPos * w
                drawCircle(
                    color = accentColor.copy(alpha = 0.28f),
                    radius = 12.dp.toPx(),
                    center = Offset(nx, midY),
                )
                drawCircle(
                    color = accentColor,
                    radius = 5.5.dp.toPx(),
                    center = Offset(nx, midY),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf("0.75×", "1.0×", "1.25×", "1.5×").forEach { lbl ->
                Text(lbl, fontSize = 11.sp, color = inkColor.copy(alpha = 0.55f))
            }
        }
    }
}

/**
 * Inspired by Apple Podcasts morphing scrub controls (21ar/open-ui).
 * Smoothly expands capsule track height and intensifies active color while dragging.
 */
@Composable
fun MorphingMixerSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    activeColor: Color,
    trackColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    var dragging by remember { mutableStateOf(false) }
    var widthPx by remember { mutableFloatStateOf(1f) }
    val trackHeight: Dp by animateDpAsState(
        targetValue = if (dragging) 16.dp else 8.dp,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 480f),
        label = "morphHeight",
    )
    val fillTint by animateColorAsState(
        targetValue = if (dragging) activeColor else activeColor.copy(alpha = 0.88f),
        label = "morphTint",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (dragging) FontWeight.Bold else FontWeight.Medium,
                ),
                color = textColor,
            )
            Text(
                text = "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = fillTint,
            )
        }
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        onValueChange((offset.x / widthPx).coerceIn(0f, 1f))
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragging = true },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            onValueChange((change.position.x / widthPx).coerceIn(0f, 1f))
                        },
                    )
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(trackColor),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(value.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(fillTint.copy(alpha = 0.72f), fillTint),
                            ),
                        ),
                )
            }
        }
    }
}

/**
 * Inspired by Mozi ambient glowing pulse (21ar/open-ui: Shots 1539).
 * Soft GPU-only breathing halo around active emblems & Story Map nodes.
 * Automatically pauses if Android Reduced Motion is turned on.
 */
@Composable
fun AmbientGlowPulse(
    color: Color,
    radiusDp: Dp = 36.dp,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (reducedMotion) return
    val context = LocalContext.current
    val scale = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
    }
    if (scale == 0f) return

    val transition = rememberInfiniteTransition(label = "glowPulse")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "glowProgress",
    )

    Canvas(modifier = modifier.size(radiusDp * 2)) {
        val r = (size.minDimension / 2f) * (0.42f + progress * 0.58f)
        val alpha = (1f - progress) * 0.54f
        drawCircle(color = color.copy(alpha = alpha), radius = r)
    }
}

/**
 * Subtle staggered spring entrance modifier for Home sections on launch.
 * GPU-only (translationY + alpha); respects Android Animator Duration Scale.
 */
fun Modifier.staggeredEntrance(delayMs: Int = 0): Modifier = composed {
    val context = LocalContext.current
    val animScale = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
    }
    var visible by remember { mutableStateOf(animScale == 0f) }
    LaunchedEffect(Unit) {
        if (animScale != 0f) {
            if (delayMs > 0) delay(delayMs.toLong())
            visible = true
        }
    }
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 42f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 300f),
        label = "entranceY",
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "entranceAlpha",
    )
    this.graphicsLayer {
        translationY = offsetY
        this.alpha = alpha
    }
}

/**
 * Live breathing equalizer waveform strip (GPU-only Canvas) for Listen Now cards.
 * Auto-renders calm static bars when Android Reduced Motion is enabled.
 */
@Composable
fun AnimatedWaveformBar(
    color: Color,
    modifier: Modifier = Modifier,
    barCount: Int = 12,
) {
    val context = LocalContext.current
    val animScale = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
    }
    val baseHeights = remember {
        floatArrayOf(0.28f, 0.52f, 0.34f, 0.78f, 0.96f, 0.48f, 0.85f, 0.60f, 0.38f, 0.72f, 0.40f, 0.25f)
    }
    val phase = if (animScale == 0f) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "waveLoop")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1_800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "wavePhase",
        )
        p
    }
    Canvas(modifier = modifier) {
        val count = barCount.coerceAtMost(baseHeights.size)
        val barWidth = 3.2.dp.toPx()
        val gap = (size.width - barWidth * count) / (count - 1).coerceAtLeast(1)
        val centerY = size.height / 2f
        for (idx in 0 until count) {
            val wave = if (animScale == 0f) 1f else (0.58f + 0.42f * sin(phase + idx * 0.68f).toFloat())
            val frac = (baseHeights[idx] * wave).coerceIn(0.18f, 1f)
            val bh = size.height * frac
            val x = idx * (barWidth + gap)
            drawRoundRect(
                color = color.copy(alpha = if (idx in 3..7) 0.92f else 0.44f),
                topLeft = Offset(x, centerY - bh / 2f),
                size = Size(barWidth, bh),
                cornerRadius = CornerRadius(barWidth, barWidth),
            )
        }
    }
}
