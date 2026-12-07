package com.renzien.clockbase.ui.screens.ess

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.renzien.clockbase.data.model.Employee
import com.renzien.clockbase.data.model.SpaceBooking
import com.renzien.clockbase.data.model.TaskItem
import com.renzien.clockbase.data.repository.ClockBaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ApprovalItem(
    val id: String,
    val requesterName: String,
    val department: String,
    val category: String,
    val summary: String,
    val dateLabel: String,
    val status: String = "Menunggu", // Menunggu | Disetujui | Ditolak
    val rejectReason: String = ""
)

data class TrainingCourse(
    val id: String,
    val title: String,
    val category: String,
    val durationLabel: String,
    val progressPercent: Int,
    val modulesDone: Int,
    val totalModules: Int,
    val isMandatory: Boolean
)

data class DirectoryMember(
    val name: String,
    val jobTitle: String,
    val department: String,
    val email: String,
    val phone: String,
    val statusLabel: String
)

data class EssUiState(
    val employee: Employee = Employee(),
    val approvals: List<ApprovalItem> = defaultApprovals(),
    val tasks: List<TaskItem> = defaultTasks(),
    val courses: List<TrainingCourse> = defaultCourses(),
    val spaceBookings: List<SpaceBooking> = emptyList(),
    val directoryMembers: List<DirectoryMember> = defaultDirectoryMembers(),
    val acknowledgedAnnouncementIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
) {
    val pendingApprovalCount: Int
        get() = approvals.count { it.status == "Menunggu" }
}

