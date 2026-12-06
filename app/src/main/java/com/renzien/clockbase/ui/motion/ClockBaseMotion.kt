package com.renzien.clockbase.ui.motion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.renzien.clockbase.ui.theme.ClockBaseColors
import kotlinx.coroutines.delay

object ClockBaseMotion {
    // Material 3 Emphasized Curves (halus & nyaman untuk semua umur)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    // Transisi Shared Axis Z untuk navigasi antar halaman fitur
    fun sharedAxisZEnter(): EnterTransition =
        fadeIn(tween(320, easing = EmphasizedDecelerate)) +
                scaleIn(
                    initialScale = 0.93f,
                    animationSpec = tween(360, easing = EmphasizedDecelerate)
                ) +
                slideInVertically(
                    initialOffsetY = { (it * 0.04f).toInt() },
                    animationSpec = tween(360, easing = EmphasizedDecelerate)
                )

    fun sharedAxisZExit(): ExitTransition =
        fadeOut(tween(220, easing = EmphasizedAccelerate)) +
                scaleOut(
                    targetScale = 1.04f,
                    animationSpec = tween(240, easing = EmphasizedAccelerate)
                )

    fun sharedAxisZPopEnter(): EnterTransition =
        fadeIn(tween(280, easing = EmphasizedDecelerate)) +
                scaleIn(
                    initialScale = 1.04f,
                    animationSpec = tween(320, easing = EmphasizedDecelerate)
                )

    fun sharedAxisZPopExit(): ExitTransition =
        fadeOut(tween(220, easing = EmphasizedAccelerate)) +
                scaleOut(
                    targetScale = 0.93f,
                    animationSpec = tween(260, easing = EmphasizedAccelerate)
                ) +
                slideOutVertically(
                    targetOffsetY = { (it * 0.04f).toInt() },
                    animationSpec = tween(260, easing = EmphasizedAccelerate)
                )
}

/**
 * Efek sentuh organik (scale 0.96f dengan spring + haptic ringan)
 */
fun Modifier.bounceClick(
    enabled: Boolean = true,
    scaleDown: Float = 0.96f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) scaleDown else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounce_scale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled
        ) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
}

/**
 * Animasi masuk berurutan (staggered) untuk kartu & daftar
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    delayPerItemMs: Int = 55,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index * delayPerItemMs).toLong())
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(320, easing = ClockBaseMotion.EmphasizedDecelerate)) +
                slideInVertically(
                    initialOffsetY = { 28 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ) +
                scaleIn(initialScale = 0.96f, animationSpec = tween(320))
    ) {
        content()
    }
}

/**
 * Progress bar animasi organik untuk Cuti, Plafon Reimburse, Tugas, & KPI
 */
@Composable
fun AnimatedCyanProgressBar(
    targetProgress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    trackColor: Color = ClockBaseColors.SoftCyan,
    fillColor: Color = ClockBaseColors.PrimaryCyan
) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(targetProgress) { started = true }

    val progress by animateFloatAsState(
        targetValue = if (started) targetProgress.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "progress_fill"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .fillMaxHeight()
                .clip(RoundedCornerShape(999.dp))
                .background(fillColor)
        )
    }
}

/**
 * Animasi gambar centang (path drawing) untuk layar Sukses Clock In
 */
@Composable
fun AnimatedCheckmarkCircle(
    modifier: Modifier = Modifier,
    size: Dp = 104.dp,
    circleColor: Color = ClockBaseColors.SuccessMain,
    haloColor: Color = ClockBaseColors.SuccessBg
) {
    val scale = remember { Animatable(0.5f) }
    val checkProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        checkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = ClockBaseMotion.EmphasizedDecelerate)
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .clip(CircleShape)
            .background(haloColor),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.72f)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(size * 0.38f)) {
                val fullPath = Path().apply {
                    moveTo(this@Canvas.size.width * 0.14f, this@Canvas.size.height * 0.52f)
                    lineTo(this@Canvas.size.width * 0.42f, this@Canvas.size.height * 0.78f)
                    lineTo(this@Canvas.size.width * 0.88f, this@Canvas.size.height * 0.24f)
                }
                val dstPath = Path()
                val measure = PathMeasure()
                measure.setPath(fullPath, false)
                measure.getSegment(0f, measure.length * checkProgress.value, dstPath, true)

                drawPath(
                    path = dstPath,
                    color = Color.White,
                    style = Stroke(
                        width = 9f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}