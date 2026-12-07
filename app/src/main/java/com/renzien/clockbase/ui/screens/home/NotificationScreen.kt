package com.renzien.clockbase.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.data.model.NotificationItem
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.motion.bounceClick
import com.renzien.clockbase.ui.theme.ClockBaseColors

/**
 * 23 · Pusat Notifikasi (Filter Semua / Belum Dibaca + Tandai Dibaca + Dual-Coding Status)
 */
@Composable
fun NotificationScreen(
    uiState: HomeUiState,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit
) {
    var showUnreadOnly by remember { mutableStateOf(false) }

    val filteredItems = remember(uiState.notifications, showUnreadOnly) {
        if (showUnreadOnly) {
            uiState.notifications.filter { it.isUnread }
        } else {
            uiState.notifications
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(
            title = "Pusat Notifikasi",
            onBackClick = onBack,
            trailingAction = {
                AnimatedVisibility(visible = uiState.unreadNotificationCount > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(ClockBaseColors.SoftCyan)
                            .clickable { onMarkAllRead() }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = null,
                            tint = ClockBaseColors.DeepCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Baca Semua",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ClockBaseColors.DeepCyan,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        )

        // Filter Chips (Semua vs Belum Dibaca)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ClockBaseColors.PureWhite)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterChipPill(
                label = "Semua (${uiState.notifications.size})",
                selected = !showUnreadOnly,
                onClick = { showUnreadOnly = false }
            )
            FilterChipPill(
                label = "Belum Dibaca (${uiState.unreadNotificationCount})",
                selected = showUnreadOnly,
                onClick = { showUnreadOnly = true }
            )
        }

        if (filteredItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(ClockBaseColors.SoftCyan),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsNone,
                        contentDescription = null,
                        tint = ClockBaseColors.DeepCyan,
                        modifier = Modifier.size(40.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Semua Notifikasi Sudah Dibaca",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Informasi persetujuan cuti, pengingat absensi, dan slip gaji terbaru akan tampil di sini.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(
                    items = filteredItems,
                    key = { _, item -> item.id }
                ) { index, item ->
                    StaggeredEntrance(index = index, delayPerItemMs = 45) {
                        NotificationCard(
                            item = item,
                            onClick = { onMarkRead(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) ClockBaseColors.DeepCyan else ClockBaseColors.IceCyan,
        animationSpec = tween(200),
        label = "chip_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else ClockBaseColors.TextSecondary,
        animationSpec = tween(200),
        label = "chip_fg"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = textColor,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun NotificationCard(
    item: NotificationItem,
    onClick: () -> Unit
) {
    val cardBg by animateColorAsState(
        targetValue = if (item.isUnread) ClockBaseColors.SoftCyanSurface else ClockBaseColors.PureWhite,
        animationSpec = tween(260),
        label = "notif_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (item.isUnread) ClockBaseColors.CyanBorderFocus else ClockBaseColors.CyanBorder,
        animationSpec = tween(260),
        label = "notif_border"
    )

    val (icon, badgeLabel, badgeBg, badgeFg) = when (item.type.uppercase()) {
        "SUCCESS" -> Quadruple(
            Icons.Rounded.CheckCircle,
            "Disetujui",
            ClockBaseColors.SuccessBg,
            ClockBaseColors.SuccessText
        )
        "WARNING" -> Quadruple(
            Icons.Rounded.WarningAmber,
            "Pengingat",
            ClockBaseColors.WarningBg,
            ClockBaseColors.WarningText
        )
        else -> Quadruple(
            Icons.Rounded.Info,
            "Info HR",
            ClockBaseColors.SoftCyan,
            ClockBaseColors.DeepCyan
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(scaleDown = 0.98f, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(if (item.isUnread) 1.4.dp else 1.dp, borderColor),
        shadowElevation = if (item.isUnread) 3.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeFg,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClockBaseStatusBadge(
                        text = badgeLabel,
                        backgroundColor = badgeBg,
                        contentColor = badgeFg
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.timeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(color = ClockBaseColors.TextMuted)
                        )
                        if (item.isUnread) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(ClockBaseColors.DeepCyan)
                            )
                        }
                    }
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = ClockBaseColors.TextPrimary
                    )
                )
                Text(
                    text = item.message,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                )
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)