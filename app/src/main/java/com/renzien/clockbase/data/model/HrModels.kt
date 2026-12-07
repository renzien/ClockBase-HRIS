package com.renzien.clockbase.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

data class CompanyConfig(
    val code: String = "RNZ-2026",
    val name: String = "PT. Renzien Interactive",
    val officeAddress: String = "CoHive Menara Tekno, Jl. H. Fachrudin No.19, Kebon Sirih, Tanah Abang, Jakarta Pusat",
    val officeLat: Double = -6.1856,
    val officeLng: Double = 106.8172,
    val maxRadiusMeters: Double = 50.0,
    val shiftLabel: String = "Shift Reguler · 08:00 - 17:00"
)

data class Employee(
    val uid: String = "",
    val employeeId: String = "12306005",
    val fullName: String = "Carlene Lim Haris",
    val email: String = "carlene.lim@renzien.id",
    val jobTitle: String = "UI/UX Designer",
    val department: String = "Product & Design",
    val companyCode: String = "RNZ-2026",
    val companyName: String = "PT. Renzien Interactive",
    val role: String = "EMPLOYEE", // EMPLOYEE | MANAGER | HR_ADMIN
    val nikKtp: String = "3171 •••• •••• 0004",
    val npwp: String = "3171 0554 0598 0004",
    val ptkpStatus: String = "TK/0",
    val bankAccount: String = "Bank BCA · **** 4821",
    val bpjsKesehatan: String = "0002 1849 5510 2",
    val bpjsKetenagakerjaan: String = "2104 8819 302",
    val annualLeaveBalance: Int = 9,
    val annualLeaveQuota: Int = 12,
    val sickLeaveBalance: Int = 5,
    val kpiScore: Int = 92,
    val yearsOfService: String = "2 Thn",
    val payrollPinHash: String = "123456"
)

data class AttendanceRecord(
    val id: String = "",
    val employeeUid: String = "",
    val employeeName: String = "",
    val employeeId: String = "",
    val dateKey: String = "",         // Format: "2026-09-27"
    val clockInTime: String = "",     // Format: "07:58:55"
    val clockOutTime: String = "",    // Format: "17:05:12"
    val status: String = "Tepat Waktu", // Tepat Waktu | Telat | Mode WFA
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val selfieUrl: String = "",
    val createdAt: Timestamp = Timestamp.now()
)

data class LeaveRequest(
    val id: String = "",
    val employeeUid: String = "",
    val employeeName: String = "",
    val type: String = "Cuti Tahunan",
    val startDate: String = "",
    val endDate: String = "",
    val totalDays: Int = 1,
    val reason: String = "",
    val attachmentUrl: String = "",
    val status: String = "Menunggu", // Menunggu | Disetujui | Ditolak
    val rejectReason: String = "",
    val createdAt: Timestamp = Timestamp.now()
)

data class OvertimeRequest(
    val id: String = "",
    val employeeUid: String = "",
    val employeeName: String = "",
    val date: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val durationHours: Double = 0.0,
    val estimatedPay: Long = 0L,
    val description: String = "",
    val status: String = "Menunggu",
    val createdAt: Timestamp = Timestamp.now()
)

data class ReimburseClaim(
    val id: String = "",
    val employeeUid: String = "",
    val employeeName: String = "",
    val category: String = "Kesehatan",
    val merchantName: String = "",
    val amount: Long = 0L,
    val receiptDate: String = "",
    val notes: String = "",
    val receiptUrl: String = "",
    val status: String = "Diproses", // Diproses | Cair | Ditolak
    val createdAt: Timestamp = Timestamp.now()
)

data class AnnouncementItem(
    val id: String = "",
    val category: String = "HR Event",
    val title: String = "",
    val summary: String = "",
    val content: String = "",
    val eventDate: String = "",
    val eventLocation: String = "",
    val isPinned: Boolean = false,
    val createdAt: Timestamp = Timestamp.now()
)

data class NotificationItem(
    val id: String = "",
    val employeeUid: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "INFO", // SUCCESS | INFO | WARNING
    val timeLabel: String = "",
    val isUnread: Boolean = true
)

data class KasbonRequest(
    val id: String = "",
    val employeeUid: String = "",
    val employeeName: String = "",
    val amount: Long = 0L,
    val adminFee: Long = 15_000L,
    val tenorMonths: Int = 1,
    val monthlyDeduction: Long = 0L,
    val bankAccount: String = "",
    val reason: String = "",
    val status: String = "Menunggu", // Menunggu | Disetujui | Cair | Ditolak
    val createdAt: Timestamp = Timestamp.now()
)

data class TaskItem(
    val id: String = "",
    val employeeUid: String = "",
    val title: String = "",
    val category: String = "UI/UX",
    val priority: String = "Sedang", // Tinggi | Sedang | Rendah
    val dueDate: String = "Hari Ini",
    @get:PropertyName("isDone")
    val isDone: Boolean = false,
    val createdAt: Timestamp = Timestamp.now()
)

data class SpaceBooking(
    val id: String = "",
    val employeeUid: String = "",
    val employeeName: String = "",
    val spaceName: String = "",
    val date: String = "",
    val timeSlot: String = "",
    val purpose: String = "",
    val status: String = "Terkonfirmasi",
    val createdAt: Timestamp = Timestamp.now()
)