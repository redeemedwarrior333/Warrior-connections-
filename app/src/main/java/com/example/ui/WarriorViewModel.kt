package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.WarriorAiService
import com.example.data.AppNotification
import com.example.data.BlockEdge
import com.example.data.ChatMessage
import com.example.data.ChatMessageType
import com.example.data.CoachMessage
import com.example.data.CommunityPost
import com.example.data.CompatibilityEngine
import com.example.data.CompatibilityInsight
import com.example.data.DiscoveryFilters
import com.example.data.DiscoveryProfile
import com.example.data.IncomingLike
import com.example.data.MatchConnection
import com.example.data.MembershipPlanConfig
import com.example.data.MembershipTier
import com.example.data.OwnerAnalyticsSnapshot
import com.example.data.PurchaseReceipt
import com.example.data.SafetyContentFilter
import com.example.data.SwipeAction
import com.example.data.SwipeDecision
import com.example.data.UiState
import com.example.data.UserAccountSettings
import com.example.data.VirtualEvent
import com.example.data.WarriorRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class WarriorViewModel(
    private val repository: WarriorRepository,
    private val aiService: WarriorAiService,
    val currentUserId: String
) : ViewModel() {

    companion object {
        private const val TAG = "WarriorVM"
        private const val STOP_TIMEOUT_MS = 5000L
    }

    val isOwner: Boolean = repository.isCurrentUserOwner()

    private fun <T> Flow<T>.toUiState(initial: UiState<T> = UiState.Loading): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Stream error in WarriorViewModel", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to sync data"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = initial
            )

    val accountSettings: StateFlow<UiState<UserAccountSettings?>> =
        repository.observeAccountSettings(currentUserId).toUiState()

    val ownProfile: StateFlow<UiState<DiscoveryProfile?>> =
        repository.observeOwnProfile(currentUserId).toUiState()

    val discoveryProfiles: StateFlow<UiState<List<DiscoveryProfile>>> =
        repository.observeVisibleDiscoveryProfiles(currentUserId).toUiState()

    val swipes: StateFlow<UiState<List<SwipeAction>>> =
        repository.observeSwipes(currentUserId).toUiState()

    val incomingLikes: StateFlow<UiState<List<IncomingLike>>> =
        repository.observeIncomingLikes(currentUserId).toUiState()

    val matches: StateFlow<UiState<List<MatchConnection>>> =
        repository.observeMatches(currentUserId).toUiState()

    val blocks: StateFlow<UiState<List<BlockEdge>>> =
        repository.observeBlocks(currentUserId).toUiState()

    val communityPosts: StateFlow<UiState<List<CommunityPost>>> =
        repository.observeCommunityPosts(currentUserId).toUiState()

    val virtualEvents: StateFlow<UiState<List<VirtualEvent>>> =
        repository.observeVirtualEvents(currentUserId).toUiState()

    val planConfig: StateFlow<UiState<MembershipPlanConfig>> =
        repository.observeMembershipPlanConfig(currentUserId).toUiState()

    val purchaseHistory: StateFlow<UiState<List<PurchaseReceipt>>> =
        repository.observePurchaseHistory(currentUserId).toUiState()

    val notifications: StateFlow<UiState<List<AppNotification>>> =
        repository.observeNotifications(currentUserId).toUiState()

    private val _activeMatchId = MutableStateFlow<String?>(null)
    val activeMatchId: StateFlow<String?> = _activeMatchId.asStateFlow()

    val activeMessages: StateFlow<UiState<List<ChatMessage>>> = _activeMatchId
        .flatMapLatest { matchId ->
            if (matchId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeMessages(matchId, currentUserId)
        }
        .toUiState(initial = UiState.Success(emptyList()))

    private val _filters = MutableStateFlow(DiscoveryFilters())
    val filters: StateFlow<DiscoveryFilters> = _filters.asStateFlow()

    private val _lastSkippedUserId = MutableStateFlow<String?>(null)
    val lastSkippedUserId: StateFlow<String?> = _lastSkippedUserId.asStateFlow()

    private val _aiInsightsByUser = MutableStateFlow<Map<String, CompatibilityInsight>>(emptyMap())
    val aiInsightsByUser: StateFlow<Map<String, CompatibilityInsight>> = _aiInsightsByUser.asStateFlow()

    private val _aiInsightLoadingUserId = MutableStateFlow<String?>(null)
    val aiInsightLoadingUserId: StateFlow<String?> = _aiInsightLoadingUserId.asStateFlow()

    private val _coachMessages = MutableStateFlow(
        listOf(
            CoachMessage(
                id = "welcome_coach",
                isUser = false,
                text = "Welcome to Warrior Love Coach! I'm your AI dating & relationship companion by Redeemed Warrior. Ask me to polish your bio, brainstorm warm conversation starters, prepare for a first date, or spot red flags and set healthy boundaries. (Note: I'm an AI companion — I never replace your own judgment or guarantee anyone's intentions.)"
            )
        )
    )
    val coachMessages: StateFlow<List<CoachMessage>> = _coachMessages.asStateFlow()

    private val _coachStreamingText = MutableStateFlow<String?>(null)
    val coachStreamingText: StateFlow<String?> = _coachStreamingText.asStateFlow()

    private val _coachBusy = MutableStateFlow(false)
    val coachBusy: StateFlow<Boolean> = _coachBusy.asStateFlow()

    private val _coachError = MutableStateFlow<String?>(null)
    val coachError: StateFlow<String?> = _coachError.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _newMatchPopup = MutableStateFlow<String?>(null)
    val newMatchPopup: StateFlow<String?> = _newMatchPopup.asStateFlow()

    private val _ownerAnalytics = MutableStateFlow<UiState<OwnerAnalyticsSnapshot>>(UiState.Loading)
    val ownerAnalytics: StateFlow<UiState<OwnerAnalyticsSnapshot>> = _ownerAnalytics.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureAccountInitialized(ageConfirmed = true)
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun dismissMatchPopup() {
        _newMatchPopup.value = null
    }

    fun selectMatch(matchId: String?) {
        _activeMatchId.value = matchId
    }

    fun updateFilters(newFilters: DiscoveryFilters) {
        _filters.value = newFilters
    }

    fun saveProfile(profile: DiscoveryProfile, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.saveProfile(profile)
            result.onSuccess {
                _statusMessage.value = "Warrior profile saved."
                onSuccess()
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Failed to save profile."
            }
        }
    }

    fun requestAiBioPolish(
        currentBio: String,
        interests: List<String>,
        values: List<String>,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            _statusMessage.value = "Polishing bio with Warrior Love Coach..."
            try {
                val polished = aiService.rewriteBio(currentBio, interests, values)
                repository.logAiUsage("BIO_REWRITE", (polished.length / 4L).coerceAtLeast(80L))
                onResult(polished)
                _statusMessage.value = "Bio polished! Review and save when ready."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = e.localizedMessage ?: "Unable to polish bio right now."
            }
        }
    }

    fun swipeCandidate(candidate: DiscoveryProfile, decision: SwipeDecision) {
        val me = (ownProfile.value as? UiState.Success)?.data
        if (me == null) {
            _statusMessage.value = "Create your dating profile first to like or match."
            return
        }
        val settings = (accountSettings.value as? UiState.Success)?.data
        val config = (planConfig.value as? UiState.Success)?.data ?: MembershipPlanConfig()
        val insight = _aiInsightsByUser.value[candidate.userId]
            ?: CompatibilityEngine.computeDeterministicCompatibility(me, candidate)

        viewModelScope.launch {
            val result = repository.recordSwipe(
                currentUserProfile = me,
                candidate = candidate,
                decision = decision,
                insight = insight,
                accountSettings = settings,
                freeDailyLikeLimit = config.freeDailyLikeLimit
            )
            result.onSuccess { matched ->
                if (decision == SwipeDecision.PASS) {
                    _lastSkippedUserId.value = candidate.userId
                } else {
                    _lastSkippedUserId.value = null
                }
                if (matched) {
                    _newMatchPopup.value = "You and ${candidate.displayName} are a Mutual Match!"
                } else if (decision == SwipeDecision.FAVORITE) {
                    _statusMessage.value = "${candidate.displayName} saved to Favorites."
                }
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Unable to record decision."
            }
        }
    }

    fun rewindLastSkip() {
        val targetId = _lastSkippedUserId.value ?: return
        val settings = (accountSettings.value as? UiState.Success)?.data
        val tier = MembershipTier.fromString(settings?.membershipTier)
        if (tier == MembershipTier.FREE) {
            _statusMessage.value = "Rewind requires Warrior Plus, Elite, or Royal."
            return
        }
        viewModelScope.launch {
            repository.rewindSwipe(targetId)
                .onSuccess {
                    _lastSkippedUserId.value = null
                    _statusMessage.value = "Rewound last skip."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Rewind failed."
                }
        }
    }

    fun requestDeepAiCompatibility(candidate: DiscoveryProfile) {
        val me = (ownProfile.value as? UiState.Success)?.data ?: return
        val settings = (accountSettings.value as? UiState.Success)?.data
        val tier = MembershipTier.fromString(settings?.membershipTier)
        if (tier.rank < MembershipTier.ELITE.rank && !isOwner) {
            _statusMessage.value = "Deep AI Compatibility Insights unlock on Warrior Elite & Royal. Showing baseline match breakdown."
            val baseline = CompatibilityEngine.computeDeterministicCompatibility(me, candidate)
            _aiInsightsByUser.value = _aiInsightsByUser.value + (candidate.userId to baseline)
            return
        }
        viewModelScope.launch {
            _aiInsightLoadingUserId.value = candidate.userId
            try {
                val insight = aiService.analyzeCompatibility(me, candidate)
                _aiInsightsByUser.value = _aiInsightsByUser.value + (candidate.userId to insight)
                repository.logAiUsage("MATCHMAKER_INSIGHT", 420L)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = e.localizedMessage ?: "AI Matchmaker could not analyze right now."
            } finally {
                _aiInsightLoadingUserId.value = null
            }
        }
    }

    fun sendCoachMessage(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _coachBusy.value) return

        val settings = (accountSettings.value as? UiState.Success)?.data
        val tier = MembershipTier.fromString(settings?.membershipTier)
        val config = (planConfig.value as? UiState.Success)?.data ?: MembershipPlanConfig()
        val userMessageCount = _coachMessages.value.count { it.isUser }
        if (tier.rank < MembershipTier.ELITE.rank && !isOwner && userMessageCount >= config.freeDailyCoachLimit) {
            _coachError.value = "Free/Plus includes ${config.freeDailyCoachLimit} AI Coach turns per session. Upgrade to Warrior Elite or Royal for unlimited coaching."
            return
        }

        _coachError.value = null
        val userMsg = CoachMessage(id = UUID.randomUUID().toString(), isUser = true, text = clean)
        val historyBefore = _coachMessages.value.map { it.isUser to it.text }
        _coachMessages.value = _coachMessages.value + userMsg
        _coachBusy.value = true
        _coachStreamingText.value = ""

        val profile = (ownProfile.value as? UiState.Success)?.data
        viewModelScope.launch {
            var latestReply = ""
            try {
                aiService.streamCoachReply(clean, historyBefore, profile).collect { partial ->
                    latestReply = partial
                    _coachStreamingText.value = partial
                }
                if (latestReply.isNotBlank()) {
                    _coachMessages.value = _coachMessages.value + CoachMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = latestReply
                    )
                    repository.logAiUsage("LOVE_COACH", (latestReply.length / 4L).coerceAtLeast(120L))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _coachError.value = e.localizedMessage ?: "Warrior Love Coach encountered an error."
            } finally {
                _coachStreamingText.value = null
                _coachBusy.value = false
            }
        }
    }

    fun sendChatMessage(match: MatchConnection, text: String, type: ChatMessageType = ChatMessageType.TEXT) {
        val screening = SafetyContentFilter.screenText(text)
        if (screening.isScamWarning) {
            _statusMessage.value = screening.warningMessage
        }
        viewModelScope.launch {
            repository.sendMessage(match, text, type)
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Message could not be sent (user may be blocked or unmatched)."
                }
        }
    }

    fun unmatch(matchId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.unmatch(matchId)
                .onSuccess {
                    _activeMatchId.value = null
                    _statusMessage.value = "Connection unmatched."
                    onDone()
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to unmatch."
                }
        }
    }

    fun blockUser(blockedUserId: String, blockedName: String, reason: String) {
        viewModelScope.launch {
            repository.blockMember(blockedUserId, blockedName, reason)
                .onSuccess {
                    _statusMessage.value = "$blockedName has been blocked and can no longer message you."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to block user."
                }
        }
    }

    fun unblockUser(blockId: String) {
        viewModelScope.launch {
            repository.unblockMember(blockId)
                .onSuccess { _statusMessage.value = "Member unblocked." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to unblock." }
        }
    }

    fun submitSafetyReport(reportedUserId: String, reportedName: String, category: String, details: String) {
        viewModelScope.launch {
            repository.submitSafetyReport(reportedUserId, reportedName, category, details)
                .onSuccess {
                    _statusMessage.value = "Safety report submitted. Thank you for helping keep Warrior Connections safe."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to submit report."
                }
        }
    }

    fun toggleSelfVerification(photoVerified: Boolean, identityVerified: Boolean) {
        viewModelScope.launch {
            repository.requestSelfVerification(photoVerified, identityVerified)
                .onSuccess { _statusMessage.value = "Verification badges updated." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Unable to update verification." }
        }
    }

    fun createCommunityPost(topic: String, title: String, body: String) {
        val myName = (ownProfile.value as? UiState.Success)?.data?.displayName ?: "Warrior Member"
        viewModelScope.launch {
            repository.createCommunityPost(myName, topic, title, body)
                .onSuccess { _statusMessage.value = "Discussion published to Warrior Community." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not publish post." }
        }
    }

    fun likeCommunityPost(postId: String) {
        viewModelScope.launch {
            repository.likeCommunityPost(postId)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not like post." }
        }
    }

    fun rsvpToEvent(eventId: String) {
        val myName = (ownProfile.value as? UiState.Success)?.data?.displayName ?: "Warrior Member"
        viewModelScope.launch {
            repository.rsvpToEvent(eventId, myName)
                .onSuccess { _statusMessage.value = "RSVP confirmed for virtual event!" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not RSVP." }
        }
    }

    fun redeemPromoCode(code: String) {
        viewModelScope.launch {
            repository.redeemPromoCode(code)
                .onSuccess { promo ->
                    _statusMessage.value = "Promo ${promo.code} redeemed! Warrior ${promo.grantTier} unlocked for ${promo.durationDays} days."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Invalid or expired promo code."
                }
        }
    }

    fun cancelOrDowngradeSubscription(cancelOnly: Boolean) {
        viewModelScope.launch {
            repository.downgradeToFreeOrCancel(cancelOnly)
                .onSuccess {
                    _statusMessage.value = if (cancelOnly) {
                        "Auto-renewal cancelled."
                    } else {
                        "Switched to Free Warrior."
                    }
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Subscription update failed."
                }
        }
    }

    fun activateSpotlightOrBoost(isSpotlight: Boolean) {
        viewModelScope.launch {
            repository.activateSpotlightOrBoost(isSpotlight)
                .onSuccess {
                    _statusMessage.value = if (isSpotlight) {
                        "Profile Spotlight activated for 60 minutes!"
                    } else {
                        "Profile Boost activated for 60 minutes!"
                    }
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Unable to activate credit."
                }
        }
    }

    fun updateNotificationAndPrivacy(
        notifyMatches: Boolean,
        notifyLikes: Boolean,
        notifyMessages: Boolean,
        notifyProfileViews: Boolean,
        notifyBilling: Boolean,
        notifyEvents: Boolean,
        notifySecurity: Boolean,
        hideDistance: Boolean,
        readReceiptsEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.updateNotificationAndPrivacySettings(
                notifyMatches,
                notifyLikes,
                notifyMessages,
                notifyProfileViews,
                notifyBilling,
                notifyEvents,
                notifySecurity,
                hideDistance,
                readReceiptsEnabled
            ).onSuccess {
                _statusMessage.value = "Privacy & notification preferences saved."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Failed to update settings."
            }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteOwnAccount()
                .onSuccess {
                    _statusMessage.value = "Profile and account data deleted."
                    onDeleted()
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to delete account."
                }
        }
    }

    // --- OWNER ADMIN ACTIONS ---

    fun refreshOwnerAnalytics() {
        if (!isOwner) return
        viewModelScope.launch {
            _ownerAnalytics.value = UiState.Loading
            repository.loadOwnerAnalytics()
                .onSuccess { _ownerAnalytics.value = UiState.Success(it) }
                .onFailure { _ownerAnalytics.value = UiState.Error(it.localizedMessage ?: "Failed to load owner analytics.") }
        }
    }

    fun updateOwnerPlanConfig(config: MembershipPlanConfig) {
        if (!isOwner) return
        viewModelScope.launch {
            repository.saveMembershipPlanConfig(config)
                .onSuccess {
                    _statusMessage.value = "Membership pricing & platform limits updated live."
                    refreshOwnerAnalytics()
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to save configuration."
                }
        }
    }

    fun createOwnerPromoCode(code: String, tier: String, discount: Long, days: Long) {
        if (!isOwner) return
        viewModelScope.launch {
            repository.createPromoCode(code, tier, discount, days)
                .onSuccess {
                    _statusMessage.value = "Promo code ${code.uppercase()} created."
                    refreshOwnerAnalytics()
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to create promo code."
                }
        }
    }

    fun createOwnerEvent(
        title: String,
        description: String,
        category: String,
        scheduleLabel: String,
        requiredTier: String,
        priceUsd: Double
    ) {
        if (!isOwner) return
        viewModelScope.launch {
            repository.createVirtualEvent(
                title = title,
                description = description,
                hostName = "Redeemed Warrior Host",
                category = category,
                scheduleLabel = scheduleLabel,
                requiredTier = requiredTier,
                ticketPriceUsd = priceUsd
            ).onSuccess {
                _statusMessage.value = "Virtual event published."
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Failed to publish event."
            }
        }
    }

    fun resolveSafetyReport(reportId: String, newStatus: String) {
        if (!isOwner) return
        viewModelScope.launch {
            repository.resolveSafetyReport(reportId, newStatus)
                .onSuccess {
                    _statusMessage.value = "Report marked $newStatus."
                    refreshOwnerAnalytics()
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to update report."
                }
        }
    }

    fun seedOwnerShowcaseData() {
        if (!isOwner) return
        viewModelScope.launch {
            repository.seedShowcaseMembersForOwner()
                .onSuccess {
                    _statusMessage.value = "Showcase profiles, launch promo (WARRIORLAUNCH), and mixer event seeded."
                    refreshOwnerAnalytics()
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to seed showcase data."
                }
        }
    }
}
