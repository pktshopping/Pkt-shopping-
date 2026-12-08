package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductVariant
import com.example.ui.components.LocalDeliveryTopBanner
import com.example.viewmodel.StoreUiState

@Composable
fun CategoriesScreen(
    uiState: StoreUiState,
    onSelectCategoryFilter: (ProductCategory?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectVariant: (String, ProductVariant) -> Unit,
    onAddToCart: (Product, ProductVariant) -> Unit,
    onDecrementCart: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = uiState.filteredProducts
    val bottomExtraSpace = if (uiState.totalCartItems > 0) 96.dp else 20.dp

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTwoColumn = maxWidth >= 600.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("categories_screen_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = bottomExtraSpace
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LocalDeliveryTopBanner()
            }

            // Search Bar (supports English & Tamil names)
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("category_search_input"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search products",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }

            // Category Filter Chips
            item {
                val oilCount = uiState.products.count { it.category == ProductCategory.COLD_PRESSED_OILS }
                val masalaCount = uiState.products.count { it.category == ProductCategory.TRADITIONAL_MASALAS }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedCategoryFilter == null,
                            onClick = { onSelectCategoryFilter(null) },
                            label = { Text("All (${uiState.products.size})") },
                            modifier = Modifier.testTag("filter_chip_all"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = uiState.selectedCategoryFilter == ProductCategory.COLD_PRESSED_OILS,
                            onClick = { onSelectCategoryFilter(ProductCategory.COLD_PRESSED_OILS) },
                            label = { Text("Chekku Oils • எண்ணெய் ($oilCount)") },
                            modifier = Modifier.testTag("filter_chip_oils"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = uiState.selectedCategoryFilter == ProductCategory.TRADITIONAL_MASALAS,
                            onClick = { onSelectCategoryFilter(ProductCategory.TRADITIONAL_MASALAS) },
                            label = { Text("Masalas • மசாலா ($masalaCount)") },
                            modifier = Modifier.testTag("filter_chip_masalas"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            // Category Subtitle Banner
            item {
                val activeCat = uiState.selectedCategoryFilter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = activeCat?.englishTitle ?: "All Pattukkottai Pantry Products",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = activeCat?.subtitle ?: "Select pack size (500ml / 1L / 100g / 250g / 500g) for live ₹ pricing",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Products or Empty Search State
            if (filtered.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No matching oils or masalas found",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try searching for Groundnut, Gingelly, Sambar, or Tamil names like நல்லெண்ணெய்.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = {
                                    onSearchQueryChange("")
                                    onSelectCategoryFilter(null)
                                }
                            ) {
                                Text("Show All Products")
                            }
                        }
                    }
                }
            } else {
                item {
                    ProductGridOrColumn(
                        products = filtered,
                        isTwoColumn = isTwoColumn,
                        uiState = uiState,
                        onSelectVariant = onSelectVariant,
                        onAddToCart = onAddToCart,
                        onDecrementCart = onDecrementCart
                    )
                }
            }
        }
    }
}
