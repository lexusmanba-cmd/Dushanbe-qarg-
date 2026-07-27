package com.example.data.model

data class Product(
    val id: Long = 0,
    val title: String,
    val category: String,
    val price: Double,
    val originalPrice: Double? = null,
    val discountPercent: Int? = null,
    val currency: String = "TJS",
    val badgeTag: String? = null,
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

fun ProductEntity.toProduct(): Product {
    return Product(
        id = id,
        title = title,
        category = category,
        price = price,
        originalPrice = originalPrice,
        discountPercent = discountPercent,
        currency = currency,
        badgeTag = badgeTag,
        imageUrl = imageUrl,
        description = description,
        sellerName = sellerName,
        sellerLocation = sellerLocation,
        phone = phone,
        rating = rating,
        reviewsCount = reviewsCount,
        isFavorite = isFavorite,
        inCart = inCart,
        cartQuantity = cartQuantity,
        isUserListing = isUserListing,
        isGlobalImport = isGlobalImport
    )
}

fun Product.toEntity(): ProductEntity {
    return ProductEntity(
        id = id,
        title = title,
        category = category,
        price = price,
        originalPrice = originalPrice,
        discountPercent = discountPercent,
        currency = currency,
        badgeTag = badgeTag,
        imageUrl = imageUrl,
        description = description,
        sellerName = sellerName,
        sellerLocation = sellerLocation,
        phone = phone,
        rating = rating,
        reviewsCount = reviewsCount,
        isFavorite = isFavorite,
        inCart = inCart,
        cartQuantity = cartQuantity,
        isUserListing = isUserListing,
        isGlobalImport = isGlobalImport
    )
}
