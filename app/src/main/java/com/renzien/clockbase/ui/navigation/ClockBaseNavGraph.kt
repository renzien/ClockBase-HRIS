package com.renzien.clockbase.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.renzien.clockbase.ui.motion.ClockBaseMotion
import com.renzien.clockbase.ui.screens.attendance.AttendanceCameraScreen
import com.renzien.clockbase.ui.screens.attendance.AttendanceConfirmScreen
import com.renzien.clockbase.ui.screens.attendance.AttendanceHistoryScreen
import com.renzien.clockbase.ui.screens.attendance.AttendanceSuccessScreen
import com.renzien.clockbase.ui.screens.attendance.AttendanceViewModel
import com.renzien.clockbase.ui.screens.auth.AuthViewModel
import com.renzien.clockbase.ui.screens.auth.ForgotPasswordScreen
import com.renzien.clockbase.ui.screens.auth.LoginScreen
import com.renzien.clockbase.ui.screens.auth.OnboardingScreen
import com.renzien.clockbase.ui.screens.auth.OtpVerificationScreen
import com.renzien.clockbase.ui.screens.auth.SignUpScreen
import com.renzien.clockbase.ui.screens.auth.SplashScreen
import com.renzien.clockbase.ui.screens.ess.AnnouncementDetailScreen
import com.renzien.clockbase.ui.screens.ess.AnnouncementsScreen
import com.renzien.clockbase.ui.screens.ess.BpjsDocumentsScreen
import com.renzien.clockbase.ui.screens.ess.DirectoryScreen
import com.renzien.clockbase.ui.screens.ess.EssViewModel
import com.renzien.clockbase.ui.screens.ess.PersonalDataTaxScreen
import com.renzien.clockbase.ui.screens.ess.SpacesScreen
import com.renzien.clockbase.ui.screens.ess.TalentScreen
import com.renzien.clockbase.ui.screens.finance.FinanceViewModel
import com.renzien.clockbase.ui.screens.finance.KasbonScreen
import com.renzien.clockbase.ui.screens.finance.LeaveFormScreen
import com.renzien.clockbase.ui.screens.finance.LeaveScreen
import com.renzien.clockbase.ui.screens.finance.OvertimeFormScreen
import com.renzien.clockbase.ui.screens.finance.OvertimeScreen
import com.renzien.clockbase.ui.screens.finance.PayrollPinGateScreen
import com.renzien.clockbase.ui.screens.finance.PayslipScreen
import com.renzien.clockbase.ui.screens.finance.ReimburseFormScreen
import com.renzien.clockbase.ui.screens.finance.ReimburseScreen
import com.renzien.clockbase.ui.screens.home.HomeViewModel
import com.renzien.clockbase.ui.screens.home.MainShellScreen
import com.renzien.clockbase.ui.screens.home.ModuleStagePreviewScreen
import com.renzien.clockbase.ui.screens.home.NotificationScreen

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val SIGN_UP = "signup"
    const val FORGOT_PASSWORD = "forgot_password"
    const val OTP = "otp"
    const val DASHBOARD = "dashboard"
    const val NOTIFICATIONS = "notifications"
    const val ATTENDANCE_CAMERA = "attendance_camera"
    const val ATTENDANCE_CONFIRM = "attendance_confirm"
    const val ATTENDANCE_SUCCESS = "attendance_success"
    const val ATTENDANCE_HISTORY = "attendance_history"
    const val LEAVE = "leave"
    const val LEAVE_FORM = "leave_form"
    const val OVERTIME = "overtime"
    const val OVERTIME_FORM = "overtime_form"
    const val REIMBURSE = "reimburse"
    const val REIMBURSE_FORM = "reimburse_form"
    const val PAYSLIP_PIN = "payslip_pin"
    const val PAYSLIP = "payslip"
    const val KASBON = "kasbon"
    const val SPACES = "spaces"
    const val TALENT = "talent"
    const val ANNOUNCEMENTS = "announcements"
    const val ANNOUNCEMENT_DETAIL = "announcement_detail/{announcementId}"
    const val DIRECTORY = "directory"
    const val ESS_PERSONAL = "ess_personal"
    const val ESS_BPJS = "ess_bpjs"
    const val MODULE_PREVIEW = "module_preview/{moduleKey}"

    fun announcementDetail(id: String) = "announcement_detail/$id"
    fun modulePreview(key: String) = "module_preview/$key"
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ClockBaseNavGraph(
    authViewModel: AuthViewModel = viewModel(),
    homeViewModel: HomeViewModel = viewModel(),
    attendanceViewModel: AttendanceViewModel = viewModel(),
    financeViewModel: FinanceViewModel = viewModel(),
    essViewModel: EssViewModel = viewModel()
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()
    val homeState by homeViewModel.uiState.collectAsState()
    val attendanceState by attendanceViewModel.uiState.collectAsState()
    val financeState by financeViewModel.uiState.collectAsState()
    val essState by essViewModel.uiState.collectAsState()

    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            enterTransition = { ClockBaseMotion.sharedAxisZEnter() },
            exitTransition = { ClockBaseMotion.sharedAxisZExit() },
            popEnterTransition = { ClockBaseMotion.sharedAxisZPopEnter() },
            popExitTransition = { ClockBaseMotion.sharedAxisZPopExit() }
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    animatedVisibilityScope = this,
                    isLoggedIn = authViewModel.isUserLoggedIn(),
                    onNavigateToOnboarding = {
                        navController.navigate(Routes.ONBOARDING) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    },
                    onNavigateToDashboard = {
                        authViewModel.loadExistingSession()
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    onFinish = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    },
                    onGoToLogin = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    animatedVisibilityScope = this,
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onGoToSignUp = { navController.navigate(Routes.SIGN_UP) },
                    onGoToForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) }
                )
            }

            composable(Routes.SIGN_UP) {
                SignUpScreen(
                    viewModel = authViewModel,
                    onBack = { navController.popBackStack() },
                    onSignUpSuccess = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(
                    viewModel = authViewModel,
                    onBack = { navController.popBackStack() },
                    onProceedToOtp = { navController.navigate(Routes.OTP) }
                )
            }

            composable(Routes.OTP) {
                OtpVerificationScreen(
                    email = authState.pendingResetEmail,
                    onBack = { navController.popBackStack() },
                    onVerified = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.DASHBOARD) {
                MainShellScreen(
                    homeViewModel = homeViewModel,
                    essViewModel = essViewModel,
                    financeState = financeState,
                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                    onOpenModule = { key ->
                        when (key) {
                            "camera" -> {
                                attendanceViewModel.prepareAttendanceSession(
                                    employee = homeState.employee,
                                    companyConfig = homeState.companyConfig,
                                    todayAttendance = homeState.todayAttendance
                                )
                                navController.navigate(Routes.ATTENDANCE_CAMERA)
                            }
                            "absensi" -> navController.navigate(Routes.ATTENDANCE_HISTORY)
                            "cuti" -> {
                                financeViewModel.bindEmployee(homeState.employee)
                                navController.navigate(Routes.LEAVE)
                            }
                            "lembur" -> {
                                financeViewModel.bindEmployee(homeState.employee)
                                navController.navigate(Routes.OVERTIME)
                            }
                            "reimburse" -> {
                                financeViewModel.bindEmployee(homeState.employee)
                                navController.navigate(Routes.REIMBURSE)
                            }
                            "slip_gaji" -> {
                                financeViewModel.bindEmployee(homeState.employee)
                                navController.navigate(Routes.PAYSLIP_PIN)
                            }
                            "kasbon" -> {
                                financeViewModel.bindEmployee(homeState.employee)
                                navController.navigate(Routes.KASBON)
                            }
                            "spaces" -> {
                                essViewModel.bindEmployee(homeState.employee)
                                essViewModel.clearMessages()
                                navController.navigate(Routes.SPACES)
                            }
                            "talent" -> {
                                essViewModel.bindEmployee(homeState.employee)
                                navController.navigate(Routes.TALENT)
                            }
                            "pengumuman" -> navController.navigate(Routes.ANNOUNCEMENTS)
                            "direktori" -> {
                                essViewModel.bindEmployee(homeState.employee)
                                navController.navigate(Routes.DIRECTORY)
                            }
                            else -> navController.navigate(Routes.modulePreview(key))
                        }
                    },
                    onOpenPersonalEss = {
                        essViewModel.bindEmployee(homeState.employee)
                        essViewModel.clearMessages()
                        navController.navigate(Routes.ESS_PERSONAL)
                    },
                    onOpenBpjsDocs = {
                        essViewModel.bindEmployee(homeState.employee)
                        navController.navigate(Routes.ESS_BPJS)
                    },
                    onOpenDirectory = {
                        essViewModel.bindEmployee(homeState.employee)
                        navController.navigate(Routes.DIRECTORY)
                    },
                    onLogout = {
                        authViewModel.logout {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.DASHBOARD) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Routes.NOTIFICATIONS) {
                NotificationScreen(
                    uiState = homeState,
                    onBack = { navController.popBackStack() },
                    onMarkRead = homeViewModel::markNotificationRead,
                    onMarkAllRead = homeViewModel::markAllNotificationsRead
                )
            }

            composable(Routes.ATTENDANCE_CAMERA) {
                AttendanceCameraScreen(
                    isClockOutMode = attendanceState.isClockOutMode,
                    onBack = { navController.popBackStack() },
                    onPhotoCaptured = { file ->
                        attendanceViewModel.onPhotoCaptured(file)
                        navController.navigate(Routes.ATTENDANCE_CONFIRM)
                    }
                )
            }

            composable(Routes.ATTENDANCE_CONFIRM) {
                AttendanceConfirmScreen(
                    viewModel = attendanceViewModel,
                    onBackToCamera = { navController.popBackStack() },
                    onSuccess = {
                        navController.navigate(Routes.ATTENDANCE_SUCCESS) {
                            popUpTo(Routes.ATTENDANCE_CAMERA) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.ATTENDANCE_SUCCESS) {
                AttendanceSuccessScreen(
                    viewModel = attendanceViewModel,
                    onReturnDashboard = {
                        homeViewModel.loadDashboardData()
                        navController.popBackStack(Routes.DASHBOARD, inclusive = false)
                    },
                    onOpenHistory = {
                        homeViewModel.loadDashboardData()
                        navController.navigate(Routes.ATTENDANCE_HISTORY) {
                            popUpTo(Routes.DASHBOARD) { inclusive = false }
                        }
                    }
                )
            }

            composable(Routes.ATTENDANCE_HISTORY) {
                AttendanceHistoryScreen(
                    viewModel = attendanceViewModel,
                    onBack = { navController.popBackStack() },
                    onGoToCamera = {
                        attendanceViewModel.prepareAttendanceSession(
                            employee = homeState.employee,
                            companyConfig = homeState.companyConfig,
                            todayAttendance = homeState.todayAttendance
                        )
                        navController.navigate(Routes.ATTENDANCE_CAMERA)
                    }
                )
            }

            composable(Routes.LEAVE) {
                LeaveScreen(
                    viewModel = financeViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenForm = { navController.navigate(Routes.LEAVE_FORM) }
                )
            }

            composable(Routes.LEAVE_FORM) {
                LeaveFormScreen(
                    viewModel = financeViewModel,
                    onBack = { navController.popBackStack() },
                    onSubmitted = { navController.popBackStack() }
                )
            }

            composable(Routes.OVERTIME) {
                OvertimeScreen(
                    viewModel = financeViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenForm = { navController.navigate(Routes.OVERTIME_FORM) }
                )
            }

            composable(Routes.OVERTIME_FORM) {
                OvertimeFormScreen(
                    viewModel = financeViewModel,
                    onBack = { navController.popBackStack() },
                    onSubmitted = { navController.popBackStack() }
                )
            }

            composable(Routes.REIMBURSE) {
                ReimburseScreen(
                    viewModel = financeViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenForm = { navController.navigate(Routes.REIMBURSE_FORM) }
                )
            }

            composable(Routes.REIMBURSE_FORM) {
                ReimburseFormScreen(
                    viewModel = financeViewModel,
                    onBack = { navController.popBackStack() },
                    onSubmitted = { navController.popBackStack() }
                )
            }

            composable(Routes.PAYSLIP_PIN) {
                PayrollPinGateScreen(
                    viewModel = financeViewModel,
                    onBack = { navController.popBackStack() },
                    onUnlocked = {
                        navController.navigate(Routes.PAYSLIP) {
                            popUpTo(Routes.PAYSLIP_PIN) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.PAYSLIP) {
                PayslipScreen(
                    viewModel = financeViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.KASBON) {
                KasbonScreen(
                    viewModel = financeViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SPACES) {
                SpacesScreen(
                    essState = essState,
                    onLoadBookings = essViewModel::loadSpaceBookings,
                    onBookSpace = essViewModel::bookSpace,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.TALENT) {
                TalentScreen(
                    essState = essState,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ANNOUNCEMENTS) {
                AnnouncementsScreen(
                    announcements = homeState.announcements,
                    readIds = essState.acknowledgedAnnouncementIds,
                    onBack = { navController.popBackStack() },
                    onOpenDetail = { id -> navController.navigate(Routes.announcementDetail(id)) }
                )
            }

            composable(
                route = Routes.ANNOUNCEMENT_DETAIL,
                arguments = listOf(navArgument("announcementId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("announcementId").orEmpty()
                val item = homeState.announcements.firstOrNull { it.id == id }
                AnnouncementDetailScreen(
                    announcement = item,
                    isRead = id in essState.acknowledgedAnnouncementIds,
                    onToggleRead = essViewModel::toggleAnnouncementRead,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.DIRECTORY) {
                DirectoryScreen(
                    essState = essState,
                    onLoadDirectory = essViewModel::loadDirectory,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ESS_PERSONAL) {
                PersonalDataTaxScreen(
                    essState = essState,
                    onClearMessages = essViewModel::clearMessages,
                    onSaveEss = { nik, npwp, ptkp, bank ->
                        essViewModel.savePersonalEss(nik, npwp, ptkp, bank) {
                            homeViewModel.loadDashboardData()
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ESS_BPJS) {
                BpjsDocumentsScreen(
                    employee = essState.employee,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.MODULE_PREVIEW,
                arguments = listOf(navArgument("moduleKey") { type = NavType.StringType })
            ) { entry ->
                val key = entry.arguments?.getString("moduleKey").orEmpty()
                ModuleStagePreviewScreen(
                    moduleKey = key,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}