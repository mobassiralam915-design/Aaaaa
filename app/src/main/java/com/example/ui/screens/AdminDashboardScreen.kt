package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.Advertisement
import com.example.data.model.GameIdProduct
import com.example.data.model.OrderRequest
import com.example.data.model.PromoBanner
import com.example.data.model.SupportConfig
import com.example.data.model.SupportMessage
import com.example.ui.components.AllGameIdStorLogo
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
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureIce
import com.example.ui.viewmodel.ActionFeedback
import com.example.ui.viewmodel.UiState
import com.example.util.ImageUtils
import kotlinx.coroutines.launch

@Composable
fun AdminDashboardScreen(
    gameIdsState: UiState<List<GameIdProduct>>,
    ordersState: UiState<List<OrderRequest>>,
    bannersState: UiState<List<PromoBanner>>,
    adsState: UiState<List<Advertisement>>,
    supportConfig: SupportConfig,
    supportMessagesState: UiState<List<SupportMessage>>,
    actionFeedback: ActionFeedback,
    onClearFeedback: () -> Unit,
    onSaveGameId: (id: String?, name: String, price: Long, desc: String, tier: String, status: String, featured: Boolean, b64: String, url: String) -> Unit,
    onToggleProductStatus: (GameIdProduct) -> Unit,
    onDeleteGameId: (String) -> Unit,
    onUpdateOrderStatus: (OrderRequest, String, String, Boolean) -> Unit,
    onSaveBanner: (id: String?, title: String, subtitle: String, cta: String, b64: String, active: Boolean, sortOrder: Long) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveAd: (id: String?, title: String, desc: String, badge: String, url: String, b64: String, active: Boolean) -> Unit,
    onDeleteAd: (String) -> Unit,
    onSaveSupportConfig: (phone: String, telegram: String, whatsapp: String, hours: String, announcement: String) -> Unit,
    onResolveSupportMessage: (String, String) -> Unit,
    onExitAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Game IDs", "Orders", "Ads & Banners", "Support")
    var bannerNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(actionFeedback) {
        when (actionFeedback) {
            is ActionFeedback.Success -> {
                bannerNotice = actionFeedback.message
                onClearFeedback()
            }
            is ActionFeedback.Error -> {
                bannerNotice = "Error: ${actionFeedback.message}"
            }
            else -> Unit
        }
    }

    Column(modifier = modifier.fillMaxSize().background(ObsidianBlack)) {
        // Admin Header
        Surface(
            color = DarkSlate,
            border = BorderStroke(1.dp, CardOutline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    AllGameIdStorLogo(compact = true)
                    Text("PRIVATE ADMIN DASHBOARD", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                }
                OutlinedButton(
                    onClick = onExitAdmin,
                    modifier = Modifier.height(44.dp).testTag("exit_admin_button"),
                    border = BorderStroke(1.dp, CrimsonRed.copy(0.7f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = CrimsonRed, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Exit", color = CrimsonRed)
                }
            }
        }

        AnimatedVisibility(visible = bannerNotice != null) {
            val isErr = bannerNotice?.startsWith("Error:") == true
            Surface(
                color = if (isErr) CrimsonDim else NeonGreenDim,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bannerNotice.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isErr) CrimsonRed else NeonGreen,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { bannerNotice = null; onClearFeedback() }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, null, tint = PureIce, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = DarkSlate,
            contentColor = NeonGreen,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == idx) NeonGreen else PureIce
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> AdminProductsTab(
                products = (gameIdsState as? UiState.Success)?.data.orEmpty(),
                onSaveGameId = onSaveGameId,
                onToggleStatus = onToggleProductStatus,
                onDelete = onDeleteGameId
            )
            1 -> AdminOrdersTab(
                orders = (ordersState as? UiState.Success)?.data.orEmpty(),
                onUpdateStatus = onUpdateOrderStatus
            )
            2 -> AdminAdsAndBannersTab(
                banners = (bannersState as? UiState.Success)?.data.orEmpty(),
                ads = (adsState as? UiState.Success)?.data.orEmpty(),
                onSaveBanner = onSaveBanner,
                onDeleteBanner = onDeleteBanner,
                onSaveAd = onSaveAd,
                onDeleteAd = onDeleteAd
            )
            3 -> AdminSupportTab(
                supportConfig = supportConfig,
                messages = (supportMessagesState as? UiState.Success)?.data.orEmpty(),
                onSaveConfig = onSaveSupportConfig,
                onResolveMessage = onResolveSupportMessage
            )
        }
    }
}

@Composable
private fun AdminProductsTab(
    products: List<GameIdProduct>,
    onSaveGameId: (id: String?, name: String, price: Long, desc: String, tier: String, status: String, featured: Boolean, b64: String, url: String) -> Unit,
    onToggleStatus: (GameIdProduct) -> Unit,
    onDelete: (String) -> Unit
) {
    var editingProduct by remember { mutableStateOf<GameIdProduct?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        GameIdEditorDialog(
            initial = editingProduct,
            onDismiss = { showDialog = false },
            onSave = { name, price, desc, tier, status, featured, b64, url ->
                onSaveGameId(editingProduct?.id, name, price, desc, tier, status, featured, b64, url)
                showDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("admin_products_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("GAME ID INVENTORY (${products.size})", style = MaterialTheme.typography.titleSmall, color = ElectricBlue)
                Button(
                    onClick = {
                        editingProduct = null
                        showDialog = true
                    },
                    modifier = Modifier.height(44.dp).testTag("admin_add_product_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ObsidianBlack)
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Game ID", fontWeight = FontWeight.Bold)
                }
            }
        }

        items(products, key = { it.id }) { product ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                border = BorderStroke(1.dp, CardOutline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        MarketplaceImage(
                            imageBase64 = product.imageBase64,
                            imageUrl = product.imageUrl,
                            contentDescription = product.name,
                            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(product.name, style = MaterialTheme.typography.titleSmall, color = PureIce)
                            Text(formatInr(product.priceInr), style = MaterialTheme.typography.titleMedium, color = NeonGreen)
                            StatusPill(
                                text = product.status.uppercase(),
                                containerColor = if (product.isAvailable) NeonGreenDim else CrimsonDim,
                                contentColor = if (product.isAvailable) NeonGreen else CrimsonRed
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onToggleStatus(product) },
                            modifier = Modifier.weight(1f).height(42.dp),
                            border = BorderStroke(1.dp, ElectricBlue.copy(0.6f))
                        ) {
                            Icon(Icons.Default.SwapHoriz, null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (product.isAvailable) "Mark Sold" else "Mark Avail", color = ElectricBlue)
                        }
                        OutlinedButton(
                            onClick = {
                                editingProduct = product
                                showDialog = true
                            },
                            modifier = Modifier.height(42.dp),
                            border = BorderStroke(1.dp, NeonGreen.copy(0.6f))
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = NeonGreen, modifier = Modifier.size(16.dp))
                        }
                        OutlinedButton(
                            onClick = { onDelete(product.id) },
                            modifier = Modifier.height(42.dp),
                            border = BorderStroke(1.dp, CrimsonRed.copy(0.6f))
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonRed, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOrdersTab(
    orders: List<OrderRequest>,
    onUpdateStatus: (OrderRequest, String, String, Boolean) -> Unit
) {
    var previewScreenshot by remember { mutableStateOf<OrderRequest?>(null) }
    var actionTarget by remember { mutableStateOf<Pair<OrderRequest, String>?>(null) }

    if (previewScreenshot != null) {
        FullscreenImageViewerDialog(
            imageBase64 = previewScreenshot!!.screenshotBase64,
            title = "${previewScreenshot!!.customerName} • ${previewScreenshot!!.productName}",
            onDismiss = { previewScreenshot = null }
        )
    }

    if (actionTarget != null) {
        val (order, status) = actionTarget!!
        var note by remember { mutableStateOf(order.adminNote) }
        var markSold by remember { mutableStateOf(status == OrderRequest.STATUS_ACCEPTED) }
        AlertDialog(
            onDismissRequest = { actionTarget = null },
            containerColor = DarkSlate,
            title = { Text("${status.replaceFirstChar { it.uppercase() }} Order", color = PureIce) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${order.productName} • ${formatInr(order.productPriceInr)}", color = NeonGreen)
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(280) },
                        label = { Text("Note for Customer (Optional)") },
                        colors = adminFieldColors()
                    )
                    if (status == OrderRequest.STATUS_ACCEPTED) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = markSold, onCheckedChange = { markSold = it })
                            Text("Mark Game ID as SOLD", color = PureIce)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateStatus(order, status, note, markSold)
                        actionTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (status == OrderRequest.STATUS_ACCEPTED) NeonGreen else CrimsonRed,
                        contentColor = ObsidianBlack
                    )
                ) { Text("Confirm", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { actionTarget = null }) { Text("Cancel", color = PureIce) } }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("admin_orders_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("CUSTOMER ORDERS (${orders.size})", style = MaterialTheme.typography.titleSmall, color = ElectricBlue)
        }
        items(orders, key = { it.id }) { order ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                border = BorderStroke(1.dp, CardOutline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(order.productName, style = MaterialTheme.typography.titleSmall, color = PureIce)
                        StatusPill(
                            text = order.status.uppercase(),
                            containerColor = when (order.status) {
                                OrderRequest.STATUS_ACCEPTED -> NeonGreenDim
                                OrderRequest.STATUS_REJECTED -> CrimsonDim
                                else -> CyberGold.copy(0.2f)
                            },
                            contentColor = when (order.status) {
                                OrderRequest.STATUS_ACCEPTED -> NeonGreen
                                OrderRequest.STATUS_REJECTED -> CrimsonRed
                                else -> CyberGold
                            }
                        )
                    }
                    Text("Price: ${formatInr(order.productPriceInr)}", style = MaterialTheme.typography.titleMedium, color = NeonGreen)
                    Text("Buyer: ${order.customerName} (${order.customerPhone})", style = MaterialTheme.typography.bodySmall, color = PureIce)
                    if (order.notes.isNotBlank()) {
                        Text("Note: ${order.notes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(
                        onClick = { previewScreenshot = order },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        border = BorderStroke(1.dp, ElectricBlue.copy(0.6f))
                    ) {
                        Icon(Icons.Default.Image, null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Inspect Customer Screenshot", color = ElectricBlue)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { actionTarget = order to OrderRequest.STATUS_ACCEPTED },
                            modifier = Modifier.weight(1f).height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ObsidianBlack)
                        ) {
                            Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Accept", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { actionTarget = order to OrderRequest.STATUS_REJECTED },
                            modifier = Modifier.weight(1f).height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = PureIce)
                        ) {
                            Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reject", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSupportTab(
    supportConfig: SupportConfig,
    messages: List<SupportMessage>,
    onSaveConfig: (phone: String, telegram: String, whatsapp: String, hours: String, announcement: String) -> Unit,
    onResolveMessage: (String, String) -> Unit
) {
    var phone by remember(supportConfig.supportPhone) { mutableStateOf(supportConfig.supportPhone) }
    var telegram by remember(supportConfig.telegramId) { mutableStateOf(supportConfig.telegramId) }
    var whatsapp by remember(supportConfig.whatsappNumber) { mutableStateOf(supportConfig.whatsappNumber) }
    var hours by remember(supportConfig.supportHours) { mutableStateOf(supportConfig.supportHours) }
    var announcement by remember(supportConfig.announcement) { mutableStateOf(supportConfig.announcement) }
    var replyTarget by remember { mutableStateOf<SupportMessage?>(null) }

    if (replyTarget != null) {
        var replyText by remember { mutableStateOf(replyTarget!!.adminReply) }
        AlertDialog(
            onDismissRequest = { replyTarget = null },
            containerColor = DarkSlate,
            title = { Text("Reply & Resolve Ticket", color = PureIce) },
            text = {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it.take(450) },
                    label = { Text("Admin Reply") },
                    minLines = 3,
                    colors = adminFieldColors()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResolveMessage(replyTarget!!.id, replyText)
                        replyTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ObsidianBlack)
                ) { Text("Mark Resolved", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { replyTarget = null }) { Text("Cancel", color = PureIce) } }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("admin_support_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                border = BorderStroke(1.dp, CardOutline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("SUPPORT INFORMATION CONFIG", style = MaterialTheme.typography.titleSmall, color = ElectricBlue)
                    OutlinedTextField(value = phone, onValueChange = { phone = it.take(20) }, label = { Text("Support Phone *") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
                    OutlinedTextField(value = telegram, onValueChange = { telegram = it.take(60) }, label = { Text("Telegram ID *") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
                    OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it.take(20) }, label = { Text("WhatsApp Number") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
                    OutlinedTextField(value = hours, onValueChange = { hours = it.take(90) }, label = { Text("Support Hours") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
                    OutlinedTextField(value = announcement, onValueChange = { announcement = it.take(180) }, label = { Text("Store Announcement Banner") }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())

                    Button(
                        onClick = { onSaveConfig(phone, telegram, whatsapp, hours, announcement) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ObsidianBlack)
                    ) {
                        Icon(Icons.Default.Save, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save Support Info", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("CUSTOMER SUPPORT INQUIRIES (${messages.size})", style = MaterialTheme.typography.titleSmall, color = ElectricBlue)
        }
        items(messages, key = { it.id }) { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlate),
                border = BorderStroke(1.dp, CardOutline),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(msg.subject, style = MaterialTheme.typography.titleSmall, color = PureIce)
                        StatusPill(
                            text = msg.status.uppercase(),
                            containerColor = if (msg.status == SupportMessage.STATUS_RESOLVED) NeonGreenDim else CyberGold.copy(0.2f),
                            contentColor = if (msg.status == SupportMessage.STATUS_RESOLVED) NeonGreen else CyberGold
                        )
                    }
                    Text("${msg.customerName} • ${msg.customerPhone}", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                    Text(msg.message, style = MaterialTheme.typography.bodySmall, color = PureIce)
                    if (msg.status != SupportMessage.STATUS_RESOLVED) {
                        Button(
                            onClick = { replyTarget = msg },
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = ObsidianBlack)
                        ) { Text("Reply & Resolve", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameIdEditorDialog(
    initial: GameIdProduct?,
    onDismiss: () -> Unit,
    onSave: (name: String, price: Long, desc: String, tier: String, status: String, featured: Boolean, b64: String, url: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var priceText by remember { mutableStateOf(initial?.priceInr?.toString().orEmpty()) }
    var desc by remember { mutableStateOf(initial?.description.orEmpty()) }
    var tier by remember { mutableStateOf(initial?.tierInfo.orEmpty()) }
    var available by remember { mutableStateOf(initial?.isAvailable ?: true) }
    var featured by remember { mutableStateOf(initial?.featured ?: false) }
    var imageBase64 by remember { mutableStateOf(initial?.imageBase64.orEmpty()) }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl.orEmpty()) }
    var compressing by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            compressing = true
            scope.launch {
                ImageUtils.compressUriToBase64(context, uri).onSuccess { imageBase64 = it }
                compressing = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSlate,
        title = { Text(if (initial == null) "Add New Game ID" else "Edit Game ID", color = PureIce) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, NeonGreen, RoundedCornerShape(12.dp))
                        .clickable {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                        .testTag("admin_upload_product_photo_box"),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        compressing -> CircularProgressIndicator(color = NeonGreen)
                        imageBase64.isNotBlank() -> MarketplaceImage(imageBase64 = imageBase64, contentDescription = "ID Photo", modifier = Modifier.fillMaxSize())
                        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, null, tint = NeonGreen, modifier = Modifier.size(30.dp))
                            Text("Upload Game ID Photo", style = MaterialTheme.typography.labelSmall, color = PureIce)
                        }
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it.take(100) }, label = { Text("Game ID Title *") }, singleLine = true, colors = adminFieldColors())
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() }.take(8) },
                    label = { Text("Price in ₹ INR *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = adminFieldColors()
                )
                OutlinedTextField(value = tier, onValueChange = { tier = it.take(100) }, label = { Text("Tier / Level / Skins Summary") }, singleLine = true, colors = adminFieldColors())
                OutlinedTextField(value = desc, onValueChange = { desc = it.take(1400) }, label = { Text("Full Description *") }, minLines = 3, colors = adminFieldColors())
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it.take(450) }, label = { Text("External Image URL (Optional)") }, singleLine = true, colors = adminFieldColors())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Available for Sale", color = PureIce)
                    Switch(checked = available, onCheckedChange = { available = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Featured on Home", color = PureIce)
                    Switch(checked = featured, onCheckedChange = { featured = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 0L
                    if (name.trim().length >= 2 && price > 0 && desc.trim().isNotEmpty()) {
                        val status = if (available) GameIdProduct.STATUS_AVAILABLE else GameIdProduct.STATUS_SOLD
                        onSave(name.trim(), price, desc.trim(), tier.trim(), status, featured, imageBase64, imageUrl.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ObsidianBlack)
            ) { Text("Save ID", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = PureIce) } }
    )
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = ElevatedSlate,
    unfocusedContainerColor = ElevatedSlate,
    focusedBorderColor = NeonGreen,
    unfocusedBorderColor = CardOutline,
    focusedTextColor = PureIce,
    unfocusedTextColor = PureIce
)
