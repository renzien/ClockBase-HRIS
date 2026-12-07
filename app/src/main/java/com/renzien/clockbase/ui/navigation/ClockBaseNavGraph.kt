package com.renzien.clockbase.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBaseSecondaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.motion.AnimatedCheckmarkCircle
import com.renzien.clockbase.ui.motion.ClockBaseMotion
import com.renzien.clockbase.ui.screens.auth.AuthViewModel
import com.renzien.clockbase.ui.screens.auth.ForgotPasswordScreen
import com.renzien.clockbase.ui.screens.auth.LoginScreen
import com.renzien.clockbase.ui.screens.auth.OnboardingScreen
import com.renzien.clockbase.ui.screens.auth.OtpVerificationScreen
import com.renzien.clockbase.ui.screens.auth.SignUpScreen
import com.renzien.clockbase.ui.screens.auth.SplashScreen
import com.renzien.clockbase.ui.theme.ClockBaseColors

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val SIGN_UP = "signup"
    const val FORGOT_PASSWORD = "forgot_password"
    const val OTP = "otp"
    const val DASHBOARD = "dashboard"
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ClockBaseNavGraph(
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()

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

            // Placeholder Dashboard sementara untuk uji Login & Logout Firebase di Tahap 3
            // (Akan diganti penuh dengan BerandaScreen di Tahap 4!)
            composable(Routes.DASHBOARD) {
                LaunchedEffect(Unit) { authViewModel.loadExistingSession() }
                val emp = authState.currentEmployee
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ClockBaseColors.IceCyan)
                        .safeDrawingPadding()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AnimatedCheckmarkCircle(size = 92.dp)
                    Spacer(Modifier.height(16.dp))
                    Text("Login Firebase Berhasil!", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(12.dp))
                    ClockBaseCard {
                        ClockBaseStatusBadge(
                            text = "Sesi Aktif · Firebase Auth",
                            backgroundColor = ClockBaseColors.SuccessBg,
                            contentColor = ClockBaseColors.SuccessText,
                            icon = Icons.Rounded.CheckCircle
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(emp?.fullName ?: "Carlene Lim Haris", style = MaterialTheme.typography.titleMedium)
                        Text(emp?.email ?: "carlene.lim@renzien.id", style = MaterialTheme.typography.bodyMedium)
                        Text("Perusahaan: ${emp?.companyName ?: "PT. Renzien Interactive"}", style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(Modifier.height(20.dp))
                    ClockBaseSecondaryButton(
                        text = "Keluar (Uji Logout)",
                        leadingIcon = Icons.Rounded.Logout,
                        accentColor = ClockBaseColors.ErrorText,
                        onClick = {
                            authViewModel.logout {
                                navController.navigate(Routes.LOGIN) {
                                    popUpTo(Routes.DASHBOARD) { inclusive = true }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}