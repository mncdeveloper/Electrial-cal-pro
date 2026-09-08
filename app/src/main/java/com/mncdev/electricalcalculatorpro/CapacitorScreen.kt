package com.mncdev.electricalcalculatorpro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DoubleArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI

private fun fmt(v: Double): String = "%.4f".format(v)

@Composable
fun CapacitorScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val isReactance = !vm.capMode

    val capacitanceF = vm.capValue.toDoubleOrNull()?.let {
        val unit = CapacitanceUnit.entries.getOrNull(vm.capUnit) ?: CapacitanceUnit.muF
        it * unit.toF
    }
    val frequencyHz = vm.capFreq.toDoubleOrNull()?.let {
        val unit = FrequencyUnit.entries.getOrNull(vm.capFreqUnit) ?: FrequencyUnit.Hz
        it * unit.toHz
    }

    val capA = vm.capA.toDoubleOrNull()?.let {
        val unit = CapacitanceUnit.entries.getOrNull(vm.capUnitAB) ?: CapacitanceUnit.muF
        it * unit.toF
    }
    val capB = vm.capB.toDoubleOrNull()?.let {
        val unit = CapacitanceUnit.entries.getOrNull(vm.capUnitAB) ?: CapacitanceUnit.muF
        it * unit.toF
    }

    val reactance = if (capacitanceF != null && frequencyHz != null && capacitanceF > 0 && frequencyHz > 0)
        1.0 / (2.0 * PI * frequencyHz * capacitanceF)
    else null

    val eqCapacitance = if (capA != null && capB != null && capA > 0 && capB > 0) {
        if (vm.capSeries) (capA * capB) / (capA + capB) else capA + capB
    } else null

    val reactanceFormatted = reactance?.let { UnitConverter.formatResistance(it) } ?: ""

    val warnCapGtZero = stringResource(R.string.capacitor_warn_cap_gt_zero)
    val warnFreqGtZero = stringResource(R.string.capacitor_warn_freq_gt_zero)
    val warnCapAGtZero = stringResource(R.string.capacitor_warn_cap_a_gt_zero)
    val warnCapBGtZero = stringResource(R.string.capacitor_warn_cap_b_gt_zero)

    val warnings = buildList {
        if (capacitanceF != null && capacitanceF <= 0) add(warnCapGtZero)
        if (frequencyHz != null && frequencyHz <= 0) add(warnFreqGtZero)
        if (capA != null && capA <= 0) add(warnCapAGtZero)
        if (capB != null && capB <= 0) add(warnCapBGtZero)
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.DoubleArrow,
                title = stringResource(R.string.tool_capacitor_title),
                subtitle = stringResource(R.string.capacitor_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.CAPACITOR.name, prefs) }
            ) {
                SegmentSelector(
                    options = listOf(stringResource(R.string.capacitor_mode_reactance), stringResource(R.string.capacitor_mode_series_parallel)),
                    selectedIndex = if (isReactance) 0 else 1,
                    onSelect = { vm.capMode = (it == 1) }
                )

                if (isReactance) {
                    PremiumInput(stringResource(R.string.capacitor_label_capacitance), vm.capValue, { vm.capValue = it }, "")
                    UnitSelector(
                        selected = vm.capUnit,
                        options = CapacitanceUnit.entries.indices.toList(),
                        label = { i -> CapacitanceUnit.entries[i].label },
                        onSelect = { vm.capUnit = it }
                    )

                    PremiumInput(stringResource(R.string.capacitor_label_frequency), vm.capFreq, { vm.capFreq = it }, "")
                    UnitSelector(
                        selected = vm.capFreqUnit,
                        options = FrequencyUnit.entries.indices.toList(),
                        label = { i -> FrequencyUnit.entries[i].label },
                        onSelect = { vm.capFreqUnit = it }
                    )
                } else {
                    PremiumInput(stringResource(R.string.capacitor_label_cap_a), vm.capA, { vm.capA = it }, "")
                    PremiumInput(stringResource(R.string.capacitor_label_cap_b), vm.capB, { vm.capB = it }, "")
                    UnitSelector(
                        selected = vm.capUnitAB,
                        options = CapacitanceUnit.entries.indices.toList(),
                        label = { i -> CapacitanceUnit.entries[i].label },
                        onSelect = { vm.capUnitAB = it }
                    )

                    SegmentSelector(
                        options = listOf(stringResource(R.string.capacitor_mode_series), stringResource(R.string.capacitor_mode_parallel)),
                        selectedIndex = if (vm.capSeries) 0 else 1,
                        onSelect = { vm.capSeries = (it == 0) }
                    )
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
                if (isReactance) {
                    GlassResult(
                        title = stringResource(R.string.capacitor_result_reactance),
                        value = if (reactance != null && reactance.isFinite()) stringResource(R.string.capacitor_result_xc_val, fmt(reactance)) else stringResource(R.string.msg_enter_valid_inputs),
                        note = reactanceFormatted,
                        reason = stringResource(R.string.capacitor_reason_reactance),
                        accent = PremiumBrandColors.ElectricalBlue
                    )
                } else {
                    GlassResult(
                        title = if (vm.capSeries) stringResource(R.string.capacitor_result_eq_series) else stringResource(R.string.capacitor_result_eq_parallel),
                        value = if (eqCapacitance != null) UnitConverter.formatCapacitance(eqCapacitance) else stringResource(R.string.msg_enter_valid_inputs),
                        note = stringResource(R.string.capacitor_note_detail, UnitConverter.formatCapacitance(capA ?: 0.0), UnitConverter.formatCapacitance(capB ?: 0.0)),
                        reason = if (vm.capSeries) stringResource(R.string.capacitor_reason_series) else stringResource(R.string.capacitor_reason_parallel),
                        accent = PremiumBrandColors.ElectricalBlue
                    )
                }
            }
        },
        formula = if (isReactance && reactance != null) {
            {
                FormulaPanel(
                    formula = "Xc = 1 / (2π × f × C)",
                    variables = listOf(
                        "Xc" to stringResource(R.string.capacitor_var_xc_val, reactanceFormatted),
                        "f" to stringResource(R.string.capacitor_var_f_val, fmt(frequencyHz ?: 0.0)),
                        "C" to stringResource(R.string.capacitor_var_c_val, UnitConverter.formatCapacitance(capacitanceF ?: 0.0))
                    ),
                    steps = listOf(
                        "Xc = 1 / (2 × π × f × C)",
                        stringResource(R.string.capacitor_step_xc_1, fmt(frequencyHz ?: 0.0), UnitConverter.formatCapacitance(capacitanceF ?: 0.0)),
                        stringResource(R.string.capacitor_step_xc_2, fmt(2.0 * PI * (frequencyHz ?: 0.0) * (capacitanceF ?: 0.0))),
                        "Xc = $reactanceFormatted"
                    ),
                    explanation = stringResource(R.string.capacitor_formula_explanation_reactance)
                )
            }
        } else if (!isReactance && eqCapacitance != null) {
            {
                val formulaStr = if (vm.capSeries) "Ceq = (C1 × C2) / (C1 + C2)" else "Ceq = C1 + C2"
                FormulaPanel(
                    formula = formulaStr,
                    variables = listOf(
                        "C1" to stringResource(R.string.capacitor_var_ca_val, UnitConverter.formatCapacitance(capA ?: 0.0)),
                        "C2" to stringResource(R.string.capacitor_var_cb_val, UnitConverter.formatCapacitance(capB ?: 0.0)),
                        "Ceq" to stringResource(R.string.capacitor_var_ceq_val, UnitConverter.formatCapacitance(eqCapacitance))
                    ),
                    steps = if (vm.capSeries) listOf(
                        "Ceq = (C1 × C2) / (C1 + C2)",
                        stringResource(R.string.capacitor_step_ceq_1, fmt(capA ?: 0.0), fmt(capB ?: 0.0), fmt(capA ?: 0.0), fmt(capB ?: 0.0)),
                        stringResource(R.string.capacitor_step_ceq_2, fmt((capA ?: 0.0) * (capB ?: 0.0)), fmt((capA ?: 0.0) + (capB ?: 0.0))),
                        "Ceq = ${UnitConverter.formatCapacitance(eqCapacitance)}"
                    ) else listOf(
                        "Ceq = C1 + C2",
                        stringResource(R.string.capacitor_step_par_1, UnitConverter.formatCapacitance(capA ?: 0.0), UnitConverter.formatCapacitance(capB ?: 0.0)),
                        "Ceq = ${UnitConverter.formatCapacitance(eqCapacitance)}"
                    ),
                    explanation = if (vm.capSeries)
                        stringResource(R.string.capacitor_formula_explanation_series)
                    else
                        stringResource(R.string.capacitor_formula_explanation_parallel)
                )
            }
        } else null
    )
}
