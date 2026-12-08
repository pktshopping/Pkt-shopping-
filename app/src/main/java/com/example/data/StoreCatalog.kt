package com.example.data

import com.example.R
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductVariant

object StoreCatalog {
    // Store owner can update this single WhatsApp number (country code 91 + 10 digits)
    const val STORE_WHATSAPP_NUMBER = "919876543210"
    const val STORE_DISPLAY_PHONE = "+91 98765 43210"
    const val STORE_NAME = "PKT Natural Oils & Masala"
    const val STORE_TAGLINE =
        "Pure Cold-Pressed Oils & Traditional Homemade Masalas - Pattukkottai Delivery Only"
    const val STORE_ADDRESS = "Near Periyakadai Veedhi, Pattukkottai – 614601, Thanjavur Dist., Tamil Nadu"
    const val STORE_HOURS = "Daily: 7:30 AM – 8:30 PM (Same-Day Local Dispatch)"

    // Strictly Pattukkottai Local Delivery Areas Only
    val PATTUKKOTTAI_AREAS: List<String> = listOf(
        "Pattukkottai Town",
        "Periyakadai Veedhi",
        "Nariyampalayam",
        "Nadimuthu Nagar",
        "Aranthangi Road",
        "Thanjavur Road",
        "Mannargudi Road",
        "Muthupettai Road",
        "Palaniappan Street",
        "Railway Station Area",
        "Other Pattukkottai Local Area"
    )

    val products: List<Product> = listOf(
        // 1. Cold-Pressed Oils (Chekku Ennai) — 500ml & 1L
        Product(
            id = "oil_groundnut",
            englishName = "Groundnut Oil",
            tamilName = "கடலை எண்ணெய்",
            category = ProductCategory.COLD_PRESSED_OILS,
            highlightTag = "Wood-Pressed • மரச்செக்கு",
            description = "Unrefined, double-filtered cold-pressed Virudhachalam groundnut oil with natural nutty aroma.",
            imageRes = R.drawable.img_prod_groundnut,
            variants = listOf(
                ProductVariant(id = "500ml", label = "500 ml", priceInr = 145),
                ProductVariant(id = "1l", label = "1 Litre", priceInr = 280)
            ),
            isBestseller = true
        ),
        Product(
            id = "oil_gingelly",
            englishName = "Gingelly / Sesame Oil",
            tamilName = "நல்லெண்ணெய்",
            category = ProductCategory.COLD_PRESSED_OILS,
            highlightTag = "Karupatti Pressed • கருப்பட்டி",
            description = "Traditional black sesame oil cold-pressed with pure palm jaggery for idli podi, kulambu & oil bath.",
            imageRes = R.drawable.img_prod_gingelly,
            variants = listOf(
                ProductVariant(id = "500ml", label = "500 ml", priceInr = 215),
                ProductVariant(id = "1l", label = "1 Litre", priceInr = 420)
            ),
            isBestseller = true
        ),
        Product(
            id = "oil_coconut",
            englishName = "Coconut Oil",
            tamilName = "தேங்காய் எண்ணெய்",
            category = ProductCategory.COLD_PRESSED_OILS,
            highlightTag = "Pattukkottai Copra • சல்பர் இலவசம்",
            description = "Pressed from sun-dried Pattukkottai coconuts—crystal clear, sulfur-free, great for cooking & hair care.",
            imageRes = R.drawable.img_prod_coconut,
            variants = listOf(
                ProductVariant(id = "500ml", label = "500 ml", priceInr = 165),
                ProductVariant(id = "1l", label = "1 Litre", priceInr = 320)
            ),
            isBestseller = false
        ),
        Product(
            id = "oil_deepam",
            englishName = "Lamp Oil / Deepam Oil",
            tamilName = "தீபம் எண்ணெய்",
            category = ProductCategory.COLD_PRESSED_OILS,
            highlightTag = "Panchadeepa Blend • பூஜை எண்ணெய்",
            description = "Pure 5-oil pooja blend (sesame, neem, castor, mahua & coconut) for bright, long-lasting temple lamps.",
            imageRes = R.drawable.img_prod_deepam,
            variants = listOf(
                ProductVariant(id = "500ml", label = "500 ml", priceInr = 135),
                ProductVariant(id = "1l", label = "1 Litre", priceInr = 260)
            ),
            isBestseller = false
        ),

        // 2. Traditional Masalas (மசாலா பொடிகள்) — 100g, 250g, 500g
        Product(
            id = "masala_kulambu_milagai",
            englishName = "Kulambu Milagai Thool",
            tamilName = "குழம்பு மிளகாய் தூள்",
            category = ProductCategory.TRADITIONAL_MASALAS,
            highlightTag = "Sun-Dried • வீட்டு தயாரிப்பு",
            description = "Signature Thanjavur-style everyday curry chilli powder made from sun-dried Ramanathapuram chilies & coriander.",
            imageRes = R.drawable.img_prod_kulambu_milagai,
            variants = listOf(
                ProductVariant(id = "100g", label = "100 g", priceInr = 65),
                ProductVariant(id = "250g", label = "250 g", priceInr = 155),
                ProductVariant(id = "500g", label = "500 g", priceInr = 295)
            ),
            isBestseller = true
        ),
        Product(
            id = "masala_kulambu_mix",
            englishName = "Kulambu Mix Podi",
            tamilName = "குழம்பு மிக்ஸ் பொடி",
            category = ProductCategory.TRADITIONAL_MASALAS,
            highlightTag = "Homemade • சுவையான குழம்பு",
            description = "Balanced roasted masala blend crafted for Kara Kulambu, Vatha Kulambu, Puli Kulambu & Meen Kulambu.",
            imageRes = R.drawable.img_prod_kulambu_mix,
            variants = listOf(
                ProductVariant(id = "100g", label = "100 g", priceInr = 75),
                ProductVariant(id = "250g", label = "250 g", priceInr = 175),
                ProductVariant(id = "500g", label = "500 g", priceInr = 335)
            ),
            isBestseller = false
        ),
        Product(
            id = "masala_sambar",
            englishName = "Sambar Podi",
            tamilName = "சாம்பார் பொடி",
            category = ProductCategory.TRADITIONAL_MASALAS,
            highlightTag = "Slow-Roasted • நறுமணம்",
            description = "Aromatic slow-roasted coriander, fenugreek, cumin, toor dal, curry leaves & red chilies ground fresh.",
            imageRes = R.drawable.img_prod_sambar_podi,
            variants = listOf(
                ProductVariant(id = "100g", label = "100 g", priceInr = 70),
                ProductVariant(id = "250g", label = "250 g", priceInr = 165),
                ProductVariant(id = "500g", label = "500 g", priceInr = 315)
            ),
            isBestseller = true
        ),
        Product(
            id = "masala_garam",
            englishName = "Garam Masala",
            tamilName = "கரம் மசாலா",
            category = ProductCategory.TRADITIONAL_MASALAS,
            highlightTag = "Whole Spices • தூய மசாலா",
            description = "Small-batch blend of Ceylon cinnamon, green cardamom, cloves, star anise & fennel for rich biryani and kurma.",
            imageRes = R.drawable.img_prod_garam_masala,
            variants = listOf(
                ProductVariant(id = "100g", label = "100 g", priceInr = 95),
                ProductVariant(id = "250g", label = "250 g", priceInr = 225),
                ProductVariant(id = "500g", label = "500 g", priceInr = 430)
            ),
            isBestseller = false
        )
    )
}
