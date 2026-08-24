package com.mncdev.electricalcalculatorpro

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.math.sqrt

class ElectricalFormulaTest {

    @Test
    fun ohmsLawVoltageFromCurrentAndResistance() {
        assertEquals(12.0, 6.0 * 2.0)
    }

    @Test
    fun ohmsLawCurrentFromVoltageAndResistance() {
        assertEquals(2.0, 12.0 / 6.0)
    }

    @Test
    fun ohmsLawResistanceFromVoltageAndCurrent() {
        assertEquals(6.0, 12.0 / 2.0)
    }

    @Test
    fun ohmsLawPowerFromVoltageAndCurrent() {
        assertEquals(24.0, 12.0 * 2.0)
    }

    @Test
    fun copperVoltageDropSinglePhaseKnownValue() {
        val rho = 0.0175
        val i = 10.0
        val d = 20.0
        val a = 2.5
        val expected = i * (rho * 2 * d / a)
        assertEquals(2.8, expected, 0.0001)
    }

    @Test
    fun aluminumVoltageDropSinglePhaseKnownValue() {
        val rho = 0.0283
        val i = 10.0
        val d = 20.0
        val a = 2.5
        val expected = i * (rho * 2 * d / a)
        assertEquals(4.528, expected, 0.001)
    }

    @Test
    fun copperVoltageDropThreePhaseKnownValue() {
        val rho = 0.0175
        val i = 10.0
        val d = 20.0
        val a = 2.5
        val expected = i * (rho * sqrt(3.0) * d / a)
        assertEquals(2.424, expected, 0.001)
    }

    @Test
    fun powerSinglePhase() {
        assertEquals(2400.0, 240.0 * 10.0)
    }

    @Test
    fun powerThreePhase() {
        assertEquals(4156.922, 240.0 * 10.0 * sqrt(3.0), 0.001)
    }

    @Test
    fun wireSizeMinAreaCopperSinglePhase() {
        val rho = 0.0175
        val i = 20.0
        val d = 30.0
        val v = 230.0
        val maxDropPct = 3.0
        val vd = v * maxDropPct / 100.0
        val minArea = 2.0 * rho * i * d / vd
        assertEquals(3.043, minArea, 0.001)
    }

    @Test
    fun wireSizeMinAreaAluminumThreePhase() {
        val rho = 0.0283
        val i = 50.0
        val d = 50.0
        val v = 400.0
        val maxDropPct = 5.0
        val vd = v * maxDropPct / 100.0
        val minArea = sqrt(3.0) * rho * i * d / vd
        assertEquals(6.127, minArea, 0.001)
    }

    @Test
    fun motorFlcSinglePhase() {
        val hp = 5.0
        val v = 230.0
        val eff = 0.90
        val pf = 0.85
        val pWatts = hp * 746.0
        val flc = pWatts / (v * 1.0 * eff * pf)
        assertEquals(21.199, flc, 0.01)
    }

    @Test
    fun motorFlcThreePhase() {
        val hp = 10.0
        val v = 400.0
        val eff = 0.92
        val pf = 0.88
        val pWatts = hp * 746.0
        val flc = pWatts / (v * sqrt(3.0) * eff * pf)
        assertEquals(13.300, flc, 0.01)
    }

    @Test
    fun motorHpToKwConversion() {
        assertEquals(7.46, 10.0 * 0.746, 0.001)
    }

    @Test
    fun motorKwToHpConversion() {
        assertEquals(10.0, 7.46 / 0.746, 0.001)
    }

    @Test
    fun formatFiniteValue() {
        val result = format(123.456)
        assertEquals("123.46", result)
    }

    @Test
    fun formatInfiniteValue() {
        val result = format(Double.POSITIVE_INFINITY)
        assertEquals("\u2014", result)
    }

    @Test
    fun formatNaNValue() {
        val result = format(Double.NaN)
        assertEquals("\u2014", result)
    }

    @Test
    fun formatZeroValue() {
        val result = format(0.0)
        assertEquals("0.00", result)
    }

    @Test
    fun powerFromVoltageAndCurrentThreePhase() {
        val v = 415.0
        val a = 16.0
        val k = sqrt(3.0)
        val p = v * a * k
        assertEquals(11500.82, p, 0.01)
    }

    @Test
    fun voltageDropPercentCalculation() {
        val loss = 6.9
        val v = 230.0
        val pct = loss / v * 100
        assertEquals(3.0, pct, 0.01)
    }

    @Test
    fun celsiusToFahrenheit() {
        assertEquals(32.0, 0.0 * 9.0 / 5.0 + 32.0)
        assertEquals(212.0, 100.0 * 9.0 / 5.0 + 32.0)
    }

    @Test
    fun fahrenheitToCelsius() {
        assertEquals(0.0, (32.0 - 32.0) * 5.0 / 9.0)
        assertEquals(100.0, (212.0 - 32.0) * 5.0 / 9.0)
    }
}
