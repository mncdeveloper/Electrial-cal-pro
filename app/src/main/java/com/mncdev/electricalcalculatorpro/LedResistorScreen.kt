package com.mncdev.electricalcalculatorpro

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val LedHero = Color(0xFFFF6F00)
private val standardWattages = listOf(0.25, 0.5, 1.0, 2.0, 5.0)

private fun fmt(v: Double): String = if (v.isFinite()) "%.2f".format(v) else "0"

@Composable
fun LedResistorScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val supplyStr = vm.ledSupplyV
    val fwdStr = vm.ledFwdV
    val currentStr = vm.ledCurrent
    val seriesStr = vm.ledSeriesCount
    val currentUnit = vm.ledCurrentUnit

    val supplyV = supplyStr.toDoubleOrNull()
    val fwdV = fwdStr.toDoubleOrNull()
    val seriesCount = seriesStr.toIntOrNull() ?: 1

    val currentInAmps = currentStr.toDoubleOrNull()?.let {
        if (currentUnit == 0) it else it / 1000.0
    }

    val supplyValid = supplyV != null && supplyV > 0
    val fwdValid = fwdV != null && fwdV > 0
    val currentValid = currentInAmps != null && currentInAmps > 0
    val seriesValid = seriesCount != null && seriesCount >= 1

    val allValid = supplyValid && fwdValid && currentValid && seriesValid
    val fwdExceedsSupply = fwdValid && supplyValid && fwdV!! >= supplyV!!

    val voltageAcrossLeds = if (fwdValid && seriesValid) fwdV!! * seriesCount else null
    val voltageAcrossResistor = if (supplyValid && voltageAcrossLeds != null) supplyV!! - voltageAcrossLeds else null
    val requiredResistance = if (voltageAcrossResistor != null && currentValid && voltageAcrossResistor > 0) voltageAcrossResistor / currentInAmps!! else null
    val nearestStandard = requiredResistance?.let { UnitConverter.nearestStandardResistor(it) }
    val circuitCurrent = if (voltageAcrossResistor != null && nearestStandard != null && nearestStandard > 0) voltageAcrossResistor / nearestStandard else null
    val powerDissipation = if (circuitCurrent != null && nearestStandard != null) circuitCurrent * circuitCurrent * nearestStandard else null
    val recommendedWattage = powerDissipation?.let { p -> standardWattages.firstOrNull { it >= p } ?: standardWattages.last() }
    val efficiency = if (supplyValid && voltageAcrossLeds != null && voltageAcrossResistor != null && voltageAcrossResistor > 0)
        (voltageAcrossLeds / supplyV!! * 100).coerceIn(0.0, 100.0)
    else null

    val warnings = buildList {
        if (fwdExceedsSupply) add("Supply voltage must be greater than LED forward voltage")
        if (currentInAmps != null && currentInAmps > 0.1) add("Current exceeds 100 mA — verify LED rating")
        if (requiredResistance != null && requiredResistance < 10) add("Very small resistance — verify wiring and LED configuration")
    }

    val formulas = buildList {
        if (voltageAcrossResistor != null && currentInAmps != null) {
            add("R = (Vs − N×Vf) ÷ I")
            add("R = (${fmt(supplyV!!)} − $seriesCount×${fmt(fwdV!!)}) ÷ ${fmt(currentInAmps)}")
            add("R = ${fmt(voltageAcrossResistor)} ÷ ${fmt(currentInAmps)} = ${fmt(requiredResistance ?: 0.0)} Ω")
        }
        if (circuitCurrent != null && nearestStandard != null) {
            add("Actual I = Vr ÷ Rstd")
            add("I = ${fmt(voltageAcrossResistor ?: 0.0)} ÷ ${fmt(nearestStandard)} = ${fmt(circuitCurrent)} A")
        }
        if (powerDissipation != null) {
            add("P = I² × R")
            add("P = ${fmt(circuitCurrent ?: 0.0)}² × ${fmt(nearestStandard ?: 0.0)} = ${fmt(powerDissipation)} W")
        }
    }

    CalculatorPage(
        title = "LED Resistor",
        subtitle = "Calculate resistor value and minimum wattage required for LEDs",
        heroIcon = Icons.Outlined.Lightbulb,
        heroColor = LedHero
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Input("Supply Voltage", supplyStr, { vm.ledSupplyV = it }, "V", onDone = null)
                }
                Column(Modifier.weight(1f)) {
                    Input("LED Forward V", fwdStr, { vm.ledFwdV = it }, "V", onDone = null)
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Input("Target LED Current", currentStr, { vm.ledCurrent = it }, if (currentUnit == 0) "A" else "mA", onDone = null)
                }
                Column(Modifier.weight(1f)) {
                    Input("LEDs in Series", seriesStr, { vm.ledSeriesCount = it }, "", onDone = null)
                }
            }

            UnitSelector(
                selected = currentUnit,
                options = listOf(0, 1),
                label = { if (it == 0) "A (Amps)" else "mA (Milliamps)" },
                onSelect = { vm.ledCurrentUnit = it }
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { },
                    enabled = allValid && !fwdExceedsSupply,
                    modifier = Modifier.weight(1f)
                ) { Text("Calculate") }
                OutlinedButton(
                    onClick = {
                        vm.ledSupplyV = ""
                        vm.ledFwdV = ""
                        vm.ledCurrent = ""
                        vm.ledSeriesCount = "1"
                        vm.ledCurrentUnit = 0
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Clear") }
            }

            if (warnings.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    warnings.forEach { warning ->
                        Text(
                            "\u26A0 $warning",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (allValid && !fwdExceedsSupply && requiredResistance != null) {
                EnhancedResultCard(
                    title = "Required Resistance",
                    value = fmt(requiredResistance),
                    unit = "\u03A9",
                    recommendation = "Nearest E12: ${
                        if (nearestStandard != null) UnitConverter.formatResistance(nearestStandard) else "\u2014"
                    }"
                )

                EnhancedResultCard(
                    title = "Power Dissipation",
                    value = fmt(powerDissipation ?: 0.0),
                    unit = "W",
                    recommendation = "Recommended: ${fmt(recommendedWattage ?: 0.0)} W"
                )

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        EnhancedResultCard(
                            title = "Circuit Current",
                            value = UnitConverter.formatCurrent(circuitCurrent ?: 0.0),
                            unit = ""
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        EnhancedResultCard(
                            title = "Efficiency",
                            value = fmt(efficiency ?: 0.0),
                            unit = "%"
                        )
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        EnhancedResultCard(
                            title = "Voltage Across Resistor",
                            value = fmt(voltageAcrossResistor ?: 0.0),
                            unit = "V"
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        EnhancedResultCard(
                            title = "Voltage Across LEDs",
                            value = fmt(voltageAcrossLeds ?: 0.0),
                            unit = "V"
                        )
                    }
                }

                LedCircuitDiagram(
                    supplyV = supplyV ?: 0.0,
                    resistorOhms = nearestStandard ?: 0.0,
                    ledFwdV = fwdV ?: 0.0,
                    currentA = circuitCurrent ?: 0.0,
                    seriesCount = seriesCount ?: 1
                )

                FormulaPanel(
                    formula = "R = (Vs \u2212 N\u00d7Vf) \u00f7 I",
                    variables = listOf(
                        "Vs" to "Supply voltage (${fmt(supplyV ?: 0.0)} V)",
                        "Vf" to "LED forward voltage (${fmt(fwdV ?: 0.0)} V)",
                        "N"  to "LEDs in series ($seriesCount)",
                        "I"  to "Target current (${fmt(currentInAmps ?: 0.0)} A)"
                    ),
                    steps = formulas,
                    explanation = "The resistor limits current through the LED. Always choose the next standard resistor wattage rating above the calculated power dissipation for reliability."
                )
            }
        }
    }
}

