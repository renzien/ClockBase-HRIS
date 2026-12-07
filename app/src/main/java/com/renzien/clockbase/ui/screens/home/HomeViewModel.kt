package com.renzien.clockbase.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renzien.clockbase.data.model.AnnouncementItem
import com.renzien.clockbase.data.model.AttendanceRecord
import com.renzien.clockbase.data.model.CompanyConfig
import com.renzien.clockbase.data.model.Employee
import com.renzien.clockbase.data.model.NotificationItem
import com.renzien.clockbase.data.repository.ClockBaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class WorkspaceOption(
    val code: String,
    val name: String,
    val branch: String
)

data class HomeUiState(
    val isLoading: Boolean = false,
    val employee: Employee = Employee(),
    val companyConfig: CompanyConfig = CompanyConfig(),
    val workspaces: List<WorkspaceOption> = listOf(
        WorkspaceOption("RNZ-2026", "PT. Renzien Interactive", "Kantor Pusat · Jakarta Pusat"),
        WorkspaceOption("RNZ-LAB", "Renzien Digital Lab", "Studio Kreatif · Bandung")
    ),
    val selectedWorkspaceCode: String = "RNZ-2026",
    val todayAttendance: AttendanceRecord? = null,
    val announcements: List<AnnouncementItem> = defaultAnnouncements(),
    val notifications: List<NotificationItem> = defaultNotifications(),
    val attendancePercentage: Int = 96,
    val pendingApprovalCount: Int = 2
) {
    val unreadNotificationCount: Int
        get() = notifications.count { it.isUnread }

    val activeCompanyName: String
        get() = workspaces.firstOrNull { it.code == selectedWorkspaceCode }?.name
            ?: companyConfig.name
}

class HomeViewModel(
    private val repository: ClockBaseRepository = ClockBaseRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val employee = repository.loadCurrentEmployee().getOrNull() ?: Employee()
            val companyConfig = repository.loadCompanyConfig(employee.companyCode).getOrNull()
                ?: CompanyConfig(code = employee.companyCode, name = employee.companyName)

            val todayKey = LocalDate.now(ZoneId.of("Asia/Jakarta"))
                .format(DateTimeFormatter.ISO_LOCAL_DATE)
            val todayAttendance = repository.getTodayAttendance(todayKey).getOrNull()

            val remoteAnnouncements = repository.getAnnouncements().getOrNull().orEmpty()
            val finalAnnouncements = if (remoteAnnouncements.isNotEmpty()) {
                remoteAnnouncements
            } else {
                defaultAnnouncements()
            }

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    employee = employee,
                    companyConfig = companyConfig,
                    selectedWorkspaceCode = employee.companyCode.ifBlank { "RNZ-2026" },
                    todayAttendance = todayAttendance,
                    announcements = finalAnnouncements
                )
            }
        }
    }

    fun selectWorkspace(code: String) {
        _uiState.update { it.copy(selectedWorkspaceCode = code) }
    }

    fun markNotificationRead(notificationId: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { item ->
                    if (item.id == notificationId) item.copy(isUnread = false) else item
                }
            )
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isUnread = false) }
            )
        }
    }

    fun clearSessionState() {
        _uiState.value = HomeUiState()
    }
}

private fun defaultAnnouncements(): List<AnnouncementItem> = listOf(
    AnnouncementItem(
        id = "ann_1",
        category = "HR Event",
        title = "Townhall Q4 & Apresiasi Karyawan Renzien 2026",
        summary = "Bergabung bersama seluruh tim untuk pemaparan pencapaian kuartal ini & makan siang bersama.",
        content = "Halo seluruh tim PT. Renzien Interactive! Kami mengundang Anda hadir dalam acara Townhall Q4 2026 yang akan membahas roadmap produk 2027, penghargaan karyawan teladan, serta sesi makan siang bersama. Pastikan melakukan presensi kehadiran di aplikasi ClockBase sebelum acara dimulai.",
        eventDate = "Jumat, 18 Des 2026 · 10:00 WIB",
        eventLocation = "CoHive Menara Tekno Lt. 12 & Zoom Hybrid",
        isPinned = true
    ),
    AnnouncementItem(
        id = "ann_2",
        category = "Kebijakan",
        title = "Pembaruan Batas Pengajuan Reimburse & Cut-Off Payroll",
        summary = "Klaim reimburse bulan ini harap dikirim paling lambat tanggal 22 pukul 17:00 WIB.",
        content = "Untuk mempercepat proses pencairan klaim kesehatan dan operasional, seluruh bukti struk reimburse bulan berjalan wajib diunggah melalui menu Reimburse ClockBase maksimal tanggal 22 pukul 17:00 WIB. Pengajuan setelah batas waktu akan diproses pada siklus payroll berikutnya.",
        eventDate = "Berlaku Mulai 1 Des 2026",
        eventLocation = "Divisi Finance & People Ops",
        isPinned = false
    ),
    AnnouncementItem(
        id = "ann_3",
        category = "Kesehatan",
        title = "Jadwal Medical Check-Up Tahunan Karyawan Tetap",
        summary = "Pendaftaran slot MCU bersama RS Mitra Keluarga kini dibuka hingga akhir pekan ini.",
        content = "Sebagai bentuk kepedulian perusahaan terhadap kesehatan seluruh karyawan, fasilitas Medical Check-Up tahunan dapat dipilih jadwalnya melalui tim HR. Jangan lupa berpuasa 10 jam sebelum jadwal pemeriksaan laboratorium Anda.",
        eventDate = "14 – 19 Des 2026 · 07:30 WIB",
        eventLocation = "Klinik Rekanan & Area Kantor Pusat",
        isPinned = false
    )
)

private fun defaultNotifications(): List<NotificationItem> = listOf(
    NotificationItem(
        id = "notif_1",
        title = "Pengajuan Cuti Tahunan Disetujui",
        message = "Atasan Anda (Raka Pratama) telah menyetujui cuti tahunan untuk 24–25 Desember 2026.",
        type = "SUCCESS",
        timeLabel = "10 menit lalu",
        isUnread = true
    ),
    NotificationItem(
        id = "notif_2",
        title = "Pengingat Absensi Shift Reguler",
        message = "Jangan lupa melakukan Clock In dengan selfie sebelum pukul 08:00 WIB di area kantor.",
        type = "WARNING",
        timeLabel = "1 jam lalu",
        isUnread = true
    ),
    NotificationItem(
        id = "notif_3",
        title = "Slip Gaji Bulan Lalu Sudah Tersedia",
        message = "Slip gaji terenkripsi periode bulan lalu telah diterbitkan HR. Buka dengan PIN atau Biometrik.",
        type = "INFO",
        timeLabel = "Kemarin · 16:30",
        isUnread = true
    ),
    NotificationItem(
        id = "notif_4",
        title = "Klaim Reimburse Kesehatan Cair",
        message = "Klaim sebesar Rp 350.000 (Apotek K-24) telah ditransfer ke rekening Bank BCA Anda.",
        type = "SUCCESS",
        timeLabel = "3 hari lalu",
        isUnread = false
    ),
    NotificationItem(
        id = "notif_5",
        title = "Pelatihan Baru: Keamanan Data Karyawan",
        message = "Modul wajib berdurasi 15 menit telah ditambahkan ke tab Pelatihan Anda.",
        type = "INFO",
        timeLabel = "5 hari lalu",
        isUnread = false
    )
)