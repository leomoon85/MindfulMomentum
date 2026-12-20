package com.mindfulmomentum.app.data.local

enum class EvidenceLevel(val badgeLabel: String, val definition: String) {
    ESTABLISHED(
        badgeLabel = "● Established",
        definition = "Supported by multiple well-designed studies, systematic reviews, or repeated real-world findings. Still doesn't guarantee the exact same result for every person."
    ),
    EMERGING(
        badgeLabel = "◐ Emerging",
        definition = "Promising findings from growing studies (often newer apps, short trials, or specific age groups). Helpful for design ideas while long-term outcomes are still maturing."
    ),
    PRELIMINARY(
        badgeLabel = "○ Preliminary",
        definition = "Early or small-sample associations with mixed results. Does not prove cause and effect and cannot be used to score, diagnose, or predict an individual's outcome."
    )
}

data class ResearchArticle(
    val id: String,
    val category: String,
    val title: String,
    val evidenceLevel: EvidenceLevel,
    val citationMeta: String,
    val summary: String,
    val uncertainty: String,
    val appImplication: String,
    val showEpigeneticsFooter: Boolean = false
)

/**
 * Bundled offline inside the app package (Zero-Server Architecture).
 */
object ResearchCatalog {
    val categories = listOf("All", "Habits", "Phone Use", "Mindfulness & CBT", "Epigenetics & DNA")

    val articles = listOf(
        ResearchArticle(
            id = "missed_days_lally",
            category = "Habits",
            title = "Missing a day does not erase a habit",
            evidenceLevel = EvidenceLevel.ESTABLISHED,
            citationMeta = "2010 · Longitudinal habit study (Lally et al., UCL)",
            summary = "Researchers tracked 96 adults building new daily routines over 12 weeks. Habits took a median of 66 days (ranging from 18 to 254 days) to feel automatic—not 21 days. Crucially, missing a single opportunity did not materially weaken habit formation.",
            uncertainty = "Every person and habit complexity varies widely; simpler routines settle faster than demanding ones.",
            appImplication = "Mindful Momentum shows your active days over the past week and protects rest days instead of resetting streaks to zero."
        ),
        ResearchArticle(
            id = "mindful_friction_one_sec",
            category = "Phone Use",
            title = "A brief pause reduces automatic social-app opens",
            evidenceLevel = EvidenceLevel.EMERGING,
            citationMeta = "2023 · Field experiment & CHI analyses (one sec, Grüning et al.)",
            summary = "Adding a short breathing pause and an easy dismiss button before opening target social apps cut actual app openings by 57% over 6 weeks. The clear option to close the app and the short delay mattered more than static warning messages.",
            uncertainty = "Effects can vary over longer periods and depend on users willingly choosing which apps to pause.",
            appImplication = "Mindful Unlocks place a calm 3–5 second breath pause with a prominent 'Close' button in front of apps you pick."
        ),
        ResearchArticle(
            id = "detox_by_design_mbox",
            category = "Phone Use",
            title = "Boundaries work better with offline alternatives",
            evidenceLevel = EvidenceLevel.EMERGING,
            citationMeta = "2026 · IEEE Pervasive Computing (Mindful Box study)",
            summary = "Designed with input from therapists, a lockable phone box paired with gentle wake-up routines and offline 'cheer lists' reduced average daily screen time (p = 0.016) over one week while preserving user autonomy.",
            uncertainty = "This was a short, 1-week hardware-assisted evaluation with a small group; longer software-only outcomes are still being studied.",
            appImplication = "Every unlock pause offers quick non-screen alternatives you can customize (walk, water, stretch, read)."
        ),
        ResearchArticle(
            id = "unlocking_mental_health",
            category = "Phone Use",
            title = "Unlock patterns carry context beyond total minutes",
            evidenceLevel = EvidenceLevel.PRELIMINARY,
            citationMeta = "2025 · IEEE/ACM MOBILESoft (Zhao, Xuan et al.)",
            summary = "A multi-year mobile sensing study of college students found that how and when phones are unlocked carries early signals related to wellbeing, with differences across groups.",
            uncertainty = "Signals are correlational across populations—not a clinical test and not accurate as an individual diagnosis.",
            appImplication = "Patterns tab tracks unlock counts and late-night checks strictly against your own rolling baseline—never a generic 'normal'."
        ),
        ResearchArticle(
            id = "cbt_strategies_nagata",
            category = "Mindfulness & CBT",
            title = "Practical strategies beat rigid bans or scare tactics",
            evidenceLevel = EvidenceLevel.ESTABLISHED,
            citationMeta = "2025 · Current Psychiatry Reports (Nagata et al.) & IJERPH meta-analysis",
            summary = "Recent reviews of digital-wellbeing interventions note that teaching cognitive and behavioral skills—such as self-monitoring, mindfulness, and self-compassion—supports wellbeing more reliably than strict bans or fear messaging.",
            uncertainty = "The 2025 IJERPH meta-analysis pooled 9 studies (mostly adolescents in clinical or school settings); everyday adult results are still developing.",
            appImplication = "Weekly Reflection offers 3 gentle, optional prompts to notice triggers and resize tasks without clinical scoring."
        ),
        ResearchArticle(
            id = "community_habit_dynamics",
            category = "Habits",
            title = "Supportive social dynamics help—without public rankings",
            evidenceLevel = EvidenceLevel.EMERGING,
            citationMeta = "2025 · IEEE Conference (Sharma et al.) & IEEE/ACIS SERA (Ajayi et al.)",
            summary = "Collaborative goals and gentle accountability can reinforce intrinsic motivation, whereas heavy top-down monitoring creates friction. Opt-in encouragement works better than rigid policing.",
            uncertainty = "Public leaderboards can backfire through comparison pressure, which is why optional 1:1 support is planned for Phase 2.",
            appImplication = "v1 keeps everything private on your phone; future Buddy Goals will be opt-in and serverless with no leaderboards."
        ),
        ResearchArticle(
            id = "ui_cognitive_load",
            category = "Mindfulness & CBT",
            title = "Calm interfaces reduce fatigue and alert burnout",
            evidenceLevel = EvidenceLevel.ESTABLISHED,
            citationMeta = "2025 · 13th IEEE CONISOFT (Lezama-López et al.) & Calm Tech principles",
            summary = "Clear visual hierarchy, low cognitive load, muted colors, and user-controlled reminders help people engage sustainably without feeling overwhelmed or exhausted by repetitive prompts.",
            uncertainty = "Design strategies are effective only when aligned with user goals—never when used to trap attention inside an app.",
            appImplication = "Mindful Momentum uses no red unread badges, caps quiet reminders automatically after 2 skips, and keeps visits short."
        ),
        ResearchArticle(
            id = "dna_methylation_epigenomes",
            category = "Epigenetics & DNA",
            title = "Early DNA methylation research is exploratory only",
            evidenceLevel = EvidenceLevel.PRELIMINARY,
            citationMeta = "2026 · Epigenomes systematic review & exploratory meta-analysis (PMID 42647199)",
            summary = "An exploratory review found preliminary associations between problematic digital use and DNA methylation differences in peripheral tissue (blood or saliva) near genes involved in stress response, mood, and circadian rhythms.",
            uncertainty = "The evidence base is small and heterogeneous. It cannot prove cause and effect, measure biological-age reversal, or serve as a reliable individual risk test.",
            appImplication = "Mindful Momentum treats DNA and epigenetics purely as an educational topic—never as an input for goals, labels, or app limits.",
            showEpigeneticsFooter = true
        )
    )
}
