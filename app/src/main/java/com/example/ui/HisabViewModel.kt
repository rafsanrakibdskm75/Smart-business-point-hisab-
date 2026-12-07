package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.HisabRepository
import com.example.domain.calculator.LedgerCalculator
import com.example.domain.model.AccountSettings
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeSkin
import com.example.domain.model.BusinessSource
import com.example.domain.model.CategoryModel
import com.example.domain.model.CurrencyOption
import com.example.domain.model.DailyLedgerEntry
import com.example.domain.model.DashboardSummary
import com.example.domain.model.DateFilterPreset
import com.example.domain.model.MonthlySummaryReport
import com.example.domain.model.PaymentMethod
import com.example.domain.model.ReportPeriod
import com.example.domain.model.ReportSummary
import com.example.domain.model.ThemeMode
import com.example.domain.model.TransactionModel
import com.example.domain.model.TransactionType
import com.example.domain.util.DateUtils
import com.example.ui.navigation.HisabFeatureRegistry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.OutputStream

data class TransactionFilterState(
    val searchQuery: String = "",
    val datePreset: DateFilterPreset = DateFilterPreset.ALL,
    val customDateEpochDay: Long = DateUtils.todayEpochDay(),
    val customStartEpochDay: Long = DateUtils.addDays(DateUtils.todayEpochDay(), -6),
    val customEndEpochDay: Long = DateUtils.todayEpochDay(),
    val typeFilter: TransactionType? = null,
    val categoryIdFilter: Long? = null,
    val tagFilter: String? = null,
    val paymentMethodFilter: PaymentMethod? = null,
    val businessSourceFilter: BusinessSource? = null
)

data class ReportFilterState(
    val period: ReportPeriod = ReportPeriod.MONTHLY,
    val anchorEpochDay: Long = DateUtils.todayEpochDay(),
    val customStartEpochDay: Long = DateUtils.addDays(DateUtils.todayEpochDay(), -29),
    val customEndEpochDay: Long = DateUtils.todayEpochDay()
)

data class TransactionDayGroup(
    val dateEpochDay: Long,
    val incomeTotalMinor: Long,
    val expenseTotalMinor: Long,
    val transactions: List<TransactionModel>
)

data class HisabUiState(
    val settings: AccountSettings = AccountSettings(
        startingBalanceMinor = 0L,
        startingDateEpochDay = DateUtils.todayEpochDay(),
        currency = CurrencyOption.BDT,
        language = AppLanguage.EN,
        themeMode = ThemeMode.SYSTEM,
        themeSkin = AppThemeSkin.EMERALD,
        customTags = emptyList(),
        pinEnabled = false,
        hasStartingBalanceConfigured = false
    ),
    val todayEpochDay: Long = DateUtils.todayEpochDay(),
    val categories: List<CategoryModel> = emptyList(),
    val availableTags: List<String> = HisabFeatureRegistry.defaultPresetTags,
    val allTransactions: List<TransactionModel> = emptyList(),
    val filteredGroups: List<TransactionDayGroup> = emptyList(),
    val filteredIncomeMinor: Long = 0L,
    val filteredExpenseMinor: Long = 0L,
    val dashboard: DashboardSummary = DashboardSummary(
        startingBalanceMinor = 0L,
        startingDateEpochDay = DateUtils.todayEpochDay(),
        totalIncomeMinor = 0L,
        totalExpenseMinor = 0L,
        currentBalanceMinor = 0L,
        netProfitLossMinor = 0L,
        todayIncomeMinor = 0L,
        todayExpenseMinor = 0L,
        todayNetMinor = 0L,
        transactionCount = 0
    ),
    val dailyLedger: List<DailyLedgerEntry> = emptyList(),
    val reportSummary: ReportSummary = LedgerCalculator.computeReportSummary(
        emptyList(),
        ReportPeriod.MONTHLY,
        DateUtils.todayEpochDay(),
        DateUtils.todayEpochDay(),
        DateUtils.todayEpochDay()
    ),
    val availableReportMonths: List<Pair<Int, Int>> = listOf(
        DateUtils.toParts(DateUtils.todayEpochDay()).let { it.year to it.month }
    ),
    val monthlyReport: MonthlySummaryReport = LedgerCalculator.computeMonthlySummaryReport(
        emptyList(),
        AccountSettings(
            startingBalanceMinor = 0L,
            startingDateEpochDay = DateUtils.todayEpochDay(),
            currency = CurrencyOption.BDT,
            language = AppLanguage.EN,
            themeMode = ThemeMode.SYSTEM,
            pinEnabled = false,
            hasStartingBalanceConfigured = false
        ),
        DateUtils.toParts(DateUtils.todayEpochDay()).year,
        DateUtils.toParts(DateUtils.todayEpochDay()).month
    ),
    val txFilters: TransactionFilterState = TransactionFilterState(),
    val reportFilters: ReportFilterState = ReportFilterState(),
    val isLocked: Boolean = false
)

