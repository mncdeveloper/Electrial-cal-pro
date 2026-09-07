# 🌍 STEP 6A: GLOBAL LOCALIZATION READINESS AUDIT
**Project:** Electrical Calculator Pro (`com.mncdev.electricalcalculatorpro`)  
**Audit Date:** September 6, 2026  
**Status:** **READ-ONLY AUDIT COMPLETE — ZERO FILES MODIFIED**

---

## 1. Overall Localization Readiness
* **Status:** **NOT READY FOR MULTI-LANGUAGE DEPLOYMENT** *(Architecturally clean for refactoring, but currently 100% dependent on hardcoded English string literals)*.
* **Key Reasons:**
  1. **No `strings.xml` File:** The project currently possesses **0 string resources**. `res/values/strings.xml` does not exist in the project directory.
  2. **100% Inline Hardcoded Text:** Over **450 user-visible string literals** are embedded directly inside `@Composable` functions, ViewModel default labels, model classes (`Tool`, `NavCategory`, `ConverterCategory`), and string templates across 9 Kotlin files.
  3. **Search Engine Dependency:** Search logic in `Dashboard` filters tools by directly comparing user input against hardcoded English properties (`tool.title` and `tool.subtitle`).
  4. **Dynamic String Concatenation:** String interpolation relies heavily on English word order (`"Min. required: $value mm²"`, `"Recommended: $recommended mm² $mat"`) rather than positional string formatting templates (`%1$s`).
  5. **Positive Structural Baseline:** Navigation routes rely on language-neutral `Screen` enum values (`Screen.OHMS.name`), and DataStore persistence stores non-localized keys (`"light"`, `"dark"`, `"OHMS"`), ensuring that extracting strings into resources will **not** break app state, saved favorites, or navigation.

---

## 2. Existing Localization Infrastructure
* **`res/values/strings.xml`:** **Does NOT exist**.
* **Localized Folders (`res/values-*/`):** None exist (no `values-es`, `values-de`, `values-ar`, etc.).
* **Compose `stringResource()`:** Used **0 times** across the entire codebase.
* **Resource Configurations:** Only `res/values/colors.xml` and `res/values/styles.xml` exist.

---

## 3. String Resource Inventory
* **Existing String Resource Count:** **0 strings**.
* **Duplication & Inconsistencies Identified:**
  - Common button labels (`"Calculate"`, `"Clear"`, `"Show Formula"`, `"Hide Formula"`, `"Steps"`, `"Hide steps"`, `"Close"`, `"Copy"`, `"Share"`, `"Save"`) are re-declared as hardcoded literals in almost every calculator screen.
  - Common technical labels (`"Single-phase"`, `"Three-phase"`, `"Copper"`, `"Aluminum"`, `"Conductor size"`, `"Voltage"`, `"Current"`, `"Distance"`) are repeated inline across 15+ screens.
  - Minor label inconsistencies: some screens use `"Min."`, others `"Minimum"`; some use `"Std. bank:"`, others `"Standard Bank"`.

---

## 4. Complete User-Visible String Audit

### A. Navigation, Dashboard & Home
| File | Context / Function | Current Hardcoded Text | Localizable? | Recommended Mechanism |
|---|---|---|---|---|
| `Screens.kt` | `Dashboard` | `"Quick Calculate"` | Yes | `R.string.title_quick_calculate` |
| `Screens.kt` | `Dashboard` | `"Pinned"` | Yes | `R.string.title_pinned` |
| `Screens.kt` | `Dashboard` | `"Safety & Best Practices"` | Yes | `R.string.title_safety_best_practices` |
| `Screens.kt` | `Dashboard` | `"No results found"` | Yes | `R.string.msg_no_results_found` |
| `Screens.kt` | `safetyTips` list | 5 distinct safety tips (e.g., `"Always verify circuits are de-energized..."`) | Yes | `R.string.safety_tip_1` .. `5` |
| `MainActivity.kt` | Exit Dialog | `"Exit Electrical Calculator Pro?"`, `"Are you sure you want to exit?"`, `"Exit"`, `"Cancel"` | Yes | `R.string.dialog_exit_title`, etc. |

