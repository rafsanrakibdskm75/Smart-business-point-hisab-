package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.i18n.HisabStrings

const val ROUTE_HOME = "home"
const val ROUTE_TRANSACTIONS = "transactions"
const val ROUTE_REPORTS = "reports"
const val ROUTE_SETTINGS = "settings"

/**
 * Modular Destination Descriptor.
 *
 * Developers can add new top-level screens or features to Hisab by defining a [HisabDestination]
 * here and registering its composable route inside [com.example.ui.HisabApp].
 */
data class HisabDestination(
    val route: String,
    val testTag: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val labelProvider: (HisabStrings) -> String
)

object HisabFeatureRegistry {
    val destinations: List<HisabDestination> = listOf(
        HisabDestination(
            route = ROUTE_HOME,
            testTag = "nav_home",
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            labelProvider = { it.navHome }
        ),
        HisabDestination(
            route = ROUTE_TRANSACTIONS,
            testTag = "nav_transactions",
            selectedIcon = Icons.Filled.ReceiptLong,
            unselectedIcon = Icons.Outlined.ReceiptLong,
            labelProvider = { it.navTransactions }
        ),
        HisabDestination(
            route = ROUTE_REPORTS,
            testTag = "nav_reports",
            selectedIcon = Icons.Filled.BarChart,
            unselectedIcon = Icons.Outlined.BarChart,
            labelProvider = { it.navReports }
        ),
        HisabDestination(
            route = ROUTE_SETTINGS,
            testTag = "nav_settings",
            selectedIcon = Icons.Filled.Settings,
            unselectedIcon = Icons.Outlined.Settings,
            labelProvider = { it.navSettings }
        )
    )

    val defaultPresetTags: List<String> = listOf(
        "Recharge",
        "Commission",
        "bKash",
        "Nagad",
        "GP",
        "Robi",
        "Banglalink",
        "Due",
        "Loss",
        "Cash"
    )
}
