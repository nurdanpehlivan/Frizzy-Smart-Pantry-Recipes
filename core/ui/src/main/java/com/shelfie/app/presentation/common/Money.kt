package com.shelfie.app.presentation.common

import android.content.res.Resources
import android.telephony.TelephonyManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** Offered in settings next to "automatic"; any ISO 4217 code works if stored. */
val COMMON_CURRENCIES = listOf("TRY", "EUR", "USD", "GBP")

/**
 * The currency to show money in: the one picked in settings ([code]), else the country the
 * phone is actually in. That country comes first from the SIM and the mobile network
 * ([phoneCountry]), since a phone in Turkey set to English (US) would otherwise show dollars;
 * then from the phone's region setting, not the app language ("Türkçe" has no country).
 */
fun resolveCurrency(code: String?, phoneCountry: String? = null): Currency {
    code?.let { picked -> runCatching { Currency.getInstance(picked) }.getOrNull()?.let { return it } }
    // Lazy: later sources are only read when the earlier ones have no country.
    val region = sequence {
        yield(phoneCountry)
        yield(Locale.getDefault().country)
        yield(Resources.getSystem().configuration.locales[0].country)
    }
        .filterNotNull()
        .firstOrNull { it.isNotBlank() }
        ?.uppercase(Locale.ROOT)
    return region
        ?.let { runCatching { Currency.getInstance(Locale.Builder().setRegion(it).build()) }.getOrNull() }
        ?: Currency.getInstance("USD")
}

/** Whole-number money in the app language's style, e.g. "₺450" or "450 €". */
@Composable
fun rememberMoneyFormat(currencyCode: String?): NumberFormat {
    val locale = LocalConfiguration.current.locales[0]
    val country = rememberPhoneCountry()
    return remember(currencyCode, locale, country) {
        NumberFormat.getCurrencyInstance(locale).apply {
            currency = resolveCurrency(currencyCode, country)
            maximumFractionDigits = 0
        }
    }
}

/** The currency's sign as the app language writes it ("₺", "€"), for an amount field. */
@Composable
fun currencySymbol(currencyCode: String?): String {
    val locale = LocalConfiguration.current.locales[0]
    val country = rememberPhoneCountry()
    return remember(currencyCode, locale, country) { resolveCurrency(currencyCode, country).getSymbol(locale) }
}

/**
 * The country of the SIM, else of the mobile network the phone is on (ISO code, e.g. "tr");
 * null on a tablet without SIM. Needs no permission.
 */
@Composable
private fun rememberPhoneCountry(): String? {
    val context = LocalContext.current
    return remember(context) {
        val telephony = context.getSystemService(TelephonyManager::class.java)
        runCatching {
            sequenceOf(telephony?.simCountryIso, telephony?.networkCountryIso).firstOrNull { !it.isNullOrBlank() }
        }.getOrNull()
    }
}
