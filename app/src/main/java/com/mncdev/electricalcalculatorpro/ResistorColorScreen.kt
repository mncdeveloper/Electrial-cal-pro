@file:Suppress("DEPRECATION")
package com.mncdev.electricalcalculatorpro

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private fun fmt(v: Double): String = "%.2f".format(v)

private fun bandColorDrop(band: ColorBand): @Composable () -> Unit = {
    Box(Modifier.size(16.dp).background(Color(band.color), CircleShape))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BandDropdown(
    label: String,
    selectedIndex: Int,
    bands: List<ColorBand>,
    onSelect: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = bands[selectedIndex].name,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            leadingIcon = {
                Box(Modifier.size(14.dp).background(Color(bands[selectedIndex].color), CircleShape))
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            singleLine = true
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            bands.forEachIndexed { index, band ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(14.dp).background(Color(band.color), CircleShape))
                            Spacer(Modifier.width(8.dp))
                            Text(band.name)
                        }
                    },
                    onClick = { onSelect(index); expanded = false }
                )
            }
        }
    }
}

@Composable
private fun ResistorIllustration(
    bandCount: Int,
    band1Color: Color,
    band2Color: Color,
    band3Color: Color,
    multiplierColor: Color,
    toleranceColor: Color,
    tempCoColor: Color,
    band1Label: String,
    band2Label: String,
    band3Label: String,
    multiplierLabel: String,
    toleranceLabel: String,
    tempCoLabel: String,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val leadThick = with(density) { 3.dp.toPx() }
    val cornerR = with(density) { 6.dp.toPx() }
    val labelSize = with(density) { 10.dp.toPx() }

    Canvas(modifier.fillMaxWidth().height(160.dp)) {
        val w = size.width
        val h = size.height
        val leadLen = w * 0.12f
        val bodyPad = w * 0.035f
        val bodyLeft = leadLen + bodyPad
        val bodyRight = w - leadLen - bodyPad
        val bodyW = bodyRight - bodyLeft
        val bodyH = h * 0.42f
        val bodyTop = h * 0.12f
        val bodyBot = bodyTop + bodyH
        val bodyMidY = bodyTop + bodyH / 2f

        // Leads
        drawLine(Color(0xFFB0B0B0), Offset(0f, bodyMidY), Offset(bodyLeft, bodyMidY), leadThick)
        drawLine(Color(0xFFB0B0B0), Offset(bodyRight, bodyMidY), Offset(w, bodyMidY), leadThick)

        // Body fill
        drawRoundRect(
            Color(0xFFF5DEB3),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(cornerR, cornerR)
        )

        // Body outline
        drawRoundRect(
            Color(0xFFD2B48C),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(cornerR, cornerR),
            style = Stroke(width = 1.dp.toPx())
        )

        // Band colors and labels
        val leftCount = if (bandCount >= 5) 4 else 3
        val colors = buildList {
            add(band1Color); add(band2Color)
            if (bandCount >= 5) add(band3Color)
            add(multiplierColor)
            add(toleranceColor)
            if (bandCount >= 6) add(tempCoColor)
        }
        val labels = buildList {
            add(band1Label); add(band2Label)
            if (bandCount >= 5) add(band3Label)
            add(multiplierLabel)
            add(toleranceLabel)
            if (bandCount >= 6) add(tempCoLabel)
        }

        val totalSlots = colors.size + 1
        val slotW = bodyW / totalSlots
        val bandW = slotW * 0.55f

        for (i in colors.indices) {
            val cx = bodyLeft + slotW * i + slotW / 2f
            drawRect(colors[i], Offset(cx - bandW / 2f, bodyTop), Size(bandW, bodyH))
        }

        // Labels below bands
        val paint = android.graphics.Paint().apply {
            textSize = labelSize
            textAlign = android.graphics.Paint.Align.CENTER
            color = android.graphics.Color.DKGRAY
            isFakeBoldText = true
        }
        drawContext.canvas.nativeCanvas.apply {
            for (i in colors.indices) {
                val cx = bodyLeft + slotW * i + slotW / 2f
                drawText(labels[i], cx, bodyBot + labelSize + 4.dp.toPx(), paint)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResistorColorScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val bandCount = vm.rcBands
    val paletteColor = Color(0xFFAB47BC)

    // Animated band colors
    val animBand1 by animateColorAsState(Color(digitBands[vm.rcBand1].color), tween(300))
    val animBand2 by animateColorAsState(Color(digitBands[vm.rcBand2].color), tween(300))
    val animBand3 by animateColorAsState(
        if (bandCount >= 5) Color(digitBands[vm.rcBand3].color) else Color.Transparent, tween(300)
    )
    val animMult by animateColorAsState(Color(multiplierBands[vm.rcMultiplier].color), tween(300))
    val animTol by animateColorAsState(Color(toleranceBands[vm.rcTolerance].color), tween(300))
    val animTC by animateColorAsState(
        if (bandCount >= 6) Color(tempCoBands[vm.rcTempCo].color) else Color.Transparent, tween(300)
    )

    // Labels
    val label1 = digitBands[vm.rcBand1].name
    val label2 = digitBands[vm.rcBand2].name
    val label3 = if (bandCount >= 5) digitBands[vm.rcBand3].name else ""
    val labelM = multiplierBands[vm.rcMultiplier].name
    val labelT = toleranceBands[vm.rcTolerance].name
    val labelTC = if (bandCount >= 6) tempCoBands[vm.rcTempCo].name else ""

    // Digit values
    val digitIndices = if (bandCount >= 5)
        listOf(vm.rcBand1, vm.rcBand2, vm.rcBand3)
    else
        listOf(vm.rcBand1, vm.rcBand2)
    val digitValues = digitIndices.map { digitBands[it].digit }

    // Multiplier exponent (log10 of the multiplier value)
    val mBand = multiplierBands[vm.rcMultiplier]
    val multiplierExp = kotlin.math.log10(mBand.multiplier).toInt()
    val tol = toleranceBands[vm.rcTolerance].tolerance
    val tc = if (bandCount >= 6) tempCoBands[vm.rcTempCo].tempCo else 0

    val result = UnitConverter.resistorValue(digitValues, multiplierExp, tol, tc)
    val hasResult = result.resistance > 0

    val standardNotation = if (hasResult)
        "${UnitConverter.formatResistance(result.resistance)} \u00B1${fmt(tol)}%"
    else ""

    val formula = if (bandCount >= 5)
        "R = (D1 \u00D7 100 + D2 \u00D7 10 + D3) \u00D7 Multiplier"
    else
        "R = (D1 \u00D7 10 + D2) \u00D7 Multiplier"

    val steps = buildList {
        val digitStr = digitIndices.mapIndexed { i, idx ->
            "${digitBands[idx].name}(${digitValues[i]})"
        }.joinToString(" \u00B7 ")
        add("Digit bands: $digitStr")
        add("Multiplier: ${mBand.name} (\u00D710^$multiplierExp)")
        add("Tolerance: \u00B1${fmt(tol)}% (${toleranceBands[vm.rcTolerance].name})")
        add("Resistance = ${digitValues.joinToString("")} \u00D7 10^$multiplierExp = ${fmt(result.resistance)} \u03A9")
        add("Rounded: ${UnitConverter.formatResistance(result.resistance)}")
        add("Range: ${UnitConverter.formatResistance(result.min)} \u2013 ${UnitConverter.formatResistance(result.max)}")
        if (bandCount >= 6) add("Temp. coeff.: $tc ppm/K (${tempCoBands[vm.rcTempCo].name})")
    }

    val explanation = "Resistor color codes use a standard where each color represents a digit or multiplier. " +
            "The first bands are the significant digits, then the multiplier, then tolerance. " +
            "A wider gap between multiplier and tolerance bands indicates the reading direction. " +
            "6-band resistors add a temperature coefficient band."

    CalculatorPage(
        title = "Resistor Color Code",
        subtitle = "Decode 4, 5, or 6 band resistors",
        heroIcon = Icons.Outlined.Palette,
        heroColor = paletteColor
    ) {
        // Band count selector
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(4, 5, 6).forEach { count ->
                FilterChip(
                    selected = bandCount == count,
                    onClick = { vm.rcBands = count },
                    label = { Text("${count} Band") }
                )
            }
        }

        // Resistor illustration
        ResistorIllustration(
            bandCount = bandCount,
            band1Color = animBand1,
            band2Color = animBand2,
            band3Color = animBand3,
            multiplierColor = animMult,
            toleranceColor = animTol,
            tempCoColor = animTC,
            band1Label = label1,
            band2Label = label2,
            band3Label = label3,
            multiplierLabel = labelM,
            toleranceLabel = labelT,
            tempCoLabel = labelTC
        )

        // Band selection dropdowns
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BandDropdown("1st Band", vm.rcBand1, digitBands) { vm.rcBand1 = it }
            BandDropdown("2nd Band", vm.rcBand2, digitBands) { vm.rcBand2 = it }
            if (bandCount >= 5) {
                BandDropdown("3rd Band", vm.rcBand3, digitBands) { vm.rcBand3 = it }
            }
            BandDropdown("Multiplier", vm.rcMultiplier, multiplierBands) { vm.rcMultiplier = it }
            BandDropdown("Tolerance", vm.rcTolerance, toleranceBands) { vm.rcTolerance = it }
            if (bandCount >= 6) {
                BandDropdown("Temp. Coeff.", vm.rcTempCo, tempCoBands) { vm.rcTempCo = it }
            }
        }

        // Results
        if (hasResult) {
            Spacer(Modifier.height(4.dp))

            EnhancedResultCard(
                title = "Resistance",
                value = UnitConverter.formatResistance(result.resistance),
                recommendation = "Tolerance: \u00B1${fmt(tol)}%  \u2022  ${UnitConverter.formatResistance(result.min)} \u2013 ${UnitConverter.formatResistance(result.max)}",
                steps = steps,
                formula = formula
            )

            Spacer(Modifier.height(4.dp))

            GlowCard(accent = paletteColor) {
                Column(Modifier.padding(16.dp).fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(UnitConverter.formatResistance(result.min), fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Max", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(UnitConverter.formatResistance(result.max), fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Tolerance", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("\u00B1${fmt(tol)}%", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (bandCount >= 6) {
                        Spacer(Modifier.height(8.dp))
                        Text("Temp. Coeff.: $tc ppm/K", fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Standard Notation: $standardNotation", fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(Modifier.height(4.dp))

            FormulaPanel(
                formula = formula,
                variables = buildList {
                    add("D1" to "1st digit (${digitBands[vm.rcBand1].name} = ${digitValues[0]})")
                    add("D2" to "2nd digit (${digitBands[vm.rcBand2].name} = ${digitValues[1]})")
                    if (bandCount >= 5) add("D3" to "3rd digit (${digitBands[vm.rcBand3].name} = ${digitValues[2]})")
                    add("M" to "Multiplier (${mBand.name} = 10^$multiplierExp)")
                    add("T" to "Tolerance (\u00B1${fmt(tol)}%)")
                },
                steps = steps,
                explanation = explanation
            )
        }
    }
}
