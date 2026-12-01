package com.shelfie.app.presentation.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shelfie.app.core.ui.R
import com.shelfie.app.domain.model.AppSettings
import com.shelfie.app.domain.model.FreshnessThresholds
import com.shelfie.app.domain.model.ThemeMode
import com.shelfie.app.presentation.common.COMMON_CURRENCIES
import com.shelfie.app.presentation.common.LocalAppInfo
import com.shelfie.app.presentation.common.MemberAvatar
import com.shelfie.app.presentation.common.ShelfieTopBar
import com.shelfie.app.presentation.common.currencySymbol
import com.shelfie.app.presentation.common.formatQuantity
import com.shelfie.app.presentation.common.parseQuantity
import com.shelfie.app.presentation.common.rememberMoneyFormat
import com.shelfie.app.presentation.designsystem.FrizzyShapes
import com.shelfie.app.presentation.designsystem.FrizzySpacing
import com.shelfie.app.presentation.designsystem.FrizzyTextButton
import com.shelfie.app.presentation.designsystem.ListRow
import com.shelfie.app.presentation.designsystem.RowDivider
import com.shelfie.app.presentation.designsystem.SectionTitle
import com.shelfie.app.presentation.designsystem.SelectRow
import com.shelfie.app.presentation.designsystem.SwitchRow
import com.shelfie.app.presentation.mascot.Frizzy
import com.shelfie.app.presentation.mascot.FrizzyMood
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun SettingsRoute(
    onNavigateUp: () -> Unit,
    onOpenPremium: () -> Unit = {},
    onOpenAccount: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val account by viewModel.account.collectAsStateWithLifecycle()

    SettingsScreen(
        settings = settings,
        onNavigateUp = onNavigateUp,
        onNotificationsChange = viewModel::setNotificationsEnabled,
        onReminderHourChange = viewModel::setReminderHour,
        onCriticalDaysChange = viewModel::setCriticalDays,
        onAverageValueChange = viewModel::setAverageItemValue,
        onThemeModeChange = viewModel::setThemeMode,
        onCurrencyChange = viewModel::setCurrencyCode,
        onOpenPremium = onOpenPremium,
        accountEmail = account?.email,
        onOpenAccount = onOpenAccount,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings?,
    onNavigateUp: () -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onReminderHourChange: (Int) -> Unit,
    onCriticalDaysChange: (Long) -> Unit,
    onAverageValueChange: (Double) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onCurrencyChange: (String?) -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onOpenPremium: () -> Unit = {},
    accountEmail: String? = null,
    onOpenAccount: () -> Unit = {},
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ShelfieTopBar(title = stringResource(R.string.settings_title), onNavigateUp = onNavigateUp)
        },
    ) { padding ->
        if (settings == null) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        // Grouped rows like the phone's own settings: each setting is one line, its value on
        // the right; no cards, segmented buttons or chips (DESIGN.md).
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = FrizzySpacing.ScreenEdge, end = FrizzySpacing.ScreenEdge, bottom = FrizzySpacing.L),
        ) {
            ListRow(
                title = stringResource(R.string.premium_title),
                subtitle = stringResource(R.string.premium_settings_subtitle),
                leading = { Frizzy(mood = FrizzyMood.CELEBRATING, size = 44.dp, animated = false) },
                trailing = { Chevron() },
                onClick = onOpenPremium,
            )
            RowDivider(startInset = 64.dp)
            ListRow(
                title = stringResource(R.string.account_screen_title),
                subtitle = accountEmail ?: stringResource(R.string.account_card_signed_out),
                leading = {
                    if (accountEmail != null) {
                        MemberAvatar(email = accountEmail, size = 44.dp)
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_group),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp).padding(10.dp),
                        )
                    }
                },
                trailing = { Chevron() },
                onClick = onOpenAccount,
            )

            SectionTitle(stringResource(R.string.settings_section_appearance))
            SelectRow(
                title = stringResource(R.string.settings_theme_title),
                options = ThemeMode.entries.map { it to stringResource(it.labelRes) },
                selected = settings.themeMode,
                onSelect = onThemeModeChange,
            )
            RowDivider()
            LanguageRow()

            SectionTitle(stringResource(R.string.settings_section_notifications))
            SwitchRow(
                title = stringResource(R.string.settings_notifications),
                subtitle = stringResource(R.string.settings_notifications_hint),
                checked = settings.notificationsEnabled,
                onCheckedChange = onNotificationsChange,
            )
            AnimatedVisibility(visible = settings.notificationsEnabled) {
                Column {
                    RowDivider()
                    ReminderRow(hour = settings.reminderHour, onHourChange = onReminderHourChange)
                }
            }

            SectionTitle(stringResource(R.string.settings_section_freshness))
            val dayOptions = (FreshnessThresholds.MIN_CRITICAL_DAYS..FreshnessThresholds.MAX_CRITICAL_DAYS).toList()
            SelectRow(
                title = stringResource(R.string.settings_critical_title),
                options = dayOptions.map { it to pluralStringResource(R.plurals.settings_days, it.toInt(), it.toInt()) },
                selected = settings.freshnessThresholds.criticalDays,
                onSelect = onCriticalDaysChange,
                // What the choice means, and (signed in) that the household shares it.
                subtitle = listOfNotNull(
                    stringResource(
                        R.string.settings_critical_hint,
                        settings.freshnessThresholds.criticalDays,
                        settings.freshnessThresholds.warningDays,
                    ),
                    if (accountEmail != null) stringResource(R.string.settings_critical_shared) else null,
                ).joinToString(" "),
            )

            SectionTitle(stringResource(R.string.settings_section_statistics))
            AverageValueRow(settings.averageItemValue, settings.currencyCode, onAverageValueChange)
            RowDivider()
            SelectRow(
                title = stringResource(R.string.settings_currency_title),
                options = listOf<String?>(null).plus(COMMON_CURRENCIES).map { code ->
                    code to if (code == null) {
                        stringResource(R.string.settings_currency_auto, currencySymbol(null))
                    } else {
                        "${currencySymbol(code)} $code"
                    }
                },
                selected = settings.currencyCode,
                onSelect = onCurrencyChange,
            )

            Spacer(modifier = Modifier.height(FrizzySpacing.XL))
            val uriHandler = LocalUriHandler.current
            val privacyUrl = LocalAppInfo.current.privacyPolicyUrl
            ListRow(
                title = stringResource(R.string.settings_privacy),
                trailing = { Chevron() },
                onClick = { uriHandler.openUri(privacyUrl) },
            )
            Text(
                text = stringResource(R.string.app_name) + ", " +
                    stringResource(R.string.settings_about_version, LocalAppInfo.current.versionName),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = FrizzySpacing.XS, top = FrizzySpacing.S),
            )
        }
    }
}

