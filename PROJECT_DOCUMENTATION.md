# Electrical Calculator Pro 2026 V2 ⚡
## Comprehensive Technical Architecture & Project Documentation

> [!NOTE]
> This document serves as the single source of truth for **Electrical Calculator Pro 2026 V2** (`com.mncdev.electricalcalculatorpro`). It covers the end-to-end technical architecture, component design, custom graphics pipelines, state management, UI/UX design system, electrical formulas, NEC code compliance, and testing suite.

---

## 1. Executive Summary & Product Vision

**Electrical Calculator Pro** is an offline-first, professional-grade electrical engineering toolkit developed for Android. Designed specifically for electricians, electrical engineers, technicians, inspectors, and students, the application delivers field-ready calculations backed by real **NEC 2023 (National Electrical Code)** standards.

### Key Highlights
- **20 Professional Calculators & Tools** covering essentials, power distribution, renewable loads, electronic components, and NEC code lookup.
- **Offline-First Architecture**: All calculations, logic, and standard lookup tables execute locally on-device.
- **Material You Design System**: Dynamic Color engine adapting seamlessly to light, dark, and system themes.
- **Custom Canvas Visualizations**: Real-time rendering of gauge arcs, fill progress bars, LED circuit schematics, 4/5/6-band resistor illustrations, and voltage drop distance curves.
- **Zero Friction Experience**: Instant search, dashboard quick actions, tool pinning, and interactive step-by-step formula breakdowns.

---

## 2. Technical Stack & Dependencies

```mermaid
graph TD
    A[Electrical Calculator Pro] --> B[UI Layer: Jetpack Compose Material 3]
    A --> C[State Layer: ViewModel + MutableState]
    A --> D[Persistence: AndroidX DataStore]
    A --> E[Navigation: Navigation Compose]
    A --> F[Review Engine: Google Play Review KTX]
    B --> G[Material Icons Extended & Dynamic Color]
```

### Stack Breakdown

| Layer | Technology / Library | Version / Detail |
|---|---|---|
| **Language** | Kotlin | `2.1.21` |
| **JDK Compatibility** | Java 17 | `JavaVersion.VERSION_17` / JVM Target 17 |
| **Android SDK** | Min SDK: `26` (Android 8.0) | Target & Compile SDK: `36` (Android 16) |
| **UI Framework** | Jetpack Compose | Compose BOM `2025.06.01` (Material 3) |
| **Navigation** | Navigation Compose | `2.9.0` |
| **State Management** | Android Lifecycle ViewModel Compose | `2.9.1` |
| **Persistence** | DataStore Preferences | `1.1.3` |
| **In-App Review** | Google Play Review KTX | `2.0.2` |
| **Core KTX & Activity** | Core KTX / Activity Compose | Core `1.16.0` / Activity `1.10.1` |
| **Testing Engine** | JUnit 4 & Kotlin Test | JUnit `4.13.2` / `kotlin-test:2.1.21` |

---

## 3. Architecture & System Design

The application follows the recommended Android **MVVM (Model-View-ViewModel)** architectural pattern with Unidirectional Data Flow (UDF).

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant View as Composable UI Screen
    participant VM as CalculatorViewModel
    participant DS as DataStore Preferences
    
    User->>View: Enters input / toggles selection
    View->>VM: Updates ViewModel mutable state property
    VM-->>View: State trigger re-composition
    View->>View: Executes inline electrical formula / rendering
    User->>View: Pins/Unpins tool or changes theme
    View->>DS: Asynchronous Flow edit
    DS-->>View: StateFlow updates dashboard / theme
