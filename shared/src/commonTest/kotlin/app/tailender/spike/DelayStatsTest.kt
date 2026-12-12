package app.tailender.spike

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DelayStatsTest {
    @Test
    fun medianOfOddAndEvenCounts() {
        assertEquals(300, medianDelayMs(listOf(900, 100, 300)))
        assertEquals(250, medianDelayMs(listOf(400, 100, 200, 300)))
    }

    @Test
    fun noSamplesGivesNull() {
        assertNull(medianDelayMs(emptyList()))
    }
}
