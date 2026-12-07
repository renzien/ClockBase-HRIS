package com.renzien.clockbase.ui.screens.finance

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.data.model.OvertimeRequest
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTextField
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.theme.ClockBaseColors
import com.renzien.clockbase.util.formatRupiah
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * 10 · Lembur Screen (Ringkasan Jam & Estimasi Upah Lembur)
 */
@Composable
fun OvertimeScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    onOpenForm: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadOvertimes()
    }

    val totalHours = remember(state.overtimeRequests) {
        state.overtimeRequests.sumOf { it.durationHours }
    }
    val totalPay = remember(state.overtimeRequests) {
        state.overtimeRequests.sumOf { it.estimatedPay }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(
            title = "Pengajuan Lembur",
            onBackClick = onBack,
            trailingAction = {
                IconButton(onClick = { viewModel.loadOvertimes() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Muat ulang", tint = ClockBaseColors.DeepCyan)
                }
            }
        )

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ClockBaseColors.DeepCyan)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ClockBaseCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Akumulasi Lembur", style = MaterialTheme.typography.titleMedium)
                            ClockBaseStatusBadge(
                                text = "Sesuai Kepmenaker",
                                backgroundColor = ClockBaseColors.SoftCyan,
                                contentColor = ClockBaseColors.DeepCyan,
                                icon = Icons.Rounded.Schedule
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = String.format(Locale.forLanguageTag("id-ID"), "%.1f Jam", totalHours),
                                    style = MaterialTheme.typography.headlineMedium.copy(color = ClockBaseColors.DeepCyan)
                                )
                                Text("Total Durasi Tercatat", style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatRupiah(totalPay),
                                    style = MaterialTheme.typography.titleMedium.copy(color = ClockBaseColors.SuccessText)
                                )
                                Text("Estimasi Tambahan", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        ClockBasePrimaryButton(
                            text = "Ajukan Lembur Baru",
                            leadingIcon = Icons.Rounded.Add,
                            onClick = {
                                viewModel.clearErrors()
                                onOpenForm()
                            }
                        )
                    }
                }

                if (state.overtimeRequests.isEmpty()) {
                    item {
                        ClockBaseCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(ClockBaseColors.SoftCyan),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Schedule, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(32.dp))
                                }
                                Spacer(Modifier.height(12.dp))
                                Text("Belum Ada Riwayat Lembur", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Gunakan tombol di atas untuk mencatat jam lembur beserta kalkulasi otomatisnya.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = state.overtimeRequests,
                        key = { index, item -> item.id.ifBlank { "ot_$index" } }
                    ) { index, item ->
                        StaggeredEntrance(index = index, delayPerItemMs = 40) {
                            OvertimeHistoryCard(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OvertimeHistoryCard(item: OvertimeRequest) {
    val (bg, fg, icon) = when (item.status) {
        "Disetujui" -> Triple(ClockBaseColors.SuccessBg, ClockBaseColors.SuccessText, Icons.Rounded.CheckCircle)
        "Ditolak" -> Triple(ClockBaseColors.ErrorBg, ClockBaseColors.ErrorText, Icons.Rounded.Cancel)
        else -> Triple(ClockBaseColors.WarningBg, ClockBaseColors.WarningText, Icons.Rounded.HourglassTop)
    }

    ClockBaseCard(padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${item.date} · ${item.startTime} - ${item.endTime}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            ClockBaseStatusBadge(text = item.status, backgroundColor = bg, contentColor = fg, icon = icon)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClockBaseStatusBadge(
                text = String.format(Locale.forLanguageTag("id-ID"), "%.1f Jam", item.durationHours),
                backgroundColor = ClockBaseColors.SoftCyan,
                contentColor = ClockBaseColors.DeepCyan
            )
            ClockBaseStatusBadge(
                text = formatRupiah(item.estimatedPay),
                backgroundColor = ClockBaseColors.SuccessBg,
                contentColor = ClockBaseColors.SuccessText
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(item.description, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
    }
}

/**
 * 28 · Form Ajukan Lembur (+ TimePicker & Kalkulator Estimasi Upah Otomatis)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OvertimeFormScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    onSubmitted: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var selectedDate by remember { mutableStateOf(LocalDate.now(ZoneId.of("Asia/Jakarta"))) }
    var startTime by remember { mutableStateOf(LocalTime.of(17, 30)) }
    var endTime by remember { mutableStateOf(LocalTime.of(19, 30)) }
    var description by remember { mutableStateOf("") }

    val durationHours = remember(startTime, endTime) {
        val minutes = ChronoUnit.MINUTES.between(startTime, endTime)
        if (minutes > 0) minutes / 60.0 else 0.0
    }
    val estimatedPay = remember(durationHours) {
        viewModel.calculateOvertimeEstimate(durationHours)
    }

    val isoFormatter = remember { DateTimeFormatter.ISO_LOCAL_DATE }
    val displayDateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.forLanguageTag("id-ID")) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Form Ajukan Lembur", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedVisibility(visible = state.errorMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ClockBaseColors.ErrorBg)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Error, null, tint = ClockBaseColors.ErrorText, modifier = Modifier.size(20.dp))
                    Text(state.errorMessage.orEmpty(), style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.ErrorText))
                }
            }

            ClockBaseCard {
                Text("Tanggal & Jam Lembur", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ClockBaseColors.IceCyan)
                        .border(1.dp, ClockBaseColors.CyanBorderFocus, RoundedCornerShape(14.dp))
                        .clickable {
                            DatePickerDialog(
                                context,
                                { _, y, m, d -> selectedDate = LocalDate.of(y, m + 1, d) },
                                selectedDate.year,
                                selectedDate.monthValue - 1,
                                selectedDate.dayOfMonth
                            ).show()
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(18.dp))
                    Text(
                        text = selectedDate.format(displayDateFormatter),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TimeSelectorTile(
                        label = "Jam Mulai",
                        value = startTime.format(timeFormatter),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, min -> startTime = LocalTime.of(h, min) },
                                startTime.hour,
                                startTime.minute,
                                true
                            ).show()
                        }
                    )
                    TimeSelectorTile(
                        label = "Jam Selesai",
                        value = endTime.format(timeFormatter),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, min -> endTime = LocalTime.of(h, min) },
                                endTime.hour,
                                endTime.minute,
                                true
                            ).show()
                        }
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text("Pintasan Durasi dari Jam Mulai", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 2, 3, 4).forEach { hrs ->
                        val active = durationHours == hrs.toDouble()
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) ClockBaseColors.DeepCyan else ClockBaseColors.SoftCyanSurface)
                                .clickable { endTime = startTime.plusHours(hrs.toLong()) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "+$hrs Jam",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (active) Color.White else ClockBaseColors.DeepCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            // Kartu Kalkulator Estimasi Upah Lembur Live
            ClockBaseCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Calculate, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(20.dp))
                    Text("Kalkulator Estimasi Upah Lembur", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ClockBaseColors.SoftCyanSurface)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Durasi Terhitung", style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = String.format(Locale.forLanguageTag("id-ID"), "%.1f Jam", durationHours),
                                style = MaterialTheme.typography.titleMedium.copy(color = ClockBaseColors.TextPrimary)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Estimasi Upah", style = MaterialTheme.typography.labelSmall)
                            AnimatedContent(
                                targetState = formatRupiah(estimatedPay),
                                transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(140))) },
                                label = "ot_pay_anim"
                            ) { payText ->
                                Text(
                                    text = payText,
                                    style = MaterialTheme.typography.headlineSmall.copy(color = ClockBaseColors.DeepCyan)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Rumus otomatis: Jam ke-1 (1.5x) + jam berikutnya (2.0x) tarif per jam.",
                    style = MaterialTheme.typography.labelSmall
                )
            }

            ClockBaseCard {
                ClockBaseTextField(
                    label = "Deskripsi Pekerjaan Lembur",
                    value = description,
                    onValueChange = {
                        description = it
                        viewModel.clearErrors()
                    },
                    placeholder = "Contoh: Finalisasi aset desain sprint Q4 & sinkronisasi dengan tim Android.",
                    singleLine = false
                )
            }

            if (state.isSubmitting) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(ClockBaseColors.DeepCyan),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Menyimpan pengajuan...", style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
                }
            } else {
                ClockBasePrimaryButton(
                    text = "Kirim Pengajuan Lembur",
                    leadingIcon = Icons.AutoMirrored.Rounded.Send,
                    onClick = {
                        viewModel.submitOvertime(
                            date = selectedDate.format(isoFormatter),
                            startTime = startTime.format(timeFormatter),
                            endTime = endTime.format(timeFormatter),
                            durationHours = durationHours,
                            description = description,
                            onSuccess = onSubmitted
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun TimeSelectorTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ClockBaseColors.IceCyan)
            .border(1.dp, ClockBaseColors.CyanBorderFocus, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.TextMuted))
        Spacer(Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Rounded.AccessTime, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(16.dp))
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        }
    }
}
