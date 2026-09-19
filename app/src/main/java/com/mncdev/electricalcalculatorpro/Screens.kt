package com.mncdev.electricalcalculatorpro

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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

data class Tool(
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val icon: ImageVector,
    val screen: Screen,
    val searchKeywords: List<String> = emptyList()
)

val allTools = listOf(
    Tool(R.string.tool_ohms_title, R.string.tool_ohms_subtitle, Icons.Outlined.Bolt, Screen.OHMS, listOf("ohms", "v=ir", "voltage", "current", "power", "resistor")),
    Tool(R.string.tool_voltage_drop_title, R.string.tool_voltage_drop_subtitle, Icons.Outlined.ElectricBolt, Screen.VOLTAGE_DROP, listOf("voltage", "drop", "vd", "cable", "loss", "nec 210.19", "wire")),
    Tool(R.string.tool_power_title, R.string.tool_power_subtitle, Icons.Outlined.Power, Screen.POWER, listOf("power", "watts", "kw", "single phase", "three phase", "hp")),
    Tool(R.string.tool_wire_size_title, R.string.tool_wire_size_subtitle, Icons.Outlined.Cable, Screen.WIRE_SIZE, listOf("wire", "size", "csa", "conductor", "nec 310.16", "awg")),
    Tool(R.string.tool_motor_title, R.string.tool_motor_subtitle, Icons.Outlined.SettingsInputComponent, Screen.MOTOR, listOf("motor", "fla", "flc", "hp", "branch", "nec 430")),
    Tool(R.string.tool_ev_charger_title, R.string.tool_ev_charger_subtitle, Icons.Outlined.ElectricCar, Screen.EV_CHARGER, listOf("ev", "evse", "charger", "time", "battery", "nec 625")),
    Tool(R.string.tool_solar_pv_title, R.string.tool_solar_pv_subtitle, Icons.Outlined.SolarPower, Screen.SOLAR_PV, listOf("solar", "pv", "array", "string", "voc", "nec 690")),
    Tool(R.string.tool_cable_tray_title, R.string.tool_cable_tray_subtitle, Icons.Outlined.ViewColumn, Screen.CABLE_TRAY, listOf("cable", "tray", "fill", "nec 392")),
    Tool(R.string.tool_conduit_fill_title, R.string.tool_conduit_fill_subtitle, Icons.Outlined.Build, Screen.CONDUIT_FILL, listOf("conduit", "fill", "trade size", "thhn", "nec ch 9")),
    Tool(R.string.tool_transformer_title, R.string.tool_transformer_subtitle, Icons.Outlined.Transform, Screen.TRANSFORMER, listOf("transformer", "kva", "primary", "secondary", "short circuit")),
    Tool(R.string.tool_grounding_title, R.string.tool_grounding_subtitle, Icons.Outlined.OfflineBolt, Screen.GROUNDING, listOf("grounding", "gec", "egc", "bonding", "nec 250")),
    Tool(R.string.tool_short_circuit_title, R.string.tool_short_circuit_subtitle, Icons.Outlined.Warning, Screen.SHORT_CIRCUIT, listOf("short circuit", "fault current", "nec 110.24")),
    Tool(R.string.tool_service_load_title, R.string.tool_service_load_subtitle, Icons.Outlined.AccountTree, Screen.SERVICE_LOAD, listOf("service load", "dwelling", "demand", "nec 220")),
    Tool(R.string.tool_pfc_title, R.string.tool_pfc_subtitle, Icons.Outlined.BatteryChargingFull, Screen.PFC, listOf("pfc", "power factor", "kvar", "capacitor bank")),
    Tool(R.string.tool_unit_converter_title, R.string.tool_unit_converter_subtitle, Icons.Outlined.SwapHoriz, Screen.UNIT_CONVERTER, listOf("unit converter", "conversion", "units")),
    Tool(R.string.tool_nec_reference_title, R.string.tool_nec_reference_subtitle, Icons.AutoMirrored.Outlined.ListAlt, Screen.NEC_REFERENCE, listOf("nec", "reference", "tables", "code")),
    Tool(R.string.tool_led_resistor_title, R.string.tool_led_resistor_subtitle, Icons.Outlined.Lightbulb, Screen.LED_RESISTOR, listOf("led", "resistor", "current limiting", "diode")),
    Tool(R.string.tool_resistor_color_title, R.string.tool_resistor_color_subtitle, Icons.Outlined.Palette, Screen.RESISTOR_COLOR, listOf("resistor", "color", "bands", "tolerance", "ppm")),
    Tool(R.string.tool_capacitor_title, R.string.tool_capacitor_subtitle, Icons.Outlined.DoubleArrow, Screen.CAPACITOR, listOf("capacitor", "reactance", "series", "parallel", "xc")),
    Tool(R.string.tool_fuse_title, R.string.tool_fuse_subtitle, Icons.Outlined.Shield, Screen.FUSE, listOf("fuse", "rating", "protection", "sizing")),
    Tool(R.string.tool_settings_title, R.string.tool_settings_subtitle, Icons.Outlined.Settings, Screen.SETTINGS, listOf("settings", "theme", "dark mode", "about", "version"))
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
    val context = LocalContext.current

    val filteredTools by remember {
        derivedStateOf {
            if (vm.searchQuery.isBlank()) allTools
            else allTools.filter { tool ->
                val title = context.getString(tool.titleRes)
                val subtitle = context.getString(tool.subtitleRes)
                title.contains(vm.searchQuery, ignoreCase = true) ||
                subtitle.contains(vm.searchQuery, ignoreCase = true) ||
                tool.searchKeywords.any { it.contains(vm.searchQuery, ignoreCase = true) } ||
                tool.screen.name.contains(vm.searchQuery, ignoreCase = true)
            }
        }
    }

    val columnsCount = screenInfo.gridColumns
    val toolRows = remember(filteredTools, columnsCount) { filteredTools.chunked(columnsCount) }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomContentPadding = if (!screenInfo.isLandscape) navBarBottom + 96.dp else navBarBottom + 16.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = screenInfo.horizontalPadding,
                end = screenInfo.horizontalPadding,
                top = 0.dp,
                bottom = bottomContentPadding
            )
    ) {
        Spacer(Modifier.height(8.dp))
        SearchBar(vm.searchQuery, { vm.searchQuery = it }, { }, if (vm.searchQuery.isBlank()) stringResource(R.string.msg_search_placeholder) else stringResource(R.string.msg_search_placeholder_short))

        if (vm.searchQuery.isBlank()) {
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.header_quick_calculate), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionCard(stringResource(R.string.tool_wire_size_title), Icons.Outlined.Cable, screenInfo.quickActionCardWidth) { onOpen(Screen.WIRE_SIZE) }
                QuickActionCard(stringResource(R.string.tool_voltage_drop_title), Icons.Outlined.ElectricBolt, screenInfo.quickActionCardWidth) { onOpen(Screen.VOLTAGE_DROP) }
                QuickActionCard(stringResource(R.string.tool_motor_title), Icons.Outlined.SettingsInputComponent, screenInfo.quickActionCardWidth) { onOpen(Screen.MOTOR) }
                QuickActionCard(stringResource(R.string.tool_ev_charger_title), Icons.Outlined.ElectricCar, screenInfo.quickActionCardWidth) { onOpen(Screen.EV_CHARGER) }
            }

            if (pinned.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.header_pinned), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pinned.forEach { name ->
                        val tool = allTools.find { it.screen.name == name }
                        if (tool != null) {
                            FilterChip(
                                selected = true,
                                onClick = { onOpen(tool.screen) },
                                label = { Text(stringResource(tool.titleRes), maxLines = 1) },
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
            Text(stringResource(R.string.msg_no_results), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = if (screenInfo.isLandscape) 24.dp else 96.dp)
        ) {
            toolRows.forEach { rowTools ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowTools.forEach { tool ->
                        ToolCard(
                            tool = tool,
                            pinned = pinned,
                            prefs = prefs,
                            scope = scope,
                            minHeight = screenInfo.cardMinHeight,
                            modifier = Modifier.weight(1f)
                        ) { onOpen(tool.screen) }
                    }
                    if (rowTools.size < columnsCount) {
                        repeat(columnsCount - rowTools.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolCard(
    tool: Tool,
    pinned: List<String>,
    prefs: UserPreferences?,
    scope: kotlinx.coroutines.CoroutineScope,
    minHeight: Dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier
            .fillMaxWidth()
            .height(minHeight)
            .clickable(onClick = onClick)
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
                Text(stringResource(tool.titleRes), fontWeight = FontWeight.SemiBold)
                Text(stringResource(tool.subtitleRes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        v != null && i != null -> stringResource(R.string.ohms_result_format_rp, format(v / i), format(v * i))
        v != null && r != null -> stringResource(R.string.ohms_result_format_ip, format(v / r), format(v * v / r))
        i != null && r != null -> stringResource(R.string.ohms_result_format_vp, format(i * r), format(i * i * r))
        else -> stringResource(R.string.msg_enter_two_values)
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
        hasResult -> stringResource(R.string.ohms_reason)
        else -> ""
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Bolt,
                title = stringResource(R.string.tool_ohms_title),
                subtitle = stringResource(R.string.ohms_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.OHMS.name, prefs) }
            ) {
                PremiumInput(stringResource(R.string.label_voltage), vm.ohmV, { vm.ohmV = it }, "V")
                PremiumInput(stringResource(R.string.label_current), vm.ohmI, { vm.ohmI = it }, "A")
                PremiumInput(stringResource(R.string.label_resistance), vm.ohmR, { vm.ohmR = it }, "\u03A9")
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                GlassResult(
                    title = stringResource(R.string.ohms_result_title),
                    value = resultText,
                    note = stringResource(R.string.ohms_result_note),
                    reason = reason,
                    accent = PremiumBrandColors.ElectricalBlue,
                    contentDescription = stringResource(R.string.cd_ohms_result, resultText)
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "V = I \u00d7 R  |  P = V \u00d7 I",
                    variables = listOf(
                        "V" to stringResource(R.string.ohms_var_v),
                        "I" to stringResource(R.string.ohms_var_i),
                        "R" to stringResource(R.string.ohms_var_r),
                        "P" to stringResource(R.string.ohms_var_p)
                    ),
                    steps = listOfNotNull(formula, allFormulas),
                    explanation = stringResource(R.string.ohms_formula_explanation)
                )
            }
        } else null,
        references = {
            ReferenceSection(title = stringResource(R.string.header_technical_reference)) {
                InfoCard(stringResource(R.string.ohms_ref_title)) {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.md)) {
                        Text(
                            stringResource(R.string.ohms_ref_text_1),
                            style = PremiumTheme.typography.body,
                            color = PremiumTheme.colors.secondaryText
                        )
                        Text(
                            stringResource(R.string.ohms_ref_text_2),
                            style = PremiumTheme.typography.body,
                            color = PremiumTheme.colors.secondaryText
                        )
                        Text(
                            stringResource(R.string.ohms_ref_wheel_header),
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
                            stringResource(R.string.ohms_ref_text_3),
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
        stringResource(R.string.voltage_drop_formula_step, format(i!!), format(rhoOp), format(k), format(d!!), format(a!!), format(loss))
    } else null

    val reason = when {
        percent == null -> ""
        percent <= 3 -> stringResource(R.string.voltage_drop_reason_pass, format(percent), format(loss!!), format(v!!), format(a!!), mat, phase)
        percent <= 5 -> stringResource(R.string.voltage_drop_reason_warn, format(percent))
        else -> stringResource(R.string.voltage_drop_reason_err, format(percent!!))
    }

    val statusLevel = when {
        percent == null -> null
        percent <= 3 -> StatusLevel.PASS
        percent <= 5 -> StatusLevel.WARNING
        else -> StatusLevel.ERROR
    }

    val statusText = when {
        percent == null -> ""
        percent <= 3 -> stringResource(R.string.voltage_drop_status_pass)
        percent <= 5 -> stringResource(R.string.voltage_drop_status_warning)
        else -> stringResource(R.string.voltage_drop_status_error)
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.ElectricBolt,
                title = stringResource(R.string.tool_voltage_drop_title),
                subtitle = stringResource(R.string.voltage_drop_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.VOLTAGE_DROP.name, prefs) }
            ) {
                PremiumInput(stringResource(R.string.label_system_voltage), vm.dropVoltage, { vm.dropVoltage = it }, "V")
                PremiumInput(stringResource(R.string.label_load_current), vm.dropCurrent, { vm.dropCurrent = it }, "A")
                PremiumInput(stringResource(R.string.label_one_way_distance), vm.dropDistance, { vm.dropDistance = it }, "m")
                PremiumInput(stringResource(R.string.label_conductor_area), vm.dropArea, { vm.dropArea = it }, "mm\u00B2")
                PhaseSelector(vm.dropSinglePhase) { vm.dropSinglePhase = it }
                MaterialSelector(vm.dropCopper) { vm.dropCopper = it }
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                if (statusLevel != null) {
                    StatusBadge(level = statusLevel, text = statusText)
                    Spacer(Modifier.height(PremiumSpacing.xs))
                }
                GlassResult(
                    title = stringResource(R.string.voltage_drop_result_title),
                    value = if (loss == null) stringResource(R.string.msg_enter_valid_inputs) else stringResource(R.string.voltage_drop_result_val, format(loss), percent?.let { format(it) } ?: "\u2014"),
                    note = when {
                        percent == null -> ""
                        percent <= 3 -> stringResource(R.string.voltage_drop_note_pass)
                        percent <= 5 -> stringResource(R.string.voltage_drop_note_warning)
                        else -> stringResource(R.string.voltage_drop_note_error)
                    },
                    reason = reason,
                    accent = when (statusLevel) {
                        StatusLevel.PASS -> PremiumBrandColors.SuccessGreen
                        StatusLevel.WARNING -> PremiumBrandColors.WarningAmber
                        StatusLevel.ERROR -> PremiumBrandColors.ErrorRed
                        else -> PremiumBrandColors.ElectricalBlue
                    },
                    contentDescription = stringResource(R.string.cd_vd_result, format(loss ?: 0.0), percent?.let { format(it) } ?: "0")
                )
            }
        },
        formula = if (formulaSubstituted != null) {
            {
                FormulaPanel(
                    formula = "Vd = I \u00d7 \u03C1(75\u00B0C) \u00d7 k \u00d7 L \u00f7 A",
                    variables = listOf(
                        "I" to stringResource(R.string.voltage_drop_var_i) + " (${format(i ?: 0.0)} A)",
                        "\u03C1" to stringResource(R.string.voltage_drop_var_rho) + " (${format(rhoOp)} \u03A9\u00b7mm\u00B2/m)",
                        "k" to stringResource(R.string.voltage_drop_var_k) + " (${format(k)})",
                        "L" to stringResource(R.string.voltage_drop_var_l) + " (${format(d ?: 0.0)} m)",
                        "A" to stringResource(R.string.voltage_drop_var_a) + " (${format(a ?: 0.0)} mm\u00B2)"
                    ),
                    steps = listOf(formulaSubstituted),
                    explanation = stringResource(R.string.voltage_drop_formula_explanation)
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
                        GaugeArc(percent.toFloat(), stringResource(R.string.voltage_drop_chart_label), warn = 3f, danger = 5f)
                    }
                }
            }
        } else null,
        references = {
            ReferenceSection(title = stringResource(R.string.header_technical_reference)) {
                InfoCard(stringResource(R.string.voltage_drop_ref_title)) {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.md)) {
                        Text(
                            stringResource(R.string.voltage_drop_ref_text_1),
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
                                stringResource(R.string.voltage_drop_ref_highlight),
                                modifier = Modifier.padding(PremiumSpacing.md),
                                style = PremiumTheme.typography.body,
                                color = PremiumTheme.colors.primaryText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            stringResource(R.string.voltage_drop_ref_causes_header),
                            style = PremiumTheme.typography.title,
                            color = PremiumTheme.colors.primaryText,
                            fontWeight = FontWeight.Bold
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                            Text(stringResource(R.string.voltage_drop_ref_cause_1), style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text(stringResource(R.string.voltage_drop_ref_cause_2), style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text(stringResource(R.string.voltage_drop_ref_cause_3), style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                            Text(stringResource(R.string.voltage_drop_ref_cause_4), style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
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
                        Text(stringResource(R.string.voltage_drop_ref_ampacity_notes), style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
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
        v != null && a != null -> stringResource(R.string.power_result_w, format(v * a * k))
        w != null && v != null && v > 0 -> stringResource(R.string.power_result_a, format(w / (v * k)))
        w != null && a != null && a > 0 -> stringResource(R.string.power_result_v, format(w / (a * k)))
        else -> stringResource(R.string.msg_enter_two_values)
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
                title = stringResource(R.string.tool_power_title),
                subtitle = stringResource(R.string.power_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.POWER.name, prefs) }
            ) {
                PremiumInput(stringResource(R.string.label_power), vm.watts, { vm.watts = it }, "W")
                PremiumInput(stringResource(R.string.label_voltage), vm.volts, { vm.volts = it }, "V")
                PremiumInput(stringResource(R.string.label_current), vm.amps, { vm.amps = it }, "A")
                PhaseSelector(vm.powerPhase) { vm.powerPhase = it }
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                GlassResult(
                    title = stringResource(R.string.power_result_title),
                    value = result,
                    note = "P = V \u00d7 I \u00d7 \u221A3 (3\u03C6)",
                    reason = stringResource(R.string.power_reason_format, phase),
                    accent = PremiumBrandColors.ElectricalBlue,
                    contentDescription = stringResource(R.string.cd_power_result, result)
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "P = V \u00d7 I \u00d7 k",
                    variables = listOf(
                        "P" to stringResource(R.string.power_var_p),
                        "V" to stringResource(R.string.power_var_v),
                        "I" to stringResource(R.string.power_var_i),
                        "k" to stringResource(R.string.power_var_k)
                    ),
                    steps = listOf(formula),
                    explanation = stringResource(R.string.power_formula_explanation, phase)
                )
            }
        } else null,
        references = {
            ReferenceSection(title = stringResource(R.string.header_technical_reference)) {
                InfoCard(stringResource(R.string.power_ref_title)) {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.md)) {
                        Text(stringResource(R.string.power_ref_intro), style = PremiumTheme.typography.body, color = PremiumTheme.colors.secondaryText)
                        Text(stringResource(R.string.power_ref_conversions_header), style = PremiumTheme.typography.title, color = PremiumTheme.colors.primaryText, fontWeight = FontWeight.Bold)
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
                        Text(stringResource(R.string.power_ref_appliances_header), style = PremiumTheme.typography.title, color = PremiumTheme.colors.primaryText, fontWeight = FontWeight.Bold)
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
                                Text(stringResource(R.string.power_ref_usage_format, format(hw), format(kwhDaily), format(kwhMonthly)), modifier = Modifier.padding(PremiumSpacing.md), style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText, fontWeight = FontWeight.Bold)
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

    var resultText by remember { mutableStateOf("") }
    var detailText by remember { mutableStateOf("") }
    var formulaText by remember { mutableStateOf<String?>(null) }
    var reasoning by remember { mutableStateOf("") }
    var statusLevel by remember { mutableStateOf<StatusLevel?>(null) }
    var statusText by remember { mutableStateOf("") }

    val context = androidx.compose.ui.platform.LocalContext.current
    val enterAllMsg = stringResource(R.string.msg_enter_all_values)
    val statusErrStr = stringResource(R.string.wire_size_status_error)
    val statusWarnStr = stringResource(R.string.wire_size_status_warning, format(maxPct ?: 0.0))
    val statusPassStr = stringResource(R.string.wire_size_status_pass)

    LaunchedEffect(i, v, d, maxPct, rho, k) {
        if (i == null || v == null || d == null || maxPct == null || maxPct <= 0 || v <= 0) {
            resultText = enterAllMsg; detailText = ""; formulaText = null; reasoning = ""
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
        resultText = context.getString(R.string.wire_size_result_min, format(minArea))
        detailText = context.getString(R.string.wire_size_result_rec, format(recommended), mat, format(actualDrop), format(actualPct))
        formulaText = context.getString(R.string.wire_size_formula_step, format(k), rho.toString(), format(i), format(d), format(vd), format(minArea))
        val overloaded = i >= derated
        statusLevel = when {
            overloaded -> StatusLevel.ERROR
            actualPct > maxPct -> StatusLevel.WARNING
            else -> StatusLevel.PASS
        }
        statusText = when {
            overloaded -> statusErrStr
            actualPct > maxPct -> statusWarnStr
            else -> statusPassStr
        }
        reasoning = buildString {
            append(context.getString(R.string.wire_size_reason_nec, format(recommended), mat, format(ampRating)))
            append(context.getString(R.string.wire_size_reason_cont, format(cont125), format(derated)))
            if (overloaded) append(context.getString(R.string.wire_size_reason_overloaded))
            else append(context.getString(R.string.wire_size_reason_sf, format(derated / i)))
            append(context.getString(R.string.wire_size_reason_vd, format(maxPct), format(actualPct)))
            if (actualPct > maxPct) append(context.getString(R.string.wire_size_reason_larger))
        }
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Cable,
                title = stringResource(R.string.tool_wire_size_title),
                subtitle = stringResource(R.string.wire_size_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.WIRE_SIZE.name, prefs) }
            ) {
                PremiumInput(stringResource(R.string.label_load_current), vm.wireCurrent, { vm.wireCurrent = it }, "A")
                PremiumInput(stringResource(R.string.label_system_voltage), vm.wireVoltage, { vm.wireVoltage = it }, "V")
                PremiumInput(stringResource(R.string.label_one_way_distance), vm.wireDistance, { vm.wireDistance = it }, "m")
                PremiumInput(stringResource(R.string.label_max_drop_pct), vm.wireMaxDrop, { vm.wireMaxDrop = it }, "%")
                PhaseSelector(vm.wireSinglePhase) { vm.wireSinglePhase = it }
                MaterialSelector(vm.wireCopper) { vm.wireCopper = it }
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                if (statusLevel != null) {
                    StatusBadge(level = statusLevel!!, text = statusText)
                    Spacer(Modifier.height(PremiumSpacing.xs))
                }
                GlassResult(
                    title = stringResource(R.string.wire_size_result_title),
                    value = resultText.ifEmpty { stringResource(R.string.msg_enter_all_values) },
                    note = detailText,
                    reason = reasoning,
                    accent = when (statusLevel) {
                        StatusLevel.PASS -> PremiumBrandColors.SuccessGreen
                        StatusLevel.WARNING -> PremiumBrandColors.WarningAmber
                        StatusLevel.ERROR -> PremiumBrandColors.ErrorRed
                        else -> PremiumBrandColors.ElectricalBlue
                    },
                    contentDescription = stringResource(R.string.cd_wire_size_result, resultText.ifEmpty { stringResource(R.string.msg_enter_all_values) })
                )
            }
        },
        formula = if (formulaText != null) {
            {
                FormulaPanel(
                    formula = "A = k \u00d7 \u03C1 \u00d7 I \u00d7 L \u00f7 Vd",
                    variables = listOf(
                        "k" to stringResource(R.string.wire_size_var_k),
                        "\u03C1" to stringResource(R.string.wire_size_var_rho, if (vm.wireCopper) "0.0175 Cu" else "0.0283 Al"),
                        "I" to stringResource(R.string.wire_size_var_i, format(i ?: 0.0)),
                        "L" to stringResource(R.string.wire_size_var_l, format(d ?: 0.0)),
                        "Vd" to stringResource(R.string.wire_size_var_vd, format((v ?: 0.0) * (maxPct ?: 0.0) / 100.0))
                    ),
                    steps = listOf(formulaText!!),
                    explanation = stringResource(R.string.wire_size_formula_explanation)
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
        stringResource(R.string.motor_result_flc_val, format(flc), format(pKw), format(pHp))
    } else stringResource(R.string.msg_enter_all_values)

    val formula = if (p != null && v != null && v > 0 && eff != null && pf != null && pf != 0.0) {
        val pWatts = if (vm.motorHpMode) p * 746.0 else p * 1000.0
        val effDec = eff / 100.0; val flc = pWatts / (v * k * effDec * pf)
        "I = P \u00f7 (V \u00d7 k \u00d7 \u03B7 \u00d7 PF)\nI = ${format(pWatts)} \u00f7 (${format(v)} \u00d7 ${format(k)} \u00d7 ${format(effDec)} \u00d7 ${format(pf)}) = ${format(flc)} A"
    } else null

    val reason = if (result.contains("FLC")) {
        stringResource(R.string.motor_reason_format, phase)
    } else ""

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.SettingsInputComponent,
                title = stringResource(R.string.tool_motor_title),
                subtitle = stringResource(R.string.motor_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.MOTOR.name, prefs) }
            ) {
                SegmentSelector(
                    options = listOf("HP", "kW"),
                    selectedIndex = if (vm.motorHpMode) 0 else 1,
                    onSelect = { vm.motorHpMode = (it == 0) }
                )
                PremiumInput(stringResource(R.string.motor_label_power), vm.motorPower, { vm.motorPower = it }, if (vm.motorHpMode) "HP" else "kW")
                PremiumInput(stringResource(R.string.label_system_voltage), vm.motorVoltage, { vm.motorVoltage = it }, "V")
                PremiumInput(stringResource(R.string.motor_label_efficiency), vm.motorEfficiency, { vm.motorEfficiency = it }, "%")
                PremiumInput(stringResource(R.string.motor_label_pf), vm.motorPf, { vm.motorPf = it }, "")
                PhaseSelector(vm.motorPhase) { vm.motorPhase = it }
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                GlassResult(
                    title = stringResource(R.string.motor_result_title),
                    value = result,
                    note = "FLC = P \u00f7 (V \u00d7 k \u00d7 \u03B7 \u00d7 PF)",
                    reason = reason,
                    accent = PremiumBrandColors.ElectricalBlue,
                    contentDescription = stringResource(R.string.cd_motor_result, result)
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "I = P \u00f7 (V \u00d7 k \u00d7 \u03B7 \u00d7 PF)",
                    variables = listOf(
                        "I" to stringResource(R.string.ohms_var_i),
                        "P" to stringResource(R.string.motor_var_p),
                        "V" to stringResource(R.string.motor_var_v),
                        "\u03B7" to stringResource(R.string.motor_var_eff),
                        "PF" to stringResource(R.string.motor_var_pf),
                        "k" to stringResource(R.string.motor_var_k)
                    ),
                    steps = listOf(formula),
                    explanation = stringResource(R.string.motor_formula_explanation, phase)
                )
            }
        } else null
    )
}

// ─── Unit Converter ─────────────────────────────────────────────────────────

data class ConverterCategory(@StringRes val nameRes: Int, val units: List<String>, val convert: (Double, Int, Int) -> Double)

private val converterCategories = listOf(
    ConverterCategory(R.string.category_power, listOf("W", "kW", "HP", "BTU/h")) { v, f, t ->
        val base = when (f) { 0 -> v; 1 -> v * 1000; 2 -> v * 746.0; 3 -> v * 0.293071; else -> v }
        when (t) { 0 -> base; 1 -> base / 1000; 2 -> base / 746.0; 3 -> base / 0.293071; else -> base }
    },
    ConverterCategory(R.string.category_temperature, listOf("\u00B0C", "\u00B0F")) { v, f, t ->
        if (f == t) v else if (f == 0) v * 9.0 / 5.0 + 32 else (v - 32) * 5.0 / 9.0
    },
    ConverterCategory(R.string.category_wire_area, listOf("mm\u00B2", "AWG")) { v, f, t ->
        val m = mapOf(0.5 to 24.0, 0.75 to 22.0, 1.0 to 18.0, 1.5 to 16.0, 2.5 to 14.0, 4.0 to 12.0, 6.0 to 10.0, 10.0 to 8.0, 16.0 to 6.0, 25.0 to 4.0, 35.0 to 2.0, 50.0 to 1.0, 70.0 to 0.0, 95.0 to -1.0, 120.0 to -2.0, 150.0 to -3.0)
        val fmt = { awg: Double -> if (awg == 0.0) "1/0" else if (awg == -1.0) "2/0" else if (awg == -2.0) "3/0" else if (awg == -3.0) "4/0" else format(awg) }
        if (f == t) v else if (f == 0) (m.entries.minByOrNull { kotlin.math.abs(it.key - v) }?.value ?: 0.0) else (m.entries.minByOrNull { kotlin.math.abs(it.value - v) }?.key ?: 0.0)
    },
    ConverterCategory(R.string.category_energy, listOf("J", "kWh", "cal")) { v, f, t ->
        val base = when (f) { 0 -> v; 1 -> v * 3_600_000; 2 -> v * 4.184; else -> v }
        when (t) { 0 -> base; 1 -> base / 3_600_000; 2 -> base / 4.184; else -> base }
    },
    ConverterCategory(R.string.category_length, listOf("m", "ft", "in")) { v, f, t ->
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
                title = stringResource(R.string.tool_unit_converter_title),
                subtitle = stringResource(R.string.tool_unit_converter_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.unit_converter_header_select_units),
                action = { StarButton(Screen.UNIT_CONVERTER.name, prefs) }
            ) {
                Text(stringResource(R.string.header_category), style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.sm)) {
                    converterCategories.forEachIndexed { i, c ->
                        FilterChip(
                            selected = vm.converterCategory == i,
                            onClick = { vm.converterCategory = i; vm.converterFrom = 0; vm.converterTo = if (c.units.size > 1) 1 else 0 },
                            label = { Text(stringResource(c.nameRes), maxLines = 1) }
                        )
                    }
                }

                PremiumInput(stringResource(R.string.unit_converter_label_value), vm.converterValue, { vm.converterValue = it }, cat.units.getOrElse(vm.converterFrom) { "" })

                Text(stringResource(R.string.header_from_unit), style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                    cat.units.forEachIndexed { i, unit ->
                        FilterChip(selected = vm.converterFrom == i, onClick = { vm.converterFrom = i }, label = { Text(unit) })
                    }
                }

                Text(stringResource(R.string.header_to_unit), style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                    cat.units.forEachIndexed { i, unit ->
                        FilterChip(selected = vm.converterTo == i, onClick = { vm.converterTo = i }, label = { Text(unit) })
                    }
                }
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                val result = if (value != null) {
                    val converted = cat.convert(value, vm.converterFrom, vm.converterTo)
                    stringResource(
                        R.string.unit_converter_result_val,
                        format(value),
                        cat.units.getOrElse(vm.converterFrom) { "" },
                        format(converted),
                        cat.units.getOrElse(vm.converterTo) { "" }
                    )
                } else stringResource(R.string.unit_converter_msg_enter_value)

                GlassResult(
                    title = stringResource(R.string.unit_converter_result_title),
                    value = result,
                    note = stringResource(cat.nameRes),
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

    val resultText = if (powerKw != null) stringResource(R.string.ev_charger_result_kw, format(powerKw)) else stringResource(R.string.msg_enter_values)
    val contLoad125 = if (amps != null) amps * 1.25 else null
    val detailText = buildString {
        if (energyKwh != null) append(stringResource(R.string.ev_charger_detail_kwh, format(energyKwh)))
        if (timeToFullHrs != null) {
            if (isNotEmpty()) append(" \u00b7 ")
            append(stringResource(R.string.ev_charger_detail_hrs, format(timeToFullHrs)))
        }
        if (contLoad125 != null) {
            if (isNotEmpty()) append(" \u00b7 ")
            append(stringResource(R.string.ev_charger_detail_breaker, format(contLoad125)))
        }
    }

    val formula = if (powerKw != null) {
        "P = V \u00d7 I \u00d7 k \u00f7 1000\nP = ${format(voltage!!)} \u00d7 ${format(amps!!)} \u00d7 ${format(k)} \u00f7 1000 = ${format(powerKw)} kW"
    } else null

    val reasoning = if (contLoad125 != null) {
        stringResource(R.string.ev_charger_reason_breaker, format(contLoad125), format(amps!!), (Math.ceil(contLoad125 / 5) * 5).toInt().toString())
    } else stringResource(R.string.ev_charger_reason_default)

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.ElectricCar,
                title = stringResource(R.string.tool_ev_charger_title),
                subtitle = stringResource(R.string.ev_charger_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.EV_CHARGER.name, prefs) }
            ) {
                PremiumInput(stringResource(R.string.ev_charger_label_rating), vm.evAmps, { vm.evAmps = it }, "A")
                PremiumInput(stringResource(R.string.ev_charger_label_supply_voltage), vm.evVoltage, { vm.evVoltage = it }, "V")
                SegmentSelector(
                    options = listOf("1\u03C6", "3\u03C6"),
                    selectedIndex = if (vm.evPhases == "3") 1 else 0,
                    onSelect = { vm.evPhases = if (it == 1) "3" else "1" }
                )
                PremiumInput(stringResource(R.string.ev_charger_label_charge_time), vm.evHours, { vm.evHours = it }, "h/day")
                PremiumInput(stringResource(R.string.ev_charger_label_battery_capacity), vm.evBatteryKwh, { vm.evBatteryKwh = it }, "kWh")
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                GlassResult(
                    title = stringResource(R.string.ev_charger_result_title),
                    value = resultText,
                    note = detailText,
                    reason = reasoning,
                    accent = PremiumBrandColors.ElectricalBlue,
                    contentDescription = stringResource(R.string.cd_ev_result, resultText)
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "P = V \u00d7 I \u00d7 k \u00f7 1000",
                    variables = listOf(
                        "P" to stringResource(R.string.ev_charger_var_p),
                        "V" to stringResource(R.string.ev_charger_var_v),
                        "I" to stringResource(R.string.ev_charger_var_i),
                        "k" to stringResource(R.string.ev_charger_var_k)
                    ),
                    steps = listOf(formula),
                    explanation = stringResource(R.string.ev_charger_formula_explanation)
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

    val resultText = if (totalKw != null) stringResource(R.string.solar_pv_result_kw, format(totalKw)) else stringResource(R.string.msg_enter_all_values)
    val nec6908 = if (totalKw != null) {
        val contCurrent = totalKw * 1000 / 240.0 * 1.25
        stringResource(R.string.solar_pv_nec6908_min, format(contCurrent))
    } else null
    val detailText = buildString {
        if (maxVoc != null) append(stringResource(R.string.solar_pv_detail_voc, format(maxVoc)))
        if (totalKw != null && panels != null) append(" \u00b7 " + androidx.compose.ui.res.pluralStringResource(R.plurals.plurals_solar_panel_count, panels, panels))
        if (stringCount != null) append(" \u00b7 ${stringCount.first}/string, " + androidx.compose.ui.res.pluralStringResource(R.plurals.plurals_solar_string_count, stringCount.second, stringCount.second))
        if (nec6908 != null) append(" | $nec6908")
    }

    val formula = if (totalKw != null && maxVoc != null) {
        "Ptotal = ${format(wattage!!)} \u00d7 $panels = ${format(totalKw * 1000)} W (${format(totalKw)} kW)\nVoc_max = ${format(voc!!)} \u00d7 (1 + ${format(tempCoef!!)}\u00d7(25 - ${format(minTemp!!)})) = ${format(maxVoc)} V"
    } else null

    val reasoning = buildString {
        if (maxVoc != null) {
            append(stringResource(R.string.solar_pv_reason_voc, format(maxVoc)))
            if (maxVoc > 600) append(stringResource(R.string.solar_pv_reason_exceeds_600))
            else append(stringResource(R.string.solar_pv_reason_within_600))
        }
        if (stringCount != null) append(" String sizing: ${stringCount.first} panels/string, " + androidx.compose.ui.res.pluralStringResource(R.plurals.plurals_solar_string_count, stringCount.second, stringCount.second) + ".")
        if (nec6908 != null) append(" | $nec6908")
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.SolarPower,
                title = stringResource(R.string.tool_solar_pv_title),
                subtitle = stringResource(R.string.solar_pv_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.SOLAR_PV.name, prefs) }
            ) {
                PremiumInput(stringResource(R.string.solar_pv_label_panel_wattage), vm.solarWattage, { vm.solarWattage = it }, "W")
                PremiumInput(stringResource(R.string.solar_pv_label_num_panels), vm.solarPanels, { vm.solarPanels = it }, "")
                PremiumInput(stringResource(R.string.solar_pv_label_voc), vm.solarVoc, { vm.solarVoc = it }, "V")
                PremiumInput(stringResource(R.string.solar_pv_label_vmp), vm.solarVmp, { vm.solarVmp = it }, "V")
                PremiumInput(stringResource(R.string.solar_pv_label_inverter_v), vm.solarInverterV, { vm.solarInverterV = it }, "V")
                PremiumInput(stringResource(R.string.solar_pv_label_voc_temp), vm.solarVocTemp, { vm.solarVocTemp = it }, "%/\u00B0C")
                PremiumInput(stringResource(R.string.solar_pv_label_min_temp), vm.solarMinTemp, { vm.solarMinTemp = it }, "\u00B0C")
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                GlassResult(
                    title = stringResource(R.string.solar_pv_result_title),
                    value = resultText,
                    note = detailText,
                    reason = reasoning.ifEmpty { stringResource(R.string.solar_pv_reason_default) },
                    accent = PremiumBrandColors.ElectricalBlue,
                    contentDescription = stringResource(R.string.cd_solar_result, resultText)
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "Ptotal = W \u00d7 N  |  Voc_max = Voc \u00d7 [1 + \u03B2 \u00d7 (25 - Tmin)]",
                    variables = listOf(
                        "Ptotal" to stringResource(R.string.solar_pv_var_ptotal),
                        "Voc_max" to stringResource(R.string.solar_pv_var_voc_max),
                        "N" to stringResource(R.string.solar_pv_var_n),
                        "\u03B2" to stringResource(R.string.solar_pv_var_beta)
                    ),
                    steps = listOf(formula),
                    explanation = stringResource(R.string.solar_pv_formula_explanation)
                )
            }
        } else null
    )
}

// ─── Cable Tray ─────────────────────────────────────────────────────────────

@Composable
fun CableTrayScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val w = vm.trayWidth.toDoubleOrNull(); val depth = vm.trayDepth.toDoubleOrNull()
    val count = vm.cableCount.toIntOrNull(); val dia = vm.cableDiameter.toDoubleOrNull().let { if (it != null && it > 0) it else null }

    val trayArea = if (w != null && depth != null) w * depth / 100.0 else null
    val cableArea = if (count != null && dia != null) count * Math.PI * ((dia / 2.0) * (dia / 2.0)) / 100.0 else null
    val fill = if (trayArea != null && cableArea != null && trayArea > 0) cableArea / trayArea * 100 else null

    val fillLimit50 = fill != null && fill <= 50; val fillLimit40 = fill != null && fill <= 40
    val resultText = if (fill != null) stringResource(R.string.cable_tray_result_fill, format(fill)) else stringResource(R.string.msg_enter_values)
    val detailText = buildString {
        if (cableArea != null) append(stringResource(R.string.cable_tray_detail_carea, format(cableArea)))
        if (trayArea != null) {
            if (isNotEmpty()) append(" \u00b7 ")
            append(stringResource(R.string.cable_tray_detail_tarea, format(trayArea)))
        }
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
                title = stringResource(R.string.tool_cable_tray_title),
                subtitle = stringResource(R.string.cable_tray_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.CABLE_TRAY.name, prefs) }
            ) {
                PremiumInput(stringResource(R.string.cable_tray_label_width), vm.trayWidth, { vm.trayWidth = it }, "mm")
                PremiumInput(stringResource(R.string.cable_tray_label_depth), vm.trayDepth, { vm.trayDepth = it }, "mm")
                PremiumInput(stringResource(R.string.cable_tray_label_num_cables), vm.cableCount, { vm.cableCount = it }, "")
                PremiumInput(stringResource(R.string.cable_tray_label_diameter), vm.cableDiameter, { vm.cableDiameter = it }, "mm")
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                if (statusLevel != null) {
                    StatusBadge(
                        level = statusLevel,
                        text = if (statusLevel == StatusLevel.PASS) stringResource(R.string.cable_tray_status_pass) else stringResource(R.string.cable_tray_status_error)
                    )
                    Spacer(Modifier.height(PremiumSpacing.xs))
                }
                GlassResult(
                    title = stringResource(R.string.cable_tray_result_title),
                    value = resultText,
                    note = detailText,
                    reason = necLimit,
                    accent = if (statusLevel == StatusLevel.ERROR) PremiumBrandColors.ErrorRed else PremiumBrandColors.ElectricalBlue,
                    contentDescription = stringResource(R.string.cd_tray_result, resultText)
                )
            }
        },
        formula = if (formula != null) {
            {
                FormulaPanel(
                    formula = "Fill = (N \u00d7 \u03C0 \u00d7 r\u00B2) \u00f7 (W \u00d7 D) \u00d7 100%",
                    variables = listOf(
                        "N" to stringResource(R.string.cable_tray_var_n),
                        "r" to stringResource(R.string.cable_tray_var_r),
                        "W" to stringResource(R.string.cable_tray_var_w),
                        "D" to stringResource(R.string.cable_tray_var_d)
                    ),
                    steps = listOf(formula),
                    explanation = stringResource(R.string.cable_tray_formula_explanation)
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

    val resultText = if (qcKvar != null) stringResource(R.string.pfc_result_val, format(qcKvar)) else stringResource(R.string.msg_enter_values)
    val detailText = buildString {
        if (recommendedBank != null) append(stringResource(R.string.pfc_detail_bank, format(recommendedBank)))
        if (newCurrent != null) {
            if (isNotEmpty()) append(" \u00b7 ")
            append(stringResource(R.string.pfc_detail_flc, format(newCurrent)))
        }
        if (pfCur != null && pfTgt != null) {
            if (isNotEmpty()) append(" \u00b7 ")
            append(stringResource(R.string.pfc_detail_pf, format(pfCur), format(pfTgt)))
        }
    }

    val formula = if (qcKvar != null) {
        stringResource(R.string.pfc_step_qc, format(loadKw!!), format(kotlin.math.acos(pfCur!!)), format(kotlin.math.acos(pfTgt!!)), format(qcKvar))
    } else null

    val reasoning = if (qcKvar != null && recommendedBank != null) {
        stringResource(R.string.pfc_reason_nec, format(qcKvar), format(recommendedBank), format(pfCur!!), format(pfTgt!!))
    } else ""

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.BatteryChargingFull,
                title = stringResource(R.string.tool_pfc_title),
                subtitle = stringResource(R.string.pfc_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.PFC.name, prefs) }
            ) {
                PremiumInput(stringResource(R.string.pfc_label_load_power), vm.pfcLoadKw, { vm.pfcLoadKw = it }, "kW")
                PremiumInput(stringResource(R.string.label_system_voltage), vm.pfcVoltage, { vm.pfcVoltage = it }, "V")
                PremiumInput(stringResource(R.string.pfc_label_current_pf), vm.pfcPfCurrent, { vm.pfcPfCurrent = it }, "")
                PremiumInput(stringResource(R.string.pfc_label_target_pf), vm.pfcPfTarget, { vm.pfcPfTarget = it }, "")
                PhaseSelector(vm.pfcPhase) { vm.pfcPhase = it }
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                GlassResult(
                    title = stringResource(R.string.pfc_result_title),
                    value = resultText,
                    note = detailText,
                    reason = reasoning.ifEmpty { stringResource(R.string.pfc_reason_default) },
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
fun SettingsScreen(themeManager: ThemeManager? = null, prefs: UserPreferences? = null) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var showAbout by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val themeMode by themeManager?.themeFlow?.collectAsState(initial = ThemeMode.LIGHT)
        ?: remember { mutableStateOf(ThemeMode.LIGHT) }
    val isDarkMode = themeMode == ThemeMode.DARK

    val currentLanguageTag by prefs?.languageFlow?.collectAsState(initial = "")
        ?: remember { mutableStateOf("") }

    val languageOptions = listOf(
        "" to stringResource(R.string.language_system_default),
        "en" to stringResource(R.string.language_en),
        "es" to stringResource(R.string.language_es),
        "de" to stringResource(R.string.language_de),
        "fr" to stringResource(R.string.language_fr),
        "ar" to stringResource(R.string.language_ar),
        "ja" to stringResource(R.string.language_ja),
        "pt-BR" to stringResource(R.string.language_pt_br),
        "hi" to stringResource(R.string.language_hi),
        "it" to stringResource(R.string.language_it),
        "id" to stringResource(R.string.language_id)
    )

    val currentLanguageName = languageOptions.firstOrNull { it.first == currentLanguageTag }?.second
        ?: stringResource(R.string.language_system_default)

    val screenInfo = rememberScreenInfo()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomContentPadding = if (!screenInfo.isLandscape) navBarBottom + 96.dp else navBarBottom + 16.dp

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    bottom = bottomContentPadding
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = PremiumTheme.typography.headline,
                fontWeight = FontWeight.Bold,
                color = PremiumTheme.colors.primaryText
            )

            // Section 1: LANGUAGE
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.settings_language).uppercase(),
                    style = PremiumTheme.typography.label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PremiumBrandColors.ElectricalBlue,
                    modifier = Modifier.padding(start = 4.dp)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = PremiumTheme.colors.surface,
                    border = BorderStroke(1.dp, PremiumTheme.colors.border.copy(alpha = 0.5f)),
                    shadowElevation = PremiumElevation.Level1
                ) {
                    SettingsActionRow(
                        icon = Icons.Outlined.Translate,
                        title = stringResource(R.string.settings_language),
                        subtitle = currentLanguageName,
                        onClick = { showLanguageDialog = true }
                    )
                }
            }

            // Section 2: APPEARANCE
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.settings_section_appearance),
                    style = PremiumTheme.typography.label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PremiumBrandColors.ElectricalBlue,
                    modifier = Modifier.padding(start = 4.dp)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = PremiumTheme.colors.surface,
                    border = BorderStroke(1.dp, PremiumTheme.colors.border.copy(alpha = 0.5f)),
                    shadowElevation = PremiumElevation.Level1
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PremiumTheme.colors.softBlueSurface,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.DarkMode,
                                    contentDescription = stringResource(R.string.cd_dark_mode),
                                    tint = PremiumBrandColors.ElectricalBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_theme_dark),
                                style = PremiumTheme.typography.title,
                                fontWeight = FontWeight.SemiBold,
                                color = PremiumTheme.colors.primaryText
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.settings_theme_description),
                                style = PremiumTheme.typography.technicalCaption,
                                fontSize = 11.sp,
                                color = PremiumTheme.colors.secondaryText
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { checked ->
                                scope.launch {
                                    themeManager?.setTheme(if (checked) ThemeMode.DARK else ThemeMode.LIGHT)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PremiumBrandColors.ElectricalBlue,
                                uncheckedThumbColor = PremiumTheme.colors.secondaryText,
                                uncheckedTrackColor = PremiumTheme.colors.softBlueSurface
                            )
                        )
                    }
                }
            }

            // Section 3: ABOUT
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.settings_section_about),
                    style = PremiumTheme.typography.label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PremiumBrandColors.ElectricalBlue,
                    modifier = Modifier.padding(start = 4.dp)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = PremiumTheme.colors.surface,
                    border = BorderStroke(1.dp, PremiumTheme.colors.border.copy(alpha = 0.5f)),
                    shadowElevation = PremiumElevation.Level1
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsActionRow(
                            icon = Icons.Outlined.Info,
                            title = stringResource(R.string.settings_about),
                            subtitle = stringResource(R.string.settings_about_desc),
                            onClick = { showAbout = true }
                        )

                        HorizontalDivider(color = PremiumTheme.colors.border.copy(alpha = 0.4f), modifier = Modifier.padding(horizontal = 16.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = PremiumTheme.colors.softBlueSurface,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Verified,
                                        contentDescription = stringResource(R.string.cd_version),
                                        tint = PremiumBrandColors.ElectricalBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_about),
                                    style = PremiumTheme.typography.title,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PremiumTheme.colors.primaryText
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.settings_about_version_subtitle),
                                    style = PremiumTheme.typography.technicalCaption,
                                    fontSize = 11.sp,
                                    color = PremiumTheme.colors.secondaryText
                                )
                            }
                            Text(
                                text = BuildConfig.VERSION_NAME,
                                style = PremiumTheme.typography.label,
                                fontWeight = FontWeight.Bold,
                                color = PremiumBrandColors.ElectricalBlue
                            )
                        }
                    }
                }
            }

            // Section 4: SUPPORT & MORE
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.settings_section_support),
                    style = PremiumTheme.typography.label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PremiumBrandColors.ElectricalBlue,
                    modifier = Modifier.padding(start = 4.dp)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = PremiumTheme.colors.surface,
                    border = BorderStroke(1.dp, PremiumTheme.colors.border.copy(alpha = 0.5f)),
                    shadowElevation = PremiumElevation.Level1
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsActionRow(
                            icon = Icons.Outlined.StarRate,
                            title = stringResource(R.string.settings_rate_app),
                            subtitle = stringResource(R.string.settings_rate_app_desc),
                            onClick = { rateApp(context) }
                        )

                        Divider(color = PremiumTheme.colors.border.copy(alpha = 0.4f), modifier = Modifier.padding(horizontal = 16.dp))

                        SettingsActionRow(
                            icon = Icons.Outlined.Share,
                            title = stringResource(R.string.settings_share_app),
                            subtitle = stringResource(R.string.settings_share_app_desc),
                            onClick = { shareApp(context) }
                        )

                        Divider(color = PremiumTheme.colors.border.copy(alpha = 0.4f), modifier = Modifier.padding(horizontal = 16.dp))

                        SettingsActionRow(
                            icon = Icons.Outlined.Apps,
                            title = stringResource(R.string.settings_more_apps),
                            subtitle = stringResource(R.string.settings_more_apps_desc),
                            onClick = { moreApps(context) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }

    if (showAbout) {
        AboutDialog(onDismiss = { showAbout = false })
    }

    if (showLanguageDialog) {
        val dialogMaxHeight = (LocalConfiguration.current.screenHeightDp * 0.82f).dp
        val scrollState = rememberScrollState()
        AlertDialog(
            modifier = Modifier.heightIn(max = dialogMaxHeight),
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.settings_language), fontWeight = FontWeight.Bold) },
            text = {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        languageOptions.forEach { (tag, name) ->
                            val isSelected = (tag == currentLanguageTag)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        scope.launch {
                                            prefs?.setLanguage(tag)
                                            setAppLanguage(context, tag)
                                            showLanguageDialog = false
                                        }
                                    }
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = name,
                                    style = PremiumTheme.typography.body,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) PremiumBrandColors.ElectricalBlue else PremiumTheme.colors.primaryText
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = PremiumBrandColors.ElectricalBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Minimal floating circular scroll indicator (visible only when more content exists below)
                    AnimatedVisibility(
                        visible = scrollState.canScrollForward,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 2.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PremiumTheme.colors.softBlueSurface.copy(alpha = 0.95f),
                            border = BorderStroke(1.dp, PremiumTheme.colors.border),
                            shadowElevation = PremiumElevation.Level2,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = PremiumBrandColors.ElectricalBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = PremiumTheme.colors.softBlueSurface,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = PremiumBrandColors.ElectricalBlue,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = PremiumTheme.typography.title,
                fontWeight = FontWeight.SemiBold,
                color = PremiumTheme.colors.primaryText
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = PremiumTheme.typography.technicalCaption,
                fontSize = 11.sp,
                color = PremiumTheme.colors.secondaryText
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = PremiumTheme.colors.secondaryText.copy(alpha = 0.6f),
            modifier = Modifier.size(18.dp)
        )
    }
}