private val ThemeMode.labelRes: Int
    get() = when (this) {
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
        ThemeMode.SYSTEM -> R.string.settings_theme_system
    }

@Composable
private fun Chevron() {
    Icon(
        painter = painterResource(R.drawable.ic_chevron_right),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
    )
}

/**
 * The reminder hour as a row with − and + on the right: one tap per hour beats dragging a
 * slider. Shown in the user's own time format ("9:00 AM" or "09:00").
 */
@Composable
private fun ReminderRow(hour: Int, onHourChange: (Int) -> Unit) {
    val formatter = remember { DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT) }
    ListRow(
        title = stringResource(R.string.settings_reminder_label),
        subtitle = stringResource(R.string.settings_reminder_hint),
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StepButton(R.drawable.ic_remove, enabled = hour > AppSettings.MIN_REMINDER_HOUR) { onHourChange(hour - 1) }
                Text(
                    text = LocalTime.of(hour, 0).format(formatter),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = FrizzySpacing.S),
                )
                StepButton(R.drawable.ic_add, enabled = hour < AppSettings.MAX_REMINDER_HOUR) { onHourChange(hour + 1) }
            }
        },
    )
}

@Composable
private fun StepButton(iconRes: Int, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(FrizzyShapes.M)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** The average item value as a row; a tap opens a small dialog to change it. */
@Composable
private fun AverageValueRow(value: Double, currencyCode: String?, onValueChange: (Double) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    val money = rememberMoneyFormat(currencyCode)
    ListRow(
        title = stringResource(R.string.settings_average_value),
        subtitle = stringResource(R.string.settings_average_value_hint),
        trailing = {
            Text(text = money.format(value), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        },
        onClick = { editing = true },
    )
    if (editing) {
        // Seeded once: re-seeding from [value] on every keystroke would eat a trailing "1,".
        var text by rememberSaveable { mutableStateOf(formatQuantity(value)) }
        val parsed = parseQuantity(text)
        val valid = parsed != null && parsed >= 0
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(stringResource(R.string.settings_average_value)) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    suffix = { Text(currencySymbol(currencyCode)) },
                    supportingText = { Text(stringResource(R.string.settings_average_value_hint)) },
                    isError = !valid,
                    singleLine = true,
                    shape = FrizzyShapes.M,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                FrizzyTextButton(
                    onClick = {
                        parsed?.let(onValueChange)
                        editing = false
                    },
                    enabled = valid,
                ) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = {
                FrizzyTextButton(onClick = { editing = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}
