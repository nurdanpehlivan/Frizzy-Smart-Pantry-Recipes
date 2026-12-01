package com.shelfie.app.domain.model

/**
 * Keyword matching for product names in the app's five languages, shared by the emoji lookup
 * and the shelf-life table.
 *
 * Keywords of up to three letters must match a whole word ("bal" is honey, "balık" is not),
 * longer ones the start of a word ("tomato" matches "tomatoes"), and keywords with a space
 * anywhere in the name ("meyve suyu").
 *
 * Turkish dotted and dotless i are treated as the same letter on both sides: "Ispanak" is
 * correct Turkish but lowercases to "ispanak" outside a Turkish locale, while the keyword is
 * "ıspanak".
 */
object FoodNames {

    private val NON_LETTER = Regex("[^\\p{L}]+")

    fun matches(name: String, keywords: List<String>): Boolean {
        val normalized = fold(name)
        val words = normalized.split(NON_LETTER).filter { it.isNotEmpty() }
        return keywords.any { raw ->
            val keyword = fold(raw)
            when {
                ' ' in keyword -> keyword in normalized
                keyword.length <= 3 -> words.any { it == keyword }
                else -> words.any { it.startsWith(keyword) }
            }
        }
    }

    /** Lowercase, with ı and the dot of İ folded into a plain i. */
    private fun fold(text: String): String =
        text.lowercase().replace('ı', 'i').replace(COMBINING_DOT_ABOVE, "")

    private const val COMBINING_DOT_ABOVE = "\u0307"
}
