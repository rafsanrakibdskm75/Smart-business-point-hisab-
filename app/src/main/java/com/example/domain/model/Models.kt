package com.example.domain.model

enum class TransactionType {
    INCOME,
    EXPENSE
}

enum class PaymentMethod(
    val nameEn: String,
    val nameBn: String
) {
    CASH("Cash", "নগদ"),
    MOBILE_BANKING("Mobile Pay", "বিকাশ/নগদ"),
    BANK("Bank / Card", "ব্যাংক/কার্ড"),
    DUE("Credit / Due", "বাকি");

    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.BN) nameBn else nameEn

    companion object {
        fun fromName(name: String?): PaymentMethod =
            entries.firstOrNull { it.name == name } ?: CASH
    }
}

enum class BusinessSource(
    val nameEn: String,
    val nameBn: String,
    val colorHex: Long
) {
    BKASH_AGENT("bKash Agent", "বিকাশ এজেন্ট", 0xFFE2136EL),
    BKASH_PERSONAL("bKash Personal", "বিকাশ পার্সোনাল", 0xFFC2185BL),
    NAGAD_AGENT("Nagad Agent", "নগদ এজেন্ট", 0xFFF26522L),
    NAGAD_PERSONAL("Nagad Personal", "নগদ পার্সোনাল", 0xFFE65100L),
    GP("GP (Grameenphone)", "জিপি (গ্রামীণফোন)", 0xFF0078D4L),
    ROBI("Robi", "রবি", 0xFFE30613L),
    BANGLALINK("Banglalink", "বাংলালিংক", 0xFFF36F21L),
    AIRTEL("Airtel", "এয়ারটেল", 0xFFD91E2AL),
    TELETALK("Teletalk", "টেলিটক", 0xFF008B45L),
    ROCKET_UPAY("Rocket / Upay", "রকেট / উপায়", 0xFF8B2D8BL),
    OTHER_EARNINGS("Other Earnings", "অন্যান্য আয়", 0xFF0D9488L),
    GENERAL("General / Shop", "সাধারণ / দোকান", 0xFF475569L);

    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.BN) nameBn else nameEn

    companion object {
        fun fromName(name: String?): BusinessSource =
            entries.firstOrNull { it.name == name } ?: GENERAL
    }
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

/**
 * Built-in ReSkin presets. Developers can add a new skin by appending an entry here
 * and registering its palette in [com.example.ui.theme.HisabSkinRegistry].
 */
enum class AppThemeSkin(
    val id: String,
    val nameEn: String,
    val nameBn: String
) {
    EMERALD("emerald", "Emerald Fintech", "এমারেল্ড ফিনটেক"),
    ROYAL_INDIGO("royal_indigo", "Royal Indigo", "রয়্যাল ইন্ডিগো"),
    WARM_TERRACOTTA("warm_terracotta", "Warm Ledger", "ওয়ার্ম লেজার"),
    OCEAN_TEAL("ocean_teal", "Ocean Teal", "ওশান টিল"),
    CRIMSON_ROSE("crimson_rose", "Crimson Rose", "ক্রিমসন রোজ"),
    MIDNIGHT_GOLD("midnight_gold", "Obsidian Gold", "অবসিডিয়ান গোল্ড");

    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.BN) nameBn else nameEn

    companion object {
        fun fromId(id: String?): AppThemeSkin =
            entries.firstOrNull { it.id == id } ?: EMERALD
    }
}

enum class AppLanguage(val code: String, val displayName: String) {
    EN("en", "English"),
    BN("bn", "বাংলা");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class CurrencyOption(
    val code: String,
    val symbol: String,
    val nameEn: String,
    val nameBn: String
) {
    BDT("BDT", "৳", "Bangladeshi Taka", "বাংলাদেশি টাকা"),
    USD("USD", "$", "US Dollar", "মার্কিন ডলার"),
    EUR("EUR", "€", "Euro", "ইউরো"),
    GBP("GBP", "£", "British Pound", "ব্রিটিশ পাউন্ড"),
    INR("INR", "₹", "Indian Rupee", "ভারতীয় রুপি"),
    SAR("SAR", "﷼", "Saudi Riyal", "সৌদি রিয়াল");

    companion object {
        fun fromCode(code: String?): CurrencyOption =
            entries.firstOrNull { it.code == code } ?: BDT
    }
}

enum class DateFilterPreset {
    ALL,
    TODAY,
    YESTERDAY,
    THIS_WEEK,
    THIS_MONTH,
    CUSTOM_DATE,
    CUSTOM_RANGE
}

enum class ReportPeriod {
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY,
    CUSTOM
}

data class CategoryModel(
    val id: Long,
    val nameEn: String,
    val nameBn: String,
    val type: TransactionType,
    val iconKey: String,
    val colorHex: Long,
    val isCustom: Boolean
) {
    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.BN && nameBn.isNotBlank()) nameBn else nameEn
}

