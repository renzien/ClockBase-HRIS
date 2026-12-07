package com.renzien.clockbase.ui.screens.finance

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.data.model.KasbonRequest
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTextField
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.AnimatedCyanProgressBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.theme.ClockBaseColors
import com.renzien.clockbase.util.formatRupiah
import kotlin.math.roundToLong

/**
 * 13 · Kasbon & Pinjaman (Earned Wage Access · 0% Bunga Transparan)
 */
@Composable
fun KasbonScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadKasbons()
    }

    val activeKasbonTotal = remember(state.kasbonRequests) {
        state.kasbonRequests.filter { it.status != "Ditolak" }.sumOf { it.amount }
    }
    val remainingEwaLimit = (state.ewaAvailableLimit - activeKasbonTotal).coerceAtLeast(0L)

    var sliderValue by remember { mutableFloatStateOf(1_500_000f) }
    var selectedTenor by remember { mutableIntStateOf(1) }
    var reason by remember { mutableStateOf("") }
    var successBanner by remember { mutableStateOf(false) }

    val selectedAmount = ((sliderValue / 250_000f).roundToLong() * 250_000L)
        .coerceIn(500_000L, 4_500_000L)
    val adminFee = 15_000L
    val monthlyDeduction = (selectedAmount + adminFee) / selectedTenor

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(
            title = "Kasbon & Pinjaman (EWA)",
            onBackClick = onBack,
            trailingAction = {
                IconButton(onClick = { viewModel.loadKasbons() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Muat ulang", tint = ClockBaseColors.DeepCyan)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Limit Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(ClockBaseColors.BrandGradient)
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClockBaseStatusBadge(
                            text = "0% Bunga · Transparan",
                            backgroundColor = Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White,
                            icon = Icons.Rounded.Verified
                        )
                        Text(
                            text = "Limit Akses Gaji Lebih Awal Tersedia",
                            style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.SoftCyan)
                        )
                        Text(
                            text = formatRupiah(remainingEwaLimit),
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 28.sp, color = Color.White)
                        )
                        val ratio = remainingEwaLimit.toFloat() / state.ewaAvailableLimit.coerceAtLeast(1L).toFloat()
                        AnimatedCyanProgressBar(
                            targetProgress = ratio,
                            height = 7.dp,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            fillColor = Color.White
                        )
                    }
                }
            }

            item {
                AnimatedVisibility(visible = successBanner) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ClockBaseColors.SuccessBg)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = ClockBaseColors.SuccessText)
                        Text(
                            text = "Pengajuan kasbon terkirim ke HR & Finance untuk verifikasi pencairan.",
                            style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.SuccessText)
                        )
                    }
                }
            }

            item {
                AnimatedVisibility(visible = state.errorMessage != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ClockBaseColors.ErrorBg)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Error, null, tint = ClockBaseColors.ErrorText)
                        Text(
                            text = state.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.ErrorText)
                        )
                    }
                }
            }

            // Form Pengajuan Kasbon
            item {
                ClockBaseCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Nominal Penarikan", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = formatRupiah(selectedAmount),
                            style = MaterialTheme.typography.titleMedium.copy(color = ClockBaseColors.DeepCyan)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Slider(
                        value = sliderValue,
                        onValueChange = {
                            sliderValue = it
                            successBanner = false
                            viewModel.clearErrors()
                        },
                        valueRange = 500_000f..4_500_000f,
                        steps = 15,
                        colors = SliderDefaults.colors(
                            thumbColor = ClockBaseColors.DeepCyan,
                            activeTrackColor = ClockBaseColors.PrimaryCyan,
                            inactiveTrackColor = ClockBaseColors.SoftCyan
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Rp 500 rb", style = MaterialTheme.typography.labelSmall)
                        Text("Rp 4,5 jt", style = MaterialTheme.typography.labelSmall)
                    }

                    Spacer(Modifier.height(14.dp))
                    Text("Tenor Pemotongan Slip Gaji", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 2, 3).forEach { tenor ->
                            val active = selectedTenor == tenor
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) ClockBaseColors.DeepCyan else ClockBaseColors.SoftCyanSurface)
                                    .border(
                                        1.dp,
                                        if (active) ClockBaseColors.DeepCyan else ClockBaseColors.CyanBorderFocus,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedTenor = tenor }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$tenor Bulan",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (active) Color.White else ClockBaseColors.DeepCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Rincian Transparan
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ClockBaseColors.IceCyan)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KasbonDetailRow("Dana Diterima Penuh", formatRupiah(selectedAmount))
                        KasbonDetailRow("Biaya Admin Flat (0% Bunga)", formatRupiah(adminFee))
                        KasbonDetailRow(
                            "Potongan Gaji / Bulan",
                            formatRupiah(monthlyDeduction),
                            valueColor = ClockBaseColors.DeepCyan
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp), color = ClockBaseColors.CyanBorder)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.AccountBalance, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Transfer ke: ${state.employee.bankAccount}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    ClockBaseTextField(
                        label = "Keperluan Pengajuan",
                        value = reason,
                        onValueChange = {
                            reason = it
                            successBanner = false
                            viewModel.clearErrors()
                        },
                        placeholder = "Contoh: Biaya perbaikan kendaraan atau kebutuhan keluarga"
                    )

                    Spacer(Modifier.height(14.dp))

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
                            text = "Ajukan Kasbon Sekarang",
                            leadingIcon = Icons.AutoMirrored.Rounded.Send,
                            onClick = {
                                viewModel.submitKasbon(
                                    amount = selectedAmount,
                                    tenorMonths = selectedTenor,
                                    reason = reason,
                                    onSuccess = {
                                        reason = ""
                                        successBanner = true
                                    }
                                )
                            }
                        )
                    }
                }
            }

            if (state.kasbonRequests.isNotEmpty()) {
                item {
                    Text("Riwayat Pengajuan Kasbon", style = MaterialTheme.typography.titleMedium)
                }
                itemsIndexed(
                    items = state.kasbonRequests,
                    key = { index, item -> item.id.ifBlank { "kasbon_$index" } }
                ) { index, item ->
                    StaggeredEntrance(index = index, delayPerItemMs = 40) {
                        KasbonHistoryCard(item)
                    }
                }
            }
        }
    }
}

@Composable
private fun KasbonDetailRow(
    label: String,
    value: String,
    valueColor: Color = ClockBaseColors.TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = valueColor))
    }
}

@Composable
private fun KasbonHistoryCard(item: KasbonRequest) {
    val (bg, fg, icon) = when (item.status) {
        "Cair", "Disetujui" -> Triple(ClockBaseColors.SuccessBg, ClockBaseColors.SuccessText, Icons.Rounded.CheckCircle)
        "Ditolak" -> Triple(ClockBaseColors.ErrorBg, ClockBaseColors.ErrorText, Icons.Rounded.Cancel)
        else -> Triple(ClockBaseColors.WarningBg, ClockBaseColors.WarningText, Icons.Rounded.HourglassTop)
    }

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
                Icon(Icons.Rounded.Payments, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(20.dp))
                Text(formatRupiah(item.amount), style = MaterialTheme.typography.titleMedium.copy(color = ClockBaseColors.DeepCyan))
            }
            ClockBaseStatusBadge(text = item.status, backgroundColor = bg, contentColor = fg, icon = icon)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Tenor ${item.tenorMonths} bulan · Potongan ${formatRupiah(item.monthlyDeduction)}/bln",
            style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.TextPrimary, fontWeight = FontWeight.Bold)
        )
        Spacer(Modifier.height(4.dp))
        Text(item.reason, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
    }
}
