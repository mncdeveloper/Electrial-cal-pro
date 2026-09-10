@file:Suppress("DEPRECATION")
package com.mncdev.electricalcalculatorpro

import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DoubleArrow
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.ElectricCar
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Power
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SettingsInputComponent
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SolarPower
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Transform
import androidx.compose.material.icons.outlined.ViewColumn
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

fun format(value: Double): String =
    if (value.isFinite()) "%.2f".format(value) else "\u2014"

// ─── 1. Reusable Premium Card System ────────────────────────────────────────

@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(PremiumRadius.standard),
    backgroundColor: Color = PremiumTheme.colors.surface,
    borderColor: Color = PremiumTheme.colors.border,
    elevation: Dp = PremiumElevation.Level1,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, shape),
        shape = shape,
        colors = CardDefaults.elevatedCardColors(containerColor = backgroundColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = elevation)
    ) {
        Column(Modifier.padding(PremiumSpacing.lg), content = content)
    }
}

@Composable
fun PremiumGlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(PremiumRadius.elevated),
    backgroundColor: Color = PremiumTheme.colors.glass.surfaceColor,
    borderColor: Color = PremiumTheme.colors.glass.borderColor,
    elevation: Dp = PremiumElevation.Level1,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .border(PremiumTheme.colors.glass.borderWidth, borderColor, shape),
        shape = shape,
        colors = CardDefaults.elevatedCardColors(containerColor = backgroundColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = elevation)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            backgroundColor,
                            backgroundColor.copy(alpha = 0.95f)
                        )
                    ),
                    shape
                )
        ) {
            Column(Modifier.padding(PremiumSpacing.xl), content = content)
        }
    }
}

@Composable
fun PremiumGradientCard(
    modifier: Modifier = Modifier,
    gradient: Brush = PremiumGradients.Primary,
    shape: RoundedCornerShape = RoundedCornerShape(PremiumRadius.hero),
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(gradient)
            .padding(PremiumSpacing.xl)
    ) {
        Column(content = content)
    }
}

// ─── 2. Status Badge Component ──────────────────────────────────────────────

enum class StatusLevel { PASS, WARNING, ERROR }

@Composable
fun StatusBadge(
    level: StatusLevel,
    text: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, icon) = when (level) {
        StatusLevel.PASS -> Triple(
            PremiumBrandColors.SuccessGreen.copy(alpha = 0.15f),
            PremiumBrandColors.SuccessGreen,
            Icons.Filled.CheckCircle
        )
        StatusLevel.WARNING -> Triple(
            PremiumBrandColors.WarningAmber.copy(alpha = 0.15f),
            PremiumBrandColors.WarningAmber,
            Icons.Filled.Warning
        )
        StatusLevel.ERROR -> Triple(
            PremiumBrandColors.ErrorRed.copy(alpha = 0.15f),
            PremiumBrandColors.ErrorRed,
            Icons.Filled.Error
        )
    }

    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(PremiumRadius.small)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = PremiumSpacing.md, vertical = PremiumSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(when (level) { StatusLevel.PASS -> R.string.status_pass; StatusLevel.WARNING -> R.string.status_warning; StatusLevel.ERROR -> R.string.status_error }),
                tint = textColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                color = textColor,
                style = PremiumTheme.typography.label,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ─── 3. Premium Input ────────────────────────────────────────────────────────

@Composable
fun PremiumInput(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    suffix: String,
    onDone: (() -> Unit)? = null
) {
    val isError = value.isNotEmpty() && value.toDoubleOrNull() == null && value != "-"
    val activeBorder = if (isError) PremiumBrandColors.ErrorRed else PremiumBrandColors.ElectricalBlue

    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.isEmpty() || input.matches(Regex("^-?\\d*\\.?\\d*$"))) onChange(input)
        },
        label = {
            Text(
                label,
                color = if (isError) PremiumBrandColors.ErrorRed else PremiumTheme.colors.secondaryText,
                style = PremiumTheme.typography.label
            )
        },
        suffix = {
            Text(
                suffix,
                style = PremiumTheme.typography.body,
                fontWeight = FontWeight.SemiBold,
                color = PremiumTheme.colors.primaryText
            )
        },
        isError = isError,
        textStyle = PremiumTheme.typography.title.copy(color = PremiumTheme.colors.primaryText),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = if (onDone != null) ImeAction.Done else ImeAction.Next
        ),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PremiumTheme.colors.softBlueSurface,
            unfocusedContainerColor = PremiumTheme.colors.surface,
            focusedBorderColor = activeBorder,
            unfocusedBorderColor = PremiumTheme.colors.border,
            errorBorderColor = PremiumBrandColors.ErrorRed,
            focusedLabelColor = activeBorder,
            unfocusedLabelColor = PremiumTheme.colors.secondaryText
        ),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(PremiumRadius.small)
    )
}

// ─── 4. Hero Header ─────────────────────────────────────────────────────────

