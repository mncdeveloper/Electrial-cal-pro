package com.mncdev.electricalcalculatorpro

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.app.Activity
import android.content.Intent
import android.net.Uri
import com.google.android.play.core.review.ReviewManagerFactory
import kotlinx.coroutines.launch
import kotlin.math.sqrt

private val Amber = Color(0xFFE7A900)
private val HeroOhms = Color(0xFFFFA000)
private val HeroVd = Color(0xFFE53935)
private val HeroPower = Color(0xFF1E88E5)
private val HeroWire = Color(0xFF43A047)
private val HeroMotor = Color(0xFFFF6D00)
private val HeroConduit = Color(0xFF00897B)
private val HeroXfmr = Color(0xFF8E24AA)
private val HeroGround = Color(0xFF7CB342)
private val HeroSC = Color(0xFFC62828)
private val HeroLoad = Color(0xFF3949AB)

enum class Screen {
    DASHBOARD, OHMS, VOLTAGE_DROP, POWER, WIRE_SIZE, MOTOR, UNIT_CONVERTER,
    EV_CHARGER, SOLAR_PV, CABLE_TRAY, PFC, CONDUIT_FILL, TRANSFORMER,
    GROUNDING, SHORT_CIRCUIT, SERVICE_LOAD, NEC_REFERENCE,
    LED_RESISTOR, RESISTOR_COLOR, CAPACITOR, FUSE,
    SETTINGS
}

private data class Tool(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val screen: Screen
)

private val allTools = listOf(
    Tool("Ohm\u2019s Law", "Solve V, I, R or P", Icons.Outlined.Bolt, Screen.OHMS),
    Tool("Voltage Drop", "Cable loss & compliance", Icons.Outlined.ElectricBolt, Screen.VOLTAGE_DROP),
    Tool("Power", "Single & three phase", Icons.Outlined.Power, Screen.POWER),
    Tool("Wire Size", "Min conductor CSA", Icons.Outlined.Cable, Screen.WIRE_SIZE),
    Tool("Motor FLA", "FLC & branch circuit", Icons.Outlined.SettingsInputComponent, Screen.MOTOR),
    Tool("EV Charger", "EVSE load & time", Icons.Outlined.ElectricCar, Screen.EV_CHARGER),
    Tool("Solar PV", "Array & string sizing", Icons.Outlined.SolarPower, Screen.SOLAR_PV),
    Tool("Cable Tray", "Fill percentage", Icons.Outlined.ViewColumn, Screen.CABLE_TRAY),
    Tool("Conduit Fill", "NEC Ch.9 fill calc", Icons.Outlined.Build, Screen.CONDUIT_FILL),
    Tool("Transformer", "kVA, pri/sec, sizing", Icons.Outlined.Transform, Screen.TRANSFORMER),
    Tool("Grounding", "GEC & EGC per NEC 250", Icons.Outlined.OfflineBolt, Screen.GROUNDING),
    Tool("Short-Circuit", "Available fault current", Icons.Outlined.Warning, Screen.SHORT_CIRCUIT),
    Tool("Service Load", "NEC 220 demand calc", Icons.Outlined.AccountTree, Screen.SERVICE_LOAD),
    Tool("PFC", "Power factor correction", Icons.Outlined.BatteryChargingFull, Screen.PFC),
    Tool("Unit Converter", "Electrical units", Icons.Outlined.SwapHoriz, Screen.UNIT_CONVERTER),
    Tool("NEC Reference", "Tables & quick lookups", Icons.AutoMirrored.Outlined.ListAlt, Screen.NEC_REFERENCE),
    Tool("LED Resistor", "LED current limiting", Icons.Outlined.Lightbulb, Screen.LED_RESISTOR),
    Tool("Resistor Color", "Decode 4/5/6 bands", Icons.Outlined.Palette, Screen.RESISTOR_COLOR),
    Tool("Capacitor", "Reactance & series/parallel", Icons.Outlined.DoubleArrow, Screen.CAPACITOR),
    Tool("Fuse", "Fuse sizing selector", Icons.Outlined.Shield, Screen.FUSE)
)

private val safetyTips = listOf(
    "Always verify the circuit is de-energized before working.",
    "Follow lockout/tagout procedures for all high-energy equipment.",
    "Wear voltage-rated gloves and arc-rated clothing.",
    "Maintain safe distances per NFPA 70E approach boundaries.",
    "Use one hand in your pocket when measuring live circuits.",
    "Inspect leads for damage before each use.",
    "Know the limited, restricted, and prohibited approach boundaries.",
    "Never rely on memory \u2014 verify with a meter."
)

