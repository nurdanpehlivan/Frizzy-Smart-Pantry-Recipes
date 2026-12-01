package com.shelfie.app.notification

import java.util.Locale

/**
 * The text with its first letter capitalised, as a notification line must start: names are
 * lower-cased to read naturally mid-sentence ("milk and tomatoes"), so one that opens the
 * sentence ("domates için bugün son gün") needs this. Uses [locale]'s rules (Turkish "i" → "İ")
 * and skips anything before the first letter, such as an emoji.
 */
internal fun String.capitalizeFirstLetter(locale: Locale): String {
    val index = indexOfFirst { it.isLetter() }
    if (index < 0 || !this[index].isLowerCase()) return this
    return substring(0, index) + this[index].titlecase(locale) + substring(index + 1)
}
