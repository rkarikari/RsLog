package com.radiosport.hamlog.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.radiosport.hamlog.ui.theme.*

// ── Surface Card ─────────────────────────────────────────────────────────────
@Composable
fun HamCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier  = modifier,
        color     = BgSurface,
        shape     = RoundedCornerShape(12.dp),
        border    = BorderStroke(1.dp, BorderColor),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content  = content
        )
    }
}

// ── Card title row ────────────────────────────────────────────────────────────
@Composable
fun CardTitle(text: String, badge: String? = null, icon: String? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {
        if (icon != null) {
            Text(icon, fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
        }
        Text(
            text   = text.uppercase(),
            style  = MaterialTheme.typography.labelSmall,
            color  = TextSecondary,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.08.sp
        )
        if (badge != null) {
            Spacer(Modifier.weight(1f))
            Surface(
                color  = BgElevated,
                shape  = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Text(
                    text  = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
    HorizontalDivider(color = BorderSubtle, thickness = 1.dp, modifier = Modifier.padding(bottom = 12.dp))
}

// ── Callsign Text ─────────────────────────────────────────────────────────────
@Composable
fun CallsignText(call: String, fontSize: Int = 15, color: Color = TextBright) {
    Text(
        text       = call,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize   = fontSize.sp,
        color      = color,
        maxLines   = 1,
        overflow   = TextOverflow.Ellipsis
    )
}

// ── Band chip ─────────────────────────────────────────────────────────────────
@Composable
fun BandChip(band: String) {
    Surface(
        color  = PrimaryMuted,
        shape  = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, Primary.copy(alpha = 0.35f))
    ) {
        Text(
            text  = band,
            color = Primary,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

// ── Mode chip ─────────────────────────────────────────────────────────────────
@Composable
fun ModeChip(mode: String) {
    Surface(
        color  = AccentMuted,
        shape  = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.35f))
    ) {
        Text(
            text  = mode,
            color = AccentCyan,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

// ── Status dot ────────────────────────────────────────────────────────────────
@Composable
fun StatusDot(color: Color, pulsing: Boolean = false) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}

// ── Alert / Banner ────────────────────────────────────────────────────────────
enum class AlertType { INFO, SUCCESS, WARNING, ERROR, LOTW }

@Composable
fun AlertBanner(type: AlertType, message: String) {
    val (bg, border, textColor) = when (type) {
        AlertType.INFO    -> Triple(PrimaryMuted, Primary.copy(.35f), Primary)
        AlertType.SUCCESS -> Triple(SuccessMuted, Success.copy(.35f), Success)
        AlertType.WARNING -> Triple(WarningMuted, Warning.copy(.35f), Warning)
        AlertType.ERROR   -> Triple(DangerMuted,  Danger.copy(.35f),  Danger)
        AlertType.LOTW    -> Triple(LotwMuted,    Lotw.copy(.35f),    Lotw)
    }
    Surface(
        color  = bg,
        shape  = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text     = message,
            color    = textColor,
            style    = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(12.dp),
            lineHeight = 18.sp
        )
    }
}

// ── Primary button ────────────────────────────────────────────────────────────
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick  = onClick,
        enabled  = enabled,
        modifier = modifier,
        colors   = ButtonDefaults.buttonColors(
            containerColor = Primary,
            contentColor   = Color.White
        ),
        shape = RoundedCornerShape(6.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

// ── Outline button ────────────────────────────────────────────────────────────
@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    OutlinedButton(
        onClick  = onClick,
        enabled  = enabled,
        modifier = modifier,
        colors   = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
        border   = BorderStroke(1.dp, BorderColor),
        shape    = RoundedCornerShape(6.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text)
    }
}

// ── Danger button ─────────────────────────────────────────────────────────────
@Composable
fun DangerButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick  = onClick,
        modifier = modifier,
        colors   = ButtonDefaults.buttonColors(
            containerColor = Danger.copy(alpha = 0.15f),
            contentColor   = Danger
        ),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

// ── Form Field ────────────────────────────────────────────────────────────────
@Composable
fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isCallsign: Boolean = false,
    required: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            if (required) Text(" *", color = Danger, style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value         = if (isCallsign) value.uppercase() else value,
            onValueChange = { if (isCallsign) onValueChange(it.uppercase()) else onValueChange(it) },
            placeholder   = { Text(placeholder, color = TextMuted, fontSize = 13.sp) },
            singleLine    = singleLine,
            maxLines      = maxLines,
            trailingIcon  = trailingIcon,
            modifier      = Modifier.fillMaxWidth(),
            colors        = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = Primary,
                unfocusedBorderColor = BorderColor,
                focusedContainerColor  = BgInput,
                unfocusedContainerColor= BgInput,
                focusedTextColor     = TextBright,
                unfocusedTextColor   = TextPrimary,
                cursorColor          = Primary
            ),
            shape = RoundedCornerShape(6.dp),
            textStyle = if (isCallsign)
                MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.08.sp,
                    fontSize = 14.sp
                )
            else MaterialTheme.typography.bodyMedium
        )
    }
}

// ── Dropdown field ────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value         = value,
                onValueChange = {},
                readOnly      = true,
                trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier      = Modifier.menuAnchor().fillMaxWidth(),
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = Primary,
                    unfocusedBorderColor = BorderColor,
                    focusedContainerColor  = BgInput,
                    unfocusedContainerColor= BgInput,
                    focusedTextColor     = TextBright,
                    unfocusedTextColor   = TextPrimary
                ),
                shape = RoundedCornerShape(6.dp),
                textStyle = MaterialTheme.typography.bodyMedium
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(BgCard)
            ) {
                options.forEach { opt ->
                    DropdownMenuItem(
                        text = { Text(opt, color = TextPrimary) },
                        onClick = { onSelect(opt); expanded = false },
                        modifier = Modifier.background(if (opt == value) PrimaryMuted else Color.Transparent)
                    )
                }
            }
        }
    }
}

