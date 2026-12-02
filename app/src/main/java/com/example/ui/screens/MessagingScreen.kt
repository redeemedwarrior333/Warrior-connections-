package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BlockEdge
import com.example.data.ChatMessage
import com.example.data.ChatMessageType
import com.example.data.MatchConnection
import com.example.data.MembershipTier
import com.example.ui.components.WarriorAvatar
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagingScreen(
    currentUserId: String,
    membershipTier: MembershipTier,
    readReceiptsEnabled: Boolean,
    matches: List<MatchConnection>,
    blocks: List<BlockEdge>,
    activeMatchId: String?,
    messages: List<ChatMessage>,
    onSelectMatch: (String?) -> Unit,
    onSendMessage: (MatchConnection, String, ChatMessageType) -> Unit,
    onUnmatch: (String) -> Unit,
    onBlockUser: (String, String, String) -> Unit,
    onReportUser: (String, String, String, String) -> Unit
) {
    val blockedIds = remember(blocks) { blocks.map { it.blockedId }.toSet() }
    val visibleMatches = remember(matches, blockedIds) {
        matches.filter { m ->
            val partnerId = m.participantUids.firstOrNull { it != currentUserId }
            partnerId != null && partnerId !in blockedIds
        }
    }

    val activeMatch = visibleMatches.firstOrNull { it.id == activeMatchId }

    if (activeMatch == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack)
        ) {
            TopAppBar(
                title = { Text("Connections & Messages", style = MaterialTheme.typography.headlineSmall, color = IvoryWhite) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianBlack)
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (visibleMatches.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = GarnetContainer,
                            border = BorderStroke(1.dp, OutlinePlum)
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("No Mutual Matches Yet", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                                Text(
                                    "Messaging opens automatically when two members mutually like each other in Discover. Never send financial details or move too quickly off-platform.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IvoryMuted
                                )
                            }
                        }
                    }
                } else {
                    items(visibleMatches, key = { it.id }) { match ->
                        val partnerId = match.participantUids.firstOrNull { it != currentUserId } ?: ""
                        val partnerName = match.participantNames[partnerId] ?: "Warrior Match"
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = GarnetContainer,
                            border = BorderStroke(1.dp, OutlinePlum),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectMatch(match.id) }
                                .testTag("match_card_${match.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                WarriorAvatar(displayName = partnerName, photoUri = null, size = 54.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(partnerName, style = MaterialTheme.typography.titleMedium, color = IvoryWhite)
                                        Text("${match.compatibilityScore}% Match", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = match.lastMessagePreview,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IvoryMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        BackHandler { onSelectMatch(null) }

        val partnerId = activeMatch.participantUids.firstOrNull { it != currentUserId } ?: ""
        val partnerName = activeMatch.participantNames[partnerId] ?: "Warrior Match"
        var draft by remember { mutableStateOf("") }
        var menuOpen by remember { mutableStateOf(false) }
        var showSafetyDialog by remember { mutableStateOf(false) }

        val photoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                onSendMessage(activeMatch, "[Shared Photo Attachment: ${uri.lastPathSegment ?: "image"}]", ChatMessageType.PHOTO_NOTE)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack)
        ) {
            TopAppBar(
                title = {
                    Column {
                        Text(partnerName, style = MaterialTheme.typography.titleMedium, color = IvoryWhite)
                        Text("${activeMatch.compatibilityScore}% Compatibility Insight", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { onSelectMatch(null) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to matches", tint = ChampagneGold)
                    }
                },
                actions = {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Connection options", tint = IvoryWhite)
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Unmatch") },
                            onClick = {
                                menuOpen = false
                                onUnmatch(activeMatch.id)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Block & Report") },
                            onClick = {
                                menuOpen = false
                                showSafetyDialog = true
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GarnetContainer)
            )

            // Scam & Safety Reminder Strip
            Surface(
                color = DeepMagenta.copy(alpha = 0.25f),
                border = BorderStroke(0.5.dp, OutlinePlum)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Security, null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Safety: Keep chats on Warrior Connections. Never send money, gift cards, or crypto.",
                        style = MaterialTheme.typography.labelSmall,
                        color = IvoryMuted
                    )
                }
            }

            // Messages List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == currentUserId
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isMine) 18.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 18.dp
                            ),
                            color = if (isMine) DeepMagenta else GarnetContainer,
                            border = if (msg.flaggedHarassment) BorderStroke(1.dp, CrimsonAlert) else null,
                            modifier = Modifier.widthIn(max = 290.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = IvoryWhite)
                                if (msg.flaggedHarassment) {
                                    Text(
                                        "Safety Alert: Screened for suspicious/unwanted language",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold
                                    )
                                }
                            }
                        }
                        if (isMine && readReceiptsEnabled && membershipTier.rank >= MembershipTier.PLUS.rank) {
                            Text(
                                text = if (msg.readByRecipient) "Read" else "Delivered",
                                style = MaterialTheme.typography.labelSmall,
                                color = IvoryMuted,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }

            // Rich Controls + Input Composer
            Surface(
                color = GarnetContainer,
                border = BorderStroke(1.dp, OutlinePlum)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Share safe photo", tint = RoseGold)
                        }
                        IconButton(
                            onClick = {
                                onSendMessage(activeMatch, "[Voice Note Greeting — 0:12]", ChatMessageType.VOICE_NOTE)
                            }
                        ) {
                            Icon(Icons.Filled.Mic, contentDescription = "Send voice note", tint = ChampagneGold)
                        }
                        IconButton(
                            onClick = {
                                onSendMessage(activeMatch, "[Invited $partnerName to a Safe Video Check-In]", ChatMessageType.VIDEO_INVITE)
                            }
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = "Invite to video call", tint = HotGlitterPink)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it.take(1000) },
                            placeholder = { Text("Write a thoughtful message...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ChampagneGold,
                                unfocusedBorderColor = OutlinePlum,
                                focusedTextColor = IvoryWhite,
                                unfocusedTextColor = IvoryWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input")
                        )
                        IconButton(
                            onClick = {
                                if (draft.isNotBlank()) {
                                    onSendMessage(activeMatch, draft, ChatMessageType.TEXT)
                                    draft = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("send_chat_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = HotGlitterPink)
                        }
                    }
                }
            }
        }

        if (showSafetyDialog) {
            SafetyActionDialog(
                targetName = partnerName,
                onDismiss = { showSafetyDialog = false },
                onBlock = { reason ->
                    onBlockUser(partnerId, partnerName, reason)
                    showSafetyDialog = false
                    onSelectMatch(null)
                },
                onReport = { cat, details ->
                    onReportUser(partnerId, partnerName, cat, details)
                    showSafetyDialog = false
                }
            )
        }
    }
}
