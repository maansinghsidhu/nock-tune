# NockTune (`nock-tune`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #83 of 150 (Wave 3 · Position #23/30)
- **Package ID:** `com.northfield.nocktune`
- **Google Play Title (`<= 30` chars):** `NockTune: Arrow FOC & Sight`
- **Cluster & Pillar:** `C2` — Endurance Sports, Precision Athletics, Climbing, Cycling & Dive Logs (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **93/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `nock-tune-cyh9o`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `nock-tune`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#nock-tune`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Offline archery FOC, spine tuner, 1:1 sight-tape printer & target plotter.
- **Competitor Gap Verified:** Play Store archery ballistics and sight-tape calculators suffer 1-star reviews for inaccurate drag curves on high-speed bows/unconventional vanes, printer scaling distortion that ruins physical sight tapes, tiny glove-unfriendly buttons, and forced online checks in remote hunting camps.
- **Primary ASO Keyword:** `archery sight tape`
- **Secondary ASO Keywords:** `arrow FOC calculator`, `arrow spine chart`, `archery target group tracker`, `archery sight tape printer`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Interactive Target-Face Pan/Zoom & Scale-Locked Print Studio**
- **Design Archetype:** Solarized Field
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F5F4EE` · Dark Surface: `#121611`
  - Primary Accent: `#65A30D` · Secondary Accent: `#EA580C`
- **Typography Pairing:** Chakra Petch + Inter (tabular numerals) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Target-Face Pan/Zoom Canvas with caliper group-radius ring, virtual sight-click crosshair shift, and live physical Arrow Balance Beam showing FOC shift per grain change
- **Native Android Superpower:** DPI-Calibrated 1:1 Android PrintManager Sight-Tape Generator (with 50mm/2-inch physical calibration ruler check) + Outdoor High-Contrast Mode
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Computes exact Arrow Front-of-Center (%FOC = 100 * ((BalancePoint - L/2) / L)), total arrow grain weight, kinetic energy & momentum (KE = mv^2 / 450240), dynamic spine deflection match vs draw weight/IBO speed/point weight, quadratic 2-pin sight-tape trajectory interpolation (20yd & 60yd calibration anchors to 1-yard tick marks), and polar target-face group CEP/mean-radius dispersion stored in Room (BowSetupEntity, ArrowBuildEntity, TargetSessionEntity).

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline arrow FOC, grain-weight, kinetic energy, and dynamic spine-match calculator with zero login or ads
- Interactive WA/NFAA 5-spot & bullseye target-face tap plotter calculating group diameter, mean radius, and windage/elevation sight clicks
- 1-pin / multi-pin sight-tape calibration preview from 20-yard and 60-yard marks with local text/CSV arrow recipe share
- Glove-friendly high-contrast outdoor field mode with 56dp controls and zero cellular dependency in backcountry camps

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`nocktune_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`nocktune_pro_yearly`): `$34.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`nocktune_pro_lifetime`): `$64.99`
- **Pro Features:**
- AI Paper-Tuning & Broadhead Group Diagnostics via Firebase AI Logic (gemini-2.5-flash) turning target photos into concrete rest/nock-point adjustments
- Multi-bow & arrow-recipe cloud backup across devices via Firebase Auth and Cloud Firestore
- True 1:1 scale-verified printable sight-tape PDF sheet (custom bow/sight housing curvature & yard/meter tick marks with calibration bar)
- Unlimited bow/arrow build comparisons, 3D/field/indoor round scorecards, and cold-weather velocity-drop presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Paper Tune Tear & Target Group Coach (gemini-2.5-flash): inspects a photo of a paper-tuning arrow tear or broadhead/field-point target face to return structured JSON tear direction (nock-high/left/right), rest/cam-lean micro-adjustment guidance, and group bias vector.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`bow_setups`, `arrow_builds`, `target_sessions`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-arrow-foc-spine-calculator.yaml`
- `.maestro/02-target-group-plotter.yaml`
- `.maestro/03-sight-tape-pdf-scale-print.yaml`
