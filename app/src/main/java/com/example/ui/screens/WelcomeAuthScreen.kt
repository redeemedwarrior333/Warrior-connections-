package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onEmailSignInClicked
import com.example.auth.onEmailSignUpClicked
import com.example.auth.onForgotPasswordClicked
import com.example.auth.onGoogleSignInClicked
import com.example.auth.onGuestSignInClicked
import com.example.ui.components.WarriorBrandCrest
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.GarnetContainer
import com.example.ui.theme.HotGlitterPink
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlinePlum
import com.example.ui.theme.RoseGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeAuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var ageVerified18Plus by remember { mutableStateOf(true) }
    var authError by remember { mutableStateOf<String?>(null) }
    var authInfo by remember { mutableStateOf<String?>(null) }
    var showEmailForm by remember { mutableStateOf(false) }
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Editorial Artwork
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_welcome_hero),
                    contentDescription = "Warrior Connections luxury hero artwork",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.25f),
                                    ObsidianBlack.copy(alpha = 0.55f),
                                    ObsidianBlack
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    WarriorBrandCrest()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Warrior Connections",
                        style = MaterialTheme.typography.displaySmall,
                        color = IvoryWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Real People. Real Connections. Real Love.",
                        style = MaterialTheme.typography.titleSmall,
                        color = ChampagneGold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Mission Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = GarnetContainer,
                    border = BorderStroke(1.dp, OutlinePlum)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Built on Loyalty, Honesty & Respect",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoseGold
                        )
                        Text(
                            text = "Because every heart deserves honesty, every connection deserves respect, and nobody should have to fight alone. Welcoming adults 18+ of all backgrounds, cultures, faiths, identities, and relationship orientations.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryMuted
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Icons.Filled.AutoAwesome to "AI Matchmaker",
                                Icons.Filled.Favorite to "Love Coach",
                                Icons.Filled.Security to "Safety Center",
                                Icons.Filled.VerifiedUser to "Verified Community"
                            ).forEach { (icon, label) ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ObsidianBlack.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, OutlinePlum)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(icon, null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                                        Text(label, style = MaterialTheme.typography.labelSmall, color = IvoryWhite)
                                    }
                                }
                            }
                        }
                    }
                }

                // 18+ Age Attestation & Privacy Notice
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GarnetContainer.copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.dp,
                        if (ageVerified18Plus) ChampagneGold.copy(alpha = 0.45f) else CrimsonAlert
                    ),
                    modifier = Modifier.clickable { ageVerified18Plus = !ageVerified18Plus }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = ageVerified18Plus,
                            onCheckedChange = { ageVerified18Plus = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = HotGlitterPink,
                                checkmarkColor = ObsidianBlack,
                                uncheckedColor = IvoryMuted
                            ),
                            modifier = Modifier.testTag("age_18_checkbox")
                        )
                        Column(modifier = Modifier.padding(start = 6.dp)) {
                            Text(
                                text = "I confirm I am 18 years or older",
                                style = MaterialTheme.typography.titleSmall,
                                color = IvoryWhite
                            )
                            Text(
                                text = "All members must be 18+. Sign in with Google, email, or guest access to get started.",
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryMuted
                            )
                        }
                    }
                }

                if (authError != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CrimsonAlert.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = authError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryWhite,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                if (authInfo != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ChampagneGold.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = authInfo!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Email / password form
                if (showEmailForm) {
                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = IvoryWhite,
                        unfocusedTextColor = IvoryWhite,
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = OutlinePlum,
                        focusedLabelColor = ChampagneGold,
                        unfocusedLabelColor = IvoryMuted,
                        cursorColor = ChampagneGold
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            authError = null
                            authInfo = null
                        },
                        label = { Text("Email") },
                        leadingIcon = { Icon(Icons.Filled.Mail, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_field"),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            authError = null
                            authInfo = null
                        },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_field"),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )

                    Button(
                        onClick = {
                            if (!ageVerified18Plus) {
                                authError = "You must confirm that you are 18 or older to enter Warrior Connections."
                                return@Button
                            }
                            authError = null
                            authInfo = null
                            isLoading = true
                            if (isSignUp) {
                                onEmailSignUpClicked(
                                    email = email,
                                    password = password,
                                    onAuthSuccess = { isLoading = false; onAuthSuccess() },
                                    onAuthError = { msg -> isLoading = false; authError = msg },
                                    scope = scope
                                )
                            } else {
                                onEmailSignInClicked(
                                    email = email,
                                    password = password,
                                    onAuthSuccess = { isLoading = false; onAuthSuccess() },
                                    onAuthError = { msg -> isLoading = false; authError = msg },
                                    scope = scope
                                )
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("email_submit_button"),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HotGlitterPink, contentColor = IvoryWhite)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = IvoryWhite, strokeWidth = 2.5.dp)
                        } else {
                            Icon(Icons.Filled.Mail, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(10.dp))
                            Text(
                                text = if (isSignUp) "Create Account" else "Sign In with Email",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = {
                            isSignUp = !isSignUp
                            authError = null
                            authInfo = null
                        }) {
                            Text(
                                if (isSignUp) "Have an account? Sign in" else "New here? Create an account",
                                color = ChampagneGold
                            )
                        }
                        if (!isSignUp) {
                            TextButton(onClick = {
                                onForgotPasswordClicked(
                                    email = email,
                                    onSent = { authInfo = "Password reset email sent to ${email.trim()}." },
                                    onError = { msg -> authError = msg },
                                    scope = scope
                                )
                            }) {
                                Text("Forgot password?", color = IvoryMuted)
                            }
                        }
                    }
                }

                // Primary Google Sign-In CTA
                Button(
                    onClick = {
                        if (!ageVerified18Plus) {
                            authError = "You must confirm that you are 18 or older to enter Warrior Connections."
                            return@Button
                        }
                        authError = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                authError = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("google_sign_in_button"),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = IvoryWhite
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(DeepMagenta, HotGlitterPink, RoseGold)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = IvoryWhite,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = "Sign in with Google to Enter",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = IvoryWhite
                            )
                        }
                    }
                }

                // Email sign-in toggle
                OutlinedButton(
                    onClick = {
                        showEmailForm = !showEmailForm
                        authError = null
                        authInfo = null
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("email_toggle_button"),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, ChampagneGold)
                ) {
                    Icon(Icons.Filled.Mail, contentDescription = null, modifier = Modifier.size(18.dp), tint = ChampagneGold)
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = if (showEmailForm) "Hide Email Sign-In" else "Sign in with Email",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold
                    )
                }

                // Guest access
                OutlinedButton(
                    onClick = {
                        if (!ageVerified18Plus) {
                            authError = "You must confirm that you are 18 or older to enter Warrior Connections."
                            return@OutlinedButton
                        }
                        authError = null
                        isLoading = true
                        onGuestSignInClicked(
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                authError = msg
                            },
                            scope = scope
                        )
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("guest_sign_in_button"),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.55f))
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp), tint = RoseGold)
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = "Continue as Guest",
                        style = MaterialTheme.typography.titleMedium,
                        color = RoseGold
                    )
                }

                Text(
                    text = "By continuing, you agree to treat every member with respect, honesty, and zero harassment. Exact locations are never shared publicly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                )
            }
        }
    }
}
