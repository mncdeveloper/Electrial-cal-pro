package com.mncdev.electricalcalculatorpro

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Button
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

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

    val warnSupply = stringResource(R.string.led_resistor_warn_supply_gt_fwd)
    val warnCurrent = stringResource(R.string.led_resistor_warn_current_gt_100ma)
    val warnResistance = stringResource(R.string.led_resistor_warn_resistance_lt_10)

    val warnings = buildList {
        if (fwdExceedsSupply) add(warnSupply)
        if (currentInAmps != null && currentInAmps > 0.1) add(warnCurrent)
        if (requiredResistance != null && requiredResistance < 10) add(warnResistance)
    }

    val formulas = buildList {
        if (voltageAcrossResistor != null && currentInAmps != null) {
            add("R = (Vs − N×Vf) ÷ I")
            add(stringResource(R.string.led_resistor_step_calc, fmt(supplyV!!), seriesCount.toString(), fmt(fwdV!!), fmt(currentInAmps)))
            add(stringResource(R.string.led_resistor_step_res, fmt(voltageAcrossResistor), fmt(currentInAmps), fmt(requiredResistance ?: 0.0)))
        }
        if (circuitCurrent != null && nearestStandard != null) {
            add("Actual I = Vr ÷ Rstd")
            add(stringResource(R.string.led_resistor_step_curr, fmt(voltageAcrossResistor ?: 0.0), fmt(nearestStandard), fmt(circuitCurrent)))
        }
        if (powerDissipation != null) {
            add("P = I² × R")
            add(stringResource(R.string.led_resistor_step_power, fmt(circuitCurrent ?: 0.0), fmt(nearestStandard ?: 0.0), fmt(powerDissipation)))
        }
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Lightbulb,
                title = stringResource(R.string.tool_led_resistor_title),
                subtitle = stringResource(R.string.led_resistor_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.header_input_parameters),
                action = { StarButton(Screen.LED_RESISTOR.name, prefs) }
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.sm)) {
                    Column(Modifier.weight(1f)) {
                        PremiumInput(stringResource(R.string.led_resistor_label_supply), supplyStr, { vm.ledSupplyV = it }, "V")
                    }
                    Column(Modifier.weight(1f)) {
                        PremiumInput(stringResource(R.string.led_resistor_label_fwd), fwdStr, { vm.ledFwdV = it }, "V")
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.sm)) {
                    Column(Modifier.weight(1f)) {
                        PremiumInput(stringResource(R.string.led_resistor_label_current), currentStr, { vm.ledCurrent = it }, if (currentUnit == 0) "A" else "mA")
                    }
                    Column(Modifier.weight(1f)) {
                        PremiumInput(stringResource(R.string.led_resistor_label_series), seriesStr, { vm.ledSeriesCount = it }, "")
                    }
                }

                SegmentSelector(
                    options = listOf(stringResource(R.string.fuse_unit_amps), stringResource(R.string.fuse_unit_milliamps)),
                    selectedIndex = currentUnit,
                    onSelect = { vm.ledCurrentUnit = it }
                )

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.md)) {
                    Button(
                        onClick = { },
                        enabled = allValid && !fwdExceedsSupply,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(PremiumRadius.small)
                    ) { Text(stringResource(R.string.action_calculate), style = PremiumTheme.typography.label) }
                    OutlinedButton(
                        onClick = {
                            vm.ledSupplyV = ""
                            vm.ledFwdV = ""
                            vm.ledCurrent = ""
                            vm.ledSeriesCount = "1"
                            vm.ledCurrentUnit = 0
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
            if (allValid && !fwdExceedsSupply && requiredResistance != null) {
                ResultSection(title = stringResource(R.string.header_calculated_result)) {
                    GlassResult(
                        title = stringResource(R.string.led_resistor_result_resistance),
                        value = stringResource(R.string.led_resistor_result_r_val, fmt(requiredResistance)),
                        note = stringResource(R.string.led_resistor_note_e12, if (nearestStandard != null) UnitConverter.formatResistance(nearestStandard) else "—"),
                        reason = stringResource(R.string.led_resistor_reason_resistance),
                        accent = PremiumBrandColors.ElectricalBlue
                    )

                    Spacer(Modifier.height(PremiumSpacing.sm))

                    GlassResult(
                        title = stringResource(R.string.led_resistor_result_power),
                        value = stringResource(R.string.led_resistor_result_p_val, fmt(powerDissipation ?: 0.0)),
                        note = stringResource(R.string.led_resistor_note_wattage, fmt(recommendedWattage ?: 0.0)),
                        reason = stringResource(R.string.led_resistor_reason_power),
                        accent = PremiumBrandColors.ElectricalBlue
                    )

                    Spacer(Modifier.height(PremiumSpacing.sm))

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.sm)) {
                        Column(Modifier.weight(1f)) {
                            GlassResult(
                                title = stringResource(R.string.led_resistor_result_circuit_current),
                                value = UnitConverter.formatCurrent(circuitCurrent ?: 0.0),
                                accent = PremiumBrandColors.ElectricalBlue
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            GlassResult(
                                title = stringResource(R.string.led_resistor_result_efficiency),
                                value = stringResource(R.string.led_resistor_result_eff_val, fmt(efficiency ?: 0.0)),
                                accent = PremiumBrandColors.ElectricalBlue
                            )
                        }
                    }

                    Spacer(Modifier.height(PremiumSpacing.sm))

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.sm)) {
                        Column(Modifier.weight(1f)) {
                            GlassResult(
                                title = stringResource(R.string.led_resistor_result_vr),
                                value = stringResource(R.string.led_resistor_result_vr_val, fmt(voltageAcrossResistor ?: 0.0)),
                                accent = PremiumBrandColors.ElectricalBlue
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            GlassResult(
                                title = stringResource(R.string.led_resistor_result_vleds),
                                value = stringResource(R.string.led_resistor_result_vleds_val, fmt(voltageAcrossLeds ?: 0.0)),
                                accent = PremiumBrandColors.ElectricalBlue
                            )
                        }
                    }
                }
            }
        },
        visualization = if (allValid && !fwdExceedsSupply && requiredResistance != null) {
            {
                LedCircuitDiagram(
                    supplyV = supplyV ?: 0.0,
                    resistorOhms = nearestStandard ?: 0.0,
                    ledFwdV = fwdV ?: 0.0,
                    currentA = circuitCurrent ?: 0.0,
                    seriesCount = seriesCount ?: 1
                )
            }
        } else null,
        formula = if (allValid && !fwdExceedsSupply && requiredResistance != null) {
            {
                FormulaPanel(
                    formula = "R = (Vs − N×Vf) ÷ I",
                    variables = listOf(
                        "Vs" to stringResource(R.string.led_resistor_var_vs_val, fmt(supplyV ?: 0.0)),
                        "Vf" to stringResource(R.string.led_resistor_var_vf_val, fmt(fwdV ?: 0.0)),
                        "N"  to stringResource(R.string.led_resistor_var_n_val, seriesCount),
                        "I"  to stringResource(R.string.led_resistor_var_i_val, fmt(currentInAmps ?: 0.0))
                    ),
                    steps = formulas,
                    explanation = stringResource(R.string.led_resistor_formula_explanation)
                )
            }
        } else null
    )
}

