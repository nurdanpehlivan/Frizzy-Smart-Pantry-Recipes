package com.shelfie.app.presentation.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat
import com.shelfie.app.core.ui.R
import com.shelfie.app.presentation.designsystem.SelectRow

/**
 * The languages Shelfie is translated into, each named in itself so anyone can find theirs.
 * Keep in sync with the `values-*` folders of core:ui.
 */
private val APP_LANGUAGES = listOf(
    "en" to "English",
    "tr" to "Türkçe",
    "de" to "Deutsch",
    "es" to "Español",
    "fr" to "Français",
)

/**
 * The app language as a settings row. "Device language" by default: Frizzy opens in the
 * phone's language when it has it, English otherwise. Picking one overrides that for this app
 * only; the activity restarts in it.
 */
@Composable
fun LanguageRow(modifier: Modifier = Modifier) {
    val systemLabel = stringResource(R.string.settings_language_system)
    val options = remember(systemLabel) { listOf("" to systemLabel) + APP_LANGUAGES }
    var selectedTag by remember { mutableStateOf(AppCompatDelegate.getApplicationLocales().toLanguageTags().substringBefore('-')) }
    val selected = options.firstOrNull { it.first == selectedTag }?.first ?: ""
    SelectRow(
        title = stringResource(R.string.settings_language_title),
        options = options,
        selected = selected,
        onSelect = { tag ->
            selectedTag = tag
            AppCompatDelegate.setApplicationLocales(
                if (tag.isEmpty()) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(tag),
            )
        },
        modifier = modifier,
    )
}
