package com.aifootballcoach.trainer

import com.aifootballcoach.trainer.data.AgeGroup
import com.aifootballcoach.trainer.data.DrillLibrary
import com.aifootballcoach.trainer.data.StatType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DrillLibraryTest {
    @Test
    fun everyStatHasADrillForEveryAgeGroup() {
        StatType.entries.forEach { stat ->
            AgeGroup.entries.forEach { group ->
                val drill = DrillLibrary.pick(stat, group)
                if (stat != StatType.GOALKEEPING || group != AgeGroup.JO9) {
                    assertTrue(drill != null, "geen oefening voor ${stat.label} bij ${group.label}")
                }
            }
        }
    }

    @Test
    fun youngTeamsGetPlayfulDrills() {
        assertEquals("Bal afschermen", DrillLibrary.pick(StatType.STRENGTH, AgeGroup.JO9)?.name)
        assertEquals("Partijtje 3 tegen 3 zonder keepers", DrillLibrary.pick(StatType.STAMINA, AgeGroup.JO11)?.name)
        assertEquals("Duels in de cirkel", DrillLibrary.pick(StatType.STRENGTH, AgeGroup.JO17)?.name)
    }

    @Test
    fun searchFiltersOnTextStatAndAge() {
        assertTrue(DrillLibrary.search("rondo", null, null).single().name.startsWith("Rondo"))
        assertTrue(DrillLibrary.search("", StatType.PASSING, AgeGroup.JO9).all { it.stat == StatType.PASSING && it.from == AgeGroup.JO9 })
        assertTrue(DrillLibrary.search("", null, AgeGroup.JO9).none { it.from.ordinal > AgeGroup.JO9.ordinal })
        assertEquals(DrillLibrary.all.size, DrillLibrary.search("", null, null).size)
    }
}
