package app.tailender.track

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TrackFileTest {
    private val a = Fix(0, 17.0, 78.0, 5.0, 1.0, 100, false)
    private val b = Fix(40_000, 17.0, 78.0, 5.0, 1.0, 99, false)

    @Test
    fun csvTextSkipsMarkersAndCountsRelaunches() {
        val text = listOf(a.toCsvLine(), "RELAUNCHED,20000", b.toCsvLine(), "").joinToString("\n")
        val r = readTrack(text)
        assertEquals(2, r.summary.fixCount)
        assertEquals(40_000, r.summary.longestGapMs)
        assertEquals(1, r.relaunches)
    }

    @Test
    fun stopMarkersAndLastFixAgeShowAKilledApp() {
        val r = readTrack(listOf(a.toCsvLine(), b.toCsvLine(), "STOPPED,41000").joinToString("\n"))
        assertEquals(1, r.stops)
        assertEquals(40_000, r.lastFixMillis)
        val text = r.describe(nowMillis = 40_000 + 30 * 60_000)
        assertTrue("last fix 30 min ago" in text, text)
        assertTrue("stops: 1" in text, text)
    }

    @Test
    fun describeShowsTheNumbersThatDecideThePass() {
        val text = readTrack(listOf(a, b).joinToString("\n") { it.toCsvLine() }).describe(nowMillis = 40_000)
        assertTrue("longest gap 40 s" in text, text)
        assertTrue("while moving 0 s" in text, text)
        assertTrue("fixes 2" in text, text)
    }
}