class EssViewModel(
    private val repository: ClockBaseRepository = ClockBaseRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(EssUiState())
    val uiState: StateFlow<EssUiState> = _uiState.asStateFlow()

    fun bindEmployee(employee: Employee) {
        _uiState.update { it.copy(employee = employee) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    // ==================== 16 & 34: PERSETUJUAN TIM ====================

    fun approveItem(id: String) {
        _uiState.update { state ->
            state.copy(
                approvals = state.approvals.map { item ->
                    if (item.id == id) item.copy(status = "Disetujui", rejectReason = "") else item
                },
                statusMessage = "Pengajuan berhasil disetujui."
            )
        }
    }

    fun rejectItem(id: String, reason: String) {
        val cleanReason = reason.trim().ifBlank { "Jadwal tim belum memungkinkan saat ini." }
        _uiState.update { state ->
            state.copy(
                approvals = state.approvals.map { item ->
                    if (item.id == id) item.copy(status = "Ditolak", rejectReason = cleanReason) else item
                },
                statusMessage = "Pengajuan ditolak dengan alasan tercatat."
            )
        }
    }

    // ==================== 17: TUGAS HARIAN (FIRESTORE) ====================

    fun loadTasks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getTasks()
                .onSuccess { remote ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            tasks = if (remote.isNotEmpty()) remote else defaultTasks()
                        )
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoading = false) }
                }
        }
    }

    fun addTask(title: String, category: String, priority: String, dueDate: String) {
        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Judul tugas tidak boleh kosong.") }
            return
        }
        val uid = repository.currentUid() ?: _uiState.value.employee.uid.ifBlank { "emp_local" }
        val newTask = TaskItem(
            employeeUid = uid,
            title = title.trim(),
            category = category,
            priority = priority,
            dueDate = dueDate.ifBlank { "Minggu Ini" },
            isDone = false,
            createdAt = Timestamp.now()
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            repository.saveTask(newTask)
                .onSuccess { docId ->
                    val saved = newTask.copy(id = docId)
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            tasks = listOf(saved) + it.tasks.filterNot { t -> t.id.startsWith("demo_") },
                            statusMessage = "Tugas baru berhasil ditambahkan."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = err.message ?: "Gagal menyimpan tugas.")
                    }
                }
        }
    }

    fun toggleTask(task: TaskItem) {
        val updated = task.copy(isDone = !task.isDone)
        _uiState.update { state ->
            state.copy(tasks = state.tasks.map { if (it.id == task.id) updated else it })
        }
        if (!task.id.startsWith("demo_")) {
            viewModelScope.launch {
                repository.saveTask(updated)
            }
        }
    }

    // ==================== 18: PELATIHAN LMS ====================

    fun advanceCourseProgress(courseId: String) {
        _uiState.update { state ->
            state.copy(
                courses = state.courses.map { c ->
                    if (c.id == courseId && c.modulesDone < c.totalModules) {
                        val nextDone = c.modulesDone + 1
                        val pct = ((nextDone * 100f) / c.totalModules.coerceAtLeast(1)).toInt().coerceIn(0, 100)
                        c.copy(modulesDone = nextDone, progressPercent = pct)
                    } else c
                }
            )
        }
    }

    // ==================== 14: SPACES & FASILITAS ====================

    fun loadSpaceBookings() {
        viewModelScope.launch {
            repository.getSpaceBookings().onSuccess { items ->
                _uiState.update { it.copy(spaceBookings = items) }
            }
        }
    }

    fun bookSpace(
        spaceName: String,
        date: String,
        timeSlot: String,
        purpose: String,
        onSuccess: () -> Unit
    ) {
        if (purpose.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Agenda / keperluan pemesanan wajib diisi.") }
            return
        }
        val emp = _uiState.value.employee
        val uid = repository.currentUid() ?: emp.uid.ifBlank { "emp_local" }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val booking = SpaceBooking(
                employeeUid = uid,
                employeeName = emp.fullName,
                spaceName = spaceName,
                date = date,
                timeSlot = timeSlot,
                purpose = purpose.trim(),
                status = "Terkonfirmasi",
                createdAt = Timestamp.now()
            )
            repository.submitSpaceBooking(booking)
                .onSuccess { docId ->
                    val saved = booking.copy(id = docId)
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            spaceBookings = listOf(saved) + it.spaceBookings,
                            statusMessage = "Ruang $spaceName berhasil dipesan."
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = err.message ?: "Gagal memesan ruang.")
                    }
                }
        }
    }

    // ==================== 32: DIREKTORI KARYAWAN ====================

    fun loadDirectory() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val remoteEmployees = repository.getAllEmployees().getOrNull().orEmpty()
            val mappedRemote = remoteEmployees.mapIndexed { idx, emp ->
                DirectoryMember(
                    name = emp.fullName,
                    jobTitle = emp.jobTitle,
                    department = emp.department,
                    email = emp.email,
                    phone = "0812-8800-10${(idx + 10)}",
                    statusLabel = if (emp.uid == _uiState.value.employee.uid) "Aktif" else "Di Kantor"
                )
            }
            val merged = (mappedRemote + defaultDirectoryMembers())
                .distinctBy { it.email.lowercase() }

            _uiState.update { it.copy(isLoading = false, directoryMembers = merged) }
        }
    }

    // ==================== 30: SIMPAN DATA PRIBADI & PAJAK (ESS) ====================

    fun savePersonalEss(
        nikKtp: String,
        npwp: String,
        ptkpStatus: String,
        bankAccount: String,
        onSaved: (Employee) -> Unit
    ) {
        val current = _uiState.value.employee
        val uid = repository.currentUid() ?: current.uid.ifBlank { "emp_local" }
        val updated = current.copy(
            uid = uid,
            nikKtp = nikKtp.trim(),
            npwp = npwp.trim(),
            ptkpStatus = ptkpStatus,
            bankAccount = bankAccount.trim()
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, statusMessage = null) }
            repository.saveEmployeeProfile(updated)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            employee = updated,
                            statusMessage = "Data pribadi & pajak berhasil disimpan ke Firestore."
                        )
                    }
                    onSaved(updated)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = err.message ?: "Gagal menyimpan perubahan.")
                    }
                }
        }
    }

    // ==================== 33: PENGUMUMAN DIBACA ====================

    fun toggleAnnouncementRead(id: String) {
        _uiState.update { state ->
            val nextSet = if (id in state.acknowledgedAnnouncementIds) {
                state.acknowledgedAnnouncementIds - id
            } else {
                state.acknowledgedAnnouncementIds + id
            }
            state.copy(acknowledgedAnnouncementIds = nextSet)
        }
    }
}

