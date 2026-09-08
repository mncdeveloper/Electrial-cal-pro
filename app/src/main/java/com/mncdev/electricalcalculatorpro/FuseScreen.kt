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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
private fun getLoadTypes(): List<String> = listOf(
    stringResource(R.string.fuse_type_continuous),
    stringResource(R.string.fuse_type_motor_starting),
    stringResource(R.string.fuse_type_lighting),
    stringResource(R.string.fuse_type_electronics),
    stringResource(R.string.fuse_type_motor_heavy),
    stringResource(R.string.fuse_type_transformer),
    stringResource(R.string.fuse_type_control)
)

private val loadMultipliers = listOf(1.25, 1.50, 1.25, 1.10, 1.75, 1.25, 1.50)

private fun fmt(v: Double): String = "%.1f".format(v)

@Composable
fun FuseScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val loadTypes = getLoadTypes()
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

    val warnUndersized = if (recommended != null && currentAmps != null && recommended < currentAmps)
        stringResource(R.string.fuse_warn_undersized, fmt(currentAmps), fmt(recommended))
    else null

    val warnOversized = if (safetyMargin != null && safetyMargin > 150)
        stringResource(R.string.fuse_warn_oversized, fmt(safetyMargin))
    else null

    val warnings = buildList {
        if (warnUndersized != null) add(warnUndersized)
        if (warnOversized != null) add(warnOversized)
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Shield,
                title = stringResource(R.string.tool_fuse_title),
                subtitle = stringResource(R.string.fuse_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.FUSE.name, prefs) }
            ) {
                PremiumInput(stringResource(R.string.fuse_label_load_current), loadCurrent, { vm.fuseLoadCurrent = it }, if (currentUnit == 0) "A" else "mA")

                SegmentSelector(
                    options = listOf(stringResource(R.string.fuse_unit_amps), stringResource(R.string.fuse_unit_milliamps)),
                    selectedIndex = currentUnit,
                    onSelect = { vm.fuseCurrentUnit = it }
                )

                LoadTypeDropdown(loadTypeIndex, loadTypes) { vm.fuseLoadType = it }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.md)) {
                    Button(
                        onClick = { },
                        enabled = loadValid,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(PremiumRadius.small)
                    ) { Text(stringResource(R.string.action_calculate), style = PremiumTheme.typography.label) }
                    OutlinedButton(
                        onClick = {
                            vm.fuseLoadCurrent = ""
                            vm.fuseCurrentUnit = 0
                            vm.fuseLoadType = 0
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(PremiumRadius.small)
                    ) { Text(stringResource(R.string.action_clear), style = PremiumTheme.typography.label) }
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
            ResultSection(title = stringResource(R.string.header_calculated_result)) {
                GlassResult(
                    title = stringResource(R.string.fuse_result_recommended),
                    value = if (recommended != null) stringResource(R.string.fuse_result_recommended_val, fmt(recommended)) else stringResource(R.string.msg_enter_valid_inputs),
                    note = stringResource(R.string.fuse_note_recommended, loadTypes[loadTypeIndex], fmt(minAmps ?: 0.0)),
                    reason = stringResource(R.string.fuse_reason_recommended),
                    accent = PremiumBrandColors.ElectricalBlue
                )

                if (nextHigher != null) {
                    Spacer(Modifier.height(PremiumSpacing.sm))
                    GlassResult(
                        title = stringResource(R.string.fuse_result_next_higher),
                        value = stringResource(R.string.fuse_result_next_higher_val, fmt(nextHigher)),
                        note = stringResource(R.string.fuse_note_next_higher),
                        accent = PremiumBrandColors.ElectricalBlue
                    )
                }

                if (safetyMargin != null) {
                    Spacer(Modifier.height(PremiumSpacing.sm))
                    GlassResult(
                        title = stringResource(R.string.fuse_result_safety_margin),
                        value = stringResource(R.string.fuse_result_safety_margin_val, fmt(safetyMargin)),
                        note = stringResource(R.string.fuse_note_safety_margin, fmt(safetyMargin)),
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
                        "Load" to stringResource(R.string.fuse_var_load_val, fmt(currentAmps ?: 0.0)),
                        "SafetyFactor" to stringResource(R.string.fuse_var_factor_val, loadTypes[loadTypeIndex], fmt(loadMultipliers[loadTypeIndex])),
                        "Fuse" to stringResource(R.string.fuse_var_selected_val, fmt(recommended))
                    ),
                    steps = buildList {
                        add("Minimum amps = Load × Safety Factor")
                        add(stringResource(R.string.fuse_step_min_amps, fmt(currentAmps ?: 0.0), fmt(loadMultipliers[loadTypeIndex]), fmt(minAmps)))
                        add(stringResource(R.string.fuse_step_select_std, fmt(minAmps)))
                        add(stringResource(R.string.fuse_step_recommended, fmt(recommended)))
                        if (nextHigher != null) add(stringResource(R.string.fuse_step_alternative, fmt(nextHigher)))
                    },
                    explanation = stringResource(R.string.fuse_formula_explanation)
                )
            }
        } else null
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoadTypeDropdown(selectedIndex: Int, loadTypes: List<String>, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = loadTypes.getOrElse(selectedIndex) { "" },
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.fuse_label_load_type), style = PremiumTheme.typography.label, color = PremiumTheme.colors.secondaryText) },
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