@Composable
fun HeroHeader(icon: ImageVector, title: String, subtitle: String, color: Color) {
    val headerBrush = if (color == MaterialTheme.colorScheme.primary || color == PremiumBrandColors.ElectricalBlue) {
        PremiumGradients.Primary
    } else {
        Brush.linearGradient(listOf(color, color.copy(alpha = 0.7f)))
    }

    Box(
        Modifier
            .fillMaxWidth()
            .height(115.dp)
            .clip(RoundedCornerShape(PremiumRadius.hero))
            .background(headerBrush)
    ) {
        Row(
            Modifier
                .fillMaxSize()
                .padding(PremiumSpacing.xl),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(PremiumSpacing.lg))
            Column {
                Text(
                    title,
                    style = PremiumTheme.typography.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = PremiumTheme.typography.body,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }
    }
}

// ─── 5. Glass Result Card ───────────────────────────────────────────────────

@Composable
fun GlassResult(
    title: String,
    value: String,
    note: String = "",
    reason: String = "",
    accent: Color = PremiumBrandColors.ElectricalBlue,
    animKey: Any = Unit,
    contentDescription: String? = null
) {
    val parenIndex = value.indexOf('(')
    val primaryValue = if (parenIndex > 0) value.substring(0, parenIndex).trim() else value
    val secondaryValue = if (parenIndex > 0) value.substring(parenIndex + 1, value.length - 1).trim() else ""

    PremiumGlassCard(
        backgroundColor = PremiumTheme.colors.glass.surfaceColor,
        borderColor = accent.copy(alpha = 0.45f),
        elevation = PremiumElevation.Level1,
        modifier = if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier
    ) {
        Text(
            title,
            style = PremiumTheme.typography.label,
            color = PremiumTheme.colors.secondaryText,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(PremiumSpacing.xs))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedCounter(primaryValue, color = PremiumBrandColors.ElectricalBlue)
            if (secondaryValue.isNotEmpty()) {
                Surface(
                    color = PremiumTheme.colors.softBlueSurface,
                    shape = RoundedCornerShape(PremiumRadius.small),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PremiumTheme.colors.border)
                ) {
                    Text(
                        text = "Drop: $secondaryValue",
                        style = PremiumTheme.typography.label,
                        fontWeight = FontWeight.Bold,
                        color = PremiumBrandColors.ElectricalBlue,
                        modifier = Modifier.padding(horizontal = PremiumSpacing.sm, vertical = PremiumSpacing.xs)
                    )
                }
            }
        }

        if (note.isNotEmpty()) {
            Spacer(Modifier.height(PremiumSpacing.xs))
            Text(
                note,
                style = PremiumTheme.typography.body,
                color = PremiumTheme.colors.primaryText,
                fontWeight = FontWeight.Medium
            )
        }
        if (reason.isNotEmpty()) {
            Spacer(Modifier.height(PremiumSpacing.md))
            Text(
                reason,
                style = PremiumTheme.typography.technicalCaption,
                color = PremiumTheme.colors.tertiaryText
            )
        }
    }
}

// ─── 6. Animated Counter ────────────────────────────────────────────────────

@Composable
fun AnimatedCounter(targetText: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    val num = targetText.filter { c -> c.isDigit() || c == '.' || c == '-' }.toDoubleOrNull()
    val suffix = targetText.filter { c -> !c.isDigit() && c != '.' && c != '-' }.trimStart()
    val target = num ?: return Text(
        targetText,
        style = PremiumTheme.typography.numericResult,
        color = color
    )
    val display = remember { Animatable(0f) }
    LaunchedEffect(targetText) {
        display.snapTo(0f)
        display.animateTo(target.toFloat(), animationSpec = tween(600))
    }
    val parts = "%.2f".format(display.value.toDouble())
    Row(verticalAlignment = Alignment.Bottom) {
        Text(parts, style = PremiumTheme.typography.numericResult, color = color)
        if (suffix.isNotEmpty()) {
            Text(
                " $suffix",
                style = PremiumTheme.typography.title,
                color = color.copy(alpha = 0.75f),
                modifier = Modifier.padding(bottom = PremiumSpacing.xs)
            )
        }
    }
}

// ─── 7. Segment Selector ───────────────────────────────────────────────────

@Composable
fun SegmentSelector(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    val bg = PremiumTheme.colors.softBlueSurface
    val selectedText = Color.White
    val unselectedText = PremiumTheme.colors.secondaryText

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(PremiumRadius.small))
            .background(bg)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { i, label ->
            val isSelected = i == selectedIndex
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(PremiumRadius.small - 2.dp))
                    .background(
                        if (isSelected) PremiumGradients.Primary else Brush.linearGradient(
                            listOf(Color.Transparent, Color.Transparent)
                        )
                    )
                    .clickable { onSelect(i) }
                    .padding(vertical = PremiumSpacing.md),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (isSelected) selectedText else unselectedText,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    style = PremiumTheme.typography.label
                )
            }
        }
    }
}

// ─── 8. Gauge Arc ───────────────────────────────────────────────────────────

