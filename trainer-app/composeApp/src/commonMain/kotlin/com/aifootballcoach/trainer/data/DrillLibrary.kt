package com.aifootballcoach.trainer.data

/**
 * Eén oefening uit de bibliotheek. [from] is de jongste leeftijdscategorie waarvoor hij geschikt is.
 * [minPlayers] en [maxPlayers] zijn een richtlijn; de trainer kan altijd schuiven.
 */
data class LibraryDrill(
    val id: String,
    val name: String,
    val stat: StatType,
    val summary: String,
    val howItWorks: String,
    val minutes: Int,
    val space: PitchSpace,
    val minPlayers: Int,
    val maxPlayers: Int,
    val from: AgeGroup,
) {
    fun suits(group: AgeGroup?): Boolean = group == null || from.ordinal <= group.ordinal
}

/**
 * De vaste lijst met oefeningen. Per onderdeel staat de oefening die de assistent standaard kiest bovenaan.
 * Jongere teams krijgen speelse vormen met veel balcontact; losse kracht- en intervaltraining pas vanaf JO13.
 */
object DrillLibrary {
    val all: List<LibraryDrill> = listOf(
        LibraryDrill(
            "finishing-layoff", "Afwerken na een kaats", StatType.FINISHING,
            "3 tegen 2 op doel",
            "Speel de bal in op de spits, die kaatst terug. Binnen zes seconden afronden, daarna wisselen.",
            15, PitchSpace.Half, 6, 12, AgeGroup.JO11,
        ),
        LibraryDrill(
            "finishing-mini-goals", "Scoren op kleine doeltjes", StatType.FINISHING,
            "2 tegen 2 met vier doeltjes",
            "Twee tegen twee op een klein veld met twee doeltjes per kant. Scoren mag alleen binnen het vak voor het doeltje.",
            12, PitchSpace.Half, 4, 12, AgeGroup.JO9,
        ),
        LibraryDrill(
            "passing-rondo", "Rondo 5 tegen 2", StatType.PASSING,
            "Drie vakken, twee keer raken",
            "Vijf spelers houden de bal rond, twee jagen. Wie de bal verliest, gaat erin.",
            15, PitchSpace.Half, 7, 14, AgeGroup.JO11,
        ),
        LibraryDrill(
            "passing-squares", "Passen in vierkanten", StatType.PASSING,
            "Vier pionnen, bal rond in twee richtingen",
            "Spelers staan bij de pionnen van een vierkant. Pass en ga mee naar de pion waar je naartoe speelde. Na een minuut andere kant op.",
            10, PitchSpace.Half, 4, 16, AgeGroup.JO9,
        ),
        LibraryDrill(
            "passing-switch", "Diagonaal omschakelen 8 tegen 4", StatType.PASSING,
            "Wie de kant wisselt, scoort dubbel",
            "Acht spelers houden de bal in een groot vak tegen vier. Een geslaagde lange pass naar de andere kant telt dubbel.",
            15, PitchSpace.Full, 12, 16, AgeGroup.JO15,
        ),
        LibraryDrill(
            "dribbling-gates", "1 tegen 1 op pionnendoeltjes", StatType.DRIBBLING,
            "Aanvaller tegen verdediger, twee doeltjes",
            "De aanvaller probeert door een van de twee pionnendoeltjes te dribbelen. Na elke poging wisselen.",
            12, PitchSpace.Half, 4, 16, AgeGroup.JO9,
        ),
        LibraryDrill(
            "defending-channel", "1 tegen 1 verdedigen in een strook", StatType.DEFENDING,
            "Smalle strook van 10 meter breed",
            "De aanvaller start met de bal, de verdediger stuurt naar buiten. Bal veroveren of de lijn houden is een punt.",
            15, PitchSpace.Half, 4, 16, AgeGroup.JO11,
        ),
        LibraryDrill(
            "defending-tag", "Bal afpakken in het vak", StatType.DEFENDING,
            "Iedereen een bal, twee tikkers zonder bal",
            "Iedereen dribbelt in een vak. Twee spelers proberen een bal af te pakken. Wie zijn bal kwijt is, wordt tikker.",
            10, PitchSpace.Half, 6, 16, AgeGroup.JO9,
        ),
        LibraryDrill(
            "defending-shadow", "Druk zetten 7 tegen 7", StatType.DEFENDING,
            "Druk zetten zodra de bal terug wordt gespeeld",
            "De achterste vier spelen op. Gaat de bal terug, dan zetten de voorste drie samen druk. Op het fluitsignaal stilstaan en kijken.",
            20, PitchSpace.Half, 12, 14, AgeGroup.JO15,
        ),
        LibraryDrill(
            "pace-race", "Sprintduels naar de bal", StatType.PACE,
            "Twee spelers, één bal",
            "De trainer speelt de bal weg, twee spelers sprinten erop af. Wie hem eerst heeft, mag op doel.",
            10, PitchSpace.Half, 4, 16, AgeGroup.JO9,
        ),
        LibraryDrill(
            "stamina-intervals", "Intervalpartij 4 tegen 4", StatType.STAMINA,
            "Vier rondes van drie minuten",
            "Drie minuten volle bak spelen, één minuut rust. Vier rondes, daarna drinken.",
            16, PitchSpace.Half, 8, 16, AgeGroup.JO13,
        ),
        LibraryDrill(
            "stamina-small-game", "Partijtje 3 tegen 3 zonder keepers", StatType.STAMINA,
            "Klein veld, veel lopen, veel balcontact",
            "Drie tegen drie op kleine doeltjes. Na elke goal meteen verder vanaf de zijlijn. Na vier minuten wisselen.",
            12, PitchSpace.Half, 6, 12, AgeGroup.JO9,
        ),
        LibraryDrill(
            "strength-circle", "Duels in de cirkel", StatType.STRENGTH,
            "Twee spelers, één bal, kleine cirkel",
            "Wie de bal tien seconden in de cirkel houdt, scoort. Schouder tegen schouder, geen duwen met de handen.",
            10, PitchSpace.Half, 4, 16, AgeGroup.JO13,
        ),
        LibraryDrill(
            "strength-shield", "Bal afschermen", StatType.STRENGTH,
            "Bal houden met je lichaam ertussen",
            "Twee spelers, één bal. De speler met de bal houdt hem tien tellen af door zijn lichaam ertussen te zetten. Daarna wisselen.",
            8, PitchSpace.Half, 2, 16, AgeGroup.JO9,
        ),
        LibraryDrill(
            "goalkeeping-shots", "Schoten vanaf de zestien", StatType.GOALKEEPING,
            "Keepers om de beurt, spelers schieten",
            "Spelers schieten om de beurt vanaf de rand van de zestien. De keeper vangt of stompt weg en zet snel uit.",
            12, PitchSpace.Half, 4, 16, AgeGroup.JO11,
        ),
    )

    /** De oefening die de assistent voor [stat] kiest: de eerste die bij de leeftijd past. */
    fun pick(stat: StatType, group: AgeGroup?): LibraryDrill? =
        all.firstOrNull { it.stat == stat && it.suits(group) }

    /** Zoeken op naam of omschrijving, eventueel alleen oefeningen die bij [group] passen. */
    fun search(query: String, stat: StatType?, group: AgeGroup?): List<LibraryDrill> {
        val q = query.trim().lowercase()
        return all.filter { drill ->
            drill.suits(group) &&
                (stat == null || drill.stat == stat) &&
                (q.isEmpty() || drill.name.lowercase().contains(q) || drill.summary.lowercase().contains(q))
        }
    }
}