@Composable
fun Dashboard(
    onOpen: (Screen) -> Unit,
    vm: CalculatorViewModel,
    prefs: UserPreferences?
) {
    val scope = rememberCoroutineScope()
    val pinned by prefs?.pinnedFlow?.collectAsState(initial = emptyList()) ?: remember { mutableStateOf(emptyList()) }
    val tip = remember { safetyTips.random() }
    val screenInfo = rememberScreenInfo()

    val filteredTools by remember {
        derivedStateOf {
            if (vm.searchQuery.isBlank()) allTools
            else allTools.filter { it.title.contains(vm.searchQuery, ignoreCase = true) || it.subtitle.contains(vm.searchQuery, ignoreCase = true) }
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = screenInfo.horizontalPadding)) {
        Spacer(Modifier.height(8.dp))
        SearchBar(vm.searchQuery, { vm.searchQuery = it }, { }, if (vm.searchQuery.isBlank()) "Search tools, formulas\u2026" else "Search\u2026")

        if (vm.searchQuery.isBlank()) {
            Spacer(Modifier.height(16.dp))
            Text("Quick Calculate", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionCard("Wire Size", Icons.Outlined.Cable, screenInfo.quickActionCardWidth) { onOpen(Screen.WIRE_SIZE) }
                QuickActionCard("Voltage Drop", Icons.Outlined.ElectricBolt, screenInfo.quickActionCardWidth) { onOpen(Screen.VOLTAGE_DROP) }
                QuickActionCard("Motor FLA", Icons.Outlined.SettingsInputComponent, screenInfo.quickActionCardWidth) { onOpen(Screen.MOTOR) }
                QuickActionCard("EV Charger", Icons.Outlined.ElectricCar, screenInfo.quickActionCardWidth) { onOpen(Screen.EV_CHARGER) }
            }

            if (pinned.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("Pinned", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pinned.forEach { name ->
                        val tool = allTools.find { it.screen.name == name }
                        if (tool != null) {
                            FilterChip(
                                selected = true,
                                onClick = { onOpen(tool.screen) },
                                label = { Text(tool.title, maxLines = 1) },
                                leadingIcon = { Icon(tool.icon, null, Modifier.size(18.dp)) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("\uD83D\uDEE1\uFE0F", fontSize = 20.sp)
                    Spacer(Modifier.width(10.dp))
                    Text(tip, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        if (vm.searchQuery.isNotBlank() && filteredTools.isEmpty()) {
            Spacer(Modifier.height(24.dp))
            Text("No results found", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(if (vm.searchQuery.isBlank()) 150.dp else 120.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredTools, key = { it.screen.name }) { tool ->
                ToolCard(tool, pinned, prefs, scope, screenInfo.cardMinHeight) { onOpen(tool.screen) }
            }
        }
    }
}

@Composable
private fun ToolCard(tool: Tool, pinned: List<String>, prefs: UserPreferences?, scope: kotlinx.coroutines.CoroutineScope, minHeight: Dp, onClick: () -> Unit) {
    ElevatedCard(
        Modifier.fillMaxWidth().height(minHeight).clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.fillMaxWidth()) {
                Icon(tool.icon, null, tint = Amber, modifier = Modifier.size(28.dp))
                IconButton(
                    onClick = { scope.launch { prefs?.togglePinned(tool.screen.name) } },
                    modifier = Modifier.align(Alignment.TopEnd).size(24.dp)
                ) {
                    Icon(
                        if (pinned.contains(tool.screen.name)) Icons.Default.Star else Icons.Default.StarBorder,
                        "Pin",
                        tint = if (pinned.contains(tool.screen.name)) Amber else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column {
                Text(tool.title, fontWeight = FontWeight.SemiBold)
                Text(tool.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun QuickActionCard(label: String, icon: ImageVector, width: Dp = 140.dp, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.width(width).clickable(onClick = onClick),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun StarButton(screenName: String, prefs: UserPreferences?) {
    val scope = rememberCoroutineScope()
    val pinned by prefs?.pinnedFlow?.collectAsState(initial = emptyList()) ?: remember { mutableStateOf(emptyList()) }
    val isPinned = pinned.contains(screenName)
    IconButton(onClick = { scope.launch { prefs?.togglePinned(screenName) } }) {
        Icon(
            if (isPinned) Icons.Default.Star else Icons.Default.StarBorder,
            if (isPinned) "Unpin" else "Pin",
            tint = if (isPinned) Amber else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ─── Ohm's Law ──────────────────────────────────────────────────────────────

@Composable
fun OhmsScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val v = vm.ohmV.toDoubleOrNull(); val i = vm.ohmI.toDoubleOrNull(); val r = vm.ohmR.toDoubleOrNull()
    val hasResult = (v != null && i != null) || (v != null && r != null) || (i != null && r != null)
    val resultText = when {
        v != null && i != null -> "R: ${format(v / i)} \u03A9  \u2022  P: ${format(v * i)} W"
        v != null && r != null -> "I: ${format(v / r)} A  \u2022  P: ${format(v * v / r)} W"
        i != null && r != null -> "V: ${format(i * r)} V  \u2022  P: ${format(i * i * r)} W"
        else -> "Enter any two values"
    }
    val formula = when {
        v != null && i != null -> "R = V \u00f7 I\nR = ${format(v)} \u00f7 ${format(i)} = ${format(v / i)} \u03A9"
        v != null && r != null -> "I = V \u00f7 R\nI = ${format(v)} \u00f7 ${format(r)} = ${format(v / r)} A"
        i != null && r != null -> "V = I \u00d7 R\nV = ${format(i)} \u00d7 ${format(r)} = ${format(i * r)} V"
        else -> null
    }
    val allFormulas = if (hasResult) {
        val rr = when { v != null && i != null -> v / i; else -> r ?: 0.0 }
        val vv = when { i != null && r != null -> i * r; else -> v ?: 0.0 }
        val ii = when { v != null && r != null && r > 0 -> v / r; else -> i ?: 0.0 }
        val p1 = vv * ii; val p2 = vv * vv / rr; val p3 = ii * ii * rr
        "P = V \u00d7 I = ${format(vv)} \u00d7 ${format(ii)} = ${format(p1)} W\n" +
        "P = V\u00B2 \u00f7 R = ${format(vv)}\u00B2 \u00f7 ${format(rr)} = ${format(p2)} W\n" +
        "P = I\u00B2 \u00d7 R = ${format(ii)}\u00B2 \u00d7 ${format(rr)} = ${format(p3)} W"
    } else null
    val reason = when {
        hasResult -> "Ohm\u2019s Law: V = I \u00d7 R. The derived power formulas P = V\u00B2/R and P = I\u00B2R follow from combining P = V \u00d7 I with V = I \u00d7 R. These relationships hold for purely resistive circuits (DC or AC with unity power factor)."
        else -> ""
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Bolt,
                title = "Ohm\u2019s Law",
                subtitle = "Enter any two quantities; VoltCalc solves the rest.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.OHMS.name, prefs) }
            ) {
                PremiumInput("Voltage", vm.ohmV, { vm.ohmV = it }, "V")
                PremiumInput("Current", vm.ohmI, { vm.ohmI = it }, "A")
                PremiumInput("Resistance", vm.ohmR, { vm.ohmR = it }, "\u03A9")
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                GlassResult(
                    title = "Calculated result",
                    value = resultText,
                    note = "V = I \u00d7 R  \u2022  P = V \u00d7 I",
                    reason = reason,
                    accent = PremiumBrandColors.ElectricalBlue
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "V = I \u00d7 R  |  P = V \u00d7 I",
                    variables = listOf(
                        "V" to "Voltage (Volts)",
                        "I" to "Current (Amperes)",
                        "R" to "Resistance (Ohms \u03A9)",
                        "P" to "Power (Watts)"
                    ),
                    steps = listOfNotNull(formula, allFormulas),
                    explanation = "Ohm's Law relates voltage, current, and resistance in electrical circuits."
                )
            }
        } else null,
        references = {
            ReferenceSection(title = "TECHNICAL REFERENCE") {
                InfoCard("Ohm\u2019s Law & Power — Reference") {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.md)) {
                        Text(
                            "Ohm\u2019s Law states that the current through a conductor between two points is directly proportional to the voltage. This is true for many materials over a wide range of voltages and currents, and the resistance and conductance of electronic components made from these materials remain constant.",
                            style = PremiumTheme.typography.body,
                            color = PremiumTheme.colors.secondaryText
                        )
                        Text(
                            "Ohm\u2019s Law is true for circuits that contain only resistive elements (no capacitors or inductors), regardless of whether the driving voltage or current is constant (DC) or time-varying (AC).",
                            style = PremiumTheme.typography.body,
                            color = PremiumTheme.colors.secondaryText
                        )
                        Text(
                            "Formula Wheel",
                            style = PremiumTheme.typography.title,
                            color = PremiumTheme.colors.primaryText,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = PremiumTheme.colors.softBlueSurface,
                            shape = RoundedCornerShape(PremiumRadius.small),
                            border = androidx.compose.foundation.BorderStroke(1.dp, PremiumTheme.colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(PremiumSpacing.md), verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                                Text("V = I \u00d7 R         R = V \u00f7 I         I = V \u00f7 R", style = PremiumTheme.typography.body, color = PremiumBrandColors.ElectricalBlue, fontWeight = FontWeight.Bold)
                                Text("P = V \u00d7 I         P = V\u00B2 \u00f7 R         P = I\u00B2 \u00d7 R", style = PremiumTheme.typography.body, color = PremiumBrandColors.ElectricalBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            "In purely resistive circuits, Joule\u2019s Law (P = I\u00B2R) combines with Ohm\u2019s Law to produce these alternative power expressions.",
                            style = PremiumTheme.typography.body,
                            color = PremiumTheme.colors.secondaryText
                        )
                    }
                }
            }
        }
    )
}

// ─── Voltage Drop ───────────────────────────────────────────────────────────

@Composable
fun VoltageDropScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val v = vm.dropVoltage.toDoubleOrNull(); val i = vm.dropCurrent.toDoubleOrNull()
    val d = vm.dropDistance.toDoubleOrNull(); val a = vm.dropArea.toDoubleOrNull()
    val rho20 = if (vm.dropCopper) 0.0175 else 0.0283
    val mat = if (vm.dropCopper) "Cu" else "Al"
    val k = if (vm.dropSinglePhase) 2.0 else sqrt(3.0)
    val phase = if (vm.dropSinglePhase) "1\u03C6" else "3\u03C6"
    val alpha = if (vm.dropCopper) 0.00393 else 0.00403
    val tOp = 75.0; val rhoOp = rho20 * (1 + alpha * (tOp - 20))
    val loss = if (i != null && d != null && a != null && a > 0) i * (rhoOp * k * d / a) else null
    val percent = if (loss != null && v != null && v > 0) loss / v * 100 else null

    val formulaSubstituted = if (loss != null) {
        "Vd = ${format(i!!)} \u00d7 ${format(rhoOp)} \u00d7 ${format(k)} \u00d7 ${format(d!!)} \u00f7 ${format(a!!)} = ${format(loss)} V"
    } else null

    val reason = when {
        percent == null -> ""
        percent <= 3 -> "\u2713 NEC 210.19(A) inf. note: Vd ${format(percent)}% \u22643% target. Vd = ${format(loss!!)} V on ${format(v!!)} V, ${format(a!!)} mm\u00B2 $mat $phase at 75\u00B0C."
        percent <= 5 -> "\u26A0 Vd ${format(percent)}% exceeds 3% (feeder) but within 5% (feeder+branch). NEC 210.19(A) inf. note."
        else -> "\u26A0 Vd ${format(percent!!)}% exceeds 5% total recommendation. Increase conductor or reduce length."
    }

    val statusLevel = when {
        percent == null -> null
        percent <= 3 -> StatusLevel.PASS
        percent <= 5 -> StatusLevel.WARNING
        else -> StatusLevel.ERROR
    }

    val statusText = when {
        percent == null -> ""
        percent <= 3 -> "PASS — Within 3% target (NEC)"
        percent <= 5 -> "WARNING — Within 5% total (NEC)"
        else -> "ALERT — Exceeds 5% drop limit"
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.ElectricBolt,
                title = "Voltage Drop",
                subtitle = "Copper & aluminum, 1\u03C6 & 3\u03C6. Per NEC 210.19(A) inf. note.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.VOLTAGE_DROP.name, prefs) }
            ) {
                PremiumInput("System voltage", vm.dropVoltage, { vm.dropVoltage = it }, "V")
                PremiumInput("Load current", vm.dropCurrent, { vm.dropCurrent = it }, "A")
                PremiumInput("One-way distance", vm.dropDistance, { vm.dropDistance = it }, "m")
                PremiumInput("Conductor area", vm.dropArea, { vm.dropArea = it }, "mm\u00B2")
                PhaseSelector(vm.dropSinglePhase) { vm.dropSinglePhase = it }
                MaterialSelector(vm.dropCopper) { vm.dropCopper = it }
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                if (statusLevel != null) {
                    StatusBadge(level = statusLevel, text = statusText)
                    Spacer(Modifier.height(PremiumSpacing.xs))
                }
                GlassResult(
                    title = "Estimated voltage drop (75\u00B0C operating)",
                    value = if (loss == null) "Enter valid inputs" else "${format(loss)} V (${percent?.let { format(it) } ?: "\u2014"}%)",
                    note = when {
                        percent == null -> ""
                        percent <= 3 -> "Within 3% target (NEC) at 75\u00B0C"
                        percent <= 5 -> "Within 5% total (NEC) at 75\u00B0C"
                        else -> "Exceeds 5% — increase conductor size"
                    },
                    reason = reason,
                    accent = when (statusLevel) {
                        StatusLevel.PASS -> PremiumBrandColors.SuccessGreen
                        StatusLevel.WARNING -> PremiumBrandColors.WarningAmber
                        StatusLevel.ERROR -> PremiumBrandColors.ErrorRed
                        else -> PremiumBrandColors.ElectricalBlue
                    }
                )
            }
        },
        formula = if (formulaSubstituted != null) {
            {
                FormulaPanel(
                    formula = "Vd = I \u00d7 \u03C1(75\u00B0C) \u00d7 k \u00d7 L \u00f7 A",
                    variables = listOf(
                        "I" to "Load current (${format(i ?: 0.0)} A)",
                        "\u03C1" to "Resistivity at 75\u00B0C (${format(rhoOp)} \u03A9\u00b7mm\u00B2/m)",
                        "k" to "Phase constant (${format(k)})",
                        "L" to "Distance (${format(d ?: 0.0)} m)",
                        "A" to "Area (${format(a ?: 0.0)} mm\u00B2)"
                    ),
                    steps = listOf(formulaSubstituted),
                    explanation = "Voltage drop calculation based on NEC 210.19(A) at 75\u00B0C conductor operating temperature."
                )
            }
        } else null,
        visualization = if (loss != null && v != null && v > 0 && d != null) {
            {
                val pts = 8; val step = d / pts
                val distances = (1..pts).map { it * step }
                val drops = distances.map { i!! * (rhoOp * k * it / a!!) / v * 100 }
                Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.sm)) {
                    VoltageDropChart(distances.map { it.toFloat() }, drops.map { it.toFloat() }, 3f)
                    if (percent != null) {
                        GaugeArc(percent.toFloat(), "Voltage Drop", warn = 3f, danger = 5f)
                    }
                }
            }
        } else null,
        references = {
            ReferenceSection(title = "TECHNICAL REFERENCE") {
                InfoCard("Reference — Voltage Drop & Cable Selection") {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.md)) {
                        Text(
                            "When electrical current moves through a wire, it encounters contrary pressure (impedance in AC, resistance in DC). Voltage drop is the electrical potential loss caused by this pressure. Excessive drop can cause lights to flicker, heaters to perform poorly, and motors to overheat.",
                            style = PremiumTheme.typography.body,
                            color = PremiumTheme.colors.secondaryText
                        )
                        Surface(
                            color = PremiumTheme.colors.softBlueSurface,
                            shape = RoundedCornerShape(PremiumRadius.small),
                            border = androidx.compose.foundation.BorderStroke(1.dp, PremiumTheme.colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Recommended: Voltage drop should be less than 5% under full load. This can be achieved by selecting the right wire size and minimizing extension cord use.",
                                modifier = Modifier.padding(PremiumSpacing.md),
                                style = PremiumTheme.typography.body,
                                color = PremiumTheme.colors.primaryText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            "Four major causes of voltage drop:",
                            style = PremiumTheme.typography.title,
                            color = PremiumTheme.colors.primaryText,
                            fontWeight = FontWeight.Bold
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                            Text("1. Material — Copper has lower resistivity than aluminum, resulting in less drop for the same size.", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("2. Wire size — Larger diameter conductors have less resistance. In AWG, every 3-gauge decrease doubles cross-sectional area; every 6-gauge decrease doubles diameter.", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("3. Length — Shorter wires produce less drop. Drop becomes significant on long runs (outbuildings, well pumps).", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("4. Current — Higher load current increases drop proportionally (Vd ∝ I).", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                        }
                        Surface(
                            color = PremiumTheme.colors.softBlueSurface,
                            shape = RoundedCornerShape(PremiumRadius.small),
                            border = androidx.compose.foundation.BorderStroke(1.dp, PremiumTheme.colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(PremiumSpacing.md), verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                                Text("DC / Single-phase: Vd = 2 × I × R × L", style = PremiumTheme.typography.body, color = PremiumBrandColors.ElectricalBlue, fontWeight = FontWeight.Bold)
                                Text("Three-phase: Vd = √3 × I × R × L", style = PremiumTheme.typography.body, color = PremiumBrandColors.ElectricalBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text("Ampacity factors: Bundling cables increases heat, reducing ampacity and increasing voltage drop. Ambient temperature also affects ampacity (NEC Table 310.15(B)(1)). Cable selection must ensure adequate current-carrying capacity without overheating under worst-case conditions, and provide proper earthing for fault protection per NEC 250.", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                        Text("Typical AWG sizes: 18 AWG (0.82 mm²), 16 (1.3), 14 (2.1), 12 (3.3), 10 (5.3), 8 (8.4), 6 (13.3), 4 (21.2), 3 (26.7), 2 (33.6), 1 (42.4), 1/0 (53.5), 2/0 (67.4), 3/0 (85.0), 4/0 (107.2). Larger AWG numbers = smaller wire.", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                    }
                }
            }
        }
    )
}


// ─── Power Calculator ───────────────────────────────────────────────────────

@Composable
fun PowerScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val w = vm.watts.toDoubleOrNull(); val v = vm.volts.toDoubleOrNull(); val a = vm.amps.toDoubleOrNull()
    val k = if (vm.powerPhase) 1.0 else sqrt(3.0)
    val phase = if (vm.powerPhase) "1\u03C6" else "3\u03C6"
    val result = when {
        v != null && a != null -> "${format(v * a * k)} W"
        w != null && v != null && v > 0 -> "${format(w / (v * k))} A"
        w != null && a != null && a > 0 -> "${format(w / (a * k))} V"
        else -> "Enter any two values"
    }
    val formula = when {
        v != null && a != null -> "P = V \u00d7 I \u00d7 k\nP = ${format(v)} \u00d7 ${format(a)} \u00d7 ${if (vm.powerPhase) "1" else "\u221A3"} = ${format(v * a * k)} W"
        w != null && v != null && v > 0 -> "I = P \u00f7 (V \u00d7 k)\nI = ${format(w)} \u00f7 (${format(v)} \u00d7 ${if (vm.powerPhase) "1" else "\u221A3"}) = ${format(w / (v * k))} A"
        w != null && a != null && a > 0 -> "V = P \u00f7 (I \u00d7 k)\nV = ${format(w)} \u00f7 (${format(a)} \u00d7 ${if (vm.powerPhase) "1" else "\u221A3"}) = ${format(w / (a * k))} V"
        else -> null
    }
    val hw = w?.takeIf { it > 0 }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Power,
                title = "Power Calculator",
                subtitle = "Unity PF, 1\u03C6 & 3\u03C6. Also converts between W, kW, BTU/h, and HP.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.POWER.name, prefs) }
            ) {
                PremiumInput("Power", vm.watts, { vm.watts = it }, "W")
                PremiumInput("Voltage", vm.volts, { vm.volts = it }, "V")
                PremiumInput("Current", vm.amps, { vm.amps = it }, "A")
                PhaseSelector(vm.powerPhase) { vm.powerPhase = it }
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                GlassResult(
                    title = "Calculated value",
                    value = result,
                    note = "P = V \u00d7 I \u00d7 \u221A3 (3\u03C6)",
                    reason = "Power formula for $phase at unity power factor. For reactive loads, multiply by PF.",
                    accent = PremiumBrandColors.ElectricalBlue
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "P = V \u00d7 I \u00d7 k",
                    variables = listOf(
                        "P" to "Power (Watts)",
                        "V" to "Voltage (Volts)",
                        "I" to "Current (Amperes)",
                        "k" to "Phase factor (1 for 1\u03C6, \u221A3 for 3\u03C6)"
                    ),
                    steps = listOf(formula),
                    explanation = "Power calculation for $phase circuits at unity power factor."
                )
            }
        } else null,
        references = {
            ReferenceSection(title = "TECHNICAL REFERENCE") {
                InfoCard("Reference — Electrical Units & Appliance Power") {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.md)) {
                        Text("Power is the rate of energy transfer. 1 watt = 1 joule per second. Energy (E) and power (P) relate through time: E = P \u00d7 t. Kilowatt-hours (kWh) measure energy used \u2014 the basis for electricity billing.", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                        Text("Unit conversions:", style = PremiumTheme.typography.title, color = PremiumTheme.colors.primaryText, fontWeight = FontWeight.Bold)
                        Surface(
                            color = PremiumTheme.colors.softBlueSurface,
                            shape = RoundedCornerShape(PremiumRadius.small),
                            border = androidx.compose.foundation.BorderStroke(1.dp, PremiumTheme.colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(PremiumSpacing.md), verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                                Text("1 kW = 1,000 W     |     1 HP (mech.) = 745.7 W", style = PremiumTheme.typography.body, color = PremiumBrandColors.ElectricalBlue, fontWeight = FontWeight.Bold)
                                Text("1 BTU = 0.2931 Wh  |     1 BTU/h = 0.2931 W", style = PremiumTheme.typography.body, color = PremiumBrandColors.ElectricalBlue, fontWeight = FontWeight.Bold)
                                Text("1 kWh \u2248 3,412 BTU |     1 ton (refrig.) \u2248 3,517 W \u2248 12,000 BTU/h", style = PremiumTheme.typography.body, color = PremiumBrandColors.ElectricalBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text("Typical appliance wattages (estimates):", style = PremiumTheme.typography.title, color = PremiumTheme.colors.primaryText, fontWeight = FontWeight.Bold)
                        Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                            Text("HVAC A/C: 2,500\u201310,000 W   |   Window A/C: 1,500\u20135,000 W", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("Electric range: 2,000\u20135,000 W  |   Microwave: 750\u20131,500 W", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("Refrigerator: 500\u20131,000 W     |   Dishwasher: 1,200\u20132,000 W", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("Clothes dryer: 1,800\u20135,000 W |   Washing machine: 400\u20131,500 W", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("Coffee maker: 600\u20131,200 W     |   Toaster: 750\u20131,500 W", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("EV charger: 1,500\u201320,000 W   |   Water heater: 3,000\u20136,600 W", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("Water pump: 750\u20132,000 W      |   Hair dryer: 750\u20132,000 W", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("Desktop PC: 100\u2013250 W        |   Laptop: 35\u2013150 W", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("LED bulb: 3\u201325 W            |   Incandescent bulb: 15\u2013200 W", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("TV: 25\u2013500 W               |   Ceiling fan: 15\u2013200 W", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text("Portable heater: 750\u20132,000 W |   Clothes iron: 750\u20132,000 W", style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                        }
                        if (hw != null) {
                            val kwhDaily = hw * 1 / 1000.0
                            val kwhMonthly = kwhDaily * 30
                            Surface(
                                color = PremiumTheme.colors.softBlueSurface,
                                shape = RoundedCornerShape(PremiumRadius.small),
                                border = androidx.compose.foundation.BorderStroke(1.dp, PremiumTheme.colors.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Your input: ${format(hw)} W running 1 h/day = ${format(kwhDaily)} kWh/day, ${format(kwhMonthly)} kWh/month.", modifier = Modifier.padding(PremiumSpacing.md), style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    )
}

// ─── Wire Size ──────────────────────────────────────────────────────────────

@Composable
fun WireSizeScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val i = vm.wireCurrent.toDoubleOrNull(); val v = vm.wireVoltage.toDoubleOrNull()
    val d = vm.wireDistance.toDoubleOrNull(); val maxPct = vm.wireMaxDrop.toDoubleOrNull()
    val rho = if (vm.wireCopper) 0.0175 else 0.0283
    val mat = if (vm.wireCopper) "Cu" else "Al"
    val k = if (vm.wireSinglePhase) 2.0 else sqrt(3.0)
    val phase = if (vm.wireSinglePhase) "1\u03C6" else "3\u03C6"

    val standardSizes = listOf(1.0, 1.5, 2.5, 4.0, 6.0, 10.0, 16.0, 25.0, 35.0, 50.0, 70.0, 95.0, 120.0, 150.0, 185.0, 240.0, 300.0)
    val ampacity75C = mapOf(
        2.5 to 25.0, 4.0 to 35.0, 6.0 to 40.0, 10.0 to 55.0, 16.0 to 75.0,
        25.0 to 100.0, 35.0 to 125.0, 50.0 to 150.0, 70.0 to 195.0, 95.0 to 235.0,
        120.0 to 275.0, 150.0 to 315.0, 185.0 to 360.0, 240.0 to 425.0, 300.0 to 485.0
    )
    val tempCorrection = mapOf(
        25 to 1.05, 30 to 1.0, 35 to 0.94, 40 to 0.88, 45 to 0.82,
        50 to 0.75, 55 to 0.67, 60 to 0.58, 65 to 0.47, 70 to 0.35, 75 to 0.0
    )

    var resultText by remember { mutableStateOf("Enter all values") }
    var detailText by remember { mutableStateOf("") }
    var formulaText by remember { mutableStateOf<String?>(null) }
    var reasoning by remember { mutableStateOf("") }
    var statusLevel by remember { mutableStateOf<StatusLevel?>(null) }
    var statusText by remember { mutableStateOf("") }

    LaunchedEffect(i, v, d, maxPct, rho, k) {
        if (i == null || v == null || d == null || maxPct == null || maxPct <= 0 || v <= 0) {
            resultText = "Enter all values"; detailText = ""; formulaText = null; reasoning = ""
            statusLevel = null; statusText = ""
            return@LaunchedEffect
        }
        val vd = v * maxPct / 100.0
        val minArea = k * rho * i * d / vd
        val recommended = standardSizes.firstOrNull { it >= minArea } ?: standardSizes.last()
        val actualDrop = if (recommended > 0) k * rho * i * d / recommended else 0.0
        val actualPct = actualDrop / v * 100
        val cont125 = i * 1.25
        val ampRating = ampacity75C.entries.firstOrNull { it.key >= recommended }?.value ?: 0.0
        val tempFactor = tempCorrection.entries.firstOrNull { it.key >= 30 }?.value ?: 1.0
        val derated = ampRating * tempFactor
        resultText = "Min. required: ${format(minArea)} mm\u00B2"
        detailText = "Recommended: ${format(recommended)} mm\u00B2 $mat \u00b7 Est. drop: ${format(actualDrop)} V (${format(actualPct)}%)"
        formulaText = "A = k \u00d7 \u03C1 \u00d7 I \u00d7 L \u00f7 Vd\nA = ${format(k)} \u00d7 $rho \u00d7 ${format(i)} \u00d7 ${format(d)} \u00f7 ${format(vd)} = ${format(minArea)} mm\u00B2"
        val overloaded = i >= derated
        statusLevel = when {
            overloaded -> StatusLevel.ERROR
            actualPct > maxPct -> StatusLevel.WARNING
            else -> StatusLevel.PASS
        }
        statusText = when {
            overloaded -> "ALERT — Load exceeds conductor ampacity"
            actualPct > maxPct -> "WARNING — Drop exceeds ${format(maxPct)}% target"
            else -> "PASS — Ampacity & drop target met"
        }
        reasoning = buildString {
            append("NEC 310.16 75\u00B0C: ${format(recommended)} mm\u00B2 $mat = ${format(ampRating)} A\n")
            append("Continuous load (125%): ${format(cont125)} A. Derated at 30\u00B0C: ${format(derated)} A.\n")
            if (overloaded) append("\u26A0 LOAD EXCEEDS AMPACITY! Increase conductor size.\n")
            else append("\u2713 Ampacity sufficient (safety factor: ${format(derated / i)}\u00d7).\n")
            append("NEC 210.19(A) inf. note: Vd target \u2264${format(maxPct)}%. Actual: ${format(actualPct)}%.")
            if (actualPct > maxPct) append(" Consider larger conductor.")
        }
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Cable,
                title = "Wire Size",
                subtitle = "Min conductor CSA based on voltage drop.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.WIRE_SIZE.name, prefs) }
            ) {
                PremiumInput("Load current", vm.wireCurrent, { vm.wireCurrent = it }, "A")
                PremiumInput("System voltage", vm.wireVoltage, { vm.wireVoltage = it }, "V")
                PremiumInput("One-way distance", vm.wireDistance, { vm.wireDistance = it }, "m")
                PremiumInput("Max. drop %", vm.wireMaxDrop, { vm.wireMaxDrop = it }, "%")
                PhaseSelector(vm.wireSinglePhase) { vm.wireSinglePhase = it }
                MaterialSelector(vm.wireCopper) { vm.wireCopper = it }
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                if (statusLevel != null) {
                    StatusBadge(level = statusLevel!!, text = statusText)
                    Spacer(Modifier.height(PremiumSpacing.xs))
                }
                GlassResult(
                    title = "Recommended conductor",
                    value = resultText,
                    note = detailText,
                    reason = reasoning,
                    accent = when (statusLevel) {
                        StatusLevel.PASS -> PremiumBrandColors.SuccessGreen
                        StatusLevel.WARNING -> PremiumBrandColors.WarningAmber
                        StatusLevel.ERROR -> PremiumBrandColors.ErrorRed
                        else -> PremiumBrandColors.ElectricalBlue
                    }
                )
            }
        },
        formula = if (formulaText != null) {
            {
                FormulaPanel(
                    formula = "A = k \u00d7 \u03C1 \u00d7 I \u00d7 L \u00f7 Vd",
                    variables = listOf(
                        "k" to "Phase factor (2 for 1\u03C6, \u221A3 for 3\u03C6)",
                        "\u03C1" to "Resistivity (${if (vm.wireCopper) "0.0175 Cu" else "0.0283 Al"} \u03A9\u00b7mm\u00B2/m)",
                        "I" to "Current (${format(i ?: 0.0)} A)",
                        "L" to "Distance (${format(d ?: 0.0)} m)",
                        "Vd" to "Allowable drop (${format((v ?: 0.0) * (maxPct ?: 0.0) / 100.0)} V)"
                    ),
                    steps = listOf(formulaText!!),
                    explanation = "Conductor cross-sectional area calculation per NEC voltage drop guidelines."
                )
            }
        } else null
    )
}

// ─── Motor FLA ──────────────────────────────────────────────────────────────

@Composable
fun MotorScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val p = vm.motorPower.toDoubleOrNull(); val v = vm.motorVoltage.toDoubleOrNull()
    val eff = vm.motorEfficiency.toDoubleOrNull(); val pf = vm.motorPf.toDoubleOrNull()
    val k = if (vm.motorPhase) 1.0 else sqrt(3.0)
    val phase = if (vm.motorPhase) "1\u03C6" else "3\u03C6"

    val result = if (p != null && v != null && v > 0 && eff != null && pf != null && pf != 0.0) {
        val pWatts = if (vm.motorHpMode) p * 746.0 else p * 1000.0
        val effDec = eff / 100.0
        val flc = pWatts / (v * k * effDec * pf)
        val pKw = pWatts / 1000.0; val pHp = pWatts / 746.0
        "FLC: ${format(flc)} A\n${format(pKw)} kW / ${format(pHp)} HP"
    } else "Enter all values"

    val formula = if (p != null && v != null && v > 0 && eff != null && pf != null && pf != 0.0) {
        val pWatts = if (vm.motorHpMode) p * 746.0 else p * 1000.0
        val effDec = eff / 100.0; val flc = pWatts / (v * k * effDec * pf)
        "I = P \u00f7 (V \u00d7 k \u00d7 \u03B7 \u00d7 PF)\nI = ${format(pWatts)} \u00f7 (${format(v)} \u00d7 ${format(k)} \u00d7 ${format(effDec)} \u00d7 ${format(pf)}) = ${format(flc)} A"
    } else null

    val reason = if (result.startsWith("FLC")) {
        "Full-load current for $phase motor. NEC Table 430.248 (1\u03C6) / 430.250 (3\u03C6) provides standard FLC values. Always size branch conductors at 125% of FLC per NEC 430.22."
    } else ""

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.SettingsInputComponent,
                title = "Motor Calculator",
                subtitle = "Full-load current, HP/kW conversion.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.MOTOR.name, prefs) }
            ) {
                SegmentSelector(
                    options = listOf("HP", "kW"),
                    selectedIndex = if (vm.motorHpMode) 0 else 1,
                    onSelect = { vm.motorHpMode = (it == 0) }
                )
                PremiumInput("Motor power", vm.motorPower, { vm.motorPower = it }, if (vm.motorHpMode) "HP" else "kW")
                PremiumInput("System voltage", vm.motorVoltage, { vm.motorVoltage = it }, "V")
                PremiumInput("Efficiency", vm.motorEfficiency, { vm.motorEfficiency = it }, "%")
                PremiumInput("Power factor", vm.motorPf, { vm.motorPf = it }, "")
                PhaseSelector(vm.motorPhase) { vm.motorPhase = it }
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                GlassResult(
                    title = "Full-load current & rating",
                    value = result,
                    note = "FLC = P \u00f7 (V \u00d7 k \u00d7 \u03B7 \u00d7 PF)",
                    reason = reason,
                    accent = PremiumBrandColors.ElectricalBlue
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "I = P \u00f7 (V \u00d7 k \u00d7 \u03B7 \u00d7 PF)",
                    variables = listOf(
                        "I" to "Full-Load Current (Amperes)",
                        "P" to "Motor Power (Watts)",
                        "V" to "Voltage (Volts)",
                        "k" to "Phase factor (1 for 1\u03C6, \u221A3 for 3\u03C6)",
                        "\u03B7" to "Efficiency (decimal)",
                        "PF" to "Power factor"
                    ),
                    steps = listOf(formula),
                    explanation = "Full-load current calculation for $phase AC motors per NEC Chapter 430."
                )
            }
        } else null
    )
}

// ─── Unit Converter ─────────────────────────────────────────────────────────

data class ConverterCategory(val name: String, val units: List<String>, val convert: (Double, Int, Int) -> Double)

private val converterCategories = listOf(
    ConverterCategory("Power", listOf("W", "kW", "HP", "BTU/h")) { v, f, t ->
        val base = when (f) { 0 -> v; 1 -> v * 1000; 2 -> v * 746.0; 3 -> v * 0.293071; else -> v }
        when (t) { 0 -> base; 1 -> base / 1000; 2 -> base / 746.0; 3 -> base / 0.293071; else -> base }
    },
    ConverterCategory("Temperature", listOf("\u00B0C", "\u00B0F")) { v, f, t ->
        if (f == t) v else if (f == 0) v * 9.0 / 5.0 + 32 else (v - 32) * 5.0 / 9.0
    },
    ConverterCategory("Wire size", listOf("mm\u00B2", "AWG")) { v, f, t ->
        val m = mapOf(0.5 to 24.0, 0.75 to 22.0, 1.0 to 18.0, 1.5 to 16.0, 2.5 to 14.0, 4.0 to 12.0, 6.0 to 10.0, 10.0 to 8.0, 16.0 to 6.0, 25.0 to 4.0, 35.0 to 2.0, 50.0 to 1.0, 70.0 to 0.0, 95.0 to -1.0, 120.0 to -2.0, 150.0 to -3.0)
        val fmt = { awg: Double -> if (awg == 0.0) "1/0" else if (awg == -1.0) "2/0" else if (awg == -2.0) "3/0" else if (awg == -3.0) "4/0" else format(awg) }
        if (f == t) v else if (f == 0) (m.entries.minByOrNull { kotlin.math.abs(it.key - v) }?.value ?: 0.0) else (m.entries.minByOrNull { kotlin.math.abs(it.value - v) }?.key ?: 0.0)
    },
    ConverterCategory("Energy", listOf("J", "kWh", "cal")) { v, f, t ->
        val base = when (f) { 0 -> v; 1 -> v * 3_600_000; 2 -> v * 4.184; else -> v }
        when (t) { 0 -> base; 1 -> base / 3_600_000; 2 -> base / 4.184; else -> base }
    },
    ConverterCategory("Length", listOf("m", "ft", "in")) { v, f, t ->
        val base = when (f) { 0 -> v; 1 -> v * 0.3048; 2 -> v * 0.0254; else -> v }
        when (t) { 0 -> base; 1 -> base / 0.3048; 2 -> base / 0.0254; else -> base }
    }
)

@Composable
fun UnitConverterScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val cat = converterCategories.getOrNull(vm.converterCategory) ?: converterCategories.first()
    val value = vm.converterValue.toDoubleOrNull()

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.SwapHoriz,
                title = "Unit Converter",
                subtitle = "Electrical & physical conversions.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "SELECT CATEGORY & UNITS",
                action = { StarButton(Screen.UNIT_CONVERTER.name, prefs) }
            ) {
                Text("Category", style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.sm)) {
                    converterCategories.forEachIndexed { i, c ->
                        FilterChip(
                            selected = vm.converterCategory == i,
                            onClick = { vm.converterCategory = i; vm.converterFrom = 0; vm.converterTo = if (c.units.size > 1) 1 else 0 },
                            label = { Text(c.name, maxLines = 1) }
                        )
                    }
                }

                PremiumInput("Value", vm.converterValue, { vm.converterValue = it }, cat.units.getOrElse(vm.converterFrom) { "" })

                Text("From Unit", style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                    cat.units.forEachIndexed { i, unit ->
                        FilterChip(selected = vm.converterFrom == i, onClick = { vm.converterFrom = i }, label = { Text(unit) })
                    }
                }

                Text("To Unit", style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                    cat.units.forEachIndexed { i, unit ->
                        FilterChip(selected = vm.converterTo == i, onClick = { vm.converterTo = i }, label = { Text(unit) })
                    }
                }
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                val result = if (value != null) {
                    val converted = cat.convert(value, vm.converterFrom, vm.converterTo)
                    "${format(value)} ${cat.units.getOrElse(vm.converterFrom) { "" }} = ${format(converted)} ${cat.units.getOrElse(vm.converterTo) { "" }}"
                } else "Enter a value to convert"

                GlassResult(
                    title = "Conversion result",
                    value = result,
                    note = cat.name,
                    accent = PremiumBrandColors.ElectricalBlue
                )
            }
        }
    )
}

// ─── EV Charger Load ────────────────────────────────────────────────────────

@Composable
fun EvChargerScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val amps = vm.evAmps.toDoubleOrNull(); val voltage = vm.evVoltage.toDoubleOrNull()
    val phases = vm.evPhases.toIntOrNull(); val hours = vm.evHours.toDoubleOrNull()
    val batteryKwh = vm.evBatteryKwh.toDoubleOrNull()
    val k = if (phases != null && phases == 3) sqrt(3.0) else 1.0

    val powerKw = if (amps != null && voltage != null) amps * voltage * k / 1000.0 else null
    val energyKwh = if (powerKw != null && hours != null) powerKw * hours else null
    val timeToFullHrs = if (energyKwh != null && batteryKwh != null && energyKwh > 0) batteryKwh / energyKwh else null

    val resultText = if (powerKw != null) "${format(powerKw)} kW" else "Enter values"
    val contLoad125 = if (amps != null) amps * 1.25 else null
    val detailText = buildString {
        if (energyKwh != null) append("${format(energyKwh)} kWh/session")
        if (timeToFullHrs != null) append(" \u00b7 ${format(timeToFullHrs)} hrs to full")
        if (contLoad125 != null) append(" \u00b7 Breaker: ${format(contLoad125)} A (125%)")
    }

    val formula = if (powerKw != null) {
        "P = V \u00d7 I \u00d7 k \u00f7 1000\nP = ${format(voltage!!)} \u00d7 ${format(amps!!)} \u00d7 ${format(k)} \u00f7 1000 = ${format(powerKw)} kW"
    } else null

    val reasoning = if (contLoad125 != null) {
        "NEC 625.42: EVSE is a continuous load. Branch circuit = ${format(contLoad125)} A (125% of ${format(amps!!)} A). Standard breaker: next size up ${(Math.ceil(contLoad125 / 5) * 5).toInt()} A."
    } else "NEC 625.42 requires EVSE to be considered a continuous load (125% derating)."

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.ElectricCar,
                title = "EV Charger",
                subtitle = "EVSE load, energy, and charge time. Per NEC 625.42.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.EV_CHARGER.name, prefs) }
            ) {
                PremiumInput("Charger rating", vm.evAmps, { vm.evAmps = it }, "A")
                PremiumInput("Supply voltage", vm.evVoltage, { vm.evVoltage = it }, "V")
                SegmentSelector(
                    options = listOf("1\u03C6", "3\u03C6"),
                    selectedIndex = if (vm.evPhases == "3") 1 else 0,
                    onSelect = { vm.evPhases = if (it == 1) "3" else "1" }
                )
                PremiumInput("Charge time", vm.evHours, { vm.evHours = it }, "h/day")
                PremiumInput("Battery capacity", vm.evBatteryKwh, { vm.evBatteryKwh = it }, "kWh")
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                GlassResult(
                    title = "Charging power",
                    value = resultText,
                    note = detailText,
                    reason = reasoning,
                    accent = PremiumBrandColors.ElectricalBlue
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "P = V \u00d7 I \u00d7 k \u00f7 1000",
                    variables = listOf(
                        "P" to "Power (kW)",
                        "V" to "Voltage (Volts)",
                        "I" to "Current (Amperes)",
                        "k" to "Phase factor (1 for 1\u03C6, \u221A3 for 3\u03C6)"
                    ),
                    steps = listOf(formula),
                    explanation = "EVSE continuous load power and charging time calculation per NEC 625.42."
                )
            }
        } else null
    )
}

// ─── Solar PV ───────────────────────────────────────────────────────────────

@Composable
fun SolarPvScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val wattage = vm.solarWattage.toDoubleOrNull(); val panels = vm.solarPanels.toIntOrNull()
    val voc = vm.solarVoc.toDoubleOrNull(); val vmp = vm.solarVmp.toDoubleOrNull()
    val tempCoef = vm.solarVocTemp.toDoubleOrNull(); val minTemp = vm.solarMinTemp.toDoubleOrNull()

    val totalKw = if (wattage != null && panels != null) wattage * panels / 1000.0 else null
    val maxVoc = if (voc != null && tempCoef != null && minTemp != null) {
        voc * (1 + tempCoef / 100.0 * (25 - minTemp))
    } else null
    val stringCount = if (vmp != null) {
        val invV = vm.solarInverterV.toDoubleOrNull()
        if (invV != null && invV > 0 && panels != null && panels > 0) {
            val perString = (invV / vmp).toInt().coerceAtLeast(1)
            val strings = (panels + perString - 1) / perString
            Pair(perString, strings)
        } else null
    } else null

    val resultText = if (totalKw != null) "${format(totalKw)} kW" else "Enter all values"
    val nec6908 = if (totalKw != null) {
        val contCurrent = totalKw * 1000 / 240.0 * 1.25
        "NEC 690.8 min conductor: ${format(contCurrent)} A @ 125%"
    } else null
    val detailText = buildString {
        if (maxVoc != null) append("Max Voc: ${format(maxVoc)} V")
        if (totalKw != null && panels != null) append(" \u00b7 ${panels} panels")
        if (stringCount != null) append(" \u00b7 ${stringCount.first}/string, ${stringCount.second} strings")
        if (nec6908 != null) append(" | $nec6908")
    }

    val formula = if (totalKw != null && maxVoc != null) {
        "Ptotal = ${format(wattage!!)} \u00d7 $panels = ${format(totalKw * 1000)} W (${format(totalKw)} kW)\nVoc_max = ${format(voc!!)} \u00d7 (1 + ${format(tempCoef!!)}\u00d7(25 - ${format(minTemp!!)})) = ${format(maxVoc)} V"
    } else null

    val reasoning = buildString {
        if (maxVoc != null) {
            append("NEC 690.7: Max Voc = ${format(maxVoc)} V. ")
            if (maxVoc > 600) append("\u26A0 Exceeds 600V common limit.")
            else append("\u2713 Within 600V limit.")
        }
        if (stringCount != null) append(" String sizing: ${stringCount.first} panels/string, ${stringCount.second} strings.")
        if (nec6908 != null) append(" | $nec6908")
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.SolarPower,
                title = "Solar PV",
                subtitle = "Array sizing per NEC 690.7 & 690.8.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.SOLAR_PV.name, prefs) }
            ) {
                PremiumInput("Panel wattage", vm.solarWattage, { vm.solarWattage = it }, "W")
                PremiumInput("Number of panels", vm.solarPanels, { vm.solarPanels = it }, "")
                PremiumInput("Voc (open-circuit)", vm.solarVoc, { vm.solarVoc = it }, "V")
                PremiumInput("Vmp (max power)", vm.solarVmp, { vm.solarVmp = it }, "V")
                PremiumInput("Inverter max input V", vm.solarInverterV, { vm.solarInverterV = it }, "V")
                PremiumInput("Voc temp coefficient", vm.solarVocTemp, { vm.solarVocTemp = it }, "%/\u00B0C")
                PremiumInput("Min. ambient temp", vm.solarMinTemp, { vm.solarMinTemp = it }, "\u00B0C")
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                GlassResult(
                    title = "Array size & voltage",
                    value = resultText,
                    note = detailText,
                    reason = reasoning.ifEmpty { "NEC 690.7 requires voltage correction for min temperature. NEC 690.8 requires 125% continuous current rating." },
                    accent = PremiumBrandColors.ElectricalBlue
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "Ptotal = W \u00d7 N  |  Voc_max = Voc \u00d7 [1 + \u03B2 \u00d7 (25 - Tmin)]",
                    variables = listOf(
                        "Ptotal" to "Total array power",
                        "Voc_max" to "Temperature-corrected Voc",
                        "N" to "Panel count",
                        "\u03B2" to "Temp coefficient"
                    ),
                    steps = listOf(formula),
                    explanation = "Solar PV string and array sizing per NEC 690.7 temperature correction guidelines."
                )
            }
        } else null
    )
}

// ─── Cable Tray Fill ────────────────────────────────────────────────────────

// ─── Cable Tray ─────────────────────────────────────────────────────────────

@Composable
fun CableTrayScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val w = vm.trayWidth.toDoubleOrNull(); val depth = vm.trayDepth.toDoubleOrNull()
    val count = vm.cableCount.toIntOrNull(); val dia = vm.cableDiameter.toDoubleOrNull().let { if (it != null && it > 0) it else null }

    val trayArea = if (w != null && depth != null) w * depth / 100.0 else null
    val cableArea = if (count != null && dia != null) count * Math.PI * (dia / 2.0).pow(2) / 100.0 else null
    val fill = if (trayArea != null && cableArea != null && trayArea > 0) cableArea / trayArea * 100 else null

    val fillLimit50 = fill != null && fill <= 50; val fillLimit40 = fill != null && fill <= 40
    val resultText = if (fill != null) "${format(fill)}% fill" else "Enter values"
    val detailText = buildString {
        if (cableArea != null) append("Cable area: ${format(cableArea)} cm\u00B2")
        if (trayArea != null) append(" \u00b7 Tray area: ${format(trayArea)} cm\u00B2")
    }

    val formula = if (fill != null) {
        "Fill = (N \u00d7 \u03C0 \u00d7 r\u00B2) \u00f7 (W \u00d7 D) \u00d7 100%\nFill = ($count \u00d7 3.142 \u00d7 ${format(dia!! / 2)}\u00B2) \u00f7 (${format(w!!)} \u00d7 ${format(depth!!)}) \u00d7 100 = ${format(fill)}%"
    } else null

    val necLimit = when {
        fill == null -> ""
        fillLimit40 -> "\u2713 NEC 392.22(A)(1): Within 40% limit (multi-conductor cables > 4/0)."
        fillLimit50 -> "\u2713 NEC 392.22(C): Within 50% limit (multi-conductor \u22644/0 or mixed)."
        else -> "\u26A0 EXCEEDS 50% fill limit. NEC 392.22 requires reduction or larger tray."
    }

    val statusLevel = when {
        fill == null -> null
        fill <= 50 -> StatusLevel.PASS
        else -> StatusLevel.ERROR
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.ViewInAr,
                title = "Cable Tray",
                subtitle = "Fill percentage per NEC 392.22.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.CABLE_TRAY.name, prefs) }
            ) {
                PremiumInput("Tray width", vm.trayWidth, { vm.trayWidth = it }, "mm")
                PremiumInput("Tray depth", vm.trayDepth, { vm.trayDepth = it }, "mm")
                PremiumInput("Number of cables", vm.cableCount, { vm.cableCount = it }, "")
                PremiumInput("Cable diameter", vm.cableDiameter, { vm.cableDiameter = it }, "mm")
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                if (statusLevel != null) {
                    StatusBadge(
                        level = statusLevel,
                        text = if (statusLevel == StatusLevel.PASS) "PASS — Within NEC limit" else "ALERT — Exceeds 50% fill limit"
                    )
                    Spacer(Modifier.height(PremiumSpacing.xs))
                }
                GlassResult(
                    title = "Cable tray fill",
                    value = resultText,
                    note = detailText,
                    reason = necLimit,
                    accent = if (statusLevel == StatusLevel.ERROR) PremiumBrandColors.ErrorRed else PremiumBrandColors.ElectricalBlue
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "Fill = (N \u00d7 \u03C0 \u00d7 r\u00B2) \u00f7 (W \u00d7 D) \u00d7 100%",
                    variables = listOf(
                        "N" to "Number of cables",
                        "r" to "Cable radius (mm)",
                        "W" to "Tray width (mm)",
                        "D" to "Tray depth (mm)"
                    ),
                    steps = listOf(formula),
                    explanation = "Cable tray volume fill calculation per NEC 392.22 guidelines."
                )
            }
        } else null,
        visualization = if (fill != null) {
            {
                VisualFillBar(fill.toFloat(), 50f, "Tray fill vs 50% NEC limit")
            }
        } else null
    )
}

// ─── Power Factor Correction ────────────────────────────────────────────────

@Composable
fun PfcScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val loadKw = vm.pfcLoadKw.toDoubleOrNull(); val v = vm.pfcVoltage.toDoubleOrNull()
    val pfCur = vm.pfcPfCurrent.toDoubleOrNull(); val pfTgt = vm.pfcPfTarget.toDoubleOrNull()
    val k = if (vm.pfcPhase) 1.0 else sqrt(3.0)
    val phase = if (vm.pfcPhase) "1\u03C6" else "3\u03C6"

    val qcKvar = if (loadKw != null && pfCur != null && pfTgt != null && pfCur != 0.0 && pfCur < pfTgt) {
        val phi1 = Math.acos(pfCur); val phi2 = Math.acos(pfTgt)
        loadKw * (Math.tan(phi1) - Math.tan(phi2))
    } else null

    val newCurrent = if (qcKvar != null && v != null && v > 0) {
        val apparentNew = loadKw!! / pfTgt!! * 1000
        apparentNew / (v * k)
    } else null

    val stdBanks = listOf(5.0, 10.0, 15.0, 20.0, 25.0, 30.0, 40.0, 50.0, 60.0, 75.0, 100.0, 150.0, 200.0, 300.0)
    val recommendedBank = if (qcKvar != null) stdBanks.firstOrNull { it >= qcKvar } ?: stdBanks.last() else null

    val resultText = if (qcKvar != null) "${format(qcKvar)} kVAR" else "Enter values"
    val detailText = buildString {
        if (recommendedBank != null) append("Std. bank: ${format(recommendedBank)} kVAR")
        if (newCurrent != null) append(" \u00b7 New FLC: ${format(newCurrent)} A")
        append(" \u00b7 PF: ${format(pfCur!!)} \u2192 ${format(pfTgt!!)}")
    }

    val formula = if (qcKvar != null) {
        "Qc = P \u00d7 (tan(\u03C6\u2081) - tan(\u03C6\u2082))\nQc = ${format(loadKw!!)} \u00d7 (tan(${format(kotlin.math.acos(pfCur!!))}) - tan(${format(kotlin.math.acos(pfTgt!!))})) = ${format(qcKvar)} kVAR"
    } else null

    val reasoning = if (qcKvar != null && recommendedBank != null) {
        "NEC 460: Capacitors sized for PF correction. Required: ${format(qcKvar)} kVAR. Standard bank: ${format(recommendedBank)} kVAR (nearest standard size). PF improved from ${format(pfCur!!)} to ${format(pfTgt!!)}. Verify harmonic content before installation — add detuning reactors if THD > 5%."
    } else ""

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.BatteryChargingFull,
                title = "PFC",
                subtitle = "Required capacitor bank size per NEC 460.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.PFC.name, prefs) }
            ) {
                PremiumInput("Load power", vm.pfcLoadKw, { vm.pfcLoadKw = it }, "kW")
                PremiumInput("System voltage", vm.pfcVoltage, { vm.pfcVoltage = it }, "V")
                PremiumInput("Current PF", vm.pfcPfCurrent, { vm.pfcPfCurrent = it }, "")
                PremiumInput("Target PF", vm.pfcPfTarget, { vm.pfcPfTarget = it }, "")
                PhaseSelector(vm.pfcPhase) { vm.pfcPhase = it }
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                GlassResult(
                    title = "Required correction",
                    value = resultText,
                    note = detailText,
                    reason = reasoning.ifEmpty { "Power factor correction reduces reactive current, lowers losses, and may avoid utility penalties. Standard capacitor banks come in discrete sizes." },
                    accent = PremiumBrandColors.ElectricalBlue
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "Qc = P \u00d7 (tan \u03C6\u2081 - tan \u03C6\u2082)",
                    variables = listOf(
                        "Qc" to "Required kVAR",
                        "P" to "Active load power (kW)",
                        "\u03C6\u2081" to "Current PF angle",
                        "\u03C6\u2082" to "Target PF angle"
                    ),
                    steps = listOf(formula),
                    explanation = "Power factor correction capacitor bank sizing per NEC 460 guidelines."
                )
            }
        } else null
    )
}

// ─── Settings ───────────────────────────────────────────────────────────────

@Composable
fun SettingsScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var showAbout by remember { mutableStateOf(false) }
    var showLicenses by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Settings", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        ListItem(headlineContent = { Text("About App") }, supportingContent = { Text("Learn more about Electrical Calculator Pro") }, modifier = Modifier.clickable { showAbout = true })
        ListItem(headlineContent = { Text("App Version") }, supportingContent = { Text("1.2.1") })
        ListItem(headlineContent = { Text("Rate Us") }, supportingContent = { Text("Leave a review on Google Play") }, modifier = Modifier.clickable { rateApp(context) })
        ListItem(headlineContent = { Text("Share App") }, supportingContent = { Text("Tell others about Electrical Calculator Pro") }, modifier = Modifier.clickable { shareApp(context) })
        ListItem(headlineContent = { Text("More Apps") }, supportingContent = { Text("See more from MNC Developer") }, modifier = Modifier.clickable { moreApps(context) })
        HorizontalDivider(Modifier.padding(vertical = 4.dp))
        ListItem(headlineContent = { Text("Open Source Licenses") }, supportingContent = { Text("View third-party licenses") }, modifier = Modifier.clickable { showLicenses = true })
    }

    if (showAbout) AboutDialog(onDismiss = { showAbout = false })
    if (showLicenses) AlertDialog(onDismissRequest = { showLicenses = false }, title = { Text("Open Source Licenses") }, text = { Text("This application uses the following open source libraries:\n\n\u2022 Jetpack Compose \u2014 Apache 2.0\n\u2022 Material3 \u2014 Apache 2.0\n\u2022 Kotlin Coroutines \u2014 Apache 2.0\n\u2022 AndroidX DataStore \u2014 Apache 2.0\n\u2022 Google Play Review \u2014 Google Play TOS") }, confirmButton = { TextButton(onClick = { showLicenses = false }) { Text("OK") } })
}

private fun rateApp(context: android.content.Context) {
    try {
        val manager = ReviewManagerFactory.create(context)
        manager.requestReviewFlow().addOnCompleteListener { task ->
            if (task.isSuccessful) manager.launchReviewFlow(context as Activity, task.result)
            else openPlayStore(context)
        }
    } catch (_: Exception) { openPlayStore(context) }
}

private fun openPlayStore(context: android.content.Context) {
    context.startActivity(Intent(Intent.ACTION_VIEW).apply { data = Uri.parse("https://play.google.com/store/apps/details?id=com.mncdev.electricalcalculatorpro") })
}

private fun shareApp(context: android.content.Context) {
    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "Check out Electrical Calculator Pro \u2014 professional electrical calculator for Android!\nhttps://play.google.com/store/apps/details?id=com.mncdev.electricalcalculatorpro") }, "Share Electrical Calculator Pro"))
}

private fun moreApps(context: android.content.Context) {
    context.startActivity(Intent(Intent.ACTION_VIEW).apply { data = Uri.parse("https://play.google.com/store/apps/dev?id=6332864007738524197") })
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(R.drawable.ic_logo), "Electrical Calculator Pro", modifier = Modifier.size(48.dp), tint = Color.Unspecified) },
        title = { Text("Electrical Calculator Pro", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Developed by MNC Developer", fontWeight = FontWeight.SemiBold)
                Text("Electrical Calculator Pro is a professional-grade electrical engineering toolkit designed for electricians, technicians, students, and engineers. Built offline-first with modern engineering calculations for fast, reliable performance in the field.", style = MaterialTheme.typography.bodyMedium)
                Text("Version 1.1.1", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("\u00A9 2026 MNC Developer. All rights reserved.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Website: https://www.mncdeveloper.site/", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { /* TODO: open website */ })
                Text("Email: techmith99@gmail.com", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable { /* TODO: open email */ })
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

// ─── Conduit Fill ──────────────────────────────────────────────────────────

@Composable
fun ConduitFillScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val conduitNames = listOf("EMT", "PVC-40", "PVC-80", "RMC")
    val tradeSizes = listOf("1/2\"", "3/4\"", "1\"", "1-1/4\"", "1-1/2\"", "2\"", "2-1/2\"", "3\"", "3-1/2\"", "4\"")
    val awgSizes = listOf("14 AWG", "12 AWG", "10 AWG", "8 AWG", "6 AWG", "4 AWG", "3 AWG", "2 AWG", "1 AWG", "1/0", "2/0", "3/0", "4/0", "250 kcmil", "300 kcmil", "350 kcmil", "400 kcmil", "500 kcmil")
    val thhnAreas = listOf(0.0097, 0.0133, 0.0211, 0.0366, 0.0507, 0.0824, 0.0973, 0.1186, 0.1562, 0.2055, 0.2582, 0.3237, 0.4096, 0.5337, 0.6269, 0.7208, 0.8146, 0.9998)
    val xhhwAreas = listOf(0.0129, 0.0172, 0.0268, 0.0437, 0.0656, 0.0949, 0.1109, 0.1333, 0.1746, 0.2272, 0.2834, 0.3525, 0.4433, 0.5727, 0.6703, 0.7690, 0.8672, 1.0612)
    val conduitAreas = mapOf(
        0 to listOf(0.304, 0.533, 0.864, 1.496, 2.036, 3.356, 5.451, 8.846, 11.091, 14.254),
        1 to listOf(0.333, 0.577, 1.000, 1.692, 2.145, 3.606, 5.730, 9.330, 11.750, 15.280),
        2 to listOf(0.291, 0.505, 0.889, 1.526, 1.941, 3.288, 5.261, 8.560, 10.760, 14.110),
        3 to listOf(0.254, 0.447, 0.794, 1.381, 1.762, 2.999, 4.828, 7.907, 9.928, 12.954)
    )

    val n = vm.conduitWires.toIntOrNull()
    val idx = vm.conduitAwg
    val ct = vm.conduitType
    val cs = vm.conduitSize
    val area = if (vm.conduitIsThhn) thhnAreas else xhhwAreas
    val wireArea = if (idx < area.size) area[idx] else 0.0
    val conduitAreaMax = conduitAreas[ct]?.getOrNull(cs) ?: 0.0
    val fillPct = if (n != null && n > 0 && wireArea > 0 && conduitAreaMax > 0) n * wireArea / conduitAreaMax else null
    val limit = when { n == null -> null; n >= 3 -> 0.40; n == 2 -> 0.31; else -> 0.53 }
    val isOverfill = fillPct != null && limit != null && fillPct > limit
    val status = if (fillPct != null && limit != null) { if (!isOverfill) "\u2713 Within limit" else "\u26A0 OVERFILLED" } else ""
    val fillStr = if (fillPct != null) "${format(fillPct * 100)}%" else ""
    val limitStr = if (limit != null) "Limit: ${format(limit * 100)}%" else ""

    val statusLevel = when {
        fillPct == null -> null
        !isOverfill -> StatusLevel.PASS
        else -> StatusLevel.ERROR
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Build,
                title = "Conduit Fill",
                subtitle = "NEC Chapter 9 \u2014 Conduit & wire area fill.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.CONDUIT_FILL.name, prefs) }
            ) {
                Text("Conduit type", style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    conduitNames.forEachIndexed { i, name ->
                        FilterChip(selected = vm.conduitType == i, onClick = { vm.conduitType = i }, label = { Text(name) })
                    }
                }

                Text("Wire insulation", style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChip(selected = vm.conduitIsThhn, onClick = { vm.conduitIsThhn = true }, label = { Text("THHN") })
                    FilterChip(selected = !vm.conduitIsThhn, onClick = { vm.conduitIsThhn = false }, label = { Text("XHHW") })
                }

                Text("Trade size", style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tradeSizes.forEachIndexed { i, s ->
                        FilterChip(selected = vm.conduitSize == i, onClick = { vm.conduitSize = i }, label = { Text(s) })
                    }
                }

                PremiumInput("Number of conductors", vm.conduitWires, { vm.conduitWires = it }, "")

                Text("Conductor size", style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    awgSizes.forEachIndexed { i, s ->
                        FilterChip(selected = vm.conduitAwg == i, onClick = { vm.conduitAwg = i }, label = { Text(s) })
                    }
                }
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                if (statusLevel != null) {
                    StatusBadge(
                        level = statusLevel,
                        text = if (statusLevel == StatusLevel.PASS) "PASS — Within NEC limit" else "ALERT — Conduit overfilled"
                    )
                    Spacer(Modifier.height(PremiumSpacing.xs))
                }
                GlassResult(
                    title = "Conduit fill",
                    value = fillStr.ifEmpty { "Enter values" },
                    note = status,
                    reason = "NEC Ch. 9 Table 1: $limitStr. Wire area: ${format(wireArea)} in\u00B2, Conduit: ${format(conduitAreaMax)} in\u00B2.",
                    accent = if (isOverfill) PremiumBrandColors.ErrorRed else PremiumBrandColors.ElectricalBlue
                )
            }
        },
        visualization = if (fillPct != null && limit != null) {
            {
                VisualFillBar(fillPct.toFloat() * 100, limit.toFloat() * 100, "Conduit fill vs NEC limit")
            }
        } else null
    )
}

// ─── Transformer ───────────────────────────────────────────────────────────

@Composable
fun TransformerScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val kva = vm.xfmrKva.toDoubleOrNull(); val priV = vm.xfmrPriV.toDoubleOrNull(); val secV = vm.xfmrSecV.toDoubleOrNull()
    val imp = vm.xfmrImp.toDoubleOrNull(); val is1ph = vm.xfmrPhase
    val k = if (is1ph) 1.0 else sqrt(3.0)
    val pfName = if (is1ph) "1\u03C6" else "3\u03C6"
    val priI = if (kva != null && priV != null && priV > 0) kva * 1000 / (priV * k) else null
    val secI = if (kva != null && secV != null && secV > 0) kva * 1000 / (secV * k) else null
    val scI = if (secI != null && imp != null && imp > 0) secI / (imp / 100) else null
    val formulaP = if (priI != null) "I_pri = kVA \u00d7 1000 \u00f7 (V_pri \u00d7 k)\nI_pri = ${format(kva!!)} \u00d7 1000 \u00f7 (${format(priV!!)} \u00d7 ${format(k)}) = ${format(priI)} A" else null
    val detail = buildString {
        if (secI != null) append("Sec: ${format(secI)} A")
        if (scI != null) append(" \u00b7 SC: ${format(scI)} A @ ${format(imp!!)}% Z")
    }
    val reason = "NEC 450.3: transformer protection. Primary OCPD at 125% (or next size). Secondary protection per Sec. 450.3(B). Fault current: I_sc = I_FLC \u00f7 (%Z/100)."

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Transform,
                title = "Transformer",
                subtitle = "kVA sizing, pri/sec current, fault current.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.TRANSFORMER.name, prefs) }
            ) {
                PhaseSelector(vm.xfmrPhase) { vm.xfmrPhase = it }
                PremiumInput("kVA rating", vm.xfmrKva, { vm.xfmrKva = it }, "kVA")
                PremiumInput("Primary voltage", vm.xfmrPriV, { vm.xfmrPriV = it }, "V")
                PremiumInput("Secondary voltage", vm.xfmrSecV, { vm.xfmrSecV = it }, "V")
                PremiumInput("Impedance", vm.xfmrImp, { vm.xfmrImp = it }, "%Z")
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                GlassResult(
                    title = "$pfName transformer ratings",
                    value = "Pri: ${format(priI ?: 0.0)} A  /  Sec: ${format(secI ?: 0.0)} A",
                    note = detail,
                    reason = reason,
                    accent = PremiumBrandColors.ElectricalBlue
                )
            }
        },
        formula = if (formulaP != null) {
            {
                FormulaPanel(
                    formula = "I = kVA \u00d7 1000 \u00f7 (V \u00d7 k)",
                    variables = listOf(
                        "I" to "Full-Load Current",
                        "kVA" to "Transformer rating",
                        "V" to "Voltage",
                        "k" to "Phase factor (1 for 1\u03C6, \u221A3 for 3\u03C6)"
                    ),
                    steps = listOf(formulaP),
                    explanation = "Transformer primary/secondary FLC and available short-circuit current calculation per NEC 450.3."
                )
            }
        } else null
    )
}

