package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StoreCatalog
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductVariant
import com.example.ui.components.LocalDeliveryTopBanner
import com.example.ui.components.ProductCard
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.MasalaTerracotta
import com.example.ui.theme.TurmericBright
import com.example.ui.theme.TurmericSoftContainer
import com.example.viewmodel.StoreUiState

@Composable
fun HomeScreen(
    uiState: StoreUiState,
    onSelectCategory: (ProductCategory) -> Unit,
    onSelectVariant: (String, ProductVariant) -> Unit,
    onAddToCart: (Product, ProductVariant) -> Unit,
    onDecrementCart: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val oilProducts = uiState.products.filter { it.category == ProductCategory.COLD_PRESSED_OILS }
    val masalaProducts = uiState.products.filter { it.category == ProductCategory.TRADITIONAL_MASALAS }
    val bottomExtraSpace = if (uiState.totalCartItems > 0) 96.dp else 20.dp

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTwoColumn = maxWidth >= 600.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_screen_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = bottomExtraSpace
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Top Pattukkottai Local Delivery Highlight Banner
            item {
                LocalDeliveryTopBanner()
            }

            // 2. Hero Brand Showcase Card
            item {
                HeroStoreBanner(
                    onShopOils = { onSelectCategory(ProductCategory.COLD_PRESSED_OILS) },
                    onShopMasalas = { onSelectCategory(ProductCategory.TRADITIONAL_MASALAS) }
                )
            }

            // 3. Quick Category Cards (Cold-Pressed Oils & Traditional Masalas)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickCategoryCard(
                        title = "Cold-Pressed Oils",
                        tamilTitle = "மரச்செக்கு எண்ணெய்",
                        subtitle = "500ml & 1L",
                        accentColor = ForestGreen,
                        icon = Icons.Default.WaterDrop,
                        onClick = { onSelectCategory(ProductCategory.COLD_PRESSED_OILS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_cat_oils")
                    )
                    QuickCategoryCard(
                        title = "Traditional Masalas",
                        tamilTitle = "மசாலா பொடிகள்",
                        subtitle = "100g • 250g • 500g",
                        accentColor = MasalaTerracotta,
                        icon = Icons.Default.LocalFlorist,
                        onClick = { onSelectCategory(ProductCategory.TRADITIONAL_MASALAS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_cat_masalas")
                    )
                }
            }

            // 4. Cold-Pressed Oils Section
            item {
                SectionHeader(
                    englishTitle = ProductCategory.COLD_PRESSED_OILS.englishTitle,
                    tamilTitle = ProductCategory.COLD_PRESSED_OILS.tamilTitle,
                    onViewAll = { onSelectCategory(ProductCategory.COLD_PRESSED_OILS) }
                )
            }

            item {
                ProductGridOrColumn(
                    products = oilProducts,
                    isTwoColumn = isTwoColumn,
                    uiState = uiState,
                    onSelectVariant = onSelectVariant,
                    onAddToCart = onAddToCart,
                    onDecrementCart = onDecrementCart
                )
            }

            // 5. Traditional Masalas Section
            item {
                SectionHeader(
                    englishTitle = ProductCategory.TRADITIONAL_MASALAS.englishTitle,
                    tamilTitle = ProductCategory.TRADITIONAL_MASALAS.tamilTitle,
                    onViewAll = { onSelectCategory(ProductCategory.TRADITIONAL_MASALAS) }
                )
            }

            item {
                ProductGridOrColumn(
                    products = masalaProducts,
                    isTwoColumn = isTwoColumn,
                    uiState = uiState,
                    onSelectVariant = onSelectVariant,
                    onAddToCart = onAddToCart,
                    onDecrementCart = onDecrementCart
                )
            }

            // 6. Purity & Pattukkottai Local Trust Strip
            item {
                PurityTrustStrip()
            }
        }
    }
}

@Composable
private fun HeroStoreBanner(
    onShopOils: () -> Unit,
    onShopMasalas: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_banner_card"),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(256.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_pantry_1796667575871),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC12281D),
                                Color(0x8812281D),
                                Color(0xEE10241A)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = TurmericBright,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "PATTUKKOTTAI • DIRECT FROM MILL",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2B1C00),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Column {
                    Text(
                        text = StoreCatalog.STORE_NAME,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = StoreCatalog.STORE_TAGLINE,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TurmericSoftContainer
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onShopOils,
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("hero_shop_oils_btn"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TurmericBright,
                                contentColor = Color(0xFF2B1C00)
                            )
                        ) {
                            Text(
                                text = "Chekku Oils",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onShopMasalas)
                                .testTag("hero_shop_masalas_btn"),
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Homemade Masalas",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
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
private fun QuickCategoryCard(
    title: String,
    tamilTitle: String,
    subtitle: String,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = tamilTitle,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionHeader(
    englishTitle: String,
    tamilTitle: String,
    onViewAll: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = englishTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = tamilTitle,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        TextButton(onClick = onViewAll) {
            Text("View All")
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun ProductGridOrColumn(
    products: List<Product>,
    isTwoColumn: Boolean,
    uiState: StoreUiState,
    onSelectVariant: (String, ProductVariant) -> Unit,
    onAddToCart: (Product, ProductVariant) -> Unit,
    onDecrementCart: (String, String) -> Unit
) {
    if (!isTwoColumn) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            products.forEach { product ->
                val selected = uiState.selectedVariantFor(product)
                val qty = uiState.quantityInCart(product.id, selected.id)
                ProductCard(
                    product = product,
                    selectedVariant = selected,
                    quantityInCart = qty,
                    onSelectVariant = { onSelectVariant(product.id, it) },
                    onAddToCart = { onAddToCart(product, selected) },
                    onDecrementCart = { onDecrementCart(product.id, selected.id) }
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            products.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    rowItems.forEach { product ->
                        val selected = uiState.selectedVariantFor(product)
                        val qty = uiState.quantityInCart(product.id, selected.id)
                        ProductCard(
                            product = product,
                            selectedVariant = selected,
                            quantityInCart = qty,
                            onSelectVariant = { onSelectVariant(product.id, it) },
                            onAddToCart = { onAddToCart(product, selected) },
                            onDecrementCart = { onDecrementCart(product.id, selected.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PurityTrustStrip() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Why Pattukkottai Families Trust PKT",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TrustItem(
                    icon = Icons.Default.Eco,
                    title = "100% Natural",
                    subtitle = "No chemicals or preservatives",
                    modifier = Modifier.weight(1f)
                )
                TrustItem(
                    icon = Icons.Default.Schedule,
                    title = "Same-Day",
                    subtitle = "Fast local Pattukkottai drop",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TrustItem(
                    icon = Icons.Default.Verified,
                    title = "Fresh Batches",
                    subtitle = "Wood-pressed & sun-dried",
                    modifier = Modifier.weight(1f)
                )
                TrustItem(
                    icon = Icons.Default.Payments,
                    title = "COD / UPI",
                    subtitle = "Pay easily at doorstep",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TrustItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}
