# NockTune — Bespoke Design Identity (`DESIGN_IDENTITY.md`)

- **App Name:** NockTune (`com.northfield.nocktune`)
- **Archetype:** **Solarized Field** (Precision Optical Ballistics & Field Range Instrument)
- **Navigation Paradigm:** **Interactive Target-Face Pan/Zoom & Scale-Locked Print Studio** — zero generic dashboard, zero mandatory login wall. Launches directly into a 4-station workbench (`Arrow Lab`, `Target Plotter`, `Sight Studio`, `Garage`) anchored by a compact Active Rig Telemetry Bar.

---

## 1. Verified WCAG AA Color Tokens (`>= 4.5:1` Contrast)

### Light Mode — Solarized Field Parchment
- `background` / `surface`: `#F5F4EE` (warm unbleached field card stock)
- `surfaceContainerLow`: `#ECEAE1`, `surfaceContainer`: `#E4E1D5`, `surfaceContainerHigh`: `#DAD6C7`
- `onSurface` / `onBackground`: `#181E15` (deep pine ink — ~14.7:1 vs `#F5F4EE`)
- `onSurfaceVariant`: `#434C3E` (~7.8:1 vs `#F5F4EE`)
- `primary`: `#3F6B04` (tactical field olive — ~5.6:1 vs `#F5F4EE`, ~6.2:1 vs `#FFFFFF`)
- `onPrimary`: `#FFFFFF`
- `primaryContainer`: `#65A30D` (brand sight-ring lime — ~5.85:1 vs `#0E1409`)
- `onPrimaryContainer`: `#0E1409`
- `secondary`: `#B84205` (high-visibility broadhead rust — ~5.15:1 vs `#F5F4EE`, ~5.67:1 vs `#FFFFFF`)
- `onSecondary`: `#FFFFFF`
- `secondaryContainer`: `#FDE2D2`, `onSecondaryContainer`: `#3B1200`
- `error`: `#B91C1C`, `onError`: `#FFFFFF`
- `outline`: `#717A6A`, `outlineVariant`: `#C4C8BA`

### Dark Mode — Range Night / Timber Blind
- `background` / `surface`: `#121611` (deep matte timber-blind charcoal)
- `surfaceContainerLow`: `#181D16`, `surfaceContainer`: `#1F261D`, `surfaceContainerHigh`: `#272F24`
- `onSurface` / `onBackground`: `#EFF2EA` (~15.5:1 vs `#121611`)
- `onSurfaceVariant`: `#BCC4B5` (~9.8:1 vs `#121611`)
- `primary`: `#65A30D` (brand sight-ring lime — ~5.85:1 vs `#121611` and vs `#0E1409`)
- `onPrimary`: `#0E1409`
- `primaryContainer`: `#345406`, `onPrimaryContainer`: `#DCF0A6`
- `secondary`: `#EA580C` (brand broadhead orange — ~5.09:1 vs `#121611` and ~5.46:1 vs `#120802`)
- `onSecondary`: `#120802`
- `secondaryContainer`: `#5C2204`, `onSecondaryContainer`: `#FFD9C5`
- `error`: `#F87171`, `onError`: `#2B0707`
- `outline`: `#8A9383`, `outlineVariant`: `#394235`

### Outdoor High-Contrast Sun Mode (Toggleable in Top Bar & Quick Settings Tile)
- Forces stark `#FFFFFF` background with `#000000` ink, `#1B4D00` primary, `#9A3412` secondary, `2.5dp` strokes, and `56dp+` glove-friendly tap targets for direct sunlight at 3D ranges.

### Material You Dynamic Color
- Optional toggle in Garage Settings (defaults **OFF** so Solarized Field brand identity is unmistakable on cold launch and Play screenshots).

---

## 2. Typography Pairing (`fontFeatureSettings = "tnum"`)
- **Display / Telemetry Headers:** `Chakra Petch` (`SemiBold` / `Bold`) — technical faceted geometry evoking bow sights, machined arrow components, and chronograph readouts.
- **Body / Tabular Readouts:** `Inter` variable font with `fontFeatureSettings = "tnum"` applied across all numerical readouts (`%FOC`, grain weight, KE, momentum, spine deflection, yardage ticks, group CEP radius, sight clicks).
- **150% Font Scale Resilience:** All telemetry cards use `Modifier.widthIn` / `heightIn(min = 48.dp)` and responsive wrapping (`FlowRow` / scrollable containers) so `1.5x` accessibility scaling never clips labels.

---

## 3. Signature Interactive Compose `Canvas` Controls & Haptics
1. **`ArrowBalanceBeamCanvas`**: Live physical arrow balance beam displaying shaft spine bend deflection, broadhead-to-nock mass distribution, geometric midpoint `(L/2)` vs true center-of-mass fulcrum triangle, `%FOC` zone bar (`<8%`, `8–12%`, `12–18%`, `>18%`), and spring-animated shifts with `HapticFeedbackType.TextHandleMove` when point/insert grains change.
2. **`TargetFacePlotCanvas`**: Pan/zoom (`detectTransformGestures`) WA 10-ring, NFAA 5-Spot, and 3-Ring Vegas target canvas with tap-to-plot impacts, accessible D-pad nudge controls, live **Caliper Group-Radius Ring** (CEP 50% + Extreme Spread), and **Virtual Sight-Click Crosshair Shift** showing windage/elevation clicks to center.
3. **`SightTapeScaleCanvas`**: Scrollable 1:1 calibrated vertical ballistic tape preview with 1-yard/1-meter tick marks and a side-by-side **50mm / 2-inch physical verification ruler**.

---

## 4. Native Android Superpowers
1. **DPI-Calibrated 1:1 Android `PrintManager` Sight-Tape PDF Generator**: Uses `PrintedPdfDocument` at strict 72 DPI (`1 in = 72 pt`, `1 mm = 2.83465 pt`) with a printed 50mm + 2.00in calibration ruler check box so users verify 0% printer scale distortion before cutting physical sight tapes.
2. **Jetpack Glance Home Screen Widget (`NockTuneRigWidget`)**: Displays active Bow Rig, Total Arrow Weight (gr), `%FOC`, Spine Match status, and 20/40/60yd sight marks.
3. **Quick Settings Tile (`OutdoorContrastTileService`) & App Shortcuts (`shortcuts.xml`)**: One-tap Outdoor High-Contrast Sun Mode toggle and direct jumps to Arrow Lab, Target Plotter, and Sight Studio.
