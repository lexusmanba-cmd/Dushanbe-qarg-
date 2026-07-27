package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val id: Int = 1,
    val name: String = "Лоик Раджабов",
    val phone: String = "+992 90 123 45 67",
    val city: String = "Душанбе",
    val avatarUrl: String = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=250&q=80",
    val balanceCoins: Int = 1500,
    val rating: Float = 4.9f,
    val reviewsCount: Int = 38
)
