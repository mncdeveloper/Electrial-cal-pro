@file:Suppress("DEPRECATION")
package com.mncdev.electricalcalculatorpro

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun format(value: Double): String =
    if (value.isFinite()) "%.2f".format(value) else "\u2014"

// ─── Premium Input (cleaner, flat style) ───────────────────────────────────

@Composable
fun PremiumInput(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    suffix: String,
    onDone: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.isEmpty() || input.matches(Regex("^-?\\d*\\.?\\d*$"))) onChange(input)
        },
        label = { Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        suffix = { Text(suffix, fontWeight = FontWeight.SemiBold) },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = if (onDone != null) ImeAction.Done else ImeAction.Next
        ),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp)
    )
}

// ─── Hero Header ───────────────────────────────────────────────────────────

@Composable
fun HeroHeader(icon: ImageVector, title: String, subtitle: String, color: Color) {
    Box(
        Modifier.fillMaxWidth().height(120.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(listOf(color, color.copy(alpha = 0.6f)))
            )
    ) {
        Row(
            Modifier.fillMaxSize().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(52.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(28.dp)) }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(subtitle, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// ─── Glass Result Card ─────────────────────────────────────────────────────

@Composable
fun GlassResult(
    title: String,
    value: String,
    note: String = "",
    reason: String = "",
    accent: Color = MaterialTheme.colorScheme.primary,
    animKey: Any = Unit
) {
    val show by remember { mutableStateOf(true) }
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = accent.copy(alpha = 0.08f)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Box(Modifier.fillMaxWidth().background(
            Brush.horizontalGradient(listOf(accent.copy(alpha = 0.03f), Color.Transparent)),
            RoundedCornerShape(20.dp)
        )) {
            Column(Modifier.padding(20.dp)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = accent)
                Spacer(Modifier.height(6.dp))
                AnimatedCounter(value, accent)
                if (note.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (reason.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(reason, style = MaterialTheme.typography.bodySmall, color = accent.copy(alpha = 0.7f))
                }
            }
        }
    }
}

// ─── Animated Counter ──────────────────────────────────────────────────────

@Composable
fun AnimatedCounter(targetText: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    val num = targetText.filter { c -> c.isDigit() || c == '.' || c == '-' }.toDoubleOrNull()
    val suffix = targetText.filter { c -> !c.isDigit() && c != '.' && c != '-' }.trimStart()
    val target = num ?: return Text(targetText, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color)
    val display = remember { Animatable(0f) }
    LaunchedEffect(targetText) {
        display.snapTo(0f)
        display.animateTo(target.toFloat(), animationSpec = tween(600))
    }
    val parts = "%.2f".format(display.value.toDouble())
    Row(verticalAlignment = Alignment.Bottom) {
        Text(parts, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color)
        if (suffix.isNotEmpty()) Text(" $suffix", fontSize = 14.sp, color = color.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 4.dp))
    }
}

// ─── Segment Selector (iOS-style pill) ─────────────────────────────────────

@Composable
fun SegmentSelector(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    val bg = MaterialTheme.colorScheme.surfaceVariant
    val selectedBg = MaterialTheme.colorScheme.primary
    val selectedText = MaterialTheme.colorScheme.onPrimary
    val unselectedText = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(bg).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { i, label ->
            val isSelected = i == selectedIndex
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) selectedBg else Color.Transparent)
                    .clickable { onSelect(i) }.padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = if (isSelected) selectedText else unselectedText,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// ─── Gauge Arc ─────────────────────────────────────────────────────────────

@Composable
fun GaugeArc(percent: Float, label: String, warn: Float = 3f, danger: Float = 5f) {
    val pct = percent.coerceIn(0f, 100f)
    val gaugeColor = when { pct <= warn -> Color(0xFF4CAF50); pct <= danger -> Color(0xFFFFC107); else -> Color(0xFFF44336) }
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(percent) { sweep.snapTo(0f); sweep.animateTo(pct / 100f * 270f, tween(800)) }

    Canvas(Modifier.fillMaxWidth().height(140.dp).padding(horizontal = 40.dp)) {
        val stroke = 18f; val w = size.width; val h = size.height
        val arcRect = Size(w - stroke, h * 1.6f)
        val topLeft = Offset(stroke / 2, h - arcRect.height / 2)
        val startAngle = 135f

        drawArc(color = Color.LightGray.copy(alpha = 0.3f), startAngle = startAngle, sweepAngle = 270f, useCenter = false, topLeft = topLeft, size = arcRect, style = Stroke(stroke, cap = StrokeCap.Round))
        drawArc(color = gaugeColor, startAngle = startAngle, sweepAngle = sweep.value, useCenter = false, topLeft = topLeft, size = arcRect, style = Stroke(stroke, cap = StrokeCap.Round))

        val angle = Math.toRadians((startAngle + sweep.value).toDouble())
        val tipX = topLeft.x + arcRect.width / 2 + (arcRect.width / 2 - stroke / 2) * cos(angle).toFloat()
        val tipY = topLeft.y + arcRect.height / 2 + (arcRect.height / 2 - stroke / 2) * sin(angle).toFloat()
        drawCircle(gaugeColor, stroke / 2 + 2f, Offset(tipX, tipY))

        drawContext.canvas.nativeCanvas.apply {
            drawText("${pct.toInt()}%", w / 2, h - 24f, android.graphics.Paint().apply {
                textSize = 36f; color = gaugeColor.hashCode(); textAlign = android.graphics.Paint.Align.CENTER; isFakeBoldText = true
            })
            drawText(label, w / 2, h - 4f, android.graphics.Paint().apply {
                textSize = 16f; color = 0xFF888888.toInt(); textAlign = android.graphics.Paint.Align.CENTER
            })
        }
    }
}

// ─── Visual Fill Bar ───────────────────────────────────────────────────────

@Composable
fun VisualFillBar(fillPercent: Float, limitPercent: Float, label: String = "") {
    val pct = fillPercent.coerceIn(0f, 100f)
    val limit = limitPercent.coerceIn(0f, 100f)
    val barColor = when { pct <= limit * 0.9f -> Color(0xFF4CAF50); pct <= limit -> Color(0xFFFFC107); else -> Color(0xFFF44336) }
    val fillWidth by animateFloatAsState(pct / 100f, tween(600))

    Column(Modifier.fillMaxWidth()) {
        if (label.isNotEmpty()) { Text(label, style = MaterialTheme.typography.bodySmall); Spacer(Modifier.height(4.dp)) }
        Box(Modifier.fillMaxWidth().height(24.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
            Box(Modifier.fillMaxWidth(fillWidth).fillMaxSize().clip(RoundedCornerShape(12.dp)).background(barColor))
            Box(Modifier.fillMaxWidth(limit / 100f).fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
                Spacer(Modifier.width(0.dp))
            }
            Text("${pct.toInt()}% / ${limit.toInt()}%", Modifier.align(Alignment.Center),
                color = if (pct > limit * 0.7f) Color.White else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
    }
}

// ─── Glow Card (wraps content with subtle border glow) ─────────────────────

@Composable
fun GlowCard(accent: Color = MaterialTheme.colorScheme.primary, content: @Composable () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Box(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().height(3.dp).background(accent, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)))
            content()
        }
    }
}

// ─── Animated Formula View ─────────────────────────────────────────────────

@Composable
fun AnimatedFormulaView(formula: String, substituted: String) {
    AnimatedVisibility(formula.isNotBlank() && substituted.isNotBlank(),
        enter = fadeIn() + slideInVertically { it / 2 }, exit = fadeOut()) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formula, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text(substituted, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ─── Legacy components kept for backward compat ────────────────────────────

@Composable
fun Input(label: String, value: String, onChange: (String) -> Unit, suffix: String, onDone: (() -> Unit)? = null) =
    PremiumInput(label, value, onChange, suffix, onDone)

@Composable
fun Result(title: String, value: String, note: String, reason: String = "") {
    GlassResult(title, value, note, reason, accent = MaterialTheme.colorScheme.primary)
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
    val screenInfo = rememberScreenInfo()
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = screenInfo.horizontalPadding, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(screenInfo.contentSpacing)
    ) {
        if (heroIcon != null) {
            item { HeroHeader(heroIcon, title, subtitle, heroColor) }
        } else {
            item { Text(title, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
            item { Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium) }
        }
        item { Column(verticalArrangement = Arrangement.spacedBy(12.dp), content = content) }
        if (info != null) item { info() }
    }
}

// Convenience overload without hero
@Composable
fun CalculatorPage(title: String, subtitle: String, info: @Composable (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) =
    CalculatorPage(title, subtitle, info, heroIcon = null, content = content)

@Composable
fun InfoCard(title: String, expanded: Boolean = false, content: @Composable () -> Unit) {
    var open by remember { mutableStateOf(expanded) }
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().clickable { open = !open },
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            IconButton(onClick = { open = !open }) { Icon(if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore, "Toggle") }
        }
        AnimatedVisibility(open) { Box(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) { content() } }
    }
}

@Composable
fun LiveFormulaView(formula: String, substituted: String) = AnimatedFormulaView(formula, substituted)

@Composable
fun PhaseSelector(singlePhase: Boolean, modifier: Modifier = Modifier, onPhaseChange: (Boolean) -> Unit) {
    SegmentSelector(listOf("Single-phase", "Three-phase"), if (singlePhase) 0 else 1) { onPhaseChange(it == 0) }
}

@Composable
fun MaterialSelector(isCopper: Boolean, modifier: Modifier = Modifier, onMaterialChange: (Boolean) -> Unit) {
    SegmentSelector(listOf("Copper", "Aluminum"), if (isCopper) 0 else 1) { onMaterialChange(it == 0) }
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit, onSearch: () -> Unit, placeholder: String = "Search tools, formulas, history\u2026") {
    OutlinedTextField(
        value = query, onValueChange = onQueryChange,
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = { Icon(Icons.Default.Search, "Search") },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun VoltageDropChart(distances: List<Float>, drops: List<Float>, targetDropPct: Float = 3f) {
    if (distances.isEmpty() || drops.isEmpty()) return
    val lineColor = MaterialTheme.colorScheme.primary
    val targetColor = MaterialTheme.colorScheme.error
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { delay(50); animProgress.animateTo(1f, tween(800)) }

    Canvas(Modifier.fillMaxWidth().height(180.dp)) {
        val maxDist = distances.max().coerceAtLeast(1f)
        val maxDrop = drops.max().coerceAtLeast(targetDropPct).coerceAtLeast(1f)
        val pl = 60f; val pb = 30f; val cw = size.width - pl - 30f; val ch = size.height - pb - 20f

        for (i in 0..4) { val y = 20f + ch * (1f - i / 4f); drawLine(gridColor, Offset(pl, y), Offset(size.width - 30f, y), 1f)
            drawContext.canvas.nativeCanvas.drawText("${(maxDrop * i / 4f).toInt()}%", 5f, y + 5f, android.graphics.Paint().apply { textSize = 24f; color = 0xFF888888.toInt() }) }

        drawLine(targetColor, Offset(pl, 20f + ch * (1f - targetDropPct / maxDrop)), Offset(size.width - 30f, 20f + ch * (1f - targetDropPct / maxDrop)), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 4f)))

        val path = Path(); val pc = (distances.size * animProgress.value).toInt().coerceAtLeast(2)
        for (i in 0 until pc) { val x = pl + (distances[i] / maxDist) * cw; val y = 20f + ch * (1f - drops[i] / maxDrop)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y) }
        drawPath(path, lineColor, style = Stroke(3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        for (i in 0 until pc) { val x = pl + (distances[i] / maxDist) * cw; val y = 20f + ch * (1f - drops[i] / maxDrop); drawCircle(lineColor, 4f, Offset(x, y)) }

        drawContext.canvas.nativeCanvas.apply {
            drawText("% Drop", size.width / 2f, size.height - 3f, android.graphics.Paint().apply { textSize = 22f; color = 0xFF888888.toInt(); textAlign = android.graphics.Paint.Align.CENTER })
            drawText("Distance \u2192", 5f, size.height - 3f, android.graphics.Paint().apply { textSize = 20f; color = 0xFF888888.toInt() })
        }
    }
}

// ─── Formula Panel ──────────────────────────────────────────────────────────
@Composable
fun FormulaPanel(formula: String, variables: List<Pair<String, String>>, steps: List<String>, explanation: String = "") {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
            Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (expanded) "Hide Formula" else "Show Formula")
        }
        AnimatedVisibility(expanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Formula", fontWeight = FontWeight.Bold)
                    Text(formula, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                    if (variables.isNotEmpty()) {
                        Text("Variables", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
                        variables.forEach { (name, meaning) ->
                            Row {
                                Text("$name  ", fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                                Text(meaning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    if (steps.isNotEmpty()) {
                        Text("Step-by-step", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
                        steps.forEachIndexed { i, step ->
                            Text("${i + 1}. $step", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (explanation.isNotEmpty()) {
                        Text("Engineering Notes", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
                        Text(explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// ─── Unit Selector ───────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> UnitSelector(selected: T, options: List<T>, label: (T) -> String, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = label(selected), onValueChange = {},
            readOnly = true, label = { Text("Unit") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = modifier.menuAnchor().fillMaxWidth(), singleLine = true
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { opt ->
                DropdownMenuItem(text = { Text(label(opt)) }, onClick = { onSelect(opt); expanded = false })
            }
        }
    }
}

// ─── Enhanced Result Card ────────────────────────────────────────────────────
@Composable
fun EnhancedResultCard(
    title: String, value: String, unit: String = "",
    recommendation: String = "", steps: List<String> = emptyList(),
    formula: String = "", onCopy: (() -> Unit)? = null, onShare: (() -> Unit)? = null,
    onSave: (() -> Unit)? = null
) {
    var showSteps by remember { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                if (unit.isNotEmpty()) { Spacer(Modifier.width(6.dp)); Text(unit, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp)) }
            }
            if (recommendation.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(recommendation, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (formula.isNotEmpty()) { TextButton(onClick = { showSteps = !showSteps }) { Icon(if (showSteps) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text(if (showSteps) "Hide steps" else "Steps") } }
                if (onCopy != null) IconButton(onClick = onCopy) { Icon(Icons.Filled.ContentCopy, "Copy", modifier = Modifier.size(18.dp)) }
                if (onShare != null) IconButton(onClick = onShare) { Icon(Icons.Filled.Share, "Share", modifier = Modifier.size(18.dp)) }
                if (onSave != null) IconButton(onClick = onSave) { Icon(Icons.Filled.BookmarkAdd, "Save", modifier = Modifier.size(18.dp)) }
            }
            if (showSteps && steps.isNotEmpty()) {
                Divider()
                steps.forEachIndexed { i, s -> Text("${i + 1}. $s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}
