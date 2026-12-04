package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Advertisement
import com.example.data.model.GameIdProduct
import com.example.data.model.PromoBanner
import com.example.data.model.SupportConfig
import com.example.ui.components.EmptyMarketplaceBox
import com.example.ui.components.GameIdProductCard
import com.example.ui.components.MarketplaceImage
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CyberGold
import com.example.ui.theme.DarkSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueDim
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenDim
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureIce
import com.example.ui.viewmodel.UiState

@Composable
fun HomeScreen(
    gameIdsState: UiState<List<GameIdProduct>>,
    bannersState: UiState<List<PromoBanner>>,
    adsState: UiState<List<Advertisement>>,
    supportConfig: SupportConfig,
    isAdmin: Boolean,
    onNavigateAllIds: () -> Unit,
    onNavigateOrders: () -> Unit,
    onNavigateSupport: () -> Unit,
    onNavigateAdmin: () -> Unit,
    onProductDetails: (String) -> Unit,
    onOrderNow: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val products = (gameIdsState as? UiState.Success)?.data.orEmpty()
    val featuredProducts = products.filter { it.featured && it.isAvailable }
    val latestProducts = products.take(6)
    val activeBanners = (bannersState as? UiState.Success)?.data?.filter { it.active }.orEmpty()
    val activeAds = (adsState as? UiState.Success)?.data?.filter { it.active }.orEmpty()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Announcement strip if configured
        if (supportConfig.announcement.isNotBlank()) {
            item {
                Surface(
                    color = ElectricBlueDim,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Campaign,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = supportConfig.announcement,
                            style = MaterialTheme.typography.bodySmall,
                            color = PureIce,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 1. BGMI Promotional Hero Banner(s)
        item {
            if (activeBanners.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(activeBanners, key = { it.id }) { banner ->
                        HeroPromoBannerCard(
                            title = banner.title,
                            subtitle = banner.subtitle,
                            ctaText = banner.ctaText.ifBlank { "Browse IDs" },
                            imageBase64 = banner.imageBase64,
                            onClick = onNavigateAllIds,
                            modifier = Modifier.fillParentMaxWidth()
                        )
                    }
                }
            } else {
                HeroPromoBannerCard(
                    title = "ELITE BGMI IDs",
                    subtitle = "Conqueror • M416 Glacier • Mythic Fashion • Instant Admin Verification",
                    ctaText = "All Game IDs",
                    imageBase64 = "",
                    onClick = onNavigateAllIds,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 2. Quick Action Strip (Home, All IDs, My Orders, Support, Admin if admin)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickNavTile(
                    label = "All IDs",
                    accent = NeonGreen,
                    onClick = onNavigateAllIds,
                    modifier = Modifier.weight(1f).testTag("home_all_ids_button")
                )
                QuickNavTile(
                    label = "My Orders",
                    accent = ElectricBlue,
                    onClick = onNavigateOrders,
                    modifier = Modifier.weight(1f).testTag("home_my_orders_button")
                )
                QuickNavTile(
                    label = "Support",
                    accent = CyberGold,
                    onClick = onNavigateSupport,
                    modifier = Modifier.weight(1f).testTag("home_support_button")
                )
            }
        }

        // 3. Featured Game IDs
        if (featuredProducts.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "FEATURED GAME IDs",
                    actionLabel = "See All",
                    onAction = onNavigateAllIds
                )
            }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featuredProducts, key = { it.id }) { product ->
                        FeaturedGameIdTile(
                            product = product,
                            onDetailsClick = { onProductDetails(product.id) },
                            onOrderClick = { onOrderNow(product.id) }
                        )
                    }
                }
            }
        }

        // 4. BGMI Advertisement Section (Responsive)
        item {
            SectionHeader(
                title = "BGMI SPOTLIGHT & OFFERS",
                actionLabel = "Support",
                onAction = onNavigateSupport
            )
        }
        item {
            if (activeAds.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    activeAds.forEach { ad ->
                        BgmiAdCard(
                            title = ad.title,
                            description = ad.description,
                            badgeText = ad.badgeText.ifBlank { "SPONSORED" },
                            imageBase64 = ad.imageBase64,
                            onClick = {
                                if (ad.targetUrl.startsWith("http")) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ad.targetUrl)))
                                    }
                                } else {
                                    onNavigateAllIds()
                                }
                            }
                        )
                    }
                }
            } else {
                BgmiAdCard(
                    title = "VERIFIED BGMI ACCOUNT VAULT",
                    description = "Every ID listed on ALL GAME ID STOR is checked before transfer. Need a custom budget BGMI ID? Message Admin ${supportConfig.telegramId} or call ${supportConfig.supportPhone}.",
                    badgeText = "OFFICIAL STORE",
                    imageBase64 = "",
                    onClick = onNavigateSupport
                )
            }
        }

        // 5. Latest & Available Game IDs
        item {
            SectionHeader(
                title = "LATEST GAME IDs",
                actionLabel = "View Catalog",
                onAction = onNavigateAllIds
            )
        }

        when (gameIdsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NeonGreen)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyMarketplaceBox(
                        icon = { Icon(Icons.Default.SportsEsports, null, tint = ElectricBlue) },
                        title = "Unable to load inventory",
                        subtitle = gameIdsState.message
                    )
                }
            }
            is UiState.Success -> {
                if (latestProducts.isEmpty()) {
                    item {
                        EmptyMarketplaceBox(
                            icon = { Icon(Icons.Default.SportsEsports, null, tint = NeonGreen) },
                            title = "No Game IDs Listed Yet",
                            subtitle = if (isAdmin) {
                                "Your catalog is live and empty. Open the Admin Dashboard to publish your first real BGMI Game ID."
                            } else {
                                "New verified BGMI Game IDs are added by our Admin. Check back soon or contact Support (${supportConfig.supportPhone}) for instant stock requests."
                            },
                            actionLabel = if (isAdmin) "Open Admin Dashboard" else "Contact Support",
                            onActionClick = if (isAdmin) onNavigateAdmin else onNavigateSupport
                        )
                    }
                } else {
                    items(latestProducts, key = { it.id }) { product ->
                        GameIdProductCard(
                            product = product,
                            onDetailsClick = { onProductDetails(product.id) },
                            onOrderClick = { onOrderNow(product.id) }
                        )
                    }
                    if (products.size > latestProducts.size) {
                        item {
                            OutlinedButton(
                                onClick = onNavigateAllIds,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                border = BorderStroke(1.dp, NeonGreen)
                            ) {
                                Text("View All ${products.size} Game IDs", color = NeonGreen)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = NeonGreen)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Admin quick card only if user is verified Admin
        if (isAdmin) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateAdmin),
                    colors = CardDefaults.cardColors(containerColor = NeonGreenDim.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, null, tint = NeonGreen, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Store Admin Access Ready", style = MaterialTheme.typography.titleSmall, color = NeonGreen)
                            Text("Manage Game IDs, orders, banners & ads", style = MaterialTheme.typography.bodySmall, color = PureIce)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = NeonGreen)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroPromoBannerCard(
    title: String,
    subtitle: String,
    ctaText: String,
    imageBase64: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(210.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = DarkSlate)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (imageBase64.isNotBlank()) {
                MarketplaceImage(
                    imageBase64 = imageBase64,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    fallbackRes = R.drawable.img_bgmi_hero_banner
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_bgmi_hero_banner),
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(ObsidianBlack.copy(alpha = 0.92f), ObsidianBlack.copy(alpha = 0.35f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                StatusPill(
                    text = "BGMI PRO MARKETPLACE",
                    containerColor = NeonGreenDim,
                    contentColor = NeonGreen
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureIce,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = PureIce.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Button(
                    onClick = onClick,
                    modifier = Modifier.height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(ctaText, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun QuickNavTile(
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = ElevatedSlate,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FeaturedGameIdTile(
    product: GameIdProduct,
    onDetailsClick: () -> Unit,
    onOrderClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(240.dp)
            .clickable(onClick = onDetailsClick),
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                MarketplaceImage(
                    imageBase64 = product.imageBase64,
                    imageUrl = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    color = ObsidianBlack.copy(0.85f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, CyberGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Default.Star, null, tint = CyberGold, modifier = Modifier.size(12.dp))
                        Text("FEATURED", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                    }
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureIce,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatInr(product.priceInr),
                    style = MaterialTheme.typography.titleLarge,
                    color = NeonGreen
                )
                Button(
                    onClick = onOrderClick,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Text("Order Now", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BgmiAdCard(
    title: String,
    description: String,
    badgeText: String,
    imageBase64: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
        ) {
            if (imageBase64.isNotBlank()) {
                MarketplaceImage(
                    imageBase64 = imageBase64,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    fallbackRes = R.drawable.img_bgmi_ad_banner
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_bgmi_ad_banner),
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack.copy(alpha = 0.72f))
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                StatusPill(
                    text = badgeText,
                    containerColor = ElectricBlueDim,
                    contentColor = ElectricBlue
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureIce,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (description.isNotBlank()) {
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = PureIce.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = ElectricBlue
        )
        TextButton(onClick = onAction) {
            Text(actionLabel, color = NeonGreen)
        }
    }
}
