package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppNotification
import com.example.data.BlockEdge
import com.example.data.CompatibilityEngine
import com.example.data.CompatibilityInsight
import com.example.data.DiscoveryFilters
import com.example.data.DiscoveryProfile
import com.example.data.IncomingLike
import com.example.data.MembershipPlanConfig
import com.example.data.MembershipTier
import com.example.data.SwipeAction
import com.example.data.SwipeDecision
import com.example.data.UserAccountSettings
import com.example.data.WarriorRepository
import com.example.ui.components.StatPillCard
import com.example.ui.components.TierBadge
import com.example.ui.components.VerificationBadges
import com.example.ui.components.WarriorAvatar
import com.example.ui.components.WarriorGradientButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.GarnetContainer
import com.example.ui.theme.GarnetContainerHigh
import com.example.ui.theme.HotGlitterPink
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlinePlum
import com.example.ui.theme.RoseGold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscoveryAndMatchScreen(
    ownProfile: DiscoveryProfile?,
    accountSettings: UserAccountSettings?,
    planConfig: MembershipPlanConfig,
    candidates: List<DiscoveryProfile>,
    swipes: List<SwipeAction>,
    incomingLikes: List<IncomingLike>,
    blocks: List<BlockEdge>,
    notifications: List<AppNotification>,
    filters: DiscoveryFilters,
    canRewind: Boolean,
    aiInsightsByUser: Map<String, CompatibilityInsight>,
    aiLoadingUserId: String?,
    onSwipe: (DiscoveryProfile, SwipeDecision) -> Unit,
    onRewind: () -> Unit,
    onRequestAiInsight: (DiscoveryProfile) -> Unit,
    onUpdateFilters: (DiscoveryFilters) -> Unit,
    onBlockUser: (String, String, String) -> Unit,
    onReportUser: (String, String, String, String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenMembership: () -> Unit,
    onOpenProfileWizard: () -> Unit,
    onActivateSpotlight: () -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var reportTarget by remember { mutableStateOf<DiscoveryProfile?>(null) }

    val tier = MembershipTier.fromString(accountSettings?.membershipTier)
    val unreadNotifications = notifications.count { !it.read }
    val blockedIds = remember(blocks) { blocks.map { it.blockedId }.toSet() }
    val swipedIds = remember(swipes) {
        swipes.filter { it.action != SwipeDecision.FAVORITE.name }.map { it.targetUserId }.toSet()
    }

    val filteredQueue = remember(candidates, ownProfile, swipes, blocks, filters) {
        candidates
            .filter { it.userId !in blockedIds && it.userId !in swipedIds }
            .filter { CompatibilityEngine.matchesPreferences(ownProfile, it, filters) }
            .sortedByDescending {
                val base = CompatibilityEngine.computeDeterministicCompatibility(ownProfile, it).score
                val boostBonus = if (it.spotlightActiveUntilMs > System.currentTimeMillis()) 25 else 0
                base + boostBonus
            }
    }

    val currentCandidate = filteredQueue.firstOrNull()
    val favorites = remember(swipes) { swipes.filter { it.action == SwipeDecision.FAVORITE.name } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Member Dashboard Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ownProfile?.displayName?.let { "Welcome back, $it" } ?: "Warrior Connections",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IvoryWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TierBadge(tier = tier, modifier = Modifier.clickable { onOpenMembership() })
                    if ((accountSettings?.spotlightCredits ?: 0L) > 0L) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ChampagneGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ChampagneGold),
                            modifier = Modifier.clickable { onActivateSpotlight() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.Bolt, null, tint = ChampagneGold, modifier = Modifier.size(13.dp))
                                Text("Spotlight (${accountSettings?.spotlightCredits})", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                            }
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { showFilterSheet = true },
                    modifier = Modifier.testTag("discovery_filter_button")
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = "Discovery Filters", tint = ChampagneGold)
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifications > 0) {
                                Badge(containerColor = HotGlitterPink, contentColor = IvoryWhite) {
                                    Text(unreadNotifications.toString())
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = IvoryWhite)
                    }
                }
            }
        }

        // Member Dashboard Quick Metrics
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatPillCard(
                label = "Recommended",
                value = filteredQueue.size.toString(),
                accent = RoseGold,
                modifier = Modifier.weight(1f)
            )
            StatPillCard(
                label = "Likes You",
                value = incomingLikes.size.toString(),
                accent = HotGlitterPink,
                modifier = Modifier
                    .weight(1f)
                    .clickable { selectedSubTab = 1 }
            )
            StatPillCard(
                label = "Daily Likes",
                value = if (tier == MembershipTier.FREE) {
                    "${accountSettings?.dailyLikesUsed ?: 0}/${planConfig.freeDailyLikeLimit}"
                } else "Unlimited",
                accent = ChampagneGold,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        // Sub-tabs: Discover | Likes You | Favorites & History
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = ObsidianBlack,
            contentColor = ChampagneGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                    color = HotGlitterPink
                )
            }
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("Discover") }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("Likes (${incomingLikes.size})") }
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                text = { Text("Favorites (${favorites.size})") }
            )
        }

        when (selectedSubTab) {
            0 -> {
                if (ownProfile == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = GarnetContainer,
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, null, tint = ChampagneGold, modifier = Modifier.size(36.dp))
                                Text(
                                    text = "Complete Your Warrior Profile",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = IvoryWhite
                                )
                                Text(
                                    text = "Tell AI Warrior Matchmaker about your values, communication style, and relationship intentions so we can match you thoughtfully.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IvoryMuted
                                )
                                WarriorGradientButton(
                                    text = "Launch Profile Wizard",
                                    onClick = onOpenProfileWizard,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("launch_wizard_button")
                                )
                            }
                        }
                    }
                } else if (currentCandidate == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = GarnetContainer,
                            border = BorderStroke(1.dp, OutlinePlum)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.Favorite, null, tint = HotGlitterPink, modifier = Modifier.size(36.dp))
                                Text(
                                    text = "No More Profiles in Current Queue",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = IvoryWhite
                                )
                                Text(
                                    text = "You've reviewed everyone matching your current filters. Broaden your filters, check Warrior Community, or use Rewind if available.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IvoryMuted
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = { showFilterSheet = true },
                                        border = BorderStroke(1.dp, ChampagneGold)
                                    ) {
                                        Text("Adjust Filters", color = ChampagneGold)
                                    }
                                    if (canRewind) {
                                        OutlinedButton(
                                            onClick = onRewind,
                                            border = BorderStroke(1.dp, HotGlitterPink)
                                        ) {
                                            Text("Rewind", color = HotGlitterPink)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val insight = aiInsightsByUser[currentCandidate.userId]
                        ?: CompatibilityEngine.computeDeterministicCompatibility(ownProfile, currentCandidate)
                    val isAiLoading = aiLoadingUserId == currentCandidate.userId

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Candidate Card
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = GarnetContainer,
                            border = BorderStroke(
                                1.5.dp,
                                if (currentCandidate.showcase) RoseGold else ChampagneGold.copy(alpha = 0.4f)
                            )
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(DeepMagenta.copy(alpha = 0.8f), GarnetContainerHigh, ObsidianBlack)
                                            )
                                        )
                                ) {
                                    val leadPhoto = currentCandidate.photoUris.firstOrNull()
                                    if (!leadPhoto.isNullOrBlank()) {
                                        AsyncImage(
                                            model = leadPhoto,
                                            contentDescription = "${currentCandidate.displayName} photo",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            WarriorAvatar(
                                                displayName = currentCandidate.displayName,
                                                photoUri = null,
                                                size = 96.dp
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.88f))
                                                )
                                            )
                                    )

                                    // Top compatibility score pill
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = ObsidianBlack.copy(alpha = 0.8f),
                                        border = BorderStroke(1.dp, ChampagneGold),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(Icons.Filled.AutoAwesome, null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = "${insight.score}% Match Insight",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = ChampagneGold
                                            )
                                        }
                                    }

                                    // Safety report/block quick button
                                    IconButton(
                                        onClick = { reportTarget = currentCandidate },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                    ) {
                                        Icon(Icons.Filled.Flag, contentDescription = "Report or Block", tint = IvoryWhite)
                                    }

                                    // Name, Age, Region
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(16.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "${currentCandidate.displayName}, ${currentCandidate.age}",
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = IvoryWhite
                                            )
                                            if (currentCandidate.showcase) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = RoseGold.copy(alpha = 0.25f)
                                                ) {
                                                    Text(
                                                        text = "Showcase",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = RoseGold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${currentCandidate.cityRegion} • ${currentCandidate.relationshipIntention}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ChampagneGold
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        VerificationBadges(
                                            photoVerified = currentCandidate.photoVerified,
                                            identityVerified = currentCandidate.identityVerified
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (currentCandidate.bio.isNotBlank()) {
                                        Text(
                                            text = currentCandidate.bio,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = IvoryWhite
                                        )
                                    }

                                    if (currentCandidate.videoIntroCaption.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = GarnetContainerHigh
                                        ) {
                                            Text(
                                                text = "Video Intro Note: \"${currentCandidate.videoIntroCaption}\"",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = RoseGold,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        currentCandidate.relationshipValues.forEach { v ->
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = DeepMagenta.copy(alpha = 0.28f),
                                                border = BorderStroke(1.dp, DeepMagenta)
                                            ) {
                                                Text(v, style = MaterialTheme.typography.labelSmall, color = IvoryWhite, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                            }
                                        }
                                        currentCandidate.interests.forEach { interest ->
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = GarnetContainerHigh
                                            ) {
                                                Text(interest, style = MaterialTheme.typography.labelSmall, color = IvoryMuted, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                            }
                                        }
                                    }

                                    // AI Compatibility Insight Card
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = ObsidianBlack.copy(alpha = 0.6f),
                                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "AI Warrior Matchmaker",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = ChampagneGold
                                                )
                                                TextButton(
                                                    onClick = { onRequestAiInsight(currentCandidate) },
                                                    enabled = !isAiLoading
                                                ) {
                                                    if (isAiLoading) {
                                                        CircularProgressIndicator(Modifier.size(16.dp), color = ChampagneGold, strokeWidth = 2.dp)
                                                    } else {
                                                        Text("Deep AI Analysis", color = HotGlitterPink)
                                                    }
                                                }
                                            }
                                            Text(insight.headline, style = MaterialTheme.typography.titleSmall, color = IvoryWhite)
                                            insight.sharedStrengths.forEach { bullet ->
                                                Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = IvoryMuted)
                                            }
                                            Text(
                                                text = insight.explanation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = IvoryMuted.copy(alpha = 0.85f)
                                            )
                                            Text(
                                                text = "Suggested Opener: \"${insight.conversationStarter}\"",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = RoseGold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Action Controls Row (48dp+ touch targets)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ActionCircleButton(
                                icon = Icons.Filled.Replay,
                                contentDescription = "Rewind last skip",
                                tint = ChampagneGold,
                                enabled = canRewind,
                                testTag = "rewind_button",
                                onClick = onRewind
                            )
                            ActionCircleButton(
                                icon = Icons.Filled.Close,
                                contentDescription = "Pass",
                                tint = IvoryMuted,
                                testTag = "pass_button",
                                onClick = { onSwipe(currentCandidate, SwipeDecision.PASS) }
                            )
                            ActionCircleButton(
                                icon = Icons.Filled.Bookmark,
                                contentDescription = "Save to Favorites",
                                tint = RoseGold,
                                testTag = "favorite_button",
                                onClick = { onSwipe(currentCandidate, SwipeDecision.FAVORITE) }
                            )
                            ActionCircleButton(
                                icon = Icons.Filled.Favorite,
                                contentDescription = "Like",
                                tint = HotGlitterPink,
                                large = true,
                                testTag = "like_button",
                                onClick = { onSwipe(currentCandidate, SwipeDecision.LIKE) }
                            )
                            ActionCircleButton(
                                icon = Icons.Filled.Star,
                                contentDescription = "Super Like",
                                tint = ChampagneGold,
                                testTag = "super_like_button",
                                onClick = { onSwipe(currentCandidate, SwipeDecision.SUPER_LIKE) }
                            )
                        }
                    }
                }
            }

            1 -> {
                // Who Likes You (gated by Plus / Elite / Royal)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (tier == MembershipTier.FREE) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = GarnetContainer,
                                border = BorderStroke(1.dp, HotGlitterPink)
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "${incomingLikes.size} Member(s) Liked You",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ChampagneGold
                                    )
                                    Text(
                                        text = "Upgrade to Warrior Plus, Elite, or Royal to see who likes you and connect immediately.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IvoryMuted
                                    )
                                    WarriorGradientButton(
                                        text = "View Membership Tiers",
                                        onClick = onOpenMembership,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    } else if (incomingLikes.isEmpty()) {
                        item {
                            Text(
                                text = "No incoming likes yet. Keep your profile active or join Warrior Community discussions!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryMuted
                            )
                        }
                    } else {
                        items(incomingLikes, key = { it.senderUserId }) { like ->
                            val matchingProfile = candidates.firstOrNull { it.userId == like.senderUserId }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = GarnetContainer,
                                border = BorderStroke(1.dp, OutlinePlum)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        WarriorAvatar(
                                            displayName = like.senderName,
                                            photoUri = matchingProfile?.photoUris?.firstOrNull(),
                                            size = 50.dp
                                        )
                                        Column {
                                            Text(
                                                text = "${like.senderName}, ${like.senderAge}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = IvoryWhite
                                            )
                                            Text(
                                                text = "${like.senderCity} • ${like.compatibilityScore}% Match",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ChampagneGold
                                            )
                                        }
                                    }
                                    if (matchingProfile != null) {
                                        OutlinedButton(
                                            onClick = { onSwipe(matchingProfile, SwipeDecision.LIKE) },
                                            border = BorderStroke(1.dp, HotGlitterPink)
                                        ) {
                                            Text("Match", color = HotGlitterPink)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // Favorites & Match History
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (swipes.isEmpty()) {
                        item {
                            Text(
                                text = "Your favorites and swipe history will appear here once you explore Discover.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryMuted
                            )
                        }
                    } else {
                        items(swipes, key = { it.targetUserId }) { item ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.targetDisplayName, style = MaterialTheme.typography.titleMedium, color = IvoryWhite)
                                        Text(
                                            text = "${item.action} • ${item.compatibilityScore}% — ${item.compatibilityReason}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = IvoryMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        DiscoveryFilterBottomSheet(
            current = filters,
            onDismiss = { showFilterSheet = false },
            onApply = {
                onUpdateFilters(it)
                showFilterSheet = false
            }
        )
    }

    reportTarget?.let { target ->
        SafetyActionDialog(
            targetName = target.displayName,
            onDismiss = { reportTarget = null },
            onBlock = { reason ->
                onBlockUser(target.userId, target.displayName, reason)
                reportTarget = null
            },
            onReport = { category, details ->
                onReportUser(target.userId, target.displayName, category, details)
                reportTarget = null
            }
        )
    }
}

@Composable
private fun ActionCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    large: Boolean = false,
    enabled: Boolean = true,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (enabled) GarnetContainerHigh else GarnetContainer.copy(alpha = 0.4f),
        border = BorderStroke(1.5.dp, if (enabled) tint.copy(alpha = 0.7f) else OutlinePlum),
        modifier = Modifier
            .size(if (large) 62.dp else 50.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) tint else IvoryMuted.copy(alpha = 0.35f),
                modifier = Modifier.size(if (large) 30.dp else 22.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DiscoveryFilterBottomSheet(
    current: DiscoveryFilters,
    onDismiss: () -> Unit,
    onApply: (DiscoveryFilters) -> Unit
) {
    var ageRange by remember { mutableStateOf(current.minAge.toFloat()..current.maxAge.toFloat()) }
    var intention by remember { mutableStateOf(current.intentionFilter) }
    var verifiedOnly by remember { mutableStateOf(current.verifiedOnly) }
    var keyword by remember { mutableStateOf(current.keyword) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = GarnetContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Advanced Discovery Filters", style = MaterialTheme.typography.headlineSmall, color = ChampagneGold)
            Text("Age Range: ${ageRange.start.toInt()} - ${ageRange.endInclusive.toInt()}", style = MaterialTheme.typography.labelMedium, color = IvoryWhite)
            RangeSlider(
                value = ageRange,
                onValueChange = { ageRange = it },
                valueRange = 18f..80f,
                colors = SliderDefaults.colors(thumbColor = HotGlitterPink, activeTrackColor = HotGlitterPink)
            )
            OutlinedTextField(
                value = keyword,
                onValueChange = { keyword = it },
                label = { Text("Search interests, city, or values") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Relationship Intention", style = MaterialTheme.typography.labelMedium, color = IvoryWhite)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Long-term relationship", "Marriage-minded", "Intentional dating").forEach { opt ->
                    FilterChip(
                        selected = intention == opt,
                        onClick = { intention = opt },
                        label = { Text(opt) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMagenta,
                            selectedLabelColor = IvoryWhite
                        )
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Verified members only", style = MaterialTheme.typography.bodyMedium, color = IvoryWhite)
                Switch(
                    checked = verifiedOnly,
                    onCheckedChange = { verifiedOnly = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = ChampagneGold, checkedTrackColor = DeepMagenta)
                )
            }
            WarriorGradientButton(
                text = "Apply Filters",
                onClick = {
                    onApply(
                        DiscoveryFilters(
                            minAge = ageRange.start.toInt(),
                            maxAge = ageRange.endInclusive.toInt(),
                            intentionFilter = intention,
                            verifiedOnly = verifiedOnly,
                            keyword = keyword
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun SafetyActionDialog(
    targetName: String,
    onDismiss: () -> Unit,
    onBlock: (String) -> Unit,
    onReport: (String, String) -> Unit
) {
    var reason by remember { mutableStateOf("Suspicious / Disrespectful behavior") }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GarnetContainer,
        title = { Text("Safety Actions: $targetName", color = ChampagneGold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Free and paid members receive identical safety, blocking, and reporting protections.",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryMuted
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Details (required to submit report)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (details.trim().length >= 5) {
                        onReport(reason, details)
                    }
                },
                colors = ButtonDefaults.textButtonColors(contentColor = HotGlitterPink)
            ) {
                Text("Submit Report")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onBlock(reason) }) {
                    Icon(Icons.Filled.Block, null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Block", color = CrimsonAlert)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = IvoryMuted)
                }
            }
        }
    )
}
