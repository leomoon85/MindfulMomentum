# Privacy Policy — Unrush

**Effective date:** December 23, 2026  
**Developer:** Peerloom Labs  
**Package ID:** `com.peerloomlabs.unrush`

## 1. Zero-Server Privacy Guarantee
Unrush is built to run **100% on your device**. The Android application intentionally does **not** request the `android.permission.INTERNET` permission. Because of this:
- We do **not** create user accounts or collect names, emails, or passwords.
- We do **not** operate cloud servers or transmit your data off your phone.
- We do **not** include third-party advertising SDKs or analytics trackers.

## 2. Data Stored Locally on Your Device
All information you create inside Unrush is stored strictly in a local database (`Room`/SQLite) on your device:
- Personal goals, small tasks, and completion/rest-day logs
- Social-app pause rules and Star reward ledger
- Optional mood check-ins and weekly reflection notes
- App preferences (theme, reduced motion, reminder settings, monthly cap)

You can export a local JSON backup or permanently clear all local data at any time in **Settings & Privacy**.

## 3. Optional Android Permissions
- **Usage Access (`PACKAGE_USAGE_STATS`, optional):** Used solely on-device to summarize your screen time, phone unlock counts, and late-night checks against your own rolling baseline. Raw usage data never leaves your phone.
- **Notifications (`POST_NOTIFICATIONS`, optional):** Used solely to display local quiet reminders you turn on.
- **Accessibility Service (`MindfulAccessibilityService`, optional):** Used strictly to detect which app opened (`TYPE_WINDOW_STATE_CHANGED`) so Unrush can display your optional breathing pause before selected social apps. `canRetrieveWindowContent` is set to `false`, meaning Unrush cannot read screen text, messages, passwords, or other on-screen content.

## 4. Health & Non-Diagnostic Disclaimer
Unrush supports everyday wellbeing and habit building. It does **not** diagnose addiction, provide medical or clinical treatment, or make claims about reversing biological age. Research summaries in the **Research Corner** are educational only.

## 5. Contact
For privacy questions or support regarding Unrush, contact Peerloom Labs via the developer contact email listed on the Google Play Store page.
