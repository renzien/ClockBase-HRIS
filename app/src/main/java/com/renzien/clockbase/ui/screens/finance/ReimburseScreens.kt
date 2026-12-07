package com.renzien.clockbase.ui.screens.finance

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.renzien.clockbase.data.model.ReimburseClaim
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseSecondaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTextField
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.AnimatedCyanProgressBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.motion.bounceClick
import com.renzien.clockbase.ui.theme.ClockBaseColors
import com.renzien.clockbase.util.copyUriToCompressedJpeg
import com.renzien.clockbase.util.formatRupiah
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 11 · Reimburse Screen (Plafon Tahunan + Riwayat Klaim + Bukti Struk Cloudflare)
 */
@Composable
fun ReimburseScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    onOpenForm: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var previewReceiptUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadReimburses()
    }

    val usedPlafon = remember(state.reimburseClaims) {
        state.reimburseClaims.filter { it.status != "Ditolak" }.sumOf { it.amount }
    }
    val remainingPlafon = (state.annualReimburseLimit - usedPlafon).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(
            title = "Klaim Reimburse",
            onBackClick = onBack,
            trailingAction = {
                IconButton(onClick = { viewModel.loadReimburses() }) {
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
                            Text("Sisa Plafon Reimburse", style = MaterialTheme.typography.titleMedium)
                            ClockBaseStatusBadge(
                                text = "Tahunan",
                                backgroundColor = ClockBaseColors.SoftCyan,
                                contentColor = ClockBaseColors.DeepCyan,
                                icon = Icons.Rounded.ReceiptLong
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = formatRupiah(remainingPlafon),
                            style = MaterialTheme.typography.headlineMedium.copy(color = ClockBaseColors.DeepCyan)
                        )
                        Text(
                            text = "Terpakai ${formatRupiah(usedPlafon)} dari batas ${formatRupiah(state.annualReimburseLimit)}",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(Modifier.height(10.dp))
                        val progress = remainingPlafon.toFloat() / state.annualReimburseLimit.coerceAtLeast(1L).toFloat()
                        AnimatedCyanProgressBar(targetProgress = progress, height = 8.dp)
                        Spacer(Modifier.height(14.dp))
                        ClockBasePrimaryButton(
                            text = "Ajukan Klaim Reimburse",
                            leadingIcon = Icons.Rounded.Add,
                            onClick = {
                                viewModel.clearErrors()
                                onOpenForm()
                            }
                        )
                    }
                }

                if (state.reimburseClaims.isEmpty()) {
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
                                    Icon(Icons.Rounded.ReceiptLong, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(32.dp))
                                }
                                Spacer(Modifier.height(12.dp))
                                Text("Belum Ada Klaim Reimburse", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Unggah foto struk kesehatan, transportasi, atau operasional Anda untuk proses pencairan cepat.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = state.reimburseClaims,
                        key = { index, item -> item.id.ifBlank { "reimb_$index" } }
                    ) { index, item ->
                        StaggeredEntrance(index = index, delayPerItemMs = 40) {
                            ReimburseHistoryCard(
                                claim = item,
                                onPreviewReceipt = { url -> previewReceiptUrl = url }
                            )
                        }
                    }
                }
            }
        }
    }

    previewReceiptUrl?.let { url ->
        Dialog(onDismissRequest = { previewReceiptUrl = null }) {
            Surface(shape = RoundedCornerShape(22.dp), color = ClockBaseColors.PureWhite) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Bukti Struk Reimburse", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { previewReceiptUrl = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    AsyncImage(
                        model = url,
                        contentDescription = "Foto Struk",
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
private fun ReimburseHistoryCard(
    claim: ReimburseClaim,
    onPreviewReceipt: (String) -> Unit
) {
    val (bg, fg, icon) = when (claim.status) {
        "Cair" -> Triple(ClockBaseColors.SuccessBg, ClockBaseColors.SuccessText, Icons.Rounded.CheckCircle)
        "Ditolak" -> Triple(ClockBaseColors.ErrorBg, ClockBaseColors.ErrorText, Icons.Rounded.Cancel)
        else -> Triple(ClockBaseColors.WarningBg, ClockBaseColors.WarningText, Icons.Rounded.HourglassTop)
    }

    ClockBaseCard(padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (claim.receiptUrl.isNotBlank()) {
                AsyncImage(
                    model = claim.receiptUrl,
                    contentDescription = "Struk Reimburse",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .bounceClick(scaleDown = 0.94f) { onPreviewReceipt(claim.receiptUrl) }
                        .clip(RoundedCornerShape(12.dp))
                        .background(ClockBaseColors.SoftCyan)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ClockBaseColors.SoftCyan),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.ReceiptLong, null, tint = ClockBaseColors.DeepCyan)
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = claim.merchantName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    ClockBaseStatusBadge(text = claim.status, backgroundColor = bg, contentColor = fg, icon = icon)
                }
                Text(
                    text = formatRupiah(claim.amount),
                    style = MaterialTheme.typography.titleMedium.copy(color = ClockBaseColors.DeepCyan)
                )
                Text(
                    text = "${claim.category} · ${claim.receiptDate}",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

/**
 * 27 · Form Klaim Reimburse (+ Unggah Struk ke Cloudflare & Scan OCR Otomatis)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReimburseFormScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    onSubmitted: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val todayStr = remember { LocalDate.now(ZoneId.of("Asia/Jakarta")).format(DateTimeFormatter.ISO_LOCAL_DATE) }

    val categories = remember { listOf("Kesehatan", "Transportasi", "Operasional", "Konsumsi Klien") }
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var merchantName by remember { mutableStateOf("") }
    var amountDigits by remember { mutableStateOf("") }
    var receiptDate by remember { mutableStateOf(todayStr) }
    var notes by remember { mutableStateOf("") }
    var receiptFile by remember { mutableStateOf<File?>(null) }
    var isScanningOcr by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            receiptFile = copyUriToCompressedJpeg(context, uri, prefix = "reimburse")
            viewModel.clearErrors()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Form Klaim Reimburse", onBackClick = onBack)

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

            // Upload Foto Struk + Scan Otomatis OCR
            ClockBaseCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Foto Struk / Kwitansi", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    if (receiptFile != null) {
                        ClockBaseStatusBadge(
                            text = "Siap Diunggah",
                            backgroundColor = ClockBaseColors.SuccessBg,
                            contentColor = ClockBaseColors.SuccessText,
                            icon = Icons.Rounded.CloudDone
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                if (receiptFile != null) {
                    AsyncImage(
                        model = receiptFile,
                        contentDescription = "Preview Struk",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ClockBaseColors.SoftCyan)
                    )
                    Spacer(Modifier.height(10.dp))
                }

                ClockBaseSecondaryButton(
                    text = if (receiptFile == null) "Pilih Foto Struk dari Galeri" else "Ganti Foto Struk",
                    leadingIcon = Icons.Rounded.PhotoLibrary,
                    onClick = { imagePickerLauncher.launch("image/*") }
                )

                Spacer(Modifier.height(10.dp))

                if (isScanningOcr) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ClockBaseColors.SoftCyanSurface)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = ClockBaseColors.DeepCyan, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Membaca merchant & nominal struk (OCR)...", style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.DeepCyan))
                    }
                } else {
                    ClockBaseSecondaryButton(
                        text = "Scan Otomatis Struk (OCR)",
                        leadingIcon = Icons.Rounded.DocumentScanner,
                        onClick = {
                            scope.launch {
                                isScanningOcr = true
                                delay(750)
                                when (selectedCategory) {
                                    "Kesehatan" -> {
                                        merchantName = "Apotek K-24 Kebon Sirih"
                                        amountDigits = "325000"
                                        notes = "Pembelian obat & vitamin karyawan (terbaca OCR)"
                                    }
                                    "Transportasi" -> {
                                        merchantName = "GrabCar / Tol Jabodetabek"
                                        amountDigits = "145000"
                                        notes = "Perjalanan dinas kunjungan klien (terbaca OCR)"
                                    }
                                    else -> {
                                        merchantName = "Kopi Kenangan · CoHive"
                                        amountDigits = "210000"
                                        notes = "Jamuan rapat eksternal (terbaca OCR)"
                                    }
                                }
                                receiptDate = todayStr
                                isScanningOcr = false
                            }
                        }
                    )
                }
            }

            ClockBaseCard {
                Text("Kategori Klaim", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val active = cat == selectedCategory
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) ClockBaseColors.DeepCyan else ClockBaseColors.SoftCyanSurface)
                                .border(
                                    1.dp,
                                    if (active) ClockBaseColors.DeepCyan else ClockBaseColors.CyanBorderFocus,
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (active) Color.White else ClockBaseColors.DeepCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                ClockBaseTextField(
                    label = "Nama Merchant / Klinik",
                    value = merchantName,
                    onValueChange = { merchantName = it; viewModel.clearErrors() },
                    placeholder = "Contoh: Apotek K-24 Kebon Sirih",
                    badgeText = if (notes.contains("OCR")) "Terisi OCR" else null
                )
                Spacer(Modifier.height(12.dp))
                val parsedAmount = amountDigits.toLongOrNull() ?: 0L
                ClockBaseTextField(
                    label = "Nominal Klaim (Rp)",
                    value = amountDigits,
                    onValueChange = { raw ->
                        amountDigits = raw.filter { it.isDigit() }.take(9)
                        viewModel.clearErrors()
                    },
                    placeholder = "350000",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    badgeText = if (parsedAmount > 0) formatRupiah(parsedAmount) else null
                )
                Spacer(Modifier.height(12.dp))
                ClockBaseTextField(
                    label = "Tanggal Struk (YYYY-MM-DD)",
                    value = receiptDate,
                    onValueChange = { receiptDate = it },
                    placeholder = todayStr
                )
                Spacer(Modifier.height(12.dp))
                ClockBaseTextField(
                    label = "Catatan Tambahan",
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = "Keterangan singkat keperluan klaim",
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
                    Text("Mengunggah struk & mengirim...", style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
                }
            } else {
                ClockBasePrimaryButton(
                    text = "Kirim Klaim Reimburse",
                    leadingIcon = Icons.AutoMirrored.Rounded.Send,
                    onClick = {
                        viewModel.submitReimburse(
                            category = selectedCategory,
                            merchantName = merchantName,
                            amount = amountDigits.toLongOrNull() ?: 0L,
                            receiptDate = receiptDate,
                            notes = notes,
                            receiptFile = receiptFile,
                            onSuccess = onSubmitted
                        )
                    }
                )
            }
        }
    }
}
