package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: String,
    val price: Double,
    val currency: String = "с.",
    val location: String,
    val floorInfo: String = "",
    val imageUrl: String,
    val description: String,
    val phone: String,
    val sellerName: String,
    val viewsCount: Int = 124,
    val createdAt: String = "Сегодня, 14:20",
    val isFavorite: Boolean = false,
    val isFeatured: Boolean = false,
    val sectionTag: String = "general", // "loik_choice", "ev_cars", "general"
    val sellerAvatarUrl: String = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80"
)
