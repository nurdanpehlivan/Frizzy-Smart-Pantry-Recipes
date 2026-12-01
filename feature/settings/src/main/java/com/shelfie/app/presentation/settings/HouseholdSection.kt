package com.shelfie.app.presentation.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelfie.app.core.ui.R
import com.shelfie.app.domain.model.Household
import com.shelfie.app.domain.model.HouseholdMember
import com.shelfie.app.domain.model.HouseholdRole
import com.shelfie.app.presentation.common.LocalAppInfo
import com.shelfie.app.presentation.common.MemberAvatar
import com.shelfie.app.presentation.common.PremiumNudge
import com.shelfie.app.presentation.common.ShelfieCard
import com.shelfie.app.presentation.common.displayName
import com.shelfie.app.presentation.designsystem.FrizzyButton
import com.shelfie.app.presentation.designsystem.FrizzyLinkButton
import com.shelfie.app.presentation.designsystem.FrizzyShapes
import com.shelfie.app.presentation.designsystem.FrizzySpacing
import com.shelfie.app.presentation.designsystem.FrizzyTextButton
import com.shelfie.app.presentation.designsystem.FrizzyTonalButton
import com.shelfie.app.presentation.designsystem.ListRow
import com.shelfie.app.presentation.designsystem.SectionTitle
import com.shelfie.app.presentation.mascot.Frizzy
import com.shelfie.app.presentation.mascot.FrizzyMood
import com.shelfie.app.presentation.mascot.SproutMark
import com.shelfie.app.presentation.theme.extendedColors

/*
 * The family tab, as separate cards: a hero with who is in the household, the members, the
 * invite code, joining someone else's household. Each card shows only when it applies.
 */

/**
 * The top of the tab. In a household: everyone's face, a dashed "invite" seat while there is
 * room (owner only), and what you achieved together, which opens the statistics. Otherwise,
 * what sharing is for.
 */
@Composable
internal fun HouseholdHero(
    state: HouseholdUiState,
    myEmail: String?,
    impact: HouseholdImpact? = null,
    onInvite: (() -> Unit)? = null,
    onOpenStatistics: () -> Unit = {},
) {
    val household = state.household
    // Plain on the page, no tinted card: the pantry and the statistics keep the mint.
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            when {
                household != null && household.role != HouseholdRole.NONE -> {
                    // Faces once, small and overlapping; the list below has each person in full.
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarStack(emails = household.members.map { it.email })
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.household_members_count, household.members.size, household.maxMembers),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(
                                    if (household.role == HouseholdRole.OWNER) R.string.household_role_owner else R.string.household_role_member,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (onInvite != null && household.role == HouseholdRole.OWNER && household.members.size < household.maxMembers) {
                            FrizzyButton(onClick = onInvite) { Text(stringResource(R.string.household_invite_title)) }
                        }
                    }
                    if (state.justJoined && household.role == HouseholdRole.MEMBER) {
                        Text(stringResource(R.string.household_joined), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (impact != null) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                        TogetherRow(impact = impact, onClick = onOpenStatistics)
                    }
                }
                else -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(if (myEmail == null) R.string.household_title else R.string.household_alone_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = stringResource(R.string.household_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Frizzy(mood = FrizzyMood.HAPPY, size = 72.dp)
                }
            }
        }
    }
}

/** Everyone's initial, overlapping like a stack of cards; decorative, the list names them. */
@Composable
private fun AvatarStack(emails: List<String>) {
    val ring = MaterialTheme.colorScheme.surface
    Row(modifier = Modifier.clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
        emails.take(MAX_STACKED).forEach { email ->
            MemberAvatar(email = email, size = 36.dp, modifier = Modifier.border(2.dp, ring, CircleShape))
        }
    }
}

private const val MAX_STACKED = 4

