# STEP 6B.1 — FINAL LOCALIZATION ARCHITECTURE DECISION
**Project:** Electrical Calculator Pro (`com.mncdev.electricalcalculatorpro`)  
**Phase:** Step 6B.1 — Architecture & Design Blueprint Correction  
**Status:** **READ-ONLY ARCHITECTURE SPECIFICATION COMPLETE — ZERO FILES MODIFIED**

---

## 1. UnitConversion.kt Protection Policy
* **Domain Layer Protection:** `UnitConversion.kt` is a protected domain/engineering file containing physical constants, formula helpers (`UnitConverter`), unit conversion enums (`VoltageUnit`, `CurrentUnit`, `ResistanceUnit`, `CapacitanceUnit`, `FrequencyUnit`), resistor calculation data, and E12 resistor tables.
* **Strict Rule:** **`UnitConversion.kt` SHALL NOT BE MODIFIED for localization.** No `@StringRes` annotations or Android UI resource imports shall be added to this file.
* **Presentation Layer Mapping:** `ConverterCategory` in `Screens.kt` will be updated to use `@StringRes val nameRes: Int` for user-visible display names (e.g., `R.string.category_power`, `R.string.category_temperature`). Unit symbols (`"W"`, `"kW"`, `"HP"`, `"°C"`, `"°F"`, `"mm²"`, `"AWG"`, `"J"`, `"BTU/h"`) remain standard, non-localized engineering symbols across all languages.

---

## 2. Multilingual Search Architecture

### A. Recommended Tool/Search Model
```kotlin
data class Tool(
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val icon: ImageVector,
    val screen: Screen, // Stable Screen enum identifier
    val searchKeywords: List<String> = emptyList() // Hardcoded language-neutral technical acronyms & symbols
)
```

### B. Dual-Search Matching Strategy
To guarantee search works seamlessly in English, in any localized language, and via engineering acronyms:
1. **Localized Display Match:** Search query matches against `context.getString(tool.titleRes)` and `context.getString(tool.subtitleRes)`.
2. **Language-Neutral Keyword Match:** Search query matches against `tool.searchKeywords` (e.g., `listOf("ohms", "v=ir", "voltage", "current", "resistor")`) and `tool.screen.name`.
3. **Architecture Benefit:** Hardcoded keywords ensure standard engineering acronyms (`"V=IR"`, `"NEC"`, `"FLC"`, `"EV"`, `"AWG"`) work universally regardless of device locale, while runtime string resolution enables search in the user's native language without duplicating the catalog or maintaining translated metadata files.

---

## 3. Light/Dark Mode Product Specification
* **First Install Rule:** On a fresh installation, the application **ALWAYS STARTS IN LIGHT MODE** (`ThemeMode.LIGHT`), regardless of whether the user's Android device system theme is set to Dark Mode.
* **Code Verification (`ThemeManager.kt`):**
  ```kotlin
  val themeFlow: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
      when (prefs[themeKey]) {
          "dark" -> ThemeMode.DARK
          "system" -> ThemeMode.SYSTEM
          else -> ThemeMode.LIGHT
      }
  }
  ```
  `ThemeManager.kt` already defaults to `ThemeMode.LIGHT` when `prefs[themeKey]` is null on first install.
* **Settings UI Behavior:** The Settings screen will present explicit **Light Mode** and **Dark Mode** choices. Selecting Dark Mode updates DataStore key `"theme_mode"` to `"dark"`. Disabling Dark Mode sets it back to `"light"`. On subsequent app launches, the user's explicit preference is restored. `ThemeMode.SYSTEM` remains internal and is omitted from user-facing Settings choices.

---

## 4. Authoritative Project Inventory

