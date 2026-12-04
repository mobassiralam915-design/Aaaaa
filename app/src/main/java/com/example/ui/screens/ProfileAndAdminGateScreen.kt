package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutUser
import com.example.data.model.UserProfile
import com.example.ui.components.AllGameIdStorLogo
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CrimsonDim
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DarkSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenDim
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureIce
import com.example.ui.viewmodel.ActionFeedback

@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    userEmail: String,
    isAdmin: Boolean,
    actionFeedback: ActionFeedback,
    onSaveProfile: (displayName: String, phone: String, bgmiIgn: String) -> Unit,
    onOpenAdminLogin: () -> Unit,
    onClearFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var displayName by remember(userProfile?.displayName) { mutableStateOf(userProfile?.displayName.orEmpty()) }
    var phone by remember(userProfile?.phone) { mutableStateOf(userProfile?.phone.orEmpty()) }
    var bgmiIgn by remember(userProfile?.bgmiIgn) { mutableStateOf(userProfile?.bgmiIgn.orEmpty()) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(actionFeedback) {
        if (actionFeedback is ActionFeedback.Success) {
            statusMessage = actionFeedback.message
            onClearFeedback()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                border = BorderStroke(1.dp, ElectricBlue.copy(0.5f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = NeonGreenDim,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userProfile?.displayName?.ifBlank { "Player" } ?: "Player",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureIce
                        )
                        Text(
                            text = userEmail.ifBlank { userProfile?.email.orEmpty() },
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricBlue
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                border = BorderStroke(1.dp, CardOutline),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("CUSTOMER PROFILE DETAILS", style = MaterialTheme.typography.titleSmall, color = ElectricBlue)

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(80) },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                        colors = profileFieldColors()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { input -> phone = input.filter { it.isDigit() || it == '+' }.take(15) },
                        label = { Text("Phone / WhatsApp Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_phone_input"),
                        colors = profileFieldColors()
                    )
                    OutlinedTextField(
                        value = bgmiIgn,
                        onValueChange = { bgmiIgn = it.take(40) },
                        label = { Text("BGMI In-Game Name (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_ign_input"),
                        colors = profileFieldColors()
                    )

                    AnimatedVisibility(visible = statusMessage != null) {
                        Surface(
                            color = NeonGreenDim,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NeonGreen)
                        ) {
                            Text(
                                text = statusMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonGreen,
                                modifier = Modifier.fillMaxWidth().padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            statusMessage = null
                            if (displayName.trim().isNotEmpty()) {
                                onSaveProfile(displayName.trim(), phone.trim(), bgmiIgn.trim())
                            }
                        },
                        enabled = actionFeedback !is ActionFeedback.InProgress,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_save_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ObsidianBlack)
                    ) {
                        Icon(Icons.Default.Save, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Private Admin Portal Entry
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                border = BorderStroke(1.dp, if (isAdmin) NeonGreen.copy(0.6f) else CardOutline),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, null, tint = ElectricBlue)
                        Text("PRIVATE ADMIN PORTAL", style = MaterialTheme.typography.titleSmall, color = PureIce)
                    }
                    Text(
                        text = if (isAdmin) {
                            "Authorized store admin verified. Open Admin Login to unlock the private dashboard."
                        } else {
                            "Protected area for authorized store administrators only."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onOpenAdminLogin,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_admin_login_button"),
                        border = BorderStroke(1.dp, ElectricBlue)
                    ) {
                        Icon(Icons.Default.Lock, null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open Admin Login", color = ElectricBlue)
                    }
                }
            }

            // Logout Button
            OutlinedButton(
                onClick = {
                    signOutUser(credentialManager, scope)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("logout_button"),
                border = BorderStroke(1.dp, CrimsonRed.copy(0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonRed)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Logout", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AdminLoginScreen(
    currentEmail: String,
    isAdmin: Boolean,
    onRefreshAdmin: () -> Unit,
    onUnlockAdminDashboard: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSwitching by remember { mutableStateOf(false) }
    var switchError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSlate),
            border = BorderStroke(1.dp, if (isAdmin) NeonGreen else CrimsonRed.copy(0.6f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AllGameIdStorLogo(compact = true)
                Text("PRIVATE ADMIN LOGIN", style = MaterialTheme.typography.headlineSmall, color = ElectricBlue)
                Text(
                    text = "Signed in as: ${currentEmail.ifBlank { "Unknown" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureIce
                )

                if (isAdmin) {
                    Surface(
                        color = NeonGreenDim,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonGreen)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Shield, null, tint = NeonGreen)
                            Text(
                                "Admin credentials verified by Firestore security policy.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonGreen
                            )
                        }
                    }

                    Button(
                        onClick = onUnlockAdminDashboard,
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("unlock_admin_dashboard_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ObsidianBlack)
                    ) {
                        Text("Enter Admin Dashboard", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Surface(
                        color = CrimsonDim,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CrimsonRed)
                    ) {
                        Text(
                            text = "Access Denied: This account is not an authorized Store Admin. Switch to the Admin Google account to access product upload, orders, and ad management.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonRed,
                            modifier = Modifier.fillMaxWidth().padding(12.dp)
                        )
                    }

                    if (switchError != null) {
                        Text(switchError!!, style = MaterialTheme.typography.bodySmall, color = CrimsonRed)
                    }

                    Button(
                        onClick = {
                            isSwitching = true
                            switchError = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isSwitching = false
                                    onRefreshAdmin()
                                },
                                onAuthError = { msg ->
                                    isSwitching = false
                                    switchError = msg
                                },
                                scope = scope,
                                onAuthCancelled = { isSwitching = false }
                            )
                        },
                        enabled = !isSwitching,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_switch_account_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = ObsidianBlack)
                    ) {
                        if (isSwitching) {
                            CircularProgressIndicator(color = ObsidianBlack, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Sign in with Admin Google Account", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    border = BorderStroke(1.dp, CardOutline)
                ) {
                    Text("Back to Store", color = PureIce)
                }
            }
        }
    }
}

@Composable
private fun profileFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = ElevatedSlate,
    unfocusedContainerColor = ElevatedSlate,
    focusedBorderColor = NeonGreen,
    unfocusedBorderColor = CardOutline,
    focusedTextColor = PureIce,
    unfocusedTextColor = PureIce
)
