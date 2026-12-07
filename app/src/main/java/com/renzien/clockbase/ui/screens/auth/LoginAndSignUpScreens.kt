package com.renzien.clockbase.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.renzien.clockbase.ui.components.ClockBaseLogoMark
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseSecondaryButton
import com.renzien.clockbase.ui.components.ClockBaseTextField
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.theme.ClockBaseColors
import com.renzien.clockbase.util.BiometricHelper

/**
 * 03 · Login Screen (+ Firebase Auth + Biometrik Face ID / Sidik Jari)
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.LoginScreen(
    animatedVisibilityScope: AnimatedVisibilityScope,
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onGoToSignUp: () -> Unit,
    onGoToForgotPassword: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var email by remember { mutableStateOf("carlene.lim@renzien.id") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(true) }
    var bioError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.PureWhite)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Mini Logo (terhubung SharedElement dengan Splash Screen!)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ClockBaseLogoMark(
                boxSize = 44.dp,
                containerColor = ClockBaseColors.SoftCyan,
                modifier = Modifier.sharedElement(
                    rememberSharedContentState(key = "clockbase_logo"),
                    animatedVisibilityScope
                )
            )
            Text(
                text = "ClockBase",
                style = MaterialTheme.typography.headlineSmall,
                color = ClockBaseColors.DeepCyan
            )
        }

        StaggeredEntrance(index = 0) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Selamat Datang Kembali", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Masuk menggunakan akun karyawan PT. Renzien Interactive Anda.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Banner Error Ramah Semua Usia (Ikon + Teks)
        val activeError = state.errorMessage ?: bioError
        AnimatedVisibility(visible = activeError != null) {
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
                    text = activeError.orEmpty(),
                    style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.ErrorText)
                )
            }
        }

        StaggeredEntrance(index = 1) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ClockBaseTextField(
                    label = "Email / ID Karyawan",
                    value = email,
                    onValueChange = {
                        email = it
                        bioError = null
                        viewModel.clearMessages()
                    },
                    placeholder = "nama@renzien.id",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                ClockBaseTextField(
                    label = "Kata Sandi",
                    value = password,
                    onValueChange = {
                        password = it
                        bioError = null
                        viewModel.clearMessages()
                    },
                    placeholder = "Masukkan kata sandi Anda",
                    isPassword = true
                )
            }
        }

        // Ingat saya & Lupa Kata Sandi
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { rememberMe = !rememberMe }
            ) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it },
                    colors = CheckboxDefaults.colors(checkedColor = ClockBaseColors.DeepCyan)
                )
                Text("Ingat saya", style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                text = "Lupa Kata Sandi?",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = ClockBaseColors.DeepCyan,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onGoToForgotPassword() }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }

        // Tombol Masuk (dengan Loading State)
        StaggeredEntrance(index = 2) {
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
                    text = "Masuk",
                    leadingIcon = Icons.Rounded.Login,
                    onClick = { viewModel.login(email, password, onLoginSuccess) }
                )
            }
        }

        // Pemisah
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = ClockBaseColors.CyanBorder)
            Text("atau masuk cepat", style = MaterialTheme.typography.labelMedium)
            HorizontalDivider(modifier = Modifier.weight(1f), color = ClockBaseColors.CyanBorder)
        }

        // Tombol Biometrik
        StaggeredEntrance(index = 3) {
            ClockBaseSecondaryButton(
                text = "Masuk dengan Biometrik",
                leadingIcon = Icons.Rounded.Fingerprint,
                onClick = {
                    val activity = context as? FragmentActivity
                    if (activity != null) {
                        BiometricHelper.authenticate(
                            activity = activity,
                            onSuccess = {
                                if (viewModel.isUserLoggedIn()) {
                                    onLoginSuccess()
                                } else {
                                    bioError = "Masuk pertama kali wajib memakai Email & Kata Sandi untuk mengaktifkan sesi biometrik."
                                }
                            },
                            onError = { msg -> bioError = msg }
                        )
                    }
                }
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Belum punya akun? ", style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Daftar Sekarang",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ClockBaseColors.DeepCyan
                ),
                modifier = Modifier.clickable { onGoToSignUp() }
            )
        }
    }
}

/**
 * 04 · Sign Up Screen (Daftar Akun Karyawan terhubung Kode Perusahaan)
 */
@Composable
fun SignUpScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit,
    onSignUpSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var companyCode by remember { mutableStateOf("RNZ-2026") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var acceptedTerms by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.PureWhite)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Daftar Akun", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Buat Akun Karyawan", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Lengkapi data di bawah untuk terhubung dengan workspace HR perusahaan Anda.",
                style = MaterialTheme.typography.bodyMedium
            )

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
                label = "Nama Lengkap",
                value = fullName,
                onValueChange = { fullName = it; viewModel.clearMessages() },
                placeholder = "Carlene Lim Haris"
            )
            ClockBaseTextField(
                label = "Email Kantor",
                value = email,
                onValueChange = { email = it; viewModel.clearMessages() },
                placeholder = "nama@renzien.id",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            ClockBaseTextField(
                label = "Kode Perusahaan",
                value = companyCode,
                onValueChange = { companyCode = it; viewModel.clearMessages() },
                placeholder = "RNZ-2026",
                badgeText = if (companyCode.equals("RNZ-2026", ignoreCase = true)) "✓ Terverifikasi" else null
            )
            ClockBaseTextField(
                label = "Kata Sandi",
                value = password,
                onValueChange = { password = it; viewModel.clearMessages() },
                placeholder = "Minimal 8 karakter",
                isPassword = true
            )
            ClockBaseTextField(
                label = "Konfirmasi Kata Sandi",
                value = confirmPassword,
                onValueChange = { confirmPassword = it; viewModel.clearMessages() },
                placeholder = "Ulangi kata sandi",
                isPassword = true
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { acceptedTerms = !acceptedTerms }
            ) {
                Checkbox(
                    checked = acceptedTerms,
                    onCheckedChange = { acceptedTerms = it },
                    colors = CheckboxDefaults.colors(checkedColor = ClockBaseColors.DeepCyan)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    "Saya menyetujui Syarat & Kebijakan Privasi ClockBase.",
                    style = MaterialTheme.typography.labelMedium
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
                    text = "Daftar Sekarang",
                    onClick = {
                        viewModel.signUp(
                            fullName = fullName,
                            email = email,
                            companyCode = companyCode,
                            password = password,
                            confirmPassword = confirmPassword,
                            acceptedTerms = acceptedTerms,
                            onSuccess = onSignUpSuccess
                        )
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Sudah punya akun? ", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Masuk",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = ClockBaseColors.DeepCyan
                    ),
                    modifier = Modifier.clickable { onBack() }
                )
            }
        }
    }
}