| Metric Item | Authoritative Count | Explanation / Source Code Verification |
|---|---|---|
| **A. `Screen` Enum Values** | **22** | `Screens.kt` (`DASHBOARD`, `OHMS`, `VOLTAGE_DROP`, `POWER`, `WIRE_SIZE`, `MOTOR`, `UNIT_CONVERTER`, `EV_CHARGER`, `SOLAR_PV`, `CABLE_TRAY`, `PFC`, `CONDUIT_FILL`, `TRANSFORMER`, `GROUNDING`, `SHORT_CIRCUIT`, `SERVICE_LOAD`, `NEC_REFERENCE`, `LED_RESISTOR`, `RESISTOR_COLOR`, `CAPACITOR`, `FUSE`, `SETTINGS`) |
| **B. NavHost Destinations** | **22** | `MainActivity.kt` (`VoltCalcNavHost` defines exactly 22 `composable()` routes matching `Screen` enum values 1-to-1) |
| **C. Calculator/Tool Screens** | **20** | All `Screen` destinations excluding `DASHBOARD` and `SETTINGS` |
| **D. Navigation Categories** | **5** | `defaultNavCategories` (`"HOME"`, `"ESSENTIALS"`, `"DISTRIBUTION"`, `"LOADS"`, `"TOOLS"`) |
| **E. Launcher Tools (`allTools`)** | **20** | 20 calculators registered in `allTools` in `Screens.kt` |
| **F. Settings Menu Entries** | **5** | `Theme`, `Rate App`, `Share App`, `More Apps`, `About` |
| **G. User-Visible English Strings** | **~400–450** | Total distinct string literals across screens, forms, results, notes, settings, and dialogs |
| **H. Source Files with UI Text** | **9** | `Screens.kt`, `Components.kt`, `MainActivity.kt`, `CapacitorScreen.kt`, `FuseScreen.kt`, `LedResistorScreen.kt`, `ResistorColorScreen.kt`, `UnitConversion.kt`, `UserPreferences.kt` / `ThemeManager.kt` |
| **I. Dynamic Format Strings** | **~85** | Result templates and formula summaries requiring positional `%1$s` placeholders |
| **J. Plural-Dependent Targets** | **~8** | Count strings (e.g. bands, cables, panels, LEDs, hours, results) |

---

## 5. Tool & Category Model Strategy

### Unified Single Source of Truth
* **Refactoring:** Delete redundant `NavTool` from `Components.kt`. `allTools` in `Screens.kt` will serve as the single source of truth for tool registry across `Dashboard` and `CategoryLauncherPanel`.
* **Category Mapping:** `getToolsForCategory(category)` will map directly:
  ```kotlin
  fun getToolsForCategory(category: NavCategory): List<Tool> {
      return category.screens.mapNotNull { screen -> allTools.firstOrNull { it.screen == screen } }
  }
  ```
* **Category Identity:** `NavCategory.id` (`"HOME"`, `"ESSENTIALS"`, `"DISTRIBUTION"`, `"LOADS"`, `"TOOLS"`) remains the stable, language-neutral key for navigation and dock highlighting.

---

## 6. String Resource Naming Scheme

| Namespace Prefix | Category / Purpose | Representative Example |
|---|---|---|
| `nav_*` | Category names | `nav_home` = "Home", `nav_essentials` = "Essentials" |
| `category_*` | Conversion categories | `category_power` = "Power", `category_temperature` = "Temperature" |
| `tool_*` | Tool titles & subtitles | `tool_ohms_title` = "Ohm’s Law", `tool_ohms_subtitle` = "Solve V, I, R or P" |
| `action_*` | Buttons & user actions | `action_calculate` = "Calculate", `action_clear` = "Clear", `action_copy` = "Copy" |
| `label_*` | Input field labels | `label_voltage` = "Voltage (V)", `label_current` = "Current (I)" |
| `chip_*` | Selection options | `chip_single_phase` = "Single-phase", `chip_copper` = "Copper" |
| `status_*` | Status levels | `status_pass` = "PASS", `status_warning` = "WARNING", `status_error` = "ERROR" |
| `result_*` | Result summaries | `result_wire_recommended` = "Recommended: %1$s mm² %2$s · Est. drop: %3$s V" |
| `header_*` | Section titles | `header_quick_calculate` = "Quick Calculate", `header_formula` = "Formula" |
| `settings_*` | Settings options | `settings_dark_mode` = "Dark Mode", `settings_dark_mode_desc` = "Toggle app dark theme" |
| `dialog_*` | Dialog text | `dialog_exit_title` = "Exit Electrical Calculator Pro?", `dialog_exit` = "Exit" |
| `cd_*` | Accessibility labels | `cd_search` = "Search", `cd_close` = "Close", `cd_dark_mode` = "Dark Mode" |
| `safety_*` | Safety tips | `safety_tip_1` = "Always verify the circuit is de-energized before working." |
| `msg_*` | Empty states & alerts | `msg_no_results` = "No results found" |

---

## 7. Dynamic String Final Strategy
All dynamic string interpolations will use XML format templates with positional placeholders (`%1$s`, `%2$s`):
```xml
<string name="result_wire_recommended">Recommended: %1$s mm² %2$s · Est. drop: %3$s V</string>
<string name="result_motor_flc">FLC: %1$s A\n%2$s kW / %3$s HP</string>
```
* **Placeholders:** Passed at runtime via `stringResource(R.string.result_wire_recommended, format(recommended), matLabel, format(actualDrop))`.
* **Translator Safety:** Translators in different languages can reorder `%1$s`, `%2$s`, and `%3$s` without touching Kotlin source code.

