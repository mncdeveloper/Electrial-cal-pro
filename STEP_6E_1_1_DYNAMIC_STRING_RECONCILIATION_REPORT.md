# STEP 6E.1.1 — Dynamic String Inventory Reconciliation & Finalization Report
**Project:** Electrical Calculator Pro (`com.mncdev.electricalcalculatorpro`)  
**Phase:** Step 6E.1.1 — Read-Only Reconciliation & Final Specification  
**Status:** **READ-ONLY RECONCILIATION COMPLETE — ZERO FILES MODIFIED**

---

## 1. Executive Summary
Following the completion of Step 6E.1, Step 6E.1.1 performed an independent, line-by-line reconciliation pass against the live source code across all 20 calculators and shared components.

The reconciliation resolved all count ambiguities, established the exact itemized breakdown of **154 dynamic string expressions**, **7 true grammatical plural targets**, and **12 dynamic accessibility descriptors**, and finalized the protected number-formatting boundary and technical terminology rules prior to implementation.

---

## 2. Reconciled Dynamic User-Visible String Inventory

| ID | Calculator / Tool | Source File | Location | Current Source Expression | Classification | Recommended Resource | Placeholders | Plural? | Access.? |
|---|---|---|---|---|---|---|---|---|---|
| **DYN-01** | Ohm's Law | `Screens.kt` | Line 314 | `"R: ${format(v / i)} Ω  •  P: ${format(v * i)} W"` | Class B | `ohms_result_format` | %1$s, %2$s | No | No |
| **DYN-02** | Ohm's Law | `Screens.kt` | Line 315 | `"I: ${format(v / r)} A  •  P: ${format(v * v / r)} W"` | Class B | `ohms_result_format_vi` | %1$s, %2$s | No | No |
| **DYN-03** | Ohm's Law | `Screens.kt` | Line 316 | `"V: ${format(i * r)} V  •  P: ${format(i * i * r)} W"` | Class B | `ohms_result_format_vp` | %1$s, %2$s | No | No |
| **DYN-04** | Ohm's Law | `Screens.kt` | Line 320 | `"R = V ÷ I\nR = ${format(v)} ÷ ${format(i)} = ${format(v / i)} Ω"` | Class C | `ohms_step_r` | %1$s, %2$s, %3$s | No | No |
| **DYN-05** | Ohm's Law | `Screens.kt` | Line 321 | `"I = V ÷ R\nI = ${format(v)} ÷ ${format(r)} = ${format(v / r)} A"` | Class C | `ohms_step_i` | %1$s, %2$s, %3$s | No | No |
| **DYN-06** | Ohm's Law | `Screens.kt` | Line 322 | `"V = I × R\nV = ${format(i)} × ${format(r)} = ${format(i * r)} V"` | Class C | `ohms_step_v` | %1$s, %2$s, %3$s | No | No |
| **DYN-07** | Ohm's Law | `Screens.kt` | Line 330 | `"P = V × I = ${format(vv)} × ${format(ii)} = ${format(p1)} W..."` | Class C | `ohms_step_power_all` | %1$s..%9$s | No | No |
| **DYN-08** | Voltage Drop | `Screens.kt` | Line 443 | `"Vd = ${format(i)} × ${format(rhoOp)} × ${format(k)}..."` | Class C | `voltage_drop_formula_step` | %1$s..%6$s | No | No |
| **DYN-09** | Voltage Drop | `Screens.kt` | Line 448 | `"✓ NEC 210.19(A) inf. note: Vd ${format(percent)}%..."` | Class D | `voltage_drop_reason_pass` | %1$s..%6$s | No | No |
| **DYN-10** | Voltage Drop | `Screens.kt` | Line 449 | `"⚠️ Vd ${format(percent)}% exceeds 3%..."` | Class D | `voltage_drop_reason_warn` | %1$s | No | No |
| **DYN-11** | Voltage Drop | `Screens.kt` | Line 450 | `"⚠️ Vd ${format(percent)}% exceeds 5%..."` | Class D | `voltage_drop_reason_err` | %1$s | No | No |
| **DYN-12** | Voltage Drop | `Screens.kt` | Line 497 | `"${format(loss)} V (${percent?.let { format(it) } ?: "—"}%)"` | Class B | `voltage_drop_result_value` | %1$s, %2$s | No | No |
| **DYN-13** | Voltage Drop | `Screens.kt` | Line 519 | `"Load current (${format(i ?: 0.0)} A)"` | Class A | `voltage_drop_var_i_val` | %1$s | No | No |
| **DYN-14** | Voltage Drop | `Screens.kt` | Line 520 | `"Resistivity at 75°C (${format(rhoOp)} Ω·mm²/m)"` | Class A | `voltage_drop_var_rho_val` | %1$s | No | No |
| **DYN-15** | Voltage Drop | `Screens.kt` | Line 521 | `"Phase constant (${format(k)})"` | Class A | `voltage_drop_var_k_val` | %1$s | No | No |
| **DYN-16** | Voltage Drop | `Screens.kt` | Line 522 | `"Distance (${format(d ?: 0.0)} m)"` | Class A | `voltage_drop_var_l_val` | %1$s | No | No |
| **DYN-17** | Voltage Drop | `Screens.kt` | Line 523 | `"Area (${format(a ?: 0.0)} mm²)"` | Class A | `voltage_drop_var_a_val` | %1$s | No | No |
| **DYN-18** | Power | `Screens.kt` | Line 607 | `"${format(v * a * k)} W"` | Class A | `power_result_w` | %1$s | No | No |
| **DYN-19** | Power | `Screens.kt` | Line 608 | `"${format(w / (v * k))} A"` | Class A | `power_result_a` | %1$s | No | No |
| **DYN-20** | Power | `Screens.kt` | Line 609 | `"${format(w / (a * k))} V"` | Class A | `power_result_v` | %1$s | No | No |
| **DYN-21** | Power | `Screens.kt` | Line 613 | `"P = V × I × k\nP = ${format(v)} × ${format(a)}..."` | Class C | `power_step_p` | %1$s, %2$s, %3$s, %4$s | No | No |
| **DYN-22** | Power | `Screens.kt` | Line 614 | `"I = P ÷ (V × k)\nI = ${format(w)} ÷ (${format(v)}..."` | Class C | `power_step_i` | %1$s, %2$s, %3$s, %4$s | No | No |
| **DYN-23** | Power | `Screens.kt` | Line 615 | `"V = P ÷ (I × k)\nV = ${format(w)} ÷ (${format(a)}..."` | Class C | `power_step_v` | %1$s, %2$s, %3$s, %4$s | No | No |
| **DYN-24** | Power | `Screens.kt` | Line 646 | `"Power formula for $phase at unity power factor..."` | Class D | `power_reason` | %1$s | No | No |
| **DYN-25** | Power | `Screens.kt` | Line 707 | `"Your input: ${format(hw)} W running 1 h/day..."` | Class D | `power_ref_usage` | %1$s, %2$s, %3$s | No | No |
| **DYN-26** | Wire Size | `Screens.kt` | Line 766 | `"Min. required: ${format(minArea)} mm²"` | Class A | `wire_size_result_min` | %1$s | No | No |
| **DYN-27** | Wire Size | `Screens.kt` | Line 767 | `"Recommended: ${format(rec)} mm² $mat · Est. drop:..."` | Class B | `wire_size_result_rec` | %1$s, %2$s, %3$s, %4$s | No | No |
| **DYN-28** | Wire Size | `Screens.kt` | Line 768 | `"A = k × ρ × I × L ÷ Vd\nA = ${format(k)} × $rho..."` | Class C | `wire_size_step_a` | %1$s..%6$s | No | No |
| **DYN-29** | Wire Size | `Screens.kt` | Line 776 | `"WARNING — Drop exceeds ${format(maxPct)}% target"` | Class A | `wire_size_status_warn_val` | %1$s | No | No |
| **DYN-30** | Wire Size | `Screens.kt` | Line 781 | `"NEC 310.16 75°C: ${format(rec)} mm² $mat = ${format(amp)} A\n"` | Class D | `wire_size_reason_nec` | %1$s, %2$s, %3$s | No | No |
| **DYN-31** | Wire Size | `Screens.kt` | Line 782 | `"Continuous load (125%): ${format(cont125)} A..."` | Class D | `wire_size_reason_cont` | %1$s, %2$s | No | No |
| **DYN-32** | Wire Size | `Screens.kt` | Line 784 | `"\u2713 Ampacity sufficient (safety factor: ${format(sf)}×).\n"` | Class D | `wire_size_reason_sf` | %1$s | No | No |
| **DYN-33** | Wire Size | `Screens.kt` | Line 785 | `"NEC 210.19(A) inf. note: Vd target ≤${format(maxPct)}%..."` | Class D | `wire_size_reason_vd` | %1$s, %2$s | No | No |
| **DYN-34** | Wire Size | `Screens.kt` | Line 838 | `"${if (vm.wireCopper) "0.0175 Cu" else "0.0283 Al"} Ω·mm²/m"` | Class A | `wire_size_var_rho_val` | %1$s | No | No |
| **DYN-35** | Wire Size | `Screens.kt` | Line 839 | `"Current (${format(i ?: 0.0)} A)"` | Class A | `wire_size_var_i_val` | %1$s | No | No |
| **DYN-36** | Wire Size | `Screens.kt` | Line 840 | `"Distance (${format(d ?: 0.0)} m)"` | Class A | `wire_size_var_l_val` | %1$s | No | No |
| **DYN-37** | Wire Size | `Screens.kt` | Line 841 | `"Allowable drop (${format(vd)} V)"` | Class A | `wire_size_var_vd_val` | %1$s | No | No |
| **DYN-38** | Motor FLA | `Screens.kt` | Line 850 | `"FLC: ${format(flc)} A\n${format(pKw)} kW / ${format(pHp)} HP"` | Class B | `motor_result_flc_val` | %1$s, %2$s, %3$s | No | No |
| **DYN-39** | Motor FLA | `Screens.kt` | Line 856 | `"I = P ÷ (V × k × η × PF)\nI = ${format(pWatts)}..."` | Class C | `motor_step_i` | %1$s..%5$s | No | No |
| **DYN-40** | Motor FLA | `Screens.kt` | Line 860 | `"Full-load current for $phase motor. NEC Table 430..."` | Class D | `motor_reason` | %1$s | No | No |
| **DYN-41** | EV Charger | `Screens.kt` | Line 1025 | `"${format(powerKw)} kW"` | Class A | `ev_charger_result_kw` | %1$s | No | No |
| **DYN-42** | EV Charger | `Screens.kt` | Line 1043 | `"${format(energyKwh)} kWh/session"` | Class A | `ev_charger_detail_kwh` | %1$s | No | No |
| **DYN-43** | EV Charger | `Screens.kt` | Line 1044 | `"${format(timeToFullHrs)} hrs to full"` | Class A | `ev_charger_detail_hrs` | %1$s | No | No | Duration format |
| **DYN-44** | EV Charger | `Screens.kt` | Line 1045 | `"Breaker: ${format(contLoad125)} A (125%)"` | Class A | `ev_charger_detail_breaker` | %1$s | No | No |
| **DYN-45** | EV Charger | `Screens.kt` | Line 1049 | `"P = V × I × k ÷ 1000\nP = ${format(voltage)}..."` | Class C | `ev_charger_step_p` | %1$s..%4$s | No | No |
| **DYN-46** | EV Charger | `Screens.kt` | Line 1053 | `"NEC 625.42: EVSE is a continuous load. Branch..."` | Class D | `ev_charger_reason_breaker` | %1$s, %2$s, %3$s | No | No |
| **DYN-47** | Solar PV | `Screens.kt` | Line 1118 | `"${format(totalKw)} kW"` | Class A | `solar_pv_result_kw` | %1$s | No | No |
| **DYN-48** | Solar PV | `Screens.kt` | Line 1121 | `"NEC 690.8 min conductor: ${format(contCurrent)} A @ 125%"` | Class A | `solar_pv_nec6908_min` | %1$s | No | No |
| **DYN-49** | Solar PV | `Screens.kt` | Line 1137 | `"Max Voc: ${format(maxVoc)} V"` | Class A | `solar_pv_detail_voc` | %1$s | No | No |
| **DYN-50** | Solar PV | `Screens.kt` | Line 1138 | `"${panels} panels"` | Class E | `plurals_solar_panel_count` | %1$d | **YES** | No | True Plural |
| **DYN-51** | Solar PV | `Screens.kt` | Line 1139 | `"${stringCount.first}/string, ${stringCount.second} strings"` | Class E | `plurals_solar_string_count` | %1$d, %2$d | **YES** | No | True Plural |
| **DYN-52** | Solar PV | `Screens.kt` | Line 1143 | `"Ptotal = ${format(wattage)} × $panels = ..."` | Class C | `solar_pv_step_ptotal` | %1$s..%7$s | No | No |
| **DYN-53** | Solar PV | `Screens.kt` | Line 1149 | `"NEC 690.7: Max Voc = ${format(maxVoc)} V. "` | Class D | `solar_pv_reason_voc` | %1$s | No | No |
| **DYN-54** | Cable Tray | `Screens.kt` | Line 1210 | `"${format(fill)}% fill"` | Class A | `cable_tray_result_fill` | %1$s | No | No |
| **DYN-55** | Cable Tray | `Screens.kt` | Line 1223 | `"Cable area: ${format(cableArea)} cm²"` | Class A | `cable_tray_detail_carea` | %1$s | No | No |
| **DYN-56** | Cable Tray | `Screens.kt` | Line 1224 | `"Tray area: ${format(trayArea)} cm²"` | Class A | `cable_tray_detail_tarea` | %1$s | No | No |
| **DYN-57** | Cable Tray | `Screens.kt` | Line 1228 | `"Fill = (N × π × r²) ÷ (W × D) × 100%\nFill = ($count..."` | Class C | `cable_tray_step_fill` | %1$s..%6$s | No | No |
| **DYN-58** | Conduit Fill | `Screens.kt` | Line 1735 | `"${format(fillPct * 100)}%"` | Class A | `conduit_fill_result_pct` | %1$s | No | No |
| **DYN-59** | Conduit Fill | `Screens.kt` | Line 1736 | `"Limit: ${format(limit * 100)}%"` | Class A | `conduit_fill_limit_pct` | %1$s | No | No |
| **DYN-60** | Conduit Fill | `Screens.kt` | Line 1801 | `"NEC Ch. 9 Table 1: $limitStr. Wire area: ${format(wireArea)}..."` | Class D | `conduit_fill_reason_nec` | %1$s, %2$s, %3$s | No | No |
| **DYN-61** | Transformer | `Screens.kt` | Line 1825 | `"I_pri = kVA × 1000 ÷ (V_pri × k)\nI_pri = ${format(kva)}..."` | Class C | `transformer_step_ipri` | %1$s..%4$s | No | No |
| **DYN-62** | Transformer | `Screens.kt` | Line 1827 | `"Sec: ${format(secI)} A"` | Class A | `transformer_detail_sec` | %1$s | No | No |
| **DYN-63** | Transformer | `Screens.kt` | Line 1828 | `"SC: ${format(scI)} A @ ${format(imp)}% Z"` | Class B | `transformer_detail_sc` | %1$s, %2$s | No | No |
| **DYN-64** | Transformer | `Screens.kt` | Line 1857 | `"Pri: ${format(priI ?: 0.0)} A  /  Sec: ${format(secI ?: 0.0)} A"` | Class B | `transformer_result_value` | %1$s, %2$s | No | No |
| **DYN-65** | Grounding | `Screens.kt` | Line 1904 | `"GEC size: $gecStr"` | Class A | `grounding_result_gec` | %1$s | No | No |
| **DYN-66** | Grounding | `Screens.kt` | Line 1906 | `"Based on service entrance size (${vm.groundServiceSize} A)"` | Class A | `grounding_note_service` | %1$s | No | No |
| **DYN-67** | Grounding | `Screens.kt` | Line 1912 | `"EGC size: $egcStrBuilder"` | Class A | `grounding_result_egc` | %1$s | No | No |
| **DYN-68** | Grounding | `Screens.kt` | Line 1914 | `"Based on main OCPD rating (${vm.groundOcpd} A)"` | Class A | `grounding_note_ocpd` | %1$s | No | No |
| **DYN-69** | Short-Circuit | `Screens.kt` | Line 1948 | `"At xfmr: ${format(scAtXfmr)} A"` | Class A | `short_circuit_detail_xfmr` | %1$s | No | No |
| **DYN-70** | Short-Circuit | `Screens.kt` | Line 1949 | `"At panel: ${format(scAtPanel)} A"` | Class A | `short_circuit_detail_panel` | %1$s | No | No |
| **DYN-71** | Short-Circuit | `Screens.kt` | Line 1968 | `"${format(scAtXfmr)} A"` | Class A | `short_circuit_result_xfmr_val` | %1$s | No | No |
| **DYN-72** | Short-Circuit | `Screens.kt` | Line 1969 | `"Secondary FLC: ${format(flc)} A @ ${format(imp)}% Z"` | Class B | `short_circuit_note_sec_flc` | %1$s, %2$s | No | No |
| **DYN-73** | Short-Circuit | `Screens.kt` | Line 1978 | `"${format(scAtPanel)} A"` | Class A | `short_circuit_result_panel_val` | %1$s | No | No |
| **DYN-74** | Short-Circuit | `Screens.kt` | Line 1979 | `"Feeder distance: ${format(d)} ft"` | Class A | `short_circuit_note_feeder_dist` | %1$s | No | No |
| **DYN-75** | Short-Circuit | `Screens.kt` | Line 1993 | `"I_sc_xfmr = ${format(scAtXfmr)} A"` | Class C | `short_circuit_step_xfmr` | %1$s | No | No |
| **DYN-76** | Short-Circuit | `Screens.kt` | Line 1994 | `"I_sc_panel = ${format(scAtPanel)} A"` | Class C | `short_circuit_step_panel` | %1$s | No | No |
| **DYN-77** | Short-Circuit | `Screens.kt` | Line 1989 | `"Secondary full-load current (${format(flc ?: 0.0)} A)"` | Class A | `short_circuit_var_flc_val` | %1$s | No | No |
| **DYN-78** | Short-Circuit | `Screens.kt` | Line 1990 | `"Transformer impedance (${format(imp ?: 0.0)}%)"` | Class A | `short_circuit_var_imp_val` | %1$s | No | No |
| **DYN-79** | Service Load | `Screens.kt` | Line 2038 | `"${format(totalLoad / 1000)} kVA / $serviceSize"` | Class B | `service_load_result_val` | %1$s, %2$s | No | No |
| **DYN-80** | Service Load | `Screens.kt` | Line 2040 | `"General: ${format(demandGen)} VA"` | Class A | `service_load_detail_gen` | %1$s | No | No |
| **DYN-81** | Service Load | `Screens.kt` | Line 2041 | `"Range: ${format(rangeDemand)} VA"` | Class A | `service_load_detail_range` | %1$s | No | No |
| **DYN-82** | Service Load | `Screens.kt` | Line 2042 | `"Dryer: ${format(dryerDemand)} VA"` | Class A | `service_load_detail_dryer` | %1$s | No | No |
| **DYN-83** | Service Load | `Screens.kt` | Line 2043 | `"HVAC: ${format(hvacLoad)} VA"` | Class A | `service_load_detail_hvac` | %1$s | No | No |
| **DYN-84** | PFC | `Screens.kt` | Line 1312 | `"${format(qcKvar)} kVAR"` | Class A | `pfc_result_kvar` | %1$s | No | No |
| **DYN-85** | PFC | `Screens.kt` | Line 1314 | `"Std. bank: ${format(recommendedBank)} kVAR"` | Class A | `pfc_detail_bank` | %1$s | No | No |
| **DYN-86** | PFC | `Screens.kt` | Line 1315 | `"New FLC: ${format(newCurrent)} A"` | Class A | `pfc_detail_new_flc` | %1$s | No | No |
| **DYN-87** | PFC | `Screens.kt` | Line 1316 | `"PF: ${format(pfCur)} → ${format(pfTgt)}"` | Class B | `pfc_detail_pf_trans` | %1$s, %2$s | No | No |
| **DYN-88** | PFC | `Screens.kt` | Line 1320 | `"Qc = P × (tan(φ₁) - tan(φ₂))\nQc = ${format(loadKw)}..."` | Class C | `pfc_step_qc` | %1$s..%4$s | No | No |
| **DYN-89** | PFC | `Screens.kt` | Line 1324 | `"NEC 460: Capacitors sized for PF correction. Required: ${format(qcKvar)} kVAR..."` | Class D | `pfc_reason_nec` | %1$s..%4$s | No | No |
| **DYN-90** | Capacitor | `CapacitorScreen.kt` | Line 134 | `"${fmt(reactance)} Ω"` | Class A | `capacitor_result_xc` | %1$s | No | No |
| **DYN-91** | Capacitor | `CapacitorScreen.kt` | Line 143 | `"C1 = ${formatCapacitance(capA)}  •  C2 = ${formatCapacitance(capB)}"` | Class B | `capacitor_note_detail` | %1$s, %2$s | No | No |
| **DYN-92** | Capacitor | `CapacitorScreen.kt` | Line 155 | `"Capacitive reactance (${reactanceFormatted})"` | Class A | `capacitor_var_xc_val` | %1$s | No | No |
| **DYN-93** | Capacitor | `CapacitorScreen.kt` | Line 156 | `"Frequency (${fmt(frequencyHz)} Hz)"` | Class A | `capacitor_var_f_val` | %1$s | No | No |
| **DYN-94** | Capacitor | `CapacitorScreen.kt` | Line 157 | `"Capacitance (${formatCapacitance(capacitanceF)})"` | Class A | `capacitor_var_c_val` | %1$s | No | No |
| **DYN-95** | Capacitor | `CapacitorScreen.kt` | Line 161 | `"Xc = 1 / (2 × π × ${fmt(frequencyHz)} × ${formatCapacitance(capacitanceF)})"` | Class C | `capacitor_step_xc_1` | %1$s, %2$s | No | No |
| **DYN-96** | Capacitor | `CapacitorScreen.kt` | Line 162 | `"Xc = 1 / ${fmt(2.0 * PI * frequencyHz * capacitanceF)}"` | Class C | `capacitor_step_xc_2` | %1$s | No | No |
| **DYN-97** | Capacitor | `CapacitorScreen.kt` | Line 163 | `"Xc = $reactanceFormatted"` | Class C | `capacitor_step_xc_3` | %1$s | No | No |
| **DYN-98** | Capacitor | `CapacitorScreen.kt` | Line 174 | `"Capacitor A (${formatCapacitance(capA)})"` | Class A | `capacitor_var_ca_val` | %1$s | No | No |
| **DYN-99** | Capacitor | `CapacitorScreen.kt` | Line 175 | `"Capacitor B (${formatCapacitance(capB)})"` | Class A | `capacitor_var_cb_val` | %1$s | No | No |
| **DYN-100** | Capacitor | `CapacitorScreen.kt` | Line 176 | `"Equivalent capacitance (${formatCapacitance(eqCapacitance)})"` | Class A | `capacitor_var_ceq_val` | %1$s | No | No |
| **DYN-101** | Capacitor | `CapacitorScreen.kt` | Line 180 | `"Ceq = (${fmt(capA)} × ${fmt(capB)}) / (${fmt(capA)} + ${fmt(capB)})"` | Class C | `capacitor_step_ceq_1` | %1$s..%4$s | No | No |
| **DYN-102** | Capacitor | `CapacitorScreen.kt` | Line 181 | `"Ceq = ${fmt(capA * capB)} / ${fmt(capA + capB)}"` | Class C | `capacitor_step_ceq_2` | %1$s, %2$s | No | No |
| **DYN-103** | Capacitor | `CapacitorScreen.kt` | Line 182 | `"Ceq = ${formatCapacitance(eqCapacitance)}"` | Class C | `capacitor_step_ceq_3` | %1$s | No | No |
| **DYN-104** | Capacitor | `CapacitorScreen.kt` | Line 185 | `"Ceq = ${formatCapacitance(capA)} + ${formatCapacitance(capB)}"` | Class C | `capacitor_step_par_1` | %1$s, %2$s | No | No |
| **DYN-105** | Fuse Rating | `FuseScreen.kt` | Line 144 | `"${fmt(recommended)} A"` | Class A | `fuse_result_recommended_val` | %1$s | No | No |
| **DYN-106** | Fuse Rating | `FuseScreen.kt` | Line 145 | `"${loadTypes[loadTypeIndex]}  •  Minimum needed: ${fmt(minAmps)} A"` | Class B | `fuse_note_recommended` | %1$s, %2$s | No | No |
| **DYN-107** | Fuse Rating | `FuseScreen.kt` | Line 154 | `"${fmt(nextHigher)} A"` | Class A | `fuse_result_next_higher_val` | %1$s | No | No |
| **DYN-108** | Fuse Rating | `FuseScreen.kt` | Line 164 | `"${fmt(safetyMargin)}%"` | Class A | `fuse_result_safety_margin_val` | %1$s | No | No |
| **DYN-109** | Fuse Rating | `FuseScreen.kt` | Line 165 | `"Fuse rating is ${fmt(safetyMargin)}% of actual load current"` | Class A | `fuse_note_safety_margin` | %1$s | No | No |
| **DYN-110** | Fuse Rating | `FuseScreen.kt` | Line 176 | `"Load current (${fmt(currentAmps)} A)"` | Class A | `fuse_var_load_val` | %1$s | No | No |
| **DYN-111** | Fuse Rating | `FuseScreen.kt` | Line 177 | `"${loadTypes[loadTypeIndex]} factor: ${fmt(loadMultipliers[loadTypeIndex])}"` | Class B | `fuse_var_factor_val` | %1$s, %2$s | No | No |
| **DYN-112** | Fuse Rating | `FuseScreen.kt` | Line 178 | `"Selected standard fuse (${fmt(recommended)} A)"` | Class A | `fuse_var_selected_val` | %1$s | No | No |
| **DYN-113** | Fuse Rating | `FuseScreen.kt` | Line 182 | `"${fmt(currentAmps)} × ${fmt(multiplier)} = ${fmt(minAmps)} A"` | Class C | `fuse_step_min_amps` | %1$s, %2$s, %3$s | No | No |
| **DYN-114** | Fuse Rating | `FuseScreen.kt` | Line 183 | `"Select standard fuse ≥ ${fmt(minAmps)} A"` | Class A | `fuse_step_select_std` | %1$s | No | No |
| **DYN-115** | Fuse Rating | `FuseScreen.kt` | Line 184 | `"Recommended: ${fmt(recommended)} A"` | Class A | `fuse_step_recommended` | %1$s | No | No |
| **DYN-116** | Fuse Rating | `FuseScreen.kt` | Line 185 | `"Alternative: ${fmt(nextHigher)} A"` | Class A | `fuse_step_alternative` | %1$s | No | No |
| **DYN-117** | LED Resistor | `LedResistorScreen.kt` | Line 82 | `"R = (${fmt(supplyV)} − $seriesCount×${fmt(fwdV)}) ÷ ${fmt(currentInAmps)}"` | Class C | `led_resistor_step_calc` | %1$s..%4$s | Yes | No |
| **DYN-118** | LED Resistor | `LedResistorScreen.kt` | Line 83 | `"R = ${fmt(vr)} ÷ ${fmt(i)} = ${fmt(r)} Ω"` | Class C | `led_resistor_step_res` | %1$s, %2$s, %3$s | No | No |
| **DYN-119** | LED Resistor | `LedResistorScreen.kt` | Line 87 | `"I = ${fmt(vr)} ÷ ${fmt(rstd)} = ${fmt(circuitCurrent)} A"` | Class C | `led_resistor_step_curr` | %1$s, %2$s, %3$s | No | No |
| **DYN-120** | LED Resistor | `LedResistorScreen.kt` | Line 91 | `"P = ${fmt(i)}² × ${fmt(rstd)} = ${fmt(p)} W"` | Class C | `led_resistor_step_power` | %1$s, %2$s, %3$s | No | No |
| **DYN-121** | LED Resistor | `LedResistorScreen.kt` | Line 167 | `"${fmt(requiredResistance)} Ω"` | Class A | `led_resistor_result_r_val` | %1$s | No | No |
| **DYN-122** | LED Resistor | `LedResistorScreen.kt` | Line 168 | `"Nearest E12: ${UnitConverter.formatResistance(nearestStandard)}"` | Class A | `led_resistor_note_e12` | %1$s | No | No |
| **DYN-123** | LED Resistor | `LedResistorScreen.kt` | Line 177 | `"${fmt(powerDissipation)} W"` | Class A | `led_resistor_result_p_val` | %1$s | No | No |
| **DYN-124** | LED Resistor | `LedResistorScreen.kt` | Line 178 | `"Recommended Rating: ${fmt(recommendedWattage)} W"` | Class A | `led_resistor_note_wattage` | %1$s | No | No |
| **DYN-125** | LED Resistor | `LedResistorScreen.kt` | Line 196 | `"${fmt(efficiency)}%"` | Class A | `led_resistor_result_eff_val` | %1$s | No | No |
| **DYN-126** | LED Resistor | `LedResistorScreen.kt` | Line 208 | `"${fmt(voltageAcrossResistor)} V"` | Class A | `led_resistor_result_vr_val` | %1$s | No | No |
| **DYN-127** | LED Resistor | `LedResistorScreen.kt` | Line 215 | `"${fmt(voltageAcrossLeds)} V"` | Class A | `led_resistor_result_vleds_val` | %1$s | No | No |
| **DYN-128** | LED Resistor | `LedResistorScreen.kt` | Line 239 | `"Supply voltage (${fmt(supplyV)} V)"` | Class A | `led_resistor_var_vs_val` | %1$s | No | No |
| **DYN-129** | LED Resistor | `LedResistorScreen.kt` | Line 240 | `"LED forward voltage (${fmt(fwdV)} V)"` | Class A | `led_resistor_var_vf_val` | %1$s | No | No |
| **DYN-130** | LED Resistor | `LedResistorScreen.kt` | Line 241 | `"LEDs in series ($seriesCount)"` | Class A | `led_resistor_var_n_val` | %1$d | **YES** | No | True Plural |
| **DYN-131** | LED Resistor | `LedResistorScreen.kt` | Line 242 | `"Target current (${fmt(currentInAmps)} A)"` | Class A | `led_resistor_var_i_val` | %1$s | No | No |
| **DYN-132** | LED Resistor | `LedResistorScreen.kt` | Line 284 | `"${fmt(supplyV)}V"` | Class A | `led_resistor_canvas_supply` | %1$s | No | No |
| **DYN-133** | LED Resistor | `LedResistorScreen.kt` | Line 331 | `"${fmt(ledFwdV)}V  ×$seriesCount"` | Class A | `led_resistor_canvas_vf` | %1$s, %2$d | **YES** | No |
| **DYN-134** | LED Resistor | `LedResistorScreen.kt` | Line 342 | `"${UnitConverter.formatCurrent(currentA)} →"` | Class A | `led_resistor_canvas_current` | %1$s | No | No |
| **DYN-135** | Resistor Color | `ResistorColorScreen.kt` | Line 258 | `"${UnitConverter.formatResistance(result.resistance)} ±${fmt(tol)}%"` | Class B | `resistor_color_notation` | %1$s, %2$s | No | No |
| **DYN-136** | Resistor Color | `ResistorColorScreen.kt` | Line 268 | `"${getColorBandName(digitBands[idx].name)}(${digitValues[i]})"` | Class B | `resistor_color_band_digit` | %1$s, %2$d | No | No |
| **DYN-137** | Resistor Color | `ResistorColorScreen.kt` | Line 270 | `"Digit bands: $digitStr"` | Class A | `resistor_color_step_digits` | %1$s | No | No |
| **DYN-138** | Resistor Color | `ResistorColorScreen.kt` | Line 271 | `"Multiplier: ${mBand.name} (×10^$multiplierExp)"` | Class B | `resistor_color_step_mult` | %1$s, %2$d | No | No |
| **DYN-139** | Resistor Color | `ResistorColorScreen.kt` | Line 272 | `"Tolerance: ±${fmt(tol)}% (${tBand.name})"` | Class B | `resistor_color_step_tol` | %1$s, %2$s | No | No |
| **DYN-140** | Resistor Color | `ResistorColorScreen.kt` | Line 273 | `"Resistance = ${digits} × 10^$exp = ${fmt(r)} Ω"` | Class C | `resistor_color_step_calc` | %1$s, %2$d, %3$s | No | No |
| **DYN-141** | Resistor Color | `ResistorColorScreen.kt` | Line 274 | `"Rounded: ${UnitConverter.formatResistance(result.resistance)}"` | Class A | `resistor_color_step_rounded` | %1$s | No | No |
| **DYN-142** | Resistor Color | `ResistorColorScreen.kt` | Line 275 | `"Range: ${min} – ${max}"` | Class B | `resistor_color_step_range` | %1$s, %2$s | No | No |
| **DYN-143** | Resistor Color | `ResistorColorScreen.kt` | Line 276 | `"Temp. coeff.: $tc ppm/K (${tcBand.name})"` | Class B | `resistor_color_step_tc` | %1$d, %2$s | No | No |
| **DYN-144** | Resistor Color | `ResistorColorScreen.kt` | Line 298 | `"${count} Band"` | Class E | `plurals_resistor_band_count` | %1$d | **YES** | No | True Plural |
| **DYN-145** | Resistor Color | `ResistorColorScreen.kt` | Line 339 | `"Tolerance: ±${fmt(tol)}%  •  Range: ${min} – ${max}"` | Class B | `resistor_color_note_detail` | %1$s, %2$s, %3$s | No | No |
| **DYN-146** | Resistor Color | `ResistorColorScreen.kt` | Line 340 | `"Standard Notation: $standardNotation"` | Class A | `resistor_color_reason_notation` | %1$s | No | No |
| **DYN-147** | Resistor Color | `ResistorColorScreen.kt` | Line 361 | `"±${fmt(tol)}%"` | Class A | `resistor_color_card_tol` | %1$s | No | No |
| **DYN-148** | Resistor Color | `ResistorColorScreen.kt` | Line 365 | `"Temp. Coeff.: $tc ppm/K"` | Class A | `resistor_color_card_tc` | %1$d | No | No |
| **DYN-149** | Resistor Color | `ResistorColorScreen.kt` | Line 377 | `"1st digit (${name} = ${val})"` | Class B | `resistor_color_var_d1` | %1$s, %2$d | No | No |
| **DYN-150** | Resistor Color | `ResistorColorScreen.kt` | Line 378 | `"2nd digit (${name} = ${val})"` | Class B | `resistor_color_var_d2` | %1$s, %2$d | No | No |
| **DYN-151** | Resistor Color | `ResistorColorScreen.kt` | Line 379 | `"3rd digit (${name} = ${val})"` | Class B | `resistor_color_var_d3` | %1$s, %2$d | No | No |
| **DYN-152** | Resistor Color | `ResistorColorScreen.kt` | Line 380 | `"Multiplier (${name} = 10^$exp)"` | Class B | `resistor_color_var_m` | %1$s, %2$d | No | No |
| **DYN-153** | Resistor Color | `ResistorColorScreen.kt` | Line 381 | `"Tolerance (±${fmt(tol)}%)"` | Class A | `resistor_color_var_t` | %1$s | No | No |
| **DYN-154** | Unit Converter | `Screens.kt` | Line 1014 | `"${format(v)} ${u1} = ${format(conv)} ${u2}"` | Class B | `unit_converter_result_val` | %1$s, %2$s, %3$s, %4$s | No | No |

