# Electrical Calculator Pro 2026 V2 ⚡

**Professional-Grade Electrical Engineering Toolkit for Android**

Developed by **MNC Developer** — an offline-first, precision electrical calculator built for electricians, technicians, engineers, and students who need fast, reliable NEC-compliant calculations in the field or on the job site.

**Google Play (Electrical Calculator Pro):**
[View the Android app on Google Play](https://play.google.com/store/apps/details?id=com.mncdev.electricalcalculatorpro)
---

## Why We Built This

Every day, electrical professionals reach for a calculator, a codebook, and a conversion chart. Too many existing apps are either too simple (Ohm's Law only) or too bloated (require internet, ads, or subscriptions). **Electrical Calculator Pro** was created to fill that gap: a single, fast, offline app that covers the full range of common electrical calculations — from a quick Ohm's Law check to a full NEC 220.82 service load — all backed by real code references and professional-grade accuracy.

Our goal: **one tap, one answer, zero friction.**

---

## Features

- **18 calculators** covering essentials, distribution, loads, and specialty tools
- **NEC 2023 references** built into every relevant calculation
- **Offline-first** — no internet connection required; all logic runs locally
- **Material You (Dynamic Color)** — adapts to your system theme
- **Dark / Light / System** theme support
- **Custom splash screen** with animated branding
- **Pin / unpin** favorite tools for instant access on the dashboard
- **Search** across all tools from the home screen
- **In-app review** prompt (Google Play In-App Review API)
- **Animated results** with formulas, substitution steps, and reasoning
- **Visual aids** — gauge arc, fill bar, voltage drop chart, circuit diagram, color band illustration
- **Standard tables** built in — E12 resistors, fuse sizes, NEC conduit fill, ampacity, grounding, and more

---

## Calculators & Formulas

### Essentials

| Calculator | Formula / Method | NEC Reference |
|---|---|---|
| **Ohm's Law** | V = I &times; R, P = V &times; I (enter any two) | — |
| **Voltage Drop** | Vd = 2 &times; L &times; I &times; &rho; / A (DC/1&phi;) | NEC 210.19(A) |
| | Vd = &radic;3 &times; L &times; I &times; &rho; / A (3&phi;) | NEC 215.2(A)(4) |
| **Power** | P = V &times; I (1&phi;), P = &radic;3 &times; V &times; I (3&phi;) | — |
| | kW / HP / BTU/h conversions | — |
| **Wire Size** | A = 2 &times; L &times; I &times; &rho; / (Vd &times; V) | NEC 310.16 (ampacity) |
| **Motor FLA** | FLA = (HP &times; 746) / (V &times; Eff &times; PF) (1&phi;) | NEC 430.248, 430.250 |
| | FLA = (HP &times; 746) / (&radic;3 &times; V &times; Eff &times; PF) (3&phi;) | |

### Distribution

| Calculator | Formula / Method | NEC Reference |
|---|---|---|
| **Cable Tray Fill** | Fill % = (&Sigma; cable area) / tray area &times; 100 | NEC 392.22 |
| **Conduit Fill** | Fill % = (&Sigma; conductor area) / conduit area &times; 100 | NEC Chapter 9, Tables 4 & 5 |
| **Transformer** | kVA sizing, I = kVA &times; 1000 / (V &times; &radic;3) (3&phi;) | NEC 450.3 |
| | Fault current: I_sc = I_full_load &times; 100 / %Z | |
| **Grounding** | GEC per 250.66 (table lookup by service size) | NEC 250.66, 250.122 |
| | EGC per 250.122 (table lookup by OCPD rating) | |
| **Short-Circuit** | I_sc = (kVA &times; 1000) / (V &times; &radic;3) / (%Z/100) + conductor impedance | NEC 110.24 |

### Loads & Specialty

| Calculator | Formula / Method | NEC Reference |
|---|---|---|
| **Service Load** | NEC 220.82 Optional Method: general lighting + appliance + HVAC | NEC 220.82 |
| **Power Factor Correction** | Qc = P &times; (tan &phi;&#8321; &minus; tan &phi;&#8322;) | NEC 460 |
| **EV Charger** | P = V &times; I; Energy = P &times; t; Charge time = battery kWh / P | NEC 625.42 |
| **Solar PV** | V_oc_max_adjusted = V_oc &times; [1 + (&beta; &times; (25 &minus; T_min))] | NEC 690.7, 690.8 |
| | String sizing, array power | |

### Tools & Reference

| Calculator | Description |
|---|---|
| **LED Resistor** | R = (V_supply &minus; n &times; V_fwd) / I; nearest E12 value, wattage, circuit diagram |
| **Resistor Color Code** | 4/5/6-band decoder with animated color band illustration |
| **Capacitor** | Xc = 1 / (2&pi;fC); Series: 1/C_eq = &Sigma; 1/C_i; Parallel: C_eq = &Sigma; C_i |
| **Fuse** | I_fuse_min = I_load &times; multiplier (110-175% by load type); nearest standard fuse |
| **Unit Converter** | Electrical units: Power, Temperature, Wire size, Energy, Length |
| **NEC Reference** | Quick-lookup tables: 310.16 ampacity, 250.66 GEC, 250.122 EGC, 430.250 motor FLC, conduit fill |

---

## Load Types for Fuse Sizing

| Load Type | Multiplier |
|---|---|
| Resistive (heaters, incandescent) | 125% |
| General lighting / receptacles | 125% |
| Motors (single & multi) | 175% |
| Transformers / inrush loads | 150% |
| Capacitor banks | 165% |
| General inductive | 125% |
| Electronic / DC supply | 110% |

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 2.1.21 |
| **UI** | Jetpack Compose (Material 3) with Dynamic Color |
| **Navigation** | Navigation Compose 2.9.0 |
| **Architecture** | MVVM (ViewModel + DataStore + state hoisting) |
| **State** | Compose `mutableStateOf`, DataStore Preferences |
| **Theming** | Custom `ThemeManager` with LIGHT / DARK / SYSTEM modes |
| **Animations** | Compose Animation (Canvas gauge, color bands, splash fade, animated counter) |
| **Splash** | AndroidX Core SplashScreen API |
| **Review** | Google Play In-App Review (ReviewManager) |
| **Build** | AGP 8.9.1, Kotlin Compose Plugin |
| **Min SDK** | 26 (Android 8.0) |
| **Target SDK** | 36 |

---

## Project Structure

```
app/src/main/java/com/mncdev/electricalcalculatorpro/
├── MainActivity.kt          # Activity, NavHost, drawer, splash screen
├── Screens.kt               # Screen enum, all calculator UIs, settings, about
├── CalculatorViewModel.kt   # State holder for every calculator input
├── Components.kt            # Shared composables (Input, Result, GaugeArc, FormulaPanel, etc.)
├── UnitConversion.kt        # Unit enums, converter, E12/fuse tables, color bands
├── ThemeManager.kt          # Theme mode persistence & ElectricalCalculatorTheme
├── UserPreferences.kt       # DataStore for pinned tools
├── LedResistorScreen.kt     # Standalone LED resistor calculator
├── ResistorColorScreen.kt   # Standalone resistor color decoder
├── CapacitorScreen.kt       # Standalone capacitor calculator
├── FuseScreen.kt            # Standalone fuse calculator
└── (test/)
    └── ElectricalFormulaTest.kt  # 22 unit tests
```

---

## Installation

1. Download from the [Google Play Store](https://play.google.com/store/apps/details?id=com.mncdev.electricalcalculatorpro)
2. Or clone and build locally:
   ```bash
   git clone https://github.com/mncdev/electrical-calculator-pro.git
   cd electrical-calculator-pro
   ./gradlew assembleDebug
   ```
3. Install the APK from `app/build/outputs/apk/debug/`

---

## Testing

The project includes **22 unit tests** covering core electrical formulas:

- Ohm's Law (V, I, R, P)
- Voltage drop (Cu/Al, 1&phi;/3&phi;)
- Power (1&phi;/3&phi;)
- Wire size (Cu/Al, 1&phi;/3&phi;)
- Motor FLA (1&phi;/3&phi;)
- HP / kW conversion
- Number formatting (finite, infinite, NaN, zero)
- Temperature conversion (&deg;C &harr; &deg;F)

Run tests:
```bash
./gradlew test
```

---

## License

Copyright &copy; 2026 **MNC Developer**. All rights reserved.

This project is proprietary software. Unauthorized copying, distribution, modification, or use of this code is strictly prohibited.

---

## Developer

**MNC Developer**
- Website: [https://www.mncdeveloper.site/](https://www.mncdeveloper.site/)
- Email: techmith99@gmail.com
- Google Play: [MNC Developer on Play Store](https://play.google.com/store/apps/dev?id=6332864007738524197)

---

*Built with &hearts; for the electrical community.*

## License & Intellectual Property

**Proprietary Software — All Rights Reserved**

Copyright © 2026 **MNCDeveloper**.

This application is independently designed, developed, and owned by MNCDeveloper.

This repository is publicly available for informational, reference, and portfolio demonstration purposes only. This project is not open-source software.

Unauthorized copying, modification, redistribution, commercial exploitation, and publication of proprietary materials are prohibited, except as permitted by applicable law or GitHub's Terms of Service.

All original intellectual property and commercial rights are exclusively reserved by MNCDeveloper.

For licensing inquiries or usage permissions, please contact MNCDeveloper.

For complete licensing terms, refer to the [LICENSE](LICENSE) file.
