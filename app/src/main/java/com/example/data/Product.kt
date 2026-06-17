package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

data class Product(
    val id: String,
    val title: String,
    val price: Double,
    val imageUrl: Int, // drawable resource ID
    val category: String,
    val description: String,
    val rating: Double,
    val reviewCount: Int,
    val originalPrice: Double? = null,
    val isAvailable: Boolean = true
)

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey val productId: String,
    val title: String,
    val price: Double,
    val imageUrl: Int,
    val quantity: Int,
    val category: String
)

@Entity(tableName = "wishlist_items")
data class WishlistItem(
    @PrimaryKey val productId: String,
    val title: String,
    val price: Double,
    val imageUrl: Int,
    val category: String
)