---

## 8. Plural Strategy
Use Android `<plurals>` resources for count-dependent UI strings:
```xml
<plurals name="resistor_band_count">
    <item quantity="one">%d Band</item>
    <item quantity="other">%d Bands</item>
</plurals>
<plurals name="cable_count_label">
    <item quantity="one">%d cable</item>
    <item quantity="other">%d cables</item>
</plurals>
```
* **Compose Usage:** `pluralStringResource(R.plurals.resistor_band_count, count, count)`.

---

## 9. Number & Engineering Format Strategy
* **Calculation Precision:** 100% Protected (No changes to floating-point precision or math formulas).
* **User-Facing Localized Numbers:** Display numbers in result cards and inputs will use `format(value)` or `NumberFormat.getInstance(Locale.getDefault())` to support local decimal conventions (dot vs comma).
* **Mathematical Formula Expressions:** Step-by-step equations in `FormulaPanel` (e.g. `Vd = 2 × 10 × 0.0175 × 20 ÷ 2.5 = 2.80 V`) will retain fixed `Locale.US` number formatting to avoid mathematical operator ambiguity across locales.

---

## 10. Technical Terminology Policy

| Classification | Term Examples | Handling Policy |
|---|---|---|
| **A. Must Remain Unchanged** | `V`, `A`, `W`, `kW`, `MW`, `Ω`, `kΩ`, `MΩ`, `Hz`, `kHz`, `MHz`, `F`, `µF`, `nF`, `pF`, `kVA`, `kVAR`, `HP`, `BTU/h`, `mm²`, `AWG`, `THHN`, `XHHW`, `NEC`, `NEC 2023`, section numbers, math formulas ($V = I \times R$, $\rho$, $\eta$, $\phi$, $\%Z$) | **DO NOT TRANSLATE**. Global SI unit symbols and NEC code section citations remain standardized worldwide. |
| **B. Should Be Localized** | UI Labels (`"Voltage"`, `"Current"`, `"Resistance"`, `"Single-phase"`, `"Three-phase"`, `"Copper"`, `"Aluminum"`), explanatory notes, safety tips, menu options | **FULLY TRANSLATE** into target language XML files. |
| **C. Preserved Acronyms** | `PFC`, `EV`, `FLC` | **PRESERVE ACRONYM + TRANSLATE SUBTITLE** (e.g. Title: `PFC`, Subtitle: `Power Factor Correction`). |

---

## 11. RTL (Right-To-Left) Strategy
1. **Layout Modifiers:** Code inspection confirms **0 hardcoded `left`/`right` padding parameters**. Compose `start`/`end` modifiers automatically adjust UI layout bounds in RTL locales (Arabic, Hebrew).
2. **Auto-Mirrored Icons:** Replace directional navigation icons with `Icons.AutoMirrored.Filled.ArrowForward` and `Icons.AutoMirrored.Outlined.ListAlt`.
3. **Custom Canvas Visualizations Policy:**
   - `LedCircuitDiagram` (`LedResistorScreen.kt`): Keep schematic drawing visual orientation fixed LTR (standard electrical schematic convention worldwide where current flows $+ \to -$).
   - `ResistorIllustration` (`ResistorColorScreen.kt`): Keep color band drawing visually fixed LTR (color band order 1-2-3-multiplier-tolerance is standardized internationally).
   - `GaugeArc` & `VoltageDropChart` (`Components.kt`): Keep mathematical arc sweep and distance chart axes standard.

---

## 12. Long Translation & Responsive UI Strategy
* **`QuickActionCard`:** Update card text bounds to flexible wrapping (`minLines = 1`, `maxLines = 2`) or dynamic text scaling to prevent truncation on long German/Spanish titles.
* **`SegmentSelector` & `FilterChip`:** Use scrollable containers or dynamic chip padding for multi-word choice options.
* **`AdaptiveFloatingCategoryDock`:** Retain flexible drawer/dock layout bounds across Phone, Foldable, Tablet, and Desktop.

---

## 13. Accessibility Strategy
* Move all 11+ `contentDescription` attributes to `strings.xml` under the `cd_*` namespace (`R.string.cd_search`, `R.string.cd_clear_search`, `R.string.cd_close`, `R.string.cd_dark_mode`, etc.).

---

