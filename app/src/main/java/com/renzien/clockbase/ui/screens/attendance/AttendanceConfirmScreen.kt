package com.renzien.clockbase.ui.screens.attendance

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseSecondaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTextField
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.theme.ClockBaseColors
import com.renzien.clockbase.util.GeofenceHelper
import com.renzien.clockbase.util.LocationCheckResult
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class ConfirmScreenMode {
    LOADING_GPS,
    GPS_ERROR,
    MOCK_GPS,
    OUT_OF_RADIUS,
    READY
}

/**
 * 07 · Konfirmasi Kehadiran & 25 · Peringatan Luar Radius GPS (+ Opsi WFA / Dinas Luar)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AttendanceConfirmScreen(
    viewModel: AttendanceViewModel,
    onBackToCamera: () -> Unit,
    onSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.fetchLocation(context)
    }

    LaunchedEffect(Unit) {
        if (GeofenceHelper.hasLocationPermission(context)) {
            viewModel.fetchLocation(context)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val loc = state.locationResult
    val screenMode = when {
        state.isLoadingLocation -> ConfirmScreenMode.LOADING_GPS
        state.locationError != null && loc == null -> ConfirmScreenMode.GPS_ERROR
        loc?.isMockLocation == true -> ConfirmScreenMode.MOCK_GPS
        loc != null && !loc.isWithinRadius && !state.isWfaMode -> ConfirmScreenMode.OUT_OF_RADIUS
        loc != null -> ConfirmScreenMode.READY
        else -> ConfirmScreenMode.LOADING_GPS
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(
            title = if (screenMode == ConfirmScreenMode.OUT_OF_RADIUS) {
                "Lokasi di Luar Radius"
            } else {
                "Konfirmasi Kehadiran"
            },
            onBackClick = onBackToCamera
        )

        AnimatedContent(
            targetState = screenMode,
            transitionSpec = { fadeIn(tween(240)).togetherWith(fadeOut(tween(180))) },
            label = "confirm_mode"
        ) { mode ->
            when (mode) {
                ConfirmScreenMode.LOADING_GPS -> LoadingGpsSection()

                ConfirmScreenMode.GPS_ERROR -> GpsErrorSection(
                    errorMessage = state.locationError.orEmpty(),
                    onRetry = {
                        if (GeofenceHelper.hasLocationPermission(context)) {
                            viewModel.fetchLocation(context)
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    }
                )

                ConfirmScreenMode.MOCK_GPS -> MockGpsWarningSection(
                    onRecheck = { viewModel.fetchLocation(context) }
                )

                ConfirmScreenMode.OUT_OF_RADIUS -> OutOfRadiusSection(
                    state = state,
                    loc = loc!!,
                    onRefreshGps = { viewModel.fetchLocation(context) },
                    onUpdateWfaNote = viewModel::updateWfaNote,
                    onConfirmWfa = { note -> viewModel.enableWfaMode(note) }
                )

                ConfirmScreenMode.READY -> ReadyConfirmSection(
                    state = state,
                    loc = loc!!,
                    onRetakePhoto = onBackToCamera,
                    onSubmit = { viewModel.submitAttendance(onSuccess) }
                )
            }
        }
    }
}

@Composable
private fun LoadingGpsSection() {
    val infinite = rememberInfiniteTransition(label = "gps_radar")
    val pulseScale by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                }
                .clip(CircleShape)
                .background(ClockBaseColors.SoftCyan),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.GpsFixed,
                contentDescription = null,
                tint = ClockBaseColors.DeepCyan,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(Modifier.height(22.dp))
        Text("Memverifikasi Lokasi GPS Anda...", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            "Menghitung jarak akurat ke koordinat kantor & memeriksa keamanan perangkat.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun GpsErrorSection(
    errorMessage: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(ClockBaseColors.WarningBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOff,
                contentDescription = null,
                tint = ClockBaseColors.WarningText,
                modifier = Modifier.size(46.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
        Text("Lokasi GPS Tidak Terdeteksi", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(errorMessage, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        ClockBasePrimaryButton(
            text = "Coba Periksa Lokasi Lagi",
            leadingIcon = Icons.Rounded.Refresh,
            onClick = onRetry
        )
    }
}

@Composable
private fun MockGpsWarningSection(onRecheck: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(ClockBaseColors.ErrorBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = ClockBaseColors.ErrorText,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
        ClockBaseStatusBadge(
            text = "Keamanan Anti-Fake GPS Aktif",
            backgroundColor = ClockBaseColors.ErrorBg,
            contentColor = ClockBaseColors.ErrorText,
            icon = Icons.Rounded.Error
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Terdeteksi Lokasi Palsu (Mock GPS)",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Nonaktifkan aplikasi Mock Location atau Fake GPS di perangkat Anda sebelum melanjutkan proses absensi.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        ClockBasePrimaryButton(
            text = "Periksa Ulang GPS",
            leadingIcon = Icons.Rounded.Refresh,
            containerColor = ClockBaseColors.ErrorText,
            onClick = onRecheck
        )
    }
}

/**
 * 25 · Peringatan Luar Radius GPS + Pengajuan WFA / Dinas Luar
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OutOfRadiusSection(
    state: AttendanceUiState,
    loc: LocationCheckResult,
    onRefreshGps: () -> Unit,
    onUpdateWfaNote: (String) -> Unit,
    onConfirmWfa: (String) -> Unit
) {
    var showWfaForm by remember { mutableStateOf(false) }
    val presetReasons = remember {
        listOf("Work From Anywhere", "Kunjungan Klien", "Dinas Luar Kota")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(ClockBaseColors.WarningBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = ClockBaseColors.WarningText,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            ClockBaseStatusBadge(
                text = "Jarak ${GeofenceHelper.formatDistance(loc.distanceMeters)} dari Kantor · Batas ${state.companyConfig.maxRadiusMeters.toInt()} m",
                backgroundColor = ClockBaseColors.WarningBg,
                contentColor = ClockBaseColors.WarningText,
                icon = Icons.Rounded.LocationOn
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Anda Berada di Luar Radius Kantor",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Untuk absen normal, silakan mendekat ke titik lokasi kantor atau gunakan Mode WFA jika sedang bertugas di luar.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        ClockBaseCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Apartment, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(18.dp))
                Text("Lokasi Kantor Terdaftar", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
            Spacer(Modifier.height(4.dp))
            Text(state.companyConfig.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(state.companyConfig.officeAddress, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = ClockBaseColors.CyanBorder)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.LocationOn, null, tint = ClockBaseColors.WarningText, modifier = Modifier.size(18.dp))
                Text("Lokasi Anda Saat Ini", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
            Spacer(Modifier.height(4.dp))
            Text(loc.address, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
        }

        ClockBasePrimaryButton(
            text = "Perbarui Lokasi GPS Sekarang",
            leadingIcon = Icons.Rounded.Refresh,
            onClick = onRefreshGps
        )

        ClockBaseSecondaryButton(
            text = if (showWfaForm) "Tutup Form Mode WFA" else "Ajukan Absensi Mode WFA / Dinas Luar",
            leadingIcon = Icons.Rounded.WorkOutline,
            onClick = { showWfaForm = !showWfaForm }
        )

        AnimatedVisibility(visible = showWfaForm) {
            ClockBaseCard {
                Text("Pilih / Tulis Alasan Tugas Luar", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetReasons.forEach { preset ->
                        val selected = state.wfaNote == preset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) ClockBaseColors.DeepCyan else ClockBaseColors.SoftCyanSurface)
                                .border(
                                    1.dp,
                                    if (selected) ClockBaseColors.DeepCyan else ClockBaseColors.CyanBorderFocus,
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable { onUpdateWfaNote(preset) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = preset,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (selected) Color.White else ClockBaseColors.DeepCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                ClockBaseTextField(
                    label = "Keterangan Lokasi / Tugas",
                    value = state.wfaNote,
                    onValueChange = onUpdateWfaNote,
                    placeholder = "Contoh: Meeting klien di Jakarta Selatan"
                )
                Spacer(Modifier.height(14.dp))
                ClockBasePrimaryButton(
                    text = "Lanjut Konfirmasi Mode WFA",
                    onClick = { onConfirmWfa(state.wfaNote) }
                )
            }
        }
    }
}

/**
 * 07 · Catat Kehadiran (Konfirmasi Selfie + Waktu WIB + Lokasi Terverifikasi)
 */
