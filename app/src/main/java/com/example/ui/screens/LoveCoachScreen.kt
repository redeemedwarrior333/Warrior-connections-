package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CoachMessage
import com.example.data.MembershipTier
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

@Composable
fun LoveCoachScreen(
    membershipTier: MembershipTier,
    messages: List<CoachMessage>,
    streamingText: String?,
    isBusy: Boolean,
    errorText: String?,
    onSendPrompt: (String) -> Unit,
    onOpenMembership: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = listOf(
        "Help me write a warm, confident bio",
        "Give me 3 playful first-message openers",
        "What red flags or love-bombing signs should I watch for?",
        "How do I set healthy boundaries early on?",
        "Prepare me for an intentional first date"
    )

    LaunchedEffect(messages.size, streamingText) {
        val target = (messages.size + if (streamingText != null) 1 else 0).coerceAtLeast(1) - 1
        listState.animateScrollToItem(target)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Coach Header
        Surface(
            color = GarnetContainer,
            border = BorderStroke(1.dp, OutlinePlum)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_coach_emblem),
                    contentDescription = "Warrior Love Coach emblem",
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Warrior Love Coach",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ChampagneGold
                    )
                    Text(
                        text = if (membershipTier.rank >= MembershipTier.ELITE.rank) {
                            "AI Companion • Unlimited Elite/Royal Access"
                        } else {
                            "AI Companion • Basic Access (Upgrade to Elite for unlimited)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = RoseGold
                    )
                }
            }
        }

        // Quick Prompts Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { suggestion ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GarnetContainerHigh,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                    modifier = Modifier.clickable(enabled = !isBusy) { onSendPrompt(suggestion) }
                ) {
                    Text(
                        text = suggestion,
                        style = MaterialTheme.typography.labelMedium,
                        color = IvoryWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Conversation Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (msg.isUser) DeepMagenta else GarnetContainer,
                        border = if (!msg.isUser) BorderStroke(1.dp, OutlinePlum) else null,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryWhite,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            if (streamingText != null) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = GarnetContainer,
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                            modifier = Modifier.widthIn(max = 310.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = streamingText.ifBlank { "Warrior Love Coach is thinking..." },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IvoryWhite
                                )
                            }
                        }
                    }
                }
            }

            if (errorText != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CrimsonAlert.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CrimsonAlert),
                        modifier = Modifier.clickable { onOpenMembership() }
                    ) {
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryWhite,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Composer
        Surface(
            color = GarnetContainer,
            border = BorderStroke(1.dp, OutlinePlum)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask Warrior Love Coach anything...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = OutlinePlum,
                        focusedTextColor = IvoryWhite,
                        unfocusedTextColor = IvoryWhite
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("coach_input")
                )
                IconButton(
                    onClick = {
                        if (input.isNotBlank() && !isBusy) {
                            val text = input
                            input = ""
                            onSendPrompt(text)
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("coach_send_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = ChampagneGold, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to Love Coach", tint = HotGlitterPink)
                    }
                }
            }
        }
    }
}