private fun defaultApprovals(): List<ApprovalItem> = listOf(
    ApprovalItem(
        id = "apr_1",
        requesterName = "Dina Safitri",
        department = "Product & Design",
        category = "Cuti Tahunan",
        summary = "Cuti keluarga ke Bandung · 2 Hari",
        dateLabel = "18–19 Des 2026"
    ),
    ApprovalItem(
        id = "apr_2",
        requesterName = "Raka Pratama",
        department = "Engineering",
        category = "Lembur",
        summary = "Deployment server rilis v1.0 · 2.5 Jam",
        dateLabel = "Kemarin · 18:00–20:30"
    ),
    ApprovalItem(
        id = "apr_3",
        requesterName = "Nadia Kusuma",
        department = "People Ops",
        category = "Reimburse",
        summary = "Konsumsi Workshop Onboarding · Rp 420.000",
        dateLabel = "3 Hari Lalu"
    )
)

private fun defaultTasks(): List<TaskItem> = listOf(
    TaskItem(
        id = "demo_task_1",
        title = "Finalisasi Review Desain ClockBase Mobile v1.0",
        category = "UI/UX",
        priority = "Tinggi",
        dueDate = "Hari Ini · 16:00",
        isDone = false
    ),
    TaskItem(
        id = "demo_task_2",
        title = "Selesaikan Modul Pelatihan Keamanan Data Karyawan",
        category = "Kepatuhan",
        priority = "Sedang",
        dueDate = "Besok",
        isDone = false
    ),
    TaskItem(
        id = "demo_task_3",
        title = "Rekap Bukti Struk Reimburse Kesehatan Bulan Ini",
        category = "Administrasi",
        priority = "Rendah",
        dueDate = "Jumat Ini",
        isDone = true
    )
)

private fun defaultCourses(): List<TrainingCourse> = listOf(
    TrainingCourse(
        id = "lms_1",
        title = "Keamanan Data Pribadi & Privasi Karyawan (UU PDP)",
        category = "Wajib",
        durationLabel = "15 Menit",
        progressPercent = 66,
        modulesDone = 2,
        totalModules = 3,
        isMandatory = true
    ),
    TrainingCourse(
        id = "lms_2",
        title = "Desain Sistem Aksesibel Semua Usia (WCAG AA)",
        category = "Teknis",
        durationLabel = "40 Menit",
        progressPercent = 100,
        modulesDone = 4,
        totalModules = 4,
        isMandatory = false
    ),
    TrainingCourse(
        id = "lms_3",
        title = "Komunikasi Efektif & Kolaborasi Tim Hybrid",
        category = "Kepemimpinan",
        durationLabel = "25 Menit",
        progressPercent = 25,
        modulesDone = 1,
        totalModules = 4,
        isMandatory = false
    )
)

private fun defaultDirectoryMembers(): List<DirectoryMember> = listOf(
    DirectoryMember(
        name = "Carlene Lim Haris",
        jobTitle = "UI/UX Designer",
        department = "Product & Design",
        email = "carlene.lim@renzien.id",
        phone = "0812-8800-1001",
        statusLabel = "Di Kantor"
    ),
    DirectoryMember(
        name = "Raka Pratama",
        jobTitle = "Engineering Lead",
        department = "Engineering",
        email = "raka.pratama@renzien.id",
        phone = "0812-8800-1002",
        statusLabel = "Di Kantor"
    ),
    DirectoryMember(
        name = "Dina Safitri",
        jobTitle = "Product Designer",
        department = "Product & Design",
        email = "dina.safitri@renzien.id",
        phone = "0812-8800-1003",
        statusLabel = "Mode WFA"
    ),
    DirectoryMember(
        name = "Nadia Kusuma",
        jobTitle = "HR & People Ops",
        department = "People Ops",
        email = "nadia.kusuma@renzien.id",
        phone = "0812-8800-1004",
        statusLabel = "Di Kantor"
    ),
    DirectoryMember(
        name = "Budi Santoso",
        jobTitle = "Finance & Payroll Specialist",
        department = "Finance",
        email = "budi.santoso@renzien.id",
        phone = "0812-8800-1005",
        statusLabel = "Cuti"
    )
)
