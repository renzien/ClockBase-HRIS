package com.renzien.clockbase.ui.screens.attendance

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.renzien.clockbase.data.model.AttendanceRecord
import com.renzien.clockbase.data.model.CompanyConfig
import com.renzien.clockbase.data.model.Employee
import com.renzien.clockbase.data.repository.ClockBaseRepository
import com.renzien.clockbase.util.GeofenceHelper
import com.renzien.clockbase.util.LocationCheckResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

data class AttendanceUiState(
    val employee: Employee = Employee(),
    val companyConfig: CompanyConfig = CompanyConfig(),
    val todayAttendance: AttendanceRecord? = null,
    val capturedPhotoFile: File? = null,
    val isLoadingLocation: Boolean = false,
    val locationResult: LocationCheckResult? = null,
    val locationError: String? = null,
    val isWfaMode: Boolean = false,
    val wfaNote: String = "",
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val lastSubmittedRecord: AttendanceRecord? = null,
    val lastSubmittedWasClockOut: Boolean = false,
    val historyList: List<AttendanceRecord> = emptyList(),
    val isLoadingHistory: Boolean = false,
    val historyError: String? = null
) {
    val isClockOutMode: Boolean
        get() = !todayAttendance?.clockInTime.isNullOrBlank() && todayAttendance?.clockOutTime.isNullOrBlank()
}

class AttendanceViewModel(
    private val repository: ClockBaseRepository = ClockBaseRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AttendanceUiState())
    val uiState: StateFlow<AttendanceUiState> = _uiState.asStateFlow()

    fun prepareAttendanceSession(
        employee: Employee,
        companyConfig: CompanyConfig,
        todayAttendance: AttendanceRecord?
    ) {
        _uiState.update {
            it.copy(
                employee = employee,
                companyConfig = companyConfig,
                todayAttendance = todayAttendance,
                capturedPhotoFile = null,
                locationResult = null,
                locationError = null,
                isWfaMode = false,
                wfaNote = "",
                isSubmitting = false,
                submitError = null
            )
        }
    }

    fun onPhotoCaptured(file: File) {
        _uiState.update {
            it.copy(
                capturedPhotoFile = file,
                submitError = null
            )
        }
    }

    fun fetchLocation(context: Context) {
        val cfg = _uiState.value.companyConfig
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingLocation = true,
                    locationError = null
                )
            }
            GeofenceHelper.checkCurrentLocation(
                context = context,
                officeLat = cfg.officeLat,
                officeLng = cfg.officeLng,
                maxRadiusMeters = cfg.maxRadiusMeters
            ).onSuccess { result ->
                _uiState.update {
                    it.copy(
                        isLoadingLocation = false,
                        locationResult = result,
                        locationError = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingLocation = false,
                        locationError = err.message ?: "Gagal memeriksa lokasi GPS."
                    )
                }
            }
        }
    }

    fun enableWfaMode(note: String) {
        val loc = _uiState.value.locationResult
        if (loc?.isMockLocation == true) return
        _uiState.update {
            it.copy(
                isWfaMode = true,
                wfaNote = note.trim().ifBlank { "Work From Anywhere" },
                submitError = null
            )
        }
    }

    fun updateWfaNote(note: String) {
        _uiState.update { it.copy(wfaNote = note) }
    }

    fun submitAttendance(onSuccess: () -> Unit) {
        val state = _uiState.value
        val loc = state.locationResult
        if (loc == null) {
            _uiState.update { it.copy(submitError = "Lokasi GPS belum tersedia. Silakan periksa ulang.") }
            return
        }
        if (loc.isMockLocation) {
            _uiState.update { it.copy(submitError = "Lokasi palsu (Mock GPS) terdeteksi. Absensi ditolak.") }
            return
        }
        if (!loc.isWithinRadius && !state.isWfaMode) {
            _uiState.update { it.copy(submitError = "Anda berada di luar radius kantor. Gunakan mode WFA jika sedang dinas luar.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }

            val nowWib = ZonedDateTime.now(ZoneId.of("Asia/Jakarta"))
            val dateKey = nowWib.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val timeStr = nowWib.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            val uid = repository.currentUid() ?: state.employee.uid.ifBlank { "emp_local" }

            val computedStatus = when {
                state.isWfaMode -> "Mode WFA"
                nowWib.hour > 8 || (nowWib.hour == 8 && nowWib.minute > 5) -> "Telat"
                else -> "Tepat Waktu"
            }

            val fullAddress = if (state.isWfaMode) {
                val noteLabel = state.wfaNote.ifBlank { "Mode WFA" }
                "${loc.address} ($noteLabel)"
            } else {
                loc.address
            }

            val existing = state.todayAttendance
            val isClockOut = state.isClockOutMode && existing != null

            val record = if (isClockOut && existing != null) {
                existing.copy(
                    clockOutTime = timeStr,
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    address = fullAddress
                )
            } else {
                AttendanceRecord(
                    id = "${uid}_$dateKey",
                    employeeUid = uid,
                    employeeName = state.employee.fullName,
                    employeeId = state.employee.employeeId,
                    dateKey = dateKey,
                    clockInTime = timeStr,
                    clockOutTime = "",
                    status = computedStatus,
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    address = fullAddress,
                    selfieUrl = "",
                    createdAt = Timestamp.now()
                )
            }

            repository.clockInWithSelfie(record, state.capturedPhotoFile)
                .onSuccess { savedRecord ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            todayAttendance = savedRecord,
                            lastSubmittedRecord = savedRecord,
                            lastSubmittedWasClockOut = isClockOut,
                            submitError = null
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = err.message ?: "Gagal mengirim data absensi. Periksa koneksi internet Anda."
                        )
                    }
                }
        }
    }

    fun loadHistory() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHistory = true, historyError = null) }
            repository.getAttendanceHistory()
                .onSuccess { items ->
                    _uiState.update {
                        it.copy(
                            isLoadingHistory = false,
                            historyList = items,
                            historyError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingHistory = false,
                            historyError = err.message ?: "Gagal memuat riwayat absensi."
                        )
                    }
                }
        }
    }
}
