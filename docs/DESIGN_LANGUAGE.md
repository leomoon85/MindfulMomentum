# Unrush *(formerly Mindful Momentum)* — Research-Backed Design Language (`v1.0`)

> **Design North Star:** *"Still Water, Gentle Choice."*  
> Mindful Momentum should look and feel **fundamentally different** from social-media apps engineered to capture attention. Every pixel lowers visual agitation, respects the user's periphery, and makes leaving the app feel just as calm as opening it.
>
> **Companion Docs:** [Research & Literature Review](LITERATURE_REVIEW.md) · [v1 Product Spec & Screen Map](V1_PRODUCT_SPEC.md)

---

## 1. Research Foundation (IEEE & Foundational HCI)

| Principle | Primary Papers & Frameworks | How It Shapes Our UI |
|---|---|---|
| **Low Cognitive Load & Clear Visual Hierarchy** | Lezama-López et al., *"User Interface Design Strategies for Promoting Engagement: A Systematic Literature Review"* — **13th IEEE CONISOFT 2025** (`11369740`), pp. 149–158 | Generous whitespace, 1 primary action per screen, clean sans-serif hierarchy, purposeful (never decorative) micro-interactions. |
| **Center vs. Periphery (Calm Technology)** | Weiser & Brown (1996), *"The Coming Age of Calm Technology"* (Xerox PARC / ACM) | Routine metrics stay quiet in the background; only a user-chosen *Mindful Unlock* or scheduled task gently enters focus, then recedes immediately. |
| **Autonomy & Positive Alternatives** | *"Digital Detox by Design: Evaluating a Lockable Box for Mindful Technology Use"* — **IEEE Pervasive Computing 2026** (`11311709`) | Every boundary screen pairs the pause with inviting offline alternatives ("cheer list" chips) and never locks the user out aggressively. |
| **Intrinsic, Non-Punitive Gamification** | Aigner et al., *"Shinmamoru"* — **IEEE 2026** (`11653314`); Sharma et al., *"Community-Driven Habit Formation"* — **IEEE 2025** (`11019544`) | Warm, non-decaying **Star** badge; zero red failure dots, zero cracked icons, zero countdown timers. |
| **Micro-Behavior Clarity Without Scoring** | Zhao, Xuan et al., *"Unlocking Mental Health"* — **IEEE/ACM MOBILESoft 2025** (`11024500`) | Simple directional trend arrows (`↓`, `~`, `↑`) against the user's own baseline—no gauges, speedometers, or red/green moralizing scores. |
| **Collaborative, Low-Friction Rules** | Ajayi, Jerome, Tang, & Feng, *"Exploring Screen Management Practices"* — **IEEE/ACIS SERA 2025** (`11154604`), pp. 97–104 | Rules look like calm toggles and plain-language cards rather than parental-lock padlocks or warning shields. |
| **Accessible, Sensory-Friendly UI** | **WCAG 2.2 AA/AAA** · Cognitive Load Theory · mHealth UI/UX Reviews | Minimum `16sp` body, `1.5×` line height, `≥ 4.5:1` contrast, never rely on color alone (always pair with icons/text), full `200%` font scaling & reduced-motion support. |

---

## 2. Color System (Light & Wind-Down Dark)

**Rule:** Desaturated, organic tones (*warm stone, soft sage, twilight slate, muted amber*). **Zero neon colors, zero pure `#FFFFFF` harsh glare, zero pure `#000000` harsh contrast, and zero notification-badge red `#FF0000`.**

### 2.1 Light Mode — "Morning Paper" (Default)

| Token | Hex | Role | Contrast Notes |
|---|---|---|---|
| `--bg-canvas` | `#F6F5F1` | App background (warm off-white stone) | Softens eye strain vs. `#FFFFFF` |
| `--bg-surface` | `#FFFFFF` | Elevated cards, sheets, bottom nav | Subtle border separation (no heavy drop shadows) |
| `--bg-surface-muted` | `#ECEAE3` | Secondary pills, input backgrounds, rest-day chips | Tactile, calm distinction |
| `--border-subtle` | `#DDD9CE` | Hairline card borders (`1dp`) | Keeps layout crisp without visual noise |
| `--text-primary` | `#1F2925` | Headlines, body text | **~13.8:1** on `#F6F5F1` (AAA) |
| `--text-secondary` | `#525E58` | Subtitles, metadata, timestamps | **~6.3:1** on `#F6F5F1` (AA+) |
| `--text-tertiary` | `#6D7771` | Disabled labels, footer notes | **~4.5:1** on `#F6F5F1` (AA) |
| `--brand-sage` | `#2F6655` | Primary action (`Close {AppName}`, complete task), active tab | **~6.5:1** with `#FFFFFF` text |
| `--brand-sage-soft` | `#E3EFEA` | Active card tint, `● Established` badge background | Calming, positive confirmation |
| `--accent-star` | `#B07B27` | **Star** icon/balance, `○ Preliminary` badge dot | Warm muted ochre (never casino gold) |
| `--accent-star-soft` | `#F6EFE0` | Star balance chip, `○ Preliminary` badge background | Gentle highlight |
| `--info-slate` | `#3F5E78` | `◐ Emerging` badge, Personal Baseline neutral trend | Calm analytical blue-slate |
| `--info-slate-soft` | `#E7EEF3` | `◐ Emerging` badge background | Low arousal |
| `--rest-clay` | `#7A6352` | Rest-day / paused state (never red!) | Compassionate, non-punitive |
| `--rest-clay-soft` | `#EFE9E4` | Rest-day chip background | Neutral recovery tone |

