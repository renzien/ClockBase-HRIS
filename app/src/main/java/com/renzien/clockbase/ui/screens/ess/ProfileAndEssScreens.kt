package com.renzien.clockbase.ui.screens.ess

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.data.model.Employee
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseSecondaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTextField
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.motion.bounceClick
import com.renzien.clockbase.ui.theme.ClockBaseColors

/**
 * 20 · Profil Karyawan (ESS Hub)
 */
@Composable
fun ProfileScreen(
    employee: Employee,
    activeCompanyName: String,
    onOpenPersonalData: () -> Unit,
    onOpenBpjsDocs: () -> Unit,
    onOpenDirectory: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .statusBarsPadding()
    ) {
        ClockBaseTopBar(title = "Profil Karyawan")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Avatar & Identitas
            ClockBaseCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(ClockBaseColors.BrandGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        val initials = employee.fullName
                            .split(" ")
                            .filter { it.isNotBlank() }
                            .take(2)
                            .joinToString("") { it.first().uppercase() }
                            .ifBlank { "CB" }
                        Text(initials, style = MaterialTheme.typography.headlineMedium.copy(color = Color.White))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(employee.fullName, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                    Text("${employee.jobTitle} · ${employee.department}", style = MaterialTheme.typography.bodyMedium)
                    Text(activeCompanyName, style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.DeepCyan))
                    Spacer(Modifier.height(10.dp))
                    ClockBaseStatusBadge(
                        text = "Karyawan Aktif · ID ${employee.employeeId}",
                        backgroundColor = ClockBaseColors.SuccessBg,
                        contentColor = ClockBaseColors.SuccessText,
                        icon = Icons.Rounded.Verified
                    )
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ClockBaseColors.IceCyan)
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileMiniStat("Masa Kerja", employee.yearsOfService)
                    ProfileMiniStat("Skor KPI", "${employee.kpiScore}")
                    ProfileMiniStat("Sisa Cuti", "${employee.annualLeaveBalance} Hr")
                }
            }

            // Menu ESS Lengkap (Screens 30, 31, 32)
            EssNavigationMenuItem(
                title = "Data Pribadi & Pajak (ESS)",
                subtitle = "NIK KTP, NPWP, Status PTKP (${employee.ptkpStatus}), Rekening Payroll",
                icon = Icons.Rounded.Badge,
                onClick = onOpenPersonalData
            )
            EssNavigationMenuItem(
                title = "BPJS & Dokumen Kontrak",
                subtitle = "Kartu BPJS Kesehatan, Ketenagakerjaan & PKWTT",
                icon = Icons.Rounded.HealthAndSafety,
                onClick = onOpenBpjsDocs
            )
            EssNavigationMenuItem(
                title = "Direktori Karyawan & Tim",
                subtitle = "Kontak rekan kerja, departemen & status kehadiran",
                icon = Icons.Rounded.Groups,
                onClick = onOpenDirectory
            )

            ClockBaseSecondaryButton(
                text = "Keluar dari Akun",
                leadingIcon = Icons.Rounded.Logout,
                accentColor = ClockBaseColors.ErrorText,
                onClick = onLogout
            )

            Text(
                text = "ClockBase · Herghys Studio · Version 1.0",
                style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.TextMuted),
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun ProfileMiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(color = ClockBaseColors.DeepCyan))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun EssNavigationMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    ClockBaseCard(
        modifier = Modifier.bounceClick(scaleDown = 0.98f, onClick = onClick),
        padding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(ClockBaseColors.SoftCyan),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.TextSecondary))
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = ClockBaseColors.DeepCyan)
        }
    }
}