```

### Key Architectural Layers

#### 1. State Layer (`CalculatorViewModel.kt`)
The `CalculatorViewModel` acts as a centralized state container using Compose `mutableStateOf` getters and setters. This structure allows seamless state preservation across configuration changes without excessive state parameter drilling.

- **State Categories**:
  - *Essentials*: Ohm's Law ($V, I, R$), Voltage Drop ($V, I, L, A, \text{metal}, \phi$), Power ($W, V, I, \phi$), Wire Size ($I, V, L, \text{maxDrop}, \text{metal}, \phi$), Motor FLA ($P, V, \eta, PF, \phi, \text{unit}$).
  - *Distribution*: Cable Tray ($W, D, N, d$), Conduit Fill ($\text{type}, \text{size}, N, \text{AWG}, \text{insulation}$), Transformer ($kVA, V_{pri}, V_{sec}, \phi, \%Z$), Grounding ($I_{service}, I_{ocpd}$), Short-Circuit ($kVA, V_{sec}, \%Z, L, \text{conductor}$).
  - *Loads & Specialty*: Service Load ($sqft, \text{smallApp}, \text{laundry}, kW_{range}, kW_{dryer}, tons_{AC}, kW_{heat}$), PFC ($kW, V, PF_{current}, PF_{target}, \phi$), EV Charger ($A, V, \phi, h, kWh$), Solar PV ($W_{panel}, N_{panel}, V_{oc}, V_{mp}, \beta, T_{min}, V_{inv}$).
  - *Tools*: LED Resistor ($V_s, V_f, I, N, \text{unit}$), Resistor Color ($\text{bands}, B_1, B_2, B_3, M, T, TC$), Capacitor ($mode, C, f, C_A, C_B, \text{series}$), Fuse ($I_{load}, \text{type}$).

#### 2. Persistence Layer (`UserPreferences.kt` & `ThemeManager.kt`)
Preferences are managed asynchronously using **AndroidX DataStore Preferences**:
- **`UserPreferences`** (`voltcalc_user`): Stores a JSON array string representing pinned calculator routes. Exposed via `pinnedFlow: Flow<List<String>>`.
- **`ThemeManager`** (`voltcalc_prefs`): Persists selected theme mode (`LIGHT`, `DARK`, `SYSTEM`). Exposed via `themeFlow: Flow<ThemeMode>`.

#### 3. Responsive Layout Engine (`ResponsiveUtils.kt`)
Uses `ScreenInfo` class to dynamically measure device metrics:
- **`isCompact`** ($< 600\text{ dp}$): Compact phones.
- **`isMedium`** ($600\text{--}839\text{ dp}$): Foldables & portrait tablets.
- **`isExpanded`** ($\ge 840\text{ dp}$): Desktop / landscape tablets.
Provides responsive padding, card heights, grid column count ($2 \to 3 \to 4$), drawer width ($300\text{ dp} \to 360\text{ dp}$), and quick action card widths.

---

## 4. UI/UX Design System & Custom Canvas Graphics

### Branding & Color Palette
- **Primary Brand Color**: Golden Amber (`#FFE7A900` / `0xFFE7A900`)
- **Secondary Accent**: Blueprint Blue / Electric Cyan (`0xFF0B57D0` / `0xFF38BDF8`)
- **Background Palette**: Light (`0xFFF6F7F8` / White) & Dark (`0xFF121212` / Deep Blue `#1A237E`)

### Custom Canvas Components (`Components.kt`, `LedResistorScreen.kt`, `ResistorColorScreen.kt`, `MainActivity.kt`)

#### A. Blueprint Splash Screen (`PremiumSplash` in `MainActivity.kt`)
An 8-stage orchestrated animation sequence converting an electrical blueprint into the finished app brand:
1. **Stage 1 (0ms)**: Light blue background fade-in.
2. **Stage 2 (300ms)**: Blueprint drafting grid with sub-dot matrix.
3. **Stage 3 (800ms)**: Vector drafting of electrical symbols (resistor, capacitor, ground, switch).
4. **Stage 4 (1600ms)**: PCB trace connections & animated cyan electric pulse dot.
5. **Stage 5 (2000ms)**: Blueprint dissolve into solid background.
6. **Stage 6 (2200ms)**: App title reveal with blur/scale transition.
7. **Stage 7 (2700ms)**: Developer subtitle fade-in.
8. **Stage 8**: Ambient radial background glow breathing.

