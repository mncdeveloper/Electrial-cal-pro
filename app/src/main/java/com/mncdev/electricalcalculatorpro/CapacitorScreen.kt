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

    val warnings = buildList {
        if (capacitanceF != null && capacitanceF <= 0) add("Capacitance must be greater than zero")
        if (frequencyHz != null && frequencyHz <= 0) add("Frequency must be greater than zero")
        if (capA != null && capA <= 0) add("Capacitor A must be greater than zero")
        if (capB != null && capB <= 0) add("Capacitor B must be greater than zero")
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.DoubleArrow,
                title = "Capacitor",
                subtitle = "Reactance & Series/Parallel calculations",
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = "INPUT PARAMETERS",
                action = { StarButton(Screen.CAPACITOR.name, prefs) }
            ) {
                SegmentSelector(
                    options = listOf("Reactance Xc", "Series / Parallel"),
                    selectedIndex = if (isReactance) 0 else 1,
                    onSelect = { vm.capMode = (it == 1) }
                )

                if (isReactance) {
                    PremiumInput("Capacitance", vm.capValue, { vm.capValue = it }, "")
                    UnitSelector(
                        selected = vm.capUnit,
                        options = CapacitanceUnit.entries.indices.toList(),
                        label = { i -> CapacitanceUnit.entries[i].label },
                        onSelect = { vm.capUnit = it }
                    )

                    PremiumInput("Frequency", vm.capFreq, { vm.capFreq = it }, "")
                    UnitSelector(
                        selected = vm.capFreqUnit,
                        options = FrequencyUnit.entries.indices.toList(),
                        label = { i -> FrequencyUnit.entries[i].label },
                        onSelect = { vm.capFreqUnit = it }
                    )
                } else {
                    PremiumInput("Capacitor A", vm.capA, { vm.capA = it }, "")
                    PremiumInput("Capacitor B", vm.capB, { vm.capB = it }, "")
                    UnitSelector(
                        selected = vm.capUnitAB,
                        options = CapacitanceUnit.entries.indices.toList(),
                        label = { i -> CapacitanceUnit.entries[i].label },
                        onSelect = { vm.capUnitAB = it }
                    )

                    SegmentSelector(
                        options = listOf("Series", "Parallel"),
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
            ResultSection(title = "CALCULATED RESULT") {
                if (isReactance) {
                    GlassResult(
                        title = "Capacitive Reactance",
                        value = if (reactance != null && reactance.isFinite()) "${fmt(reactance)} Ω" else "Enter valid inputs",
                        note = reactanceFormatted,
                        reason = "Capacitive reactance decreases as frequency or capacitance increases.",
                        accent = PremiumBrandColors.ElectricalBlue
                    )
                } else {
                    GlassResult(
                        title = if (vm.capSeries) "Equivalent Capacitance (Series)" else "Equivalent Capacitance (Parallel)",
                        value = if (eqCapacitance != null) UnitConverter.formatCapacitance(eqCapacitance) else "Enter valid inputs",
                        note = "C1 = ${UnitConverter.formatCapacitance(capA ?: 0.0)}  •  C2 = ${UnitConverter.formatCapacitance(capB ?: 0.0)}",
                        reason = if (vm.capSeries) "In series, Ceq = (C1 × C2) / (C1 + C2)." else "In parallel, Ceq = C1 + C2.",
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
                        "Xc" to "Capacitive reactance (${reactanceFormatted})",
                        "f" to "Frequency (${fmt(frequencyHz ?: 0.0)} Hz)",
                        "C" to "Capacitance (${UnitConverter.formatCapacitance(capacitanceF ?: 0.0)})"
                    ),
                    steps = listOf(
                        "Xc = 1 / (2 × π × f × C)",
                        "Xc = 1 / (2 × π × ${fmt(frequencyHz ?: 0.0)} × ${UnitConverter.formatCapacitance(capacitanceF ?: 0.0)})",
                        "Xc = 1 / ${fmt(2.0 * PI * (frequencyHz ?: 0.0) * (capacitanceF ?: 0.0))}",
                        "Xc = $reactanceFormatted"
                    ),
                    explanation = "Capacitive reactance decreases as frequency or capacitance increases. At DC (f = 0), a capacitor acts as an open circuit (infinite Xc). At very high frequencies, it approaches a short circuit."
                )
            }
        } else if (!isReactance && eqCapacitance != null) {
            {
                val formulaStr = if (vm.capSeries) "Ceq = (C1 × C2) / (C1 + C2)" else "Ceq = C1 + C2"
                FormulaPanel(
                    formula = formulaStr,
                    variables = listOf(
                        "C1" to "Capacitor A (${UnitConverter.formatCapacitance(capA ?: 0.0)})",
                        "C2" to "Capacitor B (${UnitConverter.formatCapacitance(capB ?: 0.0)})",
                        "Ceq" to "Equivalent capacitance (${UnitConverter.formatCapacitance(eqCapacitance)})"
                    ),
                    steps = if (vm.capSeries) listOf(
                        "Ceq = (C1 × C2) / (C1 + C2)",
                        "Ceq = (${fmt(capA ?: 0.0)} × ${fmt(capB ?: 0.0)}) / (${fmt(capA ?: 0.0)} + ${fmt(capB ?: 0.0)})",
                        "Ceq = ${fmt((capA ?: 0.0) * (capB ?: 0.0))} / ${fmt((capA ?: 0.0) + (capB ?: 0.0))}",
                        "Ceq = ${UnitConverter.formatCapacitance(eqCapacitance)}"
                    ) else listOf(
                        "Ceq = C1 + C2",
                        "Ceq = ${UnitConverter.formatCapacitance(capA ?: 0.0)} + ${UnitConverter.formatCapacitance(capB ?: 0.0)}",
                        "Ceq = ${UnitConverter.formatCapacitance(eqCapacitance)}"
                    ),
                    explanation = if (vm.capSeries)
                        "In series, the total capacitance is always less than the smallest capacitor."
                    else
                        "In parallel, capacitances add directly as effective plate area increases."
                )
            }
        } else null
    )
}