// ─── Grounding ─────────────────────────────────────────────────────────────

@Composable
fun GroundingScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val serviceAmp = vm.groundServiceSize.toDoubleOrNull()
    val ocpdAmp = vm.groundOcpd.toDoubleOrNull()
    val gecSize = when { serviceAmp == null -> null; serviceAmp <= 100 -> 8; serviceAmp <= 150 -> 6; serviceAmp <= 200 -> 4; serviceAmp <= 300 -> 2; serviceAmp <= 400 -> 1; serviceAmp <= 500 -> 0; else -> 3 }
    val gecStr = if (gecSize != null) awgLabel(gecSize) else ""
    val egcSize = when { ocpdAmp == null -> null; ocpdAmp <= 15 -> 14; ocpdAmp <= 20 -> 12; ocpdAmp <= 30 -> 10; ocpdAmp <= 40 -> 10; ocpdAmp <= 60 -> 10; ocpdAmp <= 100 -> 8; ocpdAmp <= 200 -> 6; ocpdAmp <= 300 -> 4; ocpdAmp <= 400 -> 3; ocpdAmp <= 500 -> 2; ocpdAmp <= 600 -> 1; ocpdAmp <= 800 -> 0; ocpdAmp <= 1000 -> 3; else -> 4 }
    val egcStrBuilder = if (egcSize != null) awgLabel(egcSize) else ""

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.OfflineBolt,
                title = "Grounding",
                subtitle = "GEC per NEC 250.66, EGC per NEC 250.122.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.GROUNDING.name, prefs) }
            ) {
                PremiumInput("Service rating", vm.groundServiceSize, { vm.groundServiceSize = it }, "A")
                PremiumInput("OCPD rating", vm.groundOcpd, { vm.groundOcpd = it }, "A")
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                GlassResult(
                    title = "Grounding Electrode Conductor (GEC)",
                    value = "GEC size: $gecStr",
                    note = "Based on service entrance size (${vm.groundServiceSize} A)",
                    reason = "NEC 250.66: Grounding electrode conductor sized by largest service-entrance conductor.",
                    accent = PremiumBrandColors.ElectricalBlue
                )
                Spacer(Modifier.height(PremiumSpacing.sm))
                GlassResult(
                    title = "Equipment Grounding Conductor (EGC)",
                    value = "EGC size: $egcStrBuilder",
                    note = "Based on main OCPD rating (${vm.groundOcpd} A)",
                    reason = "NEC 250.122: Equipment grounding conductor sized by overcurrent device rating.",
                    accent = PremiumBrandColors.ElectricalBlue
                )
            }
        }
    )
}

