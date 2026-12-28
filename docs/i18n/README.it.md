# NockTune — Balistica Frecce FOC, Spine Tuner, Nastro Mirino 1:1 & Plotter Bersaglio Offline

**NockTune** (`com.northfield.nocktune`) è un banco di balistica e messa a punto per tiro con l'arco offline-first per Android, sviluppato con Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, Android `PrintManager`, Google Play Billing v8 e Firebase AI Logic (`gemini-2.5-flash`).

## Funzionalità Principali
- **Lab FOC & Spine Dinamico**: calcolo esatto `%FOC = 100 * ((BalancePoint - L/2) / L)`, massa totale in grani, `KE = mv^2 / 450240`, quantità di moto, corrispondenza spine dinamico (`Rigido` / `Ottimale` / `Morbido`) e un bilanciere interattivo `Canvas` Compose.
- **Plotter Interattivo Bersaglio Pan/Zoom**: inserimento con tocco e regolazione fine del reticolo su bersagli WA 10 Anelli, NFAA 5-Spot e Vegas 3 Anelli con anello raggio medio dal vivo, CEP 50%, dispersione massima e correzioni virtuali in clic del mirino.
- **Studio Nastro Mirino in Scala 1:1**: interpolazione balistica quadratica a 2 pin (ancore `20 yd` e `60 yd` fino a `100 yd`, o metrica `18 m`–`90 m`) con generatore **PDF `PrintManager` a 72 DPI** dotato di righello di verifica fisica 50 mm / 2,00 in.
- **Coach AI Paper-Tune & Lame (Pro)**: utilizza Android Photo Picker senza permessi e Firebase AI Logic (`gemini-2.5-flash`) con fallback deterministico offline per regolazioni di rest, cocca e cam lean.
- **Extra Android Nativi**: Riquadro Impostazioni Rapide Modalità Sole Alto Contrasto, Widget Schermata Home Jetpack Glance e Scorciatoie App.

## Garanzia Privacy & Offline-First
- Balistica di base, plotter bersaglio e archiviazione locale Room/CSV/JSON funzionano al 100% offline senza registrazione obbligatoria e senza pubblicità.
- Consulta [PRIVACY_POLICY.md](../../PRIVACY_POLICY.md) o [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md).

## Compilazione da Sorgente
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```