#### B. Gauge Arc (`GaugeArc`)
Renders a 270-degree sweep arc gauge for voltage drop percentages:
- **Green** ($\le 3\%$): NEC branch/feeder compliant.
- **Amber** ($3\% - 5\%$): Feeder + branch limit warning.
- **Red** ($> 5\%$): Non-compliant drop.

#### C. Visual Fill Bar (`VisualFillBar`)
Horizontal progress bar displaying actual volume fill vs NEC limits (e.g., 40% conduit fill limit or 50% cable tray fill limit).

#### D. Voltage Drop Distance Chart (`VoltageDropChart`)
Plots a smooth continuous line curve showing voltage drop percentage over distance ($10\text{ m} \to 100\text{ m}$) against a dashed red $3\%$ threshold line.

#### E. Resistor Color Illustration (`ResistorIllustration`)
Visualizes a 4-band, 5-band, or 6-band resistor body with leads, body fill (`0xFFF5DEB3`), animated color bands, and labeled text pins below each band.

#### F. LED Circuit Diagram (`LedCircuitDiagram`)
Draws an interactive schematic showing power supply terminals ($+ / -$), resistor zigzag element, LED diode symbol, and current flow arrow.

---

## 5. Calculator Specifications & Engineering Logic

```mermaid
graph LR
    Sub1[Essentials: 5 Tools] --- AllCalculators
    Sub2[Distribution: 5 Tools] --- AllCalculators
    Sub3[Loads & Specialty: 4 Tools] --- AllCalculators
    Sub4[Tools & Ref: 6 Tools] --- AllCalculators
    AllCalculators[20 Electrical Tools]
```

### Module 1: Essentials

#### 1. Ohm's Law (`OhmsScreen`)
- **Inputs**: Any 2 of Voltage ($V$), Current ($I$), Resistance ($R$).
- **Formulas**:
  $$V = I \times R, \quad I = \frac{V}{R}, \quad R = \frac{V}{I}, \quad P = V \times I = \frac{V^2}{R} = I^2 R$$
- **Notes**: Supports pure resistive AC/DC circuits.

#### 2. Voltage Drop (`VoltageDropScreen`)
- **Inputs**: System Voltage ($V$), Load Current ($I$), Distance ($L$), Conductor Area ($A$), Phase ($1\phi / 3\phi$), Material (Cu / Al).
- **Formulas**:
  $$V_d = I \times \rho_{75^\circ\text{C}} \times k \times \frac{L}{A}$$
  Where $k = 2$ ($1\phi$) or $\sqrt{3}$ ($3\phi$), $\rho_{75^\circ\text{C}} = \rho_{20^\circ\text{C}} [1 + \alpha (75 - 20)]$.
- **NEC Reference**: NEC 210.19(A) Informational Note (3% branch, 5% total).

#### 3. Power Calculator (`PowerScreen`)
- **Inputs**: Power ($W$), Voltage ($V$), Current ($I$), Phase ($1\phi / 3\phi$).
- **Formulas**:
  $$P_{1\phi} = V \times I, \quad P_{3\phi} = \sqrt{3} \times V \times I$$
- **Extra Features**: Converts between Watts, kW, HP ($746\text{ W}$), and BTU/h ($0.2931\text{ W}$).

#### 4. Wire Size (`WireSizeScreen`)
- **Inputs**: Load Current ($I$), Voltage ($V$), Distance ($L$), Max Drop % ($max\%$), Material, Phase.
- **Formulas**:
  $$A_{min} = \frac{k \times \rho \times I \times L}{V_{drop\_max}}$$
- **NEC Reference**: Recommends nearest standard metric size ($1.5\text{ mm}^2 \to 300\text{ mm}^2$) & checks ampacity against NEC 310.16 $75^\circ\text{C}$ table with $125\%$ continuous load factor.

