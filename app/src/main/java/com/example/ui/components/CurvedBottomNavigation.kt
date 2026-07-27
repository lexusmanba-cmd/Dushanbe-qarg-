package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandPrimary
import com.example.ui.viewmodel.MainTab

data class BottomNavItem(
    val tab: MainTab,
    val title: String,
    val icon: ImageVector,
    val badgeText: String? = null
)

@Composable
fun CurvedBottomNavigation(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    cartItemCount: Int = 0
) {
    val items = listOf(
        BottomNavItem(MainTab.HOME, "Главная", Icons.Default.Home),
        BottomNavItem(MainTab.GLOBAL, "Global", Icons.Default.Language, badgeText = "NEW"),
        BottomNavItem(
            MainTab.CART,
            "Корзина",
            Icons.Default.ShoppingBag,
            badgeText = if (cartItemCount > 0) cartItemCount.toString() else null
        ),
        BottomNavItem(MainTab.FAVORITES, "Избранное", Icons.Default.Favorite),
        BottomNavItem(MainTab.PROFILE, "Профиль", Icons.Default.Person)
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = selectedTab == item.tab

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onTabSelected(item.tab) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .testTag("tab_${item.tab.name.lowercase()}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 42.dp else 32.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) BrandPrimary else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = if (isSelected) Color.White else Color(0xFF64748B),
                                modifier = Modifier.size(if (isSelected) 22.dp else 20.dp)
                            )
                        }

                        // Badge Counter / Tag
                        if (!item.badgeText.isNullOrEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BadgeRed)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = item.badgeText,
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = item.title,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) BrandPrimary else Color(0xFF64748B)
                    )
                }
            }
        }
    }
}