class HisabViewModel(private val repository: HisabRepository) : ViewModel() {

    private val todayEpochDayFlow = MutableStateFlow(DateUtils.todayEpochDay())
    private val txFiltersFlow = MutableStateFlow(TransactionFilterState())
    private val reportFiltersFlow = MutableStateFlow(ReportFilterState())
    private val selectedReportMonthFlow = MutableStateFlow(
        DateUtils.toParts(DateUtils.todayEpochDay()).let { it.year to it.month }
    )
    private val isLockedFlow = MutableStateFlow(false)
    private var initialPinCheckDone = false

    init {
        viewModelScope.launch {
            repository.settingsFlow.collect { settings ->
                if (!initialPinCheckDone) {
                    initialPinCheckDone = true
                    if (settings.pinEnabled) {
                        isLockedFlow.value = true
                    }
                } else if (!settings.pinEnabled) {
                    isLockedFlow.value = false
                }
            }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(60_000L)
                refreshTodayDate()
            }
        }
    }

    fun refreshTodayDate() {
        val current = DateUtils.todayEpochDay()
        if (todayEpochDayFlow.value != current) {
            todayEpochDayFlow.value = current
        }
    }

    fun onAppBackgrounded() {
        if (uiState.value.settings.pinEnabled) {
            isLockedFlow.value = true
        }
    }

    private data class CoreInputs(
        val settings: AccountSettings,
        val categories: List<CategoryModel>,
        val transactions: List<TransactionModel>,
        val todayEpochDay: Long
    )

    private val coreInputsFlow = combine(
        repository.settingsFlow,
        repository.categoriesFlow,
        repository.transactionsFlow,
        todayEpochDayFlow
    ) { settings, categories, transactions, today ->
        CoreInputs(settings, categories, transactions, today)
    }

    private val filterInputsFlow = combine(
        txFiltersFlow,
        reportFiltersFlow,
        selectedReportMonthFlow,
        isLockedFlow
    ) { txFilters, reportFilters, selectedMonth, isLocked ->
        FilterAndUiControls(txFilters, reportFilters, selectedMonth, isLocked)
    }

    private data class FilterAndUiControls(
        val txFilters: TransactionFilterState,
        val reportFilters: ReportFilterState,
        val selectedMonth: Pair<Int, Int>,
        val isLocked: Boolean
    )

    val uiState: StateFlow<HisabUiState> = combine(
        coreInputsFlow,
        filterInputsFlow
    ) { core, controls ->
        val txFilters = controls.txFilters
        val reportFilters = controls.reportFilters
        val (selYear, selMonth) = controls.selectedMonth
        val isLocked = controls.isLocked

        val dashboard = LedgerCalculator.computeDashboardSummary(
            transactions = core.transactions,
            settings = core.settings,
            todayEpochDay = core.todayEpochDay
        )
        val dailyLedger = LedgerCalculator.computeDailyLedger(
            transactions = core.transactions,
            settings = core.settings,
            todayEpochDay = core.todayEpochDay
        )
        val filtered = applyTransactionFilters(core.transactions, txFilters, core.todayEpochDay)
        val filteredGroups = filtered
            .groupBy { it.dateEpochDay }
            .toSortedMap(compareByDescending { it })
            .map { (day, list) ->
                TransactionDayGroup(
                    dateEpochDay = day,
                    incomeTotalMinor = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor },
                    expenseTotalMinor = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor },
                    transactions = list
                )
            }
        val filteredIncome = filtered.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor }
        val filteredExpense = filtered.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }

        val reportSummary = LedgerCalculator.computeReportSummary(
            transactions = core.transactions,
            period = reportFilters.period,
            anchorEpochDay = reportFilters.anchorEpochDay,
            customStartEpochDay = reportFilters.customStartEpochDay,
            customEndEpochDay = reportFilters.customEndEpochDay
        )

        val availableMonths = LedgerCalculator.availableReportMonths(core.transactions, core.todayEpochDay)
        val monthlyReport = LedgerCalculator.computeMonthlySummaryReport(
            transactions = core.transactions,
            settings = core.settings,
            year = selYear,
            month = selMonth
        )

        val mergedTags = buildList {
            addAll(HisabFeatureRegistry.defaultPresetTags)
            addAll(core.settings.customTags)
            core.transactions.forEach { addAll(it.tags) }
        }.distinctBy { it.lowercase() }

        HisabUiState(
            settings = core.settings,
            todayEpochDay = core.todayEpochDay,
            categories = core.categories,
            availableTags = mergedTags,
            allTransactions = core.transactions,
            filteredGroups = filteredGroups,
            filteredIncomeMinor = filteredIncome,
            filteredExpenseMinor = filteredExpense,
            dashboard = dashboard,
            dailyLedger = dailyLedger,
            reportSummary = reportSummary,
            availableReportMonths = availableMonths,
            monthlyReport = monthlyReport,
            txFilters = txFilters,
            reportFilters = reportFilters,
            isLocked = isLocked
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HisabUiState()
    )

    private fun applyTransactionFilters(
        transactions: List<TransactionModel>,
        filters: TransactionFilterState,
        today: Long
    ): List<TransactionModel> {
        val query = filters.searchQuery.trim().lowercase()
        val weekStart = DateUtils.startOfWeekEpochDay(today)
        val monthStart = DateUtils.startOfMonthEpochDay(today)
        val monthEnd = DateUtils.endOfMonthEpochDay(today)

        return transactions.filter { tx ->
            val matchesDate = when (filters.datePreset) {
                DateFilterPreset.ALL -> true
                DateFilterPreset.TODAY -> tx.dateEpochDay == today
                DateFilterPreset.YESTERDAY -> tx.dateEpochDay == today - 1L
                DateFilterPreset.THIS_WEEK -> tx.dateEpochDay in weekStart..today
                DateFilterPreset.THIS_MONTH -> tx.dateEpochDay in monthStart..monthEnd
                DateFilterPreset.CUSTOM_DATE -> tx.dateEpochDay == filters.customDateEpochDay
                DateFilterPreset.CUSTOM_RANGE -> {
                    val s = minOf(filters.customStartEpochDay, filters.customEndEpochDay)
                    val e = maxOf(filters.customStartEpochDay, filters.customEndEpochDay)
                    tx.dateEpochDay in s..e
                }
            }
            val matchesType = filters.typeFilter == null || tx.type == filters.typeFilter
            val matchesCat = filters.categoryIdFilter == null || tx.categoryId == filters.categoryIdFilter
            val matchesTag = filters.tagFilter == null ||
                tx.tags.any { it.equals(filters.tagFilter, ignoreCase = true) }
            val matchesPayment = filters.paymentMethodFilter == null || tx.paymentMethod == filters.paymentMethodFilter
            val matchesSource = filters.businessSourceFilter == null || tx.businessSource == filters.businessSourceFilter
            val matchesQuery = query.isEmpty() ||
                tx.note.lowercase().contains(query) ||
                tx.partyName.lowercase().contains(query) ||
                tx.categoryNameEn.lowercase().contains(query) ||
                tx.categoryNameBn.lowercase().contains(query) ||
                tx.businessSource.nameEn.lowercase().contains(query) ||
                tx.businessSource.nameBn.lowercase().contains(query) ||
                tx.tags.any { it.lowercase().contains(query) }
            matchesDate && matchesType && matchesCat && matchesTag && matchesPayment && matchesSource && matchesQuery
        }
    }

    // Transaction CRUD
    fun saveTransaction(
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
        timeMinutes: Int?,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            if (editingId == null) {
                repository.addTransaction(type, amountMinor, categoryId, note, partyName, paymentMethod, businessSource, tags, dateEpochDay, timeMinutes)
            } else {
                repository.updateTransaction(editingId, type, amountMinor, categoryId, note, partyName, paymentMethod, businessSource, tags, dateEpochDay, timeMinutes)
            }
            onDone()
        }
    }

    fun deleteTransaction(id: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            onDone()
        }
    }

    // Categories & Tags
    fun addCustomCategory(
        nameEn: String,
        nameBn: String,
        type: TransactionType,
        iconKey: String,
        colorHex: Long,
        onCreated: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.addCustomCategory(nameEn, nameBn, type, iconKey, colorHex)
            onCreated(id)
        }
    }

    fun deleteCustomCategory(category: CategoryModel) {
        viewModelScope.launch {
            repository.deleteCustomCategory(category)
        }
    }

    fun addCustomTag(tag: String) {
        viewModelScope.launch { repository.addCustomTag(tag) }
    }

    // Filters
    fun setSearchQuery(query: String) {
        txFiltersFlow.update { it.copy(searchQuery = query) }
    }

    fun setDatePreset(preset: DateFilterPreset) {
        txFiltersFlow.update { it.copy(datePreset = preset) }
    }

    fun setCustomDate(epochDay: Long) {
        txFiltersFlow.update {
            it.copy(
                datePreset = DateFilterPreset.CUSTOM_DATE,
                customDateEpochDay = epochDay
            )
        }
    }

    fun setFilterType(type: TransactionType?) {
        txFiltersFlow.update { it.copy(typeFilter = type) }
    }

    fun setFilterCategory(categoryId: Long?) {
        txFiltersFlow.update { it.copy(categoryIdFilter = categoryId) }
    }

    fun setFilterTag(tag: String?) {
        txFiltersFlow.update { it.copy(tagFilter = tag) }
    }

    fun setFilterPaymentMethod(method: PaymentMethod?) {
        txFiltersFlow.update { it.copy(paymentMethodFilter = method) }
    }

    fun setFilterBusinessSource(source: BusinessSource?) {
        txFiltersFlow.update { it.copy(businessSourceFilter = source) }
    }

    fun updateBusinessName(name: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateBusinessName(name)
            onDone()
        }
    }

    // Reports
    fun setReportPeriod(period: ReportPeriod) {
        reportFiltersFlow.update { it.copy(period = period) }
    }

    fun shiftReportAnchor(step: Int) {
        reportFiltersFlow.update { state ->
            val newAnchor = when (state.period) {
                ReportPeriod.DAILY -> DateUtils.addDays(state.anchorEpochDay, step * 7)
                ReportPeriod.WEEKLY -> DateUtils.addDays(state.anchorEpochDay, step * 7)
                ReportPeriod.MONTHLY -> DateUtils.addMonths(state.anchorEpochDay, step)
                ReportPeriod.YEARLY -> DateUtils.addMonths(state.anchorEpochDay, step * 12)
                ReportPeriod.CUSTOM -> state.anchorEpochDay
            }
            state.copy(anchorEpochDay = newAnchor)
        }
    }

    fun setReportCustomRange(startEpochDay: Long, endEpochDay: Long) {
        reportFiltersFlow.update {
            it.copy(
                period = ReportPeriod.CUSTOM,
                customStartEpochDay = minOf(startEpochDay, endEpochDay),
                customEndEpochDay = maxOf(startEpochDay, endEpochDay)
            )
        }
    }

    // Settings
    fun updateStartingBalance(balanceMinor: Long, startingDateEpochDay: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateStartingBalance(balanceMinor, startingDateEpochDay)
            onDone()
        }
    }

    fun updateCurrency(currency: CurrencyOption) {
        viewModelScope.launch { repository.updateCurrency(currency) }
    }

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.updateLanguage(language) }
    }

    fun toggleLanguage() {
        val next = if (uiState.value.settings.language == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
        updateLanguage(next)
    }

    fun updateThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch { repository.updateThemeMode(themeMode) }
    }

    fun updateThemeSkin(skin: AppThemeSkin) {
        viewModelScope.launch { repository.updateThemeSkin(skin) }
    }

    fun cycleThemeQuick() {
        val next = when (uiState.value.settings.themeMode) {
            ThemeMode.SYSTEM -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.SYSTEM
        }
        updateThemeMode(next)
    }

    fun setPin(pin: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.setPin(pin)
            onDone()
        }
    }

    fun disablePin() {
        viewModelScope.launch {
            repository.disablePin()
            isLockedFlow.value = false
        }
    }

    fun verifyAndUnlock(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val valid = repository.verifyPin(pin)
            if (valid) {
                isLockedFlow.value = false
            }
            onResult(valid)
        }
    }

    fun selectReportMonth(year: Int, month: Int) {
        selectedReportMonthFlow.value = year to month
    }

    fun shiftReportMonth(step: Int) {
        selectedReportMonthFlow.update { (year, month) ->
            val shifted = DateUtils.addMonths(DateUtils.of(year, month, 1), step)
            val parts = DateUtils.toParts(shifted)
            parts.year to parts.month
        }
    }

    // Export / Backup / Restore / Reset
    suspend fun exportCsv(outputStream: OutputStream) = repository.exportCsv(outputStream)
    suspend fun exportXlsx(outputStream: OutputStream) = repository.exportXlsx(outputStream)
    suspend fun exportMonthlyPdf(outputStream: OutputStream, year: Int, month: Int) =
        repository.exportMonthlyPdf(outputStream, year, month)
    suspend fun createBackupJson(): String = repository.createBackupJson()
    suspend fun restoreFromBackupJson(rawJson: String) = repository.restoreFromBackupJson(rawJson)

    fun resetAllData(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.resetAllAccountingData()
            onDone()
        }
    }

    class Factory(private val repository: HisabRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HisabViewModel(repository) as T
        }
    }
}
