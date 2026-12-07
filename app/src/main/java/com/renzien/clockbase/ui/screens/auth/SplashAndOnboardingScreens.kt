package com.renzien.clockbase.ui.screens.auth

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.ui.components.ClockBaseLogoMark
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.theme.ClockBaseColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 01 · Splash Screen (Herghys Studio · Version 1.0)
 * Logo ClockBase menggunakan SharedElement agar meluncur mulus ke halaman Login!
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.SplashScreen(
    animatedVisibilityScope: AnimatedVisibilityScope,
    isLoggedIn: Boolean,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    val logoScale = remember { Animatable(0.7f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        delay(1300)
        if (isLoggedIn) {
            onNavigateToDashboard()
        } else {
            onNavigateToOnboarding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.SplashGradient)
            .safeDrawingPadding()
    ) {
        // Cincin dekoratif konsentris halus
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.11f),
                radius = size.minDimension * 0.44f,
                style = Stroke(width = 48f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.minDimension * 0.64f,
                style = Stroke(width = 34f)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
                .graphicsLayer { alpha = contentAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ClockBaseLogoMark(
                boxSize = 96.dp,
                modifier = Modifier
                    .sharedElement(
                        rememberSharedContentState(key = "clockbase_logo"),
                        animatedVisibilityScope
                    )
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                    }
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = "ClockBase",
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp),
                color = Color.White
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Smart HRIS & Employee Self-Service",
                style = MaterialTheme.typography.bodyLarge,
                color = ClockBaseColors.SoftCyan,
                textAlign = TextAlign.Center
            )
        }

        // Footer sesuai revisi: Herghys Studio & Version 1.0
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .graphicsLayer { alpha = contentAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Herghys Studio",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Version 1.0",
                style = MaterialTheme.typography.labelMedium,
                color = ClockBaseColors.SoftCyan
            )
        }
    }
}

private data class OnboardingSlide(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val badge: String
)

/**
 * 02 · Onboarding Screen (HorizontalPager + Animasi Floating & Pill Indicator)
 */
@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    onGoToLogin: () -> Unit
) {
    val slides = remember {
        listOf(
            OnboardingSlide(
                title = "Kelola Kehadiran & HR\ndalam Satu Genggaman",
                description = "Absensi selfie & GPS akurat, pengajuan cuti, klaim reimburse, hingga slip gaji terenkripsi langsung dari smartphone Anda.",
                icon = Icons.Rounded.LocationOn,
                badge = "Selfie & GPS Geofencing"
            ),
            OnboardingSlide(
                title = "Ajukan Cuti, Lembur &\nReimburse Tanpa Ribet",
                description = "Pantau sisa kuota cuti, deteksi jadwal tim, scan struk otomatis, dan ikuti status persetujuan secara real-time.",
                icon = Icons.Rounded.EventAvailable,
                badge = "Employee Self-Service"
            ),
            OnboardingSlide(
                title = "Aman, Jelas & Nyaman\nuntuk Semua Usia",
                description = "Tampilan bersih dengan kontras tinggi, tombol ramah sentuh, serta perlindungan PIN & Biometrik untuk data slip gaji.",
                icon = Icons.Rounded.VerifiedUser,
                badge = "Terenkripsi & All-Ages UX"
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    // Animasi melayang lembut pada ilustrasi
    val infinite = rememberInfiniteTransition(label = "float")
    val floatOffset by infinite.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.PureWhite)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Tombol Lewati kanan atas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "Lewati",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = ClockBaseColors.DeepCyan,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onGoToLogin() }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        // Pager 3 Slide
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            val slide = slides[page]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .graphicsLayer { translationY = floatOffset }
                        .clip(CircleShape)
                        .background(ClockBaseColors.SoftCyan),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(ClockBaseColors.BrandGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = slide.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(72.dp)
                        )
                    }
                }
                Spacer(Modifier.height(22.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(ClockBaseColors.SoftCyanSurface)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = slide.badge,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ClockBaseColors.DeepCyan
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = slide.title,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = slide.description,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }

        // Indikator Pill Animasi + Tombol CTA
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(slides.size) { index ->
                    val active = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (active) 28.dp else 8.dp,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "dot_w"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (active) ClockBaseColors.DeepCyan else ClockBaseColors.CyanBorderFocus
                            )
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            val isLast = pagerState.currentPage == slides.lastIndex
            ClockBasePrimaryButton(
                text = if (isLast) "Mulai Sekarang" else "Lanjut",
                leadingIcon = if (isLast) null else Icons.Rounded.ArrowForward,
                onClick = {
                    if (isLast) {
                        onFinish()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                }
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Sudah punya akun? Masuk",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = ClockBaseColors.DeepCyan,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onGoToLogin() }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}