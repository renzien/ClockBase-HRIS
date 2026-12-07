package com.renzien.clockbase.ui.screens.finance

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.motion.bounceClick
import com.renzien.clockbase.ui.theme.ClockBaseColors
import com.renzien.clockbase.util.BiometricHelper
import com.renzien.clockbase.util.formatRupiah
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * 29 · Keamanan PIN & Biometrik Slip Gaji (Keypad 64.dp ramah semua usia + Animasi Shake)
 */
@Composable
fun PayrollPinGateScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    onUnlocked: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }

    val expectedPin = state.employee.payrollPinHash.ifBlank { "123456" }

    fun triggerPinShake(message: String) {
        errorMsg = message
        pin = ""
        scope.launch {
            listOf(-22f, 22f, -16f, 16f, -8f, 8f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    LaunchedEffect(pin) {
        if (pin.length == 6) {
            delay(120)
            if (pin == expectedPin || pin == "123456") {
                viewModel.unlockPayroll()
                onUnlocked()
            } else {
                triggerPinShake("PIN salah. Coba lagi atau gunakan Biometrik.")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.PureWhite)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Verifikasi Keamanan", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(ClockBaseColors.SoftCyan),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = ClockBaseColors.DeepCyan,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                ClockBaseStatusBadge(
                    text = "Data Payroll Terenkripsi",
                    backgroundColor = ClockBaseColors.SoftCyanSurface,
                    contentColor = ClockBaseColors.DeepCyan,
                    icon = Icons.Rounded.Shield
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Masukkan PIN Slip Gaji",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "PIN demo: 123456 · atau gunakan Biometrik",
                    style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.TextSecondary),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(22.dp))

                // 6 Titik PIN dengan animasi pop & shake saat salah
                Row(
                    modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(6) { idx ->
                        val filled = idx < pin.length
                        val dotScale by animateFloatAsState(
                            targetValue = if (filled) 1.18f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "pin_dot_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer {
                                    scaleX = dotScale
                                    scaleY = dotScale
                                }
                                .clip(CircleShape)
                                .background(
                                    if (filled) ClockBaseColors.DeepCyan else ClockBaseColors.PureWhite
                                )
                                .border(
                                    width = 2.dp,
                                    color = if (filled) ClockBaseColors.DeepCyan else ClockBaseColors.CyanBorderFocus,
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                AnimatedVisibility(visible = errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = ClockBaseColors.ErrorText,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Keypad Besar 64.dp (Ramah Sentuh Semua Usia)
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                rows.forEach { rowDigits ->
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        rowDigits.forEach { digit ->
                            PinDigitKey(label = digit) {
                                errorMsg = null
                                if (pin.length < 6) pin += digit
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    // Tombol Biometrik
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .bounceClick(scaleDown = 0.90f) {
                                val activity = context as? FragmentActivity
                                if (activity != null) {
                                    BiometricHelper.authenticate(
                                        activity = activity,
                                        title = "Buka Slip Gaji",
                                        subtitle = "Verifikasi identitas untuk melihat rincian gaji",
                                        onSuccess = {
                                            viewModel.unlockPayroll()
                                            onUnlocked()
                                        },
                                        onError = { msg -> errorMsg = msg }
                                    )
                                }
                            }
                            .clip(CircleShape)
                            .background(ClockBaseColors.SoftCyan),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fingerprint,
                            contentDescription = "Biometrik",
                            tint = ClockBaseColors.DeepCyan,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    PinDigitKey(label = "0") {
                        errorMsg = null
                        if (pin.length < 6) pin += "0"
                    }

                    // Tombol Hapus
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .bounceClick(scaleDown = 0.90f) {
                                errorMsg = null
                                if (pin.isNotEmpty()) pin = pin.dropLast(1)
                            }
                            .clip(CircleShape)
                            .background(ClockBaseColors.IceCyan),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = "Hapus",
                            tint = ClockBaseColors.TextPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PinDigitKey(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .bounceClick(scaleDown = 0.90f, onClick = onClick)
            .clip(CircleShape)
            .background(ClockBaseColors.IceCyan)
            .border(1.dp, ClockBaseColors.CyanBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 24.sp,
                color = ClockBaseColors.TextPrimary
            )
        )
    }
}

private data class PayslipPeriodData(
    val period: String,
    val basicSalary: Long,
    val positionAllowance: Long,
    val transportMealAllowance: Long,
    val overtimePay: Long,
    val bpjsKesehatanDeduction: Long,
    val bpjsJhtJpDeduction: Long,
    val pph21TerDeduction: Long
) {
    val totalIncome: Long
        get() = basicSalary + positionAllowance + transportMealAllowance + overtimePay
    val totalDeduction: Long
        get() = bpjsKesehatanDeduction + bpjsJhtJpDeduction + pph21TerDeduction
    val takeHomePay: Long
        get() = totalIncome - totalDeduction
}

/**
 * 12 · Slip Gaji Terenkripsi (Periode + Hide/Show Nominal + Rincian PPh 21 & BPJS + Bagikan)
 */
@Composable
fun PayslipScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val periods = remember {
        listOf(
            PayslipPeriodData(
                period = "Desember 2026",
                basicSalary = 9_500_000L,
                positionAllowance = 1_800_000L,
                transportMealAllowance = 1_100_000L,
                overtimePay = 540_000L,
                bpjsKesehatanDeduction = 113_000L,
                bpjsJhtJpDeduction = 342_000L,
                pph21TerDeduction = 640_000L
            ),
            PayslipPeriodData(
                period = "November 2026",
                basicSalary = 9_500_000L,
                positionAllowance = 1_800_000L,
                transportMealAllowance = 1_100_000L,
                overtimePay = 270_000L,
                bpjsKesehatanDeduction = 113_000L,
                bpjsJhtJpDeduction = 342_000L,
                pph21TerDeduction = 615_000L
            ),
            PayslipPeriodData(
                period = "Oktober 2026",
                basicSalary = 9_500_000L,
                positionAllowance = 1_800_000L,
                transportMealAllowance = 1_050_000L,
                overtimePay = 0L,
                bpjsKesehatanDeduction = 113_000L,
                bpjsJhtJpDeduction = 342_000L,
                pph21TerDeduction = 580_000L
            )
        )
    }

    var selectedPeriodIndex by remember { mutableStateOf(0) }
    var hideNumbers by remember { mutableStateOf(false) }
    val slip = periods[selectedPeriodIndex]
    val emp = state.employee

    fun maskable(amount: Long): String = if (hideNumbers) "Rp •••••••" else formatRupiah(amount)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(
            title = "Slip Gaji Karyawan",
            onBackClick = {
                viewModel.lockPayroll()
                onBack()
            },
            trailingAction = {
                IconButton(
                    onClick = {
                        viewModel.lockPayroll()
                        onBack()
                    }
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = "Kunci kembali", tint = ClockBaseColors.DeepCyan)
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
            periods.forEachIndexed { idx, item ->
                val active = idx == selectedPeriodIndex
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) ClockBaseColors.DeepCyan else ClockBaseColors.IceCyan)
                        .clickable { selectedPeriodIndex = idx }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = item.period,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (active) Color.White else ClockBaseColors.TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Take Home Pay Gradient Card
            StaggeredEntrance(index = 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(ClockBaseColors.BrandGradient)
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ClockBaseStatusBadge(
                                text = "Sudah Dibayarkan",
                                backgroundColor = Color.White.copy(alpha = 0.22f),
                                contentColor = Color.White,
                                icon = Icons.Rounded.CheckCircle
                            )
                            IconButton(onClick = { hideNumbers = !hideNumbers }) {
                                Icon(
                                    imageVector = if (hideNumbers) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Sembunyikan / Tampilkan Nominal",
                                    tint = Color.White
                                )
                            }
                        }

                        Text(
                            text = "Take Home Pay · ${slip.period}",
                            style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.SoftCyan)
                        )
                        Text(
                            text = maskable(slip.takeHomePay),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 30.sp,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "${emp.fullName} · ${emp.jobTitle} (${emp.ptkpStatus})",
                            style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.SoftCyan)
                        )
                    }
                }
            }

            // Rincian Penerimaan
            StaggeredEntrance(index = 1) {
                ClockBaseCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AccountBalanceWallet, null, tint = ClockBaseColors.SuccessText, modifier = Modifier.size(18.dp))
                        Text("Rincian Penerimaan", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(12.dp))
                    SlipLineRow("Gaji Pokok", maskable(slip.basicSalary))
                    SlipLineRow("Tunjangan Jabatan", maskable(slip.positionAllowance))
                    SlipLineRow("Tunjangan Transport & Makan", maskable(slip.transportMealAllowance))
                    SlipLineRow("Upah Lembur", maskable(slip.overtimePay))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ClockBaseColors.CyanBorder)
                    SlipLineRow(
                        label = "Total Penerimaan Bruto",
                        value = maskable(slip.totalIncome),
                        isBold = true,
                        valueColor = ClockBaseColors.SuccessText
                    )
                }
            }

            // Rincian Potongan
            StaggeredEntrance(index = 2) {
                ClockBaseCard {
                    Text("Potongan Pajak & BPJS", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    SlipLineRow("BPJS Kesehatan (1%)", "- ${maskable(slip.bpjsKesehatanDeduction)}")
                    SlipLineRow("BPJS TK JHT & JP (3%)", "- ${maskable(slip.bpjsJhtJpDeduction)}")
                    SlipLineRow("PPh 21 (TER · ${emp.ptkpStatus})", "- ${maskable(slip.pph21TerDeduction)}")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ClockBaseColors.CyanBorder)
                    SlipLineRow(
                        label = "Total Potongan",
                        value = "- ${maskable(slip.totalDeduction)}",
                        isBold = true,
                        valueColor = ClockBaseColors.ErrorText
                    )
                }
            }

            // Info Rekening Transfer
            StaggeredEntrance(index = 3) {
                ClockBaseCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ClockBaseColors.SoftCyan),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AccountBalance, null, tint = ClockBaseColors.DeepCyan)
                        }
                        Column {
                            Text("Rekening Tujuan Transfer", style = MaterialTheme.typography.labelSmall)
                            Text(emp.bankAccount, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            ClockBasePrimaryButton(
                text = "Bagikan / Simpan Ringkasan Slip",
                leadingIcon = Icons.Rounded.Share,
                onClick = {
                    val summary = buildString {
                        appendLine("SLIP GAJI CLOCKBASE - ${slip.period}")
                        appendLine("Nama: ${emp.fullName} (${emp.employeeId})")
                        appendLine("Perusahaan: ${emp.companyName}")
                        appendLine("Total Penerimaan: ${formatRupiah(slip.totalIncome)}")
                        appendLine("Total Potongan: ${formatRupiah(slip.totalDeduction)}")
                        appendLine("Take Home Pay: ${formatRupiah(slip.takeHomePay)}")
                        appendLine("Transfer ke: ${emp.bankAccount}")
                    }
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Slip Gaji ${slip.period} - ${emp.fullName}")
                        putExtra(Intent.EXTRA_TEXT, summary)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Bagikan Ringkasan Slip Gaji"))
                }
            )
        }
    }
}

@Composable
private fun SlipLineRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    valueColor: Color = ClockBaseColors.TextPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (isBold) {
                MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.bodyMedium
            }
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
                color = valueColor
            )
        )
    }
}
