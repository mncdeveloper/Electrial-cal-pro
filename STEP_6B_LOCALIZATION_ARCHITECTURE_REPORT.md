# STEP 6B — Localization Architecture & String Strategy Report
**Project:** Electrical Calculator Pro (`com.mncdev.electricalcalculatorpro`)  
**Phase:** Step 6B — Architecture & Design Blueprint  
**Status:** **READ-ONLY SPECIFICATION COMPLETE — ZERO FILES MODIFIED**

---

## 1. Files Inspected
The following 12 project files were thoroughly reviewed line-by-line to establish this localization architecture:

1. `app/src/main/java/com/mncdev/electricalcalculatorpro/Screens.kt` *(Dashboard, Screen enum, Tool model, allTools registry, 17 screen composables)*
2. `app/src/main/java/com/mncdev/electricalcalculatorpro/Components.kt` *(Design system kit, NavCategory, NavTool, format(), search bar, category dock, badges)*
3. `app/src/main/java/com/mncdev/electricalcalculatorpro/MainActivity.kt` *(VoltCalcNavHost, Blueprint Splash, exit dialog)*
4. `app/src/main/java/com/mncdev/electricalcalculatorpro/CapacitorScreen.kt` *(Capacitive reactance screen)*
5. `app/src/main/java/com/mncdev/electricalcalculatorpro/FuseScreen.kt` *(Fuse selector screen)*
6. `app/src/main/java/com/mncdev/electricalcalculatorpro/LedResistorScreen.kt` *(LED resistor calculator & circuit Canvas)*
7. `app/src/main/java/com/mncdev/electricalcalculatorpro/ResistorColorScreen.kt` *(Resistor color decoder & resistor Canvas)*
8. `app/src/main/java/com/mncdev/electricalcalculatorpro/UnitConversion.kt` *(UnitConverter object, unit enums, resistor color band data)*
9. `app/src/main/java/com/mncdev/electricalcalculatorpro/CalculatorViewModel.kt` *(State container — Protected)*
10. `app/src/main/java/com/mncdev/electricalcalculatorpro/UserPreferences.kt` *(DataStore pinned tools — Protected)*
11. `app/src/main/java/com/mncdev/electricalcalculatorpro/ThemeManager.kt` *(DataStore theme switcher — Protected)*
12. `app/src/main/java/com/mncdev/electricalcalculatorpro/ElectricalFormulaTest.kt` *(Unit tests — Protected)*

---

## 2. Current Architecture Findings
Code inspection confirmed the findings from Step 6A and established the exact structural entry points for refactoring:

* **Tool Data Models:**
  - `Screens.kt` defines `Tool(val title: String, val subtitle: String, val icon: ImageVector, val screen: Screen)`.
  - `Components.kt` defines a near-identical `NavTool(val title: String, val subtitle: String, val icon: ImageVector, val screen: Screen)` and `defaultCategoryTools`.
  - *Finding:* `NavTool` is redundant with `Tool`. The localization architecture should unify tool definitions under `Tool` using `@StringRes` identifiers to eliminate duplicate data structures.
* **Category Models:**
  - `Components.kt` defines `NavCategory(val id: String, val label: String, val icon: ImageVector, val screens: List<Screen>)`.
  - `Screens.kt` defines `ConverterCategory(val name: String, val units: List<String>, val convert: ...)`.
  - *Finding:* Category `id`s (`"HOME"`, `"ESSENTIALS"`, `"DISTRIBUTION"`, `"LOADS"`, `"TOOLS"`) are stable language-neutral keys, but `label` is hardcoded.
* **Search Mechanics:**
  - In `Dashboard` (`Screens.kt`), filtering executes `allTools.filter { it.title.contains(searchQuery, ignoreCase = true) || it.subtitle.contains(...) }`.
  - *Finding:* Search relies directly on English string fields (`title` and `subtitle`). Localizing these fields without updating search logic would break search queries.
* **Navigation & Persistence (Architecturally Clean):**
  - Navigation routes use `Screen` enum values (`Screen.OHMS.name`).
  - DataStore persistence stores `"light"`, `"dark"`, `"system"` for theme and `["OHMS", "VOLTAGE_DROP"]` for pinned tools.
  - *Finding:* **100% Language-Neutral**. Navigation and DataStore persistence are completely decoupled from UI labels and require zero logic changes.

