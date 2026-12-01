package com.aifootballcoach.trainer.data

/**
 * Leeftijdscategorie van het team, zoals de KNVB ze noemt (JO11, JO13, ...).
 * De database heeft hier nog geen kolom voor. Daarom lees ik de categorie uit de teamnaam
 * ("JO17-1" is JO17) en past de keuze dat stukje van de naam aan. Zo blijft hij bewaard
 * zonder dat de database hoeft te veranderen.
 */
enum class AgeGroup(val label: String, val maxAge: Int) {
    JO9("JO9", 9),
    JO11("JO11", 11),
    JO13("JO13", 13),
    JO15("JO15", 15),
    JO17("JO17", 17),
    JO19("JO19", 19),
    Senioren("Senioren", 99),
    ;

    val isYouth: Boolean get() = this != Senioren

    companion object {
        private val youthPrefix = Regex("""^\s*(JO|MO)(\d{1,2})""", RegexOption.IGNORE_CASE)
        private val seniorPrefix = Regex("""^\s*SENIOREN""", RegexOption.IGNORE_CASE)

        /** "JO12-2" valt onder JO13, "MO15" onder JO15, "Senioren 1" onder Senioren. Anders null. */
        fun fromTeamName(name: String): AgeGroup? {
            if (seniorPrefix.containsMatchIn(name)) return Senioren
            val age = youthPrefix.find(name)?.groupValues?.get(2)?.toIntOrNull() ?: return null
            return entries.first { age <= it.maxAge }
        }

        /** Zet [group] voor in de teamnaam, of vervangt de categorie die er al stond. */
        fun applyTo(name: String, group: AgeGroup): String {
            val trimmed = name.trim()
            val youth = youthPrefix.find(trimmed)
            val senior = seniorPrefix.find(trimmed)
            val rest = when {
                youth != null -> trimmed.substring(youth.range.last + 1)
                senior != null -> trimmed.substring(senior.range.last + 1)
                else -> null
            }
            val code = if (group.isYouth) {
                val letters = youth?.groupValues?.get(1)?.uppercase() ?: "JO"
                letters + group.maxAge
            } else {
                "Senioren"
            }
            return when {
                rest != null -> code + rest
                trimmed.isEmpty() -> if (group.isYouth) "$code-1" else "$code 1"
                else -> "$code $trimmed"
            }
        }
    }
}

val Team.ageGroup: AgeGroup? get() = AgeGroup.fromTeamName(name)