/**
 * 30 · Data Pribadi & Pajak (ESS Indonesia — Edit & Simpan ke Firestore)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonalDataTaxScreen(
    essState: EssUiState,
    onClearMessages: () -> Unit,
    onSaveEss: (nik: String, npwp: String, ptkp: String, bank: String) -> Unit,
    onBack: () -> Unit
) {
    val emp = essState.employee
    var nik by remember(emp.nikKtp) { mutableStateOf(emp.nikKtp) }
    var npwp by remember(emp.npwp) { mutableStateOf(emp.npwp) }
    var ptkp by remember(emp.ptkpStatus) { mutableStateOf(emp.ptkpStatus) }
    var bankAccount by remember(emp.bankAccount) { mutableStateOf(emp.bankAccount) }
    var revealSensitive by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(
            title = "Data Pribadi & Pajak",
            onBackClick = {
                onClearMessages()
                onBack()
            },
            trailingAction = {
                IconButton(onClick = { revealSensitive = !revealSensitive }) {
                    Icon(
                        imageVector = if (revealSensitive) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = "Sembunyikan / Tampilkan",
                        tint = ClockBaseColors.DeepCyan
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                    Icon(Icons.Rounded.CheckCircle, null, tint = ClockBaseColors.SuccessText)
                    Text(essState.statusMessage.orEmpty(), style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.SuccessText))
                }
            }

            AnimatedVisibility(visible = essState.errorMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ClockBaseColors.ErrorBg)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Error, null, tint = ClockBaseColors.ErrorText)
                    Text(essState.errorMessage.orEmpty(), style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.ErrorText))
                }
            }

            ClockBaseCard {
                Text("Identitas & Perpajakan (PPh 21)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                ClockBaseTextField(
                    label = "NIK KTP",
                    value = if (revealSensitive) nik else "3171 •••• •••• ••••",
                    onValueChange = { if (revealSensitive) nik = it },
                    placeholder = "3171 0123 4567 0004"
                )
                Spacer(Modifier.height(12.dp))
                ClockBaseTextField(
                    label = "NPWP (16 Digit / NIK Padan)",
                    value = if (revealSensitive) npwp else "3171 •••• •••• ••••",
                    onValueChange = { if (revealSensitive) npwp = it },
                    placeholder = "3171 0554 0598 0004"
                )
                Spacer(Modifier.height(14.dp))
                Text("Status PTKP Pajak", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("TK/0", "K/0", "K/1", "K/2", "K/3").forEach { code ->
                        val active = ptkp == code
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) ClockBaseColors.DeepCyan else ClockBaseColors.SoftCyanSurface)
                                .clickable { ptkp = code }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                code,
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
                    label = "Rekening Bank Payroll",
                    value = bankAccount,
                    onValueChange = { bankAccount = it },
                    placeholder = "Bank BCA · **** 4821"
                )
            }

            if (essState.isSaving) {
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
                    Text("Menyimpan data ESS...", style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
                }
            } else {
                ClockBasePrimaryButton(
                    text = "Simpan Perubahan ke Firestore",
                    leadingIcon = Icons.Rounded.Save,
                    onClick = { onSaveEss(nik, npwp, ptkp, bankAccount) }
                )
            }
        }
    }
}

/**
 * 31 · BPJS & Dokumen Kontrak (Kartu Digital + Salin Nomor + Arsip Kontrak)
 */
@Composable
fun BpjsDocumentsScreen(
    employee: Employee,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var copiedLabel by remember { mutableStateOf<String?>(null) }

    fun copyToClipboard(label: String, text: String) {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        manager.setPrimaryClip(ClipData.newPlainText(label, text))
        copiedLabel = "$label disalin ke clipboard!"
    }

    val documents = remember {
        listOf(
            Triple("Perjanjian Kerja Waktu Tidak Tertentu (PKWTT)", "Aktif · Ditandatangani 10 Jan 2024", "PDF · 1.2 MB"),
            Triple("NDA & Kebijakan Keamanan Informasi Renzien", "Terverifikasi · 2026", "PDF · 480 KB"),
            Triple("Bukti Potong PPh 21 (1721-A1) Tahun Sebelumnya", "Tersedia untuk Arsip Pajak", "PDF · 320 KB")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "BPJS & Dokumen Kerja", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AnimatedVisibility(visible = copiedLabel != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ClockBaseColors.SuccessBg)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = ClockBaseColors.SuccessText)
                    Text(copiedLabel.orEmpty(), style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.SuccessText))
                }
            }

            // Kartu BPJS Kesehatan
            BpjsDigitalCard(
                title = "BPJS Kesehatan",
                subtitle = "Kelas 1 · Ditanggung Perusahaan & Karyawan",
                memberName = employee.fullName,
                cardNumber = employee.bpjsKesehatan,
                gradient = ClockBaseColors.BrandGradient,
                onCopy = { copyToClipboard("Nomor BPJS Kesehatan", employee.bpjsKesehatan) }
            )

            // Kartu BPJS Ketenagakerjaan
            BpjsDigitalCard(
                title = "BPJS Ketenagakerjaan (JHT / JKK / JP)",
                subtitle = "Peserta Aktif PT. Renzien Interactive",
                memberName = employee.fullName,
                cardNumber = employee.bpjsKetenagakerjaan,
                gradient = ClockBaseColors.SplashGradient,
                onCopy = { copyToClipboard("Nomor BPJS Ketenagakerjaan", employee.bpjsKetenagakerjaan) }
            )

            Text("Dokumen Kontrak & Arsip HR", style = MaterialTheme.typography.titleMedium)

            documents.forEachIndexed { idx, (docTitle, docMeta, fileSize) ->
                StaggeredEntrance(index = idx, delayPerItemMs = 45) {
                    ClockBaseCard(padding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ClockBaseColors.SoftCyan),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Description, null, tint = ClockBaseColors.DeepCyan)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(docTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text("$docMeta · $fileSize", style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, docTitle)
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Dokumen HR ClockBase\nNama: ${employee.fullName}\nJudul: $docTitle\nStatus: $docMeta"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Bagikan Ringkasan Dokumen"))
                                }
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Bagikan", tint = ClockBaseColors.DeepCyan)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BpjsDigitalCard(
    title: String,
    subtitle: String,
    memberName: String,
    cardNumber: String,
    gradient: androidx.compose.ui.graphics.Brush,
    onCopy: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(gradient)
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClockBaseStatusBadge(
                    text = title,
                    backgroundColor = Color.White.copy(alpha = 0.22f),
                    contentColor = Color.White,
                    icon = Icons.Rounded.HealthAndSafety
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                        .clickable { onCopy() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("Salin", style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                }
            }

            Text(
                text = cardNumber,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 22.sp,
                    letterSpacing = 1.2.sp,
                    color = Color.White
                )
            )
            Column {
                Text(memberName, style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.SoftCyan))
            }
        }
    }
}

