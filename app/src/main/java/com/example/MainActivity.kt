package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.WarriorAiService
import com.example.appcheck.configureAppCheck
import com.example.auth.signOutUser
import com.example.data.MembershipPlanConfig
import com.example.data.MembershipTier
import com.example.data.UiState
import com.example.data.WarriorRepository
import com.example.ui.WarriorViewModel
import com.example.ui.screens.AccountAndSettingsScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.DiscoveryAndMatchScreen
import com.example.ui.screens.LoveCoachScreen
import com.example.ui.screens.MembershipScreen
import com.example.ui.screens.MessagingScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OwnerAdminScreen
import com.example.ui.screens.ProfileEditorScreen
import com.example.ui.screens.SafetyCenterScreen
import com.example.ui.screens.WelcomeAuthScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.GarnetContainer
import com.example.ui.theme.HotGlitterPink
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarriorConnectionsTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object Routes {
    const val DISCOVER = "discover"
    const val MESSAGES = "messages"
    const val COACH = "coach"
    const val COMMUNITY = "community"
    const val ACCOUNT = "account"
    const val PROFILE_EDITOR = "profile_editor"
    const val MEMBERSHIP = "membership"
    const val SAFETY = "safety"
    const val NOTIFICATIONS = "notifications"
    const val OWNER_ADMIN = "owner_admin"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            WarriorConnectionsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ObsidianBlack
                ) {
                    WarriorConnectionsRoot()
                }
            }
        }
    }
}

@Composable
fun WarriorConnectionsRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        WelcomeAuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        key(user.uid) {
            AuthenticatedWarriorShell(currentUserId = user.uid)
        }
    }
}

