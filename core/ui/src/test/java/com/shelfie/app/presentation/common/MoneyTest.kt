package com.shelfie.app.presentation.common

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyTest {

    @Test
    fun `a currency picked in settings wins over the phone's country`() {
        assertEquals("EUR", resolveCurrency("EUR", phoneCountry = "tr").currencyCode)
    }

    @Test
    fun `without a pick the SIM or network country decides`() {
        assertEquals("TRY", resolveCurrency(null, phoneCountry = "tr").currencyCode)
        assertEquals("EUR", resolveCurrency(null, phoneCountry = "DE").currencyCode)
        assertEquals("GBP", resolveCurrency(null, phoneCountry = "gb").currencyCode)
    }

    @Test
    fun `an unknown stored code falls back to the country`() {
        assertEquals("TRY", resolveCurrency("NOPE", phoneCountry = "tr").currencyCode)
    }
}
