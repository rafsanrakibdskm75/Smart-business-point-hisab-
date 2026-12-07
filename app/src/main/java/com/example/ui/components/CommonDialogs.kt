package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeSkin
import com.example.domain.model.BusinessSource
import com.example.domain.model.CategoryModel
import com.example.domain.model.CurrencyOption
import com.example.domain.model.PaymentMethod
import com.example.domain.model.TransactionModel
import com.example.domain.model.TransactionType
import com.example.domain.util.CurrencyFormatter
import com.example.domain.util.DateUtils
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.HisabSkinRegistry
import com.example.ui.theme.LocalHisabColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HisabDatePickerDialog(
    initialEpochDay: Long,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val strings = LocalStrings.current
    val state = rememberDatePickerState(
        initialSelectedDateMillis = DateUtils.epochDayToUtcMillis(initialEpochDay)
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = state.selectedDateMillis
                    if (millis != null) {
                        onDateSelected(DateUtils.utcMillisToEpochDay(millis))
                    }
                    onDismiss()
                },
                modifier = Modifier.testTag("date_picker_confirm")
            ) {
                Text(strings.ok)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HisabTimePickerDialog(
    initialTimeMinutes: Int?,
    onDismiss: () -> Unit,
    onTimeSelected: (Int) -> Unit
) {
    val strings = LocalStrings.current
    val initHour = (initialTimeMinutes ?: DateUtils.currentTimeMinutes()) / 60
    val initMin = (initialTimeMinutes ?: DateUtils.currentTimeMinutes()) % 60
    val state = rememberTimePickerState(
        initialHour = initHour,
        initialMinute = initMin,
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.selectTime) },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(state = state)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onTimeSelected(state.hour * 60 + state.minute)
                    onDismiss()
                }
            ) {
                Text(strings.ok)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun ThemeSkinPickerDialog(
    activeSkin: AppThemeSkin,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSelectSkin: (AppThemeSkin) -> Unit
) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.themeSkinSetting) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HisabSkinRegistry.skins.forEach { spec ->
                    val selected = spec.skin == activeSkin
                    Surface(
                        onClick = {
                            onSelectSkin(spec.skin)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) spec.previewPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) spec.previewPrimary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("skin_option_${spec.skin.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(spec.previewPrimary)
                                            .border(1.5.dp, Color.White, CircleShape)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(spec.previewAccent)
                                            .border(1.5.dp, Color.White, CircleShape)
                                    )
                                }
                                Text(
                                    text = spec.skin.localizedName(language),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                            if (selected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = spec.previewPrimary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun BusinessProfileDialog(
    initialBusinessName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val strings = LocalStrings.current
    var name by remember { mutableStateOf(initialBusinessName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editBusinessName) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(strings.businessNameLabel) },
                placeholder = { Text(strings.businessNamePlaceholder) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("business_name_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim()) },
                modifier = Modifier.testTag("business_name_save_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun StartingBalanceDialog(
    initialBalanceMinor: Long,
    initialDateEpochDay: Long,
    currency: CurrencyOption,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (Long, Long) -> Unit
) {
    val strings = LocalStrings.current
    var amountText by remember {
        mutableStateOf(
            if (initialBalanceMinor == 0L) "" else CurrencyFormatter.minorToEditableString(initialBalanceMinor)
        )
    }
    var selectedDate by remember { mutableLongStateOf(initialDateEpochDay) }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    if (showDatePicker) {
        HisabDatePickerDialog(
            initialEpochDay = selectedDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { selectedDate = it }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editStartingBalance) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = strings.startingBalanceHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMsg = null
                    },
                    label = { Text("${strings.startingBalance} (${currency.symbol})") },
                    placeholder = { Text("0.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = errorMsg != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("starting_balance_input")
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("starting_date_button")
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.startingDateLabel}: ${DateUtils.formatMediumDate(selectedDate, language)}")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = if (amountText.isBlank()) 0L else CurrencyFormatter.parseAmountToMinor(amountText)
                    if (parsed == null || parsed < 0L) {
                        errorMsg = strings.invalidStartingBalance
                    } else {
                        onSave(parsed, selectedDate)
                    }
                },
                modifier = Modifier.testTag("starting_balance_save_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCustomCategoryDialog(
    initialType: TransactionType,
    onDismiss: () -> Unit,
    onSave: (nameEn: String, nameBn: String, type: TransactionType, iconKey: String, colorHex: Long) -> Unit
) {
    val strings = LocalStrings.current
    var nameEn by remember { mutableStateOf("") }
    var nameBn by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(initialType) }
    var selectedIcon by remember { mutableStateOf(CategoryIconMapper.availableIcons.first().first) }
    var selectedColor by remember { mutableLongStateOf(CategoryIconMapper.availableColors.first()) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addCustomCategory) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == TransactionType.INCOME,
                        onClick = { type = TransactionType.INCOME },
                        label = { Text(strings.income) }
                    )
                    FilterChip(
                        selected = type == TransactionType.EXPENSE,
                        onClick = { type = TransactionType.EXPENSE },
                        label = { Text(strings.expense) }
                    )
                }
                OutlinedTextField(
                    value = nameEn,
                    onValueChange = {
                        nameEn = it
                        showError = false
                    },
                    label = { Text(strings.categoryNameEn) },
                    singleLine = true,
                    isError = showError,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nameBn,
                    onValueChange = { nameBn = it },
                    label = { Text(strings.categoryNameBn) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(strings.chooseColor, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryIconMapper.availableColors.forEach { hex ->
                        val selected = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (selected) 3.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
                Text(strings.chooseIcon, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryIconMapper.availableIcons.forEach { (key, icon) ->
                        val selected = selectedIcon == key
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) Color(selectedColor).copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 0.dp,
                                    color = if (selected) Color(selectedColor) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedIcon = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = key,
                                tint = if (selected) Color(selectedColor) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (nameEn.isBlank()) {
                    showError = true
                } else {
                    onSave(nameEn.trim(), nameBn.trim(), type, selectedIcon, selectedColor)
                }
            }) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionSheet(
    editingTransaction: TransactionModel?,
    initialType: TransactionType,
    initialBusinessSource: BusinessSource = BusinessSource.GENERAL,
    todayEpochDay: Long,
    categories: List<CategoryModel>,
    availableTags: List<String>,
    currency: CurrencyOption,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (
        editingId: Long?,
        type: TransactionType,
        amountMinor: Long,
        categoryId: Long,
        note: String,
        partyName: String,
        paymentMethod: PaymentMethod,
        businessSource: BusinessSource,
        tags: List<String>,
        dateEpochDay: Long,
        timeMinutes: Int?
    ) -> Unit,
    onDelete: ((Long) -> Unit)?,
    onAddCustomCategory: (nameEn: String, nameBn: String, type: TransactionType, iconKey: String, colorHex: Long, onCreated: (Long) -> Unit) -> Unit
) {
    val strings = LocalStrings.current
    val hisabColors = LocalHisabColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var type by remember(editingTransaction, initialType) {
        mutableStateOf(editingTransaction?.type ?: initialType)
    }
    var amountText by remember(editingTransaction) {
        mutableStateOf(
            editingTransaction?.let { CurrencyFormatter.minorToEditableString(it.amountMinor) } ?: ""
        )
    }
    var selectedDate by remember(editingTransaction, todayEpochDay) {
        mutableLongStateOf(editingTransaction?.dateEpochDay ?: todayEpochDay)
    }
    var selectedTimeMinutes by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.timeMinutes)
    }
    var noteText by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.note ?: "")
    }
    var partyNameText by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.partyName ?: "")
    }
    var selectedPaymentMethod by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.paymentMethod ?: PaymentMethod.CASH)
    }
    var selectedBusinessSource by remember(editingTransaction, initialBusinessSource) {
        mutableStateOf(editingTransaction?.businessSource ?: initialBusinessSource)
    }
    var selectedTags by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.tags ?: emptyList())
    }
    var newTagInput by remember { mutableStateOf("") }

    val filteredCategories = remember(categories, type) {
        categories.filter { it.type == type }
    }
    var selectedCategoryId by remember(editingTransaction, type) {
        mutableStateOf(
            editingTransaction?.takeIf { it.type == type }?.categoryId
                ?: filteredCategories.firstOrNull()?.id
        )
    }

    LaunchedEffect(filteredCategories, type) {
        if (filteredCategories.none { it.id == selectedCategoryId }) {
            selectedCategoryId = filteredCategories.firstOrNull()?.id
        }
    }

    var amountError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showCustomCatDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val tagChoices = remember(availableTags, selectedTags) {
        (availableTags + selectedTags).distinctBy { it.lowercase() }
    }

    if (showDatePicker) {
        HisabDatePickerDialog(
            initialEpochDay = selectedDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { newDate ->
                selectedDate = newDate
            }
        )
    }

    if (showTimePicker) {
        HisabTimePickerDialog(
            initialTimeMinutes = selectedTimeMinutes,
            onDismiss = { showTimePicker = false },
            onTimeSelected = { selectedTimeMinutes = it }
        )
    }

    if (showCustomCatDialog) {
        AddCustomCategoryDialog(
            initialType = type,
            onDismiss = { showCustomCatDialog = false },
            onSave = { nEn, nBn, catType, icon, color ->
                onAddCustomCategory(nEn, nBn, catType, icon, color) { newId ->
                    type = catType
                    selectedCategoryId = newId
                }
                showCustomCatDialog = false
            }
        )
    }

    if (showDeleteConfirm && editingTransaction != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.deleteConfirmTitle) },
            text = { Text(strings.deleteConfirmMessage) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(editingTransaction.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = hisabColors.expense)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingTransaction == null) strings.addTransaction else strings.editTransaction,
                    style = MaterialTheme.typography.headlineSmall
                )
                Row {
                    if (editingTransaction != null && onDelete != null) {
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_transaction_button")
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = strings.deleteTransaction,
                                tint = hisabColors.expense
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = strings.cancel)
                    }
                }
            }

            // Segmented Income / Expense Type Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(TransactionType.INCOME, TransactionType.EXPENSE).forEach { option ->
                    val selected = type == option
                    val targetBg by animateColorAsState(
                        targetValue = when {
                            selected && option == TransactionType.INCOME -> hisabColors.income
                            selected && option == TransactionType.EXPENSE -> hisabColors.expense
                            else -> Color.Transparent
                        },
                        label = "typeBg"
                    )
                    val textColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(targetBg)
                            .clickable { type = option }
                            .testTag(if (option == TransactionType.INCOME) "type_income_tab" else "type_expense_tab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (option == TransactionType.INCOME) strings.incomeWithBn else strings.expenseWithBn,
                            style = MaterialTheme.typography.labelLarge,
                            color = textColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Amount Input
            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    amountError = null
                },
                label = { Text("${strings.amount} (${currency.symbol})") },
                placeholder = { Text("0.00") },
                leadingIcon = {
                    Text(
                        text = currency.symbol,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (type == TransactionType.INCOME) hisabColors.income else hisabColors.expense,
                        fontWeight = FontWeight.Bold
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                isError = amountError != null,
                textStyle = MaterialTheme.typography.headlineSmall.copy(fontFamily = hisabColors.numericFont),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_amount_input")
            )
            if (amountError != null) {
                Text(
                    text = amountError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Date & Optional Time Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(52.dp)
                        .testTag("transaction_date_picker_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = strings.selectDate,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = strings.date,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = DateUtils.formatMediumDate(selectedDate, language),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    onClick = { showTimePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("transaction_time_picker_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.Schedule,
                                contentDescription = strings.selectTime,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = strings.timeOptional,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (selectedTimeMinutes != null) {
                                        DateUtils.formatTime(selectedTimeMinutes, language)
                                    } else "--:--",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1
                                )
                            }
                        }
                        if (selectedTimeMinutes != null) {
                            IconButton(
                                onClick = { selectedTimeMinutes = null },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = strings.clearTime,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Service / Operator / MFS Source Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.businessSourceLabel,
                    style = MaterialTheme.typography.titleSmall
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BusinessSource.entries.forEach { src ->
                        val selected = selectedBusinessSource == src
                        val srcColor = Color(src.colorHex)
                        FilterChip(
                            selected = selected,
                            onClick = { selectedBusinessSource = src },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(srcColor)
                                )
                            },
                            label = {
                                Text(
                                    text = src.localizedName(language),
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = srcColor.copy(alpha = 0.16f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.testTag("source_chip_${src.name.lowercase()}")
                        )
                    }
                }
            }

            // Categories Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.category,
                        style = MaterialTheme.typography.titleSmall
                    )
                    TextButton(onClick = { showCustomCatDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.customCategory)
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filteredCategories.forEach { cat ->
                        val selected = selectedCategoryId == cat.id
                        val catColor = Color(cat.colorHex)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedCategoryId = cat.id
                                categoryError = null
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = CategoryIconMapper.iconFor(cat.iconKey),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (selected) catColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            label = {
                                Text(
                                    text = cat.localizedName(language),
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = catColor.copy(alpha = 0.16f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.testTag("category_chip_${cat.id}")
                        )
                    }
                }
                if (categoryError != null) {
                    Text(
                        text = categoryError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Tags Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.LocalOffer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.tagsLabel,
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tagChoices.forEach { tag ->
                        val selected = selectedTags.any { it.equals(tag, ignoreCase = true) }
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedTags = if (selected) {
                                    selectedTags.filterNot { it.equals(tag, ignoreCase = true) }
                                } else {
                                    selectedTags + tag
                                }
                            },
                            label = { Text("#$tag") },
                            modifier = Modifier.testTag("tag_chip_${tag.lowercase()}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newTagInput,
                        onValueChange = { newTagInput = it },
                        placeholder = { Text(strings.tagPlaceholder) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_tag_input")
                    )
                    OutlinedButton(
                        onClick = {
                            val clean = newTagInput.trim().removePrefix("#").replace("|", "").trim()
                            if (clean.isNotEmpty() && selectedTags.none { it.equals(clean, ignoreCase = true) }) {
                                selectedTags = selectedTags + clean
                            }
                            newTagInput = ""
                        },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("add_custom_tag_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = strings.addTag, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.addTag)
                    }
                }
            }

            // Payment Mode (Cash, Mobile Pay, Bank, Credit/Due)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.paymentMethodLabel,
                    style = MaterialTheme.typography.titleSmall
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentMethod.entries.forEach { method ->
                        FilterChip(
                            selected = selectedPaymentMethod == method,
                            onClick = { selectedPaymentMethod = method },
                            label = { Text(method.localizedName(language)) },
                            modifier = Modifier.testTag("payment_method_${method.name.lowercase()}")
                        )
                    }
                }
            }

            // Customer / Supplier (Optional)
            OutlinedTextField(
                value = partyNameText,
                onValueChange = { partyNameText = it },
                label = { Text(strings.partyNameLabel) },
                placeholder = { Text(strings.partyNamePlaceholder) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_party_input")
            )

            // Description / Note
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text(strings.noteDescription) },
                placeholder = { Text(strings.notePlaceholder) },
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_note_input")
            )

            val buttonColor = if (type == TransactionType.INCOME) hisabColors.income else hisabColors.expense
            Button(
                onClick = {
                    val parsed = CurrencyFormatter.parseAmountToMinor(amountText)
                    val catId = selectedCategoryId
                    when {
                        parsed == null || parsed <= 0L -> amountError = strings.invalidAmountError
                        catId == null -> categoryError = strings.selectCategoryError
                        else -> onSave(
                            editingTransaction?.id,
                            type,
                            parsed,
                            catId,
                            noteText,
                            partyNameText,
                            selectedPaymentMethod,
                            selectedBusinessSource,
                            selectedTags,
                            selectedDate,
                            selectedTimeMinutes
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_transaction_button")
            ) {
                Text(
                    text = if (editingTransaction == null) strings.saveTransaction else strings.updateTransaction,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }
    }
}
