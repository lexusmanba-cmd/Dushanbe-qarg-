package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.components.AiAssistantSheet
import com.example.ui.components.CreateListingDialog
import com.example.ui.components.CurvedBottomNavigation
import com.example.ui.components.ProductDetailSheet
import com.example.ui.screens.CartScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.GlobalMarketScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.DushanbeKorvonTheme
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.MarketplaceViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MarketplaceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val selectedTab by viewModel.selectedTab.collectAsState()
            val products by viewModel.products.collectAsState()
            val favorites by viewModel.favorites.collectAsState()
            val cartItems by viewModel.cartItems.collectAsState()
            val globalProducts by viewModel.globalProducts.collectAsState()
            val selectedCategory by viewModel.selectedCategory.collectAsState()
            val searchQuery by viewModel.searchQuery.collectAsState()
            val selectedProduct by viewModel.selectedProduct.collectAsState()
            val showAiAssistant by viewModel.showAiAssistant.collectAsState()
            val aiMessages by viewModel.aiMessages.collectAsState()
            val showCreateListing by viewModel.showCreateListingDialog.collectAsState()
            val showCheckout by viewModel.showCheckoutDialog.collectAsState()
            val checkoutSuccess by viewModel.checkoutSuccess.collectAsState()
            val walletBalance by viewModel.walletBalance.collectAsState()
            val pendingEscrowBalance by viewModel.pendingEscrowBalance.collectAsState()
            val orders by viewModel.orders.collectAsState()
            val lastPlacedOrder by viewModel.lastPlacedOrder.collectAsState()

            DushanbeKorvonTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        CurvedBottomNavigation(
                            selectedTab = selectedTab,
                            onTabSelected = { viewModel.selectTab(it) },
                            cartItemCount = cartItems.sumOf { it.cartQuantity }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            MainTab.HOME -> HomeScreen(
                                products = products,
                                searchQuery = searchQuery,
                                onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                categories = viewModel.categories,
                                selectedCategory = selectedCategory,
                                onSelectCategory = { viewModel.selectCategory(it) },
                                onProductClick = { viewModel.openProductDetails(it) },
                                onFavoriteToggle = { viewModel.toggleFavorite(it) },
                                onAddToCart = { viewModel.addToCart(it) },
                                onOpenAiAssistant = { viewModel.toggleAiAssistant(true) },
                                onOpenGlobalMarket = { viewModel.selectTab(MainTab.GLOBAL) }
                            )

                            MainTab.GLOBAL -> GlobalMarketScreen(
                                globalProducts = globalProducts,
                                onProductClick = { viewModel.openProductDetails(it) },
                                onFavoriteToggle = { viewModel.toggleFavorite(it) },
                                onAddToCart = { viewModel.addToCart(it) }
                            )

                            MainTab.CART -> CartScreen(
                                cartItems = cartItems,
                                onUpdateQuantity = { product, qty -> viewModel.updateCartQuantity(product, qty) },
                                onCheckoutClick = { viewModel.toggleCheckoutDialog(true) },
                                showCheckoutDialog = showCheckout,
                                checkoutSuccess = checkoutSuccess,
                                lastPlacedOrder = lastPlacedOrder,
                                walletBalance = walletBalance,
                                onCloseCheckoutDialog = { viewModel.toggleCheckoutDialog(false) },
                                onConfirmOrderWithDetails = { method, address, phone, total, summary ->
                                    viewModel.processCheckoutWithDetails(method, address, phone, total, summary)
                                }
                            )

                            MainTab.FAVORITES -> FavoritesScreen(
                                favorites = favorites,
                                onProductClick = { viewModel.openProductDetails(it) },
                                onFavoriteToggle = { viewModel.toggleFavorite(it) },
                                onAddToCart = { viewModel.addToCart(it) }
                            )

                            MainTab.PROFILE -> ProfileScreen(
                                walletBalance = walletBalance,
                                pendingEscrowBalance = pendingEscrowBalance,
                                orders = orders,
                                onCreateListingClick = { viewModel.toggleCreateListingDialog(true) },
                                onApproveOrder = { orderId -> viewModel.approveOrder(orderId) },
                                onRejectOrder = { orderId -> viewModel.rejectOrder(orderId) },
                                onTopUpWallet = { amount -> viewModel.topUpWallet(amount) }
                            )
                        }
                    }

                    // Product Detail Modal Sheet
                    selectedProduct?.let { product ->
                        ProductDetailSheet(
                            product = product,
                            onDismiss = { viewModel.closeProductDetails() },
                            onFavoriteToggle = { viewModel.toggleFavorite(it) },
                            onAddToCart = { viewModel.addToCart(it) }
                        )
                    }

                    // AI Shopping Assistant Sheet
                    if (showAiAssistant) {
                        AiAssistantSheet(
                            messages = aiMessages,
                            onSendMessage = { viewModel.sendAiMessage(it) },
                            onDismiss = { viewModel.toggleAiAssistant(false) }
                        )
                    }

                    // Create New Listing Dialog
                    if (showCreateListing) {
                        CreateListingDialog(
                            onDismiss = { viewModel.toggleCreateListingDialog(false) },
                            onSubmit = { title, category, price, desc, phone ->
                                viewModel.createProductListing(title, category, price, desc, phone)
                            }
                        )
                    }
                }
            }
        }
    }
}