// ─── Short-Circuit ─────────────────────────────────────────────────────────

@Composable
fun ShortCircuitScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val kva = vm.scXfmrKva.toDoubleOrNull(); val secV = vm.scSecV.toDoubleOrNull(); val imp = vm.scImp.toDoubleOrNull()
    val k = if (vm.scPhase) 1.0 else sqrt(3.0)
    val flc = if (kva != null && secV != null && secV > 0) kva * 1000 / (secV * k) else null
    val scAtXfmr = if (flc != null && imp != null && imp > 0) flc / (imp / 100) else null
    val condImp = listOf(1.98, 1.24, 0.78, 0.49, 0.31, 0.20, 0.13, 0.10, 0.08, 0.06)
    val d = vm.scDistance.toDoubleOrNull()
    val z = if (vm.scConductor < condImp.size) condImp[vm.scConductor] else 0.0
    val zTotal = if (d != null && d > 0) z * d / 1000.0 else 0.0
    val scAtPanel = if (scAtXfmr != null && zTotal > 0) scAtXfmr * secV!! / (zTotal * scAtXfmr / 1000 + secV) else null

    val detail = buildString {
        if (scAtXfmr != null) append("At xfmr: ${format(scAtXfmr)} A")
        if (scAtPanel != null) append(" \u00b7 At panel: ${format(scAtPanel)} A")
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Bolt,
                title = "Short-Circuit",
                subtitle = "Available fault current per NEC 110.24.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.SHORT_CIRCUIT.name, prefs) }
            ) {
                PhaseSelector(vm.scPhase) { vm.scPhase = it }
                PremiumInput("Transformer kVA", vm.scXfmrKva, { vm.scXfmrKva = it }, "kVA")
                PremiumInput("Secondary V", vm.scSecV, { vm.scSecV = it }, "V")
                PremiumInput("Impedance", vm.scImp, { vm.scImp = it }, "%Z")
                PremiumInput("Distance to panel", vm.scDistance, { vm.scDistance = it }, "ft")
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                GlassResult(
                    title = "Fault Current at Transformer Terminals",
                    value = if (scAtXfmr != null) "${format(scAtXfmr)} A" else "Enter values",
                    note = if (flc != null) "Secondary FLC: ${format(flc)} A @ ${format(imp ?: 0.0)}% Z" else "Point-to-point fault current calculation",
                    reason = "NEC 110.24 requires field marking of available fault current. For service equipment, label must be legible and durable.",
                    accent = PremiumBrandColors.ElectricalBlue
                )
                if (scAtPanel != null) {
                    Spacer(Modifier.height(PremiumSpacing.sm))
                    GlassResult(
                        title = "Available Fault Current at Main Panel",
                        value = "${format(scAtPanel)} A",
                        note = "Feeder distance: ${format(d ?: 0.0)} ft",
                        reason = "Point-to-point fault calculation incorporating conductor impedance.",
                        accent = PremiumBrandColors.ElectricalBlue
                    )
                }
            }
        },
        formula = if (scAtXfmr != null) {
            {
                FormulaPanel(
                    formula = "I_sc_xfmr = I_FLC \u00f7 (%Z/100)",
                    variables = listOf(
                        "I_sc_xfmr" to "Fault current at transformer",
                        "I_FLC" to "Secondary full-load current (${format(flc ?: 0.0)} A)",
                        "%Z" to "Transformer impedance (${format(imp ?: 0.0)}%)"
                    ),
                    steps = listOfNotNull(
                        "I_sc_xfmr = ${format(scAtXfmr)} A",
                        if (scAtPanel != null) "I_sc_panel = ${format(scAtPanel)} A" else null
                    ),
                    explanation = "Point-to-point available short-circuit current calculation per NEC 110.24."
                )
            }
        } else null
    )
}

