package com.renzien.clockbase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBaseLogoMark
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseSecondaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTextField
import com.renzien.clockbase.ui.motion.AnimatedCheckmarkCircle
import com.renzien.clockbase.ui.motion.AnimatedCyanProgressBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.theme.ClockBaseColors
import com.renzien.clockbase.ui.theme.ClockBaseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClockBaseTheme {
                Stage1DesignSystemPreview()
            }
        }
    }
}

@Composable
private fun Stage1DesignSystemPreview() {
    var email by remember { mutableStateOf("carlene.lim@renzien.id") }
    var password by remember { mutableStateOf("ClockBase2026") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StaggeredEntrance(index = 0) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ClockBaseLogoMark(boxSize = 72.dp)
                Spacer(Modifier.height(10.dp))
                Text("ClockBase HRIS", style = MaterialTheme.typography.headlineMedium)
                Text("Herghys Studio · Version 1.0", style = MaterialTheme.typography.labelMedium)
            }
        }

        StaggeredEntrance(index = 1) {
            ClockBaseCard {
                Text("Verifikasi Komponen & Animasi Tahap 1", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClockBaseStatusBadge(
                        text = "Tepat Waktu",
                        backgroundColor = ClockBaseColors.SuccessBg,
                        contentColor = ClockBaseColors.SuccessText,
                        icon = Icons.Rounded.CheckCircle
                    )
                    ClockBaseStatusBadge(
                        text = "Menunggu",
                        backgroundColor = ClockBaseColors.WarningBg,
                        contentColor = ClockBaseColors.WarningText,
                        icon = Icons.Rounded.Warning
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text("Kuota Cuti Tahunan (9 dari 12 Hari)", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(6.dp))
                AnimatedCyanProgressBar(targetProgress = 0.75f)
            }
        }

        StaggeredEntrance(index = 2) {
            ClockBaseCard {
                ClockBaseTextField(
                    label = "Email Kantor",
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "nama@perusahaan.id",
                    badgeText = "✓ Valid"
                )
                Spacer(Modifier.height(12.dp))
                ClockBaseTextField(
                    label = "Kata Sandi",
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Masukkan kata sandi",
                    isPassword = true
                )
            }
        }

        StaggeredEntrance(index = 3) {
            AnimatedCheckmarkCircle(size = 84.dp)
        }

        StaggeredEntrance(index = 4) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ClockBasePrimaryButton(
                    text = "Uji Efek Tekan Seamless",
                    leadingIcon = Icons.Rounded.Login,
                    onClick = { }
                )
                ClockBaseSecondaryButton(
                    text = "Masuk dengan Biometrik",
                    leadingIcon = Icons.Rounded.Fingerprint,
                    onClick = { }
                )
            }
        }
    }
}