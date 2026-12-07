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
import com.renzien.clockbase.ui.screens.auth.AuthViewModel
import com.renzien.clockbase.ui.screens.auth.ForgotPasswordScreen
import com.renzien.clockbase.ui.screens.auth.LoginScreen
import com.renzien.clockbase.ui.screens.auth.OnboardingScreen
import com.renzien.clockbase.ui.screens.auth.OtpVerificationScreen
import com.renzien.clockbase.ui.screens.auth.SignUpScreen
import com.renzien.clockbase.ui.screens.auth.SplashScreen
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
    const val MODULE_PREVIEW = "module_preview/{moduleKey}"

    fun modulePreview(key: String) = "module_preview/$key"
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ClockBaseNavGraph(
    authViewModel: AuthViewModel = viewModel(),
    homeViewModel: HomeViewModel = viewModel()
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()
    val homeState by homeViewModel.uiState.collectAsState()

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
                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                    onOpenModule = { key -> navController.navigate(Routes.modulePreview(key)) },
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