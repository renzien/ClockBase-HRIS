package com.renzien.clockbase.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseSecondaryButton
import com.renzien.clockbase.ui.components.ClockBaseTextField
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.theme.ClockBaseColors
import kotlinx.coroutines.delay

/**
 * 21 · Lupa Kata Sandi (Terhubung Firebase sendPasswordResetEmail)
 */
@Composable
fun ForgotPasswordScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit,
    onProceedToOtp: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var email by remember { mutableStateOf("carlene.lim@renzien.id") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.PureWhite)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Lupa Kata Sandi", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(ClockBaseColors.SoftCyan),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LockReset,
                    contentDescription = null,
                    tint = ClockBaseColors.DeepCyan,
                    modifier = Modifier.size(44.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Atur Ulang Kata Sandi", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Masukkan email kantor terdaftar. Kami akan mengirim tautan & kode verifikasi ke inbox Anda.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            AnimatedVisibility(visible = state.errorMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ClockBaseColors.ErrorBg)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Error, null, tint = ClockBaseColors.ErrorText, modifier = Modifier.size(20.dp))
                    Text(
                        state.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.ErrorText)
                    )
                }
            }

            ClockBaseTextField(
                label = "Email Kantor Terdaftar",
                value = email,
                onValueChange = { email = it; viewModel.clearMessages() },
                placeholder = "carlene.lim@renzien.id",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ClockBaseColors.SoftCyanSurface)
                    .border(1.dp, ClockBaseColors.CyanBorderFocus, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Info, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(20.dp))
                Text(
                    "Pastikan email aktif dan cek folder Spam jika pesan belum masuk dalam 1 menit.",
                    style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.DeepCyan)
                )
            }

            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(ClockBaseColors.DeepCyan),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp))
                }
            } else {
                ClockBasePrimaryButton(
                    text = "Kirim Kode Verifikasi",
                    onClick = { viewModel.sendPasswordReset(email, onProceedToOtp) }
                )
            }

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Kembali ke Halaman Masuk",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = ClockBaseColors.DeepCyan,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onBack() }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

/**
 * 22 · Verifikasi OTP (6 Kotak Besar Kontras Tinggi — All-Ages Friendly)
 */
@Composable
fun OtpVerificationScreen(
    email: String,
    onBack: () -> Unit,
    onVerified: () -> Unit
) {
    var otpCode by remember { mutableStateOf("") }
    var secondsLeft by remember { mutableIntStateOf(60) }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.PureWhite)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Verifikasi Kode OTP", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Masukkan Kode 6 Digit", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Kode verifikasi & tautan reset telah dikirim ke ${email.ifBlank { "email kantor Anda" }}.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // 6 Kotak OTP Besar (48x58.dp) dengan animasi pop per angka
            BasicTextField(
                value = otpCode,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() }.take(6)
                    otpCode = filtered
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                decorationBox = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        repeat(6) { index ->
                            val char = otpCode.getOrNull(index)?.toString().orEmpty()
                            val isFocused = otpCode.length == index
                            val isFilled = char.isNotEmpty()
                            val popScale by animateFloatAsState(
                                targetValue = if (isFilled) 1.04f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "otp_pop_$index"
                            )

                            Box(
                                modifier = Modifier
                                    .size(width = 48.dp, height = 58.dp)
                                    .graphicsLayer {
                                        scaleX = popScale
                                        scaleY = popScale
                                    }
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isFocused) ClockBaseColors.SoftCyan else ClockBaseColors.PureWhite)
                                    .border(
                                        width = if (isFocused || isFilled) 2.dp else 1.2.dp,
                                        color = if (isFocused || isFilled) ClockBaseColors.DeepCyan else ClockBaseColors.CyanBorderFocus,
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isFilled) char else if (isFocused) "|" else "",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp),
                                    color = if (isFocused && !isFilled) ClockBaseColors.DeepCyan else ClockBaseColors.TextPrimary
                                )
                            }
                        }
                    }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (secondsLeft > 0) {
                        "Kirim ulang dalam 00:${secondsLeft.toString().padStart(2, '0')}"
                    } else {
                        "Kirim ulang kode sekarang"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (secondsLeft == 0) ClockBaseColors.DeepCyan else ClockBaseColors.TextSecondary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.clickable(enabled = secondsLeft == 0) {
                        secondsLeft = 60
                    }
                )
                Text(
                    text = "Ubah Email",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = ClockBaseColors.DeepCyan,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.clickable { onBack() }
                )
            }

            Spacer(Modifier.height(4.dp))

            ClockBasePrimaryButton(
                text = "Verifikasi & Lanjutkan",
                enabled = otpCode.length == 6,
                onClick = onVerified
            )

            ClockBaseSecondaryButton(
                text = "Kembali ke Login",
                leadingIcon = Icons.Rounded.Email,
                onClick = onVerified
            )
        }
    }
}