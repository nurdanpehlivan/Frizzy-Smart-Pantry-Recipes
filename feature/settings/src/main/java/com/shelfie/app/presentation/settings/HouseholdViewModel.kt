package com.shelfie.app.presentation.settings

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shelfie.app.core.ui.R
import com.shelfie.app.domain.model.Household
import com.shelfie.app.domain.model.HouseholdActivity
import com.shelfie.app.domain.model.HouseholdException
import com.shelfie.app.domain.model.HouseholdRole
import com.shelfie.app.domain.model.StatisticsPeriod
import com.shelfie.app.domain.repository.AccountRepository
import com.shelfie.app.domain.repository.HouseholdRepository
import com.shelfie.app.domain.usecase.ObserveStatisticsUseCase
import com.shelfie.app.domain.usecase.ObserveWasteFreeStreakUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

data class HouseholdUiState(
    val isSignedIn: Boolean = false,
    val household: Household? = null,
    val isWorking: Boolean = false,
    @param:StringRes val errorRes: Int? = null,
    /** Set right after joining: the shared data is on its way to this phone. */
    val justJoined: Boolean = false,
    /** A code from an invite link, to fill in; it waits through signing in. */
    val linkCode: String = "",
    /** The household's recent events, newest first; `null` until loaded. */
    val activity: List<HouseholdActivity>? = null,
    /** Older events can be loaded ([HouseholdViewModel.loadMoreActivity]). */
    val hasMoreActivity: Boolean = false,
    val isLoadingMoreActivity: Boolean = false,
) {
    val isShared: Boolean get() = household != null && household.role != HouseholdRole.NONE
}

/** What the household achieved together: the shared streak and this month's eaten vs thrown. */
data class HouseholdImpact(val streakDays: Int, val monthEaten: Int, val monthWasted: Int, val sproutStage: Int = 1)

@HiltViewModel
class HouseholdViewModel @Inject constructor(
    private val householdRepository: HouseholdRepository,
    accountRepository: AccountRepository,
    savedStateHandle: SavedStateHandle,
    observeWasteFreeStreak: ObserveWasteFreeStreakUseCase,
    observeStatistics: ObserveStatisticsUseCase,
    clock: Clock,
) : ViewModel() {

    /**
     * The household's streak and month, from the shared pantry; `null` before it was used.
     * Today is read once: the family tab is short-lived enough not to need a midnight ticker.
     */
    val impact: StateFlow<HouseholdImpact?> = combine(
        observeWasteFreeStreak.summary(LocalDate.now(clock)),
        observeStatistics(StatisticsPeriod.MONTH),
    ) { streak, month ->
        streak?.let { HouseholdImpact(it.current, month.rescuedCount, month.wastedCount, it.sproutStage) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** The settings route's `joinCode` argument, set when an invite link opened the app. */
    private val linkCode: String = savedStateHandle.get<String>(JOIN_CODE_ARG).orEmpty()

    private val _uiState = MutableStateFlow(HouseholdUiState(linkCode = linkCode))
    val uiState: StateFlow<HouseholdUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            accountRepository.account.map { it != null }.distinctUntilChanged().collect { signedIn ->
                _uiState.value = HouseholdUiState(isSignedIn = signedIn, linkCode = linkCode)
                if (signedIn) refresh()
            }
        }
    }

    /** Reloads members and the invite, e.g. when the screen comes back after someone joined. */
    fun refresh() {
        if (!_uiState.value.isSignedIn || _uiState.value.isWorking) return
        run { householdRepository.household() }
    }

    fun createInvite() = run {
        householdRepository.createInvite().map { invite ->
            checkNotNull(_uiState.value.household).copy(invite = invite)
        }
    }

    fun join(code: String) = run(joining = true) { householdRepository.join(code) }

    fun leave() = run { householdRepository.leave() }

    fun remove(email: String) = run { householdRepository.removeMember(email) }

    private fun run(joining: Boolean = false, action: suspend () -> Result<Household>) {
        _uiState.update { it.copy(isWorking = true, errorRes = null) }
        viewModelScope.launch {
            action()
                .onSuccess { household ->
                    _uiState.update { it.copy(household = household, isWorking = false, justJoined = joining || it.justJoined) }
                    if (household.role != HouseholdRole.NONE) loadActivity()
                }
                .onFailure { error -> _uiState.update { it.copy(isWorking = false, errorRes = error.toMessageRes()) } }
        }
    }

    /** The feed is on screen whenever it loads, so loading it also marks it seen. */
    private suspend fun loadActivity() {
        householdRepository.newestActivity().onSuccess { page ->
            _uiState.update { it.copy(activity = page.events, hasMoreActivity = page.hasMore) }
            householdRepository.markActivitySeen()
        }
    }

    /** The next older page, when the list has been scrolled to its end. */
    fun loadMoreActivity() {
        val state = _uiState.value
        val oldest = state.activity?.lastOrNull()?.id ?: return
        if (!state.hasMoreActivity || state.isLoadingMoreActivity) return
        _uiState.update { it.copy(isLoadingMoreActivity = true) }
        viewModelScope.launch {
            householdRepository.olderActivity(oldest)
                .onSuccess { page ->
                    _uiState.update { s ->
                        val known = s.activity.orEmpty().mapTo(HashSet()) { it.id }
                        s.copy(
                            activity = s.activity.orEmpty() + page.events.filter { it.id !in known },
                            hasMoreActivity = page.hasMore,
                            isLoadingMoreActivity = false,
                        )
                    }
                }
                // Stays possible to try again by scrolling.
                .onFailure { _uiState.update { it.copy(isLoadingMoreActivity = false) } }
        }
    }

    private companion object {
        const val JOIN_CODE_ARG = "joinCode"
    }

    private fun Throwable.toMessageRes(): Int = when (this) {
        is HouseholdException.InvalidCode -> R.string.household_error_code
        is HouseholdException.Conflict -> when {
            serverMessage?.contains("Premium", ignoreCase = true) == true -> R.string.household_error_full_free
            serverMessage?.contains("full", ignoreCase = true) == true -> R.string.household_error_full
            serverMessage?.contains("own household", ignoreCase = true) == true -> R.string.household_error_own
            else -> R.string.household_error_has_members
        }
        is HouseholdException.Network -> R.string.account_error_network
        else -> R.string.account_error_server
    }
}
