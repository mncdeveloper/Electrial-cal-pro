package com.mncdev.electricalcalculatorpro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DoubleArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI

private val CapacitorHero = Color(0xFF00ACC1)

private fun fmt(v: Double): String = "%.4f".format(v)

@OptIn(ExperimentalMaterial3Api::class)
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

    CalculatorPage(
        title = "Capacitor",
        subtitle = "Reactance & Series/Parallel calculations",
        heroIcon = Icons.Outlined.DoubleArrow,
        heroColor = CapacitorHero
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = isReactance,
                onClick = { vm.capMode = false },
                label = { Text("Reactance Xc") }
            )
            FilterChip(
                selected = !isReactance,
                onClick = { vm.capMode = true },
                label = { Text("Series / Parallel") }
            )
        }

        if (isReactance) {
            Input("Capacitance", vm.capValue, { vm.capValue = it }, "", onDone = null)
            UnitSelector(
                selected = vm.capUnit,
                options = CapacitanceUnit.entries.mapIndexed { i, _ -> i },
                label = { i -> CapacitanceUnit.entries[i].label },
                onSelect = { vm.capUnit = it }
            )

            Spacer(Modifier.height(4.dp))

            Input("Frequency", vm.capFreq, { vm.capFreq = it }, "", onDone = null)
            UnitSelector(
                selected = vm.capFreqUnit,
                options = FrequencyUnit.entries.mapIndexed { i, _ -> i },
                label = { i -> FrequencyUnit.entries[i].label },
                onSelect = { vm.capFreqUnit = it }
            )

            if (warnings.isNotEmpty()) {
                warnings.forEach { warning ->
                    Text(
                        "⚠ $warning",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                }
            }

            if (reactance != null) {
                Spacer(Modifier.height(8.dp))
                EnhancedResultCard(
                    title = "Capacitive Reactance",
                    value = if (reactance.isFinite()) fmt(reactance) else "0",
                    unit = "Ω",
                    recommendation = reactanceFormatted
                )
                Spacer(Modifier.height(8.dp))
                FormulaPanel(
                    formula = "Xc = 1 / (2π × f × C)",
                    variables = listOf(
                        "Xc" to "Capacitive reactance (${reactanceFormatted})",
                        "f" to "Frequency (${fmt(frequencyHz ?: 0.0)} Hz)",
                        "C" to "Capacitance (${UnitConverter.formatCapacitance(capacitanceF ?: 0.0)})"
                    ),
                    steps = buildList {
                        add("Xc = 1 / (2 × π × f × C)")
                        add("Xc = 1 / (2 × π × ${fmt(frequencyHz ?: 0.0)} × ${UnitConverter.formatCapacitance(capacitanceF ?: 0.0)})")
                        add("Xc = 1 / ${fmt(2.0 * PI * (frequencyHz ?: 0.0) * (capacitanceF ?: 0.0))}")
                        add("Xc = $reactanceFormatted")
                    },
                    explanation = "Capacitive reactance decreases as frequency or capacitance increases. " +
                            "At DC (f = 0), a capacitor acts as an open circuit (infinite Xc). " +
                            "At very high frequencies, it approaches a short circuit (Xc → 0)."
                )
            }
        } else {
            Input("Capacitor A", vm.capA, { vm.capA = it }, "", onDone = null)
            Input("Capacitor B", vm.capB, { vm.capB = it }, "", onDone = null)
            UnitSelector(
                selected = vm.capUnitAB,
                options = CapacitanceUnit.entries.mapIndexed { i, _ -> i },
                label = { i -> CapacitanceUnit.entries[i].label },
                onSelect = { vm.capUnitAB = it }
            )

            Spacer(Modifier.height(4.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = vm.capSeries,
                    onClick = { vm.capSeries = true },
                    label = { Text("Series") }
                )
                FilterChip(
                    selected = !vm.capSeries,
                    onClick = { vm.capSeries = false },
                    label = { Text("Parallel") }
                )
            }

            if (warnings.isNotEmpty()) {
                warnings.forEach { warning ->
                    Text(
                        "⚠ $warning",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    )
                }
            }

            if (eqCapacitance != null) {
                Spacer(Modifier.height(8.dp))
                EnhancedResultCard(
                    title = if (vm.capSeries) "Equivalent Capacitance (Series)" else "Equivalent Capacitance (Parallel)",
                    value = UnitConverter.formatCapacitance(eqCapacitance),
                    unit = "",
                    recommendation = buildString {
                        append("C1 = ${UnitConverter.formatCapacitance(capA ?: 0.0)}")
                        append("  •  C2 = ${UnitConverter.formatCapacitance(capB ?: 0.0)}")
                    }
                )
                Spacer(Modifier.height(8.dp))
                val formula = if (vm.capSeries) "Ceq = (C1 × C2) / (C1 + C2)" else "Ceq = C1 + C2"
                FormulaPanel(
                    formula = formula,
                    variables = listOf(
                        "C1" to "Capacitor A (${UnitConverter.formatCapacitance(capA ?: 0.0)})",
                        "C2" to "Capacitor B (${UnitConverter.formatCapacitance(capB ?: 0.0)})",
                        "Ceq" to "Equivalent capacitance (${UnitConverter.formatCapacitance(eqCapacitance)})"
                    ),
                    steps = buildList {
                        if (vm.capSeries) {
                            add("Ceq = (C1 × C2) / (C1 + C2)")
                            add("Ceq = (${fmt(capA ?: 0.0)} × ${fmt(capB ?: 0.0)}) / (${fmt(capA ?: 0.0)} + ${fmt(capB ?: 0.0)})")
                            add("Ceq = ${fmt((capA ?: 0.0) * (capB ?: 0.0))} / ${fmt((capA ?: 0.0) + (capB ?: 0.0))}")
                            add("Ceq = ${UnitConverter.formatCapacitance(eqCapacitance)}")
                        } else {
                            add("Ceq = C1 + C2")
                            add("Ceq = ${UnitConverter.formatCapacitance(capA ?: 0.0)} + ${UnitConverter.formatCapacitance(capB ?: 0.0)}")
                            add("Ceq = ${UnitConverter.formatCapacitance(eqCapacitance)}")
                        }
                    },
                    explanation = if (vm.capSeries)
                        "In series, the total capacitance is always less than the smallest capacitor. " +
                                "This is because series capacitors share the same charge but divide the voltage, " +
                                "reducing the effective ability to store charge."
                    else
                        "In parallel, capacitances add directly. This increases total capacitance because " +
                                "the plate area effectively increases while the distance between plates remains unchanged."
                )
            }
        }
    }
}