@Composable
fun GaugeArc(percent: Float, label: String, warn: Float = 3f, danger: Float = 5f) {
    val pct = percent.coerceIn(0f, 100f)
    val gaugeColor = when {
        pct <= warn -> PremiumBrandColors.SuccessGreen
        pct <= danger -> PremiumBrandColors.WarningAmber
        else -> PremiumBrandColors.ErrorRed
    }
    val trackColor = PremiumTheme.colors.border.copy(alpha = 0.35f)
    val labelColor = PremiumTheme.colors.secondaryText
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(percent) {
        sweep.snapTo(0f)
        sweep.animateTo(pct / 100f * 270f, tween(800))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            Modifier
                .fillMaxSize()
                .padding(horizontal = PremiumSpacing.xl)
        ) {
            val stroke = 12f
            val w = size.width
            val h = size.height
            val arcRect = Size(w - stroke, h * 1.6f)
            val topLeft = Offset(stroke / 2, h - arcRect.height / 2 + 10f)
            val startAngle = 135f

            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcRect,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = gaugeColor,
                startAngle = startAngle,
                sweepAngle = sweep.value,
                useCenter = false,
                topLeft = topLeft,
                size = arcRect,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )

            val angle = Math.toRadians((startAngle + sweep.value).toDouble())
            val tipX = topLeft.x + arcRect.width / 2 + (arcRect.width / 2 - stroke / 2) * cos(angle).toFloat()
            val tipY = topLeft.y + arcRect.height / 2 + (arcRect.height / 2 - stroke / 2) * sin(angle).toFloat()
            drawCircle(gaugeColor, stroke / 2 + 2f, Offset(tipX, tipY))
        }

        val gaugeCd = stringResource(R.string.cd_gauge_arc_val, "%.2f%%".format(percent), label)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = PremiumSpacing.xs).semantics { contentDescription = gaugeCd }
        ) {
            Text(
                text = "%.2f%%".format(percent),
                style = PremiumTheme.typography.title,
                fontWeight = FontWeight.Bold,
                color = gaugeColor
            )
            Text(
                text = label,
                style = PremiumTheme.typography.technicalCaption,
                color = labelColor
            )
        }
    }
}

// ─── 9. Visual Fill Bar ─────────────────────────────────────────────────────

@Composable
fun VisualFillBar(fillPercent: Float, limitPercent: Float, label: String = "") {
    val pct = fillPercent.coerceIn(0f, 100f)
    val limit = limitPercent.coerceIn(0f, 100f)
    val barColor = when {
        pct <= limit * 0.9f -> PremiumBrandColors.SuccessGreen
        pct <= limit -> PremiumBrandColors.WarningAmber
        else -> PremiumBrandColors.ErrorRed
    }
    val fillWidth by animateFloatAsState(pct / 100f, tween(600))
    val barCd = stringResource(R.string.cd_fill_bar_val, "${pct.toInt()}%", "${limit.toInt()}%")

    Column(Modifier.fillMaxWidth().semantics { contentDescription = barCd }) {
        if (label.isNotEmpty()) {
            Text(
                label,
                style = PremiumTheme.typography.label,
                color = PremiumTheme.colors.secondaryText
            )
            Spacer(Modifier.height(PremiumSpacing.xs))
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(24.dp)
                .clip(RoundedCornerShape(PremiumRadius.small))
                .background(PremiumTheme.colors.softBlueSurface)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fillWidth)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(PremiumRadius.small))
                    .background(barColor)
            )
            Text(
                "${pct.toInt()}% / ${limit.toInt()}%",
                Modifier.align(Alignment.Center),
                color = if (pct > limit * 0.7f) Color.White else PremiumTheme.colors.primaryText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
        }
    }
}

// ─── 10. Glow Card ──────────────────────────────────────────────────────────

@Composable
fun GlowCard(accent: Color = MaterialTheme.colorScheme.primary, content: @Composable () -> Unit) {
    PremiumCard(
        backgroundColor = PremiumTheme.colors.surface,
        borderColor = PremiumTheme.colors.border,
        elevation = PremiumElevation.Level2
    ) {
        Box(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(accent, RoundedCornerShape(topStart = PremiumRadius.standard, topEnd = PremiumRadius.standard))
            )
            content()
        }
    }
}

// ─── 11. Animated Formula View ──────────────────────────────────────────────

@Composable
fun AnimatedFormulaView(formula: String, substituted: String) {
    AnimatedVisibility(
        formula.isNotBlank() && substituted.isNotBlank(),
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut()
    ) {
        PremiumCard(
            backgroundColor = PremiumTheme.colors.softBlueSurface,
            borderColor = PremiumTheme.colors.border
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    formula,
                    style = PremiumTheme.typography.title,
                    fontWeight = FontWeight.SemiBold,
                    color = PremiumBrandColors.ElectricalBlue
                )
                Spacer(Modifier.height(PremiumSpacing.xs))
                Text(
                    substituted,
                    style = PremiumTheme.typography.body,
                    fontWeight = FontWeight.Medium,
                    color = PremiumTheme.colors.secondaryText
                )
            }
        }
    }
}

// ─── 12. Legacy Component Overloads & Page Shell ────────────────────────────

@Composable
fun Input(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    suffix: String,
    onDone: (() -> Unit)? = null
) = PremiumInput(label, value, onChange, suffix, onDone)

@Composable
fun Result(title: String, value: String, note: String, reason: String = "") {
    GlassResult(title, value, note, reason, accent = PremiumBrandColors.ElectricalBlue)
}

