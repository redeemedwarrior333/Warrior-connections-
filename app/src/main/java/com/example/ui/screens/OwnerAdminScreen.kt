package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MembershipPlanConfig
import com.example.data.OwnerAnalyticsSnapshot
import com.example.data.UiState
import com.example.ui.components.StatPillCard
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerAdminScreen(
    analyticsState: UiState<OwnerAnalyticsSnapshot>,
    onRefresh: () -> Unit,
    onSavePlanConfig: (MembershipPlanConfig) -> Unit,
    onCreatePromoCode: (String, String, Long, Long) -> Unit,
    onCreateEvent: (String, String, String, String, String, Double) -> Unit,
    onResolveReport: (String, String) -> Unit,
    onSeedShowcase: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        onRefresh()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        TopAppBar(
            title = { Text("Redeemed Warrior Owner", style = MaterialTheme.typography.headlineSmall, color = ChampagneGold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
                }
            },
            actions = {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh analytics", tint = IvoryWhite)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianBlack)
        )

        when (analyticsState) {
            is UiState.Loading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = ChampagneGold)
                    Spacer(Modifier.height(12.dp))
                    Text("Loading Redeemed Warrior telemetry...", color = IvoryMuted)
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(analyticsState.message, color = CrimsonAlert)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = onRefresh) { Text("Retry", color = ChampagneGold) }
                }
            }

            is UiState.Success -> {
                val data = analyticsState.data
                var plusMo by remember(data.planConfig) { mutableStateOf(data.planConfig.plusMonthlyUsd.toString()) }
                var plusYr by remember(data.planConfig) { mutableStateOf(data.planConfig.plusAnnualUsd.toString()) }
                var eliteMo by remember(data.planConfig) { mutableStateOf(data.planConfig.eliteMonthlyUsd.toString()) }
                var eliteYr by remember(data.planConfig) { mutableStateOf(data.planConfig.eliteAnnualUsd.toString()) }
                var royalMo by remember(data.planConfig) { mutableStateOf(data.planConfig.royalMonthlyUsd.toString()) }
                var royalYr by remember(data.planConfig) { mutableStateOf(data.planConfig.royalAnnualUsd.toString()) }
                var trialDays by remember(data.planConfig) { mutableStateOf(data.planConfig.freeTrialDays.toString()) }

                var newPromoCode by remember { mutableStateOf("") }
                var newPromoTier by remember { mutableStateOf("ELITE") }
                var newPromoDays by remember { mutableStateOf("14") }

                var eventTitle by remember { mutableStateOf("") }
                var eventDesc by remember { mutableStateOf("") }
                var eventSchedule by remember { mutableStateOf("Saturdays • 8:00 PM CST") }

                LazyColumn(
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Revenue & Members Overview
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatPillCard("Members", data.totalMembers.toString(), IvoryWhite, Modifier.weight(1f))
                            StatPillCard("Active Visible", data.activeVisibleMembers.toString(), EmeraldVerified, Modifier.weight(1f))
                            StatPillCard("MRR", String.format(Locale.US, "$%.2f", data.mrrUsd), ChampagneGold, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatPillCard("ARR", String.format(Locale.US, "$%.0f", data.arrUsd), RoseGold, Modifier.weight(1f))
                            StatPillCard("Cancellations", data.cancellationsCount.toString(), CrimsonAlert, Modifier.weight(1f))
                            StatPillCard("AI Calls", "${data.totalAiCalls} ($${String.format(Locale.US, "%.3f", data.totalAiCostUsd)})", HotGlitterPink, Modifier.weight(1f))
                        }
                    }

                    // Tier Breakdown Canvas Chart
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
                                Text("Membership Distribution Chart", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                val counts = listOf(
                                    Triple("Free", data.freeCount, IvoryMuted),
                                    Triple("Plus", data.plusCount, HotGlitterPink),
                                    Triple("Elite", data.eliteCount, RoseGold),
                                    Triple("Royal", data.royalCount, ChampagneGold)
                                )
                                val maxVal = counts.maxOf { it.second }.coerceAtLeast(1)
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                ) {
                                    val barW = size.width / (counts.size * 2f)
                                    counts.forEachIndexed { idx, (_, count, color) ->
                                        val ratio = count.toFloat() / maxVal.toFloat()
                                        val barH = (size.height - 16f) * ratio.coerceAtLeast(0.08f)
                                        val left = idx * (barW * 2f) + barW * 0.5f
                                        drawRoundRect(
                                            color = color,
                                            topLeft = Offset(left, size.height - barH),
                                            size = Size(barW, barH),
                                            cornerRadius = CornerRadius(12f, 12f)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    counts.forEach { (label, count, color) ->
                                        Text("$label: $count", style = MaterialTheme.typography.labelSmall, color = color)
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        val csv = buildString {
                                            appendLine("Redeemed Warrior - Financial & Membership Report")
                                            appendLine("TotalMembers,${data.totalMembers}")
                                            appendLine("Free,${data.freeCount}")
                                            appendLine("Plus,${data.plusCount}")
                                            appendLine("Elite,${data.eliteCount}")
                                            appendLine("Royal,${data.royalCount}")
                                            appendLine("MRR_USD,${String.format(Locale.US, "%.2f", data.mrrUsd)}")
                                            appendLine("ARR_USD,${String.format(Locale.US, "%.2f", data.arrUsd)}")
                                            appendLine("AI_Calls,${data.totalAiCalls}")
                                            appendLine("AI_Estimated_Cost_USD,${String.format(Locale.US, "%.4f", data.totalAiCostUsd)}")
                                        }
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/csv"
                                            putExtra(Intent.EXTRA_SUBJECT, "Warrior Connections Financial Report")
                                            putExtra(Intent.EXTRA_TEXT, csv)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Export Financial Report"))
                                    },
                                    border = BorderStroke(1.dp, ChampagneGold),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.Download, null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Export Financial Report (CSV)", color = ChampagneGold)
                                }
                            }
                        }
                    }

                    // Dynamic Price & Trial Config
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
                                Text("Live Subscription Price & Benefit Controls", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(plusMo, { plusMo = it }, label = { Text("Plus $/mo") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(plusYr, { plusYr = it }, label = { Text("Plus $/yr") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(eliteMo, { eliteMo = it }, label = { Text("Elite $/mo") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(eliteYr, { eliteYr = it }, label = { Text("Elite $/yr") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(royalMo, { royalMo = it }, label = { Text("Royal $/mo") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(royalYr, { royalYr = it }, label = { Text("Royal $/yr") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                OutlinedTextField(trialDays, { trialDays = it }, label = { Text("Free Trial Days") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                WarriorGradientButton(
                                    text = "Save Live Pricing Config",
                                    onClick = {
                                        onSavePlanConfig(
                                            data.planConfig.copy(
                                                plusMonthlyUsd = plusMo.toDoubleOrNull() ?: 9.99,
                                                plusAnnualUsd = plusYr.toDoubleOrNull() ?: 89.99,
                                                eliteMonthlyUsd = eliteMo.toDoubleOrNull() ?: 19.99,
                                                eliteAnnualUsd = eliteYr.toDoubleOrNull() ?: 179.99,
                                                royalMonthlyUsd = royalMo.toDoubleOrNull() ?: 34.99,
                                                royalAnnualUsd = royalYr.toDoubleOrNull() ?: 299.99,
                                                freeTrialDays = trialDays.toLongOrNull() ?: 7L
                                            )
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Promo Code Manager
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
                                Text("Promo Code Management (${data.promoCodes.size} active)", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                OutlinedTextField(newPromoCode, { newPromoCode = it.uppercase() }, label = { Text("Code (e.g. ROYALVIP)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(newPromoTier, { newPromoTier = it.uppercase() }, label = { Text("Tier (PLUS/ELITE/ROYAL)") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(newPromoDays, { newPromoDays = it.filter(Char::isDigit) }, label = { Text("Days") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (newPromoCode.isNotBlank()) {
                                            onCreatePromoCode(newPromoCode, newPromoTier.ifBlank { "ELITE" }, 100L, newPromoDays.toLongOrNull() ?: 14L)
                                            newPromoCode = ""
                                        }
                                    },
                                    border = BorderStroke(1.dp, HotGlitterPink),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Create Promo Code", color = HotGlitterPink)
                                }
                                data.promoCodes.forEach { p ->
                                    Text("${p.code} -> ${p.grantTier} (${p.durationDays}d) • Redeemed ${p.redemptionCount}x", style = MaterialTheme.typography.bodySmall, color = IvoryMuted)
                                }
                            }
                        }
                    }

                    // Virtual Event Publisher & Showcase Seeder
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
                                Text("Community Events & Owner Tools", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                OutlinedTextField(eventTitle, { eventTitle = it }, label = { Text("Event Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(eventDesc, { eventDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(eventSchedule, { eventSchedule = it }, label = { Text("Schedule Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedButton(
                                    onClick = {
                                        if (eventTitle.isNotBlank() && eventDesc.isNotBlank()) {
                                            onCreateEvent(eventTitle, eventDesc, "Singles Mixer", eventSchedule, "FREE", 0.0)
                                            eventTitle = ""
                                            eventDesc = ""
                                        }
                                    },
                                    border = BorderStroke(1.dp, RoseGold),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Publish Virtual Event", color = RoseGold)
                                }
                                OutlinedButton(
                                    onClick = onSeedShowcase,
                                    border = BorderStroke(1.dp, ChampagneGold),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Load Showcase Ambassador Profiles & Launch Promo", color = ChampagneGold)
                                }
                            }
                        }
                    }

                    // Moderation Queue
                    item {
                        Text("Safety Moderation Queue (${data.openReports.size})", style = MaterialTheme.typography.titleMedium, color = CrimsonAlert)
                    }
                    items(data.openReports, key = { it.id }) { report ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = GarnetContainerHigh
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("${report.reportedName} • ${report.category} [${report.status}]", style = MaterialTheme.typography.titleSmall, color = IvoryWhite)
                                Text(report.details, style = MaterialTheme.typography.bodySmall, color = IvoryMuted)
                                if (report.status != "resolved") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(onClick = { onResolveReport(report.id, "reviewed") }) {
                                            Text("Mark Reviewed", color = ChampagneGold)
                                        }
                                        TextButton(onClick = { onResolveReport(report.id, "resolved") }) {
                                            Text("Resolve", color = EmeraldVerified)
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
