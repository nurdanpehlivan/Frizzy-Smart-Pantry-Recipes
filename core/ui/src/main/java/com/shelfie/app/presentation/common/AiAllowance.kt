package com.shelfie.app.presentation.common

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shelfie.app.core.ui.R
import com.shelfie.app.domain.model.QuotaStatus
import com.shelfie.app.domain.repository.SubscriptionRepository
import com.shelfie.app.presentation.designsystem.FrizzyLinkButton
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Today's AI allowance and plan, refreshed whenever a screen showing it comes back. */
@HiltViewModel
class AiAllowanceViewModel @Inject constructor(
    private val subscriptions: SubscriptionRepository,
) : ViewModel() {

    private val _quota = MutableStateFlow<QuotaStatus?>(null)
    val quota: StateFlow<QuotaStatus?> = _quota.asStateFlow()

    fun refresh() {
        viewModelScope.launch { subscriptions.quota().onSuccess { _quota.value = it } }
    }
}

/** Which free allowance a line is about. */
enum class AiAllowance { RECIPES, SCANS }

/**
 * A heads-up near a free daily limit (one left, or none), with a link to Premium (DESIGN.md).
 * Nothing above that, for Premium users, or while it loads.
 */
@Composable
fun AiAllowanceLine(
    kind: AiAllowance,
    onOpenPremium: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    linkColor: Color = MaterialTheme.colorScheme.primary,
) {
    // Previews have no Hilt; the line simply isn't drawn there.
    if (LocalInspectionMode.current) return
    val viewModel: AiAllowanceViewModel = hiltViewModel()
    val quota by viewModel.quota.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose {}
    }
    val left = quota?.let { freeLeftToShow(it, kind) } ?: return
    Column(modifier = modifier) {
        Text(
            text = when {
                left > 0 && kind == AiAllowance.RECIPES -> pluralStringResource(R.plurals.ai_allowance_recipes_left, left, left)
                left > 0 -> pluralStringResource(R.plurals.ai_allowance_scans_left, left, left)
                kind == AiAllowance.RECIPES -> stringResource(R.string.ai_allowance_recipes_none)
                else -> stringResource(R.string.ai_allowance_scans_none)
            },
            style = MaterialTheme.typography.bodySmall,
            color = contentColor,
        )
        FrizzyLinkButton(text = stringResource(R.string.ai_allowance_more), onClick = onOpenPremium, color = linkColor)
    }
}

/**
 * How many free uses are left, when that is worth saying: only near the limit (the last one,
 * or none), like ChatGPT, not a meter on every visit; never for Premium. `null` means say nothing.
 */
internal fun freeLeftToShow(quota: QuotaStatus, kind: AiAllowance): Int? {
    if (quota.isPremium) return null
    val (used, limit) = when (kind) {
        AiAllowance.RECIPES -> quota.recipesUsed to quota.recipeLimit
        AiAllowance.SCANS -> quota.scansUsed to quota.scanLimit
    }
    val left = (limit - used).coerceAtLeast(0)
    return left.takeIf { it <= NEAR_LIMIT }
}

private const val NEAR_LIMIT = 1