@Composable
private fun LedCircuitDiagram(
    supplyV: Double,
    resistorOhms: Double,
    ledFwdV: Double,
    currentA: Double,
    seriesCount: Int
) {
    val accent = LedHero
    Canvas(Modifier.fillMaxWidth().height(130.dp).padding(horizontal = 20.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val midY = h / 2f
        val leftX = cx - 120f
        val rightX = cx + 120f

        val paint = android.graphics.Paint().apply {
            textSize = 22f
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
        }

        drawContext.canvas.nativeCanvas.apply {
            drawText("+", leftX, midY - 40f, android.graphics.Paint().apply {
                color = 0xFF4CAF50.toInt(); textSize = 24f; isFakeBoldText = true; textAlign = android.graphics.Paint.Align.CENTER
            })
            drawText("−", leftX, midY + 55f, android.graphics.Paint().apply {
                color = 0xFFF44336.toInt(); textSize = 24f; isFakeBoldText = true; textAlign = android.graphics.Paint.Align.CENTER
            })
            paint.color = 0xFF888888.toInt()
            paint.textSize = 18f
            drawText("${fmt(supplyV)}V", leftX, midY + 80f, paint)
        }

        drawLine(accent, Offset(leftX, midY - 12f), Offset(leftX + 15f, midY - 12f), 2f)
        drawLine(accent, Offset(leftX, midY + 12f), Offset(leftX + 15f, midY + 12f), 2f)
        drawLine(accent, Offset(leftX, midY - 12f), Offset(leftX, midY + 12f), 2f)

        val rx1 = leftX + 30f
        val rx2 = cx - 10f
        val zigZag = Path().apply {
            moveTo(rx1, midY)
            val segments = 6
            val dx = (rx2 - rx1) / segments
            for (i in 0 until segments) {
                val x = rx1 + dx * i
                lineTo(x + dx * 0.5f, midY + if (i % 2 == 0) -15f else 15f)
            }
            lineTo(rx2, midY)
        }
        drawPath(zigZag, accent, style = Stroke(2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))

        drawContext.canvas.nativeCanvas.apply {
            paint.color = 0xFF888888.toInt()
            paint.textSize = 16f
            drawText(UnitConverter.formatResistance(resistorOhms), (rx1 + rx2) / 2, midY + 32f, paint)
        }

        val lx1 = cx + 10f
        val lx2 = cx + 40f
        val ltx = cx + 25f
        drawLine(accent, Offset(lx1, midY), Offset(cx + 15f, midY), 2f)
        drawLine(accent, Offset(cx + 35f, midY), Offset(lx2, midY), 2f)
        val ledPath = Path().apply {
            moveTo(ltx, midY - 18f)
            lineTo(ltx, midY + 18f)
            moveTo(ltx - 10f, midY - 6f)
            lineTo(ltx, midY - 18f)
            lineTo(ltx + 10f, midY - 6f)
            moveTo(ltx - 10f, midY + 6f)
            lineTo(ltx, midY + 18f)
            lineTo(ltx + 10f, midY + 6f)
        }
        drawPath(ledPath, accent, style = Stroke(2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))

        drawContext.canvas.nativeCanvas.apply {
            paint.color = 0xFF888888.toInt()
            paint.textSize = 16f
            drawText("${fmt(ledFwdV)}V  ×$seriesCount", ltx, midY + 40f, paint)
        }

        val ex = rightX
        drawLine(accent, Offset(lx2, midY), Offset(ex, midY - 15f), 2f)
        drawLine(accent, Offset(ex, midY + 15f), Offset(ex - 6f, midY + 5f), 2f)
        drawLine(accent, Offset(ex, midY + 15f), Offset(ex + 6f, midY + 5f), 2f)

        drawContext.canvas.nativeCanvas.apply {
            paint.color = 0xFF4CAF50.toInt()
            paint.textSize = 16f
            drawText("${UnitConverter.formatCurrent(currentA)} →", ex - 20f, midY - 24f, paint)
        }
    }
}
