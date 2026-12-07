package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.BusinessSource
import com.example.domain.model.CurrencyOption
import com.example.domain.model.DailyLedgerEntry
import com.example.domain.model.DateFilterPreset
import com.example.domain.model.PaymentMethod
import com.example.domain.model.TransactionModel
import com.example.domain.model.TransactionType
import com.example.domain.util.CurrencyFormatter
import com.example.domain.util.DateUtils
import com.example.ui.HisabUiState
import com.example.ui.components.CategoryIconMapper
import com.example.ui.components.HisabDatePickerDialog
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LocalHisabColors

@Composable
fun TransactionsScreen(
    uiState: HisabUiState,
    onSearchChange: (String) -> Unit,
    onDatePresetChange: (DateFilterPreset) -> Unit,
    onCustomDateSelected: (Long) -> Unit,
    onTypeFilterChange: (TransactionType?) -> Unit,
    onCategoryFilterChange: (Long?) -> Unit,
    onTagFilterChange: (String?) -> Unit,
    onPaymentMethodFilterChange: (PaymentMethod?) -> Unit,
    onBusinessSourceFilterChange: (BusinessSource?) -> Unit,
    onEditTransaction: (TransactionModel) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val hisabColors = LocalHisabColors.current
    val settings = uiState.settings
    val lang = settings.language
    val currency = settings.currency

    var showDailyLedger by remember { mutableStateOf(false) }
    var showCustomDatePicker by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var tagMenuExpanded by remember { mutableStateOf(false) }
    var paymentMenuExpanded by remember { mutableStateOf(false) }
    var sourceMenuExpanded by remember { mutableStateOf(false) }
    var pendingDeleteTx by remember { mutableStateOf<TransactionModel?>(null) }

    if (showCustomDatePicker) {
        HisabDatePickerDialog(
            initialEpochDay = uiState.txFilters.customDateEpochDay,
            onDismiss = { showCustomDatePicker = false },
            onDateSelected = onCustomDateSelected
        )
    }

    pendingDeleteTx?.let { txToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteTx = null },
            title = { Text(strings.deleteConfirmTitle) },
            text = { Text(strings.deleteConfirmMessage) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTransaction(txToDelete.id)
                        pendingDeleteTx = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = hisabColors.expense)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteTx = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Segmented Switch: Transactions History | Daily Ledger
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(false to strings.historyTab, true to strings.dailyLedgerTab).forEach { (isLedger, label) ->
                    val selected = showDailyLedger == isLedger
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { showDailyLedger = isLedger }
                            .testTag(if (isLedger) "tab_daily_ledger" else "tab_transaction_history"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (showDailyLedger) {
                DailyLedgerList(
                    entries = uiState.dailyLedger,
                    currency = currency,
                    language = lang
                )
            } else {
                // Search & Filters
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.txFilters.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text(strings.searchHint) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (uiState.txFilters.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = strings.cancel)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("transaction_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = listOf(
                            DateFilterPreset.ALL to strings.filterAll,
                            DateFilterPreset.TODAY to strings.filterToday,
                            DateFilterPreset.YESTERDAY to strings.filterYesterday,
                            DateFilterPreset.THIS_WEEK to strings.filterThisWeek,
                            DateFilterPreset.THIS_MONTH to strings.filterThisMonth
                        )
                        presets.forEach { (preset, label) ->
                            FilterChip(
                                selected = uiState.txFilters.datePreset == preset,
                                onClick = { onDatePresetChange(preset) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("filter_date_${preset.name.lowercase()}")
                            )
                        }
                        FilterChip(
                            selected = uiState.txFilters.datePreset == DateFilterPreset.CUSTOM_DATE,
                            onClick = { showCustomDatePicker = true },
                            leadingIcon = {
                                Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text(
                                    if (uiState.txFilters.datePreset == DateFilterPreset.CUSTOM_DATE) {
                                        DateUtils.formatShortDate(uiState.txFilters.customDateEpochDay, lang)
                                    } else strings.filterCustomDate
                                )
                            },
                            modifier = Modifier.testTag("filter_date_custom")
                        )
                    }

                    // Type, Category & Tag Filter Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = uiState.txFilters.typeFilter == null,
                            onClick = { onTypeFilterChange(null) },
                            label = { Text(strings.filterAllTypes) }
                        )
                        FilterChip(
                            selected = uiState.txFilters.typeFilter == TransactionType.INCOME,
                            onClick = {
                                onTypeFilterChange(
                                    if (uiState.txFilters.typeFilter == TransactionType.INCOME) null else TransactionType.INCOME
                                )
                            },
                            label = { Text(strings.income) }
                        )
                        FilterChip(
                            selected = uiState.txFilters.typeFilter == TransactionType.EXPENSE,
                            onClick = {
                                onTypeFilterChange(
                                    if (uiState.txFilters.typeFilter == TransactionType.EXPENSE) null else TransactionType.EXPENSE
                                )
                            },
                            label = { Text(strings.expense) }
                        )

                        Box {
                            val activeCat = uiState.categories.firstOrNull { it.id == uiState.txFilters.categoryIdFilter }
                            Surface(
                                onClick = { categoryMenuExpanded = true },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = activeCat?.localizedName(lang) ?: strings.allCategories,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                            DropdownMenu(
                                expanded = categoryMenuExpanded,
                                onDismissRequest = { categoryMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.allCategories) },
                                    onClick = {
                                        onCategoryFilterChange(null)
                                        categoryMenuExpanded = false
                                    }
                                )
                                uiState.categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat.localizedName(lang)) },
                                        onClick = {
                                            onCategoryFilterChange(cat.id)
                                            categoryMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Box {
                            val activeTag = uiState.txFilters.tagFilter
                            Surface(
                                onClick = { tagMenuExpanded = true },
                                shape = RoundedCornerShape(10.dp),
                                color = if (activeTag != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.testTag("filter_tag_dropdown")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (activeTag != null) "#$activeTag" else strings.allTags,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (activeTag != null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                            DropdownMenu(
                                expanded = tagMenuExpanded,
                                onDismissRequest = { tagMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.allTags) },
                                    onClick = {
                                        onTagFilterChange(null)
                                        tagMenuExpanded = false
                                    }
                                )
                                uiState.availableTags.forEach { tag ->
                                    DropdownMenuItem(
                                        text = { Text("#$tag") },
                                        onClick = {
                                            onTagFilterChange(tag)
                                            tagMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Box {
                            val activeMethod = uiState.txFilters.paymentMethodFilter
                            Surface(
                                onClick = { paymentMenuExpanded = true },
                                shape = RoundedCornerShape(10.dp),
                                color = if (activeMethod != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.testTag("filter_payment_dropdown")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = activeMethod?.localizedName(lang) ?: strings.allPaymentMethods,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (activeMethod != null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                            DropdownMenu(
                                expanded = paymentMenuExpanded,
                                onDismissRequest = { paymentMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.allPaymentMethods) },
                                    onClick = {
                                        onPaymentMethodFilterChange(null)
                                        paymentMenuExpanded = false
                                    }
                                )
                                PaymentMethod.entries.forEach { method ->
                                    DropdownMenuItem(
                                        text = { Text(method.localizedName(lang)) },
                                        onClick = {
                                            onPaymentMethodFilterChange(method)
                                            paymentMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        Box {
                            val activeSource = uiState.txFilters.businessSourceFilter
                            Surface(
                                onClick = { sourceMenuExpanded = true },
                                shape = RoundedCornerShape(10.dp),
                                color = if (activeSource != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.testTag("filter_source_dropdown")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = activeSource?.localizedName(lang) ?: strings.allBusinessSources,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (activeSource != null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                            DropdownMenu(
                                expanded = sourceMenuExpanded,
                                onDismissRequest = { sourceMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.allBusinessSources) },
                                    onClick = {
                                        onBusinessSourceFilterChange(null)
                                        sourceMenuExpanded = false
                                    }
                                )
                                BusinessSource.entries.forEach { src ->
                                    DropdownMenuItem(
                                        text = { Text(src.localizedName(lang)) },
                                        onClick = {
                                            onBusinessSourceFilterChange(src)
                                            sourceMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Filtered Period Summary Strip (Expense | Income | Profit/Loss)
                    val filteredNet = uiState.filteredIncomeMinor - uiState.filteredExpenseMinor
                    val filteredIsProfit = filteredNet >= 0L
                    val filteredNetColor = if (filteredIsProfit) hisabColors.income else hisabColors.expense
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, hisabColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${strings.expense}: -${CurrencyFormatter.formatMinor(uiState.filteredExpenseMinor, currency, lang)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                color = hisabColors.expense
                            )
                            Text(
                                text = "${strings.income}: +${CurrencyFormatter.formatMinor(uiState.filteredIncomeMinor, currency, lang)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                color = hisabColors.income
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (filteredIsProfit) hisabColors.incomeContainer else hisabColors.expenseContainer
                            ) {
                                Text(
                                    text = "${if (filteredIsProfit) strings.profitBadge else strings.lossBadge}: ${
                                        CurrencyFormatter.formatMinor(filteredNet, currency, lang, showPlusSign = true)
                                    }",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                    color = filteredNetColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.filteredGroups.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, hisabColors.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = strings.noMatchingTransactions,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp)
                                )
                            }
                        }
                    } else {
                        uiState.filteredGroups.forEach { group ->
                            item(key = "header_${group.dateEpochDay}") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp, bottom = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = DateUtils.formatFullDateHeader(group.dateEpochDay, uiState.todayEpochDay, lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        if (group.incomeTotalMinor > 0L) {
                                            Text(
                                                text = "+${CurrencyFormatter.formatMinor(group.incomeTotalMinor, currency, lang)}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                                color = hisabColors.income
                                            )
                                        }
                                        if (group.expenseTotalMinor > 0L) {
                                            Text(
                                                text = "-${CurrencyFormatter.formatMinor(group.expenseTotalMinor, currency, lang)}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                                color = hisabColors.expense
                                            )
                                        }
                                    }
                                }
                            }

                            items(group.transactions, key = { it.id }) { tx ->
                                val isIncome = tx.type == TransactionType.INCOME
                                val amountColor = if (isIncome) hisabColors.income else hisabColors.expense
                                val catColor = Color(tx.categoryColorHex)
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, hisabColors.cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onEditTransaction(tx) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(catColor.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = CategoryIconMapper.iconFor(tx.categoryIconKey),
                                                contentDescription = null,
                                                tint = catColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = tx.localizedCategoryName(lang),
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
                                                        text = tx.businessSource.localizedName(lang),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(tx.businessSource.colorHex),
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (isIncome) hisabColors.incomeContainer else hisabColors.expenseContainer
                                                ) {
                                                    Text(
                                                        text = if (isIncome) strings.income else strings.expense,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = amountColor,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            val noteLine = buildList {
                                                add(tx.paymentMethod.localizedName(lang))
                                                if (tx.partyName.isNotBlank()) add(tx.partyName)
                                                if (tx.note.isNotBlank()) add(tx.note)
                                                if (tx.timeMinutes != null) add(DateUtils.formatTime(tx.timeMinutes, lang))
                                            }.joinToString(" • ")
                                            if (noteLine.isNotEmpty()) {
                                                Text(
                                                    text = noteLine,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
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
                                        Text(
                                            text = "${if (isIncome) "+" else "-"}${
                                                CurrencyFormatter.formatMinor(tx.amountMinor, currency, lang)
                                            }",
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = hisabColors.numericFont),
                                            color = amountColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(
                                            onClick = { pendingDeleteTx = tx },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.DeleteOutline,
                                                contentDescription = strings.deleteTransaction,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun DailyLedgerList(
    entries: List<DailyLedgerEntry>,
    currency: CurrencyOption,
    language: AppLanguage
) {
    val strings = LocalStrings.current
    val hisabColors = LocalHisabColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.ledgerFormulaNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Table Header Row (Date | Expense | Income | Profit/Loss)
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.ledgerDateCol,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1.05f)
                    )
                    Text(
                        text = strings.ledgerExpenseCol,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = hisabColors.expense,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.95f)
                    )
                    Text(
                        text = strings.ledgerIncomeCol,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = hisabColors.income,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.95f)
                    )
                    Text(
                        text = strings.ledgerNetCol,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1.15f)
                    )
                }
            }
        }

        items(entries, key = { it.dateEpochDay }) { entry ->
            val isDayProfit = entry.netMinor >= 0L
            val netColor = if (isDayProfit) hisabColors.income else hisabColors.expense
            val netContainer = if (isDayProfit) hisabColors.incomeContainer else hisabColors.expenseContainer
            val statusLabel = if (isDayProfit) strings.profitBadge else strings.lossBadge
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, hisabColors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ledger_row_${entry.dateEpochDay}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Top Row: Start Balance -> End Balance
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${strings.openingBalance}: ${
                                    CurrencyFormatter.formatMinor(entry.openingBalanceMinor, currency, language)
                                }",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${strings.closingBalance}: ${
                                    CurrencyFormatter.formatMinor(entry.closingBalanceMinor, currency, language)
                                }",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                fontWeight = FontWeight.Bold,
                                color = if (entry.closingBalanceMinor < 0L) hisabColors.expense else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Bottom Row: Date | Expense | Income | Profit / Loss (- = Loss)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.05f)) {
                            Text(
                                text = DateUtils.formatShortDate(entry.dateEpochDay, language),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (entry.isStartingDate) {
                                Text(
                                    text = strings.startDateBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(
                            text = CurrencyFormatter.formatSignedNoSymbol(entry.expenseMinor, language, showPlusSign = false),
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = hisabColors.numericFont),
                            color = hisabColors.expense,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.95f)
                        )
                        Text(
                            text = CurrencyFormatter.formatSignedNoSymbol(entry.incomeMinor, language, showPlusSign = false),
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = hisabColors.numericFont),
                            color = hisabColors.income,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.95f)
                        )
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.weight(1.15f)
                        ) {
                            Text(
                                text = CurrencyFormatter.formatSignedNoSymbol(entry.netMinor, language, showPlusSign = true),
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = hisabColors.numericFont),
                                color = netColor,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = netContainer
                            ) {
                                Text(
                                    text = statusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = netColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
