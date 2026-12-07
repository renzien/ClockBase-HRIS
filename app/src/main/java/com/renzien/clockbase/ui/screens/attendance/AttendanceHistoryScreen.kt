package com.renzien.clockbase.ui.screens.attendance

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.renzien.clockbase.data.model.AttendanceRecord
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.AnimatedCyanProgressBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.motion.bounceClick
import com.renzien.clockbase.ui.theme.ClockBaseColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 08 · Riwayat Absensi (Rekap Kehadiran + Foto Bukti Cloudflare + Filter Status)
 */
@Composable
fun AttendanceHistoryScreen(
    viewModel: AttendanceViewModel,
    onBack: () -> Unit,
    onGoToCamera: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf("Semua") }
    var previewPhotoUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadHistory()
    }

    val filterOptions = remember { listOf("Semua", "Tepat Waktu", "Mode WFA", "Telat") }
    val filteredList = remember(state.historyList, selectedFilter) {
        if (selectedFilter == "Semua") {
            state.historyList
        } else {
            state.historyList.filter { it.status.equals(selectedFilter, ignoreCase = true) }
        }
    }

    val onTimeCount = remember(state.historyList) {
        state.historyList.count { it.status == "Tepat Waktu" }
    }
    val wfaOrLateCount = remember(state.historyList) {
        state.historyList.count { it.status == "Mode WFA" || it.status == "Telat" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(
            title = "Riwayat Absensi",
            onBackClick = onBack,
            trailingAction = {
                IconButton(onClick = { viewModel.loadHistory() }) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Muat ulang",
                        tint = ClockBaseColors.DeepCyan
                    )
                }
            }
        )

        // Filter Chips Horizontal
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ClockBaseColors.PureWhite)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterOptions.forEach { option ->
                val selected = selectedFilter == option
                val bg by animateColorAsState(
                    targetValue = if (selected) ClockBaseColors.DeepCyan else ClockBaseColors.IceCyan,
                    animationSpec = tween(200),
                    label = "hist_filter_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) Color.White else ClockBaseColors.TextSecondary,
                    animationSpec = tween(200),
                    label = "hist_filter_fg"
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(bg)
                        .clickable { selectedFilter = option }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = fg,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        if (state.isLoadingHistory) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = ClockBaseColors.DeepCyan)
                    Spacer(Modifier.height(12.dp))
                    Text("Memuat riwayat absensi...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Kartu Ringkasan Rekap
                item {
                    ClockBaseCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Rekap Kehadiran Anda", style = MaterialTheme.typography.titleMedium)
                            ClockBaseStatusBadge(
                                text = "${state.historyList.size} Hari",
                                backgroundColor = ClockBaseColors.SoftCyan,
                                contentColor = ClockBaseColors.DeepCyan
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SummaryMetricColumn("Total Hadir", state.historyList.size.toString(), ClockBaseColors.DeepCyan)
                            SummaryMetricColumn("Tepat Waktu", onTimeCount.toString(), ClockBaseColors.SuccessText)
                            SummaryMetricColumn("WFA / Telat", wfaOrLateCount.toString(), ClockBaseColors.WarningText)
                        }
                        Spacer(Modifier.height(12.dp))
                        val ratio = if (state.historyList.isEmpty()) 0f else {
                            onTimeCount.toFloat() / state.historyList.size.toFloat()
                        }
                        AnimatedCyanProgressBar(targetProgress = ratio, height = 7.dp)
                    }
                }

                if (filteredList.isEmpty()) {
                    item {
                        ClockBaseCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(ClockBaseColors.SoftCyan),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = ClockBaseColors.DeepCyan,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Belum Ada Catatan Absensi",
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Catatan Clock In dan Clock Out selfie Anda akan langsung muncul di sini.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(16.dp))
                                ClockBasePrimaryButton(
                                    text = "Catat Kehadiran Sekarang",
                                    leadingIcon = Icons.Rounded.CameraAlt,
                                    onClick = onGoToCamera
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = filteredList,
                        key = { index, item -> item.id.ifBlank { "${item.dateKey}_$index" } }
                    ) { index, item ->
                        StaggeredEntrance(index = index, delayPerItemMs = 40) {
                            AttendanceHistoryRowCard(
                                record = item,
                                onPhotoClick = { url ->
                                    if (url.isNotBlank()) previewPhotoUrl = url
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog Perbesar Foto Selfie Bukti Absensi
    previewPhotoUrl?.let { url ->
        Dialog(onDismissRequest = { previewPhotoUrl = null }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ClockBaseColors.PureWhite
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Bukti Selfie Kehadiran", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { previewPhotoUrl = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    AsyncImage(
                        model = url,
                        contentDescription = "Foto Selfie",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ClockBaseColors.SoftCyan)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall.copy(color = color))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun AttendanceHistoryRowCard(
    record: AttendanceRecord,
    onPhotoClick: (String) -> Unit
) {
    val formattedDate = remember(record.dateKey) {
        runCatching {
            val date = LocalDate.parse(record.dateKey)
            date.format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.forLanguageTag("id-ID")))
        }.getOrDefault(record.dateKey)
    }

    val (badgeBg, badgeFg, badgeIcon) = when (record.status) {
        "Mode WFA" -> Triple(ClockBaseColors.SoftCyan, ClockBaseColors.DeepCyan, Icons.Rounded.WorkOutline)
        "Telat" -> Triple(ClockBaseColors.WarningBg, ClockBaseColors.WarningText, Icons.Rounded.Schedule)
        else -> Triple(ClockBaseColors.SuccessBg, ClockBaseColors.SuccessText, Icons.Rounded.CheckCircle)
    }

    ClockBaseCard(padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            ClockBaseStatusBadge(
                text = record.status,
                backgroundColor = badgeBg,
                contentColor = badgeFg,
                icon = badgeIcon
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (record.selfieUrl.isNotBlank()) {
                AsyncImage(
                    model = record.selfieUrl,
                    contentDescription = "Thumbnail Selfie",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(58.dp)
                        .bounceClick(scaleDown = 0.94f) { onPhotoClick(record.selfieUrl) }
                        .clip(RoundedCornerShape(12.dp))
                        .background(ClockBaseColors.SoftCyan)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ClockBaseColors.SoftCyan),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.CameraAlt, null, tint = ClockBaseColors.DeepCyan)
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.AccessTime, null, tint = ClockBaseColors.SuccessText, modifier = Modifier.size(14.dp))
                        Text(
                            text = "Masuk: ${record.clockInTime.take(5).ifBlank { "--:--" }}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = ClockBaseColors.TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.AccessTime, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(14.dp))
                        Text(
                            text = "Pulang: ${record.clockOutTime.take(5).ifBlank { "--:--" }}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = ClockBaseColors.TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                if (record.address.isNotBlank()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp), color = ClockBaseColors.CyanBorder)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, null, tint = ClockBaseColors.TextMuted, modifier = Modifier.size(14.dp))
                        Text(
                            text = record.address,
                            style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.TextSecondary),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