### 2.2 Dark Mode — "Wind-Down Dusk" (Auto in Bedtime Window)

| Token | Hex | Role |
|---|---|---|
| `--bg-canvas` | `#151B19` | Deep desaturated pine-charcoal (low blue light) |
| `--bg-surface` | `#1E2623` | Cards, sheets, bottom nav |
| `--bg-surface-muted` | `#27312D` | Secondary chips, inputs |
| `--border-subtle` | `#313D38` | Hairline borders |
| `--text-primary` | `#ECEFE9` | Primary text (warm soft white) |
| `--text-secondary` | `#AAB5AF` | Secondary text |
| `--brand-sage` | `#77B39D` | Primary actions (with `#111A16` dark label text) |
| `--brand-sage-soft` | `#233730` | Active tint & `● Established` badge bg |
| `--accent-star` | `#E0B15E` | Star icon & `○ Preliminary` dot |
| `--accent-star-soft` | `#332B1D` | Star pill bg |
| `--info-slate` | `#8EB2CE` | `◐ Emerging` badge & baseline accents |
| `--info-slate-soft` | `#212E38` | `◐ Emerging` bg |
| `--rest-clay` | `#C7AD99` | Rest-day / paused state |

### 2.3 Color-Independence Rule (WCAG 1.4.1)
Every semantic state **always** pairs color with **shape + text**:
- `● Established` (filled circle) · `◐ Emerging` (half circle) · `○ Preliminary` (open circle)
- `↓ Below your usual` · `~ Near your usual` · `↑ Above your usual`
- `✓ Done` · `☾ Rest day` · `★ +1 Star`

---

## 3. Typography System

- **Primary Sans-Serif:** **`Inter`** or platform native (**`Roboto`** / Android `SansSerif`) — tall x-height, unambiguous `I / l / 1`, excellent Devanagari/₹ glyph support (with **`Noto Sans`** fallback for Indian languages).
- **Tabular Numerals:** Enable `font-variant-numeric: tabular-nums` on Star counts, timers, and Personal Baseline numbers so digits never jitter during updates.
- **Line Measure:** Keep body copy between **45–68 characters per line** on large screens.

| Token | Size / Line-Height | Weight | Usage |
|---|---|---|---|
| `Display / Unlock` | `26sp / 34sp` | `600` (SemiBold) | *Mindful Unlock* headline (`Did you mean to open Instagram?`) |
| `Title / Screen` | `22sp / 28sp` | `600` (SemiBold) | Tab headers (`Today`, `Goals & Rules`, `Patterns`, `Reflect`) |
| `Title / Card` | `17sp / 24sp` | `600` (SemiBold) | Goal title, Research Corner headline |
| `Body / Primary` | `16sp / 24sp` (`1.5×`) | `400` (Regular) | Descriptions, reflection prompts, Research Corner body |
| `Body / Compact` | `14sp / 20sp` (`1.43×`) | `400`–`500` | Secondary metadata, baseline captions |
| `Label / Button` | `15sp / 20sp` | `600` (SemiBold) | Primary & secondary buttons (never ALL CAPS—feels shouting) |
| `Label / Badge` | `12sp / 16sp` | `600` (SemiBold) | Evidence badges (`● Established`, `◐ Emerging`, `○ Preliminary`) |

---

## 4. Layout, Spacing, Shape & Elevation

- **Base Grid:** `8dp` spatial grid (with `4dp` micro-adjustments).
- **Screen Horizontal Padding:** `20dp` (mobile) for breathable calm margins.
- **Vertical Rhythm:** `12dp` between related items · `20dp` between cards · `28dp` between sections.
- **Touch Targets:** Minimum **`48 × 48dp`** for every tappable row, toggle, chip, and button.
- **Corner Radius (Soft, Organic — never sharp boxy):**
  - Cards & Sheets: **`20dp`** (top sheets: `28dp`)
  - Buttons: **`16dp`** (or full pill `999dp` on *Mindful Unlock* primary CTA)
  - Chips & Evidence Badges: **`999dp`** (pill)
