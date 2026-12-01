package com.shelfie.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class WasteFreeStreakTest {

    private val today = LocalDate.of(2026, 11, 24)

    @Test
    fun `counts whole days since the last thrown away item`() {
        assertEquals(12, WasteFreeStreak.days(today.minusDays(12), today.minusDays(40), today))
    }

    @Test
    fun `throwing something away today resets the streak`() {
        assertEquals(0, WasteFreeStreak.days(today, today.minusDays(40), today))
    }

    @Test
    fun `without any waste the streak runs from the first use`() {
        assertEquals(5, WasteFreeStreak.days(null, today.minusDays(5), today))
    }

    @Test
    fun `no streak before the pantry was used`() {
        assertNull(WasteFreeStreak.days(null, null, today))
    }

    @Test
    fun `a waste date after today (clock change) never goes negative`() {
        assertEquals(0, WasteFreeStreak.days(today.plusDays(1), today.minusDays(3), today))
    }

    // Tuesday 24 Nov 2026; the week starts on Monday 23 Nov.

    @Test
    fun `best is the longest run between two thrown away days`() {
        val summary = WasteFreeStreak.summary(
            wasteDays = setOf(today.minusDays(30), today.minusDays(9)),
            firstUseDay = today.minusDays(40),
            today = today,
        )!!

        // 30 days ago to 9 days ago: the streak reached 20 the day before the second waste.
        assertEquals(9, summary.current)
        assertEquals(20, summary.best)
    }

    @Test
    fun `an unbroken streak is its own best`() {
        val summary = WasteFreeStreak.summary(emptySet(), firstUseDay = today.minusDays(12), today = today)!!

        assertEquals(12, summary.current)
        assertEquals(12, summary.best)
    }

    @Test
    fun `the week marks each day from Monday`() {
        val summary = WasteFreeStreak.summary(
            wasteDays = setOf(today.minusDays(1)),
            firstUseDay = today.minusDays(40),
            today = today,
        )!!

        assertEquals(7, summary.week.size)
        assertEquals(LocalDate.of(2026, 11, 23), summary.week.first().first)
        assertEquals(WasteFreeStreak.Day.WASTED, summary.week[0].second)
        assertEquals(WasteFreeStreak.Day.CLEAN, summary.week[1].second)
        assertEquals(WasteFreeStreak.Day.FUTURE, summary.week[2].second)
    }

    @Test
    fun `days before the first use are not counted as clean`() {
        val summary = WasteFreeStreak.summary(emptySet(), firstUseDay = today, today = today)!!

        assertEquals(WasteFreeStreak.Day.BEFORE_START, summary.week[0].second)
        assertEquals(WasteFreeStreak.Day.CLEAN, summary.week[1].second)
    }

    @Test
    fun `no summary before the pantry was used`() {
        assertNull(WasteFreeStreak.summary(emptySet(), firstUseDay = null, today = today))
    }

    @Test
    fun `the sprout grows on day 7, 14 and 30 of an unbroken streak`() {
        val start = today.minusDays(40)
        fun stageOn(day: Long) = WasteFreeStreak.sproutStage(emptySet(), start, start.plusDays(day))
        assertEquals(1, stageOn(6))
        assertEquals(2, stageOn(7))
        assertEquals(2, stageOn(13))
        assertEquals(3, stageOn(14))
        assertEquals(3, stageOn(29))
        assertEquals(4, stageOn(30))
        assertEquals(4, stageOn(40))
    }

    @Test
    fun `throwing food away shrinks the sprout one stage, never below the first`() {
        val start = today.minusDays(40)
        // Leafy on day 14, back to a seedling on day 15, growing again 7 clean days later.
        val waste = setOf(start.plusDays(15))
        assertEquals(2, WasteFreeStreak.sproutStage(waste, start, start.plusDays(15)))
        assertEquals(2, WasteFreeStreak.sproutStage(waste, start, start.plusDays(21)))
        assertEquals(3, WasteFreeStreak.sproutStage(waste, start, start.plusDays(22)))
        // Waste every day keeps the first stage.
        val daily = (1L..10L).map { start.plusDays(it) }.toSet()
        assertEquals(1, WasteFreeStreak.sproutStage(daily, start, start.plusDays(10)))
    }

    @Test
    fun `the summary carries the sprout stage`() {
        val summary = WasteFreeStreak.summary(emptySet(), firstUseDay = today.minusDays(12), today = today)
        assertEquals(2, summary?.sproutStage)
        // Grew on day 7, so 2 of the next 7 clean days are still needed.
        assertEquals(2, summary?.daysToNextSproutStage)
    }
}
