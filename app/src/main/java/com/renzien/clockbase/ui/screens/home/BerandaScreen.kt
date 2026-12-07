package com.renzien.clockbase.ui.screens.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.data.model.AnnouncementItem
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.motion.AnimatedCyanProgressBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.motion.bounceClick
import com.renzien.clockbase.ui.theme.ClockBaseColors
import kotlinx.coroutines.delay
import java.time.ZonedDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class HrModuleItem(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val bgTint: Color
)

/**
 * 05 · Beranda Screen — Dashboard Utama Karyawan ClockBase
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    uiState: HomeUiState,
    onSelectWorkspace: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onClockInClick: () -> Unit,
    onModuleClick: (String) -> Unit
) {
    val wibZone = remember { ZoneId.of("Asia/Jakarta") }
    val idLocale = remember { Locale.forLanguageTag("id-ID") }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", idLocale) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm:ss", idLocale) }

    var nowWib by remember { mutableStateOf(ZonedDateTime.now(wibZone)) }
    LaunchedEffect(Unit) {
        while (true) {
            nowWib = ZonedDateTime.now(wibZone)
            delay(1000)
        }
    }

    val greeting = remember(nowWib.hour) {
        when (nowWib.hour) {
            in 4..10 -> "Selamat Pagi"
            in 11..14 -> "Selamat Siang"
            in 15..17 -> "Selamat Sore"
            else -> "Selamat Malam"
        }
    }

    val firstName = remember(uiState.employee.fullName) {
        uiState.employee.fullName.trim().substringBefore(" ").ifBlank { "Karyawan" }
    }

    val modules = remember {
        listOf(
            HrModuleItem("absensi", "Absensi", Icons.Rounded.Fingerprint, Color(0xFF00838F), Color(0xFFE0F7FA)),
            HrModuleItem("cuti", "Cuti & Izin", Icons.Rounded.EventAvailable, Color(0xFF0284C7), Color(0xFFE0F2FE)),
            HrModuleItem("lembur", "Lembur", Icons.Rounded.Schedule, Color(0xFF7C3AED), Color(0xFFF3E8FF)),
            HrModuleItem("reimburse", "Reimburse", Icons.Rounded.ReceiptLong, Color(0xFF059669), Color(0xFFECFDF5)),
            HrModuleItem("slip_gaji", "Slip Gaji", Icons.Rounded.AccountBalanceWallet, Color(0xFFD97706), Color(0xFFFFFBEB)),
            HrModuleItem("kasbon", "Kasbon", Icons.Rounded.Payments, Color(0xFF0D9488), Color(0xFFCCFBF1)),
            HrModuleItem("spaces", "Spaces", Icons.Rounded.MeetingRoom, Color(0xFF2563EB), Color(0xFFEFF6FF)),
            HrModuleItem("talent", "Talent", Icons.Rounded.WorkspacePremium, Color(0xFFDB2777), Color(0xFFFDF2F8)),
            HrModuleItem("pengumuman", "Pengumuman", Icons.Rounded.Campaign, Color(0xFFEA580C), Color(0xFFFFF7ED)),
            HrModuleItem("direktori", "Direktori", Icons.Rounded.Groups, Color(0xFF4F46E5), Color(0xFFEEF2FF))
        )
    }

    var showWorkspaceSheet by remember { mutableStateOf(false) }
    var selectedAnnouncement by remember { mutableStateOf<AnnouncementItem?>(null) }

    // Animasi pulse lembut untuk status aktif shift
    val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val attendance = uiState.todayAttendance
    val hasClockIn = !attendance?.clockInTime.isNullOrBlank()
    val hasClockOut = !attendance?.clockOutTime.isNullOrBlank()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. HEADER GRADIEN CYAN + KARTU HERO ABSENSI OVERLAP
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Latar gradien melengkung di bawah
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp)
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(ClockBaseColors.BrandGradient)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(Modifier.height(10.dp))

                    // Baris atas: Company Switcher + Tombol Notifikasi
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.18f))
                                .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(999.dp))
                                .clickable { showWorkspaceSheet = true }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apartment,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = uiState.activeCompanyName,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Ganti perusahaan",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Tombol Notifikasi (48.dp touch target) + Badge Merah
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .bounceClick(onClick = onOpenNotifications)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.20f))
                                .border(1.dp, Color.White.copy(alpha = 0.32f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Pusat Notifikasi",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            if (uiState.unreadNotificationCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-4).dp, y = 4.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(ClockBaseColors.ErrorMain)
                                        .border(1.5.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (uiState.unreadNotificationCount > 9) "9+" else uiState.unreadNotificationCount.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Sapaan & Identitas Karyawan
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(2.dp, ClockBaseColors.SoftCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val initials = uiState.employee.fullName
                                .split(" ")
                                .filter { it.isNotBlank() }
                                .take(2)
                                .joinToString("") { it.first().uppercase() }
                                .ifBlank { "CB" }
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = ClockBaseColors.DeepCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$greeting, $firstName 👋",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = Color.White,
                                    fontSize = 20.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${uiState.employee.jobTitle} · ID ${uiState.employee.employeeId}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = ClockBaseColors.SoftCyan
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // KARTU HERO ABSENSI (Clock In / Out + Live WIB Clock)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 10.dp,
                                shape = RoundedCornerShape(22.dp),
                                ambientColor = ClockBaseColors.DeepCyan.copy(alpha = 0.16f),
                                spotColor = ClockBaseColors.DeepCyan.copy(alpha = 0.16f)
                            ),
                        shape = RoundedCornerShape(22.dp),
                        color = ClockBaseColors.PureWhite,
                        border = BorderStroke(1.dp, ClockBaseColors.CyanBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Baris Tanggal & Status Badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .graphicsLayer { alpha = pulseAlpha }
                                            .clip(CircleShape)
                                            .background(
                                                if (hasClockIn) ClockBaseColors.SuccessMain else ClockBaseColors.PrimaryCyan
                                            )
                                    )
                                    Text(
                                        text = nowWib.format(dateFormatter),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = ClockBaseColors.TextSecondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }

                                val (statusText, statusBg, statusFg) = when {
                                    hasClockIn && hasClockOut -> Triple(
                                        "Shift Selesai",
                                        ClockBaseColors.SuccessBg,
                                        ClockBaseColors.SuccessText
                                    )
                                    hasClockIn -> Triple(
                                        "Sudah Clock In",
                                        ClockBaseColors.SuccessBg,
                                        ClockBaseColors.SuccessText
                                    )
                                    else -> Triple(
                                        "Belum Absen",
                                        ClockBaseColors.WarningBg,
                                        ClockBaseColors.WarningText
                                    )
                                }
                                ClockBaseStatusBadge(
                                    text = statusText,
                                    backgroundColor = statusBg,
                                    contentColor = statusFg,
                                    icon = if (hasClockIn) Icons.Rounded.CheckCircle else Icons.Rounded.AccessTime
                                )
                            }

                            // Jam Live WIB Besar + Info Shift
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    AnimatedContent(
                                        targetState = nowWib.format(timeFormatter),
                                        transitionSpec = {
                                            (fadeIn(tween(180)) + slideInVertically { it / 6 })
                                                .togetherWith(fadeOut(tween(140)) + slideOutVertically { -it / 6 })
                                        },
                                        label = "live_clock"
                                    ) { timeText ->
                                        Text(
                                            text = timeText,
                                            style = MaterialTheme.typography.displaySmall.copy(
                                                fontSize = 36.sp,
                                                letterSpacing = 1.sp,
                                                color = ClockBaseColors.TextPrimary
                                            )
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "WIB",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = ClockBaseColors.DeepCyan,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(ClockBaseColors.SoftCyanSurface)
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = uiState.companyConfig.shiftLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = ClockBaseColors.DeepCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            // 3 Kolom Ringkas: Masuk · Pulang · Sisa Cuti
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ClockBaseColors.IceCyan)
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AttendanceStatCell(
                                    label = "Masuk",
                                    value = attendance?.clockInTime?.take(5)?.ifBlank { "--:--" } ?: "--:--",
                                    valueColor = if (hasClockIn) ClockBaseColors.SuccessText else ClockBaseColors.TextMuted,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(28.dp)
                                        .background(ClockBaseColors.CyanBorder)
                                )
                                AttendanceStatCell(
                                    label = "Pulang",
                                    value = attendance?.clockOutTime?.take(5)?.ifBlank { "--:--" } ?: "--:--",
                                    valueColor = if (hasClockOut) ClockBaseColors.DeepCyan else ClockBaseColors.TextMuted,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(28.dp)
                                        .background(ClockBaseColors.CyanBorder)
                                )
                                AttendanceStatCell(
                                    label = "Sisa Cuti",
                                    value = "${uiState.employee.annualLeaveBalance} Hari",
                                    valueColor = ClockBaseColors.DeepCyan,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Tombol CTA Utama Clock In / Clock Out
                            val ctaLabel = when {
                                hasClockIn && hasClockOut -> "Lihat Ringkasan Absensi Hari Ini"
                                hasClockIn -> "Clock Out Sekarang"
                                else -> "Clock In Sekarang"
                            }
                            ClockBasePrimaryButton(
                                text = ctaLabel,
                                leadingIcon = Icons.Rounded.CameraAlt,
                                containerColor = if (hasClockIn && !hasClockOut) {
                                    ClockBaseColors.DarkTealGradient
                                } else {
                                    ClockBaseColors.DeepCyan
                                },
                                onClick = onClockInClick
                            )
                        }
                    }
                }
            }
        }

        // 2. GRID 2x5 — 10 MODUL UTAMA HRIS
        item {
            StaggeredEntrance(index = 0) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Layanan Karyawan",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "10 Modul HRIS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = ClockBaseColors.DeepCyan,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    ClockBaseCard(padding = 12.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            modules.chunked(5).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    rowItems.forEach { module ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .bounceClick(scaleDown = 0.92f) {
                                                    onModuleClick(module.key)
                                                }
                                                .padding(vertical = 2.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(15.dp))
                                                    .background(module.bgTint),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = module.icon,
                                                    contentDescription = module.label,
                                                    tint = module.tint,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = module.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ClockBaseColors.TextPrimary
                                                ),
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. RINGKASAN PERFORMA & KUOTA BULAN INI
        item {
            StaggeredEntrance(index = 1) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "Ringkasan Bulan Ini",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniMetricCard(
                            title = "Kehadiran",
                            value = "${uiState.attendancePercentage}%",
                            subtitle = "Tepat waktu",
                            progress = uiState.attendancePercentage / 100f,
                            fillColor = ClockBaseColors.SuccessMain,
                            modifier = Modifier.weight(1f)
                        )
                        MiniMetricCard(
                            title = "Kuota Cuti",
                            value = "${uiState.employee.annualLeaveBalance}/${uiState.employee.annualLeaveQuota}",
                            subtitle = "Hari tersisa",
                            progress = uiState.employee.annualLeaveBalance.toFloat() /
                                    uiState.employee.annualLeaveQuota.coerceAtLeast(1).toFloat(),
                            fillColor = ClockBaseColors.PrimaryCyan,
                            modifier = Modifier.weight(1f)
                        )
                        MiniMetricCard(
                            title = "Skor KPI",
                            value = "${uiState.employee.kpiScore}",
                            subtitle = "Sangat Baik",
                            progress = uiState.employee.kpiScore / 100f,
                            fillColor = ClockBaseColors.DeepCyan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 4. HEADER SECTION PENGUMUMAN
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pengumuman Terbaru",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onModuleClick("pengumuman") }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lihat Semua",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = ClockBaseColors.DeepCyan,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = ClockBaseColors.DeepCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 5. DAFTAR KARTU PENGUMUMAN
        itemsIndexed(
            items = uiState.announcements,
            key = { _, item -> item.id }
        ) { index, announcement ->
            StaggeredEntrance(index = index + 2) {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ClockBaseCard(
                        modifier = Modifier.bounceClick(scaleDown = 0.97f) {
                            selectedAnnouncement = announcement
                        },
                        padding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ClockBaseStatusBadge(
                                text = announcement.category,
                                backgroundColor = if (announcement.isPinned) {
                                    ClockBaseColors.SoftCyan
                                } else {
                                    ClockBaseColors.SoftCyanSurface
                                },
                                contentColor = ClockBaseColors.DeepCyan,
                                icon = Icons.Rounded.Campaign
                            )
                            if (announcement.isPinned) {
                                Text(
                                    text = "Disematkan",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ClockBaseColors.WarningText,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = announcement.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = ClockBaseColors.TextPrimary
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = announcement.summary,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = ClockBaseColors.TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = announcement.eventDate,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ClockBaseColors.TextMuted
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    // BOTTOM SHEET: COMPANY SWITCHER
    if (showWorkspaceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWorkspaceSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = ClockBaseColors.PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Pilih Workspace Perusahaan",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Ganti cabang atau entitas perusahaan yang terhubung dengan akun Anda.",
                    style = MaterialTheme.typography.bodyMedium
                )
                uiState.workspaces.forEach { ws ->
                    val active = ws.code == uiState.selectedWorkspaceCode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) ClockBaseColors.SoftCyanSurface else ClockBaseColors.IceCyan)
                            .border(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) ClockBaseColors.DeepCyan else ClockBaseColors.CyanBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                onSelectWorkspace(ws.code)
                                showWorkspaceSheet = false
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) ClockBaseColors.DeepCyan else ClockBaseColors.SoftCyan),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Apartment,
                                    contentDescription = null,
                                    tint = if (active) Color.White else ClockBaseColors.DeepCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = ws.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${ws.branch} · ${ws.code}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                        if (active) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Aktif",
                                tint = ClockBaseColors.DeepCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    // BOTTOM SHEET: DETAIL PENGUMUMAN
    selectedAnnouncement?.let { item ->
        ModalBottomSheet(
            onDismissRequest = { selectedAnnouncement = null },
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
                    text = item.category,
                    backgroundColor = ClockBaseColors.SoftCyan,
                    contentColor = ClockBaseColors.DeepCyan,
                    icon = Icons.Rounded.Campaign
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineSmall
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ClockBaseColors.IceCyan)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = ClockBaseColors.DeepCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = item.eventDate,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = ClockBaseColors.TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    if (item.eventLocation.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = ClockBaseColors.DeepCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = item.eventLocation,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
                HorizontalDivider(color = ClockBaseColors.CyanBorder)
                Text(
                    text = item.content.ifBlank { item.summary },
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = ClockBaseColors.TextSecondary,
                        lineHeight = 24.sp
                    )
                )
                Spacer(Modifier.height(6.dp))
                ClockBasePrimaryButton(
                    text = "Mengerti & Tutup",
                    onClick = { selectedAnnouncement = null }
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun AttendanceStatCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.TextMuted)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        )
    }
}

@Composable
private fun MiniMetricCard(
    title: String,
    value: String,
    subtitle: String,
    progress: Float,
    fillColor: Color,
    modifier: Modifier = Modifier
) {
    ClockBaseCard(modifier = modifier, padding = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = ClockBaseColors.TextSecondary,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Rounded.TrendingUp,
                contentDescription = null,
                tint = fillColor,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 20.sp,
                color = ClockBaseColors.TextPrimary
            )
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
        )
        Spacer(Modifier.height(8.dp))
        AnimatedCyanProgressBar(
            targetProgress = progress,
            height = 6.dp,
            fillColor = fillColor
        )
    }
}