@Composable
fun AuthenticatedWarriorShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: WarriorViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val repo = WarriorRepository(db = db, auth = Firebase.auth)
                WarriorViewModel(
                    repository = repo,
                    aiService = WarriorAiService(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.DISCOVER

    val ownProfileState by viewModel.ownProfile.collectAsStateWithLifecycle()
    val accountState by viewModel.accountSettings.collectAsStateWithLifecycle()
    val planConfigState by viewModel.planConfig.collectAsStateWithLifecycle()
    val candidatesState by viewModel.discoveryProfiles.collectAsStateWithLifecycle()
    val swipesState by viewModel.swipes.collectAsStateWithLifecycle()
    val likesState by viewModel.incomingLikes.collectAsStateWithLifecycle()
    val matchesState by viewModel.matches.collectAsStateWithLifecycle()
    val blocksState by viewModel.blocks.collectAsStateWithLifecycle()
    val activeMatchId by viewModel.activeMatchId.collectAsStateWithLifecycle()
    val messagesState by viewModel.activeMessages.collectAsStateWithLifecycle()
    val postsState by viewModel.communityPosts.collectAsStateWithLifecycle()
    val eventsState by viewModel.virtualEvents.collectAsStateWithLifecycle()
    val purchasesState by viewModel.purchaseHistory.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notifications.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val lastSkippedId by viewModel.lastSkippedUserId.collectAsStateWithLifecycle()
    val aiInsights by viewModel.aiInsightsByUser.collectAsStateWithLifecycle()
    val aiLoadingId by viewModel.aiInsightLoadingUserId.collectAsStateWithLifecycle()
    val coachMessages by viewModel.coachMessages.collectAsStateWithLifecycle()
    val coachStreaming by viewModel.coachStreamingText.collectAsStateWithLifecycle()
    val coachBusy by viewModel.coachBusy.collectAsStateWithLifecycle()
    val coachError by viewModel.coachError.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val newMatchPopup by viewModel.newMatchPopup.collectAsStateWithLifecycle()
    val ownerAnalyticsState by viewModel.ownerAnalytics.collectAsStateWithLifecycle()

    val ownProfile = (ownProfileState as? UiState.Success)?.data
    val accountSettings = (accountState as? UiState.Success)?.data
    val planConfig = (planConfigState as? UiState.Success)?.data ?: MembershipPlanConfig()
    val candidates = (candidatesState as? UiState.Success)?.data ?: emptyList()
    val swipes = (swipesState as? UiState.Success)?.data ?: emptyList()
    val incomingLikes = (likesState as? UiState.Success)?.data ?: emptyList()
    val matches = (matchesState as? UiState.Success)?.data ?: emptyList()
    val blocks = (blocksState as? UiState.Success)?.data ?: emptyList()
    val messages = (messagesState as? UiState.Success)?.data ?: emptyList()
    val posts = (postsState as? UiState.Success)?.data ?: emptyList()
    val events = (eventsState as? UiState.Success)?.data ?: emptyList()
    val purchases = (purchasesState as? UiState.Success)?.data ?: emptyList()
    val notifications = (notificationsState as? UiState.Success)?.data ?: emptyList()

    val membershipTier = MembershipTier.fromString(accountSettings?.membershipTier)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    val topLevelTabs = listOf(
        NavTab(Routes.DISCOVER, "Discover", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
        NavTab(Routes.MESSAGES, "Messages", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline),
        NavTab(Routes.COACH, "Coach", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
        NavTab(Routes.COMMUNITY, "Community", Icons.Filled.Groups, Icons.Outlined.Groups),
        NavTab(Routes.ACCOUNT, "Account", Icons.Filled.Person, Icons.Outlined.PersonOutline)
    )
    val showBottomOrRailNav = currentRoute in topLevelTabs.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = ObsidianBlack,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showBottomOrRailNav && !useNavigationRail) {
                    NavigationBar(
                        containerColor = GarnetContainer,
                        contentColor = IvoryWhite,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute != tab.route) {
                                        navController.navigate(tab.route) {
                                            popUpTo(Routes.DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = DeepMagenta,
                                    unselectedIconColor = IvoryMuted,
                                    unselectedTextColor = IvoryMuted
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                if (showBottomOrRailNav && useNavigationRail) {
                    NavigationRail(
                        containerColor = GarnetContainer,
                        contentColor = IvoryWhite
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute != tab.route) {
                                        navController.navigate(tab.route) {
                                            popUpTo(Routes.DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = DeepMagenta,
                                    unselectedIconColor = IvoryMuted,
                                    unselectedTextColor = IvoryMuted
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.DISCOVER
                    ) {
                        composable(Routes.DISCOVER) {
                            DiscoveryAndMatchScreen(
                                ownProfile = ownProfile,
                                accountSettings = accountSettings,
                                planConfig = planConfig,
                                candidates = candidates,
                                swipes = swipes,
                                incomingLikes = incomingLikes,
                                blocks = blocks,
                                notifications = notifications,
                                filters = filters,
                                canRewind = lastSkippedId != null,
                                aiInsightsByUser = aiInsights,
                                aiLoadingUserId = aiLoadingId,
                                onSwipe = viewModel::swipeCandidate,
                                onRewind = viewModel::rewindLastSkip,
                                onRequestAiInsight = viewModel::requestDeepAiCompatibility,
                                onUpdateFilters = viewModel::updateFilters,
                                onBlockUser = viewModel::blockUser,
                                onReportUser = viewModel::submitSafetyReport,
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onOpenMembership = { navController.navigate(Routes.MEMBERSHIP) },
                                onOpenProfileWizard = { navController.navigate(Routes.PROFILE_EDITOR) },
                                onActivateSpotlight = { viewModel.activateSpotlightOrBoost(isSpotlight = true) }
                            )
                        }
                        composable(Routes.MESSAGES) {
                            MessagingScreen(
                                currentUserId = currentUserId,
                                membershipTier = membershipTier,
                                readReceiptsEnabled = accountSettings?.readReceiptsEnabled ?: true,
                                matches = matches,
                                blocks = blocks,
                                activeMatchId = activeMatchId,
                                messages = messages,
                                onSelectMatch = viewModel::selectMatch,
                                onSendMessage = viewModel::sendChatMessage,
                                onUnmatch = { id -> viewModel.unmatch(id) },
                                onBlockUser = viewModel::blockUser,
                                onReportUser = viewModel::submitSafetyReport
                            )
                        }
                        composable(Routes.COACH) {
                            LoveCoachScreen(
                                membershipTier = membershipTier,
                                messages = coachMessages,
                                streamingText = coachStreaming,
                                isBusy = coachBusy,
                                errorText = coachError,
                                onSendPrompt = viewModel::sendCoachMessage,
                                onOpenMembership = { navController.navigate(Routes.MEMBERSHIP) }
                            )
                        }
                        composable(Routes.COMMUNITY) {
                            CommunityScreen(
                                posts = posts,
                                events = events,
                                onCreatePost = viewModel::createCommunityPost,
                                onLikePost = viewModel::likeCommunityPost,
                                onRsvpEvent = viewModel::rsvpToEvent
                            )
                        }
                        composable(Routes.ACCOUNT) {
                            AccountAndSettingsScreen(
                                ownProfile = ownProfile,
                                accountSettings = accountSettings,
                                isOwner = viewModel.isOwner,
                                onEditProfile = { navController.navigate(Routes.PROFILE_EDITOR) },
                                onOpenMembership = { navController.navigate(Routes.MEMBERSHIP) },
                                onOpenSafetyCenter = { navController.navigate(Routes.SAFETY) },
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onOpenOwnerDashboard = {
                                    if (viewModel.isOwner) navController.navigate(Routes.OWNER_ADMIN)
                                },
                                onSavePreferences = viewModel::updateNotificationAndPrivacy,
                                onCancelSubscription = { viewModel.cancelOrDowngradeSubscription(cancelOnly = true) },
                                onSignOut = {
                                    signOutUser(credentialManager = credentialManager, scope = scope)
                                },
                                onDeleteAccount = {
                                    viewModel.deleteAccount {
                                        signOutUser(credentialManager = credentialManager, scope = scope)
                                    }
                                }
                            )
                        }
                        composable(Routes.PROFILE_EDITOR) {
                            ProfileEditorScreen(
                                existingProfile = ownProfile,
                                currentUserId = currentUserId,
                                onSaveProfile = { profile ->
                                    viewModel.saveProfile(profile) {
                                        navController.popBackStack()
                                    }
                                },
                                onAiPolishBio = viewModel::requestAiBioPolish,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.MEMBERSHIP) {
                            MembershipScreen(
                                accountSettings = accountSettings,
                                planConfig = planConfig,
                                purchaseHistory = purchases,
                                onRedeemPromoCode = viewModel::redeemPromoCode,
                                onDowngradeToFree = { viewModel.cancelOrDowngradeSubscription(cancelOnly = false) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.SAFETY) {
                            SafetyCenterScreen(
                                ownProfile = ownProfile,
                                blocks = blocks,
                                onToggleVerification = viewModel::toggleSelfVerification,
                                onUnblock = viewModel::unblockUser,
                                onSubmitReport = viewModel::submitSafetyReport,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notifications = notifications,
                                onMarkRead = viewModel::markNotificationRead,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.OWNER_ADMIN) {
                            if (viewModel.isOwner) {
                                OwnerAdminScreen(
                                    analyticsState = ownerAnalyticsState,
                                    onRefresh = viewModel::refreshOwnerAnalytics,
                                    onSavePlanConfig = viewModel::updateOwnerPlanConfig,
                                    onCreatePromoCode = viewModel::createOwnerPromoCode,
                                    onCreateEvent = viewModel::createOwnerEvent,
                                    onResolveReport = viewModel::resolveSafetyReport,
                                    onSeedShowcase = viewModel::seedOwnerShowcaseData,
                                    onBack = { navController.popBackStack() }
                                )
                            } else {
                                Surface(color = ObsidianBlack, modifier = Modifier.fillMaxSize()) {
                                    Text("Owner authorization required.", color = IvoryWhite, modifier = Modifier.padding(24.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    newMatchPopup?.let { message ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissMatchPopup() },
            containerColor = GarnetContainer,
            title = { Text("Mutual Match!", color = ChampagneGold) },
            text = { Text(message, color = IvoryWhite) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.dismissMatchPopup()
                        navController.navigate(Routes.MESSAGES)
                    }
                ) { Text("Send a Message", color = HotGlitterPink) }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissMatchPopup() }) {
                    Text("Keep Exploring", color = IvoryMuted)
                }
            }
        )
    }
}
