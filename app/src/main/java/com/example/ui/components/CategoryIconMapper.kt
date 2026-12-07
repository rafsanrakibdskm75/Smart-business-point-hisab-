package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryIconMapper {
    val availableIcons: List<Pair<String, ImageVector>> = listOf(
        "work" to Icons.Default.Work,
        "storefront" to Icons.Default.Storefront,
        "laptop" to Icons.Default.Laptop,
        "trending_up" to Icons.AutoMirrored.Filled.TrendingUp,
        "card_giftcard" to Icons.Default.CardGiftcard,
        "payments" to Icons.Default.Payments,
        "restaurant" to Icons.Default.Restaurant,
        "directions_bus" to Icons.Default.DirectionsBus,
        "home" to Icons.Default.Home,
        "receipt_long" to Icons.Default.ReceiptLong,
        "shopping_bag" to Icons.Default.ShoppingBag,
        "medical_services" to Icons.Default.MedicalServices,
        "school" to Icons.Default.School,
        "family_restroom" to Icons.Default.FamilyRestroom,
        "wallet" to Icons.Default.AccountBalanceWallet,
        "category" to Icons.Default.Category
    )

    val availableColors: List<Long> = listOf(
        0xFF059669L,
        0xFF0D9488L,
        0xFF0284C7L,
        0xFF2563EBL,
        0xFF4F46E5L,
        0xFF7C3AEDL,
        0xFFDB2777L,
        0xFFDC2626L,
        0xFFEA580CL,
        0xFFD97706L,
        0xFF64748BL
    )

    fun iconFor(key: String): ImageVector =
        availableIcons.firstOrNull { it.first == key }?.second ?: Icons.Default.Category
}