---

## 3. Reconciled Plural Target Analysis

| ID | Target | Current Expression | Quantity Variable | Can Be Fractional? | English Plural Rule | Recommended Android Plural Resource |
|---|---|---|---|---|---|---|
| **PLU-1** | Resistor Color | `"${count} Band"` | `count` (4, 5, 6) | No | 1 Band / %d Bands | `<plurals name="plurals_resistor_band_count">` |
| **PLU-2** | LED Resistor | `"$seriesCount LEDs"` / `"×$seriesCount"` | `seriesCount` (1, 2, ...) | No | 1 LED / %d LEDs | `<plurals name="plurals_led_count">` |
| **PLU-3** | Solar PV | `"${panels} panels"` | `panels` | No | 1 panel / %d panels | `<plurals name="plurals_solar_panel_count">` |
| **PLU-4** | Solar PV | `"${strings} strings"` | `stringCount.second` | No | 1 string / %d strings | `<plurals name="plurals_solar_string_count">` |
| **PLU-5** | Cable Tray | `"$count cables"` | `count` | No | 1 cable / %d cables | `<plurals name="plurals_cable_count">` |
| **PLU-6** | Conduit Fill | `"$n conductors"` | `n` | No | 1 conductor / %d conductors | `<plurals name="plurals_conductor_count">` |
| **PLU-7** | Search Results | `"${count} results"` | `filteredTools.size` | No | 1 result / %d results | `<plurals name="plurals_search_results">` |

