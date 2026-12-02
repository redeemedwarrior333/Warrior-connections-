package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CommunityPost
import com.example.data.VirtualEvent
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.GarnetContainer
import com.example.ui.theme.GarnetContainerHigh
import com.example.ui.theme.HotGlitterPink
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlinePlum
import com.example.ui.theme.RoseGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommunityScreen(
    posts: List<CommunityPost>,
    events: List<VirtualEvent>,
    onCreatePost: (String, String, String) -> Unit,
    onLikePost: (String) -> Unit,
    onRsvpEvent: (String) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    var showComposer by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ObsidianBlack,
        floatingActionButton = {
            if (tabIndex == 0) {
                FloatingActionButton(
                    onClick = { showComposer = true },
                    containerColor = HotGlitterPink,
                    contentColor = IvoryWhite,
                    modifier = Modifier.testTag("new_community_post_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Start Community Discussion")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_community_banner),
                    contentDescription = "Warrior Community Lounge",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.35f), ObsidianBlack.copy(alpha = 0.92f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text("Warrior Community", style = MaterialTheme.typography.headlineMedium, color = IvoryWhite)
                    Text("Respectful discussions, shared advice & virtual singles events", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                }
            }

            TabRow(
                selectedTabIndex = tabIndex,
                containerColor = ObsidianBlack,
                contentColor = ChampagneGold,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[tabIndex]),
                        color = HotGlitterPink
                    )
                }
            ) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Discussions") })
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Virtual Events") })
            }

            when (tabIndex) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = DeepMagenta.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, OutlinePlum)
                            ) {
                                Text(
                                    text = "Community Guidelines: Lead with kindness, honesty, and respect. Zero harassment, solicitation, or explicit content.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoseGold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        if (posts.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = GarnetContainer,
                                    border = BorderStroke(1.dp, OutlinePlum)
                                ) {
                                    Text(
                                        text = "No community threads yet. Tap + to start the first conversation on intentional dating, boundaries, or first-date tips!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IvoryMuted,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                            }
                        } else {
                            items(posts, key = { it.id }) { post ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = GarnetContainer,
                                    border = BorderStroke(1.dp, OutlinePlum)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = GarnetContainerHigh
                                            ) {
                                                Text(
                                                    text = post.topic,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ChampagneGold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            Text(post.authorName, style = MaterialTheme.typography.labelSmall, color = IvoryMuted)
                                        }
                                        Text(post.title, style = MaterialTheme.typography.titleMedium, color = IvoryWhite)
                                        Text(post.body, style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            OutlinedButton(
                                                onClick = { onLikePost(post.id) },
                                                border = BorderStroke(1.dp, OutlinePlum)
                                            ) {
                                                Icon(Icons.Filled.ThumbUp, null, tint = HotGlitterPink, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("${post.likeCount} Appreciate", color = IvoryWhite)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (events.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = GarnetContainer,
                                    border = BorderStroke(1.dp, OutlinePlum)
                                ) {
                                    Text(
                                        text = "Upcoming virtual singles mixers and relationship workshops will appear here once published by the Redeemed Warrior host.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IvoryMuted,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                            }
                        } else {
                            items(events, key = { it.id }) { event ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = GarnetContainer,
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Filled.Event, null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                            Text(event.scheduleLabel, style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                                        }
                                        Text(event.title, style = MaterialTheme.typography.titleLarge, color = IvoryWhite)
                                        Text(event.description, style = MaterialTheme.typography.bodyMedium, color = IvoryMuted)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${event.requiredTier} Tier • ${event.rsvpCount} Attending",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = RoseGold
                                            )
                                            OutlinedButton(
                                                onClick = { onRsvpEvent(event.id) },
                                                border = BorderStroke(1.dp, HotGlitterPink)
                                            ) {
                                                Text("RSVP", color = HotGlitterPink)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showComposer) {
        var topic by remember { mutableStateOf("Intentional Dating") }
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showComposer = false },
            containerColor = GarnetContainer,
            title = { Text("Start a Community Discussion", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Intentional Dating", "Boundaries", "First Dates", "Advice").forEach { t ->
                            FilterChip(
                                selected = topic == t,
                                onClick = { topic = t },
                                label = { Text(t) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepMagenta,
                                    selectedLabelColor = IvoryWhite
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Share your thoughts respectfully...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (title.trim().length >= 3 && body.trim().length >= 5) {
                            onCreatePost(topic, title, body)
                            showComposer = false
                        }
                    }
                ) {
                    Text("Publish", color = HotGlitterPink)
                }
            },
            dismissButton = {
                TextButton(onClick = { showComposer = false }) {
                    Text("Cancel", color = IvoryMuted)
                }
            }
        )
    }
}
