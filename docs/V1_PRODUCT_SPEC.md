# Unrush *(formerly Mindful Momentum)* — v1 Product Spec & Screen Map

> **Product Principle:** Mindful Momentum helps users build habits they choose, notice their own phone-use patterns, and make social-media time more intentional. Every feature must preserve **user agency**, avoid **diagnostic or shaming language**, and minimize unnecessary time spent *inside* the app.
>
> **Companion Document:** [Research & Literature Review](LITERATURE_REVIEW.md)

---

## 1. v1 Scope, Architecture & Phasing

### Core Architecture Rule: Zero Servers · 100% On-Device
Mindful Momentum runs **entirely on the user's phone** with **no backend server, no account/login, no cloud database, and no third-party analytics SDKs**.

| Capability | On-Device Implementation (Android v1) | Zero-Server Trade-Off / Note |
|---|---|---|
| **Goals, Tasks, Reflections & Stars** | Local `Room` (SQLite) + `DataStore` preferences | Instant, private, works 100% offline. |
| **Screen Time, Unlocks & Late-Night Use** | Android `UsageStatsManager` (computed locally against rolling 14/30-day baseline) | Raw phone-use history never leaves the device. |
| **Quiet Reminders** | Local `AlarmManager` / `WorkManager` | No FCM push server required; respects OS Do Not Disturb. |
| **Mindful Unlocks** | Opt-in foreground-app check + local breathing-pause overlay *(explicit Play Store permission disclosure)* | Works completely offline with zero network latency. |
| **Research Corner** | Bundled static offline JSON/Markdown inside the app | Updated cleanly via normal app releases; zero tracking. |
| **Backup & Export** | Local JSON/CSV export & import via OS file picker (`Storage Access Framework`) | User owns the backup file; no app-operated cloud. |
| **Optional Paid Stars (`1 Star = ₹10`) & Plus** | Direct on-device **Google Play Billing** (`queryPurchasesAsync` for restore/reinstall) | No custom server needed. Note: the *local* monthly paid-Star cap is self-regulation (clearing app data resets the local ledger). |
| **Phase 2 Buddy Goals** | Serverless sharing via **OS Share Sheet / QR code / weekly progress card** (WhatsApp, SMS, etc.) | No central social server or user graph to maintain or expose. |

