package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.BusinessSource
import com.example.domain.model.TransactionModel
import com.example.domain.model.TransactionType
import com.example.domain.util.CurrencyFormatter
import com.example.domain.util.DateUtils
import com.example.ui.HisabUiState
import com.example.ui.components.CategoryIconMapper
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LocalHisabColors

@Composable
fun HomeScreen(
    uiState: HisabUiState,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onOpenThemeSkins: () -> Unit,
    onOpenBusinessProfile: () -> Unit,
    onOpenStartingBalance: () -> Unit,
    onQuickAdd: (TransactionType) -> Unit,
    onQuickAddWithSource: (TransactionType, BusinessSource) -> Unit,
    onEditTransaction: (TransactionModel) -> Unit,
    onSeeAllTransactions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val hisabColors = LocalHisabColors.current
    val settings = uiState.settings
    val lang = settings.language
    val currency = settings.currency
    val dashboard = uiState.dashboard
    val recentTransactions = uiState.allTransactions.take(6)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Brand & Quick Controls
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenBusinessProfile)
                            .padding(end = 8.dp)
                            .testTag("home_business_profile_header")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = settings.businessName.ifBlank { strings.defaultBusinessTitle },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = strings.editBusinessName,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = DateUtils.formatFullDateHeader(
                                uiState.todayEpochDay,
                                uiState.todayEpochDay,
                                lang
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = onToggleLanguage,
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.testTag("home_language_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.Translate,
                                    contentDescription = strings.languageSetting,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (lang == AppLanguage.EN) "বাংলা" else "EN",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenThemeSkins,
                            modifier = Modifier.testTag("home_skin_picker_button")
                        ) {
                            Icon(
                                Icons.Default.Palette,
                                contentDescription = strings.themeSkinSetting,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = onCycleTheme,
                            modifier = Modifier.testTag("home_theme_toggle")
                        ) {
                            Icon(
                                Icons.Default.Brightness6,
                                contentDescription = strings.themeSetting,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Hero Current Balance Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(hisabColors.heroStart, hisabColors.heroEnd)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.endBalance,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Surface(
                                onClick = onOpenStartingBalance,
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier.testTag("edit_starting_balance_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = strings.editStartingBalance,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${strings.startingBalance}: ${
                                            CurrencyFormatter.formatMinor(dashboard.startingBalanceMinor, currency, lang)
                                        }",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Text(
                            text = CurrencyFormatter.formatMinor(dashboard.currentBalanceMinor, currency, lang),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = hisabColors.numericFont
                            ),
                            color = Color.White,
                            modifier = Modifier.testTag("dashboard_current_balance")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${strings.sinceDate} ${DateUtils.formatMediumDate(dashboard.startingDateEpochDay, lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            val isProfitHero = dashboard.netProfitLossMinor >= 0L
                            val netLabel = if (isProfitHero) strings.profitBadge else strings.lossBadge
                            val heroBadgeColor by animateColorAsState(
                                targetValue = if (isProfitHero) {
                                    Color.Black.copy(alpha = 0.22f)
                                } else {
                                    hisabColors.expense.copy(alpha = 0.78f)
                                },
                                animationSpec = tween(durationMillis = 350),
                                label = "heroBadgeColor"
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = heroBadgeColor
                            ) {
                                AnimatedContent(
                                    targetState = "$netLabel: ${
                                        CurrencyFormatter.formatMinor(
                                            dashboard.netProfitLossMinor,
                                            currency,
                                            lang,
                                            showPlusSign = true
                                        )
                                    }",
                                    transitionSpec = {
                                        fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                                    },
                                    label = "heroNetAnim"
                                ) { badgeText ->
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = hisabColors.numericFont
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // First-launch prompt if Starting Balance not explicitly set yet
            if (!settings.hasStartingBalanceConfigured) {
                item {
                    AnimatedVisibility(visible = true, enter = fadeIn()) {
                        Card(
                            onClick = onOpenStartingBalance,
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("setup_starting_balance_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.setStartingBalance,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = strings.startingBalanceHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Start Balance & End Balance Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        onClick = onOpenStartingBalance,
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, hisabColors.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_start_balance_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.startingBalance,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = CurrencyFormatter.formatMinor(dashboard.startingBalanceMinor, currency, lang),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = hisabColors.numericFont
                                ),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val endBalanceColor = if (dashboard.currentBalanceMinor < 0L) {
                        hisabColors.expense
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, hisabColors.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_end_balance_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.endBalance,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = CurrencyFormatter.formatMinor(dashboard.currentBalanceMinor, currency, lang),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = hisabColors.numericFont
                                ),
                                color = endBalanceColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Expense & Income Cards (ব্যয় এবং আয়)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = strings.totalExpense,
                        value = CurrencyFormatter.formatMinor(dashboard.totalExpenseMinor, currency, lang),
                        accentColor = hisabColors.expense,
                        containerColor = hisabColors.expenseContainer,
                        icon = Icons.Default.ArrowUpward,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_total_expense")
                    )
                    MetricCard(
                        title = strings.totalIncome,
                        value = CurrencyFormatter.formatMinor(dashboard.totalIncomeMinor, currency, lang),
                        accentColor = hisabColors.income,
                        containerColor = hisabColors.incomeContainer,
                        icon = Icons.Default.ArrowDownward,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_total_income")
                    )
                }
            }

            // Net Profit / Loss Result Card (- থাকলে লস)
            item {
                val isProfit = dashboard.netProfitLossMinor >= 0L
                val netColor by animateColorAsState(
                    targetValue = if (isProfit) hisabColors.income else hisabColors.expense,
                    animationSpec = tween(durationMillis = 350),
                    label = "netCardColor"
                )
                val netContainer by animateColorAsState(
                    targetValue = if (isProfit) hisabColors.incomeContainer else hisabColors.expenseContainer,
                    animationSpec = tween(durationMillis = 350),
                    label = "netCardBg"
                )
                val resultTitle = if (isProfit) strings.netProfit else strings.netLoss
                val resultBadge = if (isProfit) strings.profitBadge else strings.lossBadge
                val totalFlow = (dashboard.totalIncomeMinor + dashboard.totalExpenseMinor).coerceAtLeast(1L)
                val incomeShareTarget = if (dashboard.totalIncomeMinor == 0L && dashboard.totalExpenseMinor == 0L) {
                    0.5f
                } else {
                    (dashboard.totalIncomeMinor.toFloat() / totalFlow.toFloat()).coerceIn(0f, 1f)
                }
                val animatedIncomeShare by animateFloatAsState(
                    targetValue = incomeShareTarget,
                    animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
                    label = "incomeShareAnim"
                )

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = netContainer.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, netColor.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
                        .testTag("dashboard_net_profit_loss")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = resultTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = netColor
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = netColor
                                    ) {
                                        Text(
                                            text = resultBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = strings.balanceFlowFormula,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = CurrencyFormatter.formatMinor(
                                    dashboard.netProfitLossMinor,
                                    currency,
                                    lang,
                                    showPlusSign = true
                                ),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = hisabColors.numericFont
                                ),
                                color = netColor,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        LinearProgressIndicator(
                            progress = { animatedIncomeShare },
                            color = hisabColors.income,
                            trackColor = hisabColors.expense.copy(alpha = 0.35f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }

            // Service / Operator / MFS Profit & Loss Breakdown Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, hisabColors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_service_profit_loss_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.serviceProfitLossTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )

                        // One-tap BD SIM & MFS Quick Entry Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BusinessSource.entries.filter { it != BusinessSource.GENERAL }.forEach { src ->
                                val srcColor = Color(src.colorHex)
                                Surface(
                                    onClick = { onQuickAddWithSource(TransactionType.INCOME, src) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = srcColor.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, srcColor.copy(alpha = 0.3f)),
                                    modifier = Modifier.testTag("quick_source_${src.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(srcColor)
                                        )
                                        Text(
                                            text = "+ ${src.localizedName(lang)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        if (dashboard.sourceBreakdown.isEmpty()) {
                            Text(
                                text = strings.serviceProfitLossEmpty,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            dashboard.sourceBreakdown.forEachIndexed { idx, row ->
                                if (idx > 0) {
                                    HorizontalDivider(color = hisabColors.cardBorder.copy(alpha = 0.6f))
                                }
                                val isProfit = row.netProfitLossMinor >= 0L
                                val netColor = if (isProfit) hisabColors.income else hisabColors.expense
                                val netContainer = if (isProfit) hisabColors.incomeContainer else hisabColors.expenseContainer
                                val srcColor = Color(row.source.colorHex)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onQuickAddWithSource(TransactionType.INCOME, row.source) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(srcColor)
                                        )
                                        Column {
                                            Text(
                                                text = row.source.localizedName(lang),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "+${CurrencyFormatter.formatMinor(row.incomeMinor, currency, lang)}  •  -${CurrencyFormatter.formatMinor(row.expenseMinor, currency, lang)}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = hisabColors.numericFont),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = netContainer
                                    ) {
                                        Text(
                                            text = "${if (isProfit) strings.profitBadge else strings.lossBadge} ${
                                                CurrencyFormatter.formatMinor(
                                                    row.netProfitLossMinor,
                                                    currency,
                                                    lang,
                                                    showPlusSign = true
                                                )
                                            }",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                            color = netColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Business Counter & Payment Channels Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, hisabColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.businessCounterTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.cashInDrawer,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = CurrencyFormatter.formatMinor(dashboard.cashBalanceMinor, currency, lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = hisabColors.numericFont),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.mobileAndBank,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = CurrencyFormatter.formatMinor(dashboard.digitalBankBalanceMinor, currency, lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = hisabColors.numericFont),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (dashboard.dueReceivableMinor > 0L || dashboard.duePayableMinor > 0L) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.dueReceivable,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = CurrencyFormatter.formatMinor(dashboard.dueReceivableMinor, currency, lang),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = hisabColors.numericFont),
                                        color = hisabColors.income,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.duePayable,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = CurrencyFormatter.formatMinor(dashboard.duePayableMinor, currency, lang),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = hisabColors.numericFont),
                                        color = hisabColors.expense,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Today's Activity & Quick Action Buttons
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, hisabColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.todaySummary,
                                style = MaterialTheme.typography.titleMedium
                            )
                            val todayIsProfit = dashboard.todayNetMinor >= 0L
                            val todayNetColor = if (todayIsProfit) hisabColors.income else hisabColors.expense
                            val todayStatusLabel = if (todayIsProfit) strings.todayProfit else strings.todayLoss
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (todayIsProfit) hisabColors.incomeContainer else hisabColors.expenseContainer
                            ) {
                                Text(
                                    text = "$todayStatusLabel: ${
                                        CurrencyFormatter.formatMinor(
                                            dashboard.todayNetMinor,
                                            currency,
                                            lang,
                                            showPlusSign = true
                                        )
                                    }",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = hisabColors.numericFont
                                    ),
                                    color = todayNetColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = strings.expense,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = CurrencyFormatter.formatMinor(dashboard.todayExpenseMinor, currency, lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = hisabColors.numericFont),
                                    color = hisabColors.expense,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = strings.income,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = CurrencyFormatter.formatMinor(dashboard.todayIncomeMinor, currency, lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = hisabColors.numericFont),
                                    color = hisabColors.income,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onQuickAdd(TransactionType.INCOME) },
                                colors = ButtonDefaults.buttonColors(containerColor = hisabColors.income),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("quick_add_income_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.income, color = Color.White)
                            }
                            Button(
                                onClick = { onQuickAdd(TransactionType.EXPENSE) },
                                colors = ButtonDefaults.buttonColors(containerColor = hisabColors.expense),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("quick_add_expense_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.expense, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Recent Transactions Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.recentTransactions,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (uiState.allTransactions.isNotEmpty()) {
                        TextButton(onClick = onSeeAllTransactions) {
                            Text(strings.seeAll)
                        }
                    }
                }
            }

            if (recentTransactions.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, hisabColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = strings.noTransactionsTitle,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = strings.noTransactionsSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            FilledTonalButton(onClick = { onQuickAdd(TransactionType.EXPENSE) }) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.addFirstTransaction)
                            }
                        }
                    }
                }
            } else {
                items(recentTransactions, key = { it.id }) { tx ->
                    TransactionRowCard(
                        tx = tx,
                        currency = currency,
                        language = lang,
                        onClick = { onEditTransaction(tx) }
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    accentColor: Color,
    containerColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    val hisabColors = LocalHisabColors.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, hisabColors.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = hisabColors.numericFont),
                color = accentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TransactionRowCard(
    tx: TransactionModel,
    currency: com.example.domain.model.CurrencyOption,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hisabColors = LocalHisabColors.current
    val isIncome = tx.type == TransactionType.INCOME
    val amountColor = if (isIncome) hisabColors.income else hisabColors.expense
    val catColor = Color(tx.categoryColorHex)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, hisabColors.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("transaction_row_${tx.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(catColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = CategoryIconMapper.iconFor(tx.categoryIconKey),
                    contentDescription = tx.localizedCategoryName(language),
                    tint = catColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tx.localizedCategoryName(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(tx.businessSource.colorHex).copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = tx.businessSource.localizedName(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(tx.businessSource.colorHex),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                val subtitleParts = buildList {
                    if (tx.partyName.isNotBlank()) add(tx.partyName)
                    if (tx.note.isNotBlank()) add(tx.note)
                    add(tx.paymentMethod.localizedName(language))
                    add(DateUtils.formatShortDate(tx.dateEpochDay, language))
                    if (tx.timeMinutes != null) add(DateUtils.formatTime(tx.timeMinutes, language))
                }
                Text(
                    text = subtitleParts.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (tx.tags.isNotEmpty()) {
                    Text(
                        text = tx.tags.joinToString(" ") { "#$it" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isIncome) "+" else "-"}${
                        CurrencyFormatter.formatMinor(tx.amountMinor, currency, language)
                    }",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = hisabColors.numericFont),
                    color = amountColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
