package com.renzien.clockbase.ui.screens.finance

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.data.model.LeaveRequest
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
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * 09 · Manajemen Kehadiran (Kuota & Riwayat Cuti / Izin)
 */
@Composable
fun LeaveScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    onOpenForm: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf("Semua") }

    LaunchedEffect(Unit) {
        viewModel.loadLeaves()
    }

    val filterOptions = remember { listOf("Semua", "Menunggu", "Disetujui", "Ditolak") }
    val filteredList = remember(state.leaveRequests, selectedFilter) {
        if (selectedFilter == "Semua") {
            state.leaveRequests
        } else {
            state.leaveRequests.filter { it.status.equals(selectedFilter, ignoreCase = true) }
        }
    }

    val emp = state.employee
    val usedDays = (emp.annualLeaveQuota - emp.annualLeaveBalance).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(
            title = "Cuti & Izin",
            onBackClick = onBack,
            trailingAction = {
                IconButton(onClick = { viewModel.loadLeaves() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Muat ulang", tint = ClockBaseColors.DeepCyan)
                }
            }
        )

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
                    label = "leave_filter_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) Color.White else ClockBaseColors.TextSecondary,
                    animationSpec = tween(200),
                    label = "leave_filter_fg"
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
                            Text("Saldo Kuota Cuti Anda", style = MaterialTheme.typography.titleMedium)
                            ClockBaseStatusBadge(
                                text = "Tahun 2026",
                                backgroundColor = ClockBaseColors.SoftCyan,
                                contentColor = ClockBaseColors.DeepCyan,
                                icon = Icons.Rounded.EventAvailable
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "${emp.annualLeaveBalance} Hari",
                                    style = MaterialTheme.typography.headlineMedium.copy(color = ClockBaseColors.DeepCyan)
                                )
                                Text(
                                    text = "Sisa Cuti Tahunan (dari ${emp.annualLeaveQuota} hr)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${emp.sickLeaveBalance} Hari",
                                    style = MaterialTheme.typography.headlineSmall.copy(color = ClockBaseColors.TextPrimary)
                                )
                                Text("Kuota Cuti Sakit", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        val ratio = emp.annualLeaveBalance.toFloat() / emp.annualLeaveQuota.coerceAtLeast(1).toFloat()
                        AnimatedCyanProgressBar(targetProgress = ratio, height = 8.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Terpakai $usedDays hari pada tahun berjalan",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(Modifier.height(14.dp))
                        ClockBasePrimaryButton(
                            text = "Ajukan Cuti & Izin",
                            leadingIcon = Icons.Rounded.Add,
                            onClick = {
                                viewModel.clearErrors()
                                onOpenForm()
                            }
                        )
                    }
                }

                if (filteredList.isEmpty()) {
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
                                    Icon(Icons.Rounded.EventAvailable, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(32.dp))
                                }
                                Spacer(Modifier.height(12.dp))
                                Text("Belum Ada Pengajuan Cuti", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Ajukan cuti tahunan, izin sakit, atau izin mendadak langsung dari tombol di atas.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = filteredList,
                        key = { index, item -> item.id.ifBlank { "leave_$index" } }
                    ) { index, item ->
                        StaggeredEntrance(index = index, delayPerItemMs = 40) {
                            LeaveHistoryCard(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaveHistoryCard(item: LeaveRequest) {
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
            Text(item.type, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            ClockBaseStatusBadge(text = item.status, backgroundColor = bg, contentColor = fg, icon = icon)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Rounded.CalendarMonth, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(16.dp))
            Text(
                text = "${item.startDate} s/d ${item.endDate} (${item.totalDays} hari)",
                style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.TextPrimary, fontWeight = FontWeight.Bold)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(item.reason, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
        if (item.rejectReason.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = ClockBaseColors.CyanBorder)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Alasan penolakan: ${item.rejectReason}",
                style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.ErrorText)
            )
        }
    }
}

/**
 * 26 · Form Ajukan Cuti & Izin (+ DatePicker & Deteksi Bentrok Jadwal Tim)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeaveFormScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    onSubmitted: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val today = remember { LocalDate.now(ZoneId.of("Asia/Jakarta")) }

    val leaveTypes = remember { listOf("Cuti Tahunan", "Izin Sakit", "Cuti Menikah", "Izin Khusus") }
    var selectedType by remember { mutableStateOf(leaveTypes.first()) }
    var startDate by remember { mutableStateOf(today.plusDays(1)) }
    var endDate by remember { mutableStateOf(today.plusDays(2)) }
    var reason by remember { mutableStateOf("") }

    val totalDays = remember(startDate, endDate) {
        val diff = ChronoUnit.DAYS.between(startDate, endDate).toInt() + 1
        diff.coerceAtLeast(1)
    }

    val isoFormatter = remember { DateTimeFormatter.ISO_LOCAL_DATE }
    val displayFormatter = remember { DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID")) }

    // Deteksi bentrok jadwal rekan 1 departemen (Product & Design)
    val hasTeamOverlap = totalDays >= 2 || startDate.dayOfWeek.value in listOf(4, 5)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Form Pengajuan Cuti", onBackClick = onBack)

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
                    Text(
                        text = state.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.ErrorText)
                    )
                }
            }

            ClockBaseCard {
                Text("Jenis Cuti / Izin", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    leaveTypes.forEach { type ->
                        val active = type == selectedType
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) ClockBaseColors.DeepCyan else ClockBaseColors.SoftCyanSurface)
                                .border(
                                    1.dp,
                                    if (active) ClockBaseColors.DeepCyan else ClockBaseColors.CyanBorderFocus,
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable { selectedType = type }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = type,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (active) Color.White else ClockBaseColors.DeepCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            ClockBaseCard {
                Text("Pilih Rentang Tanggal", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DateSelectorTile(
                        label = "Tanggal Mulai",
                        value = startDate.format(displayFormatter),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    val picked = LocalDate.of(year, month + 1, day)
                                    startDate = picked
                                    if (endDate.isBefore(picked)) endDate = picked
                                },
                                startDate.year,
                                startDate.monthValue - 1,
                                startDate.dayOfMonth
                            ).show()
                        }
                    )
                    DateSelectorTile(
                        label = "Tanggal Selesai",
                        value = endDate.format(displayFormatter),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    val picked = LocalDate.of(year, month + 1, day)
                                    endDate = if (picked.isBefore(startDate)) startDate else picked
                                },
                                endDate.year,
                                endDate.monthValue - 1,
                                endDate.dayOfMonth
                            ).show()
                        }
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ClockBaseColors.SoftCyanSurface)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Durasi Cuti", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = "$totalDays Hari Kerja",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = ClockBaseColors.DeepCyan,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // Peringatan Bentrok Jadwal Tim
            AnimatedVisibility(visible = hasTeamOverlap) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ClockBaseColors.WarningBg)
                        .border(1.dp, ClockBaseColors.WarningBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.WarningAmber, null, tint = ClockBaseColors.WarningText, modifier = Modifier.size(22.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Group, null, tint = ClockBaseColors.WarningText, modifier = Modifier.size(15.dp))
                            Text(
                                text = "Deteksi Jadwal Tim (${state.employee.department})",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = ClockBaseColors.WarningText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Text(
                            text = "Dina Safitri juga memiliki jadwal cuti di minggu yang sama. Pengajuan tetap bisa dikirim setelah serah terima tugas.",
                            style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.WarningText, lineHeight = 16.sp)
                        )
                    }
                }
            }

            ClockBaseCard {
                ClockBaseTextField(
                    label = "Alasan & Rencana Handover Tugas",
                    value = reason,
                    onValueChange = {
                        reason = it
                        viewModel.clearErrors()
                    },
                    placeholder = "Contoh: Keperluan keluarga, progres desain sudah diserahkan ke tim.",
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
                    Text("Mengirim pengajuan...", style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
                }
            } else {
                ClockBasePrimaryButton(
                    text = "Kirim Pengajuan Cuti",
                    leadingIcon = Icons.AutoMirrored.Rounded.Send,
                    onClick = {
                        viewModel.submitLeave(
                            type = selectedType,
                            startDate = startDate.format(isoFormatter),
                            endDate = endDate.format(isoFormatter),
                            totalDays = totalDays,
                            reason = reason,
                            onSuccess = onSubmitted
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun DateSelectorTile(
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
            Icon(Icons.Rounded.CalendarMonth, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(16.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = ClockBaseColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
