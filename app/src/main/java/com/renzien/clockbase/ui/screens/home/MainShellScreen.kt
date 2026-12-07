package com.renzien.clockbase.ui.screens.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.renzien.clockbase.ui.components.ClockBaseBottomBar
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.components.MainTab
import com.renzien.clockbase.ui.motion.ClockBaseMotion
import com.renzien.clockbase.ui.screens.ess.ActivityApprovalScreen
import com.renzien.clockbase.ui.screens.ess.EssViewModel
import com.renzien.clockbase.ui.screens.ess.ProfileScreen
import com.renzien.clockbase.ui.screens.ess.TasksScreen
import com.renzien.clockbase.ui.screens.ess.TrainingScreen
import com.renzien.clockbase.ui.screens.finance.FinanceUiState
import com.renzien.clockbase.ui.theme.ClockBaseColors

/**
 * Container Utama 5 Tab Bawah ClockBase dengan Transisi Seamless antar Tab (Tahap 7 Full Live)
 */
@Composable
fun MainShellScreen(
    homeViewModel: HomeViewModel,
    essViewModel: EssViewModel,
    financeState: FinanceUiState,
    onOpenNotifications: () -> Unit,
    onOpenModule: (String) -> Unit,
    onOpenPersonalEss: () -> Unit,
    onOpenBpjsDocs: () -> Unit,
    onOpenDirectory: () -> Unit,
    onLogout: () -> Unit
) {
    val uiState by homeViewModel.uiState.collectAsState()
    val essState by essViewModel.uiState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.BERANDA) }

    LaunchedEffect(Unit) {
        homeViewModel.loadDashboardData()
    }

    LaunchedEffect(uiState.employee) {
        essViewModel.bindEmployee(uiState.employee)
    }

    Scaffold(
        containerColor = ClockBaseColors.IceCyan,
        bottomBar = {
            ClockBaseBottomBar(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
                activityBadgeCount = essState.pendingApprovalCount
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    (fadeIn(tween(240, easing = ClockBaseMotion.EmphasizedDecelerate)) +
                            scaleIn(initialScale = 0.985f, animationSpec = tween(240)))
                        .togetherWith(fadeOut(tween(160)))
                },
                label = "main_tab_transition"
            ) { tab ->
                when (tab) {
                    MainTab.BERANDA -> BerandaScreen(
                        uiState = uiState,
                        onSelectWorkspace = homeViewModel::selectWorkspace,
                        onOpenNotifications = onOpenNotifications,
                        onClockInClick = { onOpenModule("camera") },
                        onModuleClick = onOpenModule
                    )

                    MainTab.AKTIVITAS -> ActivityApprovalScreen(
                        essState = essState,
                        financeState = financeState,
                        onApprove = essViewModel::approveItem,
                        onReject = essViewModel::rejectItem
                    )

                    MainTab.TUGAS -> TasksScreen(
                        essState = essState,
                        onLoadTasks = essViewModel::loadTasks,
                        onToggleTask = essViewModel::toggleTask,
                        onAddTask = essViewModel::addTask
                    )

                    MainTab.PELATIHAN -> TrainingScreen(
                        essState = essState,
                        onAdvanceCourse = essViewModel::advanceCourseProgress
                    )

                    MainTab.PROFIL -> ProfileScreen(
                        employee = uiState.employee,
                        activeCompanyName = uiState.activeCompanyName,
                        onOpenPersonalData = onOpenPersonalEss,
                        onOpenBpjsDocs = onOpenBpjsDocs,
                        onOpenDirectory = onOpenDirectory,
                        onLogout = {
                            homeViewModel.clearSessionState()
                            onLogout()
                        }
                    )
                }
            }
        }
    }
}

/**
 * Layar Fallback Preview Modul (jika ada key modul tidak dikenal)
 */
@Composable
fun ModuleStagePreviewScreen(
    moduleKey: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Modul ClockBase", onBackClick = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(ClockBaseColors.SoftCyan),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = ClockBaseColors.DeepCyan,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            ClockBaseStatusBadge(
                text = "Modul: $moduleKey",
                backgroundColor = ClockBaseColors.SoftCyan,
                contentColor = ClockBaseColors.DeepCyan
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Layanan ClockBase",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            ClockBasePrimaryButton(
                text = "Kembali ke Beranda",
                onClick = onBack
            )
        }
    }
}
