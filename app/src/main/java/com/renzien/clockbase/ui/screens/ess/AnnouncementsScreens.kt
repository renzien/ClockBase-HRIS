package com.renzien.clockbase.ui.screens.ess

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.data.model.AnnouncementItem
import com.renzien.clockbase.ui.components.ClockBaseCard
import com.renzien.clockbase.ui.components.ClockBasePrimaryButton
import com.renzien.clockbase.ui.components.ClockBaseSecondaryButton
import com.renzien.clockbase.ui.components.ClockBaseStatusBadge
import com.renzien.clockbase.ui.components.ClockBaseTextField
import com.renzien.clockbase.ui.components.ClockBaseTopBar
import com.renzien.clockbase.ui.motion.StaggeredEntrance
import com.renzien.clockbase.ui.motion.bounceClick
import com.renzien.clockbase.ui.theme.ClockBaseColors

/**
 * 19 · Pengumuman (Pencarian & Filter Kategori)
 */
@Composable
fun AnnouncementsScreen(
    announcements: List<AnnouncementItem>,
    readIds: Set<String>,
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }

    val filtered = remember(announcements, query, selectedCategory) {
        announcements.filter { item ->
            val matchCat = selectedCategory == "Semua" || item.category.equals(selectedCategory, ignoreCase = true)
            val matchQuery = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.summary.contains(query, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Semua Pengumuman", onBackClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ClockBaseColors.PureWhite)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ClockBaseTextField(
                label = "Cari Pengumuman",
                value = query,
                onValueChange = { query = it },
                placeholder = "Ketik judul atau kata kunci..."
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Semua", "HR Event", "Kebijakan", "Kesehatan").forEach { cat ->
                    val active = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) ClockBaseColors.DeepCyan else ClockBaseColors.IceCyan)
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            cat,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (active) Color.White else ClockBaseColors.TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(filtered, key = { idx, item -> item.id.ifBlank { "ann_$idx" } }) { index, item ->
                val isRead = item.id in readIds
                StaggeredEntrance(index = index, delayPerItemMs = 40) {
                    ClockBaseCard(
                        modifier = Modifier.bounceClick(scaleDown = 0.98f) { onOpenDetail(item.id) },
                        padding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ClockBaseStatusBadge(
                                text = item.category,
                                backgroundColor = ClockBaseColors.SoftCyan,
                                contentColor = ClockBaseColors.DeepCyan,
                                icon = Icons.Rounded.Campaign
                            )
                            if (isRead) {
                                ClockBaseStatusBadge(
                                    text = "Sudah Dibaca",
                                    backgroundColor = ClockBaseColors.SuccessBg,
                                    contentColor = ClockBaseColors.SuccessText,
                                    icon = Icons.Rounded.CheckCircle
                                )
                            } else if (item.isPinned) {
                                Text(
                                    "Disematkan",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ClockBaseColors.WarningText,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = item.summary,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.CalendarToday, null, tint = ClockBaseColors.TextMuted, modifier = Modifier.size(14.dp))
                            Text(item.eventDate, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 33 · Detail Pengumuman (Baca Lengkap, Tandai Dibaca & Bagikan)
 */
@Composable
fun AnnouncementDetailScreen(
    announcement: AnnouncementItem?,
    isRead: Boolean,
    onToggleRead: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClockBaseColors.IceCyan)
            .safeDrawingPadding()
    ) {
        ClockBaseTopBar(title = "Detail Pengumuman", onBackClick = onBack)

        if (announcement == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Pengumuman tidak ditemukan.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ClockBaseCard {
                    ClockBaseStatusBadge(
                        text = announcement.category,
                        backgroundColor = ClockBaseColors.SoftCyan,
                        contentColor = ClockBaseColors.DeepCyan,
                        icon = Icons.Rounded.Campaign
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(announcement.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(12.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ClockBaseColors.IceCyan)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CalendarToday, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(16.dp))
                            Text(announcement.eventDate, style = MaterialTheme.typography.labelMedium.copy(color = ClockBaseColors.TextPrimary, fontWeight = FontWeight.Bold))
                        }
                        if (announcement.eventLocation.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.LocationOn, null, tint = ClockBaseColors.DeepCyan, modifier = Modifier.size(16.dp))
                                Text(announcement.eventLocation, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = ClockBaseColors.CyanBorder)

                    Text(
                        text = announcement.content.ifBlank { announcement.summary },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = ClockBaseColors.TextSecondary,
                            lineHeight = 24.sp
                        )
                    )
                }

                ClockBasePrimaryButton(
                    text = if (isRead) "Sudah Dibaca" else "Tandai Sudah Dibaca",
                    leadingIcon = Icons.Rounded.CheckCircle,
                    containerColor = if (isRead) ClockBaseColors.SuccessText else ClockBaseColors.DeepCyan,
                    onClick = { onToggleRead(announcement.id) }
                )

                ClockBaseSecondaryButton(
                    text = "Bagikan Pengumuman",
                    leadingIcon = Icons.Rounded.Share,
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, announcement.title)
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "${announcement.title}\n${announcement.eventDate}\n\n${announcement.content.ifBlank { announcement.summary }}"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Pengumuman"))
                    }
                )
            }
        }
    }
}
