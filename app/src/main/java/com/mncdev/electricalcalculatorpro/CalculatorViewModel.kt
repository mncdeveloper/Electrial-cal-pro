package com.mncdev.electricalcalculatorpro

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class CalculatorViewModel : ViewModel() {
    var ohmV by mutableStateOf("")
    var ohmI by mutableStateOf("")
    var ohmR by mutableStateOf("")

    var dropVoltage by mutableStateOf("240")
    var dropCurrent by mutableStateOf("")
    var dropDistance by mutableStateOf("")
    var dropArea by mutableStateOf("2.5")
    var dropCopper by mutableStateOf(true)
    var dropSinglePhase by mutableStateOf(true)

    var watts by mutableStateOf("")
    var volts by mutableStateOf("")
    var amps by mutableStateOf("")
    var powerPhase by mutableStateOf(true)

    var wireCurrent by mutableStateOf("")
    var wireVoltage by mutableStateOf("230")
    var wireDistance by mutableStateOf("")
    var wireMaxDrop by mutableStateOf("3")
    var wireCopper by mutableStateOf(true)
    var wireSinglePhase by mutableStateOf(true)

    var motorPower by mutableStateOf("")
    var motorVoltage by mutableStateOf("400")
    var motorEfficiency by mutableStateOf("90")
    var motorPf by mutableStateOf("0.85")
    var motorPhase by mutableStateOf(true)
    var motorHpMode by mutableStateOf(true)

    var converterValue by mutableStateOf("")
    var converterCategory by mutableStateOf(0)
    var converterFrom by mutableStateOf(0)
    var converterTo by mutableStateOf(1)

    var evAmps by mutableStateOf("32")
    var evVoltage by mutableStateOf("240")
    var evPhases by mutableStateOf("1")
    var evHours by mutableStateOf("8")
    var evBatteryKwh by mutableStateOf("60")

    var solarWattage by mutableStateOf("400")
    var solarPanels by mutableStateOf("10")
    var solarVoc by mutableStateOf("45")
    var solarVmp by mutableStateOf("38")
    var solarVocTemp by mutableStateOf("-0.28")
    var solarMinTemp by mutableStateOf("-10")
    var solarInverterV by mutableStateOf("400")

    var trayWidth by mutableStateOf("300")
    var trayDepth by mutableStateOf("100")
    var cableCount by mutableStateOf("")
    var cableDiameter by mutableStateOf("")

    var pfcLoadKw by mutableStateOf("100")
    var pfcVoltage by mutableStateOf("400")
    var pfcPfCurrent by mutableStateOf("0.70")
    var pfcPfTarget by mutableStateOf("0.95")
    var pfcPhase by mutableStateOf(true)

    // Conduit Fill
    var conduitType by mutableStateOf(0) // 0=EMT, 1=PVC40, 2=PVC80, 3=RMC
    var conduitSize by mutableStateOf(0) // index into sizes
    var conduitWires by mutableStateOf("4")
    var conduitAwg by mutableStateOf(0) // index into AWG list
    var conduitIsThhn by mutableStateOf(true)

    // Transformer
    var xfmrKva by mutableStateOf("75")
    var xfmrPriV by mutableStateOf("480")
    var xfmrSecV by mutableStateOf("208")
    var xfmrPhase by mutableStateOf(false) // false=3-phase, true=1-phase
    var xfmrImp by mutableStateOf("5.75")

    // Grounding
    var groundServiceSize by mutableStateOf("200") // amps
    var groundPhase by mutableStateOf(true) // true=1ph, false=3ph
    var groundV by mutableStateOf("240")
    var groundCu by mutableStateOf(true)
    var groundOcpd by mutableStateOf("100")

    // Short-Circuit
    var scXfmrKva by mutableStateOf("75")
    var scSecV by mutableStateOf("208")
    var scImp by mutableStateOf("5.75")
    var scDistance by mutableStateOf("50")
    var scConductor by mutableStateOf(0) // index
    var scPhase by mutableStateOf(false)

    // Service Load
    var slSqft by mutableStateOf("2000")
    var slSmallAppliance by mutableStateOf(true)
    var slLaundry by mutableStateOf(true)
    var slRangeKw by mutableStateOf("8")
    var slDryerKw by mutableStateOf("5")
    var slAcTons by mutableStateOf("3")
    var slHeatKw by mutableStateOf("10")
    var slHasAc by mutableStateOf(true)
    var slHasHeat by mutableStateOf(true)

    // LED Resistor
    var ledSupplyV by mutableStateOf("12")
    var ledFwdV by mutableStateOf("2.0")
    var ledCurrent by mutableStateOf("20")
    var ledSeriesCount by mutableStateOf("1")
    var ledCurrentUnit by mutableStateOf(1) // 0=A, 1=mA

    // Resistor Color Code
    var rcBands by mutableStateOf(4)
    var rcBand1 by mutableStateOf(3) // Orange
    var rcBand2 by mutableStateOf(0) // Black
    var rcBand3 by mutableStateOf(0) // Black
    var rcMultiplier by mutableStateOf(2) // Red (100)
    var rcTolerance by mutableStateOf(0) // Brown (1%)
    var rcTempCo by mutableStateOf(0)

    // Capacitor
    var capMode by mutableStateOf(false) // false=Reactance, true=SeriesParallel
    var capValue by mutableStateOf("100")
    var capUnit by mutableStateOf(2) // index: 0=F,1=mF,2=µF,3=nF,4=pF
    var capFreq by mutableStateOf("60")
    var capFreqUnit by mutableStateOf(0) // 0=Hz,1=kHz,2=MHz
    var capA by mutableStateOf("10")
    var capB by mutableStateOf("10")
    var capUnitAB by mutableStateOf(2) // index for A and B
    var capSeries by mutableStateOf(true)

    // Fuse
    var fuseLoadCurrent by mutableStateOf("10")
    var fuseCurrentUnit by mutableStateOf(0) // 0=A, 1=mA
    var fuseLoadType by mutableStateOf(0)

    var searchQuery by mutableStateOf("")
    var showHistory by mutableStateOf(false)
}
