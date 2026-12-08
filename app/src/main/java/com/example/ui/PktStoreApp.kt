package com.example.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.StoreCatalog
import com.example.data.WhatsAppOrderFormatter
import com.example.model.StoreTab
import com.example.ui.components.FloatingCartBar
import com.example.ui.components.OrderReadyDialog
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.TurmericBright
import com.example.ui.theme.WhatsAppGreen
import com.example.viewmodel.StoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PktStoreApp(
    viewModel: StoreViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // System back button returns to Home from secondary tabs
    BackHandler(enabled = uiState.activeTab != StoreTab.HOME) {
        viewModel.selectTab(StoreTab.HOME)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ForestGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = TurmericBright,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = StoreCatalog.STORE_NAME,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Pattukkottai Delivery Only",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        Surface(
                            color = WhatsAppGreen.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    openExternalUrl(context, WhatsAppOrderFormatter.supportChatUrl())
                                },
                                modifier = Modifier.testTag("topbar_whatsapp_support")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = "WhatsApp Support",
                                    tint = WhatsAppGreen
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    StoreBottomNavigationBar(
                        activeTab = uiState.activeTab,
                        cartItemCount = uiState.totalCartItems,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    StoreNavigationRail(
                        activeTab = uiState.activeTab,
                        cartItemCount = uiState.totalCartItems,
                        onSelectTab = viewModel::selectTab
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (uiState.activeTab) {
                        StoreTab.HOME -> {
                            HomeScreen(
                                uiState = uiState,
                                onSelectCategory = { viewModel.openCategory(it) },
                                onSelectVariant = { productId, variant ->
                                    viewModel.selectVariant(productId, variant.id)
                                },
                                onAddToCart = { product, variant ->
                                    viewModel.addToCart(product, variant)
                                },
                                onDecrementCart = { productId, variantId ->
                                    viewModel.decrementCartItem(productId, variantId)
                                }
                            )
                        }

                        StoreTab.CATEGORIES -> {
                            CategoriesScreen(
                                uiState = uiState,
                                onSelectCategoryFilter = viewModel::setCategoryFilter,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onSelectVariant = { productId, variant ->
                                    viewModel.selectVariant(productId, variant.id)
                                },
                                onAddToCart = { product, variant ->
                                    viewModel.addToCart(product, variant)
                                },
                                onDecrementCart = { productId, variantId ->
                                    viewModel.decrementCartItem(productId, variantId)
                                }
                            )
                        }

                        StoreTab.CART -> {
                            CartCheckoutScreen(
                                uiState = uiState,
                                onIncrement = { viewModel.addToCart(it.product, it.variant) },
                                onDecrement = { viewModel.decrementCartItem(it.product.id, it.variant.id) },
                                onRemove = { viewModel.removeCartItem(it.product.id, it.variant.id) },
                                onBrowseProducts = { viewModel.openCategory(null) },
                                onNameChange = viewModel::updateCustomerName,
                                onMobileChange = viewModel::updateMobileNumber,
                                onAreaChange = viewModel::updateDeliveryArea,
                                onAddressChange = viewModel::updateFullAddress,
                                onPaymentMethodChange = viewModel::updatePaymentMethod,
                                onPlaceOrderViaWhatsApp = {
                                    val generatedOrder = viewModel.validateAndPrepareOrder()
                                    if (generatedOrder != null) {
                                        openExternalUrl(context, generatedOrder.whatsAppUrl)
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Please complete all Pattukkottai delivery details.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                        }

                        StoreTab.CONTACT -> {
                            ContactScreen(
                                hasCartItems = uiState.totalCartItems > 0,
                                onOpenWhatsAppSupport = {
                                    openExternalUrl(context, WhatsAppOrderFormatter.supportChatUrl())
                                },
                                onCallStore = {
                                    openPhoneDialer(context, StoreCatalog.STORE_WHATSAPP_NUMBER)
                                }
                            )
                        }
                    }

                    // Sticky Floating Cart Bar when cart has items (visible on Home, Categories, Contact)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = uiState.totalCartItems > 0 && uiState.activeTab != StoreTab.CART,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        FloatingCartBar(
                            totalItems = uiState.totalCartItems,
                            grandTotalInr = uiState.grandTotalInr,
                            onProceedToOrder = { viewModel.selectTab(StoreTab.CART) }
                        )
                    }
                }
            }
        }
    }

    // Order Prepared Dialog with Order ID, copy option & WhatsApp relaunch
    val pendingOrder = uiState.pendingOrderDialog
    if (pendingOrder != null) {
        OrderReadyDialog(
            order = pendingOrder,
            onOpenWhatsApp = { openExternalUrl(context, pendingOrder.whatsAppUrl) },
            onCopySummary = {
                copyTextToClipboard(context, pendingOrder.formattedMessage)
            },
            onClearAndClose = {
                viewModel.dismissOrderDialog(clearBasket = true)
                viewModel.selectTab(StoreTab.HOME)
                Toast.makeText(
                    context,
                    "Thank you! Order #${pendingOrder.orderId} recorded.",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onKeepCartAndClose = {
                viewModel.dismissOrderDialog(clearBasket = false)
            }
        )
    }
}

@Composable
private fun StoreBottomNavigationBar(
    activeTab: StoreTab,
    cartItemCount: Int,
    onSelectTab: (StoreTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        StoreTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                icon = {
                    TabIconWithBadge(
                        tab = tab,
                        selected = selected,
                        cartItemCount = cartItemCount
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun StoreNavigationRail(
    activeTab: StoreTab,
    cartItemCount: Int,
    onSelectTab: (StoreTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        StoreTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
                icon = {
                    TabIconWithBadge(
                        tab = tab,
                        selected = selected,
                        cartItemCount = cartItemCount
                    )
                },
                label = { Text(tab.label) }
            )
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: StoreTab,
    selected: Boolean,
    cartItemCount: Int
) {
    val icon: ImageVector = when (tab) {
        StoreTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        StoreTab.CATEGORIES -> if (selected) Icons.Filled.GridView else Icons.Outlined.GridView
        StoreTab.CART -> if (selected) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart
        StoreTab.CONTACT -> if (selected) Icons.Filled.SupportAgent else Icons.Outlined.SupportAgent
    }

    if (tab == StoreTab.CART && cartItemCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = TurmericBright,
                    contentColor = Color(0xFF2B1C00)
                ) {
                    Text(text = "$cartItemCount")
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}

private fun openExternalUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "WhatsApp or browser not found. You can copy the order summary below.",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun openPhoneDialer(context: Context, rawPhone: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+$rawPhone")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "Call us at ${StoreCatalog.STORE_DISPLAY_PHONE}",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun copyTextToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("PKT WhatsApp Order", text))
    Toast.makeText(context, "Order summary copied to clipboard!", Toast.LENGTH_SHORT).show()
}
