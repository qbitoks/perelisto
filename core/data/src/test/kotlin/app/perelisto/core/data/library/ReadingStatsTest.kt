package app.perelisto.core.data.library

import app.perelisto.core.data.db.ReadingSessionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class ReadingStatsTest {

    private val zone = ZoneOffset.UTC
    private val wednesday = LocalDate.of(2026, 4, 15) // Wednesday

    private fun sessionOn(date: LocalDate, minutes: Int): ReadingSessionEntity =
        ReadingSessionEntity(
            bookId = "b1",
            startedAt = date.atTime(12, 0).toInstant(zone).toEpochMilli(),
            durationMs = minutes * 60_000L,
        )

    @Test
    fun computesTodayMinutesWeekAndActiveStreak() {
        val sessions = listOf(
            sessionOn(wednesday.minusDays(2), 20), // Mon: met
            sessionOn(wednesday.minusDays(1), 15), // Tue: met
            sessionOn(wednesday, 10),              // Wed: 10 + 8 = 18 -> met
            sessionOn(wednesday, 8),
        )
        val finished = listOf(
            LocalDate.of(2026, 2, 1).atStartOfDay(zone).toInstant().toEpochMilli(),
            LocalDate.of(2025, 12, 31).atStartOfDay(zone).toInstant().toEpochMilli(),
        )

        val stats = ReadingStatsCalculator.compute(sessions, finished, goalMinutes = 15, today = wednesday, zone = zone)

        assertTrue(stats.enabled)
        assertTrue(stats.goalMetToday)
        assertEquals(18, stats.todayMinutes)
        assertEquals(3, stats.currentStreak)
        assertEquals(3, stats.bestStreak)
        assertEquals(53, stats.totalMinutes)
        assertEquals(1, stats.finishedThisYear)
        assertEquals(7, stats.week.size)
        assertEquals(LocalDate.of(2026, 4, 13), stats.week.first().date) // Monday
        assertTrue(stats.week[0].met)
        assertTrue(stats.week[2].isToday)
        assertTrue(stats.week[3].isFuture)
    }

    @Test
    fun keepsYesterdayStreakAliveUntilTodayEnds() {
        val sessions = listOf(
            sessionOn(wednesday.minusDays(6), 30),
            sessionOn(wednesday.minusDays(5), 30),
            sessionOn(wednesday.minusDays(4), 30), // old 3-day best streak
            sessionOn(wednesday.minusDays(2), 20),
            sessionOn(wednesday.minusDays(1), 20), // active 2-day streak through yesterday
            sessionOn(wednesday, 5),               // today not yet met
        )

        val stats = ReadingStatsCalculator.compute(sessions, emptyList(), goalMinutes = 15, today = wednesday, zone = zone)

        assertFalse(stats.goalMetToday)
        assertEquals(5, stats.todayMinutes)
        assertEquals(2, stats.currentStreak)
        assertEquals(3, stats.bestStreak)
    }

    @Test
    fun brokenStreakAndDisabledGoalReportZeroStreaks() {
        val sessions = listOf(sessionOn(wednesday.minusDays(3), 25))
        val broken = ReadingStatsCalculator.compute(sessions, emptyList(), goalMinutes = 15, today = wednesday, zone = zone)
        assertEquals(0, broken.currentStreak)
        assertEquals(1, broken.bestStreak)

        val off = ReadingStatsCalculator.compute(sessions, emptyList(), goalMinutes = 0, today = wednesday, zone = zone)
        assertFalse(off.enabled)
        assertEquals(0, off.currentStreak)
        assertEquals(0, off.bestStreak)
        assertEquals(25, off.totalMinutes)
    }
}
