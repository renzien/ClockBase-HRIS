package com.renzien.clockbase.ui.screens.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.ui.components.ClockBaseBottomBar
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseSecondaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.components.MainTab
import com.renzien.clockbase.ui.motion.ClockBaseMotion
import com.renzien.clockbase.ui.theme.ClockBaseColors

/**
 * Container Utama 5 Tab Bawah ClockBase dengan Transisi Seamless antar Tab
 */
@Composable
fun MainShellScreen(
    homeViewModel: HomeViewModel,
    onOpenNotifications: () -> Unit,
    onOpenModule: (String) -> Unit,
    onLogout: () -> Unit
) {
    val uiState by homeViewModel.uiState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.BERANDA) }

    LaunchedEffect(Unit) {
        homeViewModel.loadDashboardData()
    }

    Scaffold(
        containerColor = ClockBaseColors.IceCyan,
        bottomBar = {
            ClockBaseBottomBar(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
                activityBadgeCount = uiState.pendingApprovalCount
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    (fadeIn(tween(240, easing = ClockBaseMotion.EmphasizedDecelerate)) +
                            scaleIn(initialScale = 0.985f, animationSpec = tween(240)))
                        .togetherWith(fadeOut(tween(160)))
                },
                label = "main_tab_transition"
            ) { tab ->
                when (tab) {
                    MainTab.BERANDA -> BerandaScreen(
                        uiState = uiState,
                        onSelectWorkspace = homeViewModel::selectWorkspace,
                        onOpenNotifications = onOpenNotifications,
                        onClockInClick = { onOpenModule("camera") },
                        onModuleClick = onOpenModule
                    )

                    MainTab.AKTIVITAS -> TabComingSoonScreen(
                        title = "Aktivitas & Persetujuan",
                        subtitle = "Pantau status pengajuan cuti, lembur, dan persetujuan tim secara real-time.",
                        stageLabel = "Aktif Penuh di Tahap 7",
                        icon = Icons.Rounded.TaskAlt,
                        onReturnHome = { selectedTab = MainTab.BERANDA }
                    )

                    MainTab.TUGAS -> TabComingSoonScreen(
                        title = "Daftar Tugas Harian",
                        subtitle = "Kelola checklist pekerjaan, tenggat waktu, dan progres harian bersama tim Anda.",
                        stageLabel = "Aktif Penuh di Tahap 7",
                        icon = Icons.Rounded.Checklist,
                        onReturnHome = { selectedTab = MainTab.BERANDA }
                    )

                    MainTab.PELATIHAN -> TabComingSoonScreen(
                        title = "Pelatihan & LMS",
                        subtitle = "Akses kursus pengembangan diri, sertifikasi internal, dan progres pembelajaran.",
                        stageLabel = "Aktif Penuh di Tahap 7",
                        icon = Icons.Rounded.School,
                        onReturnHome = { selectedTab = MainTab.BERANDA }
                    )

                    MainTab.PROFIL -> ProfileTabPreviewScreen(
                        uiState = uiState,
                        onLogout = {
                            homeViewModel.clearSessionState()
                            onLogout()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TabComingSoonScreen(
    title: String,
    subtitle: String,
    stageLabel: String,
    icon: ImageVector,
    onReturnHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .statusBarsPadding()
    ) {
        ClockBaseTopBar(title = title)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(ClockBaseColors.SoftCyan),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ClockBaseColors.DeepCyan,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            ClockBaseStatusBadge(
                text = stageLabel,
                backgroundColor = ClockBaseColors.SoftCyan,
                contentColor = ClockBaseColors.DeepCyan,
                icon = Icons.Rounded.AutoAwesome
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))
            ClockBasePrimaryButton(
                text = "Kembali ke Beranda",
                onClick = onReturnHome
            )
        }
    }
}

@Composable
private fun ProfileTabPreviewScreen(
    uiState: HomeUiState,
    onLogout: () -> Unit
) {
    val emp = uiState.employee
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(ClockBaseColors.BrandGradient),
                contentAlignment = Alignment.Center
            ) {
                val initials = emp.fullName
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifBlank { "CB" }
                Text(
                    text = initials,
                    style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(emp.fullName, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(2.dp))
                Text("${emp.jobTitle} · ${emp.department}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                ClockBaseStatusBadge(
                    text = "Karyawan Aktif · ${emp.employeeId}",
                    backgroundColor = ClockBaseColors.SuccessBg,
                    contentColor = ClockBaseColors.SuccessText,
                    icon = Icons.Rounded.Verified
                )
            }

            ClockBaseCard {
                ProfileInfoRow("Email Kantor", emp.email)
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ClockBaseColors.CyanBorder)
                ProfileInfoRow("Perusahaan", uiState.activeCompanyName)
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ClockBaseColors.CyanBorder)
                ProfileInfoRow("Masa Kerja", emp.yearsOfService)
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ClockBaseColors.CyanBorder)
                ProfileInfoRow("Status Pajak (PTKP)", emp.ptkpStatus)
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ClockBaseColors.CyanBorder)
                ProfileInfoRow("Rekening Payroll", emp.bankAccount)
            }

            ClockBaseCard {
                ClockBaseStatusBadge(
                    text = "ESS Lengkap (NPWP, BPJS & Dokumen) aktif di Tahap 7",
                    backgroundColor = ClockBaseColors.SoftCyanSurface,
                    contentColor = ClockBaseColors.DeepCyan,
                    icon = Icons.Rounded.CheckCircle
                )
            }

            ClockBaseSecondaryButton(
                text = "Keluar dari Akun",
                leadingIcon = Icons.Rounded.Logout,
                accentColor = ClockBaseColors.ErrorText,
                onClick = onLogout
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.TextMuted)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        )
    }
}