### B. Category Launcher & Tool Registry
| File | Context / Function | Current Hardcoded Text | Localizable? | Recommended Mechanism |
|---|---|---|---|---|
| `Components.kt` | `defaultNavCategories` | `"Essentials"`, `"Distribution"`, `"Loads & Specialty"`, `"Electronics & Tools"`, `"NEC Reference"` | Yes | Refactor `NavCategory` to use `@StringRes labelRes: Int` |
| `Screens.kt` | `allTools` | 20 Tool titles & subtitles (e.g., `"Ohm's Law"`, `"Voltage Drop"`, `"Motor Full-Load Current"`) | Yes | Refactor `Tool` to use `@StringRes titleRes: Int`, `@StringRes subtitleRes: Int` |

### C. Calculator Inputs & Action Controls
| File | Context / Function | Current Hardcoded Text | Localizable? | Recommended Mechanism |
|---|---|---|---|---|
| `Screens.kt` & Standalone Screens | Form Inputs | `"Voltage (V)"`, `"Current (I)"`, `"Resistance (R)"`, `"Distance (m)"`, `"Area (mm²)"`, `"kVA Rating"`, etc. | Yes | `R.string.label_voltage`, `R.string.label_current`, etc. |
| `Screens.kt` & Standalone Screens | Action Buttons | `"Calculate"`, `"Clear"`, `"Show Formula"`, `"Hide Formula"`, `"Steps"`, `"Close"` | Yes | Reusable `R.string.btn_calculate`, `R.string.btn_clear`, etc. |
| `Screens.kt` | Chip Selectors | `"Single-phase"`, `"Three-phase"`, `"Copper"`, `"Aluminum"`, `"THHN"`, `"XHHW"` | Yes | `R.string.chip_single_phase`, `R.string.chip_copper`, etc. |

### D. Results, Badges & Technical Breakdowns
| File | Context / Function | Current Hardcoded Text | Localizable? | Recommended Mechanism |
|---|---|---|---|---|
| `Components.kt` | `StatusBadge` | `"PASS"`, `"WARNING"`, `"ERROR"` | Yes | `R.string.status_pass`, `R.string.status_warning`, `R.string.status_error` |
| `Screens.kt` | Voltage Drop Result | `"✓ NEC 210.19(A) inf. note: Vd ..."` | Yes | `R.string.vd_nec_pass_format` with positional args |
| `Screens.kt` | Wire Size Result | `"Min. required: %s mm²"`, `"Recommended: %s mm² %s"` | Yes | `R.string.wire_size_result_format` |
| `Screens.kt` | `FormulaPanel` | Section headers (`"Formula"`, `"Variables"`, `"Step-by-step"`, `"Engineering Notes"`) | Yes | Reusable `R.string.header_formula`, `R.string.header_variables`, etc. |
| `Screens.kt` | `NotesSection` | Technical explanations for all 20 tools | Yes | `R.string.notes_ohms_law`, `R.string.notes_voltage_drop`, etc. |

### E. Settings & About App
| File | Context / Function | Current Hardcoded Text | Localizable? | Recommended Mechanism |
|---|---|---|---|---|
| `Screens.kt` | `SettingsScreen` | `"Theme"`, `"Light Mode"`, `"Dark Mode"`, `"System Default"`, `"Rate App"`, `"Share App"`, `"More Apps"`, `"About Electrical Calculator Pro"` | Yes | `R.string.settings_theme`, `R.string.theme_light`, etc. |
| `Screens.kt` | `AboutDialog` | `"Developed by MNC Developer"`, `"Version 1.2.1"`, `"© 2026 MNC Developer. All rights reserved."` | Yes | `R.string.about_developer`, `R.string.about_version_format` |

---

## 5. Dynamic String Audit
* **Current Issue:** Many result summaries and formula breakdowns construct text via raw string interpolation and concatenation in Kotlin:
  - `"P = V \u0d7 I = ${format(vv)} \u0d7 ${format(ii)} = ${format(p1)} W"`
  - `"Your input: ${format(hw)} W running 1 h/day = ${format(kwhDaily)} kWh/day..."`
  - `"Min. required: ${format(minArea)} mm\u00B2"`
  - `"Recommended: ${format(recommended)} mm\u00B2 $mat \u00b7 Est. drop: ${format(actualDrop)} V"`
* **Localization Risk:** Hardcoded grammar and word order will cause broken sentences in non-English languages (e.g., German, Japanese, Arabic) where adjectives, units, or verb positions differ.
* **Required Fix:** Move sentence structures into XML format strings with positional placeholders:
  ```xml
  <string name="wire_size_recommended">Recommended: %1$s mm² %2$s · Est. drop: %3$s V</string>
  ```

---

