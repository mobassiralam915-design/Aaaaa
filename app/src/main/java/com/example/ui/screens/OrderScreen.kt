package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.GameIdProduct
import com.example.data.model.SupportConfig
import com.example.data.model.UserProfile
import com.example.ui.components.ContactAdminActions
import com.example.ui.components.EmptyMarketplaceBox
import com.example.ui.components.MarketplaceImage
import com.example.ui.components.formatInr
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
import com.example.util.ImageUtils
import kotlinx.coroutines.launch

@Composable
fun OrderScreen(
    product: GameIdProduct?,
    userProfile: UserProfile?,
    supportConfig: SupportConfig,
    actionFeedback: ActionFeedback,
    onSubmitOrder: (customerName: String, customerPhone: String, screenshotBase64: String, notes: String) -> Unit,
    onClearFeedback: () -> Unit,
    onBack: () -> Unit,
    onGoToMyOrders: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var customerName by remember(userProfile?.displayName) {
        mutableStateOf(userProfile?.displayName.orEmpty())
    }
    var customerPhone by remember(userProfile?.phone) {
        mutableStateOf(userProfile?.phone.orEmpty())
    }
    var notes by remember { mutableStateOf("") }
    var screenshotBase64 by remember { mutableStateOf("") }
    var isCompressing by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var confirmedOrderId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(actionFeedback) {
        if (actionFeedback is ActionFeedback.Success && actionFeedback.referenceId != null) {
            confirmedOrderId = actionFeedback.referenceId
            onClearFeedback()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                isCompressing = true
                localError = null
                scope.launch {
                    val result = ImageUtils.compressUriToBase64(context, uri)
                    isCompressing = false
                    result.onSuccess { b64 -> screenshotBase64 = b64 }
                        .onFailure { err -> localError = err.message ?: "Failed to process screenshot" }
                }
            }
        }
    )

    if (product == null) {
        Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyMarketplaceBox(
                icon = { Icon(Icons.Default.Shield, null, tint = ElectricBlue) },
                title = "Game ID Unavailable",
                subtitle = "Selected Game ID could not be loaded.",
                actionLabel = "Back",
                onActionClick = onBack
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureIce)
                }
                Text("PLACE ORDER REQUEST", style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
            }

            // Selected Game ID Summary
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                border = BorderStroke(1.dp, ElectricBlue.copy(0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MarketplaceImage(
                        imageBase64 = product.imageBase64,
                        imageUrl = product.imageUrl,
                        contentDescription = product.name,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(product.name, style = MaterialTheme.typography.titleMedium, color = PureIce)
                        Text(formatInr(product.priceInr), style = MaterialTheme.typography.titleLarge, color = NeonGreen)
                        if (product.tierInfo.isNotBlank()) {
                            Text(product.tierInfo, style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        }
                    }
                }
            }

            if (confirmedOrderId != null) {
                // Order Confirmation View
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlate),
                    border = BorderStroke(1.5.dp, NeonGreen),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "ORDER SUBMITTED TO ADMIN",
                            style = MaterialTheme.typography.titleLarge,
                            color = NeonGreen
                        )
                        Text(
                            text = "Order Ref: #${confirmedOrderId!!.take(8).uppercase()}\nYour order & screenshot for ${product.name} (${formatInr(product.priceInr)}) have been saved. Notify Admin directly for fast verification:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureIce
                        )

                        val summaryMessage = "New Order #${confirmedOrderId!!.take(8).uppercase()} | Game ID: ${product.name} | Price: ${formatInr(product.priceInr)} | Name: $customerName | Phone: $customerPhone"
                        ContactAdminActions(
                            supportPhone = supportConfig.supportPhone,
                            telegramId = supportConfig.telegramId,
                            prefilledMessage = summaryMessage
                        )

                        Button(
                            onClick = onGoToMyOrders,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("confirmation_view_orders_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricBlue,
                                contentColor = ObsidianBlack
                            )
                        ) {
                            Text("Track in My Orders", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Order Form
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlate),
                    border = BorderStroke(1.dp, CardOutline),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Customer Details", style = MaterialTheme.typography.titleSmall, color = ElectricBlue)

                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("Your Full Name *") },
                            modifier = Modifier.fillMaxWidth().testTag("order_name_input"),
                            singleLine = true,
                            colors = orderFieldColors()
                        )

                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { input ->
                                customerPhone = input.filter { it.isDigit() || it == '+' }.take(15)
                            },
                            label = { Text("Contact / WhatsApp Number *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("order_phone_input"),
                            singleLine = true,
                            colors = orderFieldColors()
                        )

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it.take(400) },
                            label = { Text("Note for Admin (Optional)") },
                            modifier = Modifier.fillMaxWidth().testTag("order_notes_input"),
                            minLines = 2,
                            maxLines = 4,
                            colors = orderFieldColors()
                        )

                        Text(
                            text = "Upload Screenshot of Selected Game ID *",
                            style = MaterialTheme.typography.titleSmall,
                            color = ElectricBlue
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.5.dp, if (screenshotBase64.isNotBlank()) NeonGreen else ElectricBlue.copy(0.6f), RoundedCornerShape(14.dp))
                                .clickable(enabled = !isCompressing) {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("order_upload_screenshot_box"),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                isCompressing -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(color = NeonGreen)
                                        Spacer(Modifier.height(8.dp))
                                        Text("Preparing screenshot...", style = MaterialTheme.typography.bodySmall, color = PureIce)
                                    }
                                }
                                screenshotBase64.isNotBlank() -> {
                                    MarketplaceImage(
                                        imageBase64 = screenshotBase64,
                                        contentDescription = "Uploaded order screenshot",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                                        color = ObsidianBlack.copy(0.85f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            "Tap to change",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonGreen,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                else -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.AddPhotoAlternate,
                                            contentDescription = "Pick Screenshot",
                                            tint = ElectricBlue,
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Text(
                                            "Tap to Select Screenshot from Gallery",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureIce
                                        )
                                        Text(
                                            "Zero-permission Android Photo Picker",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        val displayError = localError ?: (actionFeedback as? ActionFeedback.Error)?.message
                        AnimatedVisibility(visible = displayError != null) {
                            Surface(
                                color = CrimsonDim,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CrimsonRed.copy(0.6f))
                            ) {
                                Text(
                                    text = displayError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrimsonRed,
                                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                                )
                            }
                        }

                        val isSubmitting = actionFeedback is ActionFeedback.InProgress
                        Button(
                            onClick = {
                                val cleanName = customerName.trim()
                                val cleanPhone = customerPhone.trim()
                                when {
                                    cleanName.length < 2 -> localError = "Please enter your valid full name."
                                    cleanPhone.length < 7 -> localError = "Please enter a valid contact phone number."
                                    screenshotBase64.isBlank() -> localError = "Please upload a screenshot of the selected Game ID."
                                    !product.isAvailable -> localError = "This Game ID has already been sold."
                                    else -> {
                                        localError = null
                                        onSubmitOrder(cleanName, cleanPhone, screenshotBase64, notes.trim())
                                    }
                                }
                            },
                            enabled = !isSubmitting && !isCompressing && product.isAvailable,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("send_order_to_admin_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonGreen,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(color = ObsidianBlack, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("Sending to Admin...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Send Order to Admin", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun orderFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = ElevatedSlate,
    unfocusedContainerColor = ElevatedSlate,
    focusedBorderColor = NeonGreen,
    unfocusedBorderColor = CardOutline,
    focusedTextColor = PureIce,
    unfocusedTextColor = PureIce,
    focusedLabelColor = NeonGreen,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
)