/** "12 days without waste, together" and the month in numbers; opens the statistics. */
@Composable
private fun TogetherRow(impact: HouseholdImpact, onClick: () -> Unit) {
    ListRow(
        title = if (impact.streakDays > 0) {
            pluralStringResource(R.plurals.household_streak_title, impact.streakDays, impact.streakDays)
        } else {
            stringResource(R.string.household_streak_zero)
        },
        subtitle = stringResource(R.string.household_month_summary, impact.monthEaten, impact.monthWasted),
        leading = { SproutMark(stage = impact.sproutStage, size = 36.dp, reached = impact.streakDays > 0) },
        trailing = {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        },
        onClick = onClick,
    )
}

/** Members with their roles; the owner can remove others, a member can leave. */
@Composable
internal fun MembersCard(
    household: Household,
    myEmail: String?,
    isWorking: Boolean,
    onRemove: (String) -> Unit,
    onLeave: () -> Unit,
) {
    var confirmLeave by rememberSaveable { mutableStateOf(false) }
    var confirmRemove by rememberSaveable { mutableStateOf<String?>(null) }
    FamilyCard(title = stringResource(R.string.household_members_title)) {
        household.members.forEachIndexed { index, member ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            MemberRow(
                member = member,
                isMe = member.email.equals(myEmail, ignoreCase = true),
                canRemove = household.role == HouseholdRole.OWNER && !member.isOwner,
                enabled = !isWorking,
                onRemove = { confirmRemove = member.email },
            )
        }
        if (household.role == HouseholdRole.MEMBER) {
            // Rare and asks first: a quiet text action, not a big outlined button.
            // Only opens the confirmation, so a background refresh doesn't grey it out.
            FrizzyLinkButton(
                text = stringResource(R.string.household_leave),
                onClick = { confirmLeave = true },
                color = MaterialTheme.colorScheme.error,
            )
        }
    }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text(stringResource(R.string.household_leave_title)) },
            text = { Text(stringResource(R.string.household_leave_message)) },
            confirmButton = {
                FrizzyTextButton(onClick = { confirmLeave = false; onLeave() }) {
                    Text(stringResource(R.string.household_leave), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { FrizzyTextButton(onClick = { confirmLeave = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
    confirmRemove?.let { email ->
        AlertDialog(
            onDismissRequest = { confirmRemove = null },
            title = { Text(stringResource(R.string.household_remove, displayName(email))) },
            text = { Text(stringResource(R.string.household_remove_message)) },
            confirmButton = {
                FrizzyTextButton(onClick = { confirmRemove = null; onRemove(email) }) {
                    Text(stringResource(R.string.household_remove_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { FrizzyTextButton(onClick = { confirmRemove = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun MemberRow(member: HouseholdMember, isMe: Boolean, canRemove: Boolean, enabled: Boolean, onRemove: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Avatar(email = member.email, size = 40)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = displayName(member.email),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            // The owner is named in words, not with a crown.
            Text(
                text = if (member.isOwner) stringResource(R.string.household_role_owner) + ", " + member.email else member.email,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (isMe) {
            Text(
                text = stringResource(R.string.household_you),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        if (canRemove) {
            IconButton(onClick = onRemove, enabled = enabled) {
                Icon(
                    painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.household_remove, member.email),
                    tint = MaterialTheme.colorScheme.outline,
                )
            }
        }
    }
}

/** The invite code, big and easy to read out, with copy and share. */
@Composable
internal fun InviteCard(household: Household, isWorking: Boolean, onCreateInvite: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val appInfo = LocalAppInfo.current
    val invite = household.invite
    FamilyCard(title = stringResource(R.string.household_invite_title)) {
        if (invite != null) {
            val spaced = invite.code.chunked(4).joinToString(" ")
            // The code as a ticket on the leaf hero: big, spaced, easy to read out loud.
            val extended = MaterialTheme.extendedColors
            Surface(
                shape = FrizzyShapes.L,
                color = extended.hero,
                contentColor = extended.onHero,
                border = BorderStroke(1.5.dp, extended.heroBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.household_code),
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.onHeroVariant,
                        )
                        Text(
                            text = spaced,
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Monospace, letterSpacing = 3.sp),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    FrizzyTonalButton(onClick = { copyToClipboard(context, invite.code) }) {
                        Text(stringResource(R.string.household_copy))
                    }
                }
            }
            Text(
                text = stringResource(R.string.household_invite_valid) + " " + stringResource(R.string.household_limit, household.maxMembers),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = stringResource(R.string.household_invite_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FrizzyTonalButton(onClick = onCreateInvite, enabled = !isWorking, modifier = Modifier.weight(1f)) {
                Text(stringResource(if (invite == null) R.string.household_invite else R.string.household_invite_new), maxLines = 1)
            }
            if (invite != null) {
                FrizzyButton(
                    onClick = {
                        val text = resources.getString(
                            R.string.household_share_message,
                            invite.code.chunked(4).joinToString(" "),
                            appInfo.playStoreInviteUrl(invite.code),
                        )
                        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
                        context.startActivity(Intent.createChooser(send, null))
                    },
                    modifier = Modifier.weight(1f),
                ) { Text(stringResource(R.string.household_share), maxLines = 1) }
            }
        }
    }
}

/** Joining someone else's household with their code; only while not in one. */
@Composable
internal fun JoinCard(initialCode: String, isWorking: Boolean, onJoin: (String) -> Unit) {
    var code by rememberSaveable(initialCode) { mutableStateOf(initialCode) }
    FamilyCard(title = stringResource(R.string.household_join_title)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = code,
                onValueChange = { code = it.uppercase().take(INVITE_INPUT_LENGTH) },
                label = { Text(stringResource(R.string.household_code)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Done),
                textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace, letterSpacing = 2.sp),
                shape = FrizzyShapes.L,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            FrizzyButton(onClick = { onJoin(code) }, enabled = !isWorking && code.isNotBlank(), modifier = Modifier.height(56.dp)) {
                Text(stringResource(R.string.household_join))
            }
        }
    }
}

/** Signed out, a code from an invite link waits here; otherwise, what to do first. */
@Composable
internal fun HouseholdSignInHint(linkCode: String) {
    Text(
        text = if (linkCode.isNotEmpty()) {
            stringResource(R.string.household_code_ready, linkCode.chunked(4).joinToString(" "))
        } else {
            stringResource(R.string.household_sign_in_first)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

/** Loading spinner, or the error with a retry, while there is no household to show yet. */
@Composable
internal fun HouseholdStatus(state: HouseholdUiState, onRetry: () -> Unit, onOpenPremium: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
        if (state.household == null && state.isWorking) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
            }
        }
        state.errorRes?.let { error ->
            Text(stringResource(error), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            if (state.household == null) FrizzyTextButton(onClick = onRetry) { Text(stringResource(R.string.scanner_action_retry)) }
        }
        if (state.errorRes == R.string.household_error_full_free) {
            PremiumNudge(message = stringResource(R.string.premium_nudge_family), onOpenPremium = onOpenPremium)
        }
    }
}

/**
 * The building block of the family tab: the title above a rounded white card, like the
 * settings' sections and the shopping list's aisles.
 */
@Composable
internal fun FamilyCard(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(FrizzySpacing.XS)) {
        SectionTitle(title)
        ShelfieCard(modifier = Modifier.fillMaxWidth(), shape = FrizzyShapes.L) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                content()
            }
        }
    }
}

/** A round initial in a colour of its own, stable per person; see [MemberAvatar]. */
@Composable
internal fun Avatar(email: String, size: Int) = MemberAvatar(email = email, size = size.dp)

private fun copyToClipboard(context: Context, code: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Frizzy", code))
}


/** 8 characters, plus room for a space or dash pasted from the shared message. */
private const val INVITE_INPUT_LENGTH = 9
