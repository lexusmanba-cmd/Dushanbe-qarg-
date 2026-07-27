package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: String, // "Для вас", "Распродажа", "Дом", "Электроника", "Одежда", "Косметика"
    val price: Double,
    val originalPrice: Double? = null,
    val discountPercent: Int? = null,
    val currency: String = "TJS",
    val badgeTag: String? = null, // "Доставка за день", "Taobao 1688", "Хит"
    val imageUrl: String,
    val description: String,
    val sellerName: String = "Корвон Торговый Центр",
    val sellerLocation: String = "г. Душанбе, р. Сино, Рынок Корвон",
    val phone: String = "+992 900 12 34 56",
    val rating: Float = 4.8f,
    val reviewsCount: Int = 89,
    val isFavorite: Boolean = false,
    val inCart: Boolean = false,
    val cartQuantity: Int = 0,
    val isUserListing: Boolean = false,
    val isGlobalImport: Boolean = false
)
