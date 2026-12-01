package com.shelfie.app.presentation.statistics

import com.shelfie.app.domain.model.WeekStatistics
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class WeeklyChartTest {

    private fun week(rescued: Int, wasted: Int) = WeekStatistics(LocalDate.of(2026, 11, 23), rescued, wasted)

    @Test
    fun `the axis fits the tallest stacked bar, eaten and wasted together`() {
        // 4 eaten + 3 wasted stack to 7: the axis must reach 8, not 4.
        assertEquals(8, stackedAxisMax(listOf(week(4, 3), week(2, 0))))
    }

    @Test
    fun `an empty or all-zero chart still has a whole-number half line`() {
        assertEquals(2, stackedAxisMax(emptyList()))
        assertEquals(2, stackedAxisMax(listOf(week(0, 0))))
    }

    @Test
    fun `the axis rounds up to an even number`() {
        assertEquals(6, stackedAxisMax(listOf(week(5, 0))))
    }
}
