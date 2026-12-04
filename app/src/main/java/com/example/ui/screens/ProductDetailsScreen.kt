package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.GameIdProduct
import com.example.ui.components.EmptyMarketplaceBox
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.components.MarketplaceImage
import com.example.ui.components.StatusPill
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

@Composable
fun ProductDetailsScreen(
    product: GameIdProduct?,
    onBack: () -> Unit,
    onOrderNow: (String) -> Unit,
    onAskSupport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFullscreenImage by remember { mutableStateOf(false) }

    if (product == null) {
        Box(
            modifier = modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptyMarketplaceBox(
                icon = { Icon(Icons.Default.Shield, null, tint = ElectricBlue) },
                title = "Game ID Not Found",
                subtitle = "This listing may have been removed or updated by the Admin.",
                actionLabel = "Back to Catalog",
                onActionClick = onBack
            )
        }
        return
    }

    if (showFullscreenImage && product.imageBase64.isNotBlank()) {
        FullscreenImageViewerDialog(
            imageBase64 = product.imageBase64,
            title = product.name,
            onDismiss = { showFullscreenImage = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureIce)
                }
                Text(
                    text = "GAME ID DETAILS",
                    style = MaterialTheme.typography.titleMedium,
                    color = ElectricBlue
                )
            }

            // Product Image with Zoom button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(enabled = product.imageBase64.isNotBlank()) { showFullscreenImage = true }
            ) {
                MarketplaceImage(
                    imageBase64 = product.imageBase64,
                    imageUrl = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize()
                )
                StatusPill(
                    text = if (product.isAvailable) "AVAILABLE" else "SOLD",
                    containerColor = if (product.isAvailable) NeonGreenDim else CrimsonDim,
                    contentColor = if (product.isAvailable) NeonGreen else CrimsonRed,
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                )
                if (product.imageBase64.isNotBlank()) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp),
                        color = ObsidianBlack.copy(0.8f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.ZoomIn, null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                            Text("Tap to zoom", style = MaterialTheme.typography.labelSmall, color = PureIce)
                        }
                    }
                }
            }

            // Main Info Card
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                border = BorderStroke(1.dp, CardOutline),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureIce
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatInr(product.priceInr),
                            style = MaterialTheme.typography.displaySmall,
                            color = NeonGreen
                        )
                        if (product.tierInfo.isNotBlank()) {
                            Surface(
                                color = ElevatedSlate,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ElectricBlue.copy(0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Verified, null, tint = ElectricBlue, modifier = Modifier.size(14.dp))
                                    Text(product.tierInfo, style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                                }
                            }
                        }
                    }

                    Text(
                        text = "Account Overview & Inventory",
                        style = MaterialTheme.typography.titleSmall,
                        color = ElectricBlue
                    )
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = PureIce.copy(alpha = 0.9f)
                    )
                }
            }

            // Actions
            Button(
                onClick = { onOrderNow(product.id) },
                enabled = product.isAvailable,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("details_order_now_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen,
                    contentColor = ObsidianBlack,
                    disabledContainerColor = ElevatedSlate
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.ShoppingCartCheckout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (product.isAvailable) "Order Now • ${formatInr(product.priceInr)}" else "Sold Out",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onAskSupport,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("details_ask_support_button"),
                border = BorderStroke(1.dp, ElectricBlue),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricBlue),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.SupportAgent, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ask Admin / Support Before Ordering")
            }
        }
    }
}