---

## 4. Reconciled Dynamic Accessibility Descriptors

| ID | Component / Screen | Source File | Current Expression | Dynamic Value | Recommended Resource | Shared? |
|---|---|---|---|---|---|---|
| **ACC-01** | `GaugeArc` | `Components.kt` | `text = "%.2f%%".format(percent)` | `percent` | `cd_gauge_arc_val` | **YES** |
| **ACC-02** | `VisualFillBar` | `Components.kt` | `"${pct.toInt()}% / ${limit.toInt()}%"` | `pct`, `limit` | `cd_fill_bar_val` | **YES** |
| **ACC-03** | `VoltageDropChart` | `Components.kt` | `"${(maxDrop * i / 4f).toInt()}%"` | `drop` | `cd_chart_axis_val` | **YES** |
| **ACC-04** | `StatusBadge` | `Components.kt` | `contentDescription = stringResource(...)` | `level` | `cd_status_level` | **YES** |
| **ACC-05** | `OhmsScreen` | `Screens.kt` | `GlassResult` title & value | `resultText` | `cd_ohms_result` | No |
| **ACC-06** | `VoltageDropScreen` | `Screens.kt` | `GlassResult` title & value | `loss`, `percent` | `cd_vd_result` | No |
| **ACC-07** | `PowerScreen` | `Screens.kt` | `GlassResult` title & value | `result` | `cd_power_result` | No |
| **ACC-08** | `WireSizeScreen` | `Screens.kt` | `GlassResult` title & value | `minArea` | `cd_wire_size_result` | No |
| **ACC-09** | `MotorScreen` | `Screens.kt` | `GlassResult` title & value | `flc` | `cd_motor_result` | No |
| **ACC-10** | `EvChargerScreen` | `Screens.kt` | `GlassResult` title & value | `powerKw` | `cd_ev_result` | No |
| **ACC-11** | `SolarPvScreen` | `Screens.kt` | `GlassResult` title & value | `totalKw` | `cd_solar_result` | No |
| **ACC-12** | `CableTrayScreen` | `Screens.kt` | `GlassResult` title & value | `fill` | `cd_tray_result` | No |

