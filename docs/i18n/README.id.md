# NockTune — FOC Anak Panah Offline, Spine Tuner, Tape Sight 1:1 &amp; Plotter Target

**NockTune** (`com.northfield.nocktune`) adalah workbench balistik dan penalaan panahan Android offline-first yang dirancang khusus untuk pemanah dan pemburu. Dibangun dengan Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, dan Android PrintManager.

## Fitur Utama

1. **Lab Anak Panah &amp; Beam Keseimbangan (Arrow Lab &amp; Balance Beam)**
   - Masukkan GPI shaft, berat point, insert, vanes, dan nock.
   - Hitung FOC (Center of Front), berat total, kecepatan estimasi (FPS), energi kinetik (KE), momentum, dan GPP secara instan.
   - Visualisasikan titik keseimbangan fisik menggunakan beam keseimbangan langsung.

2. **Plotter Muka Target Interaktif (Target Plotter)**
   - Muka target WA 10-Ring, NFAA 5-Spot, dan Vegas 3-Ring.
   - Fitur zoom, pan, dan penempatan tembakan presisi.
   - Perhitungan CEP 50% (Circular Error Probable), radius rata-rata, sebaran maksimum, dan pergeseran klik sight virtual.

3. **Studio Tape Sight Skala 1:1 (Sight Tape Studio)**
   - Buat tape sight kustom dari tanda pin 20yd hingga 60yd (atau 18m hingga 55m).
   - Cetak PDF PrintManager terkalibrasi DPI 1:1 dengan penggaris kalibrasi fisik (50 mm / 2.00 in).
   - Preset penurunan kecepatan cuaca dingin (Pro).

4. **Garasi, Pelatih AI &amp; Sinkronisasi Cloud**
   - Pelatih AI Paper Tear &amp; Broadhead yang ditenagai oleh Gemini 2.5 Flash atau mesin aturan balistik offline.
   - Fungsionalitas 100% offline; sinkronisasi cloud multi-perangkat opsional dengan Google Sign-In.

## Tech Stack
- **Bahasa:** 100% Kotlin
- **UI:** Jetpack Compose &amp; Material 3 (dengan Material You Dynamic Color &amp; Outdoor High-Contrast Sun Mode)
- **Database:** Room (Lokal offline-first)
- **Widget:** Widget aplikasi Jetpack Glance &amp; Quick Settings Tile
- **Monetisasi:** EntitlementRepository (Tier Gratis vs Pro dengan switcher Pratinjau Offline)

## Lisensi
Proyek ini bersifat open-source di bawah Lisensi MIT.