// ─── Universal Shell Section Containers ────────────────────────────────────

@Composable
fun InputSection(
    title: String = "INPUT PARAMETERS",
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    PremiumCard(
        modifier = modifier,
        backgroundColor = PremiumTheme.colors.surface,
        borderColor = PremiumTheme.colors.border,
        elevation = PremiumElevation.Level1
    ) {
        if (title.isNotEmpty() || action != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (title.isNotEmpty()) {
                    Text(
                        title.uppercase(),
                        style = PremiumTheme.typography.label,
                        fontWeight = FontWeight.Bold,
                        color = PremiumBrandColors.ElectricalBlue,
                        letterSpacing = 0.5.sp
                    )
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                if (action != null) {
                    action()
                }
            }
            Spacer(Modifier.height(PremiumSpacing.md))
        }
        Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.md), content = content)
    }
}

@Composable
fun ResultSection(
    title: String = "CALCULATED RESULT",
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PremiumSpacing.sm)
    ) {
        if (title.isNotEmpty()) {
            Text(
                title.uppercase(),
                style = PremiumTheme.typography.label,
                fontWeight = FontWeight.Bold,
                color = PremiumTheme.colors.secondaryText,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(start = PremiumSpacing.xs)
            )
        }
        content()
    }
}

@Composable
fun ReferenceSection(
    title: String = "NEC & TECHNICAL REFERENCE",
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(PremiumSpacing.sm)
    ) {
        if (title.isNotEmpty()) {
            Text(
                title.uppercase(),
                style = PremiumTheme.typography.label,
                fontWeight = FontWeight.Bold,
                color = PremiumTheme.colors.secondaryText,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(start = PremiumSpacing.xs)
            )
        }
        content()
    }
}

@Composable
fun NotesSection(
    title: String = "ENGINEERING NOTES",
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    PremiumCard(
        modifier = modifier,
        backgroundColor = PremiumTheme.colors.softBlueSurface,
        borderColor = PremiumTheme.colors.border,
        elevation = PremiumElevation.Level0
    ) {
        if (title.isNotEmpty()) {
            Text(
                title.uppercase(),
                style = PremiumTheme.typography.label,
                fontWeight = FontWeight.Bold,
                color = PremiumBrandColors.EngineeringAmber,
                letterSpacing = 0.5.sp
            )
            Spacer(Modifier.height(PremiumSpacing.xs))
        }
        Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs), content = content)
    }
}

// ─── Universal Premium Calculator Shell ────────────────────────────────────

@Composable
fun UniversalCalculatorShell(
    hero: @Composable () -> Unit,
    inputs: @Composable ColumnScope.() -> Unit,
    results: (@Composable ColumnScope.() -> Unit)? = null,
    formula: (@Composable () -> Unit)? = null,
    visualization: (@Composable () -> Unit)? = null,
    references: (@Composable () -> Unit)? = null,
    notes: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val screenInfo = rememberScreenInfo()
    val isExpanded = screenInfo.isExpanded
    val isLandscape = screenInfo.isLandscape

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomContentPadding = if (!isLandscape) navBarBottom + 96.dp else navBarBottom + 16.dp

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PremiumTheme.colors.background),
        contentPadding = PaddingValues(
            start = screenInfo.horizontalPadding,
            end = screenInfo.horizontalPadding,
            top = PremiumSpacing.lg,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(screenInfo.contentSpacing)
    ) {
        item(key = "shell_hero") { hero() }

        if (isExpanded && results != null) {
            item(key = "shell_split_layout") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(screenInfo.contentSpacing)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(screenInfo.contentSpacing)
                    ) {
                        inputs()
                        if (notes != null) notes()
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(screenInfo.contentSpacing)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.sm), content = results)
                        if (formula != null) formula()
                        if (visualization != null) visualization()
                        if (references != null) references()
                    }
                }
            }
        } else {
            item(key = "shell_inputs") { Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.md), content = inputs) }
            if (results != null) {
                item(key = "shell_results") { Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.sm), content = results) }
            }
            if (formula != null) {
                item(key = "shell_formula") { formula() }
            }
            if (visualization != null) {
                item(key = "shell_visualization") { visualization() }
            }
            if (references != null) {
                item(key = "shell_references") { references() }
            }
            if (notes != null) {
                item(key = "shell_notes") { notes() }
            }
        }
    }
}

@Composable
fun CalculatorPage(
    title: String,
    subtitle: String,
    info: @Composable (() -> Unit)? = null,
    heroIcon: ImageVector? = null,
    heroColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit
) {
    UniversalCalculatorShell(
        hero = {
            if (heroIcon != null) {
                HeroHeader(heroIcon, title, subtitle, heroColor)
            } else {
                Column {
                    Text(title, style = PremiumTheme.typography.headline, color = PremiumTheme.colors.primaryText)
                    Text(subtitle, color = PremiumTheme.colors.secondaryText, style = PremiumTheme.typography.body)
                }
            }
        },
        inputs = content,
        references = info
    )
}

@Composable
fun CalculatorPage(
    title: String,
    subtitle: String,
    info: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) = CalculatorPage(title, subtitle, info, heroIcon = null, content = content)

