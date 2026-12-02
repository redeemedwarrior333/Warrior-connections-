package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import com.example.data.AppNotification
import com.example.data.BlockEdge
import com.example.data.DiscoveryProfile
import com.example.data.MembershipTier
import com.example.data.UserAccountSettings
import com.example.ui.components.TierBadge
import com.example.ui.components.VerificationBadges
import com.example.ui.components.WarriorAvatar
import com.example.ui.components.WarriorGradientButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountAndSettingsScreen(
    ownProfile: DiscoveryProfile?,
    accountSettings: UserAccountSettings?,
    isOwner: Boolean,
    onEditProfile: () -> Unit,
    onOpenMembership: () -> Unit,
    onOpenSafetyCenter: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenOwnerDashboard: () -> Unit,
    onSavePreferences: (Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onCancelSubscription: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var notifyMatches by remember(accountSettings) { mutableStateOf(accountSettings?.notifyMatches ?: true) }
    var notifyLikes by remember(accountSettings) { mutableStateOf(accountSettings?.notifyLikes ?: true) }
    var notifyMessages by remember(accountSettings) { mutableStateOf(accountSettings?.notifyMessages ?: true) }
    var notifyViews by remember(accountSettings) { mutableStateOf(accountSettings?.notifyProfileViews ?: true) }
    var notifyBilling by remember(accountSettings) { mutableStateOf(accountSettings?.notifyBilling ?: true) }
    var notifyEvents by remember(accountSettings) { mutableStateOf(accountSettings?.notifyEvents ?: true) }
    var notifySecurity by remember(accountSettings) { mutableStateOf(accountSettings?.notifySecurity ?: true) }
    var hideDistance by remember(accountSettings) { mutableStateOf(accountSettings?.hideDistance ?: false) }
    var readReceipts by remember(accountSettings) { mutableStateOf(accountSettings?.readReceiptsEnabled ?: true) }
    var confirmDelete by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val tier = MembershipTier.fromString(accountSettings?.membershipTier)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        TopAppBar(
            title = { Text("Account & Settings", style = MaterialTheme.typography.headlineSmall, color = IvoryWhite) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianBlack)
        )

        LazyColumn(
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Profile Summary Header
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = GarnetContainer,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            WarriorAvatar(
                                displayName = ownProfile?.displayName ?: "W",
                                photoUri = ownProfile?.photoUris?.firstOrNull(),
                                size = 62.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ownProfile?.displayName ?: "Profile Incomplete",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = IvoryWhite
                                )
                                Text(
                                    text = accountSettings?.email ?: "Verified Google Member",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IvoryMuted
                                )
                                Spacer(Modifier.height(4.dp))
                                TierBadge(tier = tier)
                            }
                            IconButton(onClick = onEditProfile, modifier = Modifier.testTag("edit_profile_button")) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = ChampagneGold)
                            }
                        }
                        if (ownProfile != null) {
                            VerificationBadges(ownProfile.photoVerified, ownProfile.identityVerified)
                        }
                    }
                }
            }

            // Owner-Only Private Admin Entry
            if (isOwner) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ChampagneGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, ChampagneGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenOwnerDashboard() }
                            .testTag("owner_admin_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, null, tint = ChampagneGold, modifier = Modifier.size(28.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Redeemed Warrior Owner Dashboard", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                Text("Analytics, MRR/ARR, pricing controls, promo codes & moderation", style = MaterialTheme.typography.bodySmall, color = IvoryWhite)
                            }
                        }
                    }
                }
            }

            // Quick Links: Memberships, Safety Center, Notifications
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MenuActionTile(
                        icon = Icons.Filled.WorkspacePremium,
                        title = "Membership & Add-Ons",
                        subtitle = "Compare Free, Plus, Elite & Royal • Promo Codes & Receipts",
                        accent = ChampagneGold,
                        testTag = "open_membership_tile",
                        onClick = onOpenMembership
                    )
                    MenuActionTile(
                        icon = Icons.Filled.Security,
                        title = "Safety & Trust Center",
                        subtitle = "Verification, scam alerts, blocked users & safety reports",
                        accent = EmeraldVerified,
                        testTag = "open_safety_tile",
                        onClick = onOpenSafetyCenter
                    )
                    MenuActionTile(
                        icon = Icons.Filled.NotificationsActive,
                        title = "Notification Inbox",
                        subtitle = "Matches, likes, billing updates & security alerts",
                        accent = HotGlitterPink,
                        testTag = "open_notifications_tile",
                        onClick = onOpenNotifications
                    )
                }
            }

            // Customizable Notification & Privacy Preferences
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GarnetContainer,
                    border = BorderStroke(1.dp, OutlinePlum)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Privacy & Notification Preferences", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            OutlinedButton(
                                onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                border = BorderStroke(1.dp, RoseGold),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Enable Device Push Alerts", color = RoseGold)
                            }
                        }
                        SettingSwitchRow("Hide approximate distance", hideDistance) { hideDistance = it }
                        SettingSwitchRow("Read receipts (Plus/Elite/Royal)", readReceipts) { readReceipts = it }
                        SettingSwitchRow("New match alerts", notifyMatches) { notifyMatches = it }
                        SettingSwitchRow("New like alerts", notifyLikes) { notifyLikes = it }
                        SettingSwitchRow("Message notifications", notifyMessages) { notifyMessages = it }
                        SettingSwitchRow("Profile view alerts", notifyViews) { notifyViews = it }
                        SettingSwitchRow("Billing & renewal alerts", notifyBilling) { notifyBilling = it }
                        SettingSwitchRow("Community event alerts", notifyEvents) { notifyEvents = it }
                        SettingSwitchRow("Security alerts", notifySecurity) { notifySecurity = it }
                        Spacer(Modifier.height(6.dp))
                        WarriorGradientButton(
                            text = "Save Preferences",
                            onClick = {
                                onSavePreferences(
                                    notifyMatches, notifyLikes, notifyMessages, notifyViews,
                                    notifyBilling, notifyEvents, notifySecurity, hideDistance, readReceipts
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Subscription & Account Actions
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
                        Text("Account Controls", style = MaterialTheme.typography.titleMedium, color = IvoryWhite)
                        if (tier != MembershipTier.FREE) {
                            OutlinedButton(
                                onClick = onCancelSubscription,
                                border = BorderStroke(1.dp, RoseGold),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cancel Auto-Renewal", color = RoseGold)
                            }
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, ChampagneGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sign Out", color = ChampagneGold)
                        }
                        OutlinedButton(
                            onClick = { confirmDelete = true },
                            border = BorderStroke(1.dp, CrimsonAlert),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.DeleteForever, null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Delete My Account Data", color = CrimsonAlert)
                        }
                    }
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = GarnetContainer,
            title = { Text("Delete Account?", color = CrimsonAlert) },
            text = {
                Text(
                    "This permanently removes your dating profile and private account settings from Warrior Connections.",
                    color = IvoryMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDeleteAccount()
                    }
                ) { Text("Delete", color = CrimsonAlert) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel", color = IvoryWhite) }
            }
        )
    }
}

