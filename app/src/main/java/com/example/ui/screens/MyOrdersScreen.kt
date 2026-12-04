package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderRequest
import com.example.ui.components.EmptyMarketplaceBox
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.components.MarketplaceImage
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CrimsonDim
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CyberGold
import com.example.ui.theme.DarkSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenDim
import com.example.ui.theme.PureIce
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MyOrdersScreen(
    ordersState: UiState<List<OrderRequest>>,
    onBrowseCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var previewOrder by remember { mutableStateOf<OrderRequest?>(null) }

    if (previewOrder != null && previewOrder!!.screenshotBase64.isNotBlank()) {
        FullscreenImageViewerDialog(
            imageBase64 = previewOrder!!.screenshotBase64,
            title = "Screenshot • ${previewOrder!!.productName}",
            onDismiss = { previewOrder = null }
        )
    }

    when (ordersState) {
        is UiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NeonGreen)
            }
        }
        is UiState.Error -> {
            Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                EmptyMarketplaceBox(
                    icon = { Icon(Icons.Default.ReceiptLong, null, tint = ElectricBlue) },
                    title = "Could Not Load Orders",
                    subtitle = ordersState.message
                )
            }
        }
        is UiState.Success -> {
            val orders = ordersState.data
            if (orders.isEmpty()) {
                Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    EmptyMarketplaceBox(
                        icon = { Icon(Icons.Default.ReceiptLong, null, tint = NeonGreen) },
                        title = "No Orders Yet",
                        subtitle = "Select any available BGMI Game ID and submit your order request with a screenshot to track it here.",
                        actionLabel = "Browse Game IDs",
                        onActionClick = onBrowseCatalog
                    )
                }
            } else {
                LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .testTag("my_orders_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "MY ORDER TRACKING (${orders.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricBlue
                        )
                    }
                    items(orders, key = { it.id }) { order ->
                        CustomerOrderCard(
                            order = order,
                            onViewScreenshot = { previewOrder = order }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerOrderCard(
    order: OrderRequest,
    onViewScreenshot: () -> Unit
) {
    val dateStr = remember(order.createdAt) {
        order.createdAt?.toDate()?.let {
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(it)
        } ?: "Just now"
    }

    val (pillBg, pillFg) = when (order.status) {
        OrderRequest.STATUS_ACCEPTED -> NeonGreenDim to NeonGreen
        OrderRequest.STATUS_REJECTED -> CrimsonDim to CrimsonRed
        else -> CyberGold.copy(alpha = 0.18f) to CyberGold
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        border = BorderStroke(1.dp, CardOutline),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order #${order.id.take(8).uppercase()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricBlue
                )
                StatusPill(
                    text = order.status.uppercase(),
                    containerColor = pillBg,
                    contentColor = pillFg
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MarketplaceImage(
                    imageBase64 = order.productImageBase64,
                    contentDescription = order.productName,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(order.productName, style = MaterialTheme.typography.titleSmall, color = PureIce)
                    Text(formatInr(order.productPriceInr), style = MaterialTheme.typography.titleMedium, color = NeonGreen)
                    Text(dateStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (order.adminNote.isNotBlank()) {
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, pillFg.copy(0.45f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                        Text("Admin Update", style = MaterialTheme.typography.labelSmall, color = pillFg)
                        Text(order.adminNote, style = MaterialTheme.typography.bodySmall, color = PureIce)
                    }
                }
            }

            if (order.screenshotBase64.isNotBlank()) {
                OutlinedButton(
                    onClick = onViewScreenshot,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    border = BorderStroke(1.dp, CardOutline)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("View Uploaded Screenshot", color = PureIce)
                }
            }
        }
    }
}
