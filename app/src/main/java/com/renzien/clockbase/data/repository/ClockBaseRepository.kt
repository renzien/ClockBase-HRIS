package com.renzien.clockbase.data.repository

import com.renzien.clockbase.data.model.AnnouncementItem
import com.renzien.clockbase.data.model.AttendanceRecord
import com.renzien.clockbase.data.model.CompanyConfig
import com.renzien.clockbase.data.model.Employee
import com.renzien.clockbase.data.model.KasbonRequest
import com.renzien.clockbase.data.model.LeaveRequest
import com.renzien.clockbase.data.model.OvertimeRequest
import com.renzien.clockbase.data.model.ReimburseClaim
import com.renzien.clockbase.data.model.SpaceBooking
import com.renzien.clockbase.data.model.TaskItem
import com.renzien.clockbase.data.remote.CloudflareR2Service
import com.renzien.clockbase.data.remote.FirebaseAuthService
import com.renzien.clockbase.data.remote.FirestoreService
import java.io.File

class ClockBaseRepository(
    private val authService: FirebaseAuthService = FirebaseAuthService(),
    private val firestoreService: FirestoreService = FirestoreService(),
    private val r2Service: CloudflareR2Service = CloudflareR2Service()
) {
    fun isLoggedIn(): Boolean = authService.currentUser != null

    fun currentUid(): String? = authService.currentUser?.uid

    suspend fun loginEmployee(email: String, password: String): Result<Employee> {
        val authRes = authService.login(email, password)
        val user = authRes.getOrElse { return Result.failure(it) }
        val profile = firestoreService.getEmployeeProfile(user.uid).getOrNull()
            ?: Employee(
                uid = user.uid,
                email = user.email.orEmpty(),
                fullName = user.displayName ?: "Carlene Lim Haris"
            )
        return Result.success(profile)
    }

    suspend fun registerEmployee(
        fullName: String,
        email: String,
        companyCode: String,
        password: String
    ): Result<Employee> {
        val authRes = authService.signUp(email, password)
        val user = authRes.getOrElse { return Result.failure(it) }
        val newEmployee = Employee(
            uid = user.uid,
            employeeId = "EMP-${System.currentTimeMillis().toString().takeLast(6)}",
            fullName = fullName.trim(),
            email = email.trim(),
            companyCode = companyCode.trim().uppercase()
        )
        firestoreService.saveEmployeeProfile(newEmployee)
            .onFailure { return Result.failure(it) }
        return Result.success(newEmployee)
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> =
        authService.sendPasswordReset(email)

    fun logout() = authService.logout()

    suspend fun loadCurrentEmployee(): Result<Employee> {
        val uid = currentUid() ?: return Result.failure(IllegalStateException("Belum masuk"))
        val profile = firestoreService.getEmployeeProfile(uid).getOrNull()
            ?: Employee(uid = uid, email = authService.currentUser?.email.orEmpty())
        return Result.success(profile)
    }

    suspend fun loadCompanyConfig(code: String = "RNZ-2026"): Result<CompanyConfig> =
        firestoreService.getCompanyConfig(code)

    suspend fun getAnnouncements(): Result<List<AnnouncementItem>> =
        firestoreService.getAnnouncements()

    suspend fun clockInWithSelfie(
        record: AttendanceRecord,
        selfieFile: File?
    ): Result<AttendanceRecord> {
        val photoUrl = if (selfieFile != null && selfieFile.exists()) {
            val fileName = "${record.employeeUid}_${record.dateKey}_${System.currentTimeMillis()}.jpg"
            r2Service.uploadImage(selfieFile, "selfie", fileName).getOrDefault("")
        } else {
            ""
        }
        val finalRecord = record.copy(selfieUrl = photoUrl)
        firestoreService.recordAttendance(finalRecord)
            .onFailure { return Result.failure(it) }
        return Result.success(finalRecord)
    }

    suspend fun getTodayAttendance(dateKey: String): Result<AttendanceRecord?> {
        val uid = currentUid() ?: return Result.success(null)
        return firestoreService.getTodayAttendance(uid, dateKey)
    }

    suspend fun getAttendanceHistory(): Result<List<AttendanceRecord>> {
        val uid = currentUid() ?: return Result.success(emptyList())
        return firestoreService.getAttendanceHistory(uid)
    }

    suspend fun submitLeave(request: LeaveRequest) = firestoreService.submitLeaveRequest(request)

    suspend fun getLeaveRequests(): Result<List<LeaveRequest>> {
        val uid = currentUid() ?: return Result.success(emptyList())
        return firestoreService.getLeaveRequests(uid)
    }

    suspend fun submitOvertime(request: OvertimeRequest) = firestoreService.submitOvertimeRequest(request)

    suspend fun getOvertimeRequests(): Result<List<OvertimeRequest>> {
        val uid = currentUid() ?: return Result.success(emptyList())
        return firestoreService.getOvertimeRequests(uid)
    }

    suspend fun submitReimburse(claim: ReimburseClaim, receiptFile: File?): Result<String> {
        val url = if (receiptFile != null && receiptFile.exists()) {
            val fileName = "${claim.employeeUid}_${System.currentTimeMillis()}.jpg"
            r2Service.uploadImage(receiptFile, "reimburse", fileName).getOrDefault("")
        } else ""
        return firestoreService.submitReimburseClaim(claim.copy(receiptUrl = url))
    }

    suspend fun getReimburseClaims(): Result<List<ReimburseClaim>> {
        val uid = currentUid() ?: return Result.success(emptyList())
        return firestoreService.getReimburseClaims(uid)
    }

    suspend fun submitKasbon(request: KasbonRequest) = firestoreService.submitKasbonRequest(request)

    suspend fun getKasbonRequests(): Result<List<KasbonRequest>> {
        val uid = currentUid() ?: return Result.success(emptyList())
        return firestoreService.getKasbonRequests(uid)
    }

    suspend fun saveEmployeeProfile(employee: Employee): Result<Unit> =
        firestoreService.saveEmployeeProfile(employee)

    suspend fun getAllEmployees(): Result<List<Employee>> =
        firestoreService.getAllEmployees()

    suspend fun saveTask(task: TaskItem): Result<String> =
        firestoreService.saveTask(task)

    suspend fun getTasks(): Result<List<TaskItem>> {
        val uid = currentUid() ?: return Result.success(emptyList())
        return firestoreService.getTasks(uid)
    }

    suspend fun submitSpaceBooking(booking: SpaceBooking): Result<String> =
        firestoreService.submitSpaceBooking(booking)

    suspend fun getSpaceBookings(): Result<List<SpaceBooking>> {
        val uid = currentUid() ?: return Result.success(emptyList())
        return firestoreService.getSpaceBookings(uid)
    }
}