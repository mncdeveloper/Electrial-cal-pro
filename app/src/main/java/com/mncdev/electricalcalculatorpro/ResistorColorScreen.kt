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
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private fun fmt(v: Double): String = "%.2f".format(v)

@Composable
private fun getColorBandName(name: String): String = when (name) {
    "None" -> stringResource(R.string.color_none)
    "Pink" -> stringResource(R.string.color_pink)
    "Silver" -> stringResource(R.string.color_silver)
    "Gold" -> stringResource(R.string.color_gold)
    "Black" -> stringResource(R.string.color_black)
    "Brown" -> stringResource(R.string.color_brown)
    "Red" -> stringResource(R.string.color_red)
    "Orange" -> stringResource(R.string.color_orange)
    "Yellow" -> stringResource(R.string.color_yellow)
    "Green" -> stringResource(R.string.color_green)
    "Blue" -> stringResource(R.string.color_blue)
    "Violet" -> stringResource(R.string.color_violet)
    "Grey" -> stringResource(R.string.color_grey)
    "White" -> stringResource(R.string.color_white)
    else -> name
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
            value = getColorBandName(bands[selectedIndex].name),
            onValueChange = {},
            readOnly = true,
            label = { Text(label, style = PremiumTheme.typography.label, color = PremiumTheme.colors.secondaryText) },
            leadingIcon = {
                Box(Modifier.size(14.dp).background(Color(bands[selectedIndex].color), CircleShape))
            },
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
            shape = androidx.compose.foundation.shape.RoundedCornerShape(PremiumRadius.small)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(PremiumTheme.colors.surface)
        ) {
            bands.forEachIndexed { index, band ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(14.dp).background(Color(band.color), CircleShape))
                            Spacer(Modifier.width(PremiumSpacing.sm))
                            Text(getColorBandName(band.name), style = PremiumTheme.typography.body, color = PremiumTheme.colors.primaryText)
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

@Composable
fun ResistorColorScreen(vm: CalculatorViewModel, prefs: UserPreferences?) {
    val bandCount = vm.rcBands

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
    val label1 = getColorBandName(digitBands[vm.rcBand1].name)
    val label2 = getColorBandName(digitBands[vm.rcBand2].name)
    val label3 = if (bandCount >= 5) getColorBandName(digitBands[vm.rcBand3].name) else ""
    val labelM = getColorBandName(multiplierBands[vm.rcMultiplier].name)
    val labelT = getColorBandName(toleranceBands[vm.rcTolerance].name)
    val labelTC = if (bandCount >= 6) getColorBandName(tempCoBands[vm.rcTempCo].name) else ""

    // Digit values
    val digitIndices = if (bandCount >= 5)
        listOf(vm.rcBand1, vm.rcBand2, vm.rcBand3)
    else
        listOf(vm.rcBand1, vm.rcBand2)
    val digitValues = digitIndices.map { digitBands[it].digit }

    // Multiplier exponent
    val mBand = multiplierBands[vm.rcMultiplier]
    val multiplierExp = kotlin.math.log10(mBand.multiplier).toInt()
    val tol = toleranceBands[vm.rcTolerance].tolerance
    val tc = if (bandCount >= 6) tempCoBands[vm.rcTempCo].tempCo else 0

    val result = UnitConverter.resistorValue(digitValues, multiplierExp, tol, tc)
    val hasResult = result.resistance > 0

    val standardNotation = if (hasResult)
        stringResource(R.string.resistor_color_notation, UnitConverter.formatResistance(result.resistance), fmt(tol))
    else ""

    val formula = if (bandCount >= 5)
        "R = (D1 \u00D7 100 + D2 \u00D7 10 + D3) \u00D7 Multiplier"
    else
        "R = (D1 \u00D7 10 + D2) \u00D7 Multiplier"

    val steps = buildList {
        val digitStr = digitIndices.mapIndexed { i, idx ->
            stringResource(R.string.resistor_color_band_digit, getColorBandName(digitBands[idx].name), digitValues[i])
        }.joinToString(" \u00B7 ")
        add(stringResource(R.string.resistor_color_step_digits, digitStr))
        add(stringResource(R.string.resistor_color_step_mult, getColorBandName(mBand.name), multiplierExp))
        add(stringResource(R.string.resistor_color_step_tol, fmt(tol), getColorBandName(toleranceBands[vm.rcTolerance].name)))
        add(stringResource(R.string.resistor_color_step_calc, digitValues.joinToString(""), multiplierExp, fmt(result.resistance)))
        add(stringResource(R.string.resistor_color_step_rounded, UnitConverter.formatResistance(result.resistance)))
        add(stringResource(R.string.resistor_color_step_range, UnitConverter.formatResistance(result.min), UnitConverter.formatResistance(result.max)))
        if (bandCount >= 6) add(stringResource(R.string.resistor_color_step_tc, tc, getColorBandName(tempCoBands[vm.rcTempCo].name)))
    }

    UniversalCalculatorShell(
        hero = {
            HeroHeader(
                icon = Icons.Outlined.Palette,
                title = stringResource(R.string.tool_resistor_color_title),
                subtitle = stringResource(R.string.resistor_color_hero_subtitle),
                color = PremiumBrandColors.ElectricalBlue
            )
        },
        inputs = {
            InputSection(
                title = stringResource(R.string.resistor_color_header_select),
                action = { StarButton(Screen.RESISTOR_COLOR.name, prefs) }
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PremiumSpacing.sm)) {
                    listOf(4, 5, 6).forEach { count ->
                        FilterChip(
                            selected = bandCount == count,
                            onClick = { vm.rcBands = count },
                            label = { Text(androidx.compose.ui.res.pluralStringResource(R.plurals.plurals_resistor_band_count, count, count)) }
                        )
                    }
                }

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

                Column(verticalArrangement = Arrangement.spacedBy(PremiumSpacing.sm)) {
                    BandDropdown(stringResource(R.string.resistor_color_label_band1), vm.rcBand1, digitBands) { vm.rcBand1 = it }
                    BandDropdown(stringResource(R.string.resistor_color_label_band2), vm.rcBand2, digitBands) { vm.rcBand2 = it }
                    if (bandCount >= 5) {
                        BandDropdown(stringResource(R.string.resistor_color_label_band3), vm.rcBand3, digitBands) { vm.rcBand3 = it }
                    }
                    BandDropdown(stringResource(R.string.resistor_color_label_multiplier), vm.rcMultiplier, multiplierBands) { vm.rcMultiplier = it }
                    BandDropdown(stringResource(R.string.resistor_color_label_tolerance), vm.rcTolerance, toleranceBands) { vm.rcTolerance = it }
                    if (bandCount >= 6) {
                        BandDropdown(stringResource(R.string.resistor_color_label_temp_coeff), vm.rcTempCo, tempCoBands) { vm.rcTempCo = it }
                    }
                }
            }
        },
        results = {
            if (hasResult) {
                ResultSection(title = stringResource(R.string.header_calculated_result)) {
                    GlassResult(
                        title = stringResource(R.string.resistor_color_result_title),
                        value = UnitConverter.formatResistance(result.resistance),
                        note = stringResource(R.string.resistor_color_note_detail, fmt(tol), UnitConverter.formatResistance(result.min), UnitConverter.formatResistance(result.max)),
                        reason = stringResource(R.string.resistor_color_reason_notation, standardNotation),
                        accent = PremiumBrandColors.ElectricalBlue
                    )

                    Spacer(Modifier.height(PremiumSpacing.sm))

                    PremiumCard(
                        backgroundColor = PremiumTheme.colors.surface,
                        borderColor = PremiumTheme.colors.border
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stringResource(R.string.resistor_color_label_min), style = PremiumTheme.typography.label, color = PremiumTheme.colors.secondaryText)
                                Text(UnitConverter.formatResistance(result.min), style = PremiumTheme.typography.body, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stringResource(R.string.resistor_color_label_max), style = PremiumTheme.typography.label, color = PremiumTheme.colors.secondaryText)
                                Text(UnitConverter.formatResistance(result.max), style = PremiumTheme.typography.body, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(stringResource(R.string.resistor_color_label_tolerance), style = PremiumTheme.typography.label, color = PremiumTheme.colors.secondaryText)
                                Text(stringResource(R.string.resistor_color_card_tol, fmt(tol)), style = PremiumTheme.typography.body, fontWeight = FontWeight.Bold, color = PremiumTheme.colors.primaryText)
                            }
                        }
                        if (bandCount >= 6) {
                            Spacer(Modifier.height(PremiumSpacing.sm))
                            Text(stringResource(R.string.resistor_color_card_tc, tc), style = PremiumTheme.typography.body, fontWeight = FontWeight.Medium, color = PremiumTheme.colors.primaryText)
                        }
                    }
                }
            }
        },
        formula = if (hasResult) {
            {
                FormulaPanel(
                    formula = formula,
                    variables = buildList {
                        add("D1" to stringResource(R.string.resistor_color_var_d1, getColorBandName(digitBands[vm.rcBand1].name), digitValues[0]))
                        add("D2" to stringResource(R.string.resistor_color_var_d2, getColorBandName(digitBands[vm.rcBand2].name), digitValues[1]))
                        if (bandCount >= 5) add("D3" to stringResource(R.string.resistor_color_var_d3, getColorBandName(digitBands[vm.rcBand3].name), digitValues[2]))
                        add("M" to stringResource(R.string.resistor_color_var_m, getColorBandName(mBand.name), multiplierExp))
                        add("T" to stringResource(R.string.resistor_color_var_t, fmt(tol)))
                    },
                    steps = steps,
                    explanation = stringResource(R.string.resistor_color_formula_explanation)
                )
            }
        } else null
    )
}