/**
 * 32 · Direktori Karyawan & Tim (Pencarian + Filter Divisi + Status Kehadiran + Kontak Cepat)
 */
@Composable
fun DirectoryScreen(
    essState: EssUiState,
    onLoadDirectory: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedDept by remember { mutableStateOf("Semua") }

    LaunchedEffect(Unit) {
        onLoadDirectory()
    }

    val departments = remember(essState.directoryMembers) {
        listOf("Semua") + essState.directoryMembers.map { it.department }.distinct()
    }
    val filtered = remember(essState.directoryMembers, query, selectedDept) {
        essState.directoryMembers.filter { member ->
            val matchDept = selectedDept == "Semua" || member.department == selectedDept
            val matchQuery = query.isBlank() ||
                member.name.contains(query, ignoreCase = true) ||
                member.jobTitle.contains(query, ignoreCase = true) ||
                member.department.contains(query, ignoreCase = true)
            matchDept && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Direktori Karyawan", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ClockBaseColors.PureWhite)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ClockBaseTextField(
                label = "Cari Rekan Kerja",
                value = query,
                onValueChange = { query = it },
                placeholder = "Nama, jabatan, atau divisi..."
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                departments.forEach { dept ->
                    val active = selectedDept == dept
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) ClockBaseColors.DeepCyan else ClockBaseColors.IceCyan)
                            .clickable { selectedDept = dept }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            dept,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (active) Color.White else ClockBaseColors.TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(filtered, key = { idx, item -> "${item.email}_$idx" }) { index, member ->
                val (statusBg, statusFg) = when (member.statusLabel) {
                    "Mode WFA" -> ClockBaseColors.SoftCyan to ClockBaseColors.DeepCyan
                    "Cuti" -> ClockBaseColors.WarningBg to ClockBaseColors.WarningText
                    else -> ClockBaseColors.SuccessBg to ClockBaseColors.SuccessText
                }

                StaggeredEntrance(index = index, delayPerItemMs = 35) {
                    ClockBaseCard(padding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(ClockBaseColors.SoftCyan),
                                contentAlignment = Alignment.Center
                            ) {
                                val initials = member.name.split(" ").filter { it.isNotBlank() }.take(2)
                                    .joinToString("") { it.first().uppercase() }.ifBlank { "CB" }
                                Text(initials, style = MaterialTheme.typography.titleSmall.copy(color = ClockBaseColors.DeepCyan, fontWeight = FontWeight.Bold))
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(member.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    ClockBaseStatusBadge(text = member.statusLabel, backgroundColor = statusBg, contentColor = statusFg)
                                }
                                Text("${member.jobTitle} · ${member.department}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ClockBaseColors.CyanBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ClockBaseColors.SoftCyanSurface)
                                    .clickable {
                                        val mailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${member.email}"))
                                        context.startActivity(mailIntent)
                                    }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Email, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Email", style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.DeepCyan, fontWeight = FontWeight.Bold))
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ClockBaseColors.IceCyan)
                                    .clickable {
                                        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${member.phone}"))
                                        context.startActivity(dialIntent)
                                    }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Phone, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Telepon", style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.DeepCyan, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}