@Composable
fun InfoCard(title: String, expanded: Boolean = false, content: @Composable () -> Unit) {
    var open by remember { mutableStateOf(expanded) }
    PremiumCard(
        modifier = Modifier.clickable { open = !open },
        backgroundColor = PremiumTheme.colors.surface,
        borderColor = PremiumTheme.colors.border
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                style = PremiumTheme.typography.title,
                fontWeight = FontWeight.SemiBold,
                color = PremiumTheme.colors.primaryText,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { open = !open }) {
                Icon(
                    if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    "Toggle",
                    tint = PremiumTheme.colors.secondaryText
                )
            }
        }
        AnimatedVisibility(open) {
            Box(Modifier.padding(top = PremiumSpacing.md)) { content() }
        }
    }
}

@Composable
fun LiveFormulaView(formula: String, substituted: String) = AnimatedFormulaView(formula, substituted)

@Composable
fun PhaseSelector(singlePhase: Boolean, modifier: Modifier = Modifier, onPhaseChange: (Boolean) -> Unit) {
    SegmentSelector(listOf(stringResource(R.string.chip_single_phase), stringResource(R.string.chip_three_phase)), if (singlePhase) 0 else 1) { onPhaseChange(it == 0) }
}

@Composable
fun MaterialSelector(isCopper: Boolean, modifier: Modifier = Modifier, onMaterialChange: (Boolean) -> Unit) {
    SegmentSelector(listOf(stringResource(R.string.chip_copper), stringResource(R.string.chip_aluminum)), if (isCopper) 0 else 1) { onMaterialChange(it == 0) }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    placeholder: String = stringResource(R.string.msg_search_placeholder),
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder, style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText) },
        leadingIcon = { Icon(Icons.Default.Search, stringResource(R.string.cd_search), tint = PremiumBrandColors.ElectricalBlue) },
        trailingIcon = {
            if (query.isNotBlank()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = PremiumTheme.colors.secondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                focusManager.clearFocus()
                onSearch()
            }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PremiumTheme.colors.surface,
            unfocusedContainerColor = PremiumTheme.colors.surface.copy(alpha = 0.9f),
            focusedBorderColor = PremiumBrandColors.ElectricalBlue,
            unfocusedBorderColor = PremiumTheme.colors.glass.borderColor
        ),
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = CircleShape
    )
}

@Composable
fun VoltageDropChart(distances: List<Float>, drops: List<Float>, targetDropPct: Float = 3f) {
    if (distances.isEmpty() || drops.isEmpty()) return
    val lineColor = PremiumBrandColors.ElectricalBlue
    val targetColor = PremiumBrandColors.ErrorRed
    val gridColor = PremiumTheme.colors.border
    val textColor = PremiumTheme.colors.secondaryText
    val animProgress = remember { Animatable(0f) }
    val maxDropVal = drops.maxOrNull()?.toInt()?.toString() ?: "0"
    val chartCd = stringResource(R.string.cd_chart_axis_val, maxDropVal)
    LaunchedEffect(Unit) { delay(50); animProgress.animateTo(1f, tween(800)) }

    Canvas(Modifier.fillMaxWidth().height(165.dp).semantics { contentDescription = chartCd }) {
        val maxDist = distances.max().coerceAtLeast(1f)
        val maxDrop = drops.max().coerceAtLeast(targetDropPct).coerceAtLeast(1f)
        val pl = 60f; val pb = 30f; val cw = size.width - pl - 30f; val ch = size.height - pb - 20f

        for (i in 0..4) {
            val y = 20f + ch * (1f - i / 4f)
            drawLine(gridColor, Offset(pl, y), Offset(size.width - 30f, y), 1f)
            drawContext.canvas.nativeCanvas.drawText(
                "${(maxDrop * i / 4f).toInt()}%",
                5f,
                y + 5f,
                android.graphics.Paint().apply {
                    textSize = 20f
                    color = textColor.hashCode()
                }
            )
        }

        val targetY = 20f + ch * (1f - targetDropPct / maxDrop)
        drawLine(
            targetColor,
            Offset(pl, targetY),
            Offset(size.width - 30f, targetY),
            2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 4f))
        )
        drawContext.canvas.nativeCanvas.drawText(
            "3% Target",
            size.width - 110f,
            targetY - 6f,
            android.graphics.Paint().apply {
                textSize = 18f
                color = targetColor.hashCode()
                isFakeBoldText = true
            }
        )

        val path = Path()
        val pc = (distances.size * animProgress.value).toInt().coerceAtLeast(2)
        for (i in 0 until pc) {
            val x = pl + (distances[i] / maxDist) * cw
            val y = 20f + ch * (1f - drops[i] / maxDrop)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, lineColor, style = Stroke(3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        for (i in 0 until pc) {
            val x = pl + (distances[i] / maxDist) * cw
            val y = 20f + ch * (1f - drops[i] / maxDrop)
            drawCircle(lineColor, 4.5f, Offset(x, y))
            drawCircle(Color.White, 2f, Offset(x, y))
        }

        drawContext.canvas.nativeCanvas.apply {
            drawText(
                "Distance (m) →",
                size.width / 2f,
                size.height - 3f,
                android.graphics.Paint().apply {
                    textSize = 18f
                    color = textColor.hashCode()
                    textAlign = android.graphics.Paint.Align.CENTER
                }
            )
        }
    }
}

