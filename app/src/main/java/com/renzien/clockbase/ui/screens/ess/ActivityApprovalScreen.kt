package com.renzien.clockbase.ui.screens.ess

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseSecondaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTextField
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.screens.finance.FinanceUiState
import com.renzien.clockbase.ui.theme.ClockBaseColors
import com.renzien.clockbase.util.formatRupiah

/**
 * 16 · Aktivitas & Persetujuan + 34 · Modal Alasan Penolakan
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ActivityApprovalScreen(
    essState: EssUiState,
    financeState: FinanceUiState,
    onApprove: (String) -> Unit,
    onReject: (String, String) -> Unit
) {
    var selectedSegment by remember { mutableIntStateOf(0) } // 0 = Perlu Persetujuan, 1 = Pengajuan Saya
    var rejectTarget by remember { mutableStateOf<ApprovalItem?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    val rejectPresets = remember {
        listOf(
            "Jadwal bentrok dengan proyek",
            "Lampiran belum lengkap",
            "Kuota tim di tanggal tersebut penuh"
        )
    }

    val mySubmissions = remember(
        financeState.leaveRequests,
        financeState.overtimeRequests,
        financeState.reimburseClaims,
        financeState.kasbonRequests
    ) {
        buildList {
            financeState.leaveRequests.forEach {
                add(Triple("Cuti · ${it.type}", "${it.startDate} (${it.totalDays} hr)", it.status))
            }
            financeState.overtimeRequests.forEach {
                add(Triple("Lembur · ${it.date}", "${it.durationHours} jam · ${formatRupiah(it.estimatedPay)}", it.status))
            }
            financeState.reimburseClaims.forEach {
                add(Triple("Reimburse · ${it.merchantName}", "${it.category} · ${formatRupiah(it.amount)}", it.status))
            }
            financeState.kasbonRequests.forEach {
                add(Triple("Kasbon · ${it.tenorMonths} Bln", formatRupiah(it.amount), it.status))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .statusBarsPadding()
    ) {
        ClockBaseTopBar(title = "Aktivitas & Persetujuan")

        // Segmented Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ClockBaseColors.PureWhite)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SegmentButton(
                label = "Persetujuan (${essState.pendingApprovalCount})",
                selected = selectedSegment == 0,
                modifier = Modifier.weight(1f),
                onClick = { selectedSegment = 0 }
            )
            SegmentButton(
                label = "Pengajuan Saya (${mySubmissions.size})",
                selected = selectedSegment == 1,
                modifier = Modifier.weight(1f),
                onClick = { selectedSegment = 1 }
            )
        }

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
                            .background(ClockBaseColors.SoftCyan)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(18.dp))
                        Text(
                            text = essState.statusMessage.orEmpty(),
                            style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.DeepCyan, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            if (selectedSegment == 0) {
                itemsIndexed(
                    items = essState.approvals,
                    key = { _, item -> item.id }
                ) { index, item ->
                    StaggeredEntrance(index = index, delayPerItemMs = 45) {
                        ApprovalCard(
                            item = item,
                            onApprove = { onApprove(item.id) },
                            onOpenRejectModal = {
                                rejectTarget = item
                                rejectReason = ""
                            }
                        )
                    }
                }
            } else {
                if (mySubmissions.isEmpty()) {
                    item {
                        ClockBaseCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(ClockBaseColors.SoftCyan),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.TaskAlt, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(32.dp))
                                }
                                Spacer(Modifier.height(12.dp))
                                Text("Belum Ada Pengajuan Aktif", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Pengajuan Cuti, Lembur, Reimburse, dan Kasbon yang Anda kirim dari Beranda akan muncul otomatis di sini.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(mySubmissions) { index, (title, subtitle, status) ->
                        StaggeredEntrance(index = index, delayPerItemMs = 40) {
                            MySubmissionRowCard(title = title, subtitle = subtitle, status = status)
                        }
                    }
                }
            }
        }
    }

    // 34 · Modal Alasan Penolakan
    rejectTarget?.let { target ->
        ModalBottomSheet(
            onDismissRequest = { rejectTarget = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ClockBaseColors.PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ClockBaseStatusBadge(
                    text = "Konfirmasi Penolakan",
                    backgroundColor = ClockBaseColors.ErrorBg,
                    contentColor = ClockBaseColors.ErrorText,
                    icon = Icons.Rounded.WarningAmber
                )
                Text("Alasan Menolak Pengajuan", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${target.requesterName} · ${target.category} (${target.dateLabel})",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text("Pilih alasan cepat:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rejectPresets.forEach { preset ->
                        val active = rejectReason == preset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) ClockBaseColors.ErrorText else ClockBaseColors.ErrorBg)
                                .clickable { rejectReason = preset }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = preset,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (active) Color.White else ClockBaseColors.ErrorText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                ClockBaseTextField(
                    label = "Alasan Penolakan (Ditampilkan ke Karyawan)",
                    value = rejectReason,
                    onValueChange = { rejectReason = it },
                    placeholder = "Tuliskan alasan spesifik penolakan...",
                    singleLine = false
                )

                ClockBasePrimaryButton(
                    text = "Konfirmasi Penolakan",
                    leadingIcon = Icons.Rounded.Cancel,
                    containerColor = ClockBaseColors.ErrorText,
                    onClick = {
                        onReject(target.id, rejectReason)
                        rejectTarget = null
                    }
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SegmentButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) ClockBaseColors.DeepCyan else ClockBaseColors.IceCyan,
        animationSpec = tween(200),
        label = "seg_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else ClockBaseColors.TextSecondary,
        animationSpec = tween(200),
        label = "seg_fg"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(color = fg, fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
private fun ApprovalCard(
    item: ApprovalItem,
    onApprove: () -> Unit,
    onOpenRejectModal: () -> Unit
) {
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
            ClockBaseStatusBadge(
                text = item.category,
                backgroundColor = ClockBaseColors.SoftCyan,
                contentColor = ClockBaseColors.DeepCyan
            )
            ClockBaseStatusBadge(text = item.status, backgroundColor = bg, contentColor = fg, icon = icon)
        }
        Spacer(Modifier.height(8.dp))
        Text(item.requesterName, style = MaterialTheme.typography.titleMedium)
        Text("${item.department} · ${item.dateLabel}", style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(6.dp))
        Text(item.summary, style = MaterialTheme.typography.bodyMedium.copy(color = ClockBaseColors.TextPrimary))

        if (item.rejectReason.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Alasan penolakan: ${item.rejectReason}",
                style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.ErrorText)
            )
        }

        if (item.status == "Menunggu") {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClockBaseSecondaryButton(
                    text = "Tolak",
                    leadingIcon = Icons.Rounded.ThumbDown,
                    accentColor = ClockBaseColors.ErrorText,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenRejectModal
                )
                ClockBasePrimaryButton(
                    text = "Setujui",
                    leadingIcon = Icons.Rounded.ThumbUp,
                    containerColor = ClockBaseColors.SuccessText,
                    modifier = Modifier.weight(1f),
                    onClick = onApprove
                )
            }
        }
    }
}

@Composable
private fun MySubmissionRowCard(title: String, subtitle: String, status: String) {
    val (bg, fg, icon) = when (status) {
        "Disetujui", "Cair" -> Triple(ClockBaseColors.SuccessBg, ClockBaseColors.SuccessText, Icons.Rounded.CheckCircle)
        "Ditolak" -> Triple(ClockBaseColors.ErrorBg, ClockBaseColors.ErrorText, Icons.Rounded.Cancel)
        else -> Triple(ClockBaseColors.WarningBg, ClockBaseColors.WarningText, Icons.Rounded.HourglassTop)
    }

    ClockBaseCard(padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.width(8.dp))
            ClockBaseStatusBadge(text = status, backgroundColor = bg, contentColor = fg, icon = icon)
        }
    }
}
