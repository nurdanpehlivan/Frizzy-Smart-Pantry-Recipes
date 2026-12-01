package com.shelfie.app.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/**
 * The "days without throwing food away" streak shown as a flame badge on the pantry.
 *
 * It counts whole days since the last thrown-away item, or since the pantry was first used if
 * nothing was ever thrown away. Throwing something away today makes it 0; tomorrow it is 1.
 * A shared pantry holds the whole household's items, so the streak is the household's.
 */
object WasteFreeStreak {

    /** How one day of the current week went, for the statistics' row of seven days. */
    enum class Day { CLEAN, WASTED, FUTURE, BEFORE_START }

    /**
     * [current] as on the badge, the longest streak so far ([best], at least [current]), the
     * days of this week, Monday first, and Frizzy's sprout: its stage and the clean days still
     * needed to grow ([daysToNextSproutStage], `null` once in flower).
     */
    data class Summary(
        val current: Int,
        val best: Int,
        val week: List<Pair<LocalDate, Day>>,
        val sproutStage: Int = FIRST_SPROUT_STAGE,
        val daysToNextSproutStage: Int? = null,
    )

    /** Stages of the sprout on Frizzy's head: 1 sprout, 2 seedling, 3 leafy, 4 in flower. */
    const val FIRST_SPROUT_STAGE = 1
    const val LAST_SPROUT_STAGE = 4

    /** Waste-free days in a row needed to grow from stage n to n + 1 (index n - 1). */
    private val DAYS_TO_GROW = listOf(7, 7, 16)

    /**
     * The sprout grows a stage after 7, 7 and 16 waste-free days in a row (so day 7, 14 and 30
     * of an unbroken streak) and shrinks one stage, never below the first, on a day something
     * was thrown away. Growing again then takes the same number of clean days.
     */
    fun sproutStage(wasteDays: Set<LocalDate>, firstUseDay: LocalDate, today: LocalDate): Int =
        sprout(wasteDays, firstUseDay, today).first

    /** The stage and the clean days still needed for the next one (`null` at the last stage). */
    private fun sprout(wasteDays: Set<LocalDate>, firstUseDay: LocalDate, today: LocalDate): Pair<Int, Int?> {
        var stage = FIRST_SPROUT_STAGE
        var cleanDays = 0
        var day = firstUseDay.plusDays(1)
        while (!day.isAfter(today)) {
            if (day in wasteDays) {
                stage = (stage - 1).coerceAtLeast(FIRST_SPROUT_STAGE)
                cleanDays = 0
            } else {
                cleanDays++
                if (stage < LAST_SPROUT_STAGE && cleanDays >= DAYS_TO_GROW[stage - 1]) {
                    stage++
                    cleanDays = 0
                }
            }
            day = day.plusDays(1)
        }
        val toNext = if (stage < LAST_SPROUT_STAGE) DAYS_TO_GROW[stage - 1] - cleanDays else null
        return stage to toNext
    }

    /**
     * @param lastWasteDay day the most recent item was thrown away, `null` if none ever was.
     * @param firstUseDay day the first pantry item was added, `null` if the pantry was never used.
     * @return days in the streak, or `null` before the pantry was used at all.
     */
    fun days(lastWasteDay: LocalDate?, firstUseDay: LocalDate?, today: LocalDate): Int? {
        val start = lastWasteDay ?: firstUseDay ?: return null
        return ChronoUnit.DAYS.between(start, today).coerceAtLeast(0).toInt()
    }

    /**
     * The streak in full from every day something was thrown away ([wasteDays]); `null` before
     * the pantry was used. A streak ending at a waste day peaked the day before it.
     */
    fun summary(wasteDays: Set<LocalDate>, firstUseDay: LocalDate?, today: LocalDate): Summary? {
        val firstUse = listOfNotNull(firstUseDay, wasteDays.minOrNull()).minOrNull() ?: return null
        val current = days(wasteDays.maxOrNull(), firstUse, today) ?: return null
        val starts = listOf(firstUse) + wasteDays.sorted()
        val ends = wasteDays.sorted()
        val past = starts.zip(ends).map { (from, to) -> ChronoUnit.DAYS.between(from, to).toInt() - 1 }
        val best = (past + current).max().coerceAtLeast(0)

        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val week = (0L until 7L).map { offset ->
            val day = monday.plusDays(offset)
            day to when {
                day.isAfter(today) -> Day.FUTURE
                day.isBefore(firstUse) -> Day.BEFORE_START
                day in wasteDays -> Day.WASTED
                else -> Day.CLEAN
            }
        }
        val sprout = sprout(wasteDays, firstUse, today)
        return Summary(
            current = current,
            best = best,
            week = week,
            sproutStage = sprout.first,
            daysToNextSproutStage = sprout.second,
        )
    }
}
