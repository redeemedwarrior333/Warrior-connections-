package com.example.data

import kotlin.math.min

object CompatibilityEngine {

    fun computeDeterministicCompatibility(
        currentUser: DiscoveryProfile?,
        candidate: DiscoveryProfile
    ): CompatibilityInsight {
        if (currentUser == null) {
            return CompatibilityInsight(
                score = 80,
                headline = "Complete your profile for tailored AI matching",
                sharedStrengths = listOf(
                    "Intention: ${candidate.relationshipIntention}",
                    "Communication: ${candidate.communicationStyle.ifBlank { "Warm & direct" }}"
                ),
                conversationStarter = "Hi ${candidate.displayName}! What brings you the most joy right now?",
                explanation = "This baseline preview reflects ${candidate.displayName}'s stated values and intentions. Compatibility scores offer helpful perspective and never guarantee relationship success."
            )
        }

        val myInterests = currentUser.interests.map { it.trim().lowercase() }.toSet()
        val theirInterests = candidate.interests.map { it.trim().lowercase() }.toSet()
        val sharedInterests = myInterests.intersect(theirInterests)

        val myValues = currentUser.relationshipValues.map { it.trim().lowercase() }.toSet()
        val theirValues = candidate.relationshipValues.map { it.trim().lowercase() }.toSet()
        val sharedValues = myValues.intersect(theirValues)

        val myTraits = currentUser.personalityTraits.map { it.trim().lowercase() }.toSet()
        val theirTraits = candidate.personalityTraits.map { it.trim().lowercase() }.toSet()
        val sharedTraits = myTraits.intersect(theirTraits)

        var score = 58
        score += min(16, sharedValues.size * 6)
        score += min(14, sharedInterests.size * 4)
        score += min(6, sharedTraits.size * 3)
        if (currentUser.relationshipIntention.equals(candidate.relationshipIntention, ignoreCase = true)) {
            score += 6
        }
        if (currentUser.communicationStyle.equals(candidate.communicationStyle, ignoreCase = true) &&
            currentUser.communicationStyle.isNotBlank()
        ) {
            score += 4
        }
        val finalScore = score.coerceIn(52, 97)

        val strengths = buildList {
            if (sharedValues.isNotEmpty()) {
                add("Shared core values: ${sharedValues.take(3).joinToString { it.replaceFirstChar(Char::uppercase) }}")
            }
            if (sharedInterests.isNotEmpty()) {
                add("Mutual interests in ${sharedInterests.take(3).joinToString { it.replaceFirstChar(Char::uppercase) }}")
            }
            if (currentUser.relationshipIntention.equals(candidate.relationshipIntention, ignoreCase = true)) {
                add("Aligned relationship goal: ${candidate.relationshipIntention}")
            }
            if (isEmpty()) {
                add("Complementary communication and lifestyle outlook")
            }
        }

        val starterTopic = sharedInterests.firstOrNull()?.replaceFirstChar(Char::uppercase)
            ?: candidate.interests.firstOrNull()
            ?: "your favorite weekend ritual"

        return CompatibilityInsight(
            score = finalScore,
            headline = if (sharedValues.isNotEmpty()) {
                "Strong alignment in values & goals"
            } else {
                "Promising overlap in interests & lifestyle"
            },
            sharedStrengths = strengths,
            conversationStarter = "Hi ${candidate.displayName}! I noticed we both appreciate $starterTopic — what's your favorite part about it?",
            explanation = "Calculated from shared values, relationship intentions, communication style, and interests (never protected traits). Scores guide discovery and never guarantee relationship success."
        )
    }

    fun matchesPreferences(
        currentUser: DiscoveryProfile?,
        candidate: DiscoveryProfile,
        filters: DiscoveryFilters
    ): Boolean {
        if (candidate.age < filters.minAge || candidate.age > filters.maxAge) return false
        if (filters.verifiedOnly && !candidate.photoVerified && !candidate.identityVerified) return false
        if (filters.intentionFilter != "All" &&
            !candidate.relationshipIntention.equals(filters.intentionFilter, ignoreCase = true)
        ) {
            return false
        }
        if (filters.keyword.isNotBlank()) {
            val q = filters.keyword.trim().lowercase()
            val hay = listOf(
                candidate.displayName,
                candidate.cityRegion,
                candidate.bio,
                candidate.interests.joinToString(" "),
                candidate.relationshipValues.joinToString(" ")
            ).joinToString(" ").lowercase()
            if (!hay.contains(q)) return false
        }
        if (currentUser != null && currentUser.interestedIn.isNotEmpty()) {
            val openToEveryone = currentUser.interestedIn.any {
                it.equals("Everyone", ignoreCase = true) || it.equals("All", ignoreCase = true)
            }
            if (!openToEveryone) {
                val genderMatch = currentUser.interestedIn.any { pref ->
                    pref.equals(candidate.genderIdentity, ignoreCase = true) ||
                        (pref.equals("Men", ignoreCase = true) && candidate.genderIdentity.equals("Man", ignoreCase = true)) ||
                        (pref.equals("Women", ignoreCase = true) && candidate.genderIdentity.equals("Woman", ignoreCase = true))
                }
                if (!genderMatch) return false
            }
        }
        return true
    }
}
