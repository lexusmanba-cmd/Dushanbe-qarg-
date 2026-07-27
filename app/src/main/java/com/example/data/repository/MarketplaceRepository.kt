package com.example.data.repository

import com.example.data.local.ProductDao
import com.example.data.model.ProductEntity
import kotlinx.coroutines.flow.Flow

class MarketplaceRepository(private val productDao: ProductDao) {

    val allProducts: Flow<List<ProductEntity>> = productDao.getAllProducts()
    val favoriteProducts: Flow<List<ProductEntity>> = productDao.getFavoriteProducts()
    val cartProducts: Flow<List<ProductEntity>> = productDao.getCartProducts()
    val globalProducts: Flow<List<ProductEntity>> = productDao.getGlobalProducts()

    fun getProductsByCategory(category: String): Flow<List<ProductEntity>> {
        return if (category == "Все" || category == "Для вас") {
            productDao.getAllProducts()
        } else {
            productDao.getProductsByCategory(category)
        }
    }

    fun searchProducts(query: String): Flow<List<ProductEntity>> {
        return productDao.searchProducts(query)
    }

    suspend fun toggleFavorite(product: ProductEntity) {
        productDao.updateFavoriteStatus(product.id, !product.isFavorite)
    }

    suspend fun addToCart(product: ProductEntity) {
        val newQty = if (product.cartQuantity > 0) product.cartQuantity + 1 else 1
        productDao.updateCartStatus(product.id, true, newQty)
    }

    suspend fun updateCartQuantity(product: ProductEntity, newQty: Int) {
        if (newQty <= 0) {
            productDao.updateCartStatus(product.id, false, 0)
        } else {
            productDao.updateCartStatus(product.id, true, newQty)
        }
    }

    suspend fun clearCart() {
        productDao.clearCart()
    }

    suspend fun addNewProduct(product: ProductEntity): Long {
        return productDao.insertProduct(product)
    }