/**
 * Layar Preview Modul sementara untuk modul yang akan dibuka penuh pada Tahap 5–7
 */
@Composable
fun ModuleStagePreviewScreen(
    moduleKey: String,
    onBack: () -> Unit
) {
    val (title, stageInfo, desc) = when (moduleKey) {
        "camera" -> Triple(
            "Catat Kehadiran (Selfie & GPS)",
            "Siap dibangun di Tahap 5",
            "Kamera selfie CameraX dengan deteksi wajah, validasi radius GPS kantor anti-Fake GPS, dan upload foto ke Cloudflare."
        )
        "absensi" -> Triple(
            "Riwayat Absensi",
            "Siap dibangun di Tahap 5",
            "Kalender kehadiran bulanan, rekap jam masuk/pulang, status tepat waktu, dan foto bukti absensi dari Firestore."
        )
        "cuti" -> Triple(
            "Cuti & Izin",
            "Siap dibangun di Tahap 6",
            "Pantau kuota cuti tahunan/sakit dan ajukan cuti dengan deteksi bentrok jadwal rekan satu tim."
        )
        "lembur" -> Triple(
            "Pengajuan Lembur",
            "Siap dibangun di Tahap 6",
            "Input tanggal & jam lembur dengan kalkulator estimasi upah lembur otomatis sesuai aturan kerja."
        )
        "reimburse" -> Triple(
            "Klaim Reimburse",
            "Siap dibangun di Tahap 6",
            "Unggah foto struk ke Cloudflare storage, cek sisa plafon kesehatan, dan lacak status pencairan."
        )
        "slip_gaji" -> Triple(
            "Slip Gaji Terenkripsi",
            "Siap dibangun di Tahap 6",
            "Dilindungi PIN 6 digit ukuran besar & Biometrik sebelum menampilkan rincian gaji bersih dan potongan BPJS/PPh 21."
        )
        "kasbon" -> Triple(
            "Kasbon & Pinjaman (EWA)",
            "Siap dibangun di Tahap 6",
            "Akses gaji lebih awal secara transparan tanpa bunga tersembunyi untuk kebutuhan mendesak."
        )
        "spaces" -> Triple(
            "Spaces & Fasilitas Kantor",
            "Siap dibangun di Tahap 7",
            "Pemesanan ruang rapat, meja kerja, dan fasilitas kantor secara instan."
        )
        "talent" -> Triple(
            "Talent & Laporan KPI",
            "Siap dibangun di Tahap 7",
            "Evaluasi pencapaian OKR, umpan balik manajer, dan perkembangan karier Anda."
        )
        "pengumuman" -> Triple(
            "Semua Pengumuman",
            "Siap dibangun di Tahap 7",
            "Arsip lengkap berita perusahaan, kebijakan HR terbaru, dan jadwal acara kantor."
        )
        else -> Triple(
            "Direktori Karyawan",
            "Siap dibangun di Tahap 7",
            "Cari kontak rekan kerja, struktur departemen, dan status kehadiran tim secara cepat."
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = title, onBackClick = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(ClockBaseColors.SoftCyan),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = ClockBaseColors.DeepCyan,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            ClockBaseStatusBadge(
                text = stageInfo,
                backgroundColor = ClockBaseColors.SoftCyan,
                contentColor = ClockBaseColors.DeepCyan
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            ClockBasePrimaryButton(
                text = "Kembali ke Beranda",
                onClick = onBack
            )
        }
    }
}