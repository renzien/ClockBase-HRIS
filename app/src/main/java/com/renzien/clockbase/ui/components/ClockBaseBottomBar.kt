package com.renzien.clockbase.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.ui.theme.ClockBaseColors

enum class MainTab(
    val label: String,
    val icon: ImageVector
) {
    BERANDA("Beranda", Icons.Rounded.Home),
    AKTIVITAS("Aktivitas", Icons.Rounded.TaskAlt),
    TUGAS("Tugas", Icons.Rounded.Checklist),
    PELATIHAN("Pelatihan", Icons.Rounded.School),
    PROFIL("Profil", Icons.Rounded.Person)
}

/**
 * 5-Tab Bottom Navigation Bar dengan Animasi Spring Pill (All-Ages UX: label selalu tampil jelas)
 */
@Composable
fun ClockBaseBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    activityBadgeCount: Int = 0
) {
    Surface(
        color = ClockBaseColors.PureWhite,
        shadowElevation = 10.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = ClockBaseColors.CyanBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val pillWidth by animateDpAsState(
                        targetValue = if (isSelected) 54.dp else 0.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "tab_pill_${tab.name}"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) ClockBaseColors.DeepCyan else ClockBaseColors.TextMuted,
                        animationSpec = tween(220),
                        label = "tab_icon_${tab.name}"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) ClockBaseColors.DeepCyan else ClockBaseColors.TextSecondary,
                        animationSpec = tween(220),
                        label = "tab_label_${tab.name}"
                    )

                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelectTab(tab) }
                            )
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier.height(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (pillWidth > 1.dp) {
                                Box(
                                    modifier = Modifier
                                        .width(pillWidth)
                                        .height(30.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(ClockBaseColors.SoftCyan)
                                )
                            }
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                            if (tab == MainTab.AKTIVITAS && activityBadgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 8.dp, y = (-2).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(ClockBaseColors.ErrorMain),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (activityBadgeCount > 9) "9+" else activityBadgeCount.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = labelColor
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}