@Composable
private fun MenuActionTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = GarnetContainer,
        border = BorderStroke(1.dp, OutlinePlum),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(26.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = IvoryWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = IvoryMuted)
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = IvoryWhite)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = ChampagneGold, checkedTrackColor = DeepMagenta)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyCenterScreen(
    ownProfile: DiscoveryProfile?,
    blocks: List<BlockEdge>,
    onToggleVerification: (Boolean, Boolean) -> Unit,
    onUnblock: (String) -> Unit,
    onSubmitReport: (String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var reportedName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Scam / Financial Request") }
    var details by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        TopAppBar(
            title = { Text("Safety & Trust Center", style = MaterialTheme.typography.headlineSmall, color = IvoryWhite) },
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
                    border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.VerifiedUser, null, tint = EmeraldVerified)
                            Text("Identity & Photo Verification", style = MaterialTheme.typography.titleMedium, color = IvoryWhite)
                        }
                        Text(
                            "Confirm your photo and identity pledge to display trust badges on your profile. Free and paid members have equal access to verification and safety tools.",
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onToggleVerification(!(ownProfile?.photoVerified ?: false), ownProfile?.identityVerified ?: false)
                                },
                                border = BorderStroke(1.dp, EmeraldVerified),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (ownProfile?.photoVerified == true) "Photo Verified ✓" else "Verify Photo",
                                    color = EmeraldVerified
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    onToggleVerification(ownProfile?.photoVerified ?: false, !(ownProfile?.identityVerified ?: false))
                                },
                                border = BorderStroke(1.dp, ChampagneGold),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (ownProfile?.identityVerified == true) "ID Verified ✓" else "Verify ID",
                                    color = ChampagneGold
                                )
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GarnetContainer,
                    border = BorderStroke(1.dp, OutlinePlum)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Dating Safety & Scam Prevention", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                        Text("• Location Privacy: Warrior Connections never shares exact GPS coordinates or street addresses.", style = MaterialTheme.typography.bodySmall, color = IvoryMuted)
                        Text("• Financial Safety: Never send wire transfers, gift cards, crypto, or loans to anyone you meet online.", style = MaterialTheme.typography.bodySmall, color = IvoryMuted)
                        Text("• First Date Safety: Meet in well-lit public places, tell a trusted friend, and keep your own transportation.", style = MaterialTheme.typography.bodySmall, color = IvoryMuted)
                        Text("• Support Resources: Contact support@redeemedwarrior.org or local emergency services if you ever feel unsafe.", style = MaterialTheme.typography.bodySmall, color = RoseGold)
                    }
                }
            }

            // Blocked Members
            item {
                Text("Blocked Members (${blocks.size})", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            }
            if (blocks.isEmpty()) {
                item {
                    Text("You have no blocked members.", style = MaterialTheme.typography.bodySmall, color = IvoryMuted)
                }
            } else {
                items(blocks, key = { it.id }) { block ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GarnetContainerHigh
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(block.blockedName, style = MaterialTheme.typography.titleSmall, color = IvoryWhite)
                                Text(block.reason, style = MaterialTheme.typography.bodySmall, color = IvoryMuted)
                            }
                            TextButton(onClick = { onUnblock(block.id) }) {
                                Text("Unblock", color = HotGlitterPink)
                            }
                        }
                    }
                }
            }

            // Direct Safety Report Form
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GarnetContainer,
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Report Suspicious Behavior", style = MaterialTheme.typography.titleMedium, color = CrimsonAlert)
                        OutlinedTextField(
                            value = reportedName,
                            onValueChange = { reportedName = it },
                            label = { Text("Member Name / Handle") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = category,
                            onValueChange = { category = it },
                            label = { Text("Reason Category") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = details,
                            onValueChange = { details = it },
                            label = { Text("What happened?") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        WarriorGradientButton(
                            text = "Submit Safety Report",
                            onClick = {
                                if (reportedName.isNotBlank() && details.trim().length >= 5) {
                                    onSubmitReport("manual_report", reportedName.trim(), category.trim(), details.trim())
                                    reportedName = ""
                                    details = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onMarkRead: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        TopAppBar(
            title = { Text("Notifications", style = MaterialTheme.typography.headlineSmall, color = IvoryWhite) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianBlack)
        )
        LazyColumn(
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (notifications.isEmpty()) {
                item {
                    Text("No notifications yet.", style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                }
            } else {
                items(notifications, key = { it.id }) { n ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (n.read) GarnetContainer else GarnetContainerHigh,
                        border = BorderStroke(1.dp, if (n.read) OutlinePlum else HotGlitterPink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (!n.read) onMarkRead(n.id) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                                Text(n.category, style = MaterialTheme.typography.labelSmall, color = RoseGold)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(n.body, style = MaterialTheme.typography.bodySmall, color = IvoryWhite)
                        }
                    }
                }
            }
        }
    }
}