## 6. Pluralization Findings
* **Current Usage:**
  - Search results: `"No results found"` (fixed count = 0 string).
  - Resistor color bands: `"${count} Band"` (e.g., `4 Band`, `5 Band`, `6 Band`).
  - Cable counts, solar panel counts, LED counts: `"$count cables"`, `"$panels panels"`, `"×$seriesCount LEDs"`.
* **Finding:** No Android `<plurals>` resources are currently defined. Count strings are concatenated manually in Kotlin.
* **Required Fix:** Introduce `<plurals>` resources for item/unit counts during Phase 1 migration.

---

## 7. Number / Unit / Locale Findings
* **Number Formatting Function:** Located in `Components.kt`:
  ```kotlin
  fun format(value: Double): String = if (value.isFinite()) "%.2f".format(value) else "\u2014"
  ```
* **Locale Handling Risk:** `"%.2f".format(value)` relies on the default JVM locale. On devices set to German or French, this generates decimal commas (`"12,34"`).
* **Engineering Considerations:**
  - **Display Numbers:** Should adapt to the user's local conventions (decimal comma vs decimal dot).
  - **Mathematical Formula Expressions:** Mathematical steps displayed in `FormulaPanel` (e.g., `Vd = 10 * 0.0175 * 2 * 20 / 2.5`) must maintain standard mathematical notation (`Locale.US`) to avoid syntax ambiguity in equations.

---

## 8. Date and Time Findings
* The application **does not display or format dates or calendar times**.
* EV Charger time calculations display simple durations (`"${format(hours)} h"` or `"hrs to full"`).
* Copyright string contains a hardcoded year: `"© 2026 MNC Developer"`.

---

## 9. Technical Electrical Terminology Audit

| Category | Items / Symbols | Localization Action | Reasoning |
|---|---|---|---|
| **A. Must Remain Unchanged** | `V`, `A`, `W`, `kW`, `MW`, `Ω`, `kΩ`, `MΩ`, `Hz`, `kHz`, `MHz`, `F`, `µF`, `nF`, `pF`, `kVA`, `kVAR`, `HP`, `BTU/h`, `mm²`, `AWG`, `THHN`, `XHHW` | **DO NOT TRANSLATE** | Global SI unit symbols and standard engineering abbreviations are recognized worldwide in electrical engineering. |
| **A. Must Remain Unchanged** | Formulas & Variables ($V = I \times R$, $P = V \times I$, $V_d = \sqrt{3} \cdot I \cdot R \cdot L / A$, $\rho$, $\eta$, $\phi$, $\%Z$) | **DO NOT TRANSLATE** | Standard international mathematical formulas and Greek letter variable notation. |
| **A. Must Remain Unchanged** | Code references: `NEC`, `NEC 2023`, `NEC 210.19(A)`, `NEC 310.16`, `NEC 250.66`, `NEC 250.122`, `NEC 430.22`, `NEC 625.42`, `NEC 690.7`, `NEC 110.24`, `NEC 220.82` | **KEEP STANDARD PREFIX** | The National Electrical Code (NEC) is an official US code standard; section numbers and code citations must remain precise. |
| **B. Should Be Localized** | Tool titles (`Voltage Drop`, `Power Calculator`, `Motor Full-Load Current`, `Conduit Fill`), UI Form Labels, Explanations, Notes, Safety Tips | **FULLY TRANSLATE** | General user UI text, instructions, and descriptions must be translated for native user comprehension. |
| **C. Regional Conventions** | Wire trade size units (AWG vs metric $mm^2$), Conduit trade sizes ($1/2"$, $3/4"$ vs $16\text{ mm}$, $20\text{ mm}$) | **LOCALIZE LABELS / KEEP VALUES** | Keep exact values in calculation, but present appropriate dual units where necessary. |

---

## 10. RTL (Right-To-Left) Readiness
* **Layout Padding & Modifiers:** `grep` analysis confirms **0 hardcoded `left` or `right` padding parameters**. Jetpack Compose handles `start` and `end` padding automatically for RTL languages (such as Arabic or Hebrew).
* **RTL Risks Identified:**
  1. **Directional Arrow Icons:** Action row arrows (`Icons.Default.ArrowForward`, `ChevronRight`) in `QuickActionCard` and `SettingsActionRow` do not auto-mirror. They should use `Icons.AutoMirrored.Filled.ArrowForward`.
  2. **Custom Canvas Visualizations:**
     - `LedCircuitDiagram` (`LedResistorScreen.kt`): Current flow arrow (`→`) and $+ / -$ power supply coordinates assume LTR drawing ($x_1 \to x_2$).
     - `ResistorIllustration` (`ResistorColorScreen.kt`): Color band band wire leads draw left-to-right.
     - `VoltageDropChart` & `GaugeArc` (`Components.kt`): Distance curves ($10\text{m} \to 100\text{m}$) and 270° sweep arcs execute fixed trigonometric Canvas coordinates.