// ── Screen header ─────────────────────────────────────────────────────────────
@Composable
fun ScreenHeader(
    title: String,
    subtitle: String = "",
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = TextBright)
            if (subtitle.isNotBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions
        )
    }
}

// ── Confirm dialog ────────────────────────────────────────────────────────────
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "Confirm",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDanger: Boolean = true
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = BgSurface,
        titleContentColor= TextBright,
        textContentColor = TextSecondary,
        title  = { Text(title) },
        text   = { Text(message, lineHeight = 20.sp) },
        confirmButton = {
            Button(
                onClick = { onConfirm(); onDismiss() },
                colors  = ButtonDefaults.buttonColors(
                    containerColor = if (isDanger) Danger else Primary,
                    contentColor   = Color.White
                ),
                shape = RoundedCornerShape(6.dp)
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}

// ── LoTW Badge ────────────────────────────────────────────────────────────────
@Composable
fun LotwBadge(sent: Boolean, confirmed: Boolean) {
    val (label, color) = when {
        confirmed -> "✓ LoTW" to Lotw
        sent      -> "↑ LoTW" to TextMuted
        else      -> return
    }
    Surface(
        color  = if (confirmed) LotwMuted else BgElevated,
        shape  = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Text(
            text  = label,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

// ── UTC Clock chip ────────────────────────────────────────────────────────────
@Composable
fun UtcClockDisplay(utcTime: String) {
    Surface(
        color  = BgElevated,
        shape  = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Text(
            text       = utcTime,
            fontFamily = FontFamily.Monospace,
            fontSize   = 13.sp,
            color      = TextSecondary,
            modifier   = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

// ── Section divider ───────────────────────────────────────────────────────────
@Composable
fun SectionDivider(label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 12.dp)
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = BorderColor)
        Text(
            text     = label.uppercase(),
            color    = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.08.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = BorderColor)
    }
}

// ── Stat value card ───────────────────────────────────────────────────────────
@Composable
fun StatCard(value: String, label: String, color: Color = Primary, modifier: Modifier = Modifier) {
    Surface(
        color  = BgElevated,
        shape  = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(12.dp)
        ) {
            Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
    }
}

// ── Progress bar ──────────────────────────────────────────────────────────────
@Composable
fun AwardProgress(name: String, current: Int, target: Int, color: Color = Primary) {
    val progress = (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, style = MaterialTheme.typography.bodyMedium, color = TextBright)
            Text("$current / $target", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(BgElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
        if (progress >= 1f) {
            Text("🏆 Complete!", color = Success, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
