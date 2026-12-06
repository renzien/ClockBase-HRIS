package com.renzien.clockbase.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renzien.clockbase.ui.motion.bounceClick
import com.renzien.clockbase.ui.theme.ClockBaseColors

/**
 * Logo Vektor Kustom ClockBase (selaras dengan Figma)
 */
@Composable
fun ClockBaseLogoMark(
    modifier: Modifier = Modifier,
    boxSize: Dp = 76.dp,
    containerColor: Color = ClockBaseColors.PureWhite
) {
    Box(
        modifier = modifier
            .size(boxSize)
            .shadow(8.dp, RoundedCornerShape(boxSize * 0.28f), ambientColor = ClockBaseColors.DeepCyan.copy(alpha = 0.2f))
            .clip(RoundedCornerShape(boxSize * 0.28f))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(boxSize * 0.58f)) {
            val strokeW = size.minDimension * 0.11f
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.40f

            // Lingkaran jam
            drawCircle(
                color = ClockBaseColors.DeepCyan,
                radius = radius,
                center = center,
                style = Stroke(width = strokeW)
            )
            // Jarum jam
            drawLine(
                color = ClockBaseColors.PrimaryCyan,
                start = center,
                end = Offset(center.x, center.y - radius * 0.55f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = ClockBaseColors.PrimaryCyan,
                start = center,
                end = Offset(center.x + radius * 0.42f, center.y + radius * 0.22f),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            // Titik badge centang kanan bawah
            val badgeCenter = Offset(size.width * 0.78f, size.height * 0.76f)
            drawCircle(
                color = ClockBaseColors.PrimaryCyan,
                radius = size.minDimension * 0.19f,
                center = badgeCenter
            )
            drawLine(
                color = Color.White,
                start = Offset(badgeCenter.x - 6f, badgeCenter.y),
                end = Offset(badgeCenter.x - 1f, badgeCenter.y + 5f),
                strokeWidth = strokeW * 0.65f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(badgeCenter.x - 1f, badgeCenter.y + 5f),
                end = Offset(badgeCenter.x + 7f, badgeCenter.y - 5f),
                strokeWidth = strokeW * 0.65f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Tombol Utama Deep Cyan (tinggi 52.dp — ramah ibu jari & semua usia)
 */
@Composable
fun ClockBasePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = ClockBaseColors.DeepCyan
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .bounceClick(enabled = enabled, onClick = onClick)
            .shadow(
                elevation = if (enabled) 6.dp else 0.dp,
                shape = RoundedCornerShape(999.dp),
                ambientColor = containerColor.copy(alpha = 0.25f),
                spotColor = containerColor.copy(alpha = 0.25f)
            )
            .clip(RoundedCornerShape(999.dp))
            .background(if (enabled) containerColor else ClockBaseColors.CyanBorder),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }
    }
}

/**
 * Tombol Sekunder Outlined Cyan
 */
@Composable
fun ClockBaseSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    accentColor: Color = ClockBaseColors.DeepCyan
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .bounceClick(onClick = onClick)
            .clip(RoundedCornerShape(999.dp))
            .background(ClockBaseColors.PureWhite)
            .border(1.5.dp, accentColor, RoundedCornerShape(999.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = accentColor
            )
        }
    }
}

/**
 * Input TextField dengan Label Permanen di atas (Prinsip All-Ages UX)
 */
@Composable
fun ClockBaseTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    badgeText: String? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ClockBaseColors.TextPrimary
                )
            )
            if (badgeText != null) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = ClockBaseColors.SuccessText,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ClockBaseColors.TextMuted
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = ClockBaseColors.TextPrimary
            ),
            singleLine = singleLine,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = keyboardOptions,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Tampilkan sandi",
                            tint = ClockBaseColors.TextSecondary
                        )
                    }
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ClockBaseColors.PureWhite,
                unfocusedContainerColor = ClockBaseColors.PureWhite,
                focusedBorderColor = ClockBaseColors.DeepCyan,
                unfocusedBorderColor = ClockBaseColors.CyanBorderFocus,
                cursorColor = ClockBaseColors.DeepCyan
            )
        )
    }
}

/**
 * Badge Status Ganda: Ikon + Teks (tidak hanya mengandalkan warna)
 */
@Composable
fun ClockBaseStatusBadge(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        )
    }
}

/**
 * Kartu Standar Putih ClockBase
 */
@Composable
fun ClockBaseCard(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = ClockBaseColors.PureWhite,
        border = BorderStroke(1.dp, ClockBaseColors.CyanBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(padding),
            content = content
        )
    }
}

/**
 * Top Bar Standar dengan Tombol Kembali Ramah Sentuh (48.dp)
 */
@Composable
fun ClockBaseTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    trailingAction: @Composable (() -> Unit)? = null
) {
    Surface(
        color = ClockBaseColors.PureWhite,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBackClick != null) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBackIosNew,
                            contentDescription = "Kembali",
                            tint = ClockBaseColors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ClockBaseColors.TextPrimary
                )
            }
            if (trailingAction != null) {
                trailingAction()
            }
        }
    }
}