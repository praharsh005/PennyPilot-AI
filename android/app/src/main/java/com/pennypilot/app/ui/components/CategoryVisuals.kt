package com.pennypilot.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pennypilot.app.ui.theme.PennyTheme

/** A stable, readable icon for a transaction category. */
fun categoryIcon(category: String): ImageVector {
    val key = category.lowercase()
    return when {
        key.contains("food") || key.contains("dining") -> Icons.Filled.Restaurant
        key.contains("grocer") -> Icons.Filled.LocalGroceryStore
        key.contains("transport") || key.contains("commut") -> Icons.Filled.DirectionsCar
        key.contains("util") -> Icons.Filled.Bolt
        key.contains("rent") || key.contains("housing") -> Icons.Filled.Home
        key.contains("entertain") -> Icons.Filled.Movie
        key.contains("shop") -> Icons.Filled.ShoppingBag
        key.contains("health") || key.contains("medical") -> Icons.Filled.LocalHospital
        key.contains("education") || key.contains("school") -> Icons.Filled.School
        key.contains("salary") || key.contains("income") || key.contains("cash") -> Icons.Filled.Payments
        key.contains("invest") -> Icons.AutoMirrored.Filled.TrendingUp
        key.contains("travel") -> Icons.Filled.Flight
        key.contains("bill") || key.contains("recurring") || key.contains("emi") -> Icons.AutoMirrored.Filled.ReceiptLong
        key.contains("transfer") -> Icons.Filled.SwapHoriz
        key.contains("tax") -> Icons.Filled.AccountBalance
        key.contains("fee") || key.contains("charge") -> Icons.Filled.Percent
        else -> Icons.AutoMirrored.Filled.HelpOutline
    }
}

/** Deterministic tint drawn from the theme chart palette. */
@Composable
fun categoryTint(category: String): Color {
    val palette = PennyTheme.colors.chartPalette
    if (palette.isEmpty()) return Color.Gray
    val index = (category.hashCode() and Int.MAX_VALUE) % palette.size
    return palette[index]
}

/** Rounded-square avatar that gives each category a recognisable identity. */
@Composable
fun CategoryAvatar(
    category: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    val tint = categoryTint(category)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = categoryIcon(category),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}
