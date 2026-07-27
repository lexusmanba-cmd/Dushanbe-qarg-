package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.ProductEntity
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandPrimary
import com.example.ui.viewmodel.OrderItem

@Composable
fun CartScreen(
    cartItems: List<ProductEntity>,
    onUpdateQuantity: (ProductEntity, Int) -> Unit,
    onCheckoutClick: () -> Unit,
    showCheckoutDialog: Boolean,
    checkoutSuccess: Boolean,
    lastPlacedOrder: OrderItem?,
    walletBalance: Double,
    onCloseCheckoutDialog: () -> Unit,
    onConfirmOrderWithDetails: (paymentMethod: String, address: String, phone: String, grandTotal: Double, itemsSummary: String) -> Unit
) {
    val context = LocalContext.current
    val totalPrice = cartItems.sumOf { it.price * it.cartQuantity }
    val deliveryFee = if (totalPrice > 0) 15.00 else 0.00
    val grandTotal = totalPrice + deliveryFee

    var address by remember { mutableStateOf("г. Душанбе, ул. Рудаки 45, кв. 12") }
    var phone by remember { mutableStateOf("+992 900 12 34 56") }
    var selectedPaymentMethod by remember { mutableStateOf("Алиф Банк (+992000033414)") }

    val adminPhone = "992000033414"

    val sendWhatsappOrderNotification = { order: OrderItem ->
        val text = "Ассалому алейкум! Заказ ${order.id} на сумму ${String.format("%.2f", order.totalAmount)} TJS.\nОплата: ${order.paymentMethod}.\nАдрес: ${order.deliveryAddress}.\nТел: ${order.customerPhone}.\n\nПрошу подтвердить (Кабул) или отклонить (Рад) для перевода денег в хамиён."
        val encodedText = Uri.encode(text)
        val whatsappUrl = "https://api.whatsapp.com/send?phone=$adminPhone&text=$encodedText"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(whatsappUrl))
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Не удалось открыть WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }

    val openAutoPaymentApp = { method: String ->
        val url = if (method.contains("Душанбе", ignoreCase = true)) {
            "https://dc.tj"
        } else {
            "https://alif.tj"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Номер карты/кошелька: +992000033414", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F4F7))
    ) {
        // Top Header Title
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrandPrimary)
                .padding(16.dp)
        ) {
            Text(
                text = "Корзина заказов (${cartItems.size})",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = null,
                        tint = Color.LightGray,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Ваша корзина пуста",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Выбирайте товары на Dushanbe Korvon и добавляйте их в корзину!",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(cartItems) { item ->
                    CartItemCard(
                        item = item,
                        onQuantityChange = { qty -> onUpdateQuantity(item, qty) }
                    )
                }

                item {
                    // Delivery Info Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalShipping,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Доставка по Душанбе за 24 часа",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Экспресс-курьер с Рынка Корвон",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Order Summary Bar
            SurfaceCardSummary(
                totalPrice = totalPrice,
                deliveryFee = deliveryFee,
                grandTotal = grandTotal,
                onCheckoutClick = onCheckoutClick
            )
        }
    }

    if (showCheckoutDialog) {
        AlertDialog(
            onDismissRequest = onCloseCheckoutDialog,
            title = {
                Text(
                    text = if (checkoutSuccess) "Заказ передан Админу!" else "Оформление и оплата",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                if (checkoutSuccess) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF34C759),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Оплата переведена в Эскроу (Ушлаб турилибди)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF101828)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Пул админ подтвердить (кабул) қилганидан сўнг ҳамиёнга тушади. Номер админа: +992000033414",
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // WhatsApp Action Card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Уведомить Админа в WhatsApp:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF1B5E20)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Отправьте ишора (Қабул / Рад) напрямую админу на номер +992000033414",
                                    fontSize = 11.sp,
                                    color = Color(0xFF2E7D32)
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                Button(
                                    onClick = {
                                        lastPlacedOrder?.let { sendWhatsappOrderNotification(it) }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhoneInTalk,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Отправить в WhatsApp (+992000033414)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            text = "Итого к оплате: ${String.format("%.2f", grandTotal)} TJS",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = BadgeRed
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Payment Methods Selection (Dushanbe City, Alif, Wallet)
                        Text(
                            text = "Выберите способ оплаты на карту админа (+992000033414):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val methods = listOf(
                            "Алиф Банк (+992000033414)",
                            "Душанбе Сити (+992000033414)",
                            "Ички Хамиён (Баланс: ${String.format("%.2f", walletBalance)} TJS)"
                        )

                        methods.forEach { method ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedPaymentMethod == method) BrandPrimary else Color.LightGray,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedPaymentMethod = method }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                RadioButton(
                                    selected = (selectedPaymentMethod == method),
                                    onClick = { selectedPaymentMethod = method },
                                    colors = RadioButtonDefaults.colors(selectedColor = BrandPrimary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = method,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Direct Auto-Pay Redirect Button
                        Button(
                            onClick = { openAutoPaymentApp(selectedPaymentMethod) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF101828)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Автоматический переход к оплате",
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Адрес доставки в Душанбе") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Номер телефона") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                if (checkoutSuccess) {
                    Button(
                        onClick = onCloseCheckoutDialog,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                    ) {
                        Text("Готово")
                    }
                } else {
                    Button(
                        onClick = {
                            val itemsSummary = cartItems.joinToString(", ") { "${it.title} x${it.cartQuantity}" }
                            onConfirmOrderWithDetails(
                                selectedPaymentMethod,
                                address,
                                phone,
                                grandTotal,
                                itemsSummary
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        modifier = Modifier.testTag("confirm_order_button")
                    ) {
                        Text("Перевести & Оформить")
                    }
                }
            },
            dismissButton = {
                if (!checkoutSuccess) {
                    TextButton(onClick = onCloseCheckoutDialog) {
                        Text("Отмена")
                    }
                }
            }
        )
    }
}

@Composable
private fun CartItemCard(
    item: ProductEntity,
    onQuantityChange: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.title,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${String.format("%.2f", item.price)} TJS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BadgeRed
                )
            }

            // Quantity Stepper Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFF2F4F7))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                IconButton(
                    onClick = { onQuantityChange(item.cartQuantity - 1) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (item.cartQuantity == 1) Icons.Default.DeleteOutline else Icons.Default.Remove,
                        contentDescription = "Уменьшить",
                        tint = if (item.cartQuantity == 1) BadgeRed else Color.DarkGray,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = item.cartQuantity.toString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                IconButton(
                    onClick = { onQuantityChange(item.cartQuantity + 1) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Увеличить",
                        tint = BrandPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SurfaceCardSummary(
    totalPrice: Double,
    deliveryFee: Double,
    grandTotal: Double,
    onCheckoutClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Товары:", color = Color.Gray, fontSize = 13.sp)
                Text(text = "${String.format("%.2f", totalPrice)} TJS", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Доставка:", color = Color.Gray, fontSize = 13.sp)
                Text(text = "${String.format("%.2f", deliveryFee)} TJS", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Итого:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    text = "${String.format("%.2f", grandTotal)} TJS",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = BadgeRed
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onCheckoutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("checkout_button"),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
            ) {
                Text(
                    text = "Оформить заказ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
