package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.R
import com.example.data.model.Advertisement
import com.example.data.model.PromoBanner
import com.example.ui.components.MarketplaceImage
import com.example.ui.components.StatusPill
import com.example.ui.theme.CardOutline
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.DarkSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueDim
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenDim
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureIce
import com.example.util.ImageUtils
import kotlinx.coroutines.launch

@Composable
fun AdminAdsAndBannersTab(
    banners: List<PromoBanner>,
    ads: List<Advertisement>,
    onSaveBanner: (id: String?, title: String, subtitle: String, ctaText: String, imageBase64: String, active: Boolean, sortOrder: Long) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveAd: (id: String?, title: String, description: String, badgeText: String, targetUrl: String, imageBase64: String, active: Boolean) -> Unit,
    onDeleteAd: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingBanner by remember { mutableStateOf<PromoBanner?>(null) }
    var showBannerDialog by remember { mutableStateOf(false) }

    var editingAd by remember { mutableStateOf<Advertisement?>(null) }
    var showAdDialog by remember { mutableStateOf(false) }

    if (showBannerDialog) {
        BannerEditorDialog(
            initial = editingBanner,
            onDismiss = { showBannerDialog = false },
            onSave = { title, subtitle, cta, b64, active, order ->
                onSaveBanner(editingBanner?.id, title, subtitle, cta, b64, active, order)
                showBannerDialog = false
            }
        )
    }

    if (showAdDialog) {
        AdvertisementEditorDialog(
            initial = editingAd,
            onDismiss = { showAdDialog = false },
            onSave = { title, desc, badge, url, b64, active ->
                onSaveAd(editingAd?.id, title, desc, badge, url, b64, active)
                showAdDialog = false
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("admin_ads_banners_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Homepage Banners Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("HOMEPAGE BANNERS (${banners.size})", style = MaterialTheme.typography.titleSmall, color = ElectricBlue)
                Button(
                    onClick = {
                        editingBanner = null
                        showBannerDialog = true
                    },
                    modifier = Modifier.height(42.dp).testTag("admin_add_banner_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ObsidianBlack)
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Banner", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (banners.isEmpty()) {
            item {
                Text(
                    "No custom banners yet. Default BGMI Hero Banner is displayed on Home until you add one.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(banners, key = { it.id }) { banner ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlate),
                    border = BorderStroke(1.dp, CardOutline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MarketplaceImage(
                            imageBase64 = banner.imageBase64,
                            contentDescription = banner.title,
                            fallbackRes = R.drawable.img_bgmi_hero_banner,
                            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(banner.title, style = MaterialTheme.typography.titleSmall, color = PureIce)
                            Text(banner.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            StatusPill(
                                text = if (banner.active) "ACTIVE" else "HIDDEN",
                                containerColor = if (banner.active) NeonGreenDim else ElevatedSlate,
                                contentColor = if (banner.active) NeonGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            editingBanner = banner
                            showBannerDialog = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Banner", tint = ElectricBlue)
                        }
                        IconButton(onClick = { onDeleteBanner(banner.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Banner", tint = CrimsonRed)
                        }
                    }
                }
            }
        }

        // BGMI Advertisements Section
        item {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("BGMI ADVERTISEMENTS (${ads.size})", style = MaterialTheme.typography.titleSmall, color = ElectricBlue)
                Button(
                    onClick = {
                        editingAd = null
                        showAdDialog = true
                    },
                    modifier = Modifier.height(42.dp).testTag("admin_add_ad_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = ObsidianBlack)
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Ad", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (ads.isEmpty()) {
            item {
                Text(
                    "No custom advertisements yet. Default BGMI Spotlight Ad is shown on Home until you upload one.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(ads, key = { it.id }) { ad ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlate),
                    border = BorderStroke(1.dp, CardOutline),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MarketplaceImage(
                            imageBase64 = ad.imageBase64,
                            contentDescription = ad.title,
                            fallbackRes = R.drawable.img_bgmi_ad_banner,
                            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(ad.title, style = MaterialTheme.typography.titleSmall, color = PureIce)
                            Text(ad.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            StatusPill(
                                text = if (ad.active) "ACTIVE" else "HIDDEN",
                                containerColor = if (ad.active) ElectricBlueDim else ElevatedSlate,
                                contentColor = if (ad.active) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            editingAd = ad
                            showAdDialog = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Ad", tint = ElectricBlue)
                        }
                        IconButton(onClick = { onDeleteAd(ad.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Ad", tint = CrimsonRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerEditorDialog(
    initial: PromoBanner?,
    onDismiss: () -> Unit,
    onSave: (title: String, subtitle: String, ctaText: String, imageBase64: String, active: Boolean, sortOrder: Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(initial?.subtitle.orEmpty()) }
    var ctaText by remember { mutableStateOf(initial?.ctaText ?: "Browse IDs") }
    var sortOrderText by remember { mutableStateOf((initial?.sortOrder ?: 1L).toString()) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var imageBase64 by remember { mutableStateOf(initial?.imageBase64.orEmpty()) }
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
        title = { Text(if (initial == null) "Add Homepage Banner" else "Edit Banner", color = PureIce) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ElectricBlue, RoundedCornerShape(12.dp))
                        .clickable {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        compressing -> CircularProgressIndicator(color = NeonGreen)
                        imageBase64.isNotBlank() -> MarketplaceImage(imageBase64 = imageBase64, contentDescription = "Banner", modifier = Modifier.fillMaxSize())
                        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, null, tint = ElectricBlue)
                            Text("Upload Banner Image", style = MaterialTheme.typography.labelSmall, color = PureIce)
                        }
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it.take(100) }, label = { Text("Headline *") }, singleLine = true, colors = dialogFieldColors())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it.take(180) }, label = { Text("Subtitle") }, colors = dialogFieldColors())
                OutlinedTextField(value = ctaText, onValueChange = { ctaText = it.take(35) }, label = { Text("Button Label") }, singleLine = true, colors = dialogFieldColors())
                OutlinedTextField(
                    value = sortOrderText,
                    onValueChange = { sortOrderText = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("Sort Order") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = dialogFieldColors()
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Show on Homepage", color = PureIce)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length >= 2) {
                        onSave(title.trim(), subtitle.trim(), ctaText.trim(), imageBase64, active, sortOrderText.toLongOrNull() ?: 1L)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = ObsidianBlack)
            ) { Text("Save", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = PureIce) } }
    )
}

@Composable
private fun AdvertisementEditorDialog(
    initial: Advertisement?,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, badgeText: String, targetUrl: String, imageBase64: String, active: Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var badgeText by remember { mutableStateOf(initial?.badgeText ?: "PROMO") }
    var targetUrl by remember { mutableStateOf(initial?.targetUrl.orEmpty()) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var imageBase64 by remember { mutableStateOf(initial?.imageBase64.orEmpty()) }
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
        title = { Text(if (initial == null) "Add BGMI Advertisement" else "Edit Advertisement", color = PureIce) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, ElectricBlue, RoundedCornerShape(12.dp))
                        .clickable {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        compressing -> CircularProgressIndicator(color = NeonGreen)
                        imageBase64.isNotBlank() -> MarketplaceImage(imageBase64 = imageBase64, contentDescription = "Ad", modifier = Modifier.fillMaxSize())
                        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, null, tint = ElectricBlue)
                            Text("Upload Ad Creative", style = MaterialTheme.typography.labelSmall, color = PureIce)
                        }
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it.take(100) }, label = { Text("Ad Title *") }, singleLine = true, colors = dialogFieldColors())
                OutlinedTextField(value = description, onValueChange = { description = it.take(280) }, label = { Text("Description") }, colors = dialogFieldColors())
                OutlinedTextField(value = badgeText, onValueChange = { badgeText = it.take(30) }, label = { Text("Badge (e.g. SPONSORED)") }, singleLine = true, colors = dialogFieldColors())
                OutlinedTextField(value = targetUrl, onValueChange = { targetUrl = it.take(280) }, label = { Text("Link URL (Optional)") }, singleLine = true, colors = dialogFieldColors())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Active Ad", color = PureIce)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length >= 2) {
                        onSave(title.trim(), description.trim(), badgeText.trim(), targetUrl.trim(), imageBase64, active)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = ObsidianBlack)
            ) { Text("Save", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = PureIce) } }
    )
}

@Composable
private fun dialogFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = ElevatedSlate,
    unfocusedContainerColor = ElevatedSlate,
    focusedBorderColor = NeonGreen,
    unfocusedBorderColor = CardOutline,
    focusedTextColor = PureIce,
    unfocusedTextColor = PureIce
)