---

## 3. Proposed String Resource Architecture (`strings.xml`)

All user-visible strings will be centralized into `app/src/main/res/values/strings.xml` using a structured, domain-scoped naming convention.

### Resource Naming Scheme

| Namespace Prefix | Scope / Category | Representative Examples |
|---|---|---|
| `app_*` | Application metadata | `app_name` = "Electrical Calculator Pro", `app_developer` = "Developed by MNC Developer" |
| `nav_*` | Navigation categories | `nav_home` = "Home", `nav_essentials` = "Essentials", `nav_distribution` = "Distribution" |
| `tool_*` | Tool titles & subtitles | `tool_ohms_title` = "Ohm’s Law", `tool_ohms_subtitle` = "Solve V, I, R or P" |
| `action_*` | Buttons & user actions | `action_calculate` = "Calculate", `action_clear` = "Clear", `action_show_formula` = "Show Formula" |
| `label_*` | Input fields & form labels | `label_voltage` = "Voltage (V)", `label_current` = "Current (I)", `label_phase` = "Phase" |
| `chip_*` | Selection chip choices | `chip_single_phase` = "Single-phase", `chip_three_phase` = "Three-phase", `chip_copper` = "Copper" |
| `status_*` | Status badges & levels | `status_pass` = "PASS", `status_warning` = "WARNING", `status_error` = "ERROR" |
| `result_*` | Calculated result summaries | `result_wire_size_min` = "Min. required: %1$s mm²", `result_vd_pass` = "✓ NEC 210.19(A)..." |
| `header_*` | Section titles | `header_quick_calculate` = "Quick Calculate", `header_pinned` = "Pinned", `header_formula` = "Formula" |
| `settings_*` | Settings & preferences | `settings_theme` = "Theme", `settings_theme_dark` = "Dark Mode", `settings_rate_app` = "Rate App" |
| `dialog_*` | Confirmation dialogs | `dialog_exit_title` = "Exit Electrical Calculator Pro?", `dialog_confirm` = "Exit", `dialog_cancel` = "Cancel" |
| `cd_*` | Accessibility descriptors | `cd_search` = "Search", `cd_clear_search` = "Clear search", `cd_dark_mode` = "Dark Mode" |
| `safety_*` | Safety tip sentences | `safety_tip_1` = "Always verify the circuit is de-energized before working." |
| `msg_*` | Messages & empty states | `msg_no_results` = "No results found", `msg_enter_inputs` = "Enter valid inputs" |
| `notes_*` | Engineering notes & guides | `notes_ohms_law` = "Ohm's law defines the relationship between voltage, current...", etc. |

---

## 4. Proposed Tool & Category Model Architecture

### A. Refactored `Tool` Model
`Tool` will hold string resource references and language-independent search keywords:

```kotlin
data class Tool(
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val icon: ImageVector,
    val screen: Screen,
    val searchKeywords: List<String> = emptyList()
)
```

* **Single Source of Truth:** `NavTool` in `Components.kt` will be removed in favor of `Tool` in `Screens.kt`. Both `Dashboard` and `CategoryLauncherPanel` will consume `allTools`.
* **Example Instance:**
  ```kotlin
  Tool(
      titleRes = R.string.tool_voltage_drop_title,
      subtitleRes = R.string.tool_voltage_drop_subtitle,
      icon = Icons.Outlined.ElectricBolt,
      screen = Screen.VOLTAGE_DROP,
      searchKeywords = listOf("voltage", "drop", "vd", "cable", "loss", "nec 210.19", "wire")
  )
  ```

### B. Refactored `NavCategory` Model
```kotlin
data class NavCategory(
    val id: String, // Stable ID e.g. "ESSENTIALS"
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val screens: List<Screen>
)
```

### C. Refactored `ConverterCategory` Model
```kotlin
data class ConverterCategory(
    @StringRes val nameRes: Int,
    val units: List<String>, // SI unit symbols remain standard
    val convert: (Double, Int, Int) -> Double
)
```

---

## 5. Decoupled Search Architecture

To ensure search functions seamlessly in any language:

