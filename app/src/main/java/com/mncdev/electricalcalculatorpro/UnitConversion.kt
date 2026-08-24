package com.mncdev.electricalcalculatorpro

enum class VoltageUnit(val label: String, val toV: Double) { V("V", 1.0), mV("mV", 0.001), kV("kV", 1000.0) }
enum class CurrentUnit(val label: String, val toA: Double) { A("A", 1.0), mA("mA", 0.001), muA("\u00B5A", 1e-6) }
enum class ResistanceUnit(val label: String, val toOhm: Double) { Ohm("\u03A9", 1.0), kOhm("k\u03A9", 1000.0), MOhm("M\u03A9", 1e6) }
enum class CapacitanceUnit(val label: String, val toF: Double) {
    F("F", 1.0), mF("mF", 0.001), muF("\u00B5F", 1e-6), nF("nF", 1e-9), pF("pF", 1e-12)
}
enum class FrequencyUnit(val label: String, val toHz: Double) {
    Hz("Hz", 1.0), kHz("kHz", 1000.0), MHz("MHz", 1e6)
}

object UnitConverter {
    fun formatResistance(ohms: Double): String = when {
        ohms >= 1_000_000 -> "${"%.2f".format(ohms / 1e6)} M\u03A9"
        ohms >= 1000 -> "${"%.2f".format(ohms / 1000)} k\u03A9"
        ohms >= 1 -> "${"%.2f".format(ohms)} \u03A9"
        ohms > 0 -> "${"%.2f".format(ohms * 1000)} m\u03A9"
        else -> "0 \u03A9"
    }

    fun formatCapacitance(farads: Double): String = when {
        farads >= 1 -> "${"%.4f".format(farads)} F"
        farads >= 1e-3 -> "${"%.2f".format(farads * 1e3)} mF"
        farads >= 1e-6 -> "${"%.2f".format(farads * 1e6)} \u00B5F"
        farads >= 1e-9 -> "${"%.2f".format(farads * 1e9)} nF"
        else -> "${"%.2f".format(farads * 1e12)} pF"
    }

    fun formatFrequency(hz: Double): String = when {
        hz >= 1e6 -> "${"%.2f".format(hz / 1e6)} MHz"
        hz >= 1000 -> "${"%.2f".format(hz / 1000)} kHz"
        else -> "${"%.2f".format(hz)} Hz"
    }

    fun formatCurrent(amps: Double): String = when {
        amps >= 1 -> "${"%.3f".format(amps)} A"
        amps >= 1e-3 -> "${"%.2f".format(amps * 1000)} mA"
        else -> "${"%.2f".format(amps * 1e6)} \u00B5A"
    }

    val standardResistors = listOf(1.0, 1.2, 1.5, 1.8, 2.2, 2.7, 3.3, 3.9, 4.7, 5.6, 6.8, 8.2,
        10.0, 12.0, 15.0, 18.0, 22.0, 27.0, 33.0, 39.0, 47.0, 56.0, 68.0, 82.0,
        100.0, 120.0, 150.0, 180.0, 220.0, 270.0, 330.0, 390.0, 470.0, 560.0, 680.0, 820.0,
        1000.0, 1200.0, 1500.0, 1800.0, 2200.0, 2700.0, 3300.0, 3900.0, 4700.0, 5600.0, 6800.0, 8200.0,
        10000.0, 12000.0, 15000.0, 18000.0, 22000.0, 27000.0, 33000.0, 39000.0, 47000.0, 56000.0, 68000.0, 82000.0,
        100000.0, 120000.0, 150000.0, 180000.0, 220000.0, 270000.0, 330000.0, 390000.0, 470000.0, 560000.0, 680000.0, 820000.0,
        1e6, 1.2e6, 1.5e6, 1.8e6, 2.2e6, 2.7e6, 3.3e6, 3.9e6, 4.7e6, 5.6e6, 6.8e6, 8.2e6,
        10e6)

    fun nearestStandardResistor(target: Double): Double {
        return standardResistors.minByOrNull { kotlin.math.abs(it - target) } ?: target
    }

    val standardFuses = listOf(0.5, 1.0, 2.0, 3.0, 5.0, 7.5, 10.0, 15.0, 20.0, 25.0, 30.0, 35.0, 40.0, 45.0, 50.0,
        60.0, 70.0, 80.0, 90.0, 100.0, 110.0, 125.0, 150.0, 175.0, 200.0, 225.0, 250.0, 300.0, 350.0, 400.0, 450.0, 500.0, 600.0)

    fun nextStandardFuse(minAmps: Double): Double? = standardFuses.firstOrNull { it >= minAmps }

    fun resistorValue(bands: List<Int>, multiplier: Int, tolerance: Double, tempCo: Int = 0): ResistorResult {
        val digits = bands.fold(0L) { acc, d -> acc * 10 + d }
        val resistance = digits * Math.pow(10.0, multiplier.toDouble())
        val tol = resistance * tolerance / 100.0
        return ResistorResult(resistance, tolerance, resistance - tol, resistance + tol, tempCo)
    }
}

data class ResistorResult(val resistance: Double, val tolerance: Double, val min: Double, val max: Double, val tempCo: Int = 0)

data class ColorBand(val name: String, val digit: Int, val multiplier: Double, val tolerance: Double, val tempCo: Int, val color: Long)

val colorBands = listOf(
    ColorBand("None", -1, 0.0, 20.0, 0, 0x00000000),
    ColorBand("Pink", -1, 0.001, 0.0, 0, 0xFFFFC0CB),
    ColorBand("Silver", -1, 0.01, 10.0, 0, 0xFFC0C0C0),
    ColorBand("Gold", -1, 0.1, 5.0, 0, 0xFFFFD700),
    ColorBand("Black", 0, 1.0, 0.0, 0, 0xFF000000),
    ColorBand("Brown", 1, 10.0, 1.0, 100, 0xFF8B4513),
    ColorBand("Red", 2, 100.0, 2.0, 50, 0xFFFF0000),
    ColorBand("Orange", 3, 1000.0, 0.0, 15, 0xFFFFA500),
    ColorBand("Yellow", 4, 10000.0, 0.0, 25, 0xFFFFFF00),
    ColorBand("Green", 5, 100000.0, 0.5, 0, 0xFF008000),
    ColorBand("Blue", 6, 1000000.0, 0.25, 10, 0xFF0000FF),
    ColorBand("Violet", 7, 10000000.0, 0.1, 5, 0xFF8A2BE2),
    ColorBand("Grey", 8, 100000000.0, 0.05, 0, 0xFF808080),
    ColorBand("White", 9, 1000000000.0, 0.0, 0, 0xFFFFFFFF)
)

val digitBands = colorBands.filter { it.digit >= 0 }
val multiplierBands = colorBands.filter { it.multiplier > 0 }
val toleranceBands = colorBands.filter { it.tolerance > 0 }
val tempCoBands = colorBands.filter { it.tempCo > 0 }

fun findBand(name: String): ColorBand = colorBands.first { it.name == name }