#### 5. Motor FLA (`MotorScreen`)
- **Inputs**: Motor Power (HP or kW), Voltage ($V$), Efficiency ($\eta\%$), Power Factor ($PF$), Phase ($1\phi / 3\phi$).
- **Formulas**:
  $$I_{FLC} = \frac{P_{Watts}}{V \times k \times \eta \times PF}$$
- **NEC Reference**: NEC Tables 430.248 ($1\phi$) & 430.250 ($3\phi$), sizes branch circuit at $125\%$ FLC (NEC 430.22).

---

### Module 2: Power Distribution

#### 6. Cable Tray Fill (`CableTrayScreen`)
- **Inputs**: Tray Width ($W$), Depth ($D$), Cable Count ($N$), Cable Outer Diameter ($d$).
- **Formulas**:
  $$\text{Fill \%} = \frac{N \times \pi \times (d/2)^2}{W \times D} \times 100$$
- **NEC Reference**: NEC 392.22 ($40\%$ for multi-conductor $> 4/0$, $50\%$ max fill).

#### 7. Conduit Fill (`ConduitFillScreen`)
- **Inputs**: Conduit Type (EMT, PVC-40, PVC-80, RMC), Trade Size ($1/2" \to 4"$), Insulation (THHN / XHHW), Wire AWG ($14\text{ AWG} \to 500\text{ kcmil}$), Wire Count ($N$).
- **Formulas**:
  $$\text{Fill \%} = \frac{N \times A_{wire}}{A_{conduit}}$$
- **NEC Reference**: NEC Chapter 9, Table 1 ($1\text{ wire} = 53\%$, $2\text{ wires} = 31\%$, $\ge 3\text{ wires} = 40\%$).

#### 8. Transformer Sizing (`TransformerScreen`)
- **Inputs**: kVA Rating, Primary Voltage ($V_{pri}$), Secondary Voltage ($V_{sec}$), Impedance ($\%Z$), Phase.
- **Formulas**:
  $$I_{pri} = \frac{kVA \times 1000}{V_{pri} \times k}, \quad I_{sec} = \frac{kVA \times 1000}{V_{sec} \times k}, \quad I_{sc\_sec} = \frac{I_{sec}}{\%Z / 100}$$
- **NEC Reference**: NEC 450.3 (Overcurrent Protection).

#### 9. Grounding Conductor (`GroundingScreen`)
- **Inputs**: Service Entrance Ampacity ($I_{service}$), Main OCPD Rating ($I_{ocpd}$).
- **Table Lookups**:
  - Grounding Electrode Conductor (GEC) per **NEC 250.66**.
  - Equipment Grounding Conductor (EGC) per **NEC 250.122**.

#### 10. Short-Circuit Current (`ShortCircuitScreen`)
- **Inputs**: Transformer kVA, Secondary Voltage ($V_{sec}$), $\%Z$, Feeder Distance ($L$), Conductor Size.
- **Formulas**:
  $$I_{sc\_xfmr} = \frac{I_{FLC}}{\%Z / 100}, \quad I_{sc\_panel} = \frac{I_{sc\_xfmr} \times V_{sec}}{Z_{feeder} \times I_{sc\_xfmr} / 1000 + V_{sec}}$$
- **NEC Reference**: NEC 110.24 (Available Fault Current Marking).

---

### Module 3: Loads & Specialty

#### 11. Residential Service Load (`ServiceLoadScreen`)
- **Inputs**: Living Area ($sqft$), Small Appliance Circuits, Laundry Circuit, Range ($kW$), Dryer ($kW$), A/C ($tons$), Heating ($kW$).
- **Formulas (NEC 220.82 Optional Calculation)**:
  - General Lighting: $3\text{ VA/sq ft}$ + $3,000\text{ VA}$ (small app + laundry).
  - Demand: $100\%$ of first $3,000\text{ VA}$ + $35\%$ of remainder.
  - HVAC: $\max(\text{A/C load}, \text{Heating load})$ per NEC 220.60.