1. **Context-Aware Matching:** In `Dashboard`, search checks three independent criteria against the user's input query:
   - Match against localized Title: `context.getString(tool.titleRes).contains(query, ignoreCase = true)`
   - Match against localized Subtitle: `context.getString(tool.subtitleRes).contains(query, ignoreCase = true)`
   - Match against stable Keywords & Route: `tool.searchKeywords.any { it.contains(query, ignoreCase = true) } || tool.screen.name.contains(query, ignoreCase = true)`
2. **Benefit:** Users searching in English (e.g. `"VD"`, `"Voltage"`, `"V=IR"`) or in their local language (e.g. Spanish `"Caída de tensión"`) will both successfully find the correct tool card.

---

## 6. Dynamic String Strategy

All Kotlin string interpolations and manual concatenations will be replaced with XML string formatting templates using **positional arguments** (`%1$s`, `%2$s`, etc.).

### Selected Transformation Examples

| Current Hardcoded Interpolation | Target XML String Resource | Target Compose Usage |
|---|---|---|
| `"Min. required: ${format(minArea)} mm²"` | `<string name="result_wire_min">Min. required: %1$s mm²</string>` | `stringResource(R.string.result_wire_min, format(minArea))` |
| `"Recommended: ${format(rec)} mm² $mat · Est. drop: ${format(drop)} V"` | `<string name="result_wire_rec">Recommended: %1$s mm² %2$s · Est. drop: %3$s V</string>` | `stringResource(R.string.result_wire_rec, format(rec), matLabel, format(drop))` |
| `"NEC 310.16 75°C: ${format(rec)} mm² $mat = ${format(amp)} A"` | `<string name="result_nec_ampacity">NEC 310.16 75°C: %1$s mm² %2$s = %3$s A</string>` | `stringResource(R.string.result_nec_ampacity, format(rec), matLabel, format(amp))` |
| `"FLC: ${format(flc)} A\n${format(kw)} kW / ${format(hp)} HP"` | `<string name="result_motor_flc">FLC: %1$s A\n%2$s kW / %3$s HP</string>` | `stringResource(R.string.result_motor_flc, format(flc), format(kw), format(hp))` |

---

## 7. Pluralization Strategy

Count-dependent UI text will be extracted into Android `<plurals>` resources:

```xml
<plurals name="resistor_band_count">
    <item quantity="one">%d Band</item>
    <item quantity="other">%d Bands</item>
</plurals>

<plurals name="cable_count_label">
    <item quantity="one">%d cable</item>
    <item quantity="other">%d cables</item>
</plurals>

<plurals name="solar_panel_count_label">
    <item quantity="one">%d panel</item>
    <item quantity="other">%d panels</item>
</plurals>
```

* **Compose Usage:**
  ```kotlin
  pluralStringResource(R.plurals.resistor_band_count, count, count)
  ```

---

## 8. Number & Unit Formatting Strategy

A strict separation will be maintained between localized display numbers and fixed mathematical expressions:

1. **User-Facing Number Presentation:**
   - Standard display values in result cards, input fields, and summaries will use `format(value)` or `NumberFormat.getInstance(Locale.getDefault())` to respect local decimal conventions (dot vs comma).
2. **Mathematical Equations & Step-by-Step Renderings:**
   - Equations displayed inside `FormulaPanel` (e.g. `Vd = 2 × 10 × 0.0175 × 20 ÷ 2.5 = 2.80 V`) must retain fixed `Locale.US` number formatting so mathematical operators (`*`, `/`, `.`) remain unambiguous across all locales.
3. **Engineering Units:**
   - Engineering unit symbols (`V`, `A`, `W`, `kW`, `Ω`, `kΩ`, `MΩ`, `Hz`, `kHz`, `MHz`, `F`, `µF`, `nF`, `pF`, `kVA`, `kVAR`, `mm²`, `in²`, `HP`, `BTU/h`) are international technical standards and will remain uniform.

---

## 9. Technical Terminology Policy

