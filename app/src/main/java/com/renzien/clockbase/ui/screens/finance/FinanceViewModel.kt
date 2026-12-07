package com.renzien.clockbase.ui.screens.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.renzien.clockbase.data.model.Employee
import com.renzien.clockbase.data.model.KasbonRequest
import com.renzien.clockbase.data.model.LeaveRequest
import com.renzien.clockbase.data.model.OvertimeRequest
import com.renzien.clockbase.data.model.ReimburseClaim
import com.renzien.clockbase.data.repository.ClockBaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToLong

data class FinanceUiState(
    val employee: Employee = Employee(),
    val leaveRequests: List<LeaveRequest> = emptyList(),
    val overtimeRequests: List<OvertimeRequest> = emptyList(),
    val reimburseClaims: List<ReimburseClaim> = emptyList(),
    val kasbonRequests: List<KasbonRequest> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val annualReimburseLimit: Long = 5_000_000L,
    val ewaAvailableLimit: Long = 4_500_000L,
    val isPayrollUnlocked: Boolean = false
)

class FinanceViewModel(
    private val repository: ClockBaseRepository = ClockBaseRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceUiState())
    val uiState: StateFlow<FinanceUiState> = _uiState.asStateFlow()

    fun bindEmployee(employee: Employee) {
        _uiState.update { it.copy(employee = employee) }
    }

    fun clearErrors() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // ==================== CUTI & IZIN ====================

    fun loadLeaves() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getLeaveRequests()
                .onSuccess { items ->
                    _uiState.update { it.copy(isLoading = false, leaveRequests = items) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memuat riwayat cuti.")
                    }
                }
        }
    }

    fun submitLeave(
        type: String,
        startDate: String,
        endDate: String,
        totalDays: Int,
        reason: String,
        onSuccess: () -> Unit
    ) {
        if (reason.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Alasan pengajuan cuti wajib diisi.") }
            return
        }
        val emp = _uiState.value.employee
        val uid = repository.currentUid() ?: emp.uid.ifBlank { "emp_local" }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val payload = LeaveRequest(
                employeeUid = uid,
                employeeName = emp.fullName,
                type = type,
                startDate = startDate,
                endDate = endDate,
                totalDays = totalDays.coerceAtLeast(1),
                reason = reason.trim(),
                status = "Menunggu",
                createdAt = Timestamp.now()
            )
            repository.submitLeave(payload)
                .onSuccess { docId ->
                    val saved = payload.copy(id = docId)
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            leaveRequests = listOf(saved) + it.leaveRequests
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message ?: "Gagal mengirim pengajuan cuti.")
                    }
                }
        }
    }

    // ==================== LEMBUR ====================

    fun calculateOvertimeEstimate(durationHours: Double): Long {
        if (durationHours <= 0.0) return 0L
        val hourlyRate = 45_000.0
        val firstHourPay = minOf(durationHours, 1.0) * 1.5 * hourlyRate
        val remainingHoursPay = maxOf(0.0, durationHours - 1.0) * 2.0 * hourlyRate
        return (firstHourPay + remainingHoursPay).roundToLong()
    }

    fun loadOvertimes() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getOvertimeRequests()
                .onSuccess { items ->
                    _uiState.update { it.copy(isLoading = false, overtimeRequests = items) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memuat riwayat lembur.")
                    }
                }
        }
    }

    fun submitOvertime(
        date: String,
        startTime: String,
        endTime: String,
        durationHours: Double,
        description: String,
        onSuccess: () -> Unit
    ) {
        if (durationHours <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Durasi lembur harus lebih dari 0 jam.") }
            return
        }
        if (description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Deskripsi pekerjaan lembur wajib diisi.") }
            return
        }

        val emp = _uiState.value.employee
        val uid = repository.currentUid() ?: emp.uid.ifBlank { "emp_local" }
        val estimatedPay = calculateOvertimeEstimate(durationHours)

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val payload = OvertimeRequest(
                employeeUid = uid,
                employeeName = emp.fullName,
                date = date,
                startTime = startTime,
                endTime = endTime,
                durationHours = durationHours,
                estimatedPay = estimatedPay,
                description = description.trim(),
                status = "Menunggu",
                createdAt = Timestamp.now()
            )
            repository.submitOvertime(payload)
                .onSuccess { docId ->
                    val saved = payload.copy(id = docId)
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            overtimeRequests = listOf(saved) + it.overtimeRequests
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message ?: "Gagal mengirim pengajuan lembur.")
                    }
                }
        }
    }

    // ==================== REIMBURSE (OCR + CLOUDFLARE UPLOAD) ====================

    fun loadReimburses() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getReimburseClaims()
                .onSuccess { items ->
                    _uiState.update { it.copy(isLoading = false, reimburseClaims = items) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memuat daftar reimburse.")
                    }
                }
        }
    }

    fun submitReimburse(
        category: String,
        merchantName: String,
        amount: Long,
        receiptDate: String,
        notes: String,
        receiptFile: File?,
        onSuccess: () -> Unit
    ) {
        if (merchantName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama merchant / klinik wajib diisi.") }
            return
        }
        if (amount <= 0L) {
            _uiState.update { it.copy(errorMessage = "Nominal klaim harus lebih dari Rp 0.") }
            return
        }

        val emp = _uiState.value.employee
        val uid = repository.currentUid() ?: emp.uid.ifBlank { "emp_local" }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val payload = ReimburseClaim(
                employeeUid = uid,
                employeeName = emp.fullName,
                category = category,
                merchantName = merchantName.trim(),
                amount = amount,
                receiptDate = receiptDate.trim(),
                notes = notes.trim(),
                receiptUrl = "",
                status = "Diproses",
                createdAt = Timestamp.now()
            )
            repository.submitReimburse(payload, receiptFile)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false) }
                    loadReimburses()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message ?: "Gagal mengirim klaim reimburse.")
                    }
                }
        }
    }

    // ==================== KASBON & EWA ====================

    fun loadKasbons() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getKasbonRequests()
                .onSuccess { items ->
                    _uiState.update { it.copy(isLoading = false, kasbonRequests = items) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memuat data kasbon.")
                    }
                }
        }
    }

    fun submitKasbon(
        amount: Long,
        tenorMonths: Int,
        reason: String,
        onSuccess: () -> Unit
    ) {
        if (amount < 500_000L) {
            _uiState.update { it.copy(errorMessage = "Minimal penarikan kasbon adalah Rp 500.000.") }
            return
        }
        if (reason.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Keperluan pengajuan kasbon wajib diisi.") }
            return
        }

        val emp = _uiState.value.employee
        val uid = repository.currentUid() ?: emp.uid.ifBlank { "emp_local" }
        val adminFee = 15_000L
        val safeTenor = tenorMonths.coerceIn(1, 3)
        val monthlyDeduction = (amount + adminFee) / safeTenor

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val payload = KasbonRequest(
                employeeUid = uid,
                employeeName = emp.fullName,
                amount = amount,
                adminFee = adminFee,
                tenorMonths = safeTenor,
                monthlyDeduction = monthlyDeduction,
                bankAccount = emp.bankAccount.ifBlank { "Bank BCA · **** 4821" },
                reason = reason.trim(),
                status = "Menunggu",
                createdAt = Timestamp.now()
            )
            repository.submitKasbon(payload)
                .onSuccess { docId ->
                    val saved = payload.copy(id = docId)
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            kasbonRequests = listOf(saved) + it.kasbonRequests
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message ?: "Gagal mengajukan kasbon.")
                    }
                }
        }
    }

    // ==================== KEAMANAN PAYROLL ====================

    fun unlockPayroll() {
        _uiState.update { it.copy(isPayrollUnlocked = true) }
    }

    fun lockPayroll() {
        _uiState.update { it.copy(isPayrollUnlocked = false) }
    }
}
