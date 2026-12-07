package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.export.BackupPayload
import com.example.data.export.ExportBackupEngine
import com.example.data.export.MonthlyPdfExporter
import com.example.data.local.db.CategoryEntity
import com.example.data.local.db.HisabDatabase
import com.example.data.local.db.TransactionEntity
import com.example.data.local.db.TransactionWithCategory
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.calculator.LedgerCalculator
import com.example.domain.model.AccountSettings
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeSkin
import com.example.domain.model.BusinessSource
import com.example.domain.model.CategoryModel
import com.example.domain.model.CurrencyOption
import com.example.domain.model.PaymentMethod
import com.example.domain.model.ThemeMode
import com.example.domain.model.TransactionModel
import com.example.domain.model.TransactionType
import com.example.domain.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.OutputStream

class HisabRepository(
    private val database: HisabDatabase,
    private val prefs: UserPreferencesRepository
) {
    private val categoryDao = database.categoryDao()
    private val transactionDao = database.transactionDao()

    val settingsFlow: Flow<AccountSettings> = prefs.settingsFlow

    val categoriesFlow: Flow<List<CategoryModel>> = categoryDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val transactionsFlow: Flow<List<TransactionModel>> =
        transactionDao.observeAllWithCategory().map { list ->
            list.map { it.toDomain() }
        }

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            if (categoryDao.count() == 0) {
                categoryDao.insertAll(HisabDatabase.defaultCategories())
            }
        }
    }

    suspend fun addTransaction(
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
    ) {
        require(amountMinor > 0L) { "Amount must be greater than zero" }
        val cleanTags = sanitizeTags(tags)
        val now = System.currentTimeMillis()
        database.withTransaction {
            transactionDao.insert(
                TransactionEntity(
                    type = type.name,
                    amountMinor = amountMinor,
                    categoryId = categoryId,
                    note = note.trim(),
                    partyName = partyName.trim(),
                    paymentMethod = paymentMethod.name,
                    businessSource = businessSource.name,
                    tags = encodeTags(cleanTags),
                    dateEpochDay = dateEpochDay,
                    timeMinutes = timeMinutes,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
        cleanTags.forEach { prefs.addCustomTag(it) }
    }

    suspend fun updateTransaction(
        id: Long,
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
    ) {
        require(amountMinor > 0L) { "Amount must be greater than zero" }
        val cleanTags = sanitizeTags(tags)
        database.withTransaction {
            val existing = transactionDao.getById(id) ?: return@withTransaction
            transactionDao.update(
                existing.copy(
                    type = type.name,
                    amountMinor = amountMinor,
                    categoryId = categoryId,
                    note = note.trim(),
                    partyName = partyName.trim(),
                    paymentMethod = paymentMethod.name,
                    businessSource = businessSource.name,
                    tags = encodeTags(cleanTags),
                    dateEpochDay = dateEpochDay,
                    timeMinutes = timeMinutes,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
        cleanTags.forEach { prefs.addCustomTag(it) }
    }

    suspend fun deleteTransaction(id: Long) {
        database.withTransaction {
            transactionDao.deleteById(id)
        }
    }

    suspend fun addCustomCategory(
        nameEn: String,
        nameBn: String,
        type: TransactionType,
        iconKey: String,
        colorHex: Long
    ): Long {
        val cleanEn = nameEn.trim()
        val cleanBn = nameBn.trim().ifEmpty { cleanEn }
        require(cleanEn.isNotEmpty()) { "Category name cannot be empty" }
        return database.withTransaction {
            categoryDao.insert(
                CategoryEntity(
                    nameEn = cleanEn,
                    nameBn = cleanBn,
                    type = type.name,
                    iconKey = iconKey,
                    colorHex = colorHex,
                    isCustom = true
                )
            )
        }
    }

    suspend fun deleteCustomCategory(category: CategoryModel) {
        if (!category.isCustom) return
        database.withTransaction {
            val all = categoryDao.getAllOnce()
            val fallback = all.firstOrNull {
                it.type == category.type.name && !it.isCustom && it.id != category.id
            } ?: all.firstOrNull { it.type == category.type.name && it.id != category.id }
            if (fallback != null) {
                transactionDao.reassignCategory(category.id, fallback.id)
            }
            categoryDao.deleteCustomCategory(category.id)
        }
    }

    suspend fun updateBusinessName(name: String) = prefs.updateBusinessName(name)

    suspend fun updateStartingBalance(balanceMinor: Long, startingDateEpochDay: Long) {
        require(balanceMinor >= 0L) { "Starting balance cannot be negative" }
        prefs.updateStartingBalance(balanceMinor, startingDateEpochDay)
    }

    suspend fun updateCurrency(currency: CurrencyOption) = prefs.updateCurrency(currency)
    suspend fun updateLanguage(language: AppLanguage) = prefs.updateLanguage(language)
    suspend fun updateThemeMode(themeMode: ThemeMode) = prefs.updateThemeMode(themeMode)
    suspend fun updateThemeSkin(skin: AppThemeSkin) = prefs.updateThemeSkin(skin)
    suspend fun addCustomTag(tag: String) = prefs.addCustomTag(tag)
    suspend fun setPin(pin: String) = prefs.setPin(pin)
    suspend fun disablePin() = prefs.disablePin()
    suspend fun verifyPin(pin: String): Boolean = prefs.verifyPin(pin)

    suspend fun exportCsv(outputStream: OutputStream) = withContext(Dispatchers.IO) {
        val settings = prefs.getSettingsOnce()
        val txs = transactionDao.getAllWithCategoryOnce().map { it.toDomain() }
        val today = DateUtils.todayEpochDay()
        val summary = LedgerCalculator.computeDashboardSummary(txs, settings, today)
        val ledger = LedgerCalculator.computeDailyLedger(txs, settings, today)
        ExportBackupEngine.writeCsv(outputStream, txs, ledger, summary, settings)
    }

    suspend fun exportXlsx(outputStream: OutputStream) = withContext(Dispatchers.IO) {
        val settings = prefs.getSettingsOnce()
        val txs = transactionDao.getAllWithCategoryOnce().map { it.toDomain() }
        val today = DateUtils.todayEpochDay()
        val summary = LedgerCalculator.computeDashboardSummary(txs, settings, today)
        val ledger = LedgerCalculator.computeDailyLedger(txs, settings, today)
        ExportBackupEngine.writeXlsx(outputStream, txs, ledger, summary, settings)
    }

    suspend fun exportMonthlyPdf(outputStream: OutputStream, year: Int, month: Int) = withContext(Dispatchers.IO) {
        val settings = prefs.getSettingsOnce()
        val txs = transactionDao.getAllWithCategoryOnce().map { it.toDomain() }
        val today = DateUtils.todayEpochDay()
        val report = LedgerCalculator.computeMonthlySummaryReport(txs, settings, year, month)
        MonthlyPdfExporter.writeMonthlyReportPdf(outputStream, report, settings, today)
    }

    suspend fun createBackupJson(): String = withContext(Dispatchers.IO) {
        val settings = prefs.getSettingsOnce()
        val categories = categoryDao.getAllOnce().map { it.toDomain() }
        val txs = transactionDao.getAllWithCategoryOnce().map { it.toDomain() }
        ExportBackupEngine.encodeBackupJson(settings, categories, txs)
    }

    suspend fun restoreFromBackupJson(rawJson: String) = withContext(Dispatchers.IO) {
        val payload: BackupPayload = ExportBackupEngine.decodeBackupJson(rawJson)
        database.withTransaction {
            transactionDao.deleteAll()
            categoryDao.deleteAll()

            val categoriesToInsert = if (payload.categories.isEmpty()) {
                HisabDatabase.defaultCategories()
            } else {
                payload.categories.map {
                    CategoryEntity(
                        id = it.id,
                        nameEn = it.nameEn,
                        nameBn = it.nameBn,
                        type = it.type.name,
                        iconKey = it.iconKey,
                        colorHex = it.colorHex,
                        isCustom = it.isCustom
                    )
                }
            }
            categoryDao.insertAll(categoriesToInsert)

            val validCatIds = categoryDao.getAllOnce().map { it.id }.toSet()
            val fallbackIncome = categoryDao.getAllOnce().first { it.type == "INCOME" }.id
            val fallbackExpense = categoryDao.getAllOnce().first { it.type == "EXPENSE" }.id

            val txEntities = payload.transactions.map { tx ->
                val resolvedCatId = if (tx.categoryId in validCatIds) tx.categoryId
                else if (tx.type == TransactionType.INCOME) fallbackIncome else fallbackExpense
                TransactionEntity(
                    id = 0L,
                    type = tx.type.name,
                    amountMinor = tx.amountMinor,
                    categoryId = resolvedCatId,
                    note = tx.note,
                    partyName = tx.partyName,
                    paymentMethod = tx.paymentMethod.name,
                    businessSource = tx.businessSource.name,
                    tags = encodeTags(sanitizeTags(tx.tags)),
                    dateEpochDay = tx.dateEpochDay,
                    timeMinutes = tx.timeMinutes,
                    createdAt = tx.createdAt,
                    updatedAt = tx.updatedAt
                )
            }
            transactionDao.insertAll(txEntities)
        }
        prefs.updateBusinessName(payload.businessName)
        prefs.updateStartingBalance(payload.startingBalanceMinor, payload.startingDateEpochDay)
        prefs.updateCurrency(payload.currency)
        prefs.updateLanguage(payload.language)
        prefs.updateThemeMode(payload.themeMode)
        prefs.updateThemeSkin(payload.themeSkin)
        prefs.setCustomTags(payload.customTags)
    }

    suspend fun resetAllAccountingData() = withContext(Dispatchers.IO) {
        database.withTransaction {
            transactionDao.deleteAll()
            categoryDao.deleteAll()
            categoryDao.insertAll(HisabDatabase.defaultCategories())
        }
        prefs.resetAccountingSettings()
    }

    private fun sanitizeTags(tags: List<String>): List<String> =
        tags.map { it.trim().removePrefix("#").replace("|", "").trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }

    private fun encodeTags(tags: List<String>): String = tags.joinToString("|")

    private fun decodeTags(raw: String): List<String> =
        if (raw.isBlank()) emptyList()
        else raw.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    private fun CategoryEntity.toDomain(): CategoryModel = CategoryModel(
        id = id,
        nameEn = nameEn,
        nameBn = nameBn,
        type = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.EXPENSE),
        iconKey = iconKey,
        colorHex = colorHex,
        isCustom = isCustom
    )

    private fun TransactionWithCategory.toDomain(): TransactionModel = TransactionModel(
        id = transaction.id,
        type = runCatching { TransactionType.valueOf(transaction.type) }.getOrDefault(TransactionType.EXPENSE),
        amountMinor = transaction.amountMinor,
        categoryId = transaction.categoryId,
        categoryNameEn = category?.nameEn ?: "Other",
        categoryNameBn = category?.nameBn ?: "অন্যান্য",
        categoryIconKey = category?.iconKey ?: "category",
        categoryColorHex = category?.colorHex ?: 0xFF64748BL,
        note = transaction.note,
        partyName = transaction.partyName,
        paymentMethod = PaymentMethod.fromName(transaction.paymentMethod),
        businessSource = BusinessSource.fromName(transaction.businessSource),
        tags = decodeTags(transaction.tags),
        dateEpochDay = transaction.dateEpochDay,
        timeMinutes = transaction.timeMinutes,
        createdAt = transaction.createdAt,
        updatedAt = transaction.updatedAt
    )
}