private fun android.content.Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

private fun rateApp(context: android.content.Context) {
    val activity = context.findActivity()
    if (activity == null) {
        openPlayStore(context)
        return
    }
    try {
        val manager = ReviewManagerFactory.create(context)
        manager.requestReviewFlow().addOnCompleteListener { task ->
            try {
                if (task.isSuccessful && task.result != null) {
                    manager.launchReviewFlow(activity, task.result)
                } else {
                    openPlayStore(context)
                }
            } catch (_: Exception) {
                openPlayStore(context)
            }
        }
    } catch (_: Exception) {
        openPlayStore(context)
    }
}

private fun openPlayStore(context: android.content.Context) {
    val appId = context.packageName
    val marketUri = Uri.parse("market://details?id=$appId")
    val webUri = Uri.parse("https://play.google.com/store/apps/details?id=$appId")
    val activity = context.findActivity()

    val marketIntent = Intent(Intent.ACTION_VIEW, marketUri).apply {
        if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
        if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    try {
        if (activity != null) {
            activity.startActivity(marketIntent)
        } else {
            context.startActivity(marketIntent)
        }
    } catch (_: Exception) {
        try {
            if (activity != null) {
                activity.startActivity(webIntent)
            } else {
                context.startActivity(webIntent)
            }
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open Play Store", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun shareApp(context: android.content.Context) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(
            Intent.EXTRA_TEXT,
            "Check out Electrical Calculator Pro \u2014 professional electrical calculator for Android!\nhttps://play.google.com/store/apps/details?id=${context.packageName}"
        )
    }
    val chooserIntent = Intent.createChooser(shareIntent, "Share Electrical Calculator Pro")
    val activity = context.findActivity()
    if (activity == null) {
        chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        if (activity != null) {
            activity.startActivity(chooserIntent)
        } else {
            context.startActivity(chooserIntent)
        }
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to share app", Toast.LENGTH_SHORT).show()
    }
}

private fun moreApps(context: android.content.Context) {
    val developerUrl = "https://play.google.com/store/apps/dev?id=6332864007738524197"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(developerUrl))
    val activity = context.findActivity()
    if (activity == null) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        if (activity != null) {
            activity.startActivity(intent)
        } else {
            context.startActivity(intent)
        }
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open developer page", Toast.LENGTH_SHORT).show()
    }
}