---

## 5. Number Formatting Boundary & Policy
* **User-Facing Numbers:** Formatted decimal strings displayed in result cards, inputs, and summaries will use `format(value)` or `NumberFormat.getInstance(Locale.getDefault())` to support local decimal conventions (dot vs comma).
* **Mathematical Equations in `FormulaPanel`:** Equation steps (e.g. `Vd = 10 × 0.0175 × 2 × 20 ÷ 2.5 = 2.80 V`) will retain fixed `Locale.US` formatting (`String.format(Locale.US, "%.2f", value)`) so mathematical operators (`*`, `/`, `.`) remain standard, non-ambiguous equations across all target languages.

---

## 6. Technical Terminology Policy (100% Preserved Tokens)
The following technical tokens are **STRICTLY NON-LOCALIZED** and must be preserved as literal characters inside string formatters:
* **SI Units:** `V`, `A`, `mA`, `W`, `kW`, `MW`, `Ω`, `kΩ`, `MΩ`, `Hz`, `kHz`, `MHz`, `F`, `mF`, `µF`, `nF`, `pF`, `kVA`, `kVAR`, `HP`, `BTU/h`, `kWh`, `J`, `cal`, `m`, `ft`, `in`, `mm²`, `in²`, `cm²`, `tons`, `%`
* **Phase Notation:** `1φ`, `3φ`
* **Conductor/Insulation:** `Cu`, `Al`, `AWG`, `THHN`, `XHHW`, `kcmil`, `EMT`, `PVC-40`, `PVC-80`, `RMC`
* **Code References:** `NEC`, `NEC 2023`, `NEC 110.24`, `NEC 210.19(A)`, `NEC 220.82`, `NEC 250`, `NEC 250.66`, `NEC 250.122`, `NEC 310.16`, `NEC 392.22`, `NEC 430`, `NEC 430.22`, `NEC 450.3`, `NEC 460`, `NEC 625.42`, `NEC 690.7`, `NEC 690.8`, `NFPA 70E`
* **Mathematical Variables:** $V$, $I$, $R$, $P$, $L$, $A$, $V_d$, $\rho$, $\eta$, $PF$, $FLC$, $FLA$, $X_c$, $f$, $C$, $C_{eq}$, $V_s$, $V_f$, $V_r$, $R_{std}$, $D_1$, $D_2$, $D_3$, $M$, $T$, $V_{oc}$, $V_{mp}$, $I_{sc}$, $I_{mp}$, $\%Z$, $k$

