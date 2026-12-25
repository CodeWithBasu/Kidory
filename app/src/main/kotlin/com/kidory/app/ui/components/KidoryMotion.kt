package com.kidory.app.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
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
 * Individual stacked floating pill bubbles cascade out one-by-one from the
 * circular trigger button and shrink + fade smoothly back into it.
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
    popupSurface: Color = Color(0xF01B1526),
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.68f),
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
            border = BorderStroke(1.dp, SolidColor(Color.White.copy(alpha = if (expanded) 0.42f else 0.16f))),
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

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 10.dp),
        ) {
            actions.forEachIndexed { idx, action ->
                val delayMs = if (expanded) idx * 45 else (actions.lastIndex - idx) * 28
                var itemVisible by remember { mutableStateOf(false) }
                LaunchedEffect(expanded) {
                    if (expanded) {
                        delay(delayMs.toLong())
                        itemVisible = true
                    } else {
                        delay(delayMs.toLong())
                        itemVisible = false
                    }
                }
                val itemScale by animateFloatAsState(
                    targetValue = if (itemVisible) 1f else 0.32f,
                    animationSpec = spring(
                        dampingRatio = if (itemVisible) 0.60f else 0.90f,
                        stiffness = if (itemVisible) 440f else 520f,
                    ),
                    label = "menuPillScale_$idx",
                )
                val itemOffsetY by animateFloatAsState(
                    targetValue = if (itemVisible) 0f else -(idx + 1) * 28f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                    label = "menuPillY_$idx",
                )
                val itemAlpha by animateFloatAsState(
                    targetValue = if (itemVisible) 1f else 0f,
                    animationSpec = tween(durationMillis = if (itemVisible) 160 else 110),
                    label = "menuPillAlpha_$idx",
                )
                if (expanded || itemAlpha > 0.02f) {
                    Surface(
                        onClick = {
                            onDismiss()
                            action.onClick()
                        },
                        shape = CircleShape,
                        color = popupSurface,
                        border = BorderStroke(1.dp, SolidColor(action.tint.copy(alpha = 0.38f))),
                        shadowElevation = 10.dp,
                        modifier = Modifier.graphicsLayer {
                            scaleX = itemScale
                            scaleY = itemScale
                            translationY = itemOffsetY
                            alpha = itemAlpha
                            transformOrigin = TransformOrigin(0.92f, 0.2f)
                        },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 16.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
                        ) {
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(action.tint.copy(alpha = 0.20f)),
                            ) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null,
                                    tint = action.tint,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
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
 * Smoothly expands capsule track height, scales readout, and reveals a glowing thumb while scrubbing.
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
        targetValue = if (dragging) 22.dp else 10.dp,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f),
        label = "morphHeight",
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (dragging) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.60f, stiffness = 420f),
        label = "morphBadge",
    )
    val fillTint by animateColorAsState(
        targetValue = if (dragging) activeColor else activeColor.copy(alpha = 0.90f),
        label = "morphTint",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = if (dragging) 1.02f else 1f
                scaleY = if (dragging) 1.02f else 1f
            },
    ) {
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
                color = if (dragging) fillTint else textColor,
            )
            Surface(
                shape = CircleShape,
                color = fillTint.copy(alpha = if (dragging) 0.22f else 0.12f),
                modifier = Modifier.graphicsLayer {
                    scaleX = badgeScale
                    scaleY = badgeScale
                },
            ) {
                Text(
                    text = "${(value * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = fillTint,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
            }
        }
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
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
                        .fillMaxWidth(value.coerceIn(0.03f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(fillTint.copy(alpha = 0.65f), fillTint),
                            ),
                        ),
                )
            }
            if (dragging) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val tx = (value.coerceIn(0f, 1f) * size.width).coerceIn(10.dp.toPx(), size.width - 10.dp.toPx())
                    drawCircle(Color.White, radius = 9.dp.toPx(), center = Offset(tx, size.height / 2f))
                    drawCircle(fillTint, radius = 5.dp.toPx(), center = Offset(tx, size.height / 2f))
                }
            }
        }
    }
}