| Term Category | Rule | Examples | Reasoning |
|---|---|---|---|
| **SI Unit Symbols** | **DO NOT TRANSLATE** | `V`, `A`, `W`, `kW`, `MW`, `Ω`, `kΩ`, `MΩ`, `Hz`, `kHz`, `MHz`, `F`, `µF`, `nF`, `pF`, `kVA`, `kVAR`, `mm²`, `in²` | Internationally standardized SI units recognized across all engineering standards. |
| **Formulas & Math Variables** | **DO NOT TRANSLATE** | $V = I \times R$, $P = V \times I$, $V_d = \sqrt{3} \cdot I \cdot R \cdot L / A$, $\rho$, $\eta$, $\phi$, $\%Z$ | Standard mathematical variable notation in electrical engineering physics. |
| **Code Citations** | **PRESERVE CITATION** | `NEC`, `NEC 2023`, `NEC 210.19(A)`, `NEC 310.16`, `NEC 250.66`, `NEC 250.122` | Specific US National Electrical Code section citations must remain precise. |
| **Conductor/Insulation Codes** | **PRESERVE SYMBOL** | `AWG`, `THHN`, `XHHW` | Wire gauge and insulation chemistry designations. |
| **Surrounding UI Labels** | **FULLY TRANSLATE** | `"Voltage"`, `"Current"`, `"Resistance"`, `"Single-phase"`, `"Three-phase"`, `"Copper"`, `"Aluminum"` | Descriptive terms translated for native user understanding. |
| **Preserved Abbreviations** | **PRESERVE SHORT CODE + TRANSLATE SUBTITLE** | Tool titles: `PFC` *(Power Factor Correction)*, `EV` *(Electric Vehicle)* | Retains industry acronym while clarifying meaning in local language. |

---

## 10. Accessibility Strategy

All 11+ `contentDescription` properties will be migrated to `strings.xml` under the `cd_*` namespace:

* `R.string.cd_search`: `"Search"`
* `R.string.cd_clear_search`: `"Clear search"`
* `R.string.cd_close`: `"Close"`
* `R.string.cd_dark_mode`: `"Dark Mode"`
* `R.string.cd_version`: `"Version"`
* `R.string.cd_copy`: `"Copy"`
* `R.string.cd_share`: `"Share"`
* `R.string.cd_save`: `"Save"`

---

## 11. RTL (Right-To-Left) Strategy

1. **Layout Modifiers:** Code inspection confirms **0 hardcoded `left`/`right` padding parameters**. Jetpack Compose `start`/`end` modifiers automatically mirror layout bounds in RTL locales (Arabic, Hebrew).
2. **Auto-Mirrored Icons:** Replace directional navigation icons with auto-mirrored vector equivalents:
   - `Icons.AutoMirrored.Filled.ArrowForward`
   - `Icons.AutoMirrored.Outlined.ListAlt`
3. **Custom Canvas Visualizations Policy:**
   - `LedCircuitDiagram` (`LedResistorScreen.kt`): Keep schematic drawing visual orientation fixed LTR (standard electrical schematic convention worldwide where current flows $+ \to -$).
   - `ResistorIllustration` (`ResistorColorScreen.kt`): Keep color band drawing visually fixed LTR (color band order 1-2-3-multiplier-tolerance is standardized internationally).
   - `GaugeArc` & `VoltageDropChart` (`Components.kt`): Keep mathematical arc sweep and distance chart axes standard.

---

## 12. Long Translation & Responsive UI Strategy

To accommodate longer translated text (e.g. German, Spanish, French) without breaking responsive layouts across Phone, Foldable, Tablet, and Desktop:

* **`QuickActionCard`:** Replace fixed card text bounds with flexible `minLines = 1`, `maxLines = 2` text layout or dynamic text auto-scaling to prevent truncation.
* **`SegmentSelector` & `FilterChip`:** Use scrollable containers or dynamic chip padding for multi-word choice options.
* **`AdaptiveFloatingCategoryDock`:** Retain flexible drawer/dock layout bounds.

---

## 13. Settings & Dark Mode Strings Strategy

All Settings UI text will be extracted into `strings.xml` under `settings_*`:
* `settings_theme` = "Theme"
* `settings_theme_light` = "Light Mode"
* `settings_theme_dark` = "Dark Mode"
* `settings_theme_system` = "System Default"
* `settings_rate_app` = "Rate App"
* `settings_share_app` = "Share App"
* `settings_more_apps` = "More Apps"
* `settings_about` = "About Electrical Calculator Pro"

