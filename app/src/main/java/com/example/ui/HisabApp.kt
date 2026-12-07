package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.BusinessSource
import com.example.domain.model.TransactionModel
import com.example.domain.model.TransactionType
import com.example.domain.util.DateUtils
import com.example.ui.components.AddEditTransactionSheet
import com.example.ui.components.BusinessProfileDialog
import com.example.ui.components.HisabSplashScreen
import com.example.ui.components.MonthlyReportSheet
import com.example.ui.components.PinLockOverlay
import com.example.ui.components.StartingBalanceDialog
import com.example.ui.components.ThemeSkinPickerDialog
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.navigation.HisabFeatureRegistry
import com.example.ui.navigation.ROUTE_HOME
import com.example.ui.navigation.ROUTE_REPORTS
import com.example.ui.navigation.ROUTE_SETTINGS
import com.example.ui.navigation.ROUTE_TRANSACTIONS
import com.example.ui.screens.ExportTargetType
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.HisabTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun HisabApp(viewModel: HisabViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.settings.language) { stringsFor(uiState.settings.language) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var suppressNextPinLock by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.refreshTodayDate()
                Lifecycle.Event.ON_STOP -> {
                    if (suppressNextPinLock) {
                        suppressNextPinLock = false
                    } else {
                        viewModel.onAppBackgrounded()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showAddEditSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionModel?>(null) }
    var quickAddInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var quickAddInitialSource by remember { mutableStateOf(BusinessSource.GENERAL) }
    var showStartingBalanceDialog by remember { mutableStateOf(false) }
    var showBusinessProfileDialog by remember { mutableStateOf(false) }
    var showThemeSkinDialog by remember { mutableStateOf(false) }
    var showMonthlyReportSheet by remember { mutableStateOf(false) }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var pendingSaveExportType by remember { mutableStateOf<ExportTargetType?>(null) }
    var pendingPdfMonth by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri: Uri? ->
        val exportType = pendingSaveExportType
        pendingSaveExportType = null
        if (uri != null && exportType != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            when (exportType) {
                                ExportTargetType.CSV -> viewModel.exportCsv(stream)
                                ExportTargetType.XLSX -> viewModel.exportXlsx(stream)
                                ExportTargetType.JSON_BACKUP -> {
                                    val json = viewModel.createBackupJson()
                                    stream.write(json.toByteArray(Charsets.UTF_8))
                                    stream.flush()
                                }
                            }
                        }
                    }
                }.onSuccess {
                    snackbarHostState.showSnackbar(strings.exportSuccess)
                }
            }
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val raw = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                            ?: error("Empty file")
                    }
                    viewModel.restoreFromBackupJson(raw)
                }.onSuccess {
                    snackbarHostState.showSnackbar(strings.restoreSuccess)
                }.onFailure {
                    snackbarHostState.showSnackbar(strings.restoreError)
                }
            }
        }
    }

    fun launchSaveToDevice(type: ExportTargetType) {
        val dateTag = DateUtils.formatIsoDate(uiState.todayEpochDay)
        val fileName = when (type) {
            ExportTargetType.CSV -> "Hisab_Report_$dateTag.csv"
            ExportTargetType.XLSX -> "Hisab_Ledger_$dateTag.xlsx"
            ExportTargetType.JSON_BACKUP -> "Hisab_Backup_$dateTag.json"
        }
        pendingSaveExportType = type
        suppressNextPinLock = true
        createDocumentLauncher.launch(fileName)
    }

    fun launchShareFile(type: ExportTargetType) {
        scope.launch {
            runCatching {
                val dateTag = DateUtils.formatIsoDate(uiState.todayEpochDay)
                val (fileName, mimeType) = when (type) {
                    ExportTargetType.CSV -> "Hisab_Report_$dateTag.csv" to "text/csv"
                    ExportTargetType.XLSX -> "Hisab_Ledger_$dateTag.xlsx" to "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                    ExportTargetType.JSON_BACKUP -> "Hisab_Backup_$dateTag.json" to "application/json"
                }
                val outFile = withContext(Dispatchers.IO) {
                    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                    val file = File(dir, fileName)
                    file.outputStream().use { stream ->
                        when (type) {
                            ExportTargetType.CSV -> viewModel.exportCsv(stream)
                            ExportTargetType.XLSX -> viewModel.exportXlsx(stream)
                            ExportTargetType.JSON_BACKUP -> {
                                stream.write(viewModel.createBackupJson().toByteArray(Charsets.UTF_8))
                                stream.flush()
                            }
                        }
                    }
                    file
                }
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    this.type = mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                suppressNextPinLock = true
                context.startActivity(Intent.createChooser(shareIntent, strings.shareFile))
            }
        }
    }

    val createMonthlyPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        val monthTarget = pendingPdfMonth
        pendingPdfMonth = null
        if (uri != null && monthTarget != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            viewModel.exportMonthlyPdf(stream, monthTarget.first, monthTarget.second)
                        }
                    }
                }.onSuccess {
                    snackbarHostState.showSnackbar(strings.pdfExportSuccess)
                }
            }
        }
    }

    fun monthlyPdfFileName(year: Int, month: Int): String =
        "Hisab_Monthly_Report_${year}_${month.toString().padStart(2, '0')}.pdf"

    fun launchSaveMonthlyPdf(year: Int, month: Int) {
        pendingPdfMonth = year to month
        suppressNextPinLock = true
        createMonthlyPdfLauncher.launch(monthlyPdfFileName(year, month))
    }

    fun launchShareMonthlyPdf(year: Int, month: Int) {
        scope.launch {
            runCatching {
                val outFile = withContext(Dispatchers.IO) {
                    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                    val file = File(dir, monthlyPdfFileName(year, month))
                    file.outputStream().use { stream ->
                        viewModel.exportMonthlyPdf(stream, year, month)
                    }
                    file
                }
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(
                        Intent.EXTRA_SUBJECT,
                        "${strings.monthlyStatementTitle} - ${DateUtils.formatMonthYear(year, month, uiState.settings.language)}"
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                suppressNextPinLock = true
                context.startActivity(Intent.createChooser(shareIntent, strings.sharePdf))
            }
        }
    }

    HisabTheme(
        themeMode = uiState.settings.themeMode,
        themeSkin = uiState.settings.themeSkin,
        language = uiState.settings.language
    ) {
        CompositionLocalProvider(LocalStrings provides strings) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (uiState.isLocked) {
                    PinLockOverlay(onVerifyPin = viewModel::verifyAndUnlock)
                } else {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

                fun navigateTab(route: String) {
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                fun openAddSheet(
                    type: TransactionType = TransactionType.EXPENSE,
                    source: BusinessSource = BusinessSource.GENERAL
                ) {
                    editingTransaction = null
                    quickAddInitialType = type
                    quickAddInitialSource = source
                    showAddEditSheet = true
                }

                fun openEditSheet(tx: TransactionModel) {
                    editingTransaction = tx
                    quickAddInitialType = tx.type
                    quickAddInitialSource = tx.businessSource
                    showAddEditSheet = true
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                header = {
                                    FloatingActionButton(
                                        onClick = { openAddSheet() },
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier
                                            .padding(top = 12.dp)
                                            .testTag("nav_rail_add_button")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = strings.navAdd)
                                    }
                                },
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                HisabFeatureRegistry.destinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    val label = dest.labelProvider(strings)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTab(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }

                        Scaffold(
                            modifier = Modifier.weight(1f),
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets.statusBars,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            bottomBar = {
                                if (!useRail) {
                                    HisabBottomBar(
                                        currentRoute = currentRoute,
                                        onNavigate = ::navigateTab,
                                        onAddClick = { openAddSheet() }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_HOME,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                composable(ROUTE_HOME) {
                                    HomeScreen(
                                        uiState = uiState,
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onCycleTheme = viewModel::cycleThemeQuick,
                                        onOpenThemeSkins = { showThemeSkinDialog = true },
                                        onOpenBusinessProfile = { showBusinessProfileDialog = true },
                                        onOpenStartingBalance = { showStartingBalanceDialog = true },
                                        onQuickAdd = { type -> openAddSheet(type) },
                                        onQuickAddWithSource = { type, src -> openAddSheet(type, src) },
                                        onEditTransaction = ::openEditSheet,
                                        onSeeAllTransactions = { navigateTab(ROUTE_TRANSACTIONS) }
                                    )
                                }
                                composable(ROUTE_TRANSACTIONS) {
                                    TransactionsScreen(
                                        uiState = uiState,
                                        onSearchChange = viewModel::setSearchQuery,
                                        onDatePresetChange = viewModel::setDatePreset,
                                        onCustomDateSelected = viewModel::setCustomDate,
                                        onTypeFilterChange = viewModel::setFilterType,
                                        onCategoryFilterChange = viewModel::setFilterCategory,
                                        onTagFilterChange = viewModel::setFilterTag,
                                        onPaymentMethodFilterChange = viewModel::setFilterPaymentMethod,
                                        onBusinessSourceFilterChange = viewModel::setFilterBusinessSource,
                                        onEditTransaction = ::openEditSheet,
                                        onDeleteTransaction = { id -> viewModel.deleteTransaction(id) }
                                    )
                                }
                                composable(ROUTE_REPORTS) {
                                    ReportsScreen(
                                        uiState = uiState,
                                        onPeriodChange = viewModel::setReportPeriod,
                                        onShiftAnchor = viewModel::shiftReportAnchor,
                                        onCustomRangeChange = viewModel::setReportCustomRange,
                                        onOpenMonthlyReport = { showMonthlyReportSheet = true },
                                        onQuickShareMonthlyPdf = {
                                            launchShareMonthlyPdf(
                                                uiState.monthlyReport.year,
                                                uiState.monthlyReport.month
                                            )
                                        }
                                    )
                                }
                                composable(ROUTE_SETTINGS) {
                                    SettingsScreen(
                                        uiState = uiState,
                                        onLanguageChange = viewModel::updateLanguage,
                                        onCurrencyChange = viewModel::updateCurrency,
                                        onThemeChange = viewModel::updateThemeMode,
                                        onThemeSkinChange = viewModel::updateThemeSkin,
                                        onOpenBusinessProfile = { showBusinessProfileDialog = true },
                                        onOpenStartingBalance = { showStartingBalanceDialog = true },
                                        onAddCustomCategory = { nEn, nBn, type, icon, color ->
                                            viewModel.addCustomCategory(nEn, nBn, type, icon, color)
                                        },
                                        onDeleteCustomCategory = viewModel::deleteCustomCategory,
                                        onExportSaveToDevice = ::launchSaveToDevice,
                                        onExportShare = ::launchShareFile,
                                        onRestoreBackup = {
                                            suppressNextPinLock = true
                                            openBackupLauncher.launch(arrayOf("application/json", "*/*"))
                                        },
                                        onSetPin = { pin -> viewModel.setPin(pin) },
                                        onDisablePin = viewModel::disablePin,
                                        onResetData = {
                                            viewModel.resetAllData {
                                                scope.launch { snackbarHostState.showSnackbar(strings.resetSuccess) }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (showAddEditSheet) {
                    AddEditTransactionSheet(
                        editingTransaction = editingTransaction,
                        initialType = quickAddInitialType,
                        initialBusinessSource = quickAddInitialSource,
                        todayEpochDay = uiState.todayEpochDay,
                        categories = uiState.categories,
                        availableTags = uiState.availableTags,
                        currency = uiState.settings.currency,
                        language = uiState.settings.language,
                        onDismiss = { showAddEditSheet = false },
                        onSave = { editId, type, amountMinor, catId, note, partyName, paymentMethod, businessSource, tags, dateEpochDay, timeMin ->
                            viewModel.saveTransaction(
                                editingId = editId,
                                type = type,
                                amountMinor = amountMinor,
                                categoryId = catId,
                                note = note,
                                partyName = partyName,
                                paymentMethod = paymentMethod,
                                businessSource = businessSource,
                                tags = tags,
                                dateEpochDay = dateEpochDay,
                                timeMinutes = timeMin
                            ) {
                                showAddEditSheet = false
                            }
                        },
                        onDelete = { id ->
                            viewModel.deleteTransaction(id) {
                                showAddEditSheet = false
                            }
                        },
                        onAddCustomCategory = { nEn, nBn, type, icon, color, onCreated ->
                            viewModel.addCustomCategory(nEn, nBn, type, icon, color, onCreated)
                        }
                    )
                }

                if (showBusinessProfileDialog) {
                    BusinessProfileDialog(
                        initialBusinessName = uiState.settings.businessName,
                        onDismiss = { showBusinessProfileDialog = false },
                        onSave = { newName ->
                            viewModel.updateBusinessName(newName) {
                                showBusinessProfileDialog = false
                            }
                        }
                    )
                }

                if (showStartingBalanceDialog) {
                    StartingBalanceDialog(
                        initialBalanceMinor = uiState.settings.startingBalanceMinor,
                        initialDateEpochDay = uiState.settings.startingDateEpochDay,
                        currency = uiState.settings.currency,
                        language = uiState.settings.language,
                        onDismiss = { showStartingBalanceDialog = false },
                        onSave = { balanceMinor, dateEpochDay ->
                            viewModel.updateStartingBalance(balanceMinor, dateEpochDay) {
                                showStartingBalanceDialog = false
                                scope.launch { snackbarHostState.showSnackbar(strings.startingBalanceSaved) }
                            }
                        }
                    )
                }

                if (showThemeSkinDialog) {
                    ThemeSkinPickerDialog(
                        activeSkin = uiState.settings.themeSkin,
                        language = uiState.settings.language,
                        onDismiss = { showThemeSkinDialog = false },
                        onSelectSkin = viewModel::updateThemeSkin
                    )
                }

                if (showMonthlyReportSheet) {
                    MonthlyReportSheet(
                        report = uiState.monthlyReport,
                        availableMonths = uiState.availableReportMonths,
                        currency = uiState.settings.currency,
                        language = uiState.settings.language,
                        businessName = uiState.settings.businessName,
                        onSelectMonth = viewModel::selectReportMonth,
                        onShiftMonth = viewModel::shiftReportMonth,
                        onSavePdf = {
                            launchSaveMonthlyPdf(
                                uiState.monthlyReport.year,
                                uiState.monthlyReport.month
                            )
                        },
                        onSharePdf = {
                            launchShareMonthlyPdf(
                                uiState.monthlyReport.year,
                                uiState.monthlyReport.month
                            )
                        },
                        onDismiss = { showMonthlyReportSheet = false }
                    )
                }
            }

                AnimatedVisibility(
                    visible = showSplash,
                    exit = fadeOut(animationSpec = tween(durationMillis = 320))
                ) {
                    HisabSplashScreen(
                        language = uiState.settings.language,
                        businessName = uiState.settings.businessName,
                        onFinished = { showSplash = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun HisabBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onAddClick: () -> Unit
) {
    val strings = LocalStrings.current
    val destinations = HisabFeatureRegistry.destinations

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(68.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            destinations.take(2).forEach { dest ->
                val selected = currentRoute == dest.route
                BottomNavTab(
                    selected = selected,
                    label = dest.labelProvider(strings),
                    icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    onClick = { onNavigate(dest.route) },
                    testTag = dest.testTag,
                    modifier = Modifier.weight(1f)
                )
            }

            // Prominent center Add (+) action button
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(onClick = onAddClick)
                        .testTag("nav_add_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = strings.navAdd,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            destinations.drop(2).forEach { dest ->
                val selected = currentRoute == dest.route
                BottomNavTab(
                    selected = selected,
                    label = dest.labelProvider(strings),
                    icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    onClick = { onNavigate(dest.route) },
                    testTag = dest.testTag,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavTab(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .height(56.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) activeColor else inactiveColor,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) activeColor else inactiveColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
