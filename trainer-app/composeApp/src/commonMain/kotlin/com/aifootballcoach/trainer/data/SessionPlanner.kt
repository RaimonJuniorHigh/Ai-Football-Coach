package com.aifootballcoach.trainer.data

/**
 * Maakt de blokken van een concepttraining: een warming-up, één oefening per gekozen thema,
 * een partij en een cooling-down. Er zit nog geen assistent achter; de oefeningen komen uit
 * de [DrillLibrary] en passen bij de leeftijd van het team. Een eigen thema van de trainer krijgt een partijvorm met dat thema.
 */
object SessionPlanner {
    private const val WarmUpMinutes = 12
    private const val CoolDownMinutes = 10
    private const val GameMinutes = 18
    private const val MinDrillMinutes = 10

    /** Hoogstens drie thema's, anders worden de oefeningen te kort. */
    private const val MaxThemes = 3

    /**
     * @param available hoeveel spelers er komen.
     * @param reasons per thema waarom het gekozen is, zoals bij de voorstellen in stap 2.
     * @param ageGroup de leeftijdscategorie van het team; de oefeningen komen uit [DrillLibrary] en passen daarbij.
     */
    fun blocksFor(
        brief: SessionBrief,
        available: Int,
        reasons: Map<String, String>,
        ageGroup: AgeGroup? = null,
    ): List<SessionBlock> {
        val themes = brief.focus.take(MaxThemes)
        val drillMinutes = if (themes.isEmpty()) 0 else
            ((brief.session.minutes - WarmUpMinutes - GameMinutes - CoolDownMinutes) / themes.size).coerceAtLeast(MinDrillMinutes)

        val warmUp = SessionBlock(
            id = "warm-up",
            drill = "Warming-up met passen",
            summary = "Losmaken en passen in viertallen",
            minutes = WarmUpMinutes,
            intensity = Intensity.Light,
            space = brief.space,
            players = available,
            howItWorks = "Rustig inlopen, daarna passen in viertallen met twee keer raken. Langzaam opbouwen.",
            why = listOf("Elke training begint rustig"),
        )

        val themeBlocks = themes.mapIndexed { index, theme ->
            val drill = StatType.entries.firstOrNull { it.label == theme }?.let { DrillLibrary.pick(it, ageGroup) }
            SessionBlock(
                id = "theme-$index",
                drill = drill?.name ?: "Partijvorm: $theme",
                summary = drill?.summary ?: "Klein veld, thema van de trainer",
                minutes = drillMinutes,
                intensity = brief.intensity,
                space = brief.space,
                players = available,
                howItWorks = drill?.howItWorks ?: "Speel een partij waarin je let op: $theme. Stil leggen en uitleggen mag.",
                why = listOfNotNull(reasons[theme] ?: "Thema dat je zelf koos", brief.notes.trim().takeIf { it.isNotEmpty() }),
            )
        }

        val game = SessionBlock(
            id = "game",
            drill = "Vrije partij",
            summary = if (brief.space == PitchSpace.Half) "Partij op een half veld" else "Partij op een heel veld",
            minutes = GameMinutes,
            intensity = brief.intensity,
            space = brief.space,
            players = available,
            howItWorks = "Vrij spelen. De trainer zegt de eerste minuten niks en kijkt of de thema's terugkomen.",
            why = listOf("Laat zien of de thema's in een wedstrijd terugkomen"),
        )

        val coolDown = SessionBlock(
            id = "cool-down",
            drill = "Cooling-down en drie vragen",
            summary = "Uitlopen en kort nabespreken",
            minutes = CoolDownMinutes,
            intensity = Intensity.Light,
            space = brief.space,
            players = available,
            howItWorks = "Rustig uitlopen. Daarna drie vragen aan de groep: wat ging goed, wat was lastig, wat nemen we mee?",
            why = listOf("Elke training eindigt rustig"),
        )

        return listOf(warmUp) + themeBlocks + game + coolDown
    }
}