### In Scope for v1 (MVP)
- **Personal Goal & Small-Task Builder** (flexible edits, rest days, non-punitive consistency)
- **Quiet Reminders** (user-chosen time windows, frequency caps, instant mute/skip)
- **Mindful Unlocks** (optional brief pause before selected social apps + optional task-earned unlock rules)
- **Personal Baseline & Screen-Use Summary** (screen time, unlocks/checks, late-night use vs. the user's own rolling baseline)
- **Weekly Reflection** (brief optional mood/stress check-in + 1 gentle adjustment prompt)
- **Research Corner** (plain-language explainers with **Established / Emerging / Preliminary** evidence badges)
- **Local-First Privacy Controls** (export/delete local data, zero servers, no account required)

### Phase 2 (Next After v1)
- **Buddy Goals** (opt-in 1:1 or small-group shared goals and encouragement; no public leaderboard)
- **Phone-Away Mode** (focus & bedtime sessions with essential-app/call allowlist and offline "cheer list" alternatives)
- **Optional Wearable Context** (sleep/activity trends paired with personal baseline, strictly non-clinical)

### Explicitly Out of Scope (Never)
- Addiction diagnoses, severity scores, or risk stratification
- Comparing users to a generic population "normal" or leaderboard rank
- Claims of reversing biological age or using DNA/epigenetics to set app limits, labels, or goals
- Punitive streak resets to `0` on missed days or paid "streak freezes"

---

## 2. Information Architecture & Screen Map

**Navigation:** 4 calm bottom-navigation tabs + 1 top-right shortcut to **Research Corner / Settings** (no notification badges, no infinite feeds, no autoplay).

```mermaid
flowchart TD
    O["Onboarding (3 quick steps, skippable)"] --> H["Tab 1: Today"]

    subgraph NAV["Primary Bottom Navigation"]
        H["Tab 1: Today"]
        G["Tab 2: Goals & Rules"]
        P["Tab 3: Patterns"]
        R["Tab 4: Reflect"]
    end

    H --> RC["Research Corner (modal/sheet)"]
    H --> ST["Settings & Privacy"]
    H --> MU["Mindful Unlock Interstitial (triggered over selected social app)"]

    G --> GE["Create / Edit Goal & Small Task"]
    G --> UR["Social-App Unlock Rule Editor"]
    G --> QR["Quiet Reminders Editor"]

    P --> PB["Metric Detail vs. Personal Baseline"]

    R --> WR["Weekly Reflection Flow (3 prompts)"]
    R --> MO["Optional Mood & Stress Check-in"]

    RC --> EA["Plain-Language Article + Evidence Badge"]
```

### Screen-by-Screen Spec

| Screen | Purpose | Key Components | Max Time Target |
|---|---|---|---|
| **Onboarding (3 steps)** | Establish intent without overwhelm | 1. Pick 1 starting goal (or write custom)<br>2. Choose 1 tiny task + optional quiet reminder window<br>3. Optionally pick 1–3 social apps for *Mindful Unlocks* (can skip) | < 60 sec |
| **Tab 1: Today** | Calm home for today's choices | Today's small tasks (tap to complete / "Rest day"), optional earned-time balance (if enabled), 1-line non-judgmental baseline note (e.g., *"2 fewer late-night checks than your usual"*), quick button to **Research Corner** | < 15 sec |
| **Tab 2: Goals & Rules** | Control goals, tasks, rewards, and reminders | Active goals (edit, pause, rest day, archive), **Social-App Rules** toggle per app, **Reward Type** picker (earned app minutes / focus session / non-screen reward), **Quiet Reminders** caps | < 45 sec |
| **Tab 3: Patterns** | Understand personal trends without scoring | Rolling 14/30-day **Personal Baseline** cards: *Total Screen Time*, *Phone Checks (Unlocks)*, *Late-Night Use*, *Tasks Completed*, *Optional Mood/Stress*. Plain-language trend arrows (`↓ below your usual`, `~ near your usual`, `↑ above your usual`). | < 30 sec |
| **Tab 4: Reflect** | CBT-informed self-monitoring | 1 optional mood/stress check-in (`Calm / Okay / Stretched / Tired`), Weekly Reflection card (3 short prompts), past reflections timeline | < 90 sec |
| **Mindful Unlock Interstitial** | Brief intentional pause before opening a selected app | Gentle breathing ring / 3–5 sec pause, headline question, prominent **One-Tap Dismiss** primary button, **Continue** secondary button, **Try Something Else** chip (user's offline/non-screen list) | 3–8 sec |
| **Research Corner** | Transparent science education | Category filters (*Habits*, *Phone Use*, *Mindfulness & CBT*, *Epigenetics & DNA*), **Evidence Strength Badge** on every card, *"What this means for this app"* box | User-paced |
| **Settings & Privacy** | Full user control & monetization | Pause all rules for X hours/days, Export/Delete local data, Manage notifications, Accessibility & reduced-motion toggle, **Mindful Momentum Plus** (ethical upgrade page) | User-paced |

---

## 3. Exact Microcopy Library

### 3.1 Mindful Unlock Interstitial (Core Variations)

Research basis (*one sec* PNAS/CHI studies): the **one-tap dismiss option** and **brief delay** do the heavy lifting—never static warning text or guilt.

#### Standard Pause (default)
- **Headline:** `Did you mean to open {AppName}?`
- **Subline (optional, rotates gently):**
  - `Take one slow breath before you decide.`
  - `Just checking in—is this what you want right now?`
  - `A quick pause gives you the choice.`
- **Primary Button (accent, prominent):** `Close {AppName}`
- **Secondary Button (calm, clear—never hidden):** `Open for {X} min` *(or `Continue` if no timer rule is set)*
- **Tertiary Text Link / Chip:** `Pick another activity` *(opens user's non-screen list, e.g., 5-min walk, water, stretch, music)*

#### Earned-Time / Star Mode (when user enables Stars for app unlocks)
- **When Stars are available (earned via tasks or purchased):**
  - **Headline:** `Spend 1 Star to open {AppName} for {20} min?`
  - **Subline:** `You have {N} Stars earned from your tasks. (1 Star = ₹10 value · pause is always free.)`
  - **Primary Button (accent, prominent):** `Close {AppName}` *(free)*
  - **Secondary Button:** `Use 1 Star ({20} min)`
  - **Tertiary Text Link / Chip:** `Pick another activity` *(free non-screen list)*
- **When Star balance is `0`:**
  - **Headline:** `You have 0 Stars right now.`
  - **Subline:** `Complete one small task to earn a Star free, wait for a calmer moment, or buy 1 Star (₹10) if you truly want to open {AppName}.`
  - **Primary Button:** `Pick a small task (free)`
  - **Secondary Button:** `Get 1 Star (₹10)` *(hidden automatically if user hits their monthly spend cap)*
  - **Tertiary Text Link:** `Open once anyway` *(optional autonomy toggle in Settings; defaults to ON)*

#### Late-Night Check-In (optional, user-configured bedtime window)
- **Headline:** `It's inside your wind-down window.`
- **Subline:** `Want to head back to rest, or open {AppName} briefly?`
- **Primary Button:** `Put phone down`
- **Secondary Button:** `Open briefly`

#### Copy Guardrails (Do / Don't)
| Do Say | Don't Say |
|---|---|
| `"Did you mean to open Instagram?"` | `"Are you sure you want to waste time?"` |
| `"2 fewer late-night checks than your usual."` | `"Your addiction score improved!"` |
| `"Rest days keep momentum steady."` | `"You broke your streak! Back to day 0."` |
| `"Want to adjust this task to feel smaller?"` | `"You failed your goal 3 times."` |
| `"Early research—not a personal risk test."` | `"Scrolling is damaging your DNA."` |

---

### 3.2 Rest Days & Non-Punitive Progress Microcopy
- **Rest Day Button Label:** `Take a rest day`
- **Confirmation Toast:** `Rest day saved. Missed days never erase your progress.`
- **After a Missed Day:** `Welcome back. Ready to pick up where you left off—or make today's task smaller?`
  - Actions: `Keep as is` · `Make it smaller` · `Skip today`
- **Consistency Label (replaces "Streak"):** `Active 5 of the last 7 days` / `14 total completions this month`

### 3.3 Weekly Reflection Prompts (3 optional, lightweight cards)
1. **Notice:** `Looking at your week, what made it easiest to follow through on your small tasks?`
2. **Pause:** `When you opened social apps without meaning to, what was usually going on (boredom, stress, habit, waiting)?` *(selectable tags + optional note)*
3. **Adjust:** `Want to keep your plan as is, make one task smaller, or swap a reward for next week?`

### 3.4 Quiet Reminder Examples
- **Standard:** `Time for your small step: "{TaskName}" — or tap to take a rest day.`
- **After 2 Skips (auto-softens, never nags):** `We've paused reminders for "{TaskName}" so we don't crowd your day. Want to adjust the time?`

---

## 4. Research Corner — Evidence Badge System

Every article card in the **Research Corner** displays **one primary badge** and a compact **"What this means in Mindful Momentum"** footer so users can clearly tell established science apart from early findings.

| Badge Label | Visual Style (Calm, Non-Alarmist) | Plain-Language Definition Shown on Tap | Example Topics in v1 |
|---|---|---|---|
| **Established Evidence** | Deep sage / teal pill (`● Established`) | Supported by multiple well-designed studies, systematic reviews, or repeated real-world findings. Still doesn't guarantee the exact same result for every person. | Habit automaticity & missed days (*Lally et al.*); CBT & mindfulness skill-building principles; Notification fatigue & cognitive load |
| **Emerging Evidence** | Soft slate-blue pill (`◐ Emerging`) | Promising findings from growing studies (often newer apps, short trials, or specific age groups). Helpful for design ideas, while long-term outcomes are still being studied. | Brief pause / intentional friction prompts (*one sec* PNAS/CHI); Physical/digital phone-away sessions (*MBox* 2026); Buddy/social accountability dynamics (*Sharma et al.* 2025) |
| **Preliminary / Exploratory** | Warm muted amber pill (`○ Preliminary`) | Early or small-sample associations with mixed results. Does **not** prove cause and effect and cannot be used to score, diagnose, or predict an individual's outcome. | DNA methylation & epigenetic associations with problematic digital use (*Epigenomes* 2026); Passive unlock-pattern correlations with student mood (*MOBILESoft* 2025) |

### Required Article Template (Research Corner)
1. **Plain-language headline** (max 10 words)
2. **Evidence Badge** (`Established` / `Emerging` / `Preliminary`) + publication year & study type (e.g., *Systematic review*, *Field experiment*, *Exploratory meta-analysis*)
3. **What researchers looked at** (2–3 sentences, jargon-free)
4. **What remains uncertain / limits** (1–2 sentences—mandatory!)
5. **What this means in Mindful Momentum** (1 sentence tying directly to an app rule or explaining why the app *doesn't* use it as an input)
   - *Required Epigenetics Footer:* `DNA and epigenetics research is included purely for learning. Mindful Momentum never uses biological claims to label you, set goals, or restrict apps.`

---

## 5. Ethical Monetization Options

Because digital wellbeing apps serve people trying to reduce compulsive engagement, **monetization must never exploit anxiety, scarcity, or attention.** Below are the recommended options, ranked from most aligned to optional expansion.

### Recommended Pricing Model: "Calm Freemium" (Core Free Forever + One-Time or Annual Plus)

| Tier | Price (Suggested Bands) | What's Included | Why It's Ethical |
|---|---|---|---|
| **Free (Core Forever)** | **\$0** | Unlimited personal goals & small tasks · Rest days & non-punitive tracking · Quiet reminders · *Mindful Unlocks* for up to **3 selected apps** · Last 14-day **Personal Baseline** · Weekly Reflection · Full **Research Corner** (always free—never paywall science!) | Everything needed to actually benefit from the app and protect wellbeing stays free. |
| **Mindful Momentum Plus** | **\$3.99/mo** · **\$24.99/yr** · or **\$49.99 one-time** *(localized pricing, e.g., PPP-adjusted for India)* | Unlimited *Mindful Unlock* app rules · Full 90-day & 1-year **Personal Baseline** trends · Exportable CSV/PDF personal reflections · Phase 2 **Buddy Circles** (up to 5 trusted buddies per group; 1 free buddy stays free) · Phase 2 **Phone-Away Schedules** & curated offline "cheer list" packs · Calm visual themes & custom breathing prompts | Charges for convenience, depth, and customization—never for basic agency, removing guilt, or "saving" a broken streak. |
| **Household / Family Plan** | **\$39.99/yr** (up to 5 accounts) | Shared Plus access for families with **collaborative agreements** (no spyware/secret monitoring), inspired by *Ajayi et al. (SERA 2025)*. | Directly addresses parent–child friction with a respectful, collaborative model. |

### Additional / Alternative Revenue Channels to Consider
1. **The "Star System" (Earn Free With Tasks · Optional 1 Star = ₹10)** *(Recommended India-Friendly Hybrid)*
   Instead of raw ₹1 UPI prompts on every app open (which add OTP/PIN latency and violate typical Play Store minimums), **Stars** unify **positive task reinforcement**, **tangible unlock friction**, and **simple Play Store-compatible monetization**:
   - **How users earn Stars (free, primary path):**
     - Complete a user-set small task (e.g., 15-min walk, phone-away before bed) → **+1 Star**
     - Complete a Weekly Reflection → **+1 Star**
     - Take a planned Rest Day → Stars **never expire or drop** (no penalty, no subtraction)
   - **How users can spend Stars (100% user-chosen):**
     - Unlock a selected social app for `{15–20} min` (or user-defined duration)
     - Unlock calm app themes or custom breathing prompts
     - Save toward a **personal non-screen reward** (e.g., *"10 Stars = treat myself to coffee / movie"*)
   - **Optional Paid Top-Up (Clean Google Play India Tier):**
     - **`1 Star = ₹10`** (matches Play Store India's practical ₹10 minimum IAP tier with zero per-open banking friction)
     - Optional small bundle: `5 Stars = ₹49` (for convenience only—**no manipulative "BEST VALUE! 90% OFF!" urgency banners**)
   - **Built-In Behavioral Value:** Seeing *"1 Star = ₹10 or one 15-min walk"* creates honest, concrete deliberation—without shaming the user.
   - **Mandatory Ethical Safeguards (Keep It Non-Predatory):**
     - **Hard Monthly Purchase Cap:** Default cap of **10 paid Stars/month (₹100)**—users can lower it (even to **₹0** / Earn-Only mode) anytime. Once hit, no more purchases until next month so the app never profits indefinitely from a tough week.
     - **Fixed, Transparent Value:** No loot boxes, random drops, bonus multipliers, or expiring urgency timers.
     - **Always Keep Free Escape Hatches:** `Close {AppName}`, `Complete a small task`, `Rest day`, and `Research Corner` are always free.
     - **Optional Autonomy Override:** Users can keep `Open once anyway` enabled in Settings so they never feel trapped during an urgent need.
     - **No Mixing With Health Labels:** Stars represent *intentional choices/rewards*, never a clinical score or moral grade.
2. **Pay-What-You-Can / Supporter Tip Jar (Early Launch Option)**
   - Optional \$2 / \$5 / \$10 supporter unlocks for cosmetic calm themes and an early-supporter badge. Zero pressure, great for building trust with initial users.
3. **Campus / University & Workplace Wellbeing Licenses (B2B2C)**
   - Bulk annual seats offered to universities (student wellbeing centers—aligning with *MOBILESoft 2025*), libraries, or employers as an **opt-in perk** where institutions receive *zero* individual usage data (only aggregate, anonymized adoption counts).
4. **Coach / Therapist Companion Pack (Future)**
   - Optional clinician-friendly **reflection summary PDF** that a user explicitly chooses to export and bring to a session (no clinician backdoor or diagnostic dashboard).

### Hard Monetization Red Lines (Never Do These)
- ❌ **No third-party ads or attention-harvesting ad SDKs** (contradicts the mission of reducing mindless scrolling).
- ❌ **No selling or brokering screen-use, unlock, or mood/stress data.**
- ❌ **No paid "streak freezes," countdown urgency popups, or guilt-driven paywalls** (e.g., *"You're losing control—upgrade now!"*).
- ❌ **No uncapped "pay-per-relapse" Star buying** where the app makes unlimited profit from compulsive opens.
- ❌ **No gambling, loot boxes, random Star multipliers, or expiring purchased Stars.**
- ❌ **No paywalling the Research Corner, privacy exports, or basic rest-day/pause controls.**

---

## 6. v1 Success Metrics (Aligned With Research)

Track privacy-respecting, user-outcome metrics rather than maximizing minutes spent in the app:

| Metric | What It Measures | Healthy Target Direction |
|---|---|---|
| **Mindful Choice Rate** | % of *Mindful Unlock* pauses where user consciously taps `Close` or `Pick another activity` | Higher (without nagging) |
| **Post-Miss Return Rate** | % of users who return within 7 days after a missed task or rest day | Higher (validates non-punitive design) |
| **Goal Adjustment Health** | % of users who customize/resize a task instead of abandoning the app | Higher (validates flexible goals) |
| **Reminder Respect Rate** | % of users keeping Quiet Reminders on (low mute/uninstall rate from fatigue) | Higher |
| **Self-Reported Intentionality** | Optional 1-tap monthly check-in: *"How intentional did your phone use feel this month?"* | Trending calmer / more intentional |
| **Time Inside Mindful Momentum** | Median session duration | **Low** (seconds, not minutes!) |

---

## 7. Ready for Build: Recommended Next Choice

Choose one implementation path for `l:\projectz\mindful-momentum`:
1. **Interactive Web Prototype (React/Vite or single-page HTML/JS):** Fast to preview *Today*, *Mindful Unlock* pause animation, *Personal Baseline* charts, *Weekly Reflection*, and *Research Corner* badges in a browser.
2. **Native Android Starter (Kotlin / Jetpack Compose):** Production path capable of real `UsageStatsManager` screen-use summaries and optional `AccessibilityService`/overlay prototypes for *Mindful Unlocks*.
