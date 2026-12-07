package com.renzien.clockbase.ui.screens.ess

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.data.model.TaskItem
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTextField
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.AnimatedCyanProgressBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.motion.bounceClick
import com.renzien.clockbase.ui.theme.ClockBaseColors

/**
 * 17 · Daftar Tugas Harian (Checklist Interaktif + Simpan ke Firestore)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TasksScreen(
    essState: EssUiState,
    onLoadTasks: () -> Unit,
    onToggleTask: (TaskItem) -> Unit,
    onAddTask: (title: String, category: String, priority: String, dueDate: String) -> Unit
) {
    LaunchedEffect(Unit) {
        onLoadTasks()
    }

    var filter by remember { mutableStateOf("Semua") }
    var showAddSheet by remember { mutableStateOf(false) }

    val doneCount = essState.tasks.count { it.isDone }
    val totalCount = essState.tasks.size.coerceAtLeast(1)
    val filteredTasks = remember(essState.tasks, filter) {
        when (filter) {
            "Aktif" -> essState.tasks.filter { !it.isDone }
            "Selesai" -> essState.tasks.filter { it.isDone }
            else -> essState.tasks
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .statusBarsPadding()
    ) {
        ClockBaseTopBar(
            title = "Daftar Tugas",
            trailingAction = {
                IconButton(onClick = { showAddSheet = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Tambah Tugas", tint = ClockBaseColors.DeepCyan)
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ClockBaseColors.PureWhite)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Semua", "Aktif", "Selesai").forEach { opt ->
                val selected = filter == opt
                val bg by animateColorAsState(
                    if (selected) ClockBaseColors.DeepCyan else ClockBaseColors.IceCyan,
                    tween(200),
                    label = "t_bg"
                )
                val fg by animateColorAsState(
                    if (selected) Color.White else ClockBaseColors.TextSecondary,
                    tween(200),
                    label = "t_fg"
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(bg)
                        .clickable { filter = opt }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(opt, style = MaterialTheme.typography.labelMedium.copy(color = fg, fontWeight = FontWeight.Bold))
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ClockBaseCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Progres Penyelesaian Tugas", style = MaterialTheme.typography.titleMedium)
                        ClockBaseStatusBadge(
                            text = "$doneCount / ${essState.tasks.size} Selesai",
                            backgroundColor = ClockBaseColors.SoftCyan,
                            contentColor = ClockBaseColors.DeepCyan,
                            icon = Icons.Rounded.Checklist
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    AnimatedCyanProgressBar(
                        targetProgress = doneCount.toFloat() / totalCount.toFloat(),
                        height = 8.dp
                    )
                    Spacer(Modifier.height(12.dp))
                    ClockBasePrimaryButton(
                        text = "Tambah Tugas Baru",
                        leadingIcon = Icons.Rounded.Add,
                        onClick = { showAddSheet = true }
                    )
                }
            }

            itemsIndexed(
                items = filteredTasks,
                key = { idx, item -> item.id.ifBlank { "task_$idx" } }
            ) { index, task ->
                StaggeredEntrance(index = index, delayPerItemMs = 40) {
                    TaskRowCard(task = task, onToggle = { onToggleTask(task) })
                }
            }
        }
    }

    if (showAddSheet) {
        var newTitle by remember { mutableStateOf("") }
        var newCategory by remember { mutableStateOf("UI/UX") }
        var newPriority by remember { mutableStateOf("Sedang") }
        var newDue by remember { mutableStateOf("Hari Ini") }

        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ClockBaseColors.PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Buat Tugas Baru", style = MaterialTheme.typography.headlineSmall)
                ClockBaseTextField(
                    label = "Judul Tugas",
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    placeholder = "Contoh: Review komponen form HR Admin"
                )
                ClockBaseTextField(
                    label = "Tenggat Waktu",
                    value = newDue,
                    onValueChange = { newDue = it },
                    placeholder = "Hari Ini / Besok / 20 Des"
                )
                Text("Prioritas", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tinggi", "Sedang", "Rendah").forEach { prio ->
                        val active = newPriority == prio
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) ClockBaseColors.DeepCyan else ClockBaseColors.SoftCyanSurface)
                                .clickable { newPriority = prio }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                prio,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (active) Color.White else ClockBaseColors.DeepCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                ClockBasePrimaryButton(
                    text = "Simpan Tugas",
                    enabled = newTitle.isNotBlank(),
                    onClick = {
                        onAddTask(newTitle, newCategory, newPriority, newDue)
                        showAddSheet = false
                    }
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TaskRowCard(task: TaskItem, onToggle: () -> Unit) {
    val (prioBg, prioFg) = when (task.priority) {
        "Tinggi" -> ClockBaseColors.ErrorBg to ClockBaseColors.ErrorText
        "Rendah" -> ClockBaseColors.SuccessBg to ClockBaseColors.SuccessText
        else -> ClockBaseColors.WarningBg to ClockBaseColors.WarningText
    }

    ClockBaseCard(
        modifier = Modifier.bounceClick(scaleDown = 0.98f, onClick = onToggle),
        padding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (task.isDone) ClockBaseColors.DeepCyan else ClockBaseColors.IceCyan)
                    .border(
                        1.5.dp,
                        if (task.isDone) ClockBaseColors.DeepCyan else ClockBaseColors.CyanBorderFocus,
                        RoundedCornerShape(9.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (task.isDone) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (task.isDone) ClockBaseColors.TextMuted else ClockBaseColors.TextPrimary,
                        textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                    )
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClockBaseStatusBadge(text = task.priority, backgroundColor = prioBg, contentColor = prioFg)
                    ClockBaseStatusBadge(
                        text = task.dueDate,
                        backgroundColor = ClockBaseColors.SoftCyanSurface,
                        contentColor = ClockBaseColors.DeepCyan,
                        icon = Icons.Rounded.Schedule
                    )
                }
            }
        }
    }
}

/**
 * 18 · Pelatihan & LMS (Kursus Karyawan + Progres Modul Interaktif)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingScreen(
    essState: EssUiState,
    onAdvanceCourse: (String) -> Unit
) {
    var categoryFilter by remember { mutableStateOf("Semua") }
    var activeCourseId by remember { mutableStateOf<String?>(null) }

    val filteredCourses = remember(essState.courses, categoryFilter) {
        if (categoryFilter == "Semua") essState.courses else essState.courses.filter { it.category == categoryFilter }
    }
    val completedCount = essState.courses.count { it.progressPercent >= 100 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .statusBarsPadding()
    ) {
        ClockBaseTopBar(title = "Pelatihan & LMS")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ClockBaseColors.PureWhite)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Semua", "Wajib", "Teknis", "Kepemimpinan").forEach { cat ->
                val selected = categoryFilter == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) ClockBaseColors.DeepCyan else ClockBaseColors.IceCyan)
                        .clickable { categoryFilter = cat }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = cat,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (selected) Color.White else ClockBaseColors.TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(ClockBaseColors.BrandGradient)
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ClockBaseStatusBadge(
                                text = "Renzien Academy",
                                backgroundColor = Color.White.copy(alpha = 0.22f),
                                contentColor = Color.White,
                                icon = Icons.Rounded.School
                            )
                            Text(
                                text = "$completedCount dari ${essState.courses.size} Kursus Selesai",
                                style = MaterialTheme.typography.headlineSmall.copy(color = Color.White)
                            )
                            Text(
                                text = "Kumpulkan sertifikat untuk menambah poin kompetensi tahunan Anda.",
                                style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.SoftCyan)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            }

            itemsIndexed(
                items = filteredCourses,
                key = { _, item -> item.id }
            ) { index, course ->
                StaggeredEntrance(index = index, delayPerItemMs = 45) {
                    CourseRowCard(
                        course = course,
                        onClick = { activeCourseId = course.id }
                    )
                }
            }
        }
    }

    val selectedCourse = essState.courses.firstOrNull { it.id == activeCourseId }
    if (selectedCourse != null) {
        val isComplete = selectedCourse.progressPercent >= 100
        ModalBottomSheet(
            onDismissRequest = { activeCourseId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ClockBaseColors.PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ClockBaseStatusBadge(
                    text = if (isComplete) "Selesai · Sertifikat Terbuka" else "${selectedCourse.category} · ${selectedCourse.durationLabel}",
                    backgroundColor = if (isComplete) ClockBaseColors.SuccessBg else ClockBaseColors.SoftCyan,
                    contentColor = if (isComplete) ClockBaseColors.SuccessText else ClockBaseColors.DeepCyan,
                    icon = if (isComplete) Icons.Rounded.CheckCircle else Icons.Rounded.AutoStories
                )
                Text(selectedCourse.title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Progres materi: ${selectedCourse.modulesDone} dari ${selectedCourse.totalModules} modul selesai (${selectedCourse.progressPercent}%).",
                    style = MaterialTheme.typography.bodyMedium
                )
                AnimatedCyanProgressBar(
                    targetProgress = selectedCourse.progressPercent / 100f,
                    height = 9.dp,
                    fillColor = if (isComplete) ClockBaseColors.SuccessMain else ClockBaseColors.PrimaryCyan
                )
                Spacer(Modifier.height(4.dp))
                if (isComplete) {
                    ClockBasePrimaryButton(
                        text = "Sertifikat Tersedia · Tutup",
                        leadingIcon = Icons.Rounded.WorkspacePremium,
                        containerColor = ClockBaseColors.SuccessText,
                        onClick = { activeCourseId = null }
                    )
                } else {
                    ClockBasePrimaryButton(
                        text = "Selesaikan Modul Berikutnya",
                        leadingIcon = Icons.Rounded.PlayArrow,
                        onClick = { onAdvanceCourse(selectedCourse.id) }
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CourseRowCard(
    course: TrainingCourse,
    onClick: () -> Unit
) {
    val isDone = course.progressPercent >= 100
    ClockBaseCard(
        modifier = Modifier.bounceClick(scaleDown = 0.98f, onClick = onClick),
        padding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClockBaseStatusBadge(
                text = if (course.isMandatory) "Wajib · ${course.durationLabel}" else "${course.category} · ${course.durationLabel}",
                backgroundColor = if (course.isMandatory) ClockBaseColors.WarningBg else ClockBaseColors.SoftCyan,
                contentColor = if (course.isMandatory) ClockBaseColors.WarningText else ClockBaseColors.DeepCyan
            )
            ClockBaseStatusBadge(
                text = if (isDone) "Selesai 100%" else "${course.progressPercent}%",
                backgroundColor = if (isDone) ClockBaseColors.SuccessBg else ClockBaseColors.SoftCyanSurface,
                contentColor = if (isDone) ClockBaseColors.SuccessText else ClockBaseColors.DeepCyan,
                icon = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(course.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${course.modulesDone}/${course.totalModules} modul diselesaikan",
            style = MaterialTheme.typography.labelSmall
        )
        Spacer(Modifier.height(10.dp))
        AnimatedCyanProgressBar(
            targetProgress = course.progressPercent / 100f,
            height = 7.dp,
            fillColor = if (isDone) ClockBaseColors.SuccessMain else ClockBaseColors.PrimaryCyan
        )
    }
}
