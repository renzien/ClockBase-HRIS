package com.renzien.clockbase.ui.screens.ess

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTextField
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.AnimatedCyanProgressBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.theme.ClockBaseColors
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private data class OfficeSpaceOption(
    val name: String,
    val floor: String,
    val capacity: String,
    val facilities: String
)

/**
 * 14 · Spaces & Fasilitas (Booking Ruang Rapat & Focus Pod + Firestore)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SpacesScreen(
    essState: EssUiState,
    onLoadBookings: () -> Unit,
    onBookSpace: (spaceName: String, date: String, timeSlot: String, purpose: String, onSuccess: () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) {
        onLoadBookings()
    }

    val spaces = remember {
        listOf(
            OfficeSpaceOption("Ruang Rapat Garuda", "Lantai 12 · Sayap Barat", "12 Orang", "4K TV, Whiteboard, Video Conf"),
            OfficeSpaceOption("Ruang Diskusi Cyan", "Lantai 11 · Dekat Pantry", "6 Orang", "Smart Board & HDMI Wireless"),
            OfficeSpaceOption("Focus Pod A", "Lantai 11 · Quiet Zone", "1 Orang", "Kedap Suara & Meja Ergonomis"),
            OfficeSpaceOption("Studio Kolaborasi", "Lantai 12 · Creative Hub", "8 Orang", "Papan Ideation & Proyektor")
        )
    }

    var bookingTarget by remember { mutableStateOf<OfficeSpaceOption?>(null) }
    var selectedSlot by remember { mutableStateOf("10:00 - 11:30") }
    var purpose by remember { mutableStateOf("") }
    val todayIso = remember { LocalDate.now(ZoneId.of("Asia/Jakarta")).format(DateTimeFormatter.ISO_LOCAL_DATE) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Spaces & Fasilitas", onBackClick = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AnimatedVisibility(visible = essState.statusMessage != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ClockBaseColors.SuccessBg)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = ClockBaseColors.SuccessText, modifier = Modifier.size(18.dp))
                        Text(
                            essState.statusMessage.orEmpty(),
                            style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.SuccessText, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            item {
                Text("Ruang & Pod Tersedia", style = MaterialTheme.typography.titleMedium)
            }

            itemsIndexed(spaces) { index, space ->
                StaggeredEntrance(index = index, delayPerItemMs = 40) {
                    ClockBaseCard(padding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ClockBaseColors.SoftCyan),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.MeetingRoom, null, tint = ClockBaseColors.DeepCyan)
                                }
                                Column {
                                    Text(space.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(space.floor, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            ClockBaseStatusBadge(
                                text = space.capacity,
                                backgroundColor = ClockBaseColors.SoftCyanSurface,
                                contentColor = ClockBaseColors.DeepCyan,
                                icon = Icons.Rounded.Groups
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Fasilitas: ${space.facilities}", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
                        Spacer(Modifier.height(12.dp))
                        ClockBasePrimaryButton(
                            text = "Pesan Ruang Ini",
                            leadingIcon = Icons.Rounded.EventAvailable,
                            onClick = {
                                bookingTarget = space
                                purpose = ""
                            }
                        )
                    }
                }
            }

            if (essState.spaceBookings.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("Reservasi Saya", style = MaterialTheme.typography.titleMedium)
                }
                itemsIndexed(essState.spaceBookings) { idx, bk ->
                    StaggeredEntrance(index = idx, delayPerItemMs = 35) {
                        ClockBaseCard(padding = 14.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(bk.spaceName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                ClockBaseStatusBadge(
                                    text = bk.status,
                                    backgroundColor = ClockBaseColors.SuccessBg,
                                    contentColor = ClockBaseColors.SuccessText,
                                    icon = Icons.Rounded.CheckCircle
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("${bk.date} · ${bk.timeSlot}", style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.DeepCyan))
                            Text(bk.purpose, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
                        }
                    }
                }
            }
        }
    }

    bookingTarget?.let { space ->
        ModalBottomSheet(
            onDismissRequest = { bookingTarget = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ClockBaseColors.PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Pesan ${space.name}", style = MaterialTheme.typography.headlineSmall)
                Text("Tanggal: $todayIso · Pilih slot waktu:", style = MaterialTheme.typography.bodyMedium)

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("09:00 - 10:00", "10:00 - 11:30", "13:30 - 15:00", "15:30 - 17:00").forEach { slot ->
                        val active = selectedSlot == slot
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) ClockBaseColors.DeepCyan else ClockBaseColors.SoftCyanSurface)
                                .clickable { selectedSlot = slot }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                slot,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (active) Color.White else ClockBaseColors.DeepCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = essState.errorMessage != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Error, null, tint = ClockBaseColors.ErrorText, modifier = Modifier.size(16.dp))
                        Text(essState.errorMessage.orEmpty(), style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.ErrorText))
                    }
                }

                ClockBaseTextField(
                    label = "Agenda Rapat / Keperluan",
                    value = purpose,
                    onValueChange = { purpose = it },
                    placeholder = "Contoh: Design Critique Sprint Q4"
                )

                ClockBasePrimaryButton(
                    text = "Konfirmasi Pemesanan",
                    leadingIcon = Icons.Rounded.Schedule,
                    onClick = {
                        onBookSpace(space.name, todayIso, selectedSlot, purpose) {
                            bookingTarget = null
                        }
                    }
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

/**
 * 15 · Talent & Report KPI (Gauge Skor KPI Beranimasi + OKR + Feedback Manajer)
 */