// ─── Service / Panel Load (NEC 220.82) ─────────────────────────────────────

@Composable
fun ServiceLoadScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val sqft = vm.slSqft.toDoubleOrNull(); val range = vm.slRangeKw.toDoubleOrNull()
    val dryer = vm.slDryerKw.toDoubleOrNull(); val ac = vm.slAcTons.toDoubleOrNull()
    val heat = vm.slHeatKw.toDoubleOrNull()

    val genLighting = if (sqft != null) sqft * 3.0 else null
    val smallAppliance = if (vm.slSmallAppliance) 1500.0 * 2 else 0.0
    val laundry = if (vm.slLaundry) 1500.0 else 0.0
    val totalGen = listOfNotNull(genLighting, smallAppliance, laundry).sum()
    val demandGen = if (totalGen > 3000) 3000 + (totalGen - 3000) * 0.35 else totalGen
    val rangeDemand = range?.let { when { it <= 8 -> 6000.0; else -> 8000.0 } } ?: 0.0
    val dryerDemand = dryer?.let { 4000.0 } ?: 0.0
    val acLoad = ac?.let { it * 3517 } ?: 0.0
    val heatLoad = heat?.let { it * 1000 } ?: 0.0
    val hvacLoad = maxOf(acLoad, heatLoad)
    val totalLoad = demandGen + rangeDemand + dryerDemand + hvacLoad
    val minServiceA = if (vm.slHasAc || vm.slHasHeat) totalLoad / 240.0 else totalLoad / 120.0
    val serviceSize = when { minServiceA <= 100 -> "100 A"; minServiceA <= 125 -> "125 A"; minServiceA <= 150 -> "150 A"; minServiceA <= 200 -> "200 A"; minServiceA <= 300 -> "300 A"; minServiceA <= 400 -> "400 A"; else -> "400 A+" }

    val detail = buildString {
        append("General: ${format(demandGen)} VA")
        if (rangeDemand > 0) append(" \u00b7 Range: ${format(rangeDemand)} VA")
        if (dryerDemand > 0) append(" \u00b7 Dryer: ${format(dryerDemand)} VA")
        append(" \u00b7 HVAC: ${format(hvacLoad)} VA")
    }

    val serviceAmps = Regex("""\d+""").find(serviceSize)?.value?.toDoubleOrNull()
    val pct = if (serviceAmps != null) (minServiceA / serviceAmps * 100).toFloat() else null

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Home,
                title = "Service Load",
                subtitle = "NEC 220.82 optional method for dwellings.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.SERVICE_LOAD.name, prefs) }
            ) {
                PremiumInput("Living area", vm.slSqft, { vm.slSqft = it }, "sq ft")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = vm.slSmallAppliance, onCheckedChange = { vm.slSmallAppliance = it })
                    Spacer(Modifier.width(PremiumSpacing.xs))
                    Text("2 small-appliance circuits (3,000 VA)", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = vm.slLaundry, onCheckedChange = { vm.slLaundry = it })
                    Spacer(Modifier.width(PremiumSpacing.xs))
                    Text("Laundry circuit (1,500 VA)", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                }

                PremiumInput("Range / oven", vm.slRangeKw, { vm.slRangeKw = it }, "kW")
                PremiumInput("Clothes dryer", vm.slDryerKw, { vm.slDryerKw = it }, "kW")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = vm.slHasAc, onCheckedChange = { vm.slHasAc = it })
                    Spacer(Modifier.width(PremiumSpacing.xs))
                    Text("Central A/C", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                }
                if (vm.slHasAc) {
                    PremiumInput("A/C size", vm.slAcTons, { vm.slAcTons = it }, "tons")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = vm.slHasHeat, onCheckedChange = { vm.slHasHeat = it })
                    Spacer(Modifier.width(PremiumSpacing.xs))
                    Text("Electric heat", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                }
                if (vm.slHasHeat) {
                    PremiumInput("Heat size", vm.slHeatKw, { vm.slHeatKw = it }, "kW")
                }
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                GlassResult(
                    title = "Minimum service rating",
                    value = "${format(totalLoad / 1000)} kVA / $serviceSize",
                    note = detail,
                    reason = "NEC 220.82 optional calculation for dwelling units. 3 VA/sq ft general lighting, 35% demand factor on excess over 3,000 VA. HVAC sized by larger of heat or A/C per NEC 220.60.",
                    accent = PremiumBrandColors.ElectricalBlue
                )
            }
        },
        visualization = if (pct != null) {
            {
                VisualFillBar(pct, 100f, "Load vs service rating")
            }
        } else null
    )
}