- **Elevation:** **Flat-first.** Prefer `1dp` `--border-subtle` outlines + tonal surface shifts (`--bg-canvas` → `--bg-surface`) over heavy drop shadows. Reserve soft shadow (`0 4px 20px rgba(31,41,37,0.06)`) only for the bottom nav or *Mindful Unlock* modal card.

---

## 5. Motion & Interaction Choreography

Motion should mimic **calm breathing**, never snappy slot-machine popups or bouncy confetti.

| Interaction | Spec | Easing / Duration |
|---|---|---|
| **Mindful Unlock Breathing Ring** | Gentle expand/contract circle (1 slow breath cycle) | `4000ms` total (`1800ms` inhale · `400ms` hold · `1800ms` exhale), `cubic-bezier(0.37, 0, 0.63, 1)` |
| **Card / Task Complete** | Soft sage fill transition + gentle checkmark stroke draw + optional **single soft haptic tick** | `240ms` ease-out (no confetti bursts!) |
| **Star Earned (`+1 ★`)** | Subtle upward float + fade (`+12dp` → `0dp`) beside balance pill | `320ms` ease-out |
| **Tab / Screen Transitions** | Gentle cross-fade + `8dp` slide | `200ms` ease-out |
| **Reduced Motion (`prefers-reduced-motion` / OS toggle)** | Replaces breathing scale with a calm static ring + subtle opacity fade progress bar | Instant / fade-only |

---

## 6. Key Component Specs

### 6.1 Bottom Navigation Bar (4 Tabs)
- Tabs: **`Today`** · **`Goals`** · **`Patterns`** · **`Reflect`**
- Icons: Simple `2dp`-stroke rounded outline icons (filled tint when active inside a soft `--brand-sage-soft` pill indicator).
- **Hard Rule:** **Zero red unread dots, zero numeric notification badges** on nav tabs.

### 6.2 Task Card (`Today` Tab)
- Left: `28dp` soft rounded checkbox (tap → sage fill + `✓`, `+1 Star`).
- Center: Task title (`17sp`) + 1 short metadata line (e.g., `15 min · Walk more`).
- Right: Subtle `☾ Rest` icon/chip (one tap marks a guilt-free rest day with clay tint—never red).
- Bottom/Inline progress: Plain text `Active 5 of the last 7 days` (never a flame icon or `Day 0` streak!).

### 6.3 Star Balance Pill (Header)
- Compact, calm pill (`--accent-star-soft` bg, `--accent-star` star glyph, tabular number: `★ 4`).
- Tapping opens a tiny **Star Ledger** sheet showing: *Earned from tasks*, *Monthly cap bar (`0 / 10 paid Stars`)*, and a 1-tap toggle for **Earn-Only Mode (₹0 cap)**.

### 6.4 Mindful Unlock Overlay (Signature Screen)
- Full-screen calm canvas (`#151B19` dusk tint or soft `#F6F5F1` sage wash) with **breathing ring centered in top 40%**.
- Headline: `Did you mean to open {AppName}?` (or Star prompt if Star mode enabled).
- Primary full-width pill button (`--brand-sage`): **`Close {AppName}`** (always largest, highest-contrast, easiest thumb reach!).
- Secondary calm button (outlined): **`Open for 20 min`** / **`Use 1 Star (20 min)`**.
- Bottom row of gentle offline chips: `5-min walk` · `Drink water` · `Stretch` · `Pick another`.
- Subtle footer note (only when Star mode is active): `Pause is always free · 1 Star = ₹10 value`.

### 6.5 Personal Baseline Card (`Patterns` Tab)
- Header: Metric name + plain trend pill (`↓ 2 fewer than your usual`).
- Chart: **Minimal soft spark-bar or smooth line** comparing this week (sage) to a **dashed soft horizontal band** representing the user's *own 14/30-day usual range*.
- No population average line, no score badge, no red warning zone.

### 6.6 Research Corner Article Card
- Top row: Single Evidence Badge (`● Established`, `◐ Emerging`, or `○ Preliminary`) + year/study type (`2026 · Exploratory meta-analysis`).
- Title (`17sp` SemiBold) + 2-line plain-language preview.
- Inside reader sheet: mandatory **"What remains uncertain"** callout box + **"What this means in Mindful Momentum"** footer.

---

## 7. Anti-Dark-Pattern UI Checklist (Release Gate)

Before shipping any screen, confirm **every** box is checked:

- [ ] No red notification badges, flames, or cracking/dying streak icons.
- [ ] No confirmshaming copy on dismiss/skip/rest buttons.
- [ ] `Close {AppName}` is at least as prominent as `Continue` / `Use 1 Star`.
- [ ] No infinite scroll, autoplay videos, or pull-to-refresh slot loops.
- [ ] No urgency countdowns, "Limited Time!", or "BEST VALUE" Star banners.
- [ ] All text meets **WCAG AA** (`≥ 4.5:1`) and scales cleanly to `200%`.
- [ ] Every color cue is paired with an icon or text label.
- [ ] Screen works completely offline with zero network calls.