@Composable
fun TalentScreen(
    essState: EssUiState,
    onBack: () -> Unit
) {
    val score = essState.employee.kpiScore.coerceIn(0, 100)
    val gaugeAnim = remember { Animatable(0f) }

    LaunchedEffect(score) {
        gaugeAnim.animateTo(
            targetValue = score / 100f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )
    }

    val okrs = remember {
        listOf(
            Triple("Design System ClockBase Mobile & Web", "98%", 0.98f),
            Triple("Usability Testing All-Ages UX", "90%", 0.90f),
            Triple("Penyelesaian Pelatihan Kepatuhan", "85%", 0.85f)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Talent & Laporan KPI", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StaggeredEntrance(index = 0) {
                ClockBaseCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(108.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = ClockBaseColors.SoftCyan,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 22f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = ClockBaseColors.DeepCyan,
                                    startAngle = -90f,
                                    sweepAngle = 360f * gaugeAnim.value,
                                    useCenter = false,
                                    style = Stroke(width = 22f, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$score", style = MaterialTheme.typography.headlineMedium.copy(color = ClockBaseColors.DeepCyan))
                                Text("/100", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ClockBaseStatusBadge(
                                text = "Predikat: Sangat Baik",
                                backgroundColor = ClockBaseColors.SuccessBg,
                                contentColor = ClockBaseColors.SuccessText,
                                icon = Icons.Rounded.WorkspacePremium
                            )
                            Text("Evaluasi Kinerja Q4 2026", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${essState.employee.fullName} · ${essState.employee.department}",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            StaggeredEntrance(index = 1) {
                ClockBaseCard {
                    Text("Pencapaian OKR Kuartal Ini", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    okrs.forEach { (title, pctText, ratio) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(title, style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.TextPrimary, fontWeight = FontWeight.Bold))
                            Text(pctText, style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.DeepCyan, fontWeight = FontWeight.Bold))
                        }
                        Spacer(Modifier.height(5.dp))
                        AnimatedCyanProgressBar(targetProgress = ratio, height = 7.dp)
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }

            StaggeredEntrance(index = 2) {
                ClockBaseCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(20.dp))
                        Text("Umpan Balik Atasan", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "\"Konsisten menjaga kualitas desain ramah semua usia dan kolaborasi lintas tim Engineering sangat solid selama sprint ClockBase v1.0.\"",
                        style = MaterialTheme.typography.bodyMedium.copy(color = ClockBaseColors.TextPrimary, lineHeight = 22.sp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("— Raka Pratama · Engineering Lead", style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.DeepCyan, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
