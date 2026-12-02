package com.example.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WarriorRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    companion object {
        const val OWNER_EMAIL = "godsredeemedwarrior@gmail.com"
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun isCurrentUserOwner(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(OWNER_EMAIL, ignoreCase = true)
    }

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun <T> Flow<T>.guardFirestoreErrors(
        uid: String,
        operationType: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- ACCOUNT & PRIVATE SETTINGS ---

    fun observeAccountSettings(uid: String): Flow<UserAccountSettings?> = flow {
        val path = "users/$uid/private/account"
        emitAll(
            db.collection("users").document(uid).collection("private").document("account")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserAccountSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .guardFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun ensureAccountInitialized(ageConfirmed: Boolean): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid/private/account"
        return try {
            val docRef = db.collection("users").document(uid).collection("private").document("account")
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "email" to (user.email ?: ""),
                    "ageConfirmed18Plus" to ageConfirmed,
                    "membershipTier" to "FREE",
                    "billingCycle" to "MONTHLY",
                    "subscriptionStatus" to "ACTIVE",
                    "autoRenew" to false,
                    "spotlightCredits" to 0L,
                    "boostCredits" to 0L,
                    "dailyLikesUsed" to 0L,
                    "dailyLikesDate" to todayDateKey(),
                    "notifyMatches" to true,
                    "notifyLikes" to true,
                    "notifyMessages" to true,
                    "notifyProfileViews" to true,
                    "notifyBilling" to true,
                    "notifyEvents" to true,
                    "notifySecurity" to true,
                    "hideDistance" to false,
                    "readReceiptsEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else if (ageConfirmed && existing.getBoolean("ageConfirmed18Plus") != true) {
                docRef.update(
                    mapOf(
                        "ageConfirmed18Plus" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateNotificationAndPrivacySettings(
        notifyMatches: Boolean,
        notifyLikes: Boolean,
        notifyMessages: Boolean,
        notifyProfileViews: Boolean,
        notifyBilling: Boolean,
        notifyEvents: Boolean,
        notifySecurity: Boolean,
        hideDistance: Boolean,
        readReceiptsEnabled: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/private/account"
        return try {
            db.collection("users").document(uid).collection("private").document("account")
                .update(
                    mapOf(
                        "notifyMatches" to notifyMatches,
                        "notifyLikes" to notifyLikes,
                        "notifyMessages" to notifyMessages,
                        "notifyProfileViews" to notifyProfileViews,
                        "notifyBilling" to notifyBilling,
                        "notifyEvents" to notifyEvents,
                        "notifySecurity" to notifySecurity,
                        "hideDistance" to hideDistance,
                        "readReceiptsEnabled" to readReceiptsEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- DATING PROFILES & DISCOVERY ---

    fun observeOwnProfile(uid: String): Flow<DiscoveryProfile?> = flow {
        val path = "discovery_profiles/$uid"
        emitAll(
            db.collection("discovery_profiles").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(DiscoveryProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .guardFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeVisibleDiscoveryProfiles(uid: String): Flow<List<DiscoveryProfile>> = flow {
        val path = "discovery_profiles"
        emitAll(
            db.collection("discovery_profiles")
                .whereEqualTo("visibility", "visible")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DiscoveryProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.userId != uid && it.age >= 18L }
                        .sortedByDescending { it.spotlightActiveUntilMs }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveProfile(profile: DiscoveryProfile): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "discovery_profiles/$uid"
        return try {
            require(profile.displayName.trim().length in 2..40) { "Display name must be 2-40 characters." }
            require(profile.age in 18L..110L) { "Members must be 18 or older." }
            require(profile.cityRegion.trim().length in 2..60) { "Please enter your city or region." }
            require(profile.interestedIn.isNotEmpty()) { "Select who you want to meet." }

            val docRef = db.collection("discovery_profiles").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createMap = mapOf(
                    "userId" to uid,
                    "displayName" to profile.displayName.trim().take(40),
                    "age" to profile.age,
                    "cityRegion" to profile.cityRegion.trim().take(60),
                    "maxDistanceMiles" to profile.maxDistanceMiles.coerceIn(5L, 500L),
                    "genderIdentity" to profile.genderIdentity.ifBlank { "Prefer to share later" }.take(40),
                    "interestedIn" to profile.interestedIn.take(10),
                    "relationshipOrientation" to profile.relationshipOrientation.ifBlank { "Monogamous" }.take(50),
                    "relationshipIntention" to profile.relationshipIntention.ifBlank { "Long-term relationship" }.take(60),
                    "bio" to profile.bio.trim().take(600),
                    "interests" to profile.interests.take(15),
                    "lifestyleSummary" to profile.lifestyleSummary.trim().take(160),
                    "personalityTraits" to profile.personalityTraits.take(10),
                    "communicationStyle" to profile.communicationStyle.trim().take(60),
                    "relationshipValues" to profile.relationshipValues.take(10),
                    "familyPreference" to profile.familyPreference.trim().take(60),
                    "faithPreference" to profile.faithPreference.trim().take(60),
                    "photoUris" to profile.photoUris.take(6),
                    "videoIntroCaption" to profile.videoIntroCaption.trim().take(160),
                    "membershipTier" to "FREE",
                    "photoVerified" to false,
                    "identityVerified" to false,
                    "visibility" to profile.visibility.ifBlank { "visible" },
                    "spotlightActiveUntilMs" to 0L,
                    "showcase" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createMap).await()
            } else {
                val updateMap = mapOf(
                    "displayName" to profile.displayName.trim().take(40),
                    "age" to profile.age,
                    "cityRegion" to profile.cityRegion.trim().take(60),
                    "maxDistanceMiles" to profile.maxDistanceMiles.coerceIn(5L, 500L),
                    "genderIdentity" to profile.genderIdentity.ifBlank { "Prefer to share later" }.take(40),
                    "interestedIn" to profile.interestedIn.take(10),
                    "relationshipOrientation" to profile.relationshipOrientation.ifBlank { "Monogamous" }.take(50),
                    "relationshipIntention" to profile.relationshipIntention.ifBlank { "Long-term relationship" }.take(60),
                    "bio" to profile.bio.trim().take(600),
                    "interests" to profile.interests.take(15),
                    "lifestyleSummary" to profile.lifestyleSummary.trim().take(160),
                    "personalityTraits" to profile.personalityTraits.take(10),
                    "communicationStyle" to profile.communicationStyle.trim().take(60),
                    "relationshipValues" to profile.relationshipValues.take(10),
                    "familyPreference" to profile.familyPreference.trim().take(60),
                    "faithPreference" to profile.faithPreference.trim().take(60),
                    "photoUris" to profile.photoUris.take(6),
                    "videoIntroCaption" to profile.videoIntroCaption.trim().take(160),
                    "visibility" to profile.visibility.ifBlank { "visible" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun requestSelfVerification(photoVerified: Boolean, identityVerified: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "discovery_profiles/$uid"
        return try {
            db.collection("discovery_profiles").document(uid)
                .update(
                    mapOf(
                        "photoVerified" to photoVerified,
                        "identityVerified" to identityVerified,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            createNotification(
                targetUserId = uid,
                category = "SECURITY",
                title = "Verification Updated",
                body = "Your Warrior Connections trust verification status has been updated."
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteOwnAccount(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("discovery_profiles").document(uid).delete().await()
            db.collection("users").document(uid).collection("private").document("account").delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "discovery_profiles/$uid")
            Result.failure(e)
        }
    }

    // --- SWIPES, FAVORITES, INCOMING LIKES & MATCHING ---

    fun observeSwipes(uid: String): Flow<List<SwipeAction>> = flow {
        val path = "users/$uid/swipes"
        emitAll(
            db.collection("users").document(uid).collection("swipes")
                .snapshots()
                .map { snap -> snap.toObjects(SwipeAction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeIncomingLikes(uid: String): Flow<List<IncomingLike>> = flow {
        val path = "users/$uid/likes_received"
        emitAll(
            db.collection("users").document(uid).collection("likes_received")
                .snapshots()
                .map { snap -> snap.toObjects(IncomingLike::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun recordSwipe(
        currentUserProfile: DiscoveryProfile,
        candidate: DiscoveryProfile,
        decision: SwipeDecision,
        insight: CompatibilityInsight,
        accountSettings: UserAccountSettings?,
        freeDailyLikeLimit: Long
    ): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val swipePath = "users/$uid/swipes/${candidate.userId}"
        return try {
            val tier = MembershipTier.fromString(accountSettings?.membershipTier)
            val today = todayDateKey()
            val currentLikesToday = if (accountSettings?.dailyLikesDate == today) accountSettings.dailyLikesUsed else 0L
            if ((decision == SwipeDecision.LIKE || decision == SwipeDecision.SUPER_LIKE) &&
                tier == MembershipTier.FREE &&
                currentLikesToday >= freeDailyLikeLimit
            ) {
                return Result.failure(
                    IllegalStateException("Daily like limit ($freeDailyLikeLimit) reached on Free Warrior. Upgrade to Warrior Plus for unlimited likes.")
                )
            }

            val swipeRef = db.collection("users").document(uid).collection("swipes").document(candidate.userId)
            val swipeData = mapOf(
                "userId" to uid,
                "targetUserId" to candidate.userId,
                "targetDisplayName" to candidate.displayName.take(40),
                "action" to decision.name,
                "compatibilityScore" to insight.score.toLong(),
                "compatibilityReason" to insight.headline.take(400),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            swipeRef.set(swipeData).await()

            var matched = false
            if (decision == SwipeDecision.LIKE || decision == SwipeDecision.SUPER_LIKE) {
                // Update daily likes counter
                db.collection("users").document(uid).collection("private").document("account")
                    .update(
                        mapOf(
                            "dailyLikesUsed" to (currentLikesToday + 1L),
                            "dailyLikesDate" to today,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()

                // Send incoming like to candidate (skip only if blocked)
                val incomingLikeRef = db.collection("users").document(candidate.userId)
                    .collection("likes_received").document(uid)
                runCatching {
                    incomingLikeRef.set(
                        mapOf(
                            "senderUserId" to uid,
                            "senderName" to currentUserProfile.displayName.take(40),
                            "senderCity" to currentUserProfile.cityRegion.take(60),
                            "senderAge" to currentUserProfile.age,
                            "superLike" to (decision == SwipeDecision.SUPER_LIKE),
                            "compatibilityScore" to insight.score.toLong(),
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }

                // Check if candidate already liked us (or if showcase profile auto-reciprocates high compatibility)
                val reciprocalLike = db.collection("users").document(uid)
                    .collection("likes_received").document(candidate.userId).get().await()

                if (reciprocalLike.exists() || (candidate.showcase && insight.score >= 70)) {
                    val sortedUids = listOf(uid, candidate.userId).sorted()
                    val matchId = "${sortedUids[0]}_${sortedUids[1]}"
                    val matchRef = db.collection("matches").document(matchId)
                    val existingMatch = matchRef.get().await()
                    if (!existingMatch.exists()) {
                        matchRef.set(
                            mapOf(
                                "participantUids" to sortedUids,
                                "participantNames" to mapOf(
                                    uid to currentUserProfile.displayName.take(40),
                                    candidate.userId to candidate.displayName.take(40)
                                ),
                                "compatibilityScore" to insight.score.toLong(),
                                "compatibilitySummary" to insight.headline.take(400),
                                "lastMessagePreview" to "New Warrior Match! Say hello.",
                                "status" to "active",
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                        createNotification(
                            targetUserId = uid,
                            category = "MATCH",
                            title = "New Mutual Match!",
                            body = "You and ${candidate.displayName} connected (${insight.score}% compatibility insight)."
                        )
                        matched = true
                    }
                }
            }
            Result.success(matched)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, swipePath)
            Result.failure(e)
        }
    }

    suspend fun rewindSwipe(targetUserId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/swipes/$targetUserId"
        return try {
            db.collection("users").document(uid).collection("swipes").document(targetUserId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- MATCHES, MESSAGING, BLOCKING & UNMATCHING ---

    fun observeMatches(uid: String): Flow<List<MatchConnection>> = flow {
        val path = "matches"
        emitAll(
            db.collection("matches")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MatchConnection::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == "active" }
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMessages(matchId: String, uid: String): Flow<List<ChatMessage>> = flow {
        val path = "matches/$matchId/messages"
        emitAll(
            db.collection("matches").document(matchId).collection("messages")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun sendMessage(
        match: MatchConnection,
        text: String,
        messageType: ChatMessageType = ChatMessageType.TEXT
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val recipientId = match.participantUids.firstOrNull { it != uid }
            ?: return Result.failure(IllegalStateException("Invalid match participants"))
        val path = "matches/${match.id}/messages"
        return try {
            val cleanText = text.trim().take(1000)
            require(cleanText.isNotEmpty()) { "Message cannot be empty." }
            val screening = SafetyContentFilter.screenText(cleanText)

            val msgRef = db.collection("matches").document(match.id).collection("messages").document()
            msgRef.set(
                mapOf(
                    "participantUids" to match.participantUids,
                    "senderId" to uid,
                    "recipientId" to recipientId,
                    "text" to cleanText,
                    "messageType" to messageType.name,
                    "readByRecipient" to false,
                    "flaggedHarassment" to screening.isFlagged,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("matches").document(match.id)
                .update(
                    mapOf(
                        "lastMessagePreview" to cleanText.take(180),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun unmatch(matchId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "matches/$matchId"
        return try {
            db.collection("matches").document(matchId)
                .update(
                    mapOf(
                        "status" to "unmatched",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeBlocks(uid: String): Flow<List<BlockEdge>> = flow {
        val path = "blocks"
        emitAll(
            db.collection("blocks")
                .whereEqualTo("blockerId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(BlockEdge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun blockMember(blockedUserId: String, blockedName: String, reason: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val blockId = "${uid}_$blockedUserId"
        return try {
            db.collection("blocks").document(blockId)
                .set(
                    mapOf(
                        "blockerId" to uid,
                        "blockedId" to blockedUserId,
                        "blockedName" to blockedName.take(40),
                        "reason" to reason.take(200),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "blocks/$blockId")
            Result.failure(e)
        }
    }

    suspend fun unblockMember(blockId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("blocks").document(blockId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "blocks/$blockId")
            Result.failure(e)
        }
    }

    suspend fun submitSafetyReport(
        reportedUserId: String,
        reportedName: String,
        category: String,
        details: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            require(details.trim().length >= 5) { "Please provide at least 5 characters of details." }
            val docRef = db.collection("safety_reports").document()
            docRef.set(
                mapOf(
                    "reporterId" to uid,
                    "reportedUserId" to reportedUserId,
                    "reportedName" to reportedName.take(40),
                    "category" to category.take(60),
                    "details" to details.trim().take(800),
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "safety_reports")
            Result.failure(e)
        }
    }

    // --- COMMUNITY & VIRTUAL EVENTS ---

    fun observeCommunityPosts(uid: String): Flow<List<CommunityPost>> = flow {
        emitAll(
            db.collection("community_posts")
                .whereEqualTo("status", "published")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, "community_posts")
        )
    }

    suspend fun createCommunityPost(
        authorName: String,
        topic: String,
        title: String,
        body: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            require(title.trim().length in 3..120) { "Title must be 3-120 characters." }
            require(body.trim().length in 5..1500) { "Post body must be 5-1500 characters." }
            val docRef = db.collection("community_posts").document()
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName.take(40).ifBlank { "Warrior Member" },
                    "topic" to topic.take(40),
                    "title" to title.trim().take(120),
                    "body" to body.trim().take(1500),
                    "likeCount" to 0L,
                    "status" to "published",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "community_posts")
            Result.failure(e)
        }
    }

    suspend fun likeCommunityPost(postId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("community_posts").document(postId)
                .update(
                    mapOf(
                        "likeCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "community_posts/$postId")
            Result.failure(e)
        }
    }

    fun observeVirtualEvents(uid: String): Flow<List<VirtualEvent>> = flow {
        emitAll(
            db.collection("community_events")
                .whereEqualTo("status", "active")
                .snapshots()
                .map { snap -> snap.toObjects(VirtualEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .guardFirestoreErrors(uid, OperationType.LIST, "community_events")
        )
    }

    suspend fun rsvpToEvent(eventId: String, displayName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val rsvpRef = db.collection("community_events").document(eventId)
                .collection("rsvps").document(uid)
            val existing = rsvpRef.get().await()
            if (!existing.exists()) {
                rsvpRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName.take(40).ifBlank { "Warrior Member" },
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("community_events").document(eventId)
                    .update(
                        mapOf(
                            "rsvpCount" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "community_events/$eventId/rsvps/$uid")
            Result.failure(e)
        }
    }

    // --- MEMBERSHIP PLANS, PROMO CODES, PURCHASES & NOTIFICATIONS ---

    fun observeMembershipPlanConfig(uid: String): Flow<MembershipPlanConfig> = flow {
        emitAll(
            db.collection("app_config").document("membership_plans")
                .snapshots()
                .map { snap ->
                    snap.toObject(MembershipPlanConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: MembershipPlanConfig()
                }
                .guardFirestoreErrors(uid, OperationType.GET, "app_config/membership_plans")
        )
    }

    fun observePurchaseHistory(uid: String): Flow<List<PurchaseReceipt>> = flow {
        emitAll(
            db.collection("purchases")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PurchaseReceipt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, "purchases")
        )
    }

    fun observeNotifications(uid: String): Flow<List<AppNotification>> = flow {
        emitAll(
            db.collection("notifications")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, "notifications")
        )
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("notifications").document(notificationId)
                .update("read", true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "notifications/$notificationId")
            Result.failure(e)
        }
    }

    suspend fun createNotification(
        targetUserId: String,
        category: String,
        title: String,
        body: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("notifications").document()
                .set(
                    mapOf(
                        "userId" to targetUserId,
                        "actorId" to uid,
                        "category" to category.take(30),
                        "title" to title.take(80),
                        "body" to body.take(240),
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "notifications")
            Result.failure(e)
        }
    }

    suspend fun redeemPromoCode(codeInput: String): Result<PromoCode> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val normalized = codeInput.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "")
        if (normalized.length < 3) return Result.failure(IllegalArgumentException("Enter a valid promo code."))
        return try {
            val promoRef = db.collection("promo_codes").document(normalized)
            val snap = promoRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("Promo code '$normalized' was not found."))
            }
            val promo = snap.toObject(PromoCode::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Invalid promo configuration."))
            if (!promo.active) {
                return Result.failure(IllegalStateException("Promo code '$normalized' is no longer active."))
            }

            // Increment redemption count
            promoRef.update(
                mapOf(
                    "redemptionCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Grant tier entitlement
            val bonusCredits = if (promo.grantTier == "ROYAL") 3L else 0L
            db.collection("users").document(uid).collection("private").document("account")
                .update(
                    mapOf(
                        "membershipTier" to promo.grantTier,
                        "subscriptionStatus" to "TRIAL",
                        "spotlightCredits" to FieldValue.increment(bonusCredits),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

            runCatching {
                db.collection("discovery_profiles").document(uid)
                    .update(
                        mapOf(
                            "membershipTier" to promo.grantTier,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            }

            db.collection("purchases").document()
                .set(
                    mapOf(
                        "userId" to uid,
                        "itemType" to "PROMO_SUBSCRIPTION",
                        "itemTitle" to "Warrior ${promo.grantTier} (${promo.durationDays}d Promo)",
                        "amountUsd" to 0.0,
                        "billingCycle" to "PROMO",
                        "status" to "PROMO_GRANTED",
                        "promoCodeUsed" to promo.code,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()

            createNotification(
                targetUserId = uid,
                category = "BILLING",
                title = "Promo Redeemed: ${promo.grantTier}",
                body = "Code ${promo.code} unlocked Warrior ${promo.grantTier} for ${promo.durationDays} days."
            )

            Result.success(promo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "promo_codes/$normalized")
            Result.failure(e)
        }
    }

    suspend fun downgradeToFreeOrCancel(cancelOnly: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val updates = if (cancelOnly) {
                mapOf(
                    "autoRenew" to false,
                    "subscriptionStatus" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "membershipTier" to "FREE",
                    "autoRenew" to false,
                    "subscriptionStatus" to "ACTIVE",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            db.collection("users").document(uid).collection("private").document("account")
                .update(updates).await()
            if (!cancelOnly) {
                runCatching {
                    db.collection("discovery_profiles").document(uid)
                        .update(
                            mapOf(
                                "membershipTier" to "FREE",
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/private/account")
            Result.failure(e)
        }
    }

    suspend fun activateSpotlightOrBoost(isSpotlight: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val accountRef = db.collection("users").document(uid).collection("private").document("account")
            val snap = accountRef.get().await()
            val credits = snap.getLong(if (isSpotlight) "spotlightCredits" else "boostCredits") ?: 0L
            if (credits <= 0L) {
                return Result.failure(IllegalStateException("No ${if (isSpotlight) "Spotlight" else "Boost"} credits available."))
            }
            accountRef.update(
                mapOf(
                    (if (isSpotlight) "spotlightCredits" else "boostCredits") to FieldValue.increment(-1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val activeUntil = System.currentTimeMillis() + (60 * 60 * 1000L)
            db.collection("discovery_profiles").document(uid)
                .update(
                    mapOf(
                        "spotlightActiveUntilMs" to activeUntil,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "discovery_profiles/$uid")
            Result.failure(e)
        }
    }

    // --- AI USAGE TELEMETRY ---

    suspend fun logAiUsage(feature: String, estimatedTokens: Long): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val estCost = (estimatedTokens / 1000.0) * 0.00035
            db.collection("ai_usage_logs").document()
                .set(
                    mapOf(
                        "userId" to uid,
                        "feature" to feature.take(40),
                        "modelName" to "gemini-3.8-flash",
                        "estimatedTokens" to estimatedTokens.coerceIn(0L, 1_000_000L),
                        "estimatedCostUsd" to estCost,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "ai_usage_logs")
            Result.failure(e)
        }
    }

    // --- OWNER ADMIN DASHBOARD (Strictly restricted to verified owner email) ---

    suspend fun loadOwnerAnalytics(): Result<OwnerAnalyticsSnapshot> {
        if (!isCurrentUserOwner()) {
            return Result.failure(SecurityException("Owner authorization required."))
        }
        return try {
            val profiles = db.collection("discovery_profiles").get().await()
                .toObjects(DiscoveryProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val purchases = db.collection("purchases").get().await()
                .toObjects(PurchaseReceipt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val reports = db.collection("safety_reports").get().await()
                .toObjects(SafetyReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val promos = db.collection("promo_codes").get().await()
                .toObjects(PromoCode::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val aiLogs = db.collection("ai_usage_logs").get().await()
                .toObjects(AiUsageLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val config = db.collection("app_config").document("membership_plans").get().await()
                .toObject(MembershipPlanConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: MembershipPlanConfig()

            val freeCount = profiles.count { it.membershipTier == "FREE" }
            val plusCount = profiles.count { it.membershipTier == "PLUS" }
            val eliteCount = profiles.count { it.membershipTier == "ELITE" }
            val royalCount = profiles.count { it.membershipTier == "ROYAL" }

            val mrr = (plusCount * config.plusMonthlyUsd) +
                (eliteCount * config.eliteMonthlyUsd) +
                (royalCount * config.royalMonthlyUsd)

            Result.success(
                OwnerAnalyticsSnapshot(
                    totalMembers = profiles.size,
                    activeVisibleMembers = profiles.count { it.visibility == "visible" },
                    freeCount = freeCount,
                    plusCount = plusCount,
                    eliteCount = eliteCount,
                    royalCount = royalCount,
                    mrrUsd = mrr,
                    arrUsd = mrr * 12.0,
                    totalPurchasesCount = purchases.size,
                    cancellationsCount = purchases.count { it.status == "CANCELLED" },
                    failedPaymentsCount = purchases.count { it.status == "PAYMENT_FAILED" },
                    openReports = reports,
                    promoCodes = promos,
                    totalAiCalls = aiLogs.size,
                    totalAiTokens = aiLogs.sumOf { it.estimatedTokens },
                    totalAiCostUsd = aiLogs.sumOf { it.estimatedCostUsd },
                    planConfig = config,
                    profiles = profiles
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "owner_analytics")
            Result.failure(e)
        }
    }

    suspend fun saveMembershipPlanConfig(config: MembershipPlanConfig): Result<Unit> {
        if (!isCurrentUserOwner()) return Result.failure(SecurityException("Owner authorization required."))
        return try {
            db.collection("app_config").document("membership_plans")
                .set(
                    mapOf(
                        "plusMonthlyUsd" to config.plusMonthlyUsd,
                        "plusAnnualUsd" to config.plusAnnualUsd,
                        "eliteMonthlyUsd" to config.eliteMonthlyUsd,
                        "eliteAnnualUsd" to config.eliteAnnualUsd,
                        "royalMonthlyUsd" to config.royalMonthlyUsd,
                        "royalAnnualUsd" to config.royalAnnualUsd,
                        "freeTrialDays" to config.freeTrialDays,
                        "gracePeriodDays" to config.gracePeriodDays,
                        "freeDailyLikeLimit" to config.freeDailyLikeLimit,
                        "freeDailyCoachLimit" to config.freeDailyCoachLimit,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "app_config/membership_plans")
            Result.failure(e)
        }
    }

    suspend fun createPromoCode(code: String, grantTier: String, discountPercent: Long, durationDays: Long): Result<Unit> {
        if (!isCurrentUserOwner()) return Result.failure(SecurityException("Owner authorization required."))
        val normalized = code.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "")
        return try {
            require(normalized.length in 3..32) { "Promo code must be 3-32 alphanumeric characters." }
            db.collection("promo_codes").document(normalized)
                .set(
                    mapOf(
                        "code" to normalized,
                        "grantTier" to grantTier,
                        "discountPercent" to discountPercent.coerceIn(1L, 100L),
                        "durationDays" to durationDays.coerceIn(1L, 365L),
                        "active" to true,
                        "redemptionCount" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "promo_codes/$normalized")
            Result.failure(e)
        }
    }

    suspend fun createVirtualEvent(
        title: String,
        description: String,
        hostName: String,
        category: String,
        scheduleLabel: String,
        requiredTier: String,
        ticketPriceUsd: Double
    ): Result<Unit> {
        if (!isCurrentUserOwner()) return Result.failure(SecurityException("Owner authorization required."))
        return try {
            db.collection("community_events").document()
                .set(
                    mapOf(
                        "title" to title.trim().take(100),
                        "description" to description.trim().take(600),
                        "hostName" to hostName.trim().take(50),
                        "category" to category.trim().take(40),
                        "scheduleLabel" to scheduleLabel.trim().take(80),
                        "requiredTier" to requiredTier,
                        "ticketPriceUsd" to ticketPriceUsd.coerceIn(0.0, 500.0),
                        "rsvpCount" to 0L,
                        "status" to "active",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "community_events")
            Result.failure(e)
        }
    }

    suspend fun resolveSafetyReport(reportId: String, newStatus: String): Result<Unit> {
        if (!isCurrentUserOwner()) return Result.failure(SecurityException("Owner authorization required."))
        return try {
            db.collection("safety_reports").document(reportId)
                .update(
                    mapOf(
                        "status" to newStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "safety_reports/$reportId")
            Result.failure(e)
        }
    }

    suspend fun seedShowcaseMembersForOwner(): Result<Unit> {
        if (!isCurrentUserOwner()) return Result.failure(SecurityException("Owner authorization required."))
        val showcaseProfiles = listOf(
            mapOf(
                "userId" to "showcase_jordan_1",
                "displayName" to "Jordan Hale",
                "age" to 31L,
                "cityRegion" to "Austin, TX",
                "maxDistanceMiles" to 45L,
                "genderIdentity" to "Man",
                "interestedIn" to listOf("Women", "Everyone"),
                "relationshipOrientation" to "Monogamous",
                "relationshipIntention" to "Long-term relationship",
                "bio" to "Architect who loves sunrise trail runs, acoustic guitar, and honest conversations over espresso.",
                "interests" to listOf("Trail Running", "Architecture", "Coffee", "Live Music", "Cooking"),
                "lifestyleSummary" to "Active mornings, balanced work-life, family-oriented",
                "personalityTraits" to listOf("Grounded", "Empathetic", "Adventurous"),
                "communicationStyle" to "Direct & warm",
                "relationshipValues" to listOf("Loyalty", "Honesty", "Respect", "Communication"),
                "familyPreference" to "Open to children",
                "faithPreference" to "Faith-friendly",
                "photoUris" to emptyList<String>(),
                "videoIntroCaption" to "Ask me about my Sunday pancake ritual!",
                "membershipTier" to "ELITE",
                "photoVerified" to true,
                "identityVerified" to true,
                "visibility" to "visible",
                "spotlightActiveUntilMs" to 0L,
                "showcase" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            mapOf(
                "userId" to "showcase_maya_2",
                "displayName" to "Maya Lin",
                "age" to 28L,
                "cityRegion" to "Denver, CO",
                "maxDistanceMiles" to 60L,
                "genderIdentity" to "Woman",
                "interestedIn" to listOf("Men", "Women", "Everyone"),
                "relationshipOrientation" to "Monogamous",
                "relationshipIntention" to "Marriage-minded",
                "bio" to "Pediatric nurse and ceramicist seeking a partner who values kindness, emotional maturity, and shared laughter.",
                "interests" to listOf("Pottery", "Hiking", "Jazz", "Cooking", "Travel"),
                "lifestyleSummary" to "Outdoorsy, mindful, smoke-free",
                "personalityTraits" to listOf("Warm", "Thoughtful", "Creative"),
                "communicationStyle" to "Reflective & gentle",
                "relationshipValues" to listOf("Trust", "Loyalty", "Respect", "Emotional Safety"),
                "familyPreference" to "Wants family someday",
                "faithPreference" to "Spiritual",
                "photoUris" to emptyList<String>(),
                "videoIntroCaption" to "Touring my weekend pottery studio.",
                "membershipTier" to "ROYAL",
                "photoVerified" to true,
                "identityVerified" to true,
                "visibility" to "visible",
                "spotlightActiveUntilMs" to 0L,
                "showcase" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            mapOf(
                "userId" to "showcase_caleb_3",
                "displayName" to "Caleb Rivera",
                "age" to 34L,
                "cityRegion" to "Nashville, TN",
                "maxDistanceMiles" to 50L,
                "genderIdentity" to "Man",
                "interestedIn" to listOf("Women", "Everyone"),
                "relationshipOrientation" to "Monogamous",
                "relationshipIntention" to "Intentional dating",
                "bio" to "Audio producer & mentor. I believe real love is built on showing up consistently and listening well.",
                "interests" to listOf("Live Music", "Photography", "Coffee", "Volunteering", "Reading"),
                "lifestyleSummary" to "Balanced evenings, community volunteer",
                "personalityTraits" to listOf("Loyal", "Steady", "Humorous"),
                "communicationStyle" to "Direct & warm",
                "relationshipValues" to listOf("Honesty", "Trust", "Loyalty", "Kindness"),
                "familyPreference" to "Open to children",
                "faithPreference" to "Christian",
                "photoUris" to emptyList<String>(),
                "videoIntroCaption" to "Behind the boards in Nashville.",
                "membershipTier" to "PLUS",
                "photoVerified" to true,
                "identityVerified" to false,
                "visibility" to "visible",
                "spotlightActiveUntilMs" to 0L,
                "showcase" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        return try {
            showcaseProfiles.forEach { map ->
                val id = map["userId"] as String
                db.collection("discovery_profiles").document(id).set(map).await()
            }
            createPromoCode("WARRIORLAUNCH", "ELITE", 100L, 14L)
            createVirtualEvent(
                title = "Real Connections: Intentional Dating Lounge",
                description = "A moderated evening gathering for Warrior Connections members exploring healthy boundaries, honest communication, and meaningful connection.",
                hostName = "Redeemed Warrior Host",
                category = "Singles Mixer",
                scheduleLabel = "Fridays • 7:00 PM CST",
                requiredTier = "FREE",
                ticketPriceUsd = 0.0
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "discovery_profiles/showcase")
            Result.failure(e)
        }
    }
}

data class OwnerAnalyticsSnapshot(
    val totalMembers: Int = 0,
    val activeVisibleMembers: Int = 0,
    val freeCount: Int = 0,
    val plusCount: Int = 0,
    val eliteCount: Int = 0,
    val royalCount: Int = 0,
    val mrrUsd: Double = 0.0,
    val arrUsd: Double = 0.0,
    val totalPurchasesCount: Int = 0,
    val cancellationsCount: Int = 0,
    val failedPaymentsCount: Int = 0,
    val openReports: List<SafetyReport> = emptyList(),
    val promoCodes: List<PromoCode> = emptyList(),
    val totalAiCalls: Int = 0,
    val totalAiTokens: Long = 0L,
    val totalAiCostUsd: Double = 0.0,
    val planConfig: MembershipPlanConfig = MembershipPlanConfig(),
    val profiles: List<DiscoveryProfile> = emptyList()
)
