package com.shelfie.app.notification

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class NotificationTextTest {

    private val turkish = Locale.forLanguageTag("tr")

    @Test
    fun `a sentence opening with a lower-cased name gets a capital`() {
        assertEquals("Domates için bugün son gün.", "domates için bugün son gün.".capitalizeFirstLetter(turkish))
    }

    @Test
    fun `turkish i becomes dotted capital I`() {
        assertEquals("İncir için bugün son gün.", "incir için bugün son gün.".capitalizeFirstLetter(turkish))
    }

    @Test
    fun `text that already starts with a capital is left alone`() {
        assertEquals("Dolaptaki süt bozulmak üzere.", "Dolaptaki süt bozulmak üzere.".capitalizeFirstLetter(turkish))
    }

    @Test
    fun `a leading emoji is skipped`() {
        assertEquals("🥕 Havuç", "🥕 havuç".capitalizeFirstLetter(turkish))
    }

    @Test
    fun `text without letters is unchanged`() {
        assertEquals("123", "123".capitalizeFirstLetter(Locale.ENGLISH))
    }
}
