package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.ProductEntity
import com.example.data.repository.MarketplaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class MainTab {
    HOME, GLOBAL, CART, FAVORITES, PROFILE
}

enum class OrderStatus {
    PENDING,  // "Кутилмокда / В ожидании админа (+992000033414)"
    ACCEPTED, // "Кабул килинди! Пул хамиёнга тушди"
    REJECTED  // "Рад этилди / Отклонено"
}

data class OrderItem(
    val id: String,
    val itemsSummary: String,
    val totalAmount: Double,
    val paymentMethod: String, // "Душанбе Сити (+992000033414)", "Алиф Банк (+992000033414)", "Ички Хамиён"
    val deliveryAddress: String,
    val customerPhone: String,
    var status: OrderStatus = OrderStatus.PENDING,
    val timestamp: String = "Только что"
)

data class AiMessage(
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: String = "Сейчас"
)

class MarketplaceViewModel(application: Application) : AndroidViewModel(application) {

    val adminPhone = "+992000033414"

    private val repository: MarketplaceRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MarketplaceRepository(database.productDao())
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Для вас")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedProduct = MutableStateFlow<ProductEntity?>(null)
    val selectedProduct: StateFlow<ProductEntity?> = _selectedProduct.asStateFlow()

    private val _showAiAssistant = MutableStateFlow(false)
    val showAiAssistant: StateFlow<Boolean> = _showAiAssistant.asStateFlow()

    private val _showCreateListingDialog = MutableStateFlow(false)
    val showCreateListingDialog: StateFlow<Boolean> = _showCreateListingDialog.asStateFlow()

    private val _showCheckoutDialog = MutableStateFlow(false)
    val showCheckoutDialog: StateFlow<Boolean> = _showCheckoutDialog.asStateFlow()

    private val _checkoutSuccess = MutableStateFlow(false)
    val checkoutSuccess: StateFlow<Boolean> = _checkoutSuccess.asStateFlow()

    // Digital Wallet State
    private val _walletBalance = MutableStateFlow(320.00)
    val walletBalance: StateFlow<Double> = _walletBalance.asStateFlow()

    private val _pendingEscrowBalance = MutableStateFlow(0.00)
    val pendingEscrowBalance: StateFlow<Double> = _pendingEscrowBalance.asStateFlow()

    private val _orders = MutableStateFlow<List<OrderItem>>(
        listOf(
            OrderItem(
                id = "#ORD-8942",
                itemsSummary = "Утюг DSP 2200W x 1",
                totalAmount = 159.00,
                paymentMethod = "Алиф Банк (+992000033414)",
                deliveryAddress = "г. Душанбе, ул. Рудаки 45",
                customerPhone = "+992 900 12 34 56",
                status = OrderStatus.ACCEPTED,
                timestamp = "Вчера 14:20"
            )
        )
    )
    val orders: StateFlow<List<OrderItem>> = _orders.asStateFlow()

    private val _lastPlacedOrder = MutableStateFlow<OrderItem?>(null)
    val lastPlacedOrder: StateFlow<OrderItem?> = _lastPlacedOrder.asStateFlow()

    private val _aiMessages = MutableStateFlow(
        listOf(
            AiMessage("ai", "Ассалому алейкум! Я AI-помощник Dushanbe Korvon. Чем могу помочь? Я могу найти выгодные скидки, лучшие товары из Китая (Taobao 1688) или сравнить цены на Корвоне!")
        )
    )
    val aiMessages: StateFlow<List<AiMessage>> = _aiMessages.asStateFlow()

    val categories = listOf("Для вас", "Распродажа", "Дом", "Электроника", "Одежда", "Косметика", "Продукты")

    val products: StateFlow<List<ProductEntity>> = combine(
        repository.allProducts,
        _selectedCategory,
        _searchQuery
    ) { all, category, query ->
        var list = if (category == "Для вас" || category == "Все") {
            all
        } else if (category == "Распродажа") {
            all.filter { it.discountPercent != null && it.discountPercent > 0 }
        } else {
            all.filter { it.category.equals(category, ignoreCase = true) }
        }

        if (query.isNotBlank()) {
            list = list.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true)
            }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<ProductEntity>> = repository.favoriteProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<ProductEntity>> = repository.cartProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val globalProducts: StateFlow<List<ProductEntity>> = repository.globalProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openProductDetails(product: ProductEntity) {
        _selectedProduct.value = product
    }

    fun closeProductDetails() {
        _selectedProduct.value = null
    }

