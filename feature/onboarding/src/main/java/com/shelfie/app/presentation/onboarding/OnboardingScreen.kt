package com.shelfie.app.presentation.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shelfie.app.core.ui.R
import com.shelfie.app.domain.model.FreshnessStatus
import com.shelfie.app.presentation.common.FreshnessRing
import com.shelfie.app.presentation.common.MemberAvatar
import com.shelfie.app.presentation.designsystem.FrizzyButton
import com.shelfie.app.presentation.designsystem.FrizzyShapes
import com.shelfie.app.presentation.designsystem.FrizzySpacing
import com.shelfie.app.presentation.designsystem.FrizzyTextButton
import com.shelfie.app.presentation.mascot.Frizzy
import com.shelfie.app.presentation.mascot.FrizzyMood
import com.shelfie.app.presentation.theme.ShelfieTheme
import kotlinx.coroutines.launch

/** A small sample of the feature a page talks about, in the app's own visual language. */
private enum class PageSample { NONE, FRESHNESS, FAMILY }

private data class OnboardingPage(
    val mood: FrizzyMood,
    @param:StringRes val titleRes: Int,
    @param:StringRes val bodyRes: Int,
    val sample: PageSample = PageSample.NONE,
)

private val pages = listOf(
    OnboardingPage(FrizzyMood.HAPPY, R.string.onboarding_welcome_title, R.string.onboarding_welcome_body),
    OnboardingPage(FrizzyMood.WORRIED, R.string.onboarding_track_title, R.string.onboarding_track_body, PageSample.FRESHNESS),
    OnboardingPage(FrizzyMood.CHEF, R.string.onboarding_recipes_title, R.string.onboarding_recipes_body),
    OnboardingPage(FrizzyMood.HAPPY, R.string.onboarding_family_title, R.string.onboarding_family_body, PageSample.FAMILY),
    OnboardingPage(FrizzyMood.CELEBRATING, R.string.onboarding_notify_title, R.string.onboarding_notify_body),
)

/**
 * First-run introduction by Frizzy. The last page explains the daily reminder before asking
 * for the notification permission, which is far more likely to be granted than a cold prompt.
 */
@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    val pagerState = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == pages.lastIndex
    // Whatever the user answers, the introduction is done.
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        onFinished()
    }

    fun finish() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onFinished()
        }
    }

    // Plain page like the rest of the app: progress and "Skip" on top, the picture, then the
    // words left-aligned, and the one action at the bottom where the thumb is.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = FrizzySpacing.ScreenEdge, end = FrizzySpacing.S),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressSegments(count = pages.size, current = pagerState.currentPage, modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(FrizzySpacing.S))
            if (!isLast) {
                FrizzyTextButton(onClick = onFinished) { Text(stringResource(R.string.onboarding_skip)) }
            } else {
                Spacer(modifier = Modifier.height(48.dp).width(64.dp))
            }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
            val page = pages[index]
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = FrizzySpacing.ScreenEdge),
                verticalArrangement = Arrangement.Center,
            ) {
                Frizzy(mood = page.mood, size = 160.dp)
                when (page.sample) {
                    PageSample.FRESHNESS -> FreshnessSample(modifier = Modifier.padding(top = FrizzySpacing.XL))
                    PageSample.FAMILY -> FamilySample(modifier = Modifier.padding(top = FrizzySpacing.XL))
                    PageSample.NONE -> Unit
                }
                Spacer(modifier = Modifier.height(FrizzySpacing.XXL))
                Text(
                    text = stringResource(page.titleRes),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Spacer(modifier = Modifier.height(FrizzySpacing.S))
                Text(
                    text = stringResource(page.bodyRes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        FrizzyButton(
            onClick = {
                if (isLast) finish() else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FrizzySpacing.ScreenEdge)
                .height(56.dp),
        ) {
            Text(stringResource(if (isLast) R.string.onboarding_start else R.string.onboarding_next))
        }
        Spacer(modifier = Modifier.height(FrizzySpacing.XL))
    }
}

/** The pantry's freshness ring, three ways: fresh, soon, today. Decorative. */
@Composable
private fun FreshnessSample(modifier: Modifier = Modifier) {
    Row(modifier = modifier.clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        FreshnessRing(emoji = "🥛", shelfLifeLeft = 0.85f, status = FreshnessStatus.FRESH, size = 60.dp)
        FreshnessRing(emoji = "🍅", shelfLifeLeft = 0.4f, status = FreshnessStatus.WARNING, size = 60.dp)
        FreshnessRing(emoji = "🥬", shelfLifeLeft = 0.08f, status = FreshnessStatus.CRITICAL, size = 60.dp)
    }
}

/** A household's faces, as on the family tab. Decorative; the initials are only examples. */
@Composable
private fun FamilySample(modifier: Modifier = Modifier) {
    val ring = MaterialTheme.colorScheme.surfaceContainerLowest
    Row(modifier = modifier.clearAndSetSemantics { }) {
        listOf("a", "m", "d").forEachIndexed { index, seed ->
            MemberAvatar(
                email = seed,
                size = 52.dp,
                modifier = Modifier
                    .offset(x = (-12 * index).dp)
                    .border(3.dp, ring, CircleShape),
            )
        }
    }
}

/** How far along the introduction is: one short bar per page, filled up to the current one. */
@Composable
private fun ProgressSegments(count: Int, current: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier.clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(FrizzySpacing.XS)) {
        repeat(count) { index ->
            val color by animateColorAsState(
                if (index <= current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                label = "segment",
            )
            Box(modifier = Modifier.weight(1f).height(4.dp).background(color, FrizzyShapes.XS))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingPreview() {
    ShelfieTheme { OnboardingScreen(onFinished = {}) }
}