// ─── Formula Panel ──────────────────────────────────────────────────────────

@Composable
fun FormulaPanel(formula: String, variables: List<Pair<String, String>>, steps: List<String>, explanation: String = "") {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(PremiumRadius.small)
        ) {
            Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(PremiumSpacing.sm))
            Text(if (expanded) stringResource(R.string.action_hide_formula) else stringResource(R.string.action_show_formula), style = PremiumTheme.typography.label)
        }
        AnimatedVisibility(expanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            PremiumCard(
                modifier = Modifier.padding(top = PremiumSpacing.sm),
                backgroundColor = PremiumTheme.colors.softBlueSurface,
                borderColor = PremiumTheme.colors.border
            ) {
                Text(stringResource(R.string.header_formula), style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Spacer(Modifier.height(PremiumSpacing.xs))
                Text(formula, style = PremiumTheme.typography.formula, color = PremiumBrandColors.ElectricalBlue)
                if (variables.isNotEmpty()) {
                    Spacer(Modifier.height(PremiumSpacing.sm))
                    Text(stringResource(R.string.header_variables), style = PremiumTheme.typography.label, fontWeight = FontWeight.SemiBold, color = PremiumTheme.colors.primaryText)
                    variables.forEach { (name, meaning) ->
                        Row(Modifier.padding(vertical = 1.dp)) {
                            Text("$name  ", fontWeight = FontWeight.Bold, color = PremiumBrandColors.ElectricalBlue, style = PremiumTheme.typography.body)
                            Text(meaning, style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                        }
                    }
                }
                if (steps.isNotEmpty()) {
                    Spacer(Modifier.height(PremiumSpacing.sm))
                    Text(stringResource(R.string.header_steps), style = PremiumTheme.typography.label, fontWeight = FontWeight.SemiBold, color = PremiumTheme.colors.primaryText)
                    steps.forEachIndexed { i, step ->
                        Text("${i + 1}. $step", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText, modifier = Modifier.padding(vertical = 1.dp))
                    }
                }
                if (explanation.isNotEmpty()) {
                    Spacer(Modifier.height(PremiumSpacing.sm))
                    Text(stringResource(R.string.header_notes), style = PremiumTheme.typography.label, fontWeight = FontWeight.SemiBold, color = PremiumTheme.colors.primaryText)
                    Text(explanation, style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                }
            }
        }
    }
}

// ─── Unit Selector ───────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> UnitSelector(
    selected: T,
    options: List<T>,
    label: (T) -> String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = label(selected),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.header_unit), style = PremiumTheme.typography.label, color = PremiumTheme.colors.secondaryText) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            textStyle = PremiumTheme.typography.body.copy(fontWeight = FontWeight.SemiBold, color = PremiumTheme.colors.primaryText),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PremiumTheme.colors.softBlueSurface,
                unfocusedContainerColor = PremiumTheme.colors.surface,
                focusedBorderColor = PremiumBrandColors.ElectricalBlue,
                unfocusedBorderColor = PremiumTheme.colors.border
            ),
            modifier = modifier.menuAnchor().fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(PremiumRadius.small)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(PremiumTheme.colors.surface)
        ) {
            options.forEachIndexed { idx, opt ->
                DropdownMenuItem(
                    text = { Text(label(opt), style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText) },
                    onClick = { onSelect(idx); expanded = false }
                )
            }
        }
    }
}

// ─── Enhanced Result Card ────────────────────────────────────────────────────

