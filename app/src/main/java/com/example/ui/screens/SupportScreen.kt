package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.SupportConfig
import com.example.data.model.SupportMessage
import com.example.data.model.UserProfile
import com.example.ui.components.ContactAdminActions
import com.example.ui.components.CopyableInfoChip
import com.example.ui.components.StatusPill
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CrimsonDim
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CyberGold
import com.example.ui.theme.DarkSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenDim
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureIce
import com.example.ui.viewmodel.ActionFeedback
import com.example.ui.viewmodel.UiState

@Composable
fun SupportScreen(
    supportConfig: SupportConfig,
    userProfile: UserProfile?,
    myMessagesState: UiState<List<SupportMessage>>,
    actionFeedback: ActionFeedback,
    onSendMessage: (name: String, phone: String, subject: String, message: String) -> Unit,
    onClearFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember(userProfile?.displayName) { mutableStateOf(userProfile?.displayName.orEmpty()) }
    var phone by remember(userProfile?.phone) { mutableStateOf(userProfile?.phone.orEmpty()) }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    var successBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(actionFeedback) {
        if (actionFeedback is ActionFeedback.Success) {
            successBanner = actionFeedback.message
            subject = ""
            message = ""
            onClearFeedback()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("support_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Direct Admin Support Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                border = BorderStroke(1.dp, ElectricBlue.copy(0.6f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.SupportAgent, null, tint = NeonGreen, modifier = Modifier.size(28.dp))
                        Column {
                            Text("ADMIN SUPPORT DESK", style = MaterialTheme.typography.titleMedium, color = PureIce)
                            Text(supportConfig.supportHours, style = MaterialTheme.typography.bodySmall, color = ElectricBlue)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CopyableInfoChip(
                            label = "Support Number",
                            value = supportConfig.supportPhone,
                            modifier = Modifier.weight(1f)
                        )
                        CopyableInfoChip(
                            label = "Telegram ID",
                            value = supportConfig.telegramId,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    ContactAdminActions(
                        supportPhone = supportConfig.supportPhone,
                        telegramId = supportConfig.telegramId,
                        prefilledMessage = "Hello Admin (${supportConfig.telegramId}), I need assistance with ALL GAME ID STOR."
                    )
                }
            }
        }

        // Customer Support Message Form
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                border = BorderStroke(1.dp, CardOutline),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("SEND SUPPORT MESSAGE", style = MaterialTheme.typography.titleSmall, color = ElectricBlue)

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("support_name_input"),
                        colors = supportFieldColors()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { input -> phone = input.filter { it.isDigit() || it == '+' }.take(15) },
                        label = { Text("Contact Number *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("support_phone_input"),
                        colors = supportFieldColors()
                    )
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it.take(100) },
                        label = { Text("Subject (e.g. BGMI ID Inquiry) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("support_subject_input"),
                        colors = supportFieldColors()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it.take(900) },
                        label = { Text("Message *") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth().testTag("support_message_input"),
                        colors = supportFieldColors()
                    )

                    AnimatedVisibility(visible = successBanner != null) {
                        Surface(
                            color = NeonGreenDim,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NeonGreen)
                        ) {
                            Text(
                                text = successBanner.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonGreen,
                                modifier = Modifier.fillMaxWidth().padding(12.dp)
                            )
                        }
                    }

                    val err = localError ?: (actionFeedback as? ActionFeedback.Error)?.message
                    AnimatedVisibility(visible = err != null) {
                        Surface(
                            color = CrimsonDim,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CrimsonRed)
                        ) {
                            Text(
                                text = err.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonRed,
                                modifier = Modifier.fillMaxWidth().padding(12.dp)
                            )
                        }
                    }

                    val sending = actionFeedback is ActionFeedback.InProgress
                    Button(
                        onClick = {
                            successBanner = null
                            when {
                                name.trim().length < 2 -> localError = "Please enter your name."
                                phone.trim().length < 7 -> localError = "Please enter a valid contact number."
                                subject.trim().length < 2 -> localError = "Please enter a subject."
                                message.trim().length < 5 -> localError = "Please enter your message (at least 5 characters)."
                                else -> {
                                    localError = null
                                    onSendMessage(name.trim(), phone.trim(), subject.trim(), message.trim())
                                }
                            }
                        },
                        enabled = !sending,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("support_submit_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = ObsidianBlack
                        )
                    ) {
                        if (sending) {
                            CircularProgressIndicator(color = ObsidianBlack, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Sending...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Send Support Message", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // My Support Tickets History
        val messages = (myMessagesState as? UiState.Success)?.data.orEmpty()
        if (messages.isNotEmpty()) {
            item {
                Text("YOUR SUPPORT TICKETS", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
            }
            items(messages, key = { it.id }) { ticket ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlate),
                    border = BorderStroke(1.dp, CardOutline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ticket.subject, style = MaterialTheme.typography.titleSmall, color = PureIce)
                            StatusPill(
                                text = ticket.status.uppercase(),
                                containerColor = if (ticket.status == SupportMessage.STATUS_RESOLVED) NeonGreenDim else CyberGold.copy(0.2f),
                                contentColor = if (ticket.status == SupportMessage.STATUS_RESOLVED) NeonGreen else CyberGold
                            )
                        }
                        Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (ticket.adminReply.isNotBlank()) {
                            Surface(color = ElevatedSlate, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "Admin Reply: ${ticket.adminReply}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeonGreen,
                                    modifier = Modifier.fillMaxWidth().padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun supportFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = ElevatedSlate,
    unfocusedContainerColor = ElevatedSlate,
    focusedBorderColor = ElectricBlue,
    unfocusedBorderColor = CardOutline,
    focusedTextColor = PureIce,
    unfocusedTextColor = PureIce
)
