package com.example.data

object SafetyContentFilter {

    private val scamKeywords = listOf(
        "wire transfer",
        "western union",
        "gift card",
        "send crypto",
        "bitcoin wallet",
        "usdt",
        "cashapp me",
        "venmo me",
        "bank routing",
        "whatsapp me money",
        "urgent money"
    )

    private val harassmentKeywords = listOf(
        "kill yourself",
        "die",
        "stupid bitch",
        "slut",
        "whore",
        "worthless",
        "hate you"
    )

    data class ScreeningResult(
        val isFlagged: Boolean,
        val isScamWarning: Boolean,
        val warningMessage: String?
    )

    fun screenText(text: String): ScreeningResult {
        val lower = text.lowercase()
        val scamHit = scamKeywords.any { lower.contains(it) }
        val harassmentHit = harassmentKeywords.any { lower.contains(it) }
        return when {
            scamHit -> ScreeningResult(
                isFlagged = true,
                isScamWarning = true,
                warningMessage = "Scam Prevention Alert: Requests for money, gift cards, crypto, or off-platform transfers are strictly against Warrior Connections safety policy."
            )
            harassmentHit -> ScreeningResult(
                isFlagged = true,
                isScamWarning = false,
                warningMessage = "Safety Reminder: Warrior Connections requires respectful, harassment-free communication."
            )
            else -> ScreeningResult(isFlagged = false, isScamWarning = false, warningMessage = null)
        }
    }
}