    suspend fun prepopulateIfEmpty() {
        if (productDao.getCount() == 0) {
            val sampleItems = listOf(
                ProductEntity(
                    title = "Карандаш для губ Vivienne Sabó Jolies Lèvres №103",
                    category = "Косметика",
                    price = 12.00,
                    originalPrice = 45.00,
                    discountPercent = 73,
                    badgeTag = "Доставка за день",
                    imageUrl = "https://images.unsplash.com/photo-1586495777744-4413f21062fa?auto=format&fit=crop&w=600&q=80",
                    description = "Идеально подчеркивает контур губ. Мягкая кремовая текстура и стойкий пигмент на весь день. Оттенок 103 Нюд.",
                    sellerName = "Бьюти Корвон 2-й блок",
                    phone = "+992 987 65 43 21",
                    rating = 4.9f,
                    reviewsCount = 142,
                    isFavorite = true,
                    inCart = true,
                    cartQuantity = 1
                ),
                ProductEntity(
                    title = "Пенка для умывания с экстрактом алоэ вера 150мл",
                    category = "Косметика",
                    price = 40.00,
                    originalPrice = 100.00,
                    discountPercent = 60,
                    badgeTag = "Доставка за день",
                    imageUrl = "https://images.unsplash.com/photo-1556228720-195a672e8a03?auto=format&fit=crop&w=600&q=80",
                    description = "Глубокое очищение и увлажнение кожи. Натуральный гипоаллергенный сок алоэ. Подходит для всех типов кожи.",
                    sellerName = "K-Beauty Dushanbe",
                    phone = "+992 931 11 22 33",
                    rating = 4.8f,
                    reviewsCount = 98
                ),
                ProductEntity(
                    title = "Утюг паровой DSP 2200W с керамической подошвой",
                    category = "Дом",
                    price = 144.00,
                    originalPrice = 220.00,
                    discountPercent = 34,
                    badgeTag = "Хит продаж",
                    imageUrl = "https://images.unsplash.com/photo-1585837575652-267c041d77d4?auto=format&fit=crop&w=600&q=80",
                    description = "Мощный паровой удар, защита от накипи, самоочистка и вертикальное отпаривание. Гарантия 1 год.",
                    sellerName = "Техно Рынок Корвон №14",
                    phone = "+992 900 88 77 66",
                    rating = 4.7f,
                    reviewsCount = 56
                ),
                ProductEntity(
                    title = "Беспроводные наушники Air Pro TWS Noise Cancelling",
                    category = "Электроника",
                    price = 85.00,
                    originalPrice = 190.00,
                    discountPercent = 55,
                    badgeTag = "Taobao 1688",
                    imageUrl = "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&w=600&q=80",
                    description = "Чистый стереозвук, активное шумоподавление ANC, до 24 часов работы с зарядным кейсом. Bluetooth 5.3.",
                    sellerName = "Dushanbe Global Store",
                    phone = "+992 918 00 11 22",
                    rating = 4.9f,
                    reviewsCount = 210,
                    isGlobalImport = true
                ),
                ProductEntity(
                    title = "Мужская куртка-ветровка Taobao 1688 Premium",
                    category = "Одежда",
                    price = 210.00,
                    originalPrice = 350.00,
                    discountPercent = 40,
                    badgeTag = "Taobao 1688",
                    imageUrl = "https://images.unsplash.com/photo-1548883354-7622d03aca27?auto=format&fit=crop&w=600&q=80",
                    description = "Водонепроницаемая мембранная ткань. Стильный оверсайз крой. Прямые поставки из Гуанчжоу.",
                    sellerName = "China Import Korvon",
                    phone = "+992 927 44 55 66",
                    rating = 4.8f,
                    reviewsCount = 78,
                    isGlobalImport = true
                ),
                ProductEntity(
                    title = "Набор кухонной посуды Гранит 7 предметов",
                    category = "Дом",
                    price = 390.00,
                    originalPrice = 580.00,
                    discountPercent = 32,
                    badgeTag = "Доставка за день",
                    imageUrl = "https://images.unsplash.com/photo-1584992236310-6edddc08acff?auto=format&fit=crop&w=600&q=80",
                    description = "Многослойное гранитное антипригарное покрытие PFOA Free. Кастрюли 20, 24, 28см + сковорода.",
                    sellerName = "Посуда Корвон Ряд 5",
                    phone = "+992 935 99 88 77",
                    rating = 4.9f,
                    reviewsCount = 112
                ),
                ProductEntity(
                    title = "Смартфон Redmi Note 13 Pro 8/256GB Black",
                    category = "Электроника",
                    price = 2150.00,
                    originalPrice = 2490.00,
                    discountPercent = 13,
                    badgeTag = "Гарантия 1 год",
                    imageUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=600&q=80",
                    description = "Камера 200 МП OIS, AMOLED 120 Гц дисплей, быстрая зарядка 67W, батарея 5000 мАч. Официальная прошивка.",
                    sellerName = "Sitora Electronics Корвон",
                    phone = "+992 901 00 22 33",
                    rating = 5.0f,
                    reviewsCount = 340
                ),
                ProductEntity(
                    title = "Набор натуральных турецких сладостей и пахлавы 1кг",
                    category = "Продукты",
                    price = 75.00,
                    originalPrice = 110.00,
                    discountPercent = 31,
                    badgeTag = "Свежий завоз",
                    imageUrl = "https://images.unsplash.com/photo-1519676867240-f03562e64548?auto=format&fit=crop&w=600&q=80",
                    description = "Свежайшая пахлава с фисташками и кешью. Натуральный мед без искусственных добавок.",
                    sellerName = "Восточные Сладости Корвон",
                    phone = "+992 988 33 22 11",
                    rating = 4.9f,
                    reviewsCount = 67
                )
            )
            productDao.insertProducts(sampleItems)
        }
    }
}
