package com.renzien.clockbase.ui.screens.attendance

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseSecondaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.motion.AnimatedCheckmarkCircle
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.theme.ClockBaseColors

/**
 * 24 · Sukses Clock In / Clock Out (dengan AnimatedCheckmarkCircle & Bukti Foto Cloudflare)
 */
@Composable
fun AttendanceSuccessScreen(
    viewModel: AttendanceViewModel,
    onReturnDashboard: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val record = state.lastSubmittedRecord
    val isClockOut = state.lastSubmittedWasClockOut

    val recordedTime = if (isClockOut) {
        record?.clockOutTime.orEmpty().ifBlank { "--:--" }
    } else {
        record?.clockInTime.orEmpty().ifBlank { "--:--" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedCheckmarkCircle(size = 112.dp)

        Spacer(Modifier.height(20.dp))

        StaggeredEntrance(index = 0) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ClockBaseStatusBadge(
                    text = record?.status ?: "Tepat Waktu",
                    backgroundColor = ClockBaseColors.SuccessBg,
                    contentColor = ClockBaseColors.SuccessText,
                    icon = Icons.Rounded.CheckCircle
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (isClockOut) "Clock Out Berhasil!" else "Clock In Berhasil!",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Kehadiran Anda telah tercatat aman pada sistem ClockBase.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        StaggeredEntrance(index = 1) {
            ClockBaseCard {
                // Foto Selfie dari Cloudflare KV (atau fallback file lokal)
                val photoSource: Any? = record?.selfieUrl?.takeIf { it.isNotBlank() } ?: state.capturedPhotoFile
                if (photoSource != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = photoSource,
                            contentDescription = "Foto Selfie Tersimpan",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ClockBaseColors.SoftCyan)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ClockBaseStatusBadge(
                                text = if (record?.selfieUrl?.startsWith("http") == true) {
                                    "Tersimpan di Cloud"
                                } else {
                                    "Foto Terverifikasi"
                                },
                                backgroundColor = ClockBaseColors.SoftCyan,
                                contentColor = ClockBaseColors.DeepCyan,
                                icon = Icons.Rounded.CloudDone
                            )
                            Text(
                                text = "$recordedTime WIB",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = ClockBaseColors.DeepCyan,
                                    fontSize = 22.sp
                                )
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = ClockBaseColors.CyanBorder)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CalendarToday, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Tanggal: ${record?.dateKey.orEmpty()}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = ClockBaseColors.TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.LocationOn, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(16.dp))
                    Text(
                        text = record?.address.orEmpty().ifBlank { "Lokasi Terverifikasi" },
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp)
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        StaggeredEntrance(index = 2) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ClockBasePrimaryButton(
                    text = "Kembali ke Beranda",
                    leadingIcon = Icons.Rounded.Home,
                    onClick = onReturnDashboard
                )
                ClockBaseSecondaryButton(
                    text = "Lihat Riwayat Absensi",
                    leadingIcon = Icons.Rounded.History,
                    onClick = onOpenHistory
                )
            }
        }
    }
}