    fun toggleFavorite(product: ProductEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(product)
            if (_selectedProduct.value?.id == product.id) {
                _selectedProduct.value = _selectedProduct.value?.copy(isFavorite = !product.isFavorite)
            }
        }
    }

    fun addToCart(product: ProductEntity) {
        viewModelScope.launch {
            repository.addToCart(product)
            if (_selectedProduct.value?.id == product.id) {
                _selectedProduct.value = _selectedProduct.value?.copy(inCart = true, cartQuantity = 1)
            }
        }
    }

    fun updateCartQuantity(product: ProductEntity, newQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(product, newQty)
        }
    }

    fun toggleAiAssistant(show: Boolean) {
        _showAiAssistant.value = show
    }

    fun sendAiMessage(prompt: String) {
        if (prompt.isBlank()) return
        val userMsg = AiMessage("user", prompt)
        _aiMessages.value = _aiMessages.value + userMsg

        viewModelScope.launch {
            val replyText = generateAiReply(prompt)
            _aiMessages.value = _aiMessages.value + AiMessage("ai", replyText)
        }
    }

    private fun generateAiReply(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("китай") || lower.contains("1688") || lower.contains("taobao") || lower.contains("доставк") ->
                "Прямая экспресс-доставка из Китая (Taobao & 1688) до Душанбе занимает от 5 до 9 дней! Тариф: 1.8$ за 1кг. Раздел 'Dushanbe Global' содержит миллионы товаров по оптовой цене."
            lower.contains("скидк") || lower.contains("акци") || lower.contains("дешев") ->
                "Сегодня на Dushanbe Korvon скидки до -73%! Обратите внимание на Карандаш Vivienne Sabó (12 TJS) и Утюг DSP 2200W (144 TJS). Перейдите во вкладку 'Распродажа'!"
            lower.contains("телефон") || lower.contains("редми") || lower.contains("электрон") ->
                "В разделе 'Электроника' представлены телефоны с гарантией 1 год прямо с Рынка Корвон. Например, Redmi Note 13 Pro за 2150 TJS!"
            lower.contains("корвон") || lower.contains("рынок") ->
                "Рынок Корвон — крупнейший торговый центр Душанбе. Наше приложение объединяет продавцов рынка, предоставляя экспресс-доставку по городу Душанбе и регионам!"
            else ->
                "Я нашел несколько отличных предложений на Dushanbe Korvon по вашему запросу! Вы можете отфильтровать категории вверху экрана или добавить понравившийся товар в корзину."
        }
    }

    fun toggleCreateListingDialog(show: Boolean) {
        _showCreateListingDialog.value = show
    }

    fun createProductListing(
        title: String,
        category: String,
        price: Double,
        description: String,
        phone: String
    ) {
        viewModelScope.launch {
            val newProduct = ProductEntity(
                title = title,
                category = category,
                price = price,
                originalPrice = price * 1.25,
                discountPercent = 20,
                badgeTag = "Новое на Корвоне",
                imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=600&q=80",
                description = description,
                sellerName = "Частное объявление",
                sellerLocation = "г. Душанбе",
                phone = phone,
                isUserListing = true
            )
            repository.addNewProduct(newProduct)
            _showCreateListingDialog.value = false
        }
    }

    fun toggleCheckoutDialog(show: Boolean) {
        _showCheckoutDialog.value = show
        if (!show) {
            _checkoutSuccess.value = false
        }
    }

    fun processCheckoutWithDetails(
        paymentMethod: String,
        address: String,
        customerPhone: String,
        totalAmount: Double,
        itemsSummary: String
    ) {
        viewModelScope.launch {
            val orderId = "#ORD-${(1000..9999).random()}"
            val newOrder = OrderItem(
                id = orderId,
                itemsSummary = itemsSummary,
                totalAmount = totalAmount,
                paymentMethod = paymentMethod,
                deliveryAddress = address,
                customerPhone = customerPhone,
                status = OrderStatus.PENDING,
                timestamp = "Только что"
            )

            _orders.value = listOf(newOrder) + _orders.value
            _lastPlacedOrder.value = newOrder
            _pendingEscrowBalance.value += totalAmount

            // If paid using internal wallet directly
            if (paymentMethod.contains("Хамиён", ignoreCase = true)) {
                _walletBalance.value = maxOf(0.0, _walletBalance.value - totalAmount)
            }

            repository.clearCart()
            _checkoutSuccess.value = true
        }
    }

    fun approveOrder(orderId: String) {
        val list = _orders.value.map { order ->
            if (order.id == orderId && order.status == OrderStatus.PENDING) {
                // Transfer from pending escrow to available wallet balance!
                _pendingEscrowBalance.value = maxOf(0.0, _pendingEscrowBalance.value - order.totalAmount)
                _walletBalance.value += order.totalAmount
                order.copy(status = OrderStatus.ACCEPTED)
            } else order
        }
        _orders.value = list
    }

    fun rejectOrder(orderId: String) {
        val list = _orders.value.map { order ->
            if (order.id == orderId && order.status == OrderStatus.PENDING) {
                _pendingEscrowBalance.value = maxOf(0.0, _pendingEscrowBalance.value - order.totalAmount)
                order.copy(status = OrderStatus.REJECTED)
            } else order
        }
        _orders.value = list
    }

    fun topUpWallet(amount: Double) {
        _walletBalance.value += amount
    }

    fun processCheckout() {
        viewModelScope.launch {
            repository.clearCart()
            _checkoutSuccess.value = true
        }
    }
}
