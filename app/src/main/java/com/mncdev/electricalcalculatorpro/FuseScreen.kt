package com.mncdev.electricalcalculatorpro

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val loadTypes = listOf("Continuous Load (125%)", "Motor Starting (150%)", "Lighting (125%)", "Electronics (110%)", "Motor Heavy Duty (175%)", "Transformer Inrush (125%)", "Control Circuit (150%)")
private val loadMultipliers = listOf(1.25, 1.50, 1.25, 1.10, 1.75, 1.25, 1.50)

private fun fmt(v: Double): String = "%.1f".format(v)

@Composable
fun FuseScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val loadCurrent = vm.fuseLoadCurrent
    val currentUnit = vm.fuseCurrentUnit
    val loadTypeIndex = vm.fuseLoadType

    val currentAmps = loadCurrent.toDoubleOrNull()?.let {
        if (currentUnit == 0) it else it / 1000.0
    }

    val loadValid = currentAmps != null && currentAmps > 0

    val minAmps = if (loadValid) currentAmps * loadMultipliers[loadTypeIndex] else null

    val recommended = minAmps?.let { UnitConverter.nextStandardFuse(it) }

    val nextHigher = recommended?.let { rec ->
        val idx = UnitConverter.standardFuses.indexOf(rec)
        if (idx >= 0 && idx < UnitConverter.standardFuses.size - 1) UnitConverter.standardFuses[idx + 1]
        else null
    }

    val safetyMargin = if (recommended != null && currentAmps != null && currentAmps > 0)
        recommended / currentAmps * 100
    else null

    val warnings = buildList {
        if (recommended != null && currentAmps != null) {
            if (recommended < currentAmps) add("Warning: Fuse is undersized — load (${fmt(currentAmps)} A) exceeds fuse rating (${fmt(recommended)} A)")
        }
        if (safetyMargin != null && safetyMargin > 150) add("Warning: Fuse may be oversized (${fmt(safetyMargin)}% of load) — consider a tighter rating")
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Shield,
                title = "Fuse",
                subtitle = "Recommend proper fuse size for your load",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.FUSE.name, prefs) }
            ) {
                PremiumInput("Load Current", loadCurrent, { vm.fuseLoadCurrent = it }, if (currentUnit == 0) "A" else "mA")

                SegmentSelector(
                    options = listOf("A (Amps)", "mA (Milliamps)"),
                    selectedIndex = currentUnit,
                    onSelect = { vm.fuseCurrentUnit = it }
                )

                LoadTypeDropdown(loadTypeIndex) { vm.fuseLoadType = it }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.md)) {
                    Button(
                        onClick = { },
                        enabled = loadValid,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(PremiumRadius.small)
                    ) { Text("Calculate", style = PremiumTheme.typography.label) }
                    OutlinedButton(
                        onClick = {
                            vm.fuseLoadCurrent = ""
                            vm.fuseCurrentUnit = 0
                            vm.fuseLoadType = 0
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(PremiumRadius.small)
                    ) { Text("Clear", style = PremiumTheme.typography.label) }
                }

                if (warnings.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.xs)) {
                        warnings.forEach { warning ->
                            StatusBadge(level = StatusLevel.WARNING, text = warning)
                        }
                    }
                }
            }
        },
        results = {
            ResultSection(title = "CALCULATED RESULT") {
                GlassResult(
                    title = "Recommended Fuse Size",
                    value = if (recommended != null) "${fmt(recommended)} A" else "Enter valid inputs",
                    note = "${loadTypes[loadTypeIndex]}  •  Minimum needed: ${fmt(minAmps ?: 0.0)} A",
                    reason = "Standard fuse rating selected to accommodate load current and starting inrush multiplier.",
                    accent = PremiumBrandColors.ElectricalBlue
                )

                if (nextHigher != null) {
                    Spacer(Modifier.height(PremiumSpacing.sm))
                    GlassResult(
                        title = "Next Standard Fuse Size",
                        value = "${fmt(nextHigher)} A",
                        note = "Alternative higher standard rating",
                        accent = PremiumBrandColors.ElectricalBlue
                    )
                }

                if (safetyMargin != null) {
                    Spacer(Modifier.height(PremiumSpacing.sm))
                    GlassResult(
                        title = "Safety Margin",
                        value = "${fmt(safetyMargin)}%",
                        note = "Fuse rating is ${fmt(safetyMargin)}% of actual load current",
                        accent = PremiumBrandColors.ElectricalBlue
                    )
                }
            }
        },
        formula = if (loadValid && minAmps != null && recommended != null) {
            {
                FormulaPanel(
                    formula = "Fuse ≥ Load × SafetyFactor",
                    variables = listOf(
                        "Load" to "Load current (${fmt(currentAmps ?: 0.0)} A)",
                        "SafetyFactor" to "${loadTypes[loadTypeIndex]} factor: ${fmt(loadMultipliers[loadTypeIndex])}",
                        "Fuse" to "Selected standard fuse (${fmt(recommended)} A)"
                    ),
                    steps = buildList {
                        add("Minimum amps = Load × Safety Factor")
                        add("${fmt(currentAmps ?: 0.0)} × ${fmt(loadMultipliers[loadTypeIndex])} = ${fmt(minAmps)} A")
                        add("Select standard fuse ≥ ${fmt(minAmps)} A")
                        add("Recommended: ${fmt(recommended)} A")
                        if (nextHigher != null) add("Alternative: ${fmt(nextHigher)} A")
                    },
                    explanation = "NEC recommends fuses at 125% of continuous load. Motor loads may need up to 175% for starting current. Always select a standard fuse size at or above the calculated minimum rating."
                )
            }
        } else null
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoadTypeDropdown(selectedIndex: Int, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = loadTypes[selectedIndex],
            onValueChange = {},
            readOnly = true,
            label = { Text("Load Type", style = PremiumTheme.typography.label, color = PremiumTheme.colors.secondaryText) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            textStyle = PremiumTheme.typography.body.copy(fontWeight = FontWeight.SemiBold, color = PremiumTheme.colors.primaryText),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PremiumTheme.colors.softBlueSurface,
                unfocusedContainerColor = PremiumTheme.colors.surface,
                focusedBorderColor = PremiumBrandColors.ElectricalBlue,
                unfocusedBorderColor = PremiumTheme.colors.border
            ),
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(PremiumRadius.small)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(PremiumTheme.colors.surface)
        ) {
            loadTypes.forEachIndexed { index, type ->
                DropdownMenuItem(
                    text = { Text(type, style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText) },
                    onClick = { onSelect(index); expanded = false }
                )
            }
        }
    }
}
