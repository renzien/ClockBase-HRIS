package com.renzien.clockbase.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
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
import kotlinx.coroutines.tasks.await

class FirestoreService(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun saveEmployeeProfile(employee: Employee): Result<Unit> = runCatching {
        db.collection("employees")
            .document(employee.uid)
            .set(employee)
            .await()
    }

    suspend fun getEmployeeProfile(uid: String): Result<Employee?> = runCatching {
        val snapshot = db.collection("employees").document(uid).get().await()
        snapshot.toObject(Employee::class.java)
    }

    suspend fun getCompanyConfig(companyCode: String): Result<CompanyConfig> = runCatching {
        val snap = db.collection("companies").document(companyCode).get().await()
        snap.toObject(CompanyConfig::class.java) ?: CompanyConfig(code = companyCode)
    }

    suspend fun recordAttendance(record: AttendanceRecord): Result<String> = runCatching {
        val docRef = if (record.id.isNotBlank()) {
            db.collection("attendances").document(record.id)
        } else {
            db.collection("attendances").document("${record.employeeUid}_${record.dateKey}")
        }
        val payload = record.copy(id = docRef.id)
        docRef.set(payload).await()
        docRef.id
    }

    suspend fun getTodayAttendance(uid: String, dateKey: String): Result<AttendanceRecord?> = runCatching {
        val snap = db.collection("attendances")
            .document("${uid}_${dateKey}")
            .get()
            .await()
        snap.toObject(AttendanceRecord::class.java)
    }

    suspend fun getAttendanceHistory(uid: String): Result<List<AttendanceRecord>> = runCatching {
        db.collection("attendances")
            .whereEqualTo("employeeUid", uid)
            .limit(50)
            .get()
            .await()
            .toObjects(AttendanceRecord::class.java)
            .sortedByDescending { it.createdAt.seconds }
    }

    suspend fun submitLeaveRequest(request: LeaveRequest): Result<String> = runCatching {
        val doc = db.collection("leave_requests").document()
        doc.set(request.copy(id = doc.id)).await()
        doc.id
    }

    suspend fun getLeaveRequests(uid: String): Result<List<LeaveRequest>> = runCatching {
        db.collection("leave_requests")
            .whereEqualTo("employeeUid", uid)
            .limit(50)
            .get()
            .await()
            .toObjects(LeaveRequest::class.java)
            .sortedByDescending { it.createdAt.seconds }
    }

    suspend fun submitOvertimeRequest(request: OvertimeRequest): Result<String> = runCatching {
        val doc = db.collection("overtimes").document()
        doc.set(request.copy(id = doc.id)).await()
        doc.id
    }

    suspend fun getOvertimeRequests(uid: String): Result<List<OvertimeRequest>> = runCatching {
        db.collection("overtimes")
            .whereEqualTo("employeeUid", uid)
            .limit(50)
            .get()
            .await()
            .toObjects(OvertimeRequest::class.java)
            .sortedByDescending { it.createdAt.seconds }
    }

    suspend fun submitReimburseClaim(claim: ReimburseClaim): Result<String> = runCatching {
        val doc = db.collection("reimbursements").document()
        doc.set(claim.copy(id = doc.id)).await()
        doc.id
    }

    suspend fun getReimburseClaims(uid: String): Result<List<ReimburseClaim>> = runCatching {
        db.collection("reimbursements")
            .whereEqualTo("employeeUid", uid)
            .limit(50)
            .get()
            .await()
            .toObjects(ReimburseClaim::class.java)
            .sortedByDescending { it.createdAt.seconds }
    }

    suspend fun submitKasbonRequest(request: KasbonRequest): Result<String> = runCatching {
        val doc = db.collection("loans_kasbon").document()
        doc.set(request.copy(id = doc.id)).await()
        doc.id
    }

    suspend fun getKasbonRequests(uid: String): Result<List<KasbonRequest>> = runCatching {
        db.collection("loans_kasbon")
            .whereEqualTo("employeeUid", uid)
            .limit(50)
            .get()
            .await()
            .toObjects(KasbonRequest::class.java)
            .sortedByDescending { it.createdAt.seconds }
    }

    suspend fun getAnnouncements(): Result<List<AnnouncementItem>> = runCatching {
        db.collection("announcements")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
            .get()
            .await()
            .toObjects(AnnouncementItem::class.java)
    }

    suspend fun saveTask(task: TaskItem): Result<String> = runCatching {
        val doc = if (task.id.isNotBlank()) {
            db.collection("tasks").document(task.id)
        } else {
            db.collection("tasks").document()
        }
        doc.set(task.copy(id = doc.id)).await()
        doc.id
    }

    suspend fun getTasks(uid: String): Result<List<TaskItem>> = runCatching {
        db.collection("tasks")
            .whereEqualTo("employeeUid", uid)
            .limit(50)
            .get()
            .await()
            .toObjects(TaskItem::class.java)
            .sortedByDescending { it.createdAt.seconds }
    }

    suspend fun submitSpaceBooking(booking: SpaceBooking): Result<String> = runCatching {
        val doc = db.collection("spaces_bookings").document()
        doc.set(booking.copy(id = doc.id)).await()
        doc.id
    }

    suspend fun getSpaceBookings(uid: String): Result<List<SpaceBooking>> = runCatching {
        db.collection("spaces_bookings")
            .whereEqualTo("employeeUid", uid)
            .limit(50)
            .get()
            .await()
            .toObjects(SpaceBooking::class.java)
            .sortedByDescending { it.createdAt.seconds }
    }

    suspend fun getAllEmployees(): Result<List<Employee>> = runCatching {
        db.collection("employees")
            .limit(50)
            .get()
            .await()
            .toObjects(Employee::class.java)
    }
}