@Composable
private fun LedCircuitDiagram(
    supplyV: Double,
    resistorOhms: Double,
    ledFwdV: Double,
    currentA: Double,
    seriesCount: Int
) {
    val accent = PremiumBrandColors.ElectricalBlue
    val supplyText = stringResource(R.string.led_resistor_canvas_supply, fmt(supplyV))
    val vfText = stringResource(R.string.led_resistor_canvas_vf, fmt(ledFwdV), seriesCount)
    val currentText = stringResource(R.string.led_resistor_canvas_current, UnitConverter.formatCurrent(currentA))

    Canvas(Modifier.fillMaxWidth().height(130.dp).padding(horizontal = PremiumSpacing.lg)) {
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
                color = 0xFF20A464.toInt(); textSize = 24f; isFakeBoldText = true; textAlign = android.graphics.Paint.Align.CENTER
            })
            drawText("−", leftX, midY + 55f, android.graphics.Paint().apply {
                color = 0xFFDC4C4C.toInt(); textSize = 24f; isFakeBoldText = true; textAlign = android.graphics.Paint.Align.CENTER
            })
            paint.color = 0xFF888888.toInt()
            paint.textSize = 18f
            drawText(supplyText, leftX, midY + 80f, paint)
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
            drawText(vfText, ltx, midY + 40f, paint)
        }

        val ex = rightX
        drawLine(accent, Offset(lx2, midY), Offset(ex, midY - 15f), 2f)
        drawLine(accent, Offset(ex, midY + 15f), Offset(ex - 6f, midY + 5f), 2f)
        drawLine(accent, Offset(ex, midY + 15f), Offset(ex + 6f, midY + 5f), 2f)

        drawContext.canvas.nativeCanvas.apply {
            paint.color = 0xFF20A464.toInt()
            paint.textSize = 16f
            drawText(currentText, ex - 20f, midY - 24f, paint)
        }
    }
}