---

## 11. Long Translation / UI Expansion Risks
* **Fixed Width Containers:**
  - `QuickActionCard` in `Components.kt`: `width(screenInfo.quickActionCardWidth)` (140dp on compact, 180dp on expanded) with `maxLines = 1`. German or Spanish titles (e.g., *"Spannungsabfallrechner"*) will truncate.
  - `SegmentSelector` & `FilterChip`: Compact horizontal chip padding. Long multi-word translations may wrap tightly.
  - `AdaptiveFloatingCategoryDock`: Drawer/dock width constraints (`300.dp` / `360.dp`).

---

## 12. Font / Typography Readiness
* Default Android system typography (`Typography()`) and `styles.xml` (`sans` font family) are used.
* Modern Android system fonts (Roboto/Noto) provide full native support for Latin, Cyrillic, Greek, Arabic, Hebrew, Indic, and CJK character sets without requiring custom TTF/OTF font assets.

---

## 13. Search & Favorites Risks

### Search Mechanism Risk
* **Current Filter Logic in `Dashboard` (`Screens.kt`):**
  ```kotlin
  allTools.filter { 
      it.title.contains(searchQuery, ignoreCase = true) || 
      it.subtitle.contains(searchQuery, ignoreCase = true) 
  }
  ```
* **Critical Finding:** Search directly checks user input against hardcoded English string properties (`tool.title`). If `tool.title` is replaced by a localized resource string, searching in English while the app is set to Spanish will fail.
* **Solution:** Refactor `Tool` to hold both a localized `@StringRes` title AND language-neutral search keywords/aliases or matching route keys.

### Favorites / Pinned Tools (SAFE)
* **Storage Logic (`UserPreferences.kt`):**
  - Stores string representations of `Screen` enum constants: `Screen.OHMS.name` (`"OHMS"`), `Screen.VOLTAGE_DROP.name` (`"VOLTAGE_DROP"`).
* **Finding:** **100% SAFE**. Favorite persistence is completely decoupled from UI display strings. Localizing screen titles will not lose or corrupt user pinned tools.

---

## 14. Navigation & Persistence Risks
* **Navigation Destinations (`VoltCalcNavHost` in `MainActivity.kt`):**
  - Navigation uses stable `Screen` enum string routes (`Screen.DASHBOARD.name`, `Screen.OHMS.name`).
* **DataStore Preferences (`ThemeManager.kt` & `UserPreferences.kt`):**
  - Theme mode stores `"light"`, `"dark"`, `"system"`.
  - Pinned tools store `["OHMS", "VOLTAGE_DROP"]`.
* **Finding:** **100% SAFE**. No user-visible localized strings are stored in DataStore.

---

## 15. Accessibility Localization
* **Current Status:** 11 instances of `contentDescription` exist across `Components.kt`, `MainActivity.kt`, and `Screens.kt`.
* **Hardcoded English Accessibility Strings:** `"Dark Mode"`, `"Version"`, `"Search"`, `"Clear search"`, `"Close"`, `"Copy"`, `"Share"`, `"Save"`.
* **Required Fix:** Move all `contentDescription` text to string resources (e.g., `R.string.cd_dark_mode`, `R.string.cd_search`).

---

## 16. Data Model Localization Risks
* **`Tool` Data Class (`Screens.kt`):**
  - Currently: `data class Tool(val title: String, val subtitle: String, val icon: ImageVector, val screen: Screen)`
  - Recommended: Refactor to `data class Tool(@StringRes val titleRes: Int, @StringRes val subtitleRes: Int, val icon: ImageVector, val screen: Screen)`
* **`NavCategory` & `NavTool` Classes (`Components.kt`):**
  - Currently hold raw string labels.
  - Recommended: Refactor to hold `@StringRes Int` resource IDs.
* **`ConverterCategory` Class (`Screens.kt`):**
  - Currently holds raw string category names and units.
  - Recommended: Refactor to hold `@StringRes Int` resource IDs.

---

## 17. Localization Risk Classification

