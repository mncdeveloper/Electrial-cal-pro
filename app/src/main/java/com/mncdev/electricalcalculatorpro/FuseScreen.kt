package com.mncdev.electricalcalculatorpro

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val loadTypes = listOf("Continuous Load (125%)", "Motor Starting (150%)", "Lighting (125%)", "Electronics (110%)", "Motor Heavy Duty (175%)", "Transformer Inrush (125%)", "Control Circuit (150%)")
private val loadMultipliers = listOf(1.25, 1.50, 1.25, 1.10, 1.75, 1.25, 1.50)

private val FuseRed = Color(0xFFE53935)

private fun fmt(v: Double): String = "%.1f".format(v)

@OptIn(ExperimentalMaterial3Api::class)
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

    CalculatorPage(
        title = "Fuse",
        subtitle = "Recommend proper fuse size for your load",
        heroIcon = Icons.Outlined.Shield,
        heroColor = FuseRed
    ) {
        Input("Load Current", loadCurrent, { vm.fuseLoadCurrent = it }, if (currentUnit == 0) "A" else "mA")

        UnitSelector(
            selected = currentUnit,
            options = listOf(0, 1),
            label = { if (it == 0) "A (Amps)" else "mA (Milliamps)" },
            onSelect = { vm.fuseCurrentUnit = it }
        )

        Spacer(Modifier.height(4.dp))

        LoadTypeDropdown(loadTypeIndex) { vm.fuseLoadType = it }

        Spacer(Modifier.height(4.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { },
                enabled = loadValid,
                modifier = Modifier.weight(1f)
            ) { Text("Calculate") }
            OutlinedButton(
                onClick = {
                    vm.fuseLoadCurrent = ""
                    vm.fuseCurrentUnit = 0
                    vm.fuseLoadType = 0
                },
                modifier = Modifier.weight(1f)
            ) { Text("Clear") }
        }

        if (warnings.isNotEmpty()) {
            warnings.forEach { warning ->
                Text(
                    warning,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                )
            }
        }

        if (loadValid && minAmps != null && recommended != null) {
            Spacer(Modifier.height(8.dp))

            EnhancedResultCard(
                title = "Recommended Fuse Size",
                value = fmt(recommended),
                unit = "A",
                recommendation = "${loadTypes[loadTypeIndex]}  •  Minimum needed: ${fmt(minAmps)} A",
                formula = "Fuse ≥ Load × SafetyFactor",
                steps = buildList {
                    add("Load current: ${fmt(currentAmps ?: 0.0)} A")
                    add("Safety factor: ${fmt(loadMultipliers[loadTypeIndex])}")
                    add("Minimum rating: ${fmt(currentAmps ?: 0.0)} × ${fmt(loadMultipliers[loadTypeIndex])} = ${fmt(minAmps)} A")
                    add("Standard fuse selected: ${fmt(recommended)} A")
                    if (nextHigher != null) add("Next standard size: ${fmt(nextHigher)} A")
                }
            )

            Spacer(Modifier.height(8.dp))

            if (nextHigher != null) {
                GlowCard(accent = FuseRed) {
                    Column(Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("Next Standard Fuse Size", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Text("${fmt(nextHigher)} A", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            if (safetyMargin != null) {
                Spacer(Modifier.height(8.dp))

                EnhancedResultCard(
                    title = "Safety Margin",
                    value = fmt(safetyMargin),
                    unit = "%",
                    recommendation = "Fuse rating is ${fmt(safetyMargin)}% of actual load current"
                )
            }

            Spacer(Modifier.height(8.dp))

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
    }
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
            label = { Text("Load Type") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            loadTypes.forEachIndexed { index, type ->
                DropdownMenuItem(
                    text = { Text(type) },
                    onClick = { onSelect(index); expanded = false }
                )
            }
        }
    }
}
