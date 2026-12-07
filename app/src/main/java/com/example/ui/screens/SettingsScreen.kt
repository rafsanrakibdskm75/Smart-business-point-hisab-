package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeSkin
import com.example.domain.model.CategoryModel
import com.example.domain.model.CurrencyOption
import com.example.domain.model.ThemeMode
import com.example.domain.model.TransactionType
import com.example.domain.util.CurrencyFormatter
import com.example.domain.util.DateUtils
import com.example.ui.HisabUiState
import com.example.ui.components.AddCustomCategoryDialog
import com.example.ui.components.CategoryIconMapper
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.HisabSkinRegistry
import com.example.ui.theme.LocalHisabColors

enum class ExportTargetType { CSV, XLSX, JSON_BACKUP }

@Composable
fun SettingsScreen(
    uiState: HisabUiState,
    onLanguageChange: (AppLanguage) -> Unit,
    onCurrencyChange: (CurrencyOption) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onThemeSkinChange: (AppThemeSkin) -> Unit,
    onOpenBusinessProfile: () -> Unit,
    onOpenStartingBalance: () -> Unit,
    onAddCustomCategory: (String, String, TransactionType, String, Long) -> Unit,
    onDeleteCustomCategory: (CategoryModel) -> Unit,
    onExportSaveToDevice: (ExportTargetType) -> Unit,
    onExportShare: (ExportTargetType) -> Unit,
    onRestoreBackup: () -> Unit,
    onSetPin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onResetData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val hisabColors = LocalHisabColors.current
    val settings = uiState.settings
    val lang = settings.language

    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showManageCategoriesDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var pendingExportChoice by remember { mutableStateOf<ExportTargetType?>(null) }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var showResetStep1 by remember { mutableStateOf(false) }
    var showResetStep2 by remember { mutableStateOf(false) }

    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text(strings.currencySetting) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    CurrencyOption.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCurrencyChange(option)
                                    showCurrencyDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.currency == option,
                                onClick = {
                                    onCurrencyChange(option)
                                    showCurrencyDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${option.symbol}  ${option.code} — ${
                                    if (lang == AppLanguage.BN) option.nameBn else option.nameEn
                                }",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showManageCategoriesDialog) {
        val customCats = uiState.categories.filter { it.isCustom }
        AlertDialog(
            onDismissRequest = { showManageCategoriesDialog = false },
            title = { Text(strings.manageCategories) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showAddCategoryDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.addCustomCategory)
                    }
                    if (customCats.isEmpty()) {
                        Text(
                            text = strings.noChartData,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        customCats.forEach { cat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = CategoryIconMapper.iconFor(cat.iconKey),
                                        contentDescription = null,
                                        tint = Color(cat.colorHex),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(cat.localizedName(lang), style = MaterialTheme.typography.bodyMedium)
                                }
                                IconButton(onClick = { onDeleteCustomCategory(cat) }) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = strings.deleteCategory,
                                        tint = hisabColors.expense
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showManageCategoriesDialog = false }) { Text(strings.ok) }
            }
        )
    }

    if (showAddCategoryDialog) {
        AddCustomCategoryDialog(
            initialType = TransactionType.EXPENSE,
            onDismiss = { showAddCategoryDialog = false },
            onSave = { nEn, nBn, type, icon, color ->
                onAddCustomCategory(nEn, nBn, type, icon, color)
                showAddCategoryDialog = false
            }
        )
    }

    pendingExportChoice?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingExportChoice = null },
            title = {
                Text(
                    when (target) {
                        ExportTargetType.CSV -> strings.exportCsv
                        ExportTargetType.XLSX -> strings.exportExcel
                        ExportTargetType.JSON_BACKUP -> strings.backupJson
                    }
                )
            },
            text = { Text(strings.tapSaveOrShare) },
            confirmButton = {
                Button(onClick = {
                    val chosen = target
                    pendingExportChoice = null
                    onExportSaveToDevice(chosen)
                }) {
                    Text(strings.saveToDevice)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    val chosen = target
                    pendingExportChoice = null
                    onExportShare(chosen)
                }) {
                    Text(strings.shareFile)
                }
            }
        )
    }

    if (showPinSetupDialog) {
        SetPinDialog(
            onDismiss = { showPinSetupDialog = false },
            onConfirmPin = { newPin ->
                onSetPin(newPin)
                showPinSetupDialog = false
            }
        )
    }

    if (showResetStep1) {
        AlertDialog(
            onDismissRequest = { showResetStep1 = false },
            title = { Text(strings.resetConfirmTitle) },
            text = { Text(strings.resetConfirmMessage) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetStep1 = false
                        showResetStep2 = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = hisabColors.expense)
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetStep1 = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showResetStep2) {
        AlertDialog(
            onDismissRequest = { showResetStep2 = false },
            title = { Text(strings.resetConfirmTitle) },
            text = { Text(strings.resetConfirmMessage) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetStep2 = false
                        onResetData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = hisabColors.expense)
                ) {
                    Text(strings.resetFinalConfirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetStep2 = false }) { Text(strings.cancel) }
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // General Preferences
            item {
                SettingsSectionTitle(strings.sectionGeneral)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, hisabColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Language Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(strings.languageSetting, style = MaterialTheme.typography.titleSmall)
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                AppLanguage.entries.forEach { option ->
                                    val selected = settings.language == option
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable { onLanguageChange(option) }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                            .testTag("settings_lang_${option.code}")
                                    ) {
                                        Text(
                                            text = option.displayName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = hisabColors.cardBorder)

                        // Currency Selector
                        SettingsActionRow(
                            icon = Icons.Default.CurrencyExchange,
                            title = strings.currencySetting,
                            subtitle = "${settings.currency.symbol} ${settings.currency.code} — ${
                                if (lang == AppLanguage.BN) settings.currency.nameBn else settings.currency.nameEn
                            }",
                            onClick = { showCurrencyDialog = true },
                            testTag = "settings_currency_row"
                        )

                        HorizontalDivider(color = hisabColors.cardBorder)

                        // Theme Skin Carousel (Easy ReSkin Picker)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(strings.themeSkinSetting, style = MaterialTheme.typography.titleSmall)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HisabSkinRegistry.skins.forEach { spec ->
                                    val selected = settings.themeSkin == spec.skin
                                    Card(
                                        onClick = { onThemeSkinChange(spec.skin) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (selected) spec.previewPrimary.copy(alpha = 0.14f)
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        border = BorderStroke(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) spec.previewPrimary else hisabColors.cardBorder
                                        ),
                                        modifier = Modifier.testTag("settings_skin_${spec.skin.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            horizontalAlignment = Alignment.Start
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(spec.previewPrimary)
                                                        .border(1.5.dp, Color.White, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (selected) {
                                                        Icon(
                                                            Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clip(CircleShape)
                                                        .background(spec.previewAccent)
                                                )
                                            }
                                            Text(
                                                text = spec.skin.localizedName(lang),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = hisabColors.cardBorder)

                        // Theme Mode
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(strings.themeSetting, style = MaterialTheme.typography.titleSmall)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    ThemeMode.SYSTEM to strings.themeSystem,
                                    ThemeMode.LIGHT to strings.themeLight,
                                    ThemeMode.DARK to strings.themeDark
                                ).forEach { (mode, label) ->
                                    val selected = settings.themeMode == mode
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable { onThemeChange(mode) }
                                            .padding(vertical = 8.dp)
                                            .testTag("settings_theme_${mode.name.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Accounting Setup
            item {
                SettingsSectionTitle(strings.sectionAccounting)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, hisabColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsActionRow(
                            icon = Icons.Default.Storefront,
                            title = strings.businessNameLabel,
                            subtitle = settings.businessName.ifBlank { strings.defaultBusinessTitle },
                            onClick = onOpenBusinessProfile,
                            testTag = "settings_business_name_row"
                        )
                        HorizontalDivider(color = hisabColors.cardBorder)
                        SettingsActionRow(
                            icon = Icons.Default.AccountBalanceWallet,
                            title = strings.editStartingBalance,
                            subtitle = "${CurrencyFormatter.formatMinor(settings.startingBalanceMinor, settings.currency, lang)} • ${
                                DateUtils.formatMediumDate(settings.startingDateEpochDay, lang)
                            }",
                            onClick = onOpenStartingBalance,
                            testTag = "settings_starting_balance_row"
                        )
                        HorizontalDivider(color = hisabColors.cardBorder)
                        SettingsActionRow(
                            icon = Icons.Default.Category,
                            title = strings.manageCategories,
                            subtitle = "${uiState.categories.size} ${strings.category}",
                            onClick = { showManageCategoriesDialog = true },
                            testTag = "settings_categories_row"
                        )
                    }
                }
            }

            // Export & Backup
            item {
                SettingsSectionTitle(strings.sectionDataExport)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, hisabColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsActionRow(
                            icon = Icons.Default.Description,
                            title = strings.exportCsv,
                            subtitle = strings.exportCsvDesc,
                            onClick = { pendingExportChoice = ExportTargetType.CSV },
                            testTag = "settings_export_csv"
                        )
                        HorizontalDivider(color = hisabColors.cardBorder)
                        SettingsActionRow(
                            icon = Icons.Default.TableChart,
                            title = strings.exportExcel,
                            subtitle = strings.exportExcelDesc,
                            onClick = { pendingExportChoice = ExportTargetType.XLSX },
                            testTag = "settings_export_xlsx"
                        )
                        HorizontalDivider(color = hisabColors.cardBorder)
                        SettingsActionRow(
                            icon = Icons.Default.Backup,
                            title = strings.backupJson,
                            subtitle = strings.backupJsonDesc,
                            onClick = { pendingExportChoice = ExportTargetType.JSON_BACKUP },
                            testTag = "settings_backup_json"
                        )
                        HorizontalDivider(color = hisabColors.cardBorder)
                        SettingsActionRow(
                            icon = Icons.Default.Restore,
                            title = strings.restoreJson,
                            subtitle = strings.restoreJsonDesc,
                            onClick = onRestoreBackup,
                            testTag = "settings_restore_json"
                        )
                    }
                }
            }

            // Security (PIN Lock)
            item {
                SettingsSectionTitle(strings.sectionSecurity)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, hisabColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(strings.pinLock, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = if (settings.pinEnabled) strings.pinLockEnabledDesc else strings.pinLockDisabledDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = settings.pinEnabled,
                                onCheckedChange = { checked ->
                                    if (checked) showPinSetupDialog = true else onDisablePin()
                                },
                                modifier = Modifier.testTag("settings_pin_switch")
                            )
                        }
                        if (settings.pinEnabled) {
                            TextButton(onClick = { showPinSetupDialog = true }) {
                                Text(strings.changePin)
                            }
                        }
                    }
                }
            }

            // Danger Zone (Reset)
            item {
                SettingsSectionTitle(strings.sectionDangerZone)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = hisabColors.expenseContainer.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, hisabColors.expense.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(14.dp)) {
                        SettingsActionRow(
                            icon = Icons.Default.DeleteForever,
                            title = strings.resetData,
                            subtitle = strings.resetDataDesc,
                            iconTint = hisabColors.expense,
                            titleColor = hisabColors.expense,
                            onClick = { showResetStep1 = true },
                            testTag = "settings_reset_data"
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = titleColor)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SetPinDialog(
    onDismiss: () -> Unit,
    onConfirmPin: (String) -> Unit
) {
    val strings = LocalStrings.current
    var pin1 by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.setPinTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = pin1,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) { pin1 = it; errorMsg = null } },
                    label = { Text(strings.enter4DigitPin) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pin2,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) { pin2 = it; errorMsg = null } },
                    label = { Text(strings.confirm4DigitPin) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = errorMsg != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pin1.length != 4 || pin1 != pin2) {
                        errorMsg = strings.pinMismatchError
                    } else {
                        onConfirmPin(pin1)
                    }
                }
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