### HIGH RISK
1. **100% Inline Hardcoded UI Strings:** Over 450 hardcoded strings across 9 Kotlin files.
2. **Search Logic Bound to English Titles:** `allTools.filter` matches directly against English string literals.
3. **Hardcoded String Concatenation in Results:** Sentences constructed via Kotlin string interpolation.
4. **Unmirrored Directional Icons in RTL:** Fixed forward arrows in quick action cards and settings.
5. **Fixed-Width UI Containers:** `QuickActionCard` fixed widths that could truncate long translated titles.

### MEDIUM RISK
1. **Default Locale in `String.format()`:** `%.2f.format()` produces decimal commas in European locales.
2. **Technical Terminology Decision Needs:** Ensuring SI units and NEC code references remain uncorrupted during translation.
3. **Hardcoded Accessibility Strings:** `contentDescription` literals.

### LOW RISK
1. **Font / Typography:** Default Android system fonts natively support all global scripts.
2. **Navigation & Persistence:** Already 100% language-neutral (uses enum names).

---

## 18. Recommended Localization Architecture
1. **Centralized Resource Management:** Create `app/src/main/res/values/strings.xml` containing all extracted strings.
2. **Model Refactoring:** Update `Tool`, `NavCategory`, `NavTool`, and `ConverterCategory` data models to use `@StringRes Int` IDs instead of raw `String`s.
3. **Compose Resolution:** Use `stringResource(R.string.id)` inside Composable UI functions.
4. **Positional Formatter Arguments:** Convert sentence templates to positional XML placeholders (`%1$s`, `%2$s`).
5. **Decoupled Search Engine:** Update `allTools` search filtering to match against localized string resources AND language-neutral search keywords.
6. **RTL Directional Icons:** Replace directional icons with `Icons.AutoMirrored` equivalents.

---

## 19. Recommended Implementation Phases (For Future Work)
* **Phase 1: String Extraction & Resource Centralization:** Create `res/values/strings.xml`, extract all ~450 strings, and update data models.
* **Phase 2: Formatter & Pluralization Standardisation:** Implement positional string formatters and `<plurals>` resources.
* **Phase 3: Search Engine & RTL Optimization:** Refactor search filter logic and implement `Icons.AutoMirrored`.
* **Phase 4: Target Language XML Additions:** Add localized `res/values-*/strings.xml` translation files (e.g., `values-es`, `values-de`, `values-fr`, `values-ar`, etc.).

---

## 20. Files Scope Summary

### Files That Would Need Modification (In Future Implementation Phase)
1. `app/src/main/res/values/strings.xml` *(NEW File)*
2. `app/src/main/java/com/mncdev/electricalcalculatorpro/Screens.kt`
3. `app/src/main/java/com/mncdev/electricalcalculatorpro/Components.kt`
4. `app/src/main/java/com/mncdev/electricalcalculatorpro/MainActivity.kt`
5. `app/src/main/java/com/mncdev/electricalcalculatorpro/CapacitorScreen.kt`
6. `app/src/main/java/com/mncdev/electricalcalculatorpro/FuseScreen.kt`
7. `app/src/main/java/com/mncdev/electricalcalculatorpro/LedResistorScreen.kt`
8. `app/src/main/java/com/mncdev/electricalcalculatorpro/ResistorColorScreen.kt`
9. `app/src/main/java/com/mncdev/electricalcalculatorpro/UnitConversion.kt`

### Files That MUST Remain Untouched
1. `CalculatorViewModel.kt` *(All calculation logic, state properties, math formulas)*
2. `UserPreferences.kt` *(DataStore keys and pinned tool arrays)*
3. `ThemeManager.kt` *(DataStore theme persistence)*
4. `ElectricalFormulaTest.kt` *(Unit test suite)*

---

## 21. Estimated Localization Scope
* **Total String Resources to Extract:** **~400–450 distinct string resources**.
* **Kotlin Files to Refactor for `stringResource()`:** **8 files**.
* **Protected Engineering Logic Changed:** **0%** (0 formulas, 0 DataStore keys, 0 navigation routes touched).

---

## 22. FINAL DECISION
**The codebase is ARCHITECTURALLY READY for string extraction** (due to language-neutral navigation routes and DataStore persistence), but is **CURRENTLY NOT READY FOR IMMEDIATE MULTI-LANGUAGE LAUNCH** until Phase 1 (String Extraction into `strings.xml`) is executed.

*No files were created or modified during this audit.*