@Composable
private fun ReadyConfirmSection(
    state: AttendanceUiState,
    loc: LocationCheckResult,
    onRetakePhoto: () -> Unit,
    onSubmit: () -> Unit
) {
    val wibZone = remember { ZoneId.of("Asia/Jakarta") }
    val localeId = remember { Locale.forLanguageTag("id-ID") }
    val nowWib = remember { ZonedDateTime.now(wibZone) }
    val formattedDate = remember { nowWib.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", localeId)) }
    val formattedTime = remember { nowWib.format(DateTimeFormatter.ofPattern("HH:mm:ss", localeId)) }

    val statusBadge = when {
        state.isWfaMode -> Triple("Mode WFA", ClockBaseColors.SoftCyan, ClockBaseColors.DeepCyan)
        nowWib.hour > 8 || (nowWib.hour == 8 && nowWib.minute > 5) ->
            Triple("Telat", ClockBaseColors.WarningBg, ClockBaseColors.WarningText)
        else -> Triple("Tepat Waktu", ClockBaseColors.SuccessBg, ClockBaseColors.SuccessText)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Preview Selfie + Tombol Foto Ulang
        StaggeredEntrance(index = 0) {
            ClockBaseCard(padding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = state.capturedPhotoFile,
                        contentDescription = "Foto Selfie Kehadiran",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ClockBaseColors.SoftCyan)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ClockBaseStatusBadge(
                            text = statusBadge.first,
                            backgroundColor = statusBadge.second,
                            contentColor = statusBadge.third,
                            icon = Icons.Rounded.CheckCircle
                        )
                        Text(
                            text = if (state.isClockOutMode) "Selfie Clock Out Siap" else "Selfie Clock In Siap",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(ClockBaseColors.SoftCyanSurface)
                                .clickable(enabled = !state.isSubmitting) { onRetakePhoto() }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(15.dp))
                            Text(
                                text = "Ambil Ulang Foto",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ClockBaseColors.DeepCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        // Detail Waktu & Shift
        StaggeredEntrance(index = 1) {
            ClockBaseCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AccessTime, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(18.dp))
                    Text("Waktu Tercatat", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "$formattedTime WIB",
                    style = MaterialTheme.typography.headlineMedium.copy(color = ClockBaseColors.DeepCyan)
                )
                Text(formattedDate, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = state.companyConfig.shiftLabel,
                    style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.TextPrimary)
                )
            }
        }

        // Detail Lokasi GPS Terverifikasi
        StaggeredEntrance(index = 2) {
            ClockBaseCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(18.dp))
                        Text("Lokasi GPS Terverifikasi", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    ClockBaseStatusBadge(
                        text = if (state.isWfaMode) "WFA" else GeofenceHelper.formatDistance(loc.distanceMeters),
                        backgroundColor = ClockBaseColors.SuccessBg,
                        contentColor = ClockBaseColors.SuccessText
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (state.isWfaMode && state.wfaNote.isNotBlank()) {
                        "${loc.address}\nCatatan: ${state.wfaNote}"
                    } else {
                        loc.address
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(color = ClockBaseColors.TextPrimary)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = String.format(Locale.US, "Koordinat: %.5f, %.5f", loc.latitude, loc.longitude),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        AnimatedVisibility(visible = state.submitError != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ClockBaseColors.ErrorBg)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Error, null, tint = ClockBaseColors.ErrorText, modifier = Modifier.size(20.dp))
                Text(
                    text = state.submitError.orEmpty(),
                    style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.ErrorText)
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        if (state.isSubmitting) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(ClockBaseColors.DeepCyan),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                Spacer(Modifier.size(10.dp))
                Text(
                    text = "Mengunggah foto & menyimpan...",
                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                )
            }
        } else {
            ClockBasePrimaryButton(
                text = if (state.isClockOutMode) "Konfirmasi & Kirim Clock Out" else "Konfirmasi & Kirim Clock In",
                leadingIcon = Icons.Rounded.Send,
                onClick = onSubmit
            )
        }
    }
}
