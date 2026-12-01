package com.shelfie.app.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodNamesTest {

    @Test
    fun `capital I matches a keyword written with dotless i`() {
        assertTrue(FoodNames.matches("Ispanak", listOf("ıspanak")))
        assertTrue(FoodNames.matches("ISPANAK", listOf("ıspanak")))
    }

    @Test
    fun `capital dotted I matches a keyword written with i`() {
        assertTrue(FoodNames.matches("İnek sütü", listOf("inek")))
    }

    @Test
    fun `short keywords still need a whole word`() {
        assertTrue(FoodNames.matches("Süzme bal", listOf("bal")))
        assertFalse(FoodNames.matches("Balık", listOf("bal")))
    }
}