// ─── NEC Quick Reference ───────────────────────────────────────────────────

@Composable
fun NecReferenceScreen() {
    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.AutoMirrored.Outlined.Article,
                title = "NEC Quick Reference",
                subtitle = "Common tables for field use.",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {},
        references = {
            ReferenceSection(title = "CODE REFERENCE TABLES") {
                InfoCard("NEC 310.16 — Conductor Ampacities (75°C Column)") {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                        Text("14 AWG: 20 A  |  12 AWG: 25 A  |  10 AWG: 35 A", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("8 AWG: 50 A  |  6 AWG: 65 A  |  4 AWG: 85 A", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("3 AWG: 100 A  |  2 AWG: 115 A  |  1 AWG: 130 A", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("1/0: 150 A  |  2/0: 175 A  |  3/0: 200 A  |  4/0: 230 A", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                    }
                }

                Spacer(Modifier.height(PremiumSpacing.sm))

                InfoCard("NEC 250.66 — Grounding Electrode Conductor (GEC - Cu)") {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                        Text("100A service → 8 AWG  |  200A → 4 AWG  |  400A → 1/0 AWG", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("600A → 3/0 AWG  |  800A → 4/0 AWG", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                    }
                }

                Spacer(Modifier.height(PremiumSpacing.sm))

                InfoCard("NEC 250.122 — Equipment Grounding Conductor (EGC - Cu)") {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                        Text("15A → 14 AWG  |  20A → 12 AWG  |  30–60A → 10 AWG", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("100A → 8 AWG  |  200A → 6 AWG  |  400A → 3 AWG", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                    }
                }

                Spacer(Modifier.height(PremiumSpacing.sm))

                InfoCard("NEC 430.250 — 3φ Motor FLC (460V)") {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                        Text("5 HP: 7.6 A  |  10 HP: 14 A  |  20 HP: 27 A  |  50 HP: 65 A", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("100 HP: 124 A  |  200 HP: 240 A", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                    }
                }

                Spacer(Modifier.height(PremiumSpacing.sm))

                InfoCard("Conduit Fill Limits (3+ Wires, 40% Max)") {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                        Text("1/2\" EMT: max 4 #12 THHN  |  3/4\" EMT: max 7 #12 THHN", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("1\" EMT: max 12 #12 THHN  |  1-1/4\" EMT: max 21 #12 THHN", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                    }
                }
            }
        }
    )
}


private fun Double.pow(exp: Int): Double = when (exp) { 2 -> this * this; else -> this }

private fun awgLabel(awg: Int): String = when {
    awg <= 0 -> listOf("1/0", "2/0", "3/0", "4/0")[(-awg).coerceAtMost(3)]
    else -> "$awg AWG"
}
