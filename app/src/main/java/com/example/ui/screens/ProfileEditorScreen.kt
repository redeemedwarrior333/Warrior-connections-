package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DiscoveryProfile
import com.example.ui.components.WarriorGradientButton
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileEditorScreen(
    existingProfile: DiscoveryProfile?,
    currentUserId: String,
    onSaveProfile: (DiscoveryProfile) -> Unit,
    onAiPolishBio: (String, List<String>, List<String>, (String) -> Unit) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val isWizard = existingProfile == null
    var wizardStep by remember { mutableIntStateOf(0) }

    var displayName by remember(existingProfile) { mutableStateOf(existingProfile?.displayName ?: "") }
    var ageText by remember(existingProfile) { mutableStateOf((existingProfile?.age ?: 26L).toString()) }
    var cityRegion by remember(existingProfile) { mutableStateOf(existingProfile?.cityRegion ?: "") }
    var maxDistance by remember(existingProfile) { mutableStateOf((existingProfile?.maxDistanceMiles ?: 50L).toFloat()) }
    var genderIdentity by remember(existingProfile) { mutableStateOf(existingProfile?.genderIdentity ?: "Woman") }
    var interestedIn by remember(existingProfile) { mutableStateOf(existingProfile?.interestedIn ?: listOf("Everyone")) }
    var orientation by remember(existingProfile) { mutableStateOf(existingProfile?.relationshipOrientation ?: "Monogamous") }
    var intention by remember(existingProfile) { mutableStateOf(existingProfile?.relationshipIntention ?: "Long-term relationship") }
    var communicationStyle by remember(existingProfile) { mutableStateOf(existingProfile?.communicationStyle ?: "Direct & warm") }
    var lifestyleSummary by remember(existingProfile) { mutableStateOf(existingProfile?.lifestyleSummary ?: "Balanced, intentional, active") }
    var familyPreference by remember(existingProfile) { mutableStateOf(existingProfile?.familyPreference ?: "Open to children") }
    var faithPreference by remember(existingProfile) { mutableStateOf(existingProfile?.faithPreference ?: "") }
    var bio by remember(existingProfile) { mutableStateOf(existingProfile?.bio ?: "") }
    var videoIntroCaption by remember(existingProfile) { mutableStateOf(existingProfile?.videoIntroCaption ?: "") }
    var visibility by remember(existingProfile) { mutableStateOf(existingProfile?.visibility ?: "visible") }
    var selectedInterests by remember(existingProfile) { mutableStateOf(existingProfile?.interests ?: listOf("Coffee", "Travel")) }
    var selectedTraits by remember(existingProfile) { mutableStateOf(existingProfile?.personalityTraits ?: listOf("Empathetic", "Grounded")) }
    var selectedValues by remember(existingProfile) { mutableStateOf(existingProfile?.relationshipValues ?: listOf("Honesty", "Loyalty", "Respect")) }
    var photoUris by remember(existingProfile) { mutableStateOf(existingProfile?.photoUris ?: emptyList()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            photoUris = (photoUris + uris.map { it.toString() }).distinct().take(6)
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ChampagneGold,
        unfocusedBorderColor = OutlinePlum,
        focusedTextColor = IvoryWhite,
        unfocusedTextColor = IvoryWhite,
        focusedLabelColor = ChampagneGold,
        unfocusedLabelColor = IvoryMuted,
        cursorColor = HotGlitterPink
    )

    fun buildAndSubmit() {
        val parsedAge = ageText.toLongOrNull() ?: 0L
        when {
            displayName.trim().length < 2 -> validationError = "Display name must be at least 2 characters."
            parsedAge < 18L -> validationError = "Members must be 18 years or older."
            cityRegion.trim().length < 2 -> validationError = "Please enter your city/region (exact location is never shared)."
            interestedIn.isEmpty() -> validationError = "Select at least one preference for who you want to meet."
            else -> {
                validationError = null
                onSaveProfile(
                    DiscoveryProfile(
                        id = currentUserId,
                        userId = currentUserId,
                        displayName = displayName.trim(),
                        age = parsedAge,
                        cityRegion = cityRegion.trim(),
                        maxDistanceMiles = maxDistance.toLong(),
                        genderIdentity = genderIdentity,
                        interestedIn = interestedIn,
                        relationshipOrientation = orientation,
                        relationshipIntention = intention,
                        bio = bio.trim(),
                        interests = selectedInterests,
                        lifestyleSummary = lifestyleSummary.trim(),
                        personalityTraits = selectedTraits,
                        communicationStyle = communicationStyle,
                        relationshipValues = selectedValues,
                        familyPreference = familyPreference.trim(),
                        faithPreference = faithPreference.trim(),
                        photoUris = photoUris,
                        videoIntroCaption = videoIntroCaption.trim(),
                        visibility = visibility
                    )
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = if (isWizard) "Create Your Warrior Profile" else "Edit Dating Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IvoryWhite
                )
            },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianBlack)
        )

        if (isWizard) {
            LinearProgressIndicator(
                progress = { (wizardStep + 1) / 4f },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = HotGlitterPink,
                trackColor = GarnetContainerHigh
            )
            Text(
                text = "Step ${wizardStep + 1} of 4",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!isWizard || wizardStep == 0) {
                SectionCard("1. Identity & Location Privacy") {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Age (18+ Required)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cityRegion,
                        onValueChange = { cityRegion = it },
                        label = { Text("City / Metro Area (never exact address)") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_city_input")
                    )
                    Text(
                        text = "Discovery Distance: ${maxDistance.toInt()} miles",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoseGold
                    )
                    Slider(
                        value = maxDistance,
                        onValueChange = { maxDistance = it },
                        valueRange = 5f..300f,
                        colors = SliderDefaults.colors(thumbColor = HotGlitterPink, activeTrackColor = HotGlitterPink)
                    )
                    Text("Your Gender Identity", style = MaterialTheme.typography.labelMedium, color = IvoryMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Woman", "Man", "Non-binary", "Prefer to self-describe").forEach { option ->
                            SelectablePill(
                                label = option,
                                selected = genderIdentity == option,
                                onClick = { genderIdentity = option }
                            )
                        }
                    }
                }
            }

            if (!isWizard || wizardStep == 1) {
                SectionCard("2. Who You Want to Meet & Intentions") {
                    Text("Interested in meeting", style = MaterialTheme.typography.labelMedium, color = IvoryMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Women", "Men", "Non-binary", "Everyone").forEach { opt ->
                            val isSelected = interestedIn.contains(opt)
                            SelectablePill(
                                label = opt,
                                selected = isSelected,
                                onClick = {
                                    interestedIn = if (isSelected && interestedIn.size > 1) {
                                        interestedIn - opt
                                    } else {
                                        (interestedIn + opt).distinct()
                                    }
                                }
                            )
                        }
                    }
                    Text("Relationship Orientation", style = MaterialTheme.typography.labelMedium, color = IvoryMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Monogamous", "Open to exploring", "Partnership-focused").forEach { opt ->
                            SelectablePill(label = opt, selected = orientation == opt, onClick = { orientation = opt })
                        }
                    }
                    Text("Relationship Intention", style = MaterialTheme.typography.labelMedium, color = IvoryMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Long-term relationship", "Marriage-minded", "Intentional dating", "Meaningful companionship").forEach { opt ->
                            SelectablePill(label = opt, selected = intention == opt, onClick = { intention = opt })
                        }
                    }
                    OutlinedTextField(
                        value = familyPreference,
                        onValueChange = { familyPreference = it },
                        label = { Text("Children & Family Preference (Optional)") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = faithPreference,
                        onValueChange = { faithPreference = it },
                        label = { Text("Faith / Spiritual Preference (Optional)") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (!isWizard || wizardStep == 2) {
                SectionCard("3. Values, Personality & Lifestyle") {
                    Text("Core Relationship Values", style = MaterialTheme.typography.labelMedium, color = IvoryMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Loyalty", "Honesty", "Respect", "Trust", "Communication", "Kindness", "Faith", "Growth").forEach { item ->
                            val sel = selectedValues.contains(item)
                            SelectablePill(
                                label = item,
                                selected = sel,
                                onClick = {
                                    selectedValues = if (sel) selectedValues - item else (selectedValues + item).take(10)
                                }
                            )
                        }
                    }
                    Text("Interests & Hobbies", style = MaterialTheme.typography.labelMedium, color = IvoryMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Hiking", "Coffee", "Live Music", "Cooking", "Travel", "Reading", "Fitness", "Art", "Volunteering", "Photography").forEach { item ->
                            val sel = selectedInterests.contains(item)
                            SelectablePill(
                                label = item,
                                selected = sel,
                                onClick = {
                                    selectedInterests = if (sel) selectedInterests - item else (selectedInterests + item).take(15)
                                }
                            )
                        }
                    }
                    Text("Personality Traits", style = MaterialTheme.typography.labelMedium, color = IvoryMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Empathetic", "Grounded", "Adventurous", "Thoughtful", "Humorous", "Loyal", "Warm").forEach { item ->
                            val sel = selectedTraits.contains(item)
                            SelectablePill(
                                label = item,
                                selected = sel,
                                onClick = {
                                    selectedTraits = if (sel) selectedTraits - item else (selectedTraits + item).take(10)
                                }
                            )
                        }
                    }
                    Text("Communication Style", style = MaterialTheme.typography.labelMedium, color = IvoryMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Direct & warm", "Reflective & gentle", "Playful & expressive", "Listener first").forEach { opt ->
                            SelectablePill(label = opt, selected = communicationStyle == opt, onClick = { communicationStyle = opt })
                        }
                    }
                    OutlinedTextField(
                        value = lifestyleSummary,
                        onValueChange = { lifestyleSummary = it },
                        label = { Text("Lifestyle Summary") },
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (!isWizard || wizardStep == 3) {
                SectionCard("4. Bio, Photos & Visibility") {
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it.take(600) },
                        label = { Text("Personal Introduction & Bio") },
                        minLines = 3,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_bio_input")
                    )
                    OutlinedButton(
                        onClick = {
                            onAiPolishBio(bio, selectedInterests, selectedValues) { improved ->
                                bio = improved
                            }
                        },
                        border = BorderStroke(1.dp, ChampagneGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Polish Bio with Warrior Love Coach", color = ChampagneGold)
                    }

                    OutlinedTextField(
                        value = videoIntroCaption,
                        onValueChange = { videoIntroCaption = it.take(160) },
                        label = { Text("Optional Video Intro Prompt / Caption") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Profile Photos (${photoUris.size}/6)", style = MaterialTheme.typography.labelMedium, color = IvoryMuted)
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, RoseGold)
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, null, tint = RoseGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Photos", color = RoseGold)
                        }
                    }

                    if (photoUris.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(photoUris) { uri ->
                                Box(modifier = Modifier.size(86.dp)) {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Selected profile photo",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(14.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = ObsidianBlack.copy(alpha = 0.8f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(22.dp)
                                            .clickable { photoUris = photoUris - uri }
                                    ) {
                                        Icon(Icons.Filled.Close, "Remove photo", tint = IvoryWhite, modifier = Modifier.padding(3.dp))
                                    }
                                }
                            }
                        }
                    }

                    Text("Profile Visibility", style = MaterialTheme.typography.labelMedium, color = IvoryMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("visible" to "Visible in Discovery", "paused" to "Paused", "incognito" to "Incognito").forEach { (key, label) ->
                            SelectablePill(label = label, selected = visibility == key, onClick = { visibility = key })
                        }
                    }
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Bottom Wizard / Save Bar
        Surface(
            color = GarnetContainer,
            border = BorderStroke(1.dp, OutlinePlum)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isWizard && wizardStep > 0) {
                    OutlinedButton(
                        onClick = { wizardStep -= 1 },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        border = BorderStroke(1.dp, OutlinePlum)
                    ) {
                        Text("Previous", color = IvoryWhite)
                    }
                }
                if (isWizard && wizardStep < 3) {
                    WarriorGradientButton(
                        text = "Continue",
                        onClick = { wizardStep += 1 },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    WarriorGradientButton(
                        text = "Save Warrior Profile",
                        onClick = { buildAndSubmit() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_profile_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = GarnetContainer,
        border = BorderStroke(1.dp, OutlinePlum)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            content()
        }
    }
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        leadingIcon = if (selected) {
            { Icon(Icons.Filled.Check, null, modifier = Modifier.size(15.dp)) }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = DeepMagenta,
            selectedLabelColor = IvoryWhite,
            selectedLeadingIconColor = ChampagneGold,
            containerColor = GarnetContainerHigh,
            labelColor = IvoryMuted
        )
    )
}