/**
 * Inspired by Spotify Speed Slider Bottom Sheet (21ar/open-ui).
 * Opens cleanly from any tappable speed pill with large numeric readout,
 * preset chips, and the haptic horizontal tick ruler.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifySpeedSheet(
    speed: Float,
    accentColor: Color,
    onAccentColor: Color,
    containerColor: Color,
    inkColor: Color,
    subInkColor: Color,
    onSpeedChange: (Float) -> Unit,
    onStepTick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snappedSpeed = (0.75f + ((speed - 0.75f) / 0.05f).roundToInt().coerceIn(0, 15) * 0.05f)
    val speedLabel = "%.2f".format(snappedSpeed).trimEnd('0').trimEnd('.') + "×"
    val presets = listOf(0.75f, 1.0f, 1.25f, 1.5f)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = containerColor,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 26.dp),
        ) {
            Text(
                text = "Playback Speed",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = subInkColor,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = speedLabel,
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor,
            )
            Spacer(Modifier.height(14.dp))
            RulerSpeedSlider(
                value = speed,
                onValueChange = onSpeedChange,
                onStepTick = onStepTick,
                accentColor = accentColor,
                inkColor = inkColor,
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                presets.forEach { preset ->
                    val active = kotlin.math.abs(speed - preset) < 0.03f
                    val lbl = "%.2f".format(preset).trimEnd('0').trimEnd('.') + "×"
                    Surface(
                        onClick = {
                            onStepTick()
                            onSpeedChange(preset)
                        },
                        shape = CircleShape,
                        color = if (active) accentColor else inkColor.copy(alpha = 0.08f),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (active) onAccentColor else inkColor,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Inspired by Spotify Wrapped unlock burst (21ar/open-ui).
 * GPU-only radial sparkle confetti burst fired on ending & secret chapter unlocks.
 */
