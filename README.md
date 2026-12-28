# NockTune — Offline Archery FOC, Spine Tuner, 1:1 Sight Tape & Target Plotter

**NockTune** (`com.northfield.nocktune`) is a bespoke, offline-first Android archery ballistics and tuning workbench built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, Android `PrintManager`, Google Play Billing v8, and Firebase AI Logic (`gemini-2.5-flash`).

## Core Capabilities
- **Arrow FOC & Dynamic Spine Lab**: Exact `%FOC = 100 * ((BalancePoint - L/2) / L)`, total arrow grain mass, `KE = mv^2 / 450240`, momentum, dynamic spine match (`Stiff` / `Optimal` / `Weak`), and an interactive Compose `Canvas` Arrow Balance Beam.
- **Interactive Target-Face Pan/Zoom Plotter**: Tap-to-plot and reticle-nudge scoring on WA 10-Ring, NFAA 5-Spot, and 3-Ring Vegas faces with live caliper group-radius ring, CEP 50%, extreme spread, and virtual sight-click corrections.
- **Scale-Locked 1:1 Sight Tape Studio**: Quadratic 2-pin ballistic sight tape interpolation (`20 yd` & `60 yd` anchors to `100 yd`, or metric `18 m`–`90 m`) with a **72-DPI `PrintManager` PDF generator** featuring a 50 mm / 2.00 in physical verification ruler.
- **AI Paper-Tune & Broadhead Coach (Pro)**: Uses zero-permission Android Photo Picker and Firebase AI Logic (`gemini-2.5-flash`) with deterministic offline fallback for rest, nock, and cam-lean guidance.
- **Native Android Extras**: Outdoor High-Contrast Sun Mode Quick Settings Tile, Jetpack Glance Home Screen Rig Card Widget, and App Shortcuts.

## Privacy & Offline-First Guarantee
- Core ballistics, target plotting, and local Room/CSV/JSON storage work 100% offline with zero mandatory sign-up and zero ads.
- See [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

## Build From Source
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
