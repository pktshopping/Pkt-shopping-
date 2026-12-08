package com.example.model

import androidx.annotation.DrawableRes

enum class StoreTab(val label: String, val tamilLabel: String) {
    HOME("Home", "முகப்பு"),
    CATEGORIES("Categories", "பொருட்கள்"),
    CART("Cart", "கூடை"),
    CONTACT("Contact", "தொடர்பு")
}

enum class ProductCategory(
    val englishTitle: String,
    val tamilTitle: String,
    val shortTitle: String,
    val subtitle: String
) {
    COLD_PRESSED_OILS(
        englishTitle = "Cold-Pressed Oils (Chekku Ennai)",
        tamilTitle = "மரச்செக்கு எண்ணெய்",
        shortTitle = "Chekku Oils",
        subtitle = "100% wood-pressed unrefined oils in 500ml & 1L"
    ),
    TRADITIONAL_MASALAS(
        englishTitle = "Traditional Masalas",
        tamilTitle = "வீட்டு மசாலா பொடிகள்",
        shortTitle = "Masalas",
        subtitle = "Sun-dried small-batch spice blends in 100g, 250g & 500g"
    )
}

data class ProductVariant(
    val id: String,
    val label: String,
    val priceInr: Int
)

data class Product(
    val id: String,
    val englishName: String,
    val tamilName: String,
    val category: ProductCategory,
    val highlightTag: String,
    val description: String,
    @DrawableRes val imageRes: Int,
    val variants: List<ProductVariant>,
    val isBestseller: Boolean = false
)

data class CartItem(
    val product: Product,
    val variant: ProductVariant,
    val quantity: Int
) {
    val key: String get() = "${product.id}__${variant.id}"
    val subtotalInr: Int get() = variant.priceInr * quantity
}

enum class PaymentMethod(
    val title: String,
    val subtitle: String
) {
    COD(
        title = "Cash on Delivery (COD)",
        subtitle = "Pay cash at your doorstep in Pattukkottai"
    ),
    UPI_ON_DELIVERY(
        title = "UPI on Delivery",
        subtitle = "Scan GPay / PhonePe / Paytm QR upon delivery"
    )
}

data class CheckoutFormState(
    val customerName: String = "",
    val mobileNumber: String = "",
    val selectedArea: String = "",
    val fullAddress: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.COD,
    val nameError: String? = null,
    val mobileError: String? = null,
    val areaError: String? = null,
    val addressError: String? = null
)

data class GeneratedOrder(
    val orderId: String,
    val formattedMessage: String,
    val whatsAppUrl: String,
    val grandTotalInr: Int,
    val totalItemCount: Int,
    val deliveryArea: String,
    val paymentMethod: PaymentMethod
)
