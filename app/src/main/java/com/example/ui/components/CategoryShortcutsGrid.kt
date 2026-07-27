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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandPrimary

data class ShortcutItem(
    val title: String,
    val icon: ImageVector,
    val iconBgColor: Color,
    val categoryName: String
)

@Composable
fun CategoryShortcutsGrid(
    onCategoryClick: (String) -> Unit
) {
    val itemsRow1 = listOf(
        ShortcutItem("Dushanbe Global", Icons.Default.Language, Color(0xFFFF9500), "Dushanbe Global"),
        ShortcutItem("Продукты питания", Icons.Default.ShoppingBag, Color(0xFF34C759), "Продукты"),
        ShortcutItem("Электроника", Icons.Default.Smartphone, Color(0xFF007AFF), "Электроника")
    )

    val itemsRow2 = listOf(
        ShortcutItem("Одежда & Обувь", Icons.Default.Work, Color(0xFFAF52DE), "Одежда"),
        ShortcutItem("Все для дома", Icons.Default.HomeWork, Color(0xFFFF2D55), "Дом"),
        ShortcutItem("Все рубрики", Icons.Default.GridView, Color(0xFF5856D6), "Для вас")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsRow1.forEach { item ->
                ShortcutCard(
                    item = item,
                    modifier = Modifier.weight(1f),
                    onClick = { onCategoryClick(item.categoryName) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsRow2.forEach { item ->
                ShortcutCard(
                    item = item,
                    modifier = Modifier.weight(1f),
                    onClick = { onCategoryClick(item.categoryName) }
                )
            }
        }
    }
}

@Composable
private fun ShortcutCard(
    item: ShortcutItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 12.dp)
            .testTag("shortcut_${item.title}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(item.iconBgColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = item.iconBgColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1D2939),
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
