package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BillingCycle
import com.example.data.MembershipPlanConfig
import com.example.data.MembershipTier
import com.example.data.PurchaseReceipt
import com.example.data.UserAccountSettings
import com.example.ui.components.TierBadge
import com.example.ui.components.WarriorGradientButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GarnetContainer
import com.example.ui.theme.GarnetContainerHigh
import com.example.ui.theme.HotGlitterPink
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlinePlum
import com.example.ui.theme.RoseGold
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembershipScreen(
    accountSettings: UserAccountSettings?,
    planConfig: MembershipPlanConfig,
    purchaseHistory: List<PurchaseReceipt>,
    onRedeemPromoCode: (String) -> Unit,
    onDowngradeToFree: () -> Unit,
    onBack: () -> Unit
) {
    var billingCycle by remember { mutableStateOf(BillingCycle.MONTHLY) }
    var promoInput by remember { mutableStateOf("") }
    var paymentNoticeTarget by remember { mutableStateOf<String?>(null) }

    val currentTier = MembershipTier.fromString(accountSettings?.membershipTier)

    data class TierSpec(
        val tier: MembershipTier,
        val monthlyUsd: Double,
        val annualUsd: Double,
        val tagline: String,
        val benefits: List<String>
    )

    val tiers = listOf(
        TierSpec(
            tier = MembershipTier.FREE,
            monthlyUsd = 0.0,
            annualUsd = 0.0,
            tagline = "Essential safe connections",
            benefits = listOf(
                "Profile creation & discovery browsing",
                "${planConfig.freeDailyLikeLimit} daily likes & basic AI matching",
                "Mutual-match messaging & community access",
                "Full blocking, reporting & Safety Center protections"
            )
        ),
        TierSpec(
            tier = MembershipTier.PLUS,
            monthlyUsd = planConfig.plusMonthlyUsd,
            annualUsd = planConfig.plusAnnualUsd,
            tagline = "Enhanced discovery & control",
            benefits = listOf(
                "Unlimited daily likes & See Who Likes You",
                "Advanced discovery filters & Rewind accidental skips",
                "Read receipts & additional daily recommendations"
            )
        ),
        TierSpec(
            tier = MembershipTier.ELITE,
            monthlyUsd = planConfig.eliteMonthlyUsd,
            annualUsd = planConfig.eliteAnnualUsd,
            tagline = "AI Matchmaker & Love Coach unlocked",
            benefits = listOf(
                "Everything in Warrior Plus",
                "Deep AI Compatibility Insights (Gemini 3.8 Flash)",
                "Unlimited Warrior Love Coach & priority discovery placement",
                "Video introductions, advanced search & exclusive virtual events"
            )
        ),
        TierSpec(
            tier = MembershipTier.ROYAL,
            monthlyUsd = planConfig.royalMonthlyUsd,
            annualUsd = planConfig.royalAnnualUsd,
            tagline = "VIP spotlight & concierge guidance",
            benefits = listOf(
                "Everything in Warrior Elite",
                "Monthly premium profile spotlight credits",
                "VIP community access & personalized AI guidance",
                "Premium profile customization & priority event seating"
            )
        )
    )

    val addOns = listOf(
        Triple("Profile Boost (60 min)", "$4.99", "Elevate your profile to top discovery placement for 1 hour."),
        Triple("Spotlight Credit Pack (3x)", "$9.99", "Stand out with golden Spotlight priority in member feeds."),
        Triple("Virtual Singles Event Ticket", "$7.99", "Single-event pass to hosted Warrior Connections mixers."),
        Triple("Gift Membership (1 Month Plus)", "$9.99", "Send a transparent, non-recurring gift pass to a friend.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        TopAppBar(
            title = { Text("Warrior Memberships", style = MaterialTheme.typography.headlineSmall, color = IvoryWhite) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianBlack)
        )

        LazyColumn(
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GarnetContainer,
                    border = BorderStroke(1.dp, OutlinePlum)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Current Plan", style = MaterialTheme.typography.titleMedium, color = IvoryWhite)
                            TierBadge(tier = currentTier)
                        }
                        Text(
                            text = "Billing Transparency: All paid plans auto-renew per selected cycle (${planConfig.freeTrialDays}-day trial & ${planConfig.gracePeriodDays}-day payment grace period configured by Redeemed Warrior). Cancel anytime in Account Settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BillingCycle.entries.forEach { cycle ->
                                FilterChip(
                                    selected = billingCycle == cycle,
                                    onClick = { billingCycle = cycle },
                                    label = {
                                        Text(if (cycle == BillingCycle.ANNUAL) "Annual (Save)" else "Monthly")
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepMagenta,
                                        selectedLabelColor = IvoryWhite
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Promo Code Redemption
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GarnetContainer,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.LocalOffer, null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                            Text("Have a Promotional Code?", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = promoInput,
                                onValueChange = { promoInput = it.uppercase() },
                                label = { Text("Enter Promo Code") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ChampagneGold,
                                    unfocusedBorderColor = OutlinePlum,
                                    focusedTextColor = IvoryWhite,
                                    unfocusedTextColor = IvoryWhite
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("promo_code_input")
                            )
                            OutlinedButton(
                                onClick = {
                                    if (promoInput.isNotBlank()) {
                                        onRedeemPromoCode(promoInput)
                                        promoInput = ""
                                    }
                                },
                                border = BorderStroke(1.dp, HotGlitterPink),
                                modifier = Modifier.testTag("redeem_promo_button")
                            ) {
                                Text("Redeem", color = HotGlitterPink)
                            }
                        }
                    }
                }
            }

            // Tier Cards
            items(tiers) { spec ->
                val priceText = when {
                    spec.tier == MembershipTier.FREE -> "$0 / month"
                    billingCycle == BillingCycle.MONTHLY ->
                        String.format(Locale.US, "$%.2f / month", spec.monthlyUsd)
                    else ->
                        String.format(Locale.US, "$%.2f / year", spec.annualUsd)
                }
                val isCurrent = spec.tier == currentTier
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = GarnetContainer,
                    border = BorderStroke(
                        if (isCurrent || spec.tier == MembershipTier.ROYAL) 1.5.dp else 1.dp,
                        when {
                            isCurrent -> EmeraldVerified
                            spec.tier == MembershipTier.ROYAL -> ChampagneGold
                            else -> OutlinePlum
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(spec.tier.displayName, style = MaterialTheme.typography.titleLarge, color = IvoryWhite)
                                Text(spec.tagline, style = MaterialTheme.typography.bodySmall, color = RoseGold)
                            }
                            Text(
                                text = priceText,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ChampagneGold
                            )
                        }
                        spec.benefits.forEach { benefit ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.CheckCircle, null, tint = EmeraldVerified, modifier = Modifier.size(16.dp))
                                Text(benefit, style = MaterialTheme.typography.bodySmall, color = IvoryMuted)
                            }
                        }
                        if (isCurrent) {
                            OutlinedButton(
                                onClick = {},
                                enabled = false,
                                border = BorderStroke(1.dp, EmeraldVerified),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Active Membership", color = EmeraldVerified)
                            }
                        } else if (spec.tier == MembershipTier.FREE) {
                            OutlinedButton(
                                onClick = onDowngradeToFree,
                                border = BorderStroke(1.dp, OutlinePlum),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Switch to Free Warrior", color = IvoryWhite)
                            }
                        } else {
                            WarriorGradientButton(
                                text = "Select ${spec.tier.displayName} ($priceText)",
                                onClick = { paymentNoticeTarget = "${spec.tier.displayName} ($priceText)" },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Optional Add-On Purchases
            item {
                Text(
                    text = "Optional Add-Ons (Transparent One-Time Pricing)",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(addOns) { (title, price, desc) ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GarnetContainer,
                    border = BorderStroke(1.dp, OutlinePlum)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, color = IvoryWhite)
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = IvoryMuted)
                        }
                        OutlinedButton(
                            onClick = { paymentNoticeTarget = "$title ($price)" },
                            border = BorderStroke(1.dp, RoseGold)
                        ) {
                            Text(price, color = RoseGold)
                        }
                    }
                }
            }

            // Purchase & Redemption History
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Icon(Icons.Filled.ReceiptLong, null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                    Text("Receipts & Entitlement History", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                }
            }
            if (purchaseHistory.isEmpty()) {
                item {
                    Text(
                        text = "No receipts recorded yet. Promo redemptions and verified checkout receipts appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryMuted
                    )
                }
            } else {
                items(purchaseHistory, key = { it.id }) { receipt ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GarnetContainerHigh
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(receipt.itemTitle, style = MaterialTheme.typography.titleSmall, color = IvoryWhite)
                                Text("${receipt.status} • ${receipt.billingCycle}", style = MaterialTheme.typography.labelSmall, color = IvoryMuted)
                            }
                            Text(
                                text = String.format(Locale.US, "$%.2f", receipt.amountUsd),
                                style = MaterialTheme.typography.titleSmall,
                                color = ChampagneGold
                            )
                        }
                    }
                }
            }
        }
    }

    paymentNoticeTarget?.let { itemLabel ->
        AlertDialog(
            onDismissRequest = { paymentNoticeTarget = null },
            containerColor = GarnetContainer,
            icon = { Icon(Icons.Filled.Info, null, tint = ChampagneGold) },
            title = { Text("Payment Provider Setup Required", color = ChampagneGold) },
            text = {
                Text(
                    "You selected $itemLabel.\n\n" +
                        "Warrior Connections never fakes credit card charges or stores raw card numbers. " +
                        "To enable live paid checkout in production:\n" +
                        "1. Connect a Stripe Checkout webhook server or Google Play Billing product SKUs in Play Console.\n" +
                        "2. Verify server-side webhook entitlement updates to /users/{uid}/private/account.\n\n" +
                        "Tip: You can immediately test full Elite/Royal entitlements using an owner-issued Promo Code above.",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryMuted
                )
            },
            confirmButton = {
                TextButton(onClick = { paymentNoticeTarget = null }) {
                    Text("Got It", color = HotGlitterPink)
                }
            }
        )
    }
}
