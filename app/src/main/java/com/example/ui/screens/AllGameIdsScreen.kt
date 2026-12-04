package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.GameIdProduct
import com.example.ui.components.EmptyMarketplaceBox
import com.example.ui.components.GameIdProductCard
import com.example.ui.theme.CardOutline
import com.example.ui.theme.DarkSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenDim
import com.example.ui.theme.PureIce
import com.example.ui.viewmodel.UiState

private enum class CatalogFilter(val label: String) {
    ALL("All IDs"),
    AVAILABLE("Available"),
    FEATURED("Featured"),
    SOLD("Sold")
}

@Composable
fun AllGameIdsScreen(
    gameIdsState: UiState<List<GameIdProduct>>,
    isAdmin: Boolean,
    onProductDetails: (String) -> Unit,
    onOrderNow: (String) -> Unit,
    onNavigateAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(CatalogFilter.ALL) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("all_game_ids_screen")
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .testTag("catalog_search_input"),
            placeholder = { Text("Search BGMI IDs, skins, rank...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricBlue) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = PureIce)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSlate,
                unfocusedContainerColor = DarkSlate,
                focusedBorderColor = NeonGreen,
                unfocusedBorderColor = CardOutline,
                focusedTextColor = PureIce,
                unfocusedTextColor = PureIce
            )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CatalogFilter.entries.forEach { filter ->
                val selected = selectedFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ElevatedSlate,
                        labelColor = PureIce,
                        selectedContainerColor = NeonGreenDim,
                        selectedLabelColor = NeonGreen
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = CardOutline,
                        selectedBorderColor = NeonGreen
                    )
                )
            }
        }

        when (gameIdsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NeonGreen)
                }
            }
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyMarketplaceBox(
                        icon = { Icon(Icons.Default.SportsEsports, null, tint = ElectricBlue) },
                        title = "Catalog Error",
                        subtitle = gameIdsState.message
                    )
                }
            }
            is UiState.Success -> {
                val filtered = remember(gameIdsState.data, searchQuery, selectedFilter) {
                    gameIdsState.data.filter { product ->
                        val matchesFilter = when (selectedFilter) {
                            CatalogFilter.ALL -> true
                            CatalogFilter.AVAILABLE -> product.isAvailable
                            CatalogFilter.FEATURED -> product.featured
                            CatalogFilter.SOLD -> !product.isAvailable
                        }
                        val q = searchQuery.trim().lowercase()
                        val matchesQuery = q.isEmpty() ||
                            product.name.lowercase().contains(q) ||
                            product.description.lowercase().contains(q) ||
                            product.tierInfo.lowercase().contains(q)
                        matchesFilter && matchesQuery
                    }
                }

                if (filtered.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyMarketplaceBox(
                            icon = { Icon(Icons.Default.SportsEsports, null, tint = NeonGreen) },
                            title = if (gameIdsState.data.isEmpty()) "No Game IDs Available" else "No Matching Game IDs",
                            subtitle = if (gameIdsState.data.isEmpty()) {
                                "Only verified store listings appear here. Check back soon for new drops."
                            } else {
                                "Try clearing your search or switching filter chips."
                            },
                            actionLabel = if (gameIdsState.data.isEmpty() && isAdmin) "Add Game ID in Admin" else null,
                            onActionClick = if (gameIdsState.data.isEmpty() && isAdmin) onNavigateAdmin else null
                        )
                    }
                } else {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val columns = if (maxWidth >= 680.dp) 2 else 1
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(columns),
                            contentPadding = PaddingValues(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(filtered, key = { it.id }) { product ->
                                GameIdProductCard(
                                    product = product,
                                    onDetailsClick = { onProductDetails(product.id) },
                                    onOrderClick = { onOrderNow(product.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