## 14. Protected Architecture Boundary
The following files and components are strictly protected and shall remain untouched:
1. `CalculatorViewModel.kt` *(All calculation formulas, state values, inputs, outputs)*
2. `UnitConversion.kt` *(Physics constants, unit conversion factors, E12 resistor tables)*
3. `UserPreferences.kt` *(DataStore keys and pinned tool route arrays)*
4. `ThemeManager.kt` *(DataStore theme persistence)*
5. `ElectricalFormulaTest.kt` *(Unit test suite)*
6. `Screen` enum values & navigation route names
7. NEC calculation logic & engineering equations

---

## 15. Required vs. Recommended vs. Optional Changes

| Modification Item | Classification | Justification |
|---|---|---|
| Extracting user-visible strings to `strings.xml` | **REQUIRED** | Core objective of localization. |
| Updating `Tool` & `NavCategory` to use `@StringRes` | **REQUIRED** | Necessary to display localized titles and categories. |
| Unifying `NavTool` into `Tool` | **REQUIRED** | Eliminates duplicate catalog maintenance. |
| Decoupling search using `searchKeywords` + localized title matching | **REQUIRED** | Prevents broken search queries in localized modes. |
| Positional placeholders (`%1$s`) in result templates | **REQUIRED** | Ensures correct grammar across different languages. |
| Adding `Icons.AutoMirrored` for directional icons | **RECOMMENDED** | Fixes RTL icon directionality. |
| Flexible text wrapping in `QuickActionCard` | **RECOMMENDED** | Prevents text truncation on long translations. |
| Modifying `UnitConversion.kt` | **PROHIBITED** | Pure domain layer; must remain untouched. |
| General architectural refactoring | **PROHIBITED** | Outside localization scope. |

---

## 16. Recommended Implementation Phases

* **STEP 6C — Core & Shared String Foundation:** Create `res/values/strings.xml`. Extract common buttons, category names, settings, navigation labels, accessibility descriptions, and update shared models (`NavCategory`, `ConverterCategory`).
* **STEP 6D — Calculator String Extraction:** Extract titles, subtitles, form labels, result messages, and notes for all 20 calculators. Update `Tool` data class and `allTools` list.
* **STEP 6E — Dynamic Formatting & Pluralization:** Convert string interpolations to positional formatters (`%1$s`) and `<plurals>`.
* **STEP 6F — Search Engine, RTL & Responsive Polish:** Refactor search matcher to handle localized titles + keywords, update `Icons.AutoMirrored`, and refine flexible card text layouts.
* **STEP 6G — First Target Language Implementation:** Add first localized locale folder (e.g. `res/values-es/strings.xml`) and verify end-to-end locale switching.

---

## 17. STEP 6B.1 — FINAL LOCALIZATION ARCHITECTURE DECISION
1. **`UnitConversion.kt`:** 100% Protected; presentation mapping handled in UI layer.
2. **Tool/Category Model:** Single source of truth in `allTools` with `@StringRes` titles and stable `Screen` enum routes.
3. **Search Architecture:** Multilingual search matching against localized titles + stable `searchKeywords`.
4. **Theme Architecture:** First install defaults to **Light Mode**; Settings present explicit Light and Dark choices; DataStore stores `"light"` / `"dark"`.
5. **Number/Locale Strategy:** Localized display numbers; fixed `Locale.US` formatting for step-by-step mathematical equations in `FormulaPanel`.
6. **Plural Strategy:** Android `<plurals>` resources for count-dependent UI text.
7. **Technical Terminology Policy:** Standard SI unit symbols, math variables, and NEC section citations remain unlocalized worldwide.
8. **RTL Strategy:** Compose `start`/`end` modifiers + `Icons.AutoMirrored` + fixed LTR circuit Canvas schematics.
9. **Responsive Strategy:** Flexible wrapping and auto text scaling for long translations.
10. **Accessibility Strategy:** Centralized `cd_*` string resources.
11. **Project Inventory:** 22 `Screen` enum values, 22 `NavHost` routes, 20 calculators, 5 navigation categories, 5 settings entries, ~400–450 distinct string resources across 9 files.
12. **Protected Boundaries:** `CalculatorViewModel.kt`, `UnitConversion.kt`, `UserPreferences.kt`, `ThemeManager.kt`, `ElectricalFormulaTest.kt`, formulas, DataStore keys.
13. **Scope Control:** Required changes prioritized; general refactoring strictly prohibited.
14. **Implementation Sequence:** Step 6C $\to$ Step 6D $\to$ Step 6E $\to$ Step 6F $\to$ Step 6G.

---

**STRICT COMPLIANCE CONFIRMATION:**  
*Zero files were created, modified, or deleted in the codebase during Step 6B.1. The architecture specification is finalized and ready for Step 6C.*
