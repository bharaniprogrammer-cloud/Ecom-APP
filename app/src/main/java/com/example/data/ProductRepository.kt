package com.example.data

import com.example.R

object ProductRepository {
    val products = listOf(
        Product(
            id = "p1",
            title = "AeroGlow Smartwatch",
            price = 189.99,
            imageUrl = R.drawable.img_product_watch_1781659819532,
            category = "Tech",
            description = "Advanced fitness tracker with vibrant AMOLED layout, dual-frequency GPS, real-time health diagnostics, and up to 14 days of robust battery life.",
            rating = 4.8,
            reviewCount = 527,
            originalPrice = 249.99
        ),
        Product(
            id = "p2",
            title = "SonicWave Pro Earbuds",
            price = 129.99,
            imageUrl = R.drawable.img_product_buds_1781659833362,
            category = "Audio",
            description = "Active noise-cancelling earbuds featuring high-fidelity stereo acoustics, customizable digital EQ presets, and IPX7 certified waterproof housing.",
            rating = 4.7,
            reviewCount = 314,
            originalPrice = 179.99
        ),
        Product(
            id = "p3",
            title = "StridePro Sport Sneakers",
            price = 149.99,
            imageUrl = R.drawable.img_hero_banner_1781659808450, // use our high quality banner since it looks ultra-premium and shows fashion elements
            category = "Fashion",
            description = "Lightweight and highly responsive sports footwear featuring dynamic carbon-weave inner plates and breathable moisture-wicking engineered mesh.",
            rating = 4.5,
            reviewCount = 189,
            originalPrice = 199.99
        ),
        Product(
            id = "p4",
            title = "QuantumCharge 65W Pack",
            price = 69.99,
            imageUrl = R.drawable.img_product_watch_1781659819532,
            category = "Tech",
            description = "Elegant 20,000mAh external battery powerbank with dual fast-charge USB-C ports, outputting up to 65W of power to charge both laptops and phones.",
            rating = 4.9,
            reviewCount = 82,
            originalPrice = 89.99
        ),
        Product(
            id = "p5",
            title = "Nomad Waterproof Pack",
            price = 99.99,
            imageUrl = R.drawable.img_product_buds_1781659833362,
            category = "Lifestyle",
            description = "Stylish slash-proof commuter backpack with dedicated shockproof fleece compartment for up to 16-inch laptops and magnetic quick-access pockets.",
            rating = 4.6,
            reviewCount = 205
        )
    )

    val categories = listOf("All", "Tech", "Audio", "Fashion", "Lifestyle")

    fun getProductById(id: String): Product? = products.find { it.id == id }
}