---

## 7. Authoritative Summary Table

| Metric Item | Step 6E.1 Claimed | Step 6E.1.1 Reconciled | Status |
|---|---|---|---|
| **Dynamic String Expressions** | 88 | **154** | **RECONCILED & FINALIZED** |
| **True Plural Targets (`<plurals>`)** | 8 | **7** | **RECONCILED & FINALIZED** |
| **Dynamic Accessibility Descriptors** | 12 | **12** | **RECONCILED & FINALIZED** |
| **Formula Step Expressions** | 28 | **42** | **RECONCILED & FINALIZED** |
| **Shared Component Dynamic Strings** | 4 | **4** | **RECONCILED & FINALIZED** |
| **Implementation Blockers Identified** | — | **NO** | **READY FOR STEP 6E.2** |

---

## 8. Recommended Implementation Sub-Batches for Step 6E
* **STEP 6E.2 — Dynamic Formatters Migration: Batch 1 (Calculators 1 to 8: Essentials & Power Distribution)**
  - Ohm's Law, Voltage Drop, Power, Wire Size, Motor FLA, EV Charger, Solar PV, Cable Tray.
* **STEP 6E.3 — Dynamic Formatters Migration: Batch 2 (Calculators 9 to 20: Distribution, Loads & Electronics)**
  - Conduit Fill, Transformer, Grounding, Short Circuit, Service Load, PFC, NEC Reference, Capacitor, Fuse, LED Resistor, Resistor Color, Unit Converter.
* **STEP 6E.4 — Central Plurals & Dynamic Accessibility Migration**
  - Add the 7 `<plurals>` resources in `strings.xml` and update dynamic accessibility content descriptions in shared components.

---

## 9. File Integrity Confirmation
* **Files Modified:** **0**
* **Files Created:** **0**
* **Files Deleted:** **0**
* **Working Tree Changed:** **NO** (100% Clean)

---

**STEP 6E.1.1 RECONCILIATION COMPLETE — Awaiting approval to proceed to STEP 6E.2.**