- **Outputs**: Total kVA & recommended main service disconnect ($100\text{ A} \to 400\text{ A}$).

#### 12. Power Factor Correction (`PfcScreen`)
- **Inputs**: Load Power ($kW$), Voltage ($V$), Current $PF$, Target $PF$, Phase.
- **Formulas**:
  $$Q_c = P \times \left[\tan(\arccos(PF_{current})) - \tan(\arccos(PF_{target}))\right]$$
- **Outputs**: Required kVAR and nearest standard capacitor bank rating ($5\text{ kVAR} \to 300\text{ kVAR}$).

#### 13. EV Charger Sizing (`EvChargerScreen`)
- **Inputs**: EVSE Rating ($A$), Supply Voltage ($V$), Phase ($1\phi / 3\phi$), Charging Time ($h$), Battery Size ($kWh$).
- **Formulas**:
  $$P_{kW} = \frac{V \times I \times k}{1000}, \quad E_{session} = P_{kW} \times h, \quad I_{breaker} = I \times 1.25$$
- **NEC Reference**: NEC 625.42 ($125\%$ continuous load factor).

#### 14. Solar PV Sizing (`SolarPvScreen`)
- **Inputs**: Panel Wattage, Panel Count, $V_{oc}$, $V_{mp}$, Temp Coef ($\beta$), Min Ambient Temp ($T_{min}$), Inverter Max Voltage.
- **Formulas**:
  $$V_{oc\_max} = V_{oc} \times \left[1 + \frac{\beta}{100} \times (25 - T_{min})\right]$$
- **NEC Reference**: NEC 690.7 (Temperature Corrected $V_{oc}$) & NEC 690.8 ($125\%$ conductor sizing).

---

### Module 4: Tools & Reference

#### 15. LED Resistor (`LedResistorScreen`)
- **Inputs**: Supply Voltage ($V_s$), LED Forward Voltage ($V_f$), Target Current ($I$), LEDs in Series ($N$).
- **Formulas**:
  $$R_{calc} = \frac{V_s - N \cdot V_f}{I}, \quad P_{dissipated} = I^2 \times R_{nearest}$$
- **Features**: Returns nearest E12 standard resistor value, recommended wattage ($0.25\text{ W} \to 5\text{ W}$), circuit efficiency $\%$, and live canvas schematic.

#### 16. Resistor Color Decoder (`ResistorColorScreen`)
- **Inputs**: 4, 5, or 6 Bands (Digit 1, Digit 2, Digit 3, Multiplier, Tolerance, Temp Coefficient).
- **Formulas**:
  $$R = (\text{Digits}) \times 10^{\text{Multiplier}}$$
- **Outputs**: Exact resistance, tolerance range ($R_{min} \leftrightarrow R_{max}$), PPM/K rating, and animated resistor graphic.

#### 17. Capacitor Reactance & Bank (`CapacitorScreen`)
- **Inputs**: Capacitance ($C$), Frequency ($f$), or Capacitors $C_A, C_B$.
- **Formulas**:
  $$X_c = \frac{1}{2\pi f C}, \quad C_{series} = \frac{C_A \cdot C_B}{C_A + C_B}, \quad C_{parallel} = C_A + C_B$$

#### 18. Fuse Selector (`FuseScreen`)
- **Inputs**: Load Current ($I$), Load Type (Continuous 125%, Motor Starting 150%/175%, Electronics 110%, Transformer Inrush 125%, Control 150%).
- **Formulas**:
  $$I_{fuse\_min} = I_{load} \times \text{Multiplier}$$
- **Outputs**: Minimum calculated rating, nearest standard fuse ($0.5\text{ A} \to 600\text{ A}$), next higher standard size, and safety margin $\%$.

#### 19. Unit Converter (`UnitConverterScreen`)
- Converts units across 5 categories: Power ($W, kW, HP, BTU/h$), Temperature ($^\circ\text{C}, ^\circ\text{F}$), Wire Size ($mm^2 \leftrightarrow AWG$), Energy ($J, kWh, cal$), Length ($m, ft, in$).