private fun openWebsite(context: android.content.Context) {
    val websiteUrl = "https://www.mncdeveloper.site/"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(websiteUrl))
    val activity = context.findActivity()
    if (activity == null) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        if (activity != null) {
            activity.startActivity(intent)
        } else {
            context.startActivity(intent)
        }
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open website", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val dialogMaxHeight = (LocalConfiguration.current.screenHeightDp * 0.85f).dp
    AlertDialog(
        modifier = Modifier.heightIn(max = dialogMaxHeight),
        onDismissRequest = onDismiss,
        icon = { Icon(painterResource(R.drawable.ic_logo), stringResource(R.string.cd_logo), modifier = Modifier.size(40.dp), tint = Color.Unspecified) },
        title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.app_developer), fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.app_description), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.app_version), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.app_copyright), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = stringResource(R.string.app_website),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { openWebsite(context) }
                )
                Text(
                    text = stringResource(R.string.app_email),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        val emailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@mncdev.com"))
                        val activity = context.findActivity()
                        if (activity == null) emailIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try {
                            if (activity != null) activity.startActivity(emailIntent)
                            else context.startActivity(emailIntent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "Unable to open email client", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } }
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
    val fillStr = if (fillPct != null) stringResource(R.string.conduit_fill_result_val, format(fillPct * 100)) else ""
    val limitStr = if (limit != null) stringResource(R.string.conduit_fill_limit_val, format(limit * 100)) else ""

    val statusLevel = when {
        fillPct == null -> null
        !isOverfill -> StatusLevel.PASS
        else -> StatusLevel.ERROR
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Build,
                title = stringResource(R.string.tool_conduit_fill_title),
                subtitle = stringResource(R.string.conduit_fill_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.CONDUIT_FILL.name, prefs) }
            ) {
                Text(stringResource(R.string.conduit_fill_label_type), style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    conduitNames.forEachIndexed { i, name ->
                        FilterChip(selected = vm.conduitType == i, onClick = { vm.conduitType = i }, label = { Text(name) })
                    }
                }

                Text(stringResource(R.string.conduit_fill_label_insulation), style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChip(selected = vm.conduitIsThhn, onClick = { vm.conduitIsThhn = true }, label = { Text("THHN") })
                    FilterChip(selected = !vm.conduitIsThhn, onClick = { vm.conduitIsThhn = false }, label = { Text("XHHW") })
                }

                Text(stringResource(R.string.conduit_fill_label_trade_size), style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tradeSizes.forEachIndexed { i, s ->
                        FilterChip(selected = vm.conduitSize == i, onClick = { vm.conduitSize = i }, label = { Text(s) })
                    }
                }

                PremiumInput(stringResource(R.string.conduit_fill_label_conductors), vm.conduitWires, { vm.conduitWires = it }, "")

                Text(stringResource(R.string.conduit_fill_label_conductor_size), style = PremiumTheme.typography.label, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    awgSizes.forEachIndexed { i, s ->
                        FilterChip(selected = vm.conduitAwg == i, onClick = { vm.conduitAwg = i }, label = { Text(s) })
                    }
                }
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                if (statusLevel != null) {
                    StatusBadge(
                        level = statusLevel,
                        text = if (statusLevel == StatusLevel.PASS) stringResource(R.string.conduit_fill_status_pass) else stringResource(R.string.conduit_fill_status_error)
                    )
                    Spacer(Modifier.height(PremiumSpacing.xs))
                }
                GlassResult(
                    title = "Conduit fill",
                    value = fillStr.ifEmpty { stringResource(R.string.msg_enter_values) },
                    note = status,
                    reason = stringResource(R.string.conduit_fill_reason_nec, limitStr, format(wireArea), format(conduitAreaMax)),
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
    val formulaP = if (priI != null) stringResource(R.string.transformer_step_ipri, format(kva!!), format(priV!!), format(k), format(priI)) else null
    val detail = if (secI != null) stringResource(R.string.transformer_detail_val, format(secI), format(scI ?: 0.0), format(imp ?: 0.0)) else ""
    val reason = "NEC 450.3: transformer protection. Primary OCPD at 125% (or next size). Secondary protection per Sec. 450.3(B). Fault current: I_sc = I_FLC \u00f7 (%Z/100)."

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Transform,
                title = stringResource(R.string.tool_transformer_title),
                subtitle = stringResource(R.string.transformer_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.TRANSFORMER.name, prefs) }
            ) {
                PhaseSelector(vm.xfmrPhase) { vm.xfmrPhase = it }
                PremiumInput(stringResource(R.string.transformer_label_kva), vm.xfmrKva, { vm.xfmrKva = it }, "kVA")
                PremiumInput(stringResource(R.string.transformer_label_pri_v), vm.xfmrPriV, { vm.xfmrPriV = it }, "V")
                PremiumInput(stringResource(R.string.transformer_label_sec_v), vm.xfmrSecV, { vm.xfmrSecV = it }, "V")
                PremiumInput(stringResource(R.string.transformer_label_impedance), vm.xfmrImp, { vm.xfmrImp = it }, "%Z")
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                GlassResult(
                    title = stringResource(R.string.transformer_result_title, pfName),
                    value = stringResource(R.string.transformer_result_val, format(priI ?: 0.0), format(secI ?: 0.0)),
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
                    explanation = stringResource(R.string.transformer_formula_explanation)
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
                title = stringResource(R.string.tool_grounding_title),
                subtitle = stringResource(R.string.grounding_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.GROUNDING.name, prefs) }
            ) {
                PremiumInput(stringResource(R.string.grounding_label_service_rating), vm.groundServiceSize, { vm.groundServiceSize = it }, "A")
                PremiumInput(stringResource(R.string.grounding_label_ocpd_rating), vm.groundOcpd, { vm.groundOcpd = it }, "A")
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                GlassResult(
                    title = stringResource(R.string.grounding_gec_title),
                    value = stringResource(R.string.grounding_result_gec, gecStr),
                    note = stringResource(R.string.grounding_note_service, vm.groundServiceSize),
                    reason = stringResource(R.string.grounding_gec_reason),
                    accent = PremiumBrandColors.ElectricalBlue
                )
                Spacer(Modifier.height(PremiumSpacing.sm))
                GlassResult(
                    title = stringResource(R.string.grounding_egc_title),
                    value = stringResource(R.string.grounding_result_egc, egcStrBuilder),
                    note = stringResource(R.string.grounding_note_ocpd, vm.groundOcpd),
                    reason = stringResource(R.string.grounding_egc_reason),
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

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Bolt,
                title = stringResource(R.string.tool_short_circuit_title),
                subtitle = stringResource(R.string.short_circuit_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.SHORT_CIRCUIT.name, prefs) }
            ) {
                PhaseSelector(vm.scPhase) { vm.scPhase = it }
                PremiumInput(stringResource(R.string.short_circuit_label_transformer_kva), vm.scXfmrKva, { vm.scXfmrKva = it }, "kVA")
                PremiumInput(stringResource(R.string.short_circuit_label_secondary_v), vm.scSecV, { vm.scSecV = it }, "V")
                PremiumInput(stringResource(R.string.short_circuit_label_impedance), vm.scImp, { vm.scImp = it }, "%Z")
                PremiumInput(stringResource(R.string.short_circuit_label_distance), vm.scDistance, { vm.scDistance = it }, "ft")
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                GlassResult(
                    title = stringResource(R.string.short_circuit_xfmr_title),
                    value = if (scAtXfmr != null) stringResource(R.string.short_circuit_xfmr_val, format(scAtXfmr)) else stringResource(R.string.msg_enter_values),
                    note = if (flc != null) stringResource(R.string.short_circuit_sec_flc_note, format(flc), format(imp ?: 0.0)) else stringResource(R.string.short_circuit_xfmr_reason),
                    reason = stringResource(R.string.short_circuit_xfmr_reason),
                    accent = PremiumBrandColors.ElectricalBlue
                )
                if (scAtPanel != null) {
                    Spacer(Modifier.height(PremiumSpacing.sm))
                    GlassResult(
                        title = stringResource(R.string.short_circuit_panel_title),
                        value = stringResource(R.string.short_circuit_panel_val, format(scAtPanel)),
                        note = stringResource(R.string.short_circuit_feeder_dist_note, format(d ?: 0.0)),
                        reason = stringResource(R.string.short_circuit_panel_reason),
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
                        "I_sc_xfmr" to stringResource(R.string.short_circuit_var_xfmr),
                        "I_FLC" to stringResource(R.string.short_circuit_var_flc) + " (${format(flc ?: 0.0)} A)",
                        "%Z" to stringResource(R.string.short_circuit_var_imp) + " (${format(imp ?: 0.0)}%)"
                    ),
                    steps = listOfNotNull(
                        stringResource(R.string.short_circuit_step_xfmr, format(scAtXfmr)),
                        if (scAtPanel != null) stringResource(R.string.short_circuit_step_panel, format(scAtPanel)) else null
                    ),
                    explanation = stringResource(R.string.short_circuit_formula_explanation)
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

    val serviceAmps = Regex("""\d+""").find(serviceSize)?.value?.toDoubleOrNull()
    val pct = if (serviceAmps != null) (minServiceA / serviceAmps * 100).toFloat() else null

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Home,
                title = stringResource(R.string.tool_service_load_title),
                subtitle = stringResource(R.string.service_load_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.SERVICE_LOAD.name, prefs) }
            ) {
                PremiumInput(stringResource(R.string.service_load_label_living_area), vm.slSqft, { vm.slSqft = it }, "sq ft")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = vm.slSmallAppliance, onCheckedChange = { vm.slSmallAppliance = it })
                    Spacer(Modifier.width(PremiumSpacing.xs))
                    Text(stringResource(R.string.service_load_label_small_appliance), style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = vm.slLaundry, onCheckedChange = { vm.slLaundry = it })
                    Spacer(Modifier.width(PremiumSpacing.xs))
                    Text(stringResource(R.string.service_load_label_laundry), style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                }

                PremiumInput(stringResource(R.string.service_load_label_range), vm.slRangeKw, { vm.slRangeKw = it }, "kW")
                PremiumInput(stringResource(R.string.service_load_label_dryer), vm.slDryerKw, { vm.slDryerKw = it }, "kW")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = vm.slHasAc, onCheckedChange = { vm.slHasAc = it })
                    Spacer(Modifier.width(PremiumSpacing.xs))
                    Text(stringResource(R.string.service_load_label_ac), style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                }
                if (vm.slHasAc) {
                    PremiumInput(stringResource(R.string.service_load_label_ac_size), vm.slAcTons, { vm.slAcTons = it }, "tons")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = vm.slHasHeat, onCheckedChange = { vm.slHasHeat = it })
                    Spacer(Modifier.width(PremiumSpacing.xs))
                    Text(stringResource(R.string.service_load_label_heat), style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                }
                if (vm.slHasHeat) {
                    PremiumInput(stringResource(R.string.service_load_label_heat_size), vm.slHeatKw, { vm.slHeatKw = it }, "kW")
                }
            }
        },
        results = {
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                GlassResult(
                    title = stringResource(R.string.service_load_result_title),
                    value = stringResource(R.string.service_load_result_val, format(totalLoad / 1000), serviceSize),
                    note = stringResource(R.string.service_load_detail_val, format(demandGen), format(rangeDemand), format(dryerDemand), format(hvacLoad)),
                    reason = stringResource(R.string.service_load_reason),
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
                title = stringResource(R.string.tool_nec_reference_title),
                subtitle = stringResource(R.string.nec_reference_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {},
        references = {
            ReferenceSection(title = stringResource(R.string.nec_reference_header_tables)) {
                InfoCard(stringResource(R.string.nec_reference_card_310_16)) {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                        Text("14 AWG: 20 A  |  12 AWG: 25 A  |  10 AWG: 35 A", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("8 AWG: 50 A  |  6 AWG: 65 A  |  4 AWG: 85 A", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("3 AWG: 100 A  |  2 AWG: 115 A  |  1 AWG: 130 A", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("1/0: 150 A  |  2/0: 175 A  |  3/0: 200 A  |  4/0: 230 A", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                    }
                }

                Spacer(Modifier.height(PremiumSpacing.sm))

                InfoCard(stringResource(R.string.nec_reference_card_250_66)) {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                        Text("100A service → 8 AWG  |  200A → 4 AWG  |  400A → 1/0 AWG", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("600A → 3/0 AWG  |  800A → 4/0 AWG", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                    }
                }

                Spacer(Modifier.height(PremiumSpacing.sm))

                InfoCard(stringResource(R.string.nec_reference_card_250_122)) {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                        Text("15A → 14 AWG  |  20A → 12 AWG  |  30–60A → 10 AWG", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("100A → 8 AWG  |  200A → 6 AWG  |  400A → 3 AWG", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                    }
                }

                Spacer(Modifier.height(PremiumSpacing.sm))

                InfoCard(stringResource(R.string.nec_reference_card_430_250)) {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                        Text("5 HP: 7.6 A  |  10 HP: 14 A  |  20 HP: 27 A  |  50 HP: 65 A", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                        Text("100 HP: 124 A  |  200 HP: 240 A", style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
                    }
                }

                Spacer(Modifier.height(PremiumSpacing.sm))

                InfoCard(stringResource(R.string.nec_reference_card_conduit_fill_limits)) {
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
