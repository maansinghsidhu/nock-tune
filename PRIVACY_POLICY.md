# Privacy Policy — NockTune

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**Address:** 89 Queens Head Road, Birmingham, UK

## 1. Offline-First Local Storage
NockTune stores your bow setups, arrow builds, target sessions, and calibration preferences locally on your device using Android Room and DataStore. You can use the core calculator, target plotter, and sight-tape generator with zero account creation and zero internet access.

## 2. Zero Ads & Zero Tracking SDKs
NockTune contains no third-party advertising networks and no behavioral analytics trackers.

## 3. Optional Cloud Sync & AI Paper-Tune Coach
- **Optional Google Sign-In & Cloud Firestore Sync:** Only if you explicitly sign in with Google inside the Garage screen does NockTune authenticate via Firebase Auth (tenant `nock-tune-cyh9o`) and back up your bow setups, arrow builds, and target sessions to your private `/users/{uid}/` Cloud Firestore document (`nock-tune` database).
- **AI Paper-Tune Coach:** When you submit a target or paper-tear photo via the zero-permission Android Photo Picker, the image is sent solely to Firebase AI Logic (`gemini-2.5-flash`) to generate mechanical bow tuning guidance. When offline, NockTune uses its on-device ballistic rule engine.

## 4. Google Play Billing
In-app subscriptions and lifetime unlocks are processed securely by Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`). Northfield Software LTD never receives or stores your payment card details.

## 5. Data Deletion
You may delete local builds and sessions at any time inside the app, export/import your JSON backups, or contact `support@northfieldsoftware.co.uk` to request deletion of optional cloud backup records.
