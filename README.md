# Unrush *(formerly Mindful Momentum)*

Unrush helps people build habits they choose, understand their phone-use patterns, and make social-media time more intentional. It supports everyday wellbeing—it does not diagnose addiction, label users against a generic "normal," or claim to reverse biological age.

**Zero-Server, On-Device First:** All goals, tasks, Stars, screen-use baselines, and reflections stay **100% on the user's phone**—no backend server, no login, no ads, and no cloud tracking.

## Documentation

- [Research & Literature Review](docs/LITERATURE_REVIEW.md) — Verified synthesis of the 10 cited IEEE/psychiatric/epigenetic papers, complementary HCI & habit-formation evidence, an evidence-to-feature mapping matrix, and v1 ethical guardrails.
- [v1 Product Spec & Screen Map](docs/V1_PRODUCT_SPEC.md) — Information architecture, Mermaid screen map, exact *Mindful Unlock* & rest-day microcopy, *Research Corner* evidence badge system, **Star System** & ethical monetization options, and research-aligned success metrics.
- [Design Language Specification](docs/DESIGN_LANGUAGE.md) — *"Still Water, Gentle Choice"* UI system grounded in IEEE/HCI papers, WCAG 2.2 accessibility, Light/Wind-Down Dark hex tokens, typography, breathing motion curves, component specs, and an anti-dark-pattern checklist.

## Build & Run (Production-Ready Android v1)

```powershell
cd l:\projectz\mindful-momentum
.\gradlew.bat :app:assembleDebug
```

- **Package:** `com.mindfulmomentum.app` (debug suffix `.debug`)
- **Zero-Server Guarantee:** `AndroidManifest.xml` intentionally omits `android.permission.INTERNET`
- **Stack:** Kotlin 2.0.21 · Jetpack Compose (Material 3) · Room 2.6.1 · WorkManager 2.9.1 · `UsageStatsManager` · `kotlinx.serialization` local JSON backup

## Planned v1 Scope (Implemented)

- Goal creation & flexible small tasks (rest days, no punitive streak resets)
- Quiet, user-controlled task reminders
- User-set social-app unlock rules (*Mindful Unlocks*)
- Screen-use & unlock pattern summaries against a **Personal Baseline**
- Weekly reflection & optional mood/stress check-ins
- Plain-language **Research Corner** (with evidence-strength badges)

*Next phase:* Optional buddy goals and Phone-Away focus/bedtime sessions.
