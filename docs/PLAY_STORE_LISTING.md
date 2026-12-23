# Unrush — Google Play Store Listing & Closed Testing Kit

## App Identity
- **App Name:** `Unrush` (max 30 chars)
- **Package ID:** `com.peerloomlabs.unrush`
- **Category:** Health & Fitness (or Productivity)
- **Developer:** Peerloom Labs
- **Default Language:** `English (United Kingdom) – en-GB`
- **Contact Email:** `peerloomlabs@gmail.com`
- **Privacy Policy URL:** `https://github.com/leomoon85/MindfulMomentum/blob/main/PRIVACY_POLICY.md`

## Short Description (79 / 80 chars)
```
Build calm habits, pause before scrolling, and track trends—100% on your phone.
```

## Full Description
```
Unrush helps you build habits you choose, understand your own phone-use patterns, and make social-media time more intentional.

Everything stays 100% on your phone—no accounts, no cloud servers, no ads, and no tracking.

WHAT YOU CAN DO
• Personal goals & small tasks: Break broad goals into manageable daily steps like walking 15 minutes, keeping a regular bedtime, or taking screen breaks.
• Rest days without guilt: Missed days never erase your progress or reset streaks to zero.
• Mindful Unlocks: Add an optional, brief breathing pause before opening selected social apps. You choose whether to close the app, pick an offline activity, or continue.
• Optional Star rewards: Earn Stars free by completing small tasks and weekly reflections. Keep it Earn-Only, or use optional Star unlocks with a self-set monthly cap.
• Personal Baseline: See your screen time, phone checks, and late-night use compared only against your own usual patterns—never a generic "normal" or score.
• Quiet reminders: Gentle notifications that respect your time windows and automatically soften after skipped tasks.
• Weekly Reflection: Brief, optional mood/stress check-ins and 3 short reflection prompts.
• Research Corner: Plain-language summaries clearly tagging Established, Emerging, and Preliminary findings.

PRIVACY BY DESIGN
• Zero servers: Unrush does not even request the Android INTERNET permission.
• No login required, no ads, no third-party analytics SDKs.
• Optional local JSON backup export so you always own your data.

IMPORTANT NOTE
Unrush supports everyday wellbeing and habit building. It does not diagnose addiction, provide medical advice, or claim to measure or reverse biological age. Early epigenetics research is included strictly for learning and is never used to set goals, labels, or app limits.
```

## Closed Testing Release Notes (`1.0.0`, `versionCode 1`)
```
<en-GB>
First closed-testing release of Unrush (com.peerloomlabs.unrush):
• Personal goals, small tasks, and guilt-free rest days
• Optional Mindful Unlock breathing pause for selected social apps (with opt-in Accessibility Service)
• Star rewards (earn free via tasks; local ledger with optional monthly cap)
• On-device Personal Baseline summaries via optional Usage Access
• Quiet local reminders, Weekly Reflection, and offline Research Corner
• Zero servers, zero ads, no INTERNET permission
</en-GB>
```

## Google Play Data Safety Form (Exact Answers)
- **Does your app collect or share any of the required user data types?** → **No**
- **Reason:** App has no backend server and does not declare `android.permission.INTERNET`. All data stays locally on the user's device.

## Google Play Accessibility Service Declaration (Prominent Disclosure)
- **Service:** `com.peerloomlabs.unrush.service.MindfulAccessibilityService`
- **Is this an Accessibility tool (`isAccessibilityTool`)?** → **No**
- **Functionality:** Digital Wellbeing / Mindful App Pause (optional, user-enabled).
- **Exact Disclosure Text:**
  > Unrush uses the Android AccessibilityService API only to detect which app you open so it can show your optional breathing pause screen before selected social apps. `canRetrieveWindowContent` is set to `false`—Unrush cannot read screen text, messages, passwords, or personal content, and no data ever leaves your device.

## App Access / Testing Credentials
- **All functionality is available without login or special access.** No test account required.