data class TransactionModel(
    val id: Long,
    val type: TransactionType,
    val amountMinor: Long,
    val categoryId: Long,
    val categoryNameEn: String,
    val categoryNameBn: String,
    val categoryIconKey: String,
    val categoryColorHex: Long,
    val note: String,
    val partyName: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val businessSource: BusinessSource = BusinessSource.GENERAL,
    val tags: List<String> = emptyList(),
    val dateEpochDay: Long,
    val timeMinutes: Int?,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun localizedCategoryName(language: AppLanguage): String =
        if (language == AppLanguage.BN && categoryNameBn.isNotBlank()) categoryNameBn else categoryNameEn
}

data class AccountSettings(
    val businessName: String = "",
    val startingBalanceMinor: Long,
    val startingDateEpochDay: Long,
    val currency: CurrencyOption,
    val language: AppLanguage,
    val themeMode: ThemeMode,
    val themeSkin: AppThemeSkin = AppThemeSkin.EMERALD,
    val customTags: List<String> = emptyList(),
    val pinEnabled: Boolean,
    val hasStartingBalanceConfigured: Boolean
)

data class SourceProfitLossSummary(
    val source: BusinessSource,
    val incomeMinor: Long,
    val expenseMinor: Long,
    val netProfitLossMinor: Long,
    val transactionCount: Int
)

data class DashboardSummary(
    val startingBalanceMinor: Long,
    val startingDateEpochDay: Long,
    val totalIncomeMinor: Long,
    val totalExpenseMinor: Long,
    val currentBalanceMinor: Long,
    val netProfitLossMinor: Long,
    val todayIncomeMinor: Long,
    val todayExpenseMinor: Long,
    val todayNetMinor: Long,
    val cashBalanceMinor: Long = 0L,
    val digitalBankBalanceMinor: Long = 0L,
    val dueReceivableMinor: Long = 0L,
    val duePayableMinor: Long = 0L,
    val sourceBreakdown: List<SourceProfitLossSummary> = emptyList(),
    val transactionCount: Int
)

data class DailyLedgerEntry(
    val dateEpochDay: Long,
    val openingBalanceMinor: Long,
    val incomeMinor: Long,
    val expenseMinor: Long,
    val netMinor: Long,
    val closingBalanceMinor: Long,
    val transactionCount: Int,
    val isStartingDate: Boolean
)

data class ChartBucket(
    val labelEn: String,
    val labelBn: String,
    val incomeMinor: Long,
    val expenseMinor: Long,
    val netMinor: Long
) {
    fun localizedLabel(language: AppLanguage): String =
        if (language == AppLanguage.BN) labelBn else labelEn
}

data class CategoryBreakdownItem(
    val categoryId: Long,
    val nameEn: String,
    val nameBn: String,
    val colorHex: Long,
    val iconKey: String,
    val amountMinor: Long,
    val percentage: Float
) {
    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.BN && nameBn.isNotBlank()) nameBn else nameEn
}

data class ReportSummary(
    val totalIncomeMinor: Long,
    val totalExpenseMinor: Long,
    val netSavingsMinor: Long,
    val savingsRatePercent: Float,
    val buckets: List<ChartBucket>,
    val expenseBreakdown: List<CategoryBreakdownItem>,
    val incomeBreakdown: List<CategoryBreakdownItem>,
    val sourceBreakdown: List<SourceProfitLossSummary> = emptyList(),
    val rangeStartEpochDay: Long,
    val rangeEndEpochDay: Long
)

data class MonthlySummaryReport(
    val year: Int,
    val month: Int,
    val rangeStartEpochDay: Long,
    val rangeEndEpochDay: Long,
    val openingBalanceMinor: Long,
    val closingBalanceMinor: Long,
    val totalIncomeMinor: Long,
    val totalExpenseMinor: Long,
    val netProfitLossMinor: Long,
    val profitMarginPercent: Float,
    val prevMonthIncomeMinor: Long,
    val prevMonthExpenseMinor: Long,
    val prevMonthNetMinor: Long,
    val incomeChangePercent: Float?,
    val expenseChangePercent: Float?,
    val activeDaysCount: Int,
    val transactionCount: Int,
    val avgDailyIncomeMinor: Long,
    val avgDailyExpenseMinor: Long,
    val profitableDaysCount: Int,
    val lossDaysCount: Int,
    val incomeBreakdown: List<CategoryBreakdownItem>,
    val expenseBreakdown: List<CategoryBreakdownItem>,
    val sourceBreakdown: List<SourceProfitLossSummary>,
    val dailyEntries: List<DailyLedgerEntry>
)