@Composable
fun CelebrationBurstCanvas(
    color: Color,
    triggerKey: Any,
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1_100),
        label = "burst_$triggerKey",
    )
    var started by remember(triggerKey) { mutableStateOf(false) }
    LaunchedEffect(triggerKey) { started = true }
    val p = if (started) progress else 0f
    if (p >= 0.99f) return
    val secondary = Color(0xFFF5B041)
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = size.minDimension * 0.48f
        val rays = 14
        for (i in 0 until rays) {
            val angle = (i.toFloat() / rays) * (2.0 * PI)
            val dist = maxR * (0.20f + p * 0.80f)
            val x = cx + (cos(angle) * dist).toFloat()
            val y = cy + (sin(angle) * dist).toFloat()
            val dotR = (if (i % 2 == 0) 6.dp else 4.dp).toPx() * (1f - p * 0.7f)
            drawCircle(
                color = (if (i % 2 == 0) color else secondary).copy(alpha = (1f - p) * 0.92f),
                radius = dotR.coerceAtLeast(1f),
                center = Offset(x, y),
            )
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
    doubleRing: Boolean = false,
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
        val maxR = size.minDimension / 2f
        val r = maxR * (0.42f + progress * 0.58f)
        val alpha = (1f - progress) * 0.58f
        drawCircle(color = color.copy(alpha = alpha), radius = r)
        if (doubleRing) {
            val p2 = (progress + 0.5f) % 1f
            drawCircle(
                color = color.copy(alpha = (1f - p2) * 0.45f),
                radius = maxR * (0.42f + p2 * 0.58f),
            )
        }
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
            val wave = if (animScale == 0f) 1f else (0.58f + 0.42f * sin(phase + idx * 0.68f))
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

/**
 * Original skeuomorphic 3D book page-flip container inspired by Apple Books:
 * - Left/right spine-pivoted 3D rotationY with dynamic fold shadow & warm paper backface
 * - Touch drag follows finger 1:1 with cancellation (onDragCancel or short release snaps flat)
 * - Edge tap zones (left 20% = prev, right 20% = next, center = toggle chrome)
 * - Keyboard navigation (Left/Right Arrow, PageUp/PageDown, Space)
 * - Full Reduced Motion fallback (calm opacity fade when reducedMotion or animator scale is 0)
 */
@Composable
fun AppleBooksPageFlipContainer(
    pageIndex: Int,
    pageCount: Int,
    paperColor: Color,
    backPaperColor: Color,
    accentColor: Color,
    inkColor: Color,
    reducedMotion: Boolean,
    onPageChange: (Int) -> Unit,
    onPageTurnTick: () -> Unit,
    onCenterTap: () -> Unit,
    modifier: Modifier = Modifier,
    pageContent: @Composable (index: Int) -> Unit,
) {
    val context = LocalContext.current
    val animScale = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
    }
    val useReduced = reducedMotion || animScale == 0f
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    var widthPx by remember { mutableFloatStateOf(1f) }
    var isDragging by remember { mutableStateOf(false) }
    var isFlipping by remember { mutableStateOf(false) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val latestPage by androidx.compose.runtime.rememberUpdatedState(pageIndex)
    val latestCount by androidx.compose.runtime.rememberUpdatedState(pageCount)

    // Signed flip progress: 0 = flat, (0 -> +1) = turning forward (next), (0 -> -1) = turning back (prev)
    val flipProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    fun cancelFlip() {
        dragOffset = 0f
        scope.launch {
            isFlipping = true
            try {
                flipProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
                )
            } finally {
                isFlipping = false
            }
        }
    }

    fun animateFlip(direction: Int) {
        if (isFlipping) return
        val cur = latestPage
        val targetPage = (cur + direction).coerceIn(0, (latestCount - 1).coerceAtLeast(0))
        if (targetPage == cur) {
            cancelFlip()
            return
        }
        isFlipping = true
        val startProgress = dragOffset
        dragOffset = 0f
        scope.launch {
            try {
                if (useReduced) {
                    onPageTurnTick()
                    onPageChange(targetPage)
                    flipProgress.snapTo(0f)
                } else {
                    if (startProgress != 0f) flipProgress.snapTo(startProgress)
                    val target = if (direction > 0) 1f else -1f
                    flipProgress.animateTo(
                        targetValue = target,
                        animationSpec = spring(dampingRatio = 0.90f, stiffness = 280f),
                    )
                    onPageTurnTick()
                    onPageChange(targetPage)
                    flipProgress.snapTo(0f)
                }
            } finally {
                isFlipping = false
            }
        }
    }

    val p = if (isDragging) dragOffset else flipProgress.value
    val absP = abs(p).coerceIn(0f, 1f)
    val dir = if (p > 0f) 1 else if (p < 0f) -1 else 0
    val underPageIdx = when {
        dir > 0 && pageIndex + 1 < pageCount -> pageIndex + 1
        dir < 0 && pageIndex - 1 >= 0 -> pageIndex - 1
        else -> null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount == 0) {
                    when (event.key) {
                        Key.DirectionRight, Key.PageDown, Key.Spacebar -> {
                            animateFlip(+1)
                            true
                        }
                        Key.DirectionLeft, Key.PageUp -> {
                            animateFlip(-1)
                            true
                        }
                        else -> false
                    }
                } else false
            }
            .pointerInput(useReduced) {
                detectTapGestures { offset ->
                    val ratio = offset.x / widthPx
                    when {
                        ratio < 0.20f && latestPage > 0 -> animateFlip(-1)
                        ratio > 0.80f && latestPage < latestCount - 1 -> animateFlip(+1)
                        else -> onCenterTap()
                    }
                }
            }
            .pointerInput(useReduced) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        if (!isFlipping) {
                            isDragging = true
                            dragOffset = 0f
                        }
                    },
                    onDragCancel = {
                        isDragging = false
                        cancelFlip()
                    },
                    onDragEnd = {
                        val cur = dragOffset
                        isDragging = false
                        when {
                            cur > 0.20f && latestPage < latestCount - 1 -> animateFlip(+1)
                            cur < -0.20f && latestPage > 0 -> animateFlip(-1)
                            else -> cancelFlip()
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        if (isDragging && !isFlipping) {
                            change.consume()
                            val delta = (-dragAmount / (widthPx * 0.80f))
                            val minP = if (latestPage > 0) -1f else -0.10f
                            val maxP = if (latestPage < latestCount - 1) 1f else 0.10f
                            dragOffset = (dragOffset + delta).coerceIn(minP, maxP)
                        }
                    },
                )
            },
    ) {
        // 1. Underlying destination page revealed seamlessly beneath the curling top sheet
        if (underPageIdx != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paperColor),
            ) {
                androidx.compose.runtime.key(underPageIdx) { pageContent(underPageIdx) }
                if (!useReduced) {
                    // Cast soft receding shadow onto the revealed page underneath the turning leaf
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = (1f - absP) * 0.28f)),
                    )
                }
            }
        }

        // 2. Active top book sheet curling/pivoting around left spine (forward) or right spine (back)
        val rotY = if (useReduced) 0f else if (dir >= 0) -absP * 172f else absP * 172f
        val sheetAlpha = if (useReduced) 1f - absP else 1f
        val showBackface = !useReduced && absP > 0.5f
        val foldShadowAlpha = if (useReduced) 0f else sin(absP * PI).toFloat() * 0.34f

        Surface(
            color = if (showBackface) backPaperColor else paperColor,
            shadowElevation = if (absP > 0.02f && !useReduced) (14f * sin(absP * PI).toFloat()).dp else 0.dp,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = rotY
                    transformOrigin = if (dir >= 0) TransformOrigin(0f, 0.5f) else TransformOrigin(1f, 0.5f)
                    cameraDistance = 16f * density
                    alpha = sheetAlpha
                    if (absP > 0.01f && !useReduced && !isDragging) {
                        translationX = if (dir >= 0) -absP * 12f else absP * 12f
                    }
                },
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (!showBackface) {
                    androidx.compose.runtime.key(pageIndex) { pageContent(pageIndex) }
                } else {
                    // Subtle warm paper reverse leaf texture so text never shows mirrored backwards
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to Color.Black.copy(alpha = 0.08f),
                                    0.45f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.14f),
                                ),
                            ),
                    )
                }
                if (foldShadowAlpha > 0.01f) {
                    // Dynamic spine crease gradient sweeping across page fold
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (dir >= 0) {
                                    Brush.horizontalGradient(
                                        0f to Color.Black.copy(alpha = foldShadowAlpha * 0.85f),
                                        0.35f to Color.White.copy(alpha = foldShadowAlpha * 0.22f),
                                        1f to Color.Black.copy(alpha = foldShadowAlpha * 0.25f),
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        0f to Color.Black.copy(alpha = foldShadowAlpha * 0.25f),
                                        0.65f to Color.White.copy(alpha = foldShadowAlpha * 0.22f),
                                        1f to Color.Black.copy(alpha = foldShadowAlpha * 0.85f),
                                    )
                                },
                            ),
                    )
                }
            }
        }

        // 3. Subtle page footer pill with accessible prev/next triggers (works for touch & keyboard)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
                .clip(CircleShape)
                .background(inkColor.copy(alpha = 0.08f))
                .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
            Text(
                text = "‹",
                color = if (pageIndex > 0) accentColor else inkColor.copy(alpha = 0.25f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = pageIndex > 0) { animateFlip(-1) }
                    .padding(horizontal = 6.dp),
            )
            Text(
                text = "Page ${pageIndex + 1} of $pageCount",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = inkColor.copy(alpha = 0.72f),
            )
            Text(
                text = "›",
                color = if (pageIndex < pageCount - 1) accentColor else inkColor.copy(alpha = 0.25f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = pageIndex < pageCount - 1) { animateFlip(+1) }
                    .padding(horizontal = 6.dp),
            )
        }
    }
}