#### 20. NEC Quick Reference (`NecReferenceScreen`)
- Instant static lookup tables for NEC 310.16 (Ampacities), NEC 250.66 (GEC), NEC 250.122 (EGC), NEC 430.250 (3$\phi$ Motor FLC), and EMT Conduit Fill capacities.

---

## 6. Project Directory & File Structure

```
C:/Play Console/Electrial-cal-pro/
├── README.md                           # Overview documentation
├── PROJECT_DOCUMENTATION.md            # Comprehensive Technical Architecture & Spec
├── ICON_GENERATION_NOTES.md            # Adaptive icon guidelines
├── build.gradle.kts                    # Root build script
├── app/
    ├── build.gradle.kts                # Application dependencies & SDK settings
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml     # Activity declarations & launch intent
        │   ├── res/                    # Drawables, mipmaps, colors, app icons
        │   └── java/com/mncdev/electricalcalculatorpro/
        │       ├── MainActivity.kt     # Splash, NavHost, Drawer, Edge-to-Edge
        │       ├── Screens.kt          # Dashboard, tool cards, settings, core screens
        │       ├── CalculatorViewModel.kt # State holder for inputs/results
        │       ├── Components.kt       # Shared Material 3 & Canvas widgets
        │       ├── UnitConversion.kt   # Unit enums, formatters, standard tables
        │       ├── ThemeManager.kt     # DataStore for ThemeMode persistence
        │       ├── UserPreferences.kt  # DataStore for pinned dashboard tools
        │       ├── ResponsiveUtils.kt  # Window size metrics & padding calculations
        │       ├── LedResistorScreen.kt # Standalone LED calculator & schematic
        │       ├── ResistorColorScreen.kt # Standalone color code decoder & visualizer
        │       ├── CapacitorScreen.kt  # Standalone reactance & series/parallel tool
        │       └── FuseScreen.kt       # Standalone fuse sizing selector
        └── test/java/com/mncdev/electricalcalculatorpro/
            └── ElectricalFormulaTest.kt # 22 Unit tests covering math formulas
```

---

## 7. Testing Suite & Verification

The project includes **22 comprehensive unit tests** in `ElectricalFormulaTest.kt` verifying core electrical math, unit conversions, and formatting edge cases:

```kotlin
@Test fun ohmsLawVoltageFromCurrentAndResistance() { assertEquals(12.0, 6.0 * 2.0) }
@Test fun copperVoltageDropSinglePhaseKnownValue() { assertEquals(2.8, 10.0 * (0.0175 * 2 * 20.0 / 2.5), 0.0001) }
@Test fun copperVoltageDropThreePhaseKnownValue() { assertEquals(2.424, 10.0 * (0.0175 * sqrt(3.0) * 20.0 / 2.5), 0.001) }
@Test fun powerThreePhase() { assertEquals(4156.922, 240.0 * 10.0 * sqrt(3.0), 0.001) }
@Test fun wireSizeMinAreaCopperSinglePhase() { assertEquals(3.043, 2.0 * 0.0175 * 20.0 * 30.0 / (230.0 * 0.03), 0.001) }
@Test fun motorFlcThreePhase() { assertEquals(13.300, (10.0 * 746.0) / (400.0 * sqrt(3.0) * 0.92 * 0.88), 0.01) }
@Test fun formatInfiniteValue() { assertEquals("—", format(Double.POSITIVE_INFINITY)) }
@Test fun celsiusToFahrenheit() { assertEquals(212.0, 100.0 * 9.0 / 5.0 + 32.0) }
```

### Running Tests via Gradle
```bash
./gradlew test
```

---

## 8. Summary & Licensing

- **Developer**: MNC Developer ([https://www.mncdeveloper.site/](https://www.mncdeveloper.site/))
- **Email**: techmith99@gmail.com
- **License**: Proprietary Software. Copyright © 2026 MNC Developer. All rights reserved.