@Composable
fun EnhancedResultCard(
    title: String,
    value: String,
    unit: String = "",
    recommendation: String = "",
    steps: List<String> = emptyList(),
    formula: String = "",
    onCopy: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onSave: (() -> Unit)? = null
) {
    var showSteps by remember { mutableStateOf(false) }
    PremiumGlassCard(
        backgroundColor = PremiumTheme.colors.glass.surfaceColor,
        borderColor = PremiumBrandColors.ElectricalBlue.copy(alpha = 0.35f),
        elevation = PremiumElevation.Level2
    ) {
        Text(title, style = PremiumTheme.typography.label, color = PremiumTheme.colors.secondaryText, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(PremiumSpacing.xs))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, style = PremiumTheme.typography.numericResult, color = PremiumBrandColors.ElectricalBlue)
            if (unit.isNotEmpty()) {
                Spacer(Modifier.width(PremiumSpacing.xs))
                Text(
                    unit,
                    style = PremiumTheme.typography.title,
                    color = PremiumTheme.colors.secondaryText,
                    modifier = Modifier.padding(bottom = PremiumSpacing.xs)
                )
            }
        }
        if (recommendation.isNotEmpty()) {
            Spacer(Modifier.height(PremiumSpacing.sm))
            Surface(
                color = PremiumTheme.colors.softBlueSurface,
                shape = RoundedCornerShape(PremiumRadius.small),
                border = androidx.compose.foundation.BorderStroke(1.dp, PremiumTheme.colors.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    recommendation,
                    modifier = Modifier.padding(PremiumSpacing.md),
                    style = PremiumTheme.typography.body,
                    color = PremiumTheme.colors.primaryText
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = PremiumSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)
        ) {
            if (formula.isNotEmpty()) {
                TextButton(onClick = { showSteps = !showSteps }) {
                    Icon(if (showSteps) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(PremiumSpacing.xs))
                    Text(if (showSteps) stringResource(R.string.action_hide_steps) else stringResource(R.string.action_steps), style = PremiumTheme.typography.label)
                }
            }
            if (onCopy != null) IconButton(onClick = onCopy) { Icon(Icons.Filled.ContentCopy, "Copy", modifier = Modifier.size(18.dp), tint = PremiumTheme.colors.secondaryText) }
            if (onShare != null) IconButton(onClick = onShare) { Icon(Icons.Filled.Share, "Share", modifier = Modifier.size(18.dp), tint = PremiumTheme.colors.secondaryText) }
            if (onSave != null) IconButton(onClick = onSave) { Icon(Icons.Filled.BookmarkAdd, "Save", modifier = Modifier.size(18.dp), tint = PremiumTheme.colors.secondaryText) }
        }
        if (showSteps && steps.isNotEmpty()) {
            Divider(color = PremiumTheme.colors.border, modifier = Modifier.padding(vertical = PremiumSpacing.xs))
            steps.forEachIndexed { i, s ->
                Text(
                    "${i + 1}. $s",
                    style = PremiumTheme.typography.body,
                    color = PremiumTheme.colors.secondaryText,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

// ─── Adaptive Floating Category Dock ───────────────────────────────────────

data class NavCategory(
    val id: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val screens: List<Screen>
)

val defaultNavCategories = listOf(
    NavCategory("HOME", R.string.nav_home, Icons.Outlined.Home, listOf(Screen.DASHBOARD)),
    NavCategory("ESSENTIALS", R.string.nav_essentials, Icons.Outlined.Bolt, listOf(Screen.OHMS, Screen.VOLTAGE_DROP, Screen.POWER, Screen.WIRE_SIZE, Screen.MOTOR)),
    NavCategory("DISTRIBUTION", R.string.nav_distribution, Icons.Outlined.ViewInAr, listOf(Screen.CABLE_TRAY, Screen.CONDUIT_FILL, Screen.TRANSFORMER, Screen.GROUNDING, Screen.SHORT_CIRCUIT)),
    NavCategory("LOADS", R.string.nav_loads, Icons.Outlined.Power, listOf(Screen.SERVICE_LOAD, Screen.PFC, Screen.EV_CHARGER, Screen.SOLAR_PV)),
    NavCategory("TOOLS", R.string.nav_tools, Icons.Outlined.Widgets, listOf(Screen.UNIT_CONVERTER, Screen.LED_RESISTOR, Screen.RESISTOR_COLOR, Screen.CAPACITOR, Screen.FUSE, Screen.NEC_REFERENCE, Screen.SETTINGS))
)

@Composable
fun AdaptiveFloatingCategoryDock(
    screenInfo: ScreenInfo,
    isLandscape: Boolean,
    currentDestination: String?,
    selectedCategory: String,
    onCategorySelect: (NavCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCategoryId = remember(currentDestination, selectedCategory) {
        if (currentDestination == Screen.DASHBOARD.name) "HOME"
        else {
            defaultNavCategories.firstOrNull { cat ->
                cat.screens.any { it.name == currentDestination }
            }?.id ?: selectedCategory
        }
    }

    val glassBg = PremiumTheme.colors.surface.copy(alpha = 0.92f)
    val glassBorder = PremiumTheme.colors.glass.borderColor
    val shadowElev = PremiumElevation.Level2

    if (isLandscape) {
        val railWidth = if (screenInfo.isExpanded) 76.dp else 58.dp
        val vertPad = if (screenInfo.isCompact) 4.dp else 8.dp
        val innerVertPad = if (screenInfo.isCompact) 4.dp else 6.dp

        Surface(
            modifier = modifier
                .padding(start = 10.dp, top = vertPad, bottom = vertPad)
                .windowInsetsPadding(WindowInsets.navigationBars),
            shape = RoundedCornerShape(24.dp),
            color = glassBg,
            border = BorderStroke(1.dp, glassBorder),
            shadowElevation = shadowElev
        ) {
            Column(
                modifier = Modifier
                    .width(railWidth)
                    .padding(vertical = innerVertPad, horizontal = 4.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
            ) {
                defaultNavCategories.forEach { category ->
                    val isSelected = category.id == activeCategoryId
                    DockNavItem(
                        category = category,
                        isSelected = isSelected,
                        showLabel = screenInfo.isExpanded,
                        isVertical = true,
                        isCompact = screenInfo.isCompact,
                        onClick = { onCategorySelect(category) }
                    )
                }
            }
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 10.dp, start = 14.dp, end = 14.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier.widthIn(max = if (screenInfo.isCompact) 420.dp else 520.dp),
                shape = RoundedCornerShape(28.dp),
                color = glassBg,
                border = BorderStroke(1.dp, glassBorder),
                shadowElevation = shadowElev
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    defaultNavCategories.forEach { category ->
                        val isSelected = category.id == activeCategoryId
                        DockNavItem(
                            category = category,
                            isSelected = isSelected,
                            showLabel = true,
                            isVertical = false,
                            isCompact = screenInfo.isCompact,
                            onClick = { onCategorySelect(category) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockNavItem(
    category: NavCategory,
    isSelected: Boolean,
    showLabel: Boolean,
    isVertical: Boolean,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBg = PremiumTheme.colors.softBlueSurface
    val activeTint = PremiumBrandColors.ElectricalBlue
    val inactiveTint = PremiumTheme.colors.secondaryText

    val padVertical = when {
        isVertical && isCompact -> 4.dp
        isVertical -> 8.dp
        else -> 6.dp
    }

    val iconSize = when {
        isVertical && isCompact -> 20.dp
        isVertical -> 22.dp
        else -> 20.dp
    }

    val labelText = stringResource(category.labelRes)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) activeBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(
                vertical = padVertical,
                horizontal = if (isVertical) 6.dp else 2.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = labelText,
                tint = if (isSelected) activeTint else inactiveTint,
                modifier = Modifier.size(iconSize)
            )
            if (showLabel) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = labelText,
                    style = PremiumTheme.typography.technicalCaption,
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) activeTint else inactiveTint,
                    maxLines = 1
                )
            }
        }
    }
}

// ─── Category Launcher Panel ───────────────────────────────────────────────

fun getToolsForCategory(category: NavCategory): List<Tool> {
    return category.screens.mapNotNull { screen ->
        allTools.firstOrNull { it.screen == screen }
    }
}

@Composable
fun CategoryLauncherPanel(
    category: NavCategory,
    screenInfo: ScreenInfo,
    isLandscape: Boolean,
    onToolClick: (Screen) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glassBg = PremiumTheme.colors.surface.copy(alpha = 0.95f)
    val glassBorder = PremiumTheme.colors.glass.borderColor
    val shadowElev = PremiumElevation.Level3

    val useGrid = (screenInfo.isMedium || screenInfo.isExpanded) && !isLandscape

    val panelWidth = when {
        isLandscape && screenInfo.isExpanded -> 360.dp
        isLandscape -> 280.dp
        screenInfo.isMedium || screenInfo.isExpanded -> 480.dp
        else -> 400.dp
    }

    val maxPanelHeight = when {
        isLandscape -> screenInfo.heightDp * 0.85f
        else -> screenInfo.heightDp * 0.65f
    }

    Surface(
        modifier = modifier
            .widthIn(max = panelWidth)
            .fillMaxWidth(if (!isLandscape && screenInfo.isCompact) 0.92f else 1f)
            .heightIn(max = maxPanelHeight)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(
                start = if (isLandscape) (if (screenInfo.isExpanded) 84.dp else 68.dp) else 0.dp,
                bottom = if (!isLandscape) 12.dp else 0.dp
            ),
        shape = RoundedCornerShape(24.dp),
        color = glassBg,
        border = BorderStroke(1.dp, glassBorder),
        shadowElevation = shadowElev
    ) {
        Crossfade(targetState = category, animationSpec = tween(180), label = "CategoryLauncherCrossfade") { currentCat ->
            val catTools = remember(currentCat) { getToolsForCategory(currentCat) }
            val catLabel = stringResource(currentCat.labelRes)
            Column(
                modifier = Modifier
                    .padding(16.dp)
            ) {
                // Category Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = PremiumTheme.colors.softBlueSurface,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = currentCat.icon,
                                    contentDescription = catLabel,
                                    tint = PremiumBrandColors.ElectricalBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = catLabel,
                            style = PremiumTheme.typography.title,
                            fontWeight = FontWeight.Bold,
                            color = PremiumTheme.colors.primaryText
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = PremiumTheme.colors.secondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Divider(color = PremiumTheme.colors.border.copy(alpha = 0.5f), modifier = Modifier.padding(bottom = 12.dp))

                // Tool Items List / Grid
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (useGrid && catTools.size > 1) {
                        val pairs = catTools.chunked(2)
                        pairs.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { tool ->
                                    CategoryToolItem(
                                        tool = tool,
                                        isLandscape = isLandscape,
                                        onClick = { onToolClick(tool.screen) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        catTools.forEach { tool ->
                            CategoryToolItem(
                                tool = tool,
                                isLandscape = isLandscape,
                                onClick = { onToolClick(tool.screen) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryToolItem(
    tool: Tool,
    isLandscape: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titleText = stringResource(tool.titleRes)
    val subtitleText = stringResource(tool.subtitleRes)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = PremiumTheme.colors.softBlueSurface.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, PremiumTheme.colors.border.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = if (isLandscape) 8.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = PremiumTheme.colors.surface,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = tool.icon,
                        contentDescription = titleText,
                        tint = PremiumBrandColors.ElectricalBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    style = PremiumTheme.typography.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PremiumTheme.colors.primaryText,
                    maxLines = 1
                )
                Text(
                    text = subtitleText,
                    style = PremiumTheme.typography.technicalCaption,
                    fontSize = 11.sp,
                    color = PremiumTheme.colors.secondaryText,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = PremiumTheme.colors.secondaryText.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

