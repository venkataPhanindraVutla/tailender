package app.tailender.track

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TrackSummaryTest {
    private fun fix(t: Long, accuracy: Double = 5.0, battery: Int = 100, screenOn: Boolean = false, speed: Double? = 10.0) =
        Fix(tMillis = t, lat = 17.385, lng = 78.4867, accuracyM = accuracy, speedMps = speed, batteryPct = battery, screenOn = screenOn)

    @Test
    fun emptyTrack() {
        assertEquals(TrackSummary(0, 0, 0, 0, 0, null, null, 0), summarize(emptyList()))
    }

    @Test
    fun gapsAreMeasuredAfterSortingAndDedup() {
        val s = summarize(listOf(fix(0), fix(10_000), fix(10_000), fix(5_000), fix(50_000)))
        assertEquals(4, s.fixCount)
        assertEquals(40_000, s.longestGapMs)
        assertEquals(1, s.gapsOver30s)
        assertEquals(50_000, s.durationMs)
    }

    @Test
    fun coarseFixesCounted() {
        val s = summarize(listOf(fix(0, 5.0), fix(1, 150.0), fix(2, 99.9), fix(3, 100.1)))
        assertEquals(2, s.coarseFixes)
    }

    @Test
    fun batteryDrainSplitByScreen() {
        val s = summarize(
            listOf(
                fix(0, battery = 100, screenOn = false),
                fix(3_600_000, battery = 94, screenOn = false),
                fix(3_600_001, battery = 94, screenOn = true),
                fix(7_200_001, battery = 80, screenOn = true),
            ),
        )
        assertEquals(6.0, s.batteryPctPerHourScreenOff)
        assertEquals(14.0, s.batteryPctPerHourScreenOn)
    }

    @Test
    fun noPairForAStateGivesNullDrain() {
        assertNull(summarize(listOf(fix(0), fix(1_000))).batteryPctPerHourScreenOn)
    }

    @Test
    fun gapWhileStationaryIsNotAMovingGap() {
        // A 10-min tea break in one place, then a 2-min gap that covers about 3 km.
        val s = summarize(
            listOf(
                Fix(0, 17.0, 78.0, 5.0, 0.0, 100, false),
                Fix(600_000, 17.0, 78.0, 5.0, 0.0, 99, false),
                Fix(720_000, 17.027, 78.0, 5.0, 25.0, 98, false),
            ),
        )
        assertEquals(600_000, s.longestGapMs)
        assertEquals(120_000, s.longestGapWhileMovingMs)
    }

    @Test
    fun csvRoundTrip() {
        val f = fix(1_700_000_000_000, accuracy = 12.5, battery = 77, screenOn = true, speed = null)
        assertEquals(f, parseCsvLine(f.toCsvLine()))
        assertNull(parseCsvLine("garbage"))
        assertNull(parseCsvLine("RELAUNCHED,1700000000000"))
    }
}
