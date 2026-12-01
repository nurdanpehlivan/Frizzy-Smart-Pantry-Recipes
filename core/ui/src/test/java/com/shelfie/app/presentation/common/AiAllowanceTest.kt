package com.shelfie.app.presentation.common

import com.shelfie.app.domain.model.QuotaStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class AiAllowanceTest {

    private fun quota(recipesUsed: Int = 0, scansUsed: Int = 0, isPremium: Boolean = false) = QuotaStatus(
        isPremium = isPremium,
        premiumUntil = null,
        resetsAt = Instant.EPOCH,
        scansUsed = scansUsed,
        scanLimit = 5,
        recipesUsed = recipesUsed,
        recipeLimit = 3,
    )

    @Test
    fun `nothing is said while plenty is left`() {
        assertNull(freeLeftToShow(quota(recipesUsed = 0), AiAllowance.RECIPES))
        assertNull(freeLeftToShow(quota(recipesUsed = 1), AiAllowance.RECIPES))
    }

    @Test
    fun `the last free use is announced`() {
        assertEquals(1, freeLeftToShow(quota(recipesUsed = 2), AiAllowance.RECIPES))
        assertEquals(1, freeLeftToShow(quota(scansUsed = 4), AiAllowance.SCANS))
    }

    @Test
    fun `none left is announced and never goes negative`() {
        assertEquals(0, freeLeftToShow(quota(recipesUsed = 3), AiAllowance.RECIPES))
        assertEquals(0, freeLeftToShow(quota(recipesUsed = 7), AiAllowance.RECIPES))
    }

    @Test
    fun `recipes and scans are counted separately`() {
        assertNull(freeLeftToShow(quota(recipesUsed = 3, scansUsed = 0), AiAllowance.SCANS))
    }

    @Test
    fun `premium users are never told about limits`() {
        assertNull(freeLeftToShow(quota(recipesUsed = 3, isPremium = true), AiAllowance.RECIPES))
    }
}
