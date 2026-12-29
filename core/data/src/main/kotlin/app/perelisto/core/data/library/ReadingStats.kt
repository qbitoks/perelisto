package app.perelisto.core.data.library

import app.perelisto.core.data.db.ReadingSessionEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

/** Progress of one calendar day against the user's daily reading goal. */
data class DayReadingProgress(
    val date: LocalDate,
    val minutes: Int,
    val goalMinutes: Int,
    val isToday: Boolean,
    val isFuture: Boolean,
) {
    val met: Boolean get() = goalMinutes > 0 && minutes >= goalMinutes
    val fraction: Float get() = if (goalMinutes <= 0) 0f else (minutes.toFloat() / goalMinutes).coerceIn(0f, 1f)
}

/** Aggregated local reading statistics and daily goal streaks. */
data class ReadingStats(
    val todayMinutes: Int = 0,
    val goalMinutes: Int = 15,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val week: List<DayReadingProgress> = emptyList(),
    val totalMinutes: Int = 0,
    val finishedThisYear: Int = 0,
) {
    val enabled: Boolean get() = goalMinutes > 0
    val todayFraction: Float get() = if (goalMinutes <= 0) 0f else (todayMinutes.toFloat() / goalMinutes).coerceIn(0f, 1f)
    val goalMetToday: Boolean get() = goalMinutes > 0 && todayMinutes >= goalMinutes
}

/** Pure calculator over [ReadingSessionEntity] rows; unit-tested without an Android runtime. */
object ReadingStatsCalculator {
    fun compute(
        sessions: List<ReadingSessionEntity>,
        finishedAtTimestamps: List<Long>,
        goalMinutes: Int,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): ReadingStats {
        val msByDay = mutableMapOf<LocalDate, Long>()
        var totalMs = 0L
        for (s in sessions) {
            if (s.durationMs <= 0L) continue
            totalMs += s.durationMs
            val day = Instant.ofEpochMilli(s.startedAt).atZone(zone).toLocalDate()
            msByDay[day] = (msByDay[day] ?: 0L) + s.durationMs
        }
        val minutesByDay = msByDay.mapValues { (_, ms) -> (ms / 60_000L).toInt() }
        val todayMinutes = minutesByDay[today] ?: 0
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val week = (0L..6L).map { offset ->
            val date = monday.plusDays(offset)
            DayReadingProgress(
                date = date,
                minutes = minutesByDay[date] ?: 0,
                goalMinutes = goalMinutes,
                isToday = date == today,
                isFuture = date.isAfter(today),
            )
        }
        val (currentStreak, bestStreak) = if (goalMinutes <= 0) {
            0 to 0
        } else {
            val metDays = minutesByDay.filterValues { it >= goalMinutes }.keys.sorted()
            computeStreaks(metDays, today)
        }
        val finishedThisYear = finishedAtTimestamps.count { ts ->
            Instant.ofEpochMilli(ts).atZone(zone).toLocalDate().year == today.year
        }
        return ReadingStats(
            todayMinutes = todayMinutes,
            goalMinutes = goalMinutes,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            week = week,
            totalMinutes = (totalMs / 60_000L).toInt(),
            finishedThisYear = finishedThisYear,
        )
    }

    private fun computeStreaks(metDays: List<LocalDate>, today: LocalDate): Pair<Int, Int> {
        if (metDays.isEmpty()) return 0 to 0
        var best = 0
        var run = 0
        var prev: LocalDate? = null
        for (d in metDays) {
            if (d.isAfter(today)) continue
            run = if (prev != null && prev.plusDays(1) == d) run + 1 else 1
            if (run > best) best = run
            prev = d
        }
        val metSet = metDays.toHashSet()
        var current = 0
        // Keep yesterday's streak alive until midnight so the morning view doesn't drop to 0.
        var cursor = if (today in metSet) today else today.minusDays(1)
        while (cursor in metSet) {
            current++
            cursor = cursor.minusDays(1)
        }
        return current to best
    }
}
