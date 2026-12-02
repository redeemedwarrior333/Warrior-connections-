package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MembershipTier(
    val displayName: String,
    val badgeLabel: String,
    val rank: Int
) {
    FREE("Free Warrior", "FREE", 0),
    PLUS("Warrior Plus", "PLUS", 1),
    ELITE("Warrior Elite", "ELITE", 2),
    ROYAL("Warrior Royal", "ROYAL", 3);

    companion object {
        fun fromString(raw: String?): MembershipTier =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FREE
    }
}

enum class BillingCycle(val label: String) {
    MONTHLY("Monthly"),
    ANNUAL("Annual");

    companion object {
        fun fromString(raw: String?): BillingCycle =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MONTHLY
    }
}

enum class SubscriptionStatus(val label: String) {
    ACTIVE("Active"),
    TRIAL("Free Trial"),
    GRACE_PERIOD("Grace Period"),
    CANCELLED("Cancelled"),
    EXPIRED("Expired");

    companion object {
        fun fromString(raw: String?): SubscriptionStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

enum class SwipeDecision {
    LIKE, SUPER_LIKE, PASS, FAVORITE;

    companion object {
        fun fromString(raw: String?): SwipeDecision =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PASS
    }
}

enum class ChatMessageType {
    TEXT, PHOTO_NOTE, VOICE_NOTE, VIDEO_INVITE;

    companion object {
        fun fromString(raw: String?): ChatMessageType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: TEXT
    }
}

@Keep
@IgnoreExtraProperties
data class DiscoveryProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val age: Long = 18L,
    val cityRegion: String = "",
    val maxDistanceMiles: Long = 50L,
    val genderIdentity: String = "",
    val interestedIn: List<String> = emptyList(),
    val relationshipOrientation: String = "",
    val relationshipIntention: String = "",
    val bio: String = "",
    val interests: List<String> = emptyList(),
    val lifestyleSummary: String = "",
    val personalityTraits: List<String> = emptyList(),
    val communicationStyle: String = "",
    val relationshipValues: List<String> = emptyList(),
    val familyPreference: String = "",
    val faithPreference: String = "",
    val photoUris: List<String> = emptyList(),
    val videoIntroCaption: String = "",
    val membershipTier: String = "FREE",
    val photoVerified: Boolean = false,
    val identityVerified: Boolean = false,
    val visibility: String = "visible",
    val spotlightActiveUntilMs: Long = 0L,
    val showcase: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserAccountSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val ageConfirmed18Plus: Boolean = false,
    val membershipTier: String = "FREE",
    val billingCycle: String = "MONTHLY",
    val subscriptionStatus: String = "ACTIVE",
    val autoRenew: Boolean = false,
    val spotlightCredits: Long = 0L,
    val boostCredits: Long = 0L,
    val dailyLikesUsed: Long = 0L,
    val dailyLikesDate: String = "",
    val notifyMatches: Boolean = true,
    val notifyLikes: Boolean = true,
    val notifyMessages: Boolean = true,
    val notifyProfileViews: Boolean = true,
    val notifyBilling: Boolean = true,
    val notifyEvents: Boolean = true,
    val notifySecurity: Boolean = true,
    val hideDistance: Boolean = false,
    val readReceiptsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SwipeAction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetUserId: String = "",
    val targetDisplayName: String = "",
    val action: String = "PASS",
    val compatibilityScore: Long = 0L,
    val compatibilityReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class IncomingLike(
    @DocumentId val id: String = "",
    val senderUserId: String = "",
    val senderName: String = "",
    val senderCity: String = "",
    val senderAge: Long = 18L,
    val superLike: Boolean = false,
    val compatibilityScore: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BlockEdge(
    @DocumentId val id: String = "",
    val blockerId: String = "",
    val blockedId: String = "",
    val blockedName: String = "",
    val reason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchConnection(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val compatibilityScore: Long = 0L,
    val compatibilitySummary: String = "",
    val lastMessagePreview: String = "",
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val senderId: String = "",
    val recipientId: String = "",
    val text: String = "",
    val messageType: String = "TEXT",
    val readByRecipient: Boolean = false,
    val flaggedHarassment: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val topic: String = "",
    val title: String = "",
    val body: String = "",
    val likeCount: Long = 0L,
    val status: String = "published",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VirtualEvent(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val hostName: String = "",
    val category: String = "",
    val scheduleLabel: String = "",
    val requiredTier: String = "FREE",
    val ticketPriceUsd: Double = 0.0,
    val rsvpCount: Long = 0L,
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SafetyReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reportedUserId: String = "",
    val reportedName: String = "",
    val category: String = "",
    val details: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MembershipPlanConfig(
    @DocumentId val id: String = "",
    val plusMonthlyUsd: Double = 9.99,
    val plusAnnualUsd: Double = 89.99,
    val eliteMonthlyUsd: Double = 19.99,
    val eliteAnnualUsd: Double = 179.99,
    val royalMonthlyUsd: Double = 34.99,
    val royalAnnualUsd: Double = 299.99,
    val freeTrialDays: Long = 7L,
    val gracePeriodDays: Long = 3L,
    val freeDailyLikeLimit: Long = 10L,
    val freeDailyCoachLimit: Long = 5L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PromoCode(
    @DocumentId val id: String = "",
    val code: String = "",
    val grantTier: String = "ELITE",
    val discountPercent: Long = 100L,
    val durationDays: Long = 30L,
    val active: Boolean = true,
    val redemptionCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PurchaseReceipt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "",
    val itemTitle: String = "",
    val amountUsd: Double = 0.0,
    val billingCycle: String = "ONE_TIME",
    val status: String = "COMPLETED",
    val promoCodeUsed: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val actorId: String = "",
    val category: String = "",
    val title: String = "",
    val body: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiUsageLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val feature: String = "",
    val modelName: String = "",
    val estimatedTokens: Long = 0L,
    val estimatedCostUsd: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class CompatibilityInsight(
    val score: Int,
    val headline: String,
    val sharedStrengths: List<String>,
    val conversationStarter: String,
    val explanation: String
)

data class CoachMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class DiscoveryFilters(
    val minAge: Int = 18,
    val maxAge: Int = 65,
    val maxDistanceMiles: Int = 250,
    val intentionFilter: String = "All",
    val verifiedOnly: Boolean = false,
    val keyword: String = ""
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
