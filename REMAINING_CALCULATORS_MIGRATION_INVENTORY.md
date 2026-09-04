# 📋 STEP 4B — REMAINING CALCULATOR MIGRATION INVENTORY REPORT

> [!NOTE]
> This document is an **inspection and planning report only**. **ZERO files were modified** in the codebase during this step.
> Both frozen reference implementations — **Voltage Drop** (Visual Reference #1) and **Ohm's Law** (Migration Reference #2) — remain completely protected and untouched.

---

## 1. Executive Summary & Inventory Overview

Out of the 20 total tools in Electrical Calculator Pro, **2 screens are finalized references** and **18 calculator tools remain to be migrated**.

```mermaid
graph TD
    Root[20 Electrical Tools] --> Frozen[2 Frozen Reference Screens]
    Root --> Remaining[18 Remaining Tools to Migrate]
    Frozen --> VD[Voltage Drop - Finalized Reference #1]
    Frozen --> OHM[Ohm's Law - Finalized Reference #2]
    Remaining --> G1[Batch 1: Core Essentials - 3 Tools]
    Remaining --> G2[Batch 2: Distribution & Conduit - 4 Tools]
    Remaining --> G3[Batch 3: Renewable & Field Loads - 4 Tools]
    Remaining --> G4[Batch 4: Reactive & Electronics - 3 Tools]
    Remaining --> G5[Batch 5: Special Visual & Reference - 4 Tools]
```

---

## 2. Detailed Inspection of 18 Remaining Calculator Screens

| Tool Name | Source File | Inputs / Selectors | Results & Outputs | Visualizations | Complexity | Reference Pattern |
|---|---|---|---|---|---|---|
| **1. Power** | `Screens.kt` | $W, V, I$, $1\phi/3\phi$ Phase selector | Power ($W/kW$), Voltage ($V$), Current ($A$), unit conversions (HP, BTU/h) | None | **SIMPLE** | Ohm's Law Pattern |
| **2. Wire Size** | `Screens.kt` | Load $I$, Voltage $V$, Distance $L$, Max drop $\%$, $1\phi/3\phi$ Phase, $Cu/Al$ Material | Min area ($mm^2$), recommended conductor, estimated drop, NEC 310.16 ampacity check | None | **MEDIUM** | Voltage Drop Pattern |
| **3. Motor FLA** | `Screens.kt` | Power (HP/kW selector + value), Voltage $V$, Eff $\%$, $PF$, $1\phi/3\phi$ Phase | Full-Load Current ($A$), kW/HP rating, NEC 430.22 branch sizing ($125\%$) | None | **MEDIUM** | Voltage Drop Pattern |
| **4. Cable Tray** | `Screens.kt` | Tray Width, Depth, Cable Count, Cable Diameter | Fill percentage ($\%$), cable area, NEC 392.22 limit warning ($40\%/50\%$) | `VisualFillBar` | **MEDIUM** | Voltage Drop Pattern + `VisualFillBar` |
| **5. Conduit Fill** | `Screens.kt` | Conduit Type chips, Insulation chips, Trade Size chips, Wire Count, AWG chips | Wire area vs Conduit area, fill percentage ($\%$) vs NEC Ch. 9 limits ($31\%/40\%/53\%$) | `VisualFillBar` | **MEDIUM** | Voltage Drop Pattern + `VisualFillBar` |
| **6. Transformer** | `Screens.kt` | Phase ($1\phi/3\phi$), kVA, $V_{pri}$, $V_{sec}$, Impedance $\%Z$ | Primary FLC ($A$), Secondary FLC ($A$), Short-Circuit fault current ($A$) | None | **MEDIUM** | Voltage Drop Pattern |
| **7. Grounding** | `Screens.kt` | Service Entrance Ampacity ($A$), OCPD Rating ($A$) | Grounding Electrode Conductor (GEC NEC 250.66) & Equipment Grounding Conductor (EGC NEC 250.122) | None | **SIMPLE** | Ohm's Law Pattern |
| **8. EV Charger** | `Screens.kt` | EVSE Rating ($A$), Voltage ($V$), Phase ($1\phi/3\phi$), Charge hours, Battery ($kWh$) | Power ($kW$), session energy ($kWh$), charge time ($h$), breaker size ($125\%$ NEC 625.42) | None | **MEDIUM** | Voltage Drop Pattern |
| **9. Solar PV** | `Screens.kt` | Panel Wattage, Panel Count, $V_{oc}, V_{mp}$, Inverter Max V, Temp Coef, Min Temp | Total array kW, Temp-corrected $V_{oc\_max}$ (NEC 690.7), string sizing, NEC 690.8 sizing | None | **MEDIUM** | Voltage Drop Pattern |
| **10. Short-Circuit** | `Screens.kt` | Phase ($1\phi/3\phi$), Xfmr kVA, Secondary V, $\%Z$, Feeder Distance ($ft$), Conductor size | Fault current at transformer ($A$) & fault current at panel ($A$) per NEC 110.24 | None | **MEDIUM** | Voltage Drop Pattern |
| **11. Service Load** | `Screens.kt` | Living Area ($sqft$), Small App / Laundry checkboxes, Range ($kW$), Dryer ($kW$), A/C / Heat checkboxes & sizes | General demand, HVAC demand, Total kVA, Service disconnect ($100\text{A}\to 400\text{A}$) per NEC 220.82 | `VisualFillBar` | **COMPLEX** | Universal Shell + `VisualFillBar` |
| **12. PFC** | `Screens.kt` | Load $kW$, Voltage $V$, Current $PF$, Target $PF$, Phase ($1\phi/3\phi$) | Required kVAR ($Q_c$), recommended standard bank ($5\to 300\text{ kVAR}$), new FLC | None | **MEDIUM** | Voltage Drop Pattern |
| **13. Capacitor** | `CapacitorScreen.kt` | Reactance vs Series/Parallel chips, Capacitance + Unit, Frequency + Unit, Cap A & B | Capacitive Reactance $X_c$ ($\Omega$) or Equivalent Capacitance $C_{eq}$ | None | **MEDIUM** | Universal Shell + Mode Chips |
| **14. Fuse** | `FuseScreen.kt` | Load Current + Unit ($A/mA$), Load Type Dropdown (Continuous, Motor, Lighting, etc.), Action buttons | Recommended fuse size ($0.5\text{A}\to 600\text{A}$), next higher standard fuse, safety margin $\%$ | None | **MEDIUM** | Universal Shell + Dropdown |
| **15. LED Resistor** | `LedResistorScreen.kt` | Supply $V_s$, Forward $V_f$, Target $I$ ($A/mA$), Series Count $N$, Action buttons | Resistance ($\Omega$), E12 standard resistor, power dissipation ($W$), wattage rating, efficiency | `LedCircuitDiagram` (Canvas) | **COMPLEX** | Universal Shell + `LedCircuitDiagram` |
| **16. Resistor Color** | `ResistorColorScreen.kt` | 4/5/6 Band chips, Band 1, 2, 3, Multiplier, Tolerance, Temp Coeff Dropdowns | Resistance ($\Omega$), tolerance range ($R_{min}\leftrightarrow R_{max}$), PPM/K rating | `ResistorIllustration` (Canvas) | **COMPLEX** *(Special Visual Risk)* | Universal Shell + `ResistorIllustration` |
| **17. Unit Converter** | `Screens.kt` | Category chips (Power, Temp, Wire, Energy, Length), Value input, From/To unit chips | Converted value & formatted string output | None | **SIMPLE** | Universal Shell + Category Chips |
| **18. NEC Reference** | `Screens.kt` | Static field reference tables (No inputs) | Ampacity tables (310.16), GEC (250.66), EGC (250.122), Motor FLC (430.250), Conduit fill | None | **SIMPLE** | Universal Shell + Styled `ReferenceSection` |

---

## 3. Recommended Migration Batches

To ensure controlled, low-risk execution, the 18 remaining screens should be migrated in **5 small, logical batches**:

### 📦 Batch 1: Core Essentials & Power (3 Calculators)
- **Calculators**: `PowerScreen`, `WireSizeScreen`, `MotorScreen`.
- **Rationale**: Direct extensions of Ohm's Law and Voltage Drop. They share identical input styles, phase/material selectors, and formula breakdowns.

### 📦 Batch 2: Distribution & Conduit Fill (4 Calculators)
- **Calculators**: `CableTrayScreen`, `ConduitFillScreen`, `TransformerScreen`, `GroundingScreen`.
- **Rationale**: Power distribution tools sharing `VisualFillBar` components, multi-chip selectors, and NEC lookup tables.

### 📦 Batch 3: Renewable & Field Load Calculators (4 Calculators)
- **Calculators**: `EvChargerScreen`, `SolarPvScreen`, `ShortCircuitScreen`, `PfcScreen`.
- **Rationale**: Specialized field load tools with $125\%$ NEC continuous load calculations and kVAR/Voc equations.

### 📦 Batch 4: Standalone Electronic Tools (3 Calculators)
- **Calculators**: `CapacitorScreen`, `FuseScreen`, `LedResistorScreen`.
- **Rationale**: Standalone files using action buttons, unit selectors, and custom circuit schematic graphics (`LedCircuitDiagram`).

### 📦 Batch 5: Special Visual & Reference Tools (4 Calculators)
- **Calculators**: `ResistorColorScreen`, `ServiceLoadScreen`, `UnitConverterScreen`, `NecReferenceScreen`.
- **Rationale**: Special visual-risk screens (animated canvas `ResistorIllustration`), complex checkbox forms (`ServiceLoadScreen`), and multi-category unit converters.

---

## 4. Special-Risk Screens

1. **`ResistorColorScreen` (`ResistorColorScreen.kt`)**:
   - **Risk**: Uses dynamic color state animations (`animateColorAsState`) and a complex custom Canvas drawing function (`ResistorIllustration`) with band label coordinates.
   - **Mitigation**: Handle in Batch 5; preserve exact Canvas drawing offsets and color band mapping.
2. **`ServiceLoadScreen` (`Screens.kt`)**:
   - **Risk**: Multi-input dwelling load form with interactive checkboxes for small appliance, laundry, A/C, and heating.
   - **Mitigation**: Handle in Batch 5; preserve checkbox states and NEC 220.82 demand equations.

---

## 5. Protected Functionality Confirmation

- **Calculator Formulas & Algorithms**: 100% Protected (Outside migration scope).
- **`CalculatorViewModel.kt`**: 100% Protected.
- **`UnitConversion.kt`**: 100% Protected.
- **DataStore & Persistence**: 100% Protected.
- **Navigation & Routes**: 100% Protected.
- **Search & Pinning Behavior**: 100% Protected.

---

## 6. Final Status
- **Files Modified**: **0** (ZERO files modified).
- **Code Written**: **0 lines**.
- **Voltage Drop**: **Frozen & Untouched**.
- **Ohm's Law**: **Frozen & Untouched**.
- **Dashboard**: **Untouched**.