* **Theme Persistence Protection:** `ThemeManager` DataStore keys (`"light"`, `"dark"`, `"system"`) and `ThemeMode` enum remain 100% language-neutral.

---

## 14. Resource File Organization

* Base English strings will reside in `app/src/main/res/values/strings.xml`.
* Future target languages will be added seamlessly using standard Android locale folders:
  - `app/src/main/res/values-es/strings.xml` (Spanish)
  - `app/src/main/res/values-de/strings.xml` (German)
  - `app/src/main/res/values-fr/strings.xml` (French)
  - `app/src/main/res/values-ar/strings.xml` (Arabic)

---

## 15. Translation Readiness Guarantee

After English resource extraction (Phase 1) is complete, adding support for a new language will require:
1. Creating `res/values-<locale>/strings.xml`
2. Translating the string values in XML
3. **0 changes** to ViewModel logic
4. **0 changes** to calculation algorithms or formulas
5. **0 changes** to navigation routes
6. **0 changes** to DataStore persistence

---

## 16. Protected File Boundary

The following files are strictly protected and MUST remain untouched during localization implementation:

* `CalculatorViewModel.kt` *(All calculation logic, state properties, math formulas)*
* `UserPreferences.kt` *(DataStore keys and pinned tool arrays)*
* `ThemeManager.kt` *(DataStore theme persistence)*
* `ElectricalFormulaTest.kt` *(Unit test suite)*

---

## 17. Recommended Implementation Phases

To execute the localization work safely with zero disruption to app functionality:

* **STEP 6C — Core & Shared String Extraction:** Create `res/values/strings.xml`. Extract common buttons, category names, settings, navigation labels, accessibility descriptions, and update shared models (`NavCategory`, `ConverterCategory`).
* **STEP 6D — Calculator String Extraction:** Extract titles, subtitles, form labels, result messages, and notes for all 20 calculators. Update `Tool` data class and `allTools` list.
* **STEP 6E — Dynamic Formatting & Pluralization:** Convert string interpolations to positional formatters (`%1$s`) and `<plurals>`.
* **STEP 6F — Search Engine, RTL & Responsive Polish:** Refactor search matcher to handle localized titles + keywords, update `Icons.AutoMirrored`, and refine flexible card text layouts.
* **STEP 6G — First Target Language Implementation:** Add first localized locale folder (e.g. `res/values-es/strings.xml`) and verify end-to-end locale switching.

---

## 18. Risk Classification & Protection

| Risk Level | Area | Protection Strategy |
|---|---|---|
| **HIGH** | Search Dependency | Decouple search matching to check both localized title and stable `searchKeywords` / `Screen.name`. |
| **HIGH** | String Interpolation Word Order | Convert all sentence templates to positional XML formatters (`%1$s`, `%2$s`). |
| **HIGH** | Text Overflow on Long Translations | Update `QuickActionCard` and chip containers to support multi-line text wrapping or text scaling. |
| **MEDIUM** | Formula Ambiguity with Localized Decimals | Retain fixed `Locale.US` formatting for step-by-step mathematical expressions in `FormulaPanel`. |
| **LOW** | Navigation / Persistence Disruption | Already protected — routes and DataStore keys use language-neutral enum string constants. |

---

## 19. Final Architecture Specification Summary

1. **String Architecture:** Domain-scoped `strings.xml` resource keys (`tool_*`, `label_*`, `result_*`, `action_*`, `cd_*`).
2. **Model Architecture:** `Tool` and `NavCategory` refactored to use `@StringRes Int` resource IDs.
3. **Search Strategy:** Multilingual search matching against localized title/subtitle + stable search keywords.
4. **Dynamic Strings:** Positional XML placeholders (`%1$s`) and `<plurals>`.
5. **RTL Strategy:** `start`/`end` modifiers + `Icons.AutoMirrored` + fixed LTR circuit Canvas schematics.
6. **Protected Boundary:** `CalculatorViewModel.kt`, `UserPreferences.kt`, `ThemeManager.kt`, and `ElectricalFormulaTest.kt` remain 100% untouched.

---

## 20. Strict Step 6B Compliance Confirmation

**ZERO FILES WERE CREATED, MODIFIED, OR DELETED DURING STEP 6B.**  
This report completes the architectural specification for Step 6B.
