package com.aifootballcoach.trainer

import com.aifootballcoach.trainer.data.AgeGroup
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AgeGroupTest {
    @Test
    fun readsTheGroupFromTheTeamName() {
        assertEquals(AgeGroup.JO17, AgeGroup.fromTeamName("JO17-1"))
        assertEquals(AgeGroup.JO13, AgeGroup.fromTeamName("jo12-2"))
        assertEquals(AgeGroup.JO15, AgeGroup.fromTeamName("MO15"))
        assertEquals(AgeGroup.JO9, AgeGroup.fromTeamName("JO7-3"))
        assertEquals(AgeGroup.Senioren, AgeGroup.fromTeamName("Senioren 1"))
        assertNull(AgeGroup.fromTeamName("Team rood"))
    }

    @Test
    fun choosingAGroupChangesOnlyThatPartOfTheName() {
        assertEquals("JO13-1", AgeGroup.applyTo("JO17-1", AgeGroup.JO13))
        assertEquals("MO11-2", AgeGroup.applyTo("MO15-2", AgeGroup.JO11))
        assertEquals("JO11-1", AgeGroup.applyTo("", AgeGroup.JO11))
        assertEquals("JO15 TEAM ROOD", AgeGroup.applyTo("TEAM ROOD", AgeGroup.JO15))
        assertEquals("Senioren-1", AgeGroup.applyTo("JO19-1", AgeGroup.Senioren))
        assertEquals("JO19-1", AgeGroup.applyTo("Senioren-1", AgeGroup.JO19))
    }

    @Test
    fun theNameRoundTrips() {
        AgeGroup.entries.forEach { group ->
            assertEquals(group, AgeGroup.fromTeamName(AgeGroup.applyTo("JO17-1", group)))
        }
    }
}
