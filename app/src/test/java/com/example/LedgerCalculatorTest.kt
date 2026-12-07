package com.example

import com.example.domain.calculator.LedgerCalculator
import com.example.domain.model.AccountSettings
import com.example.domain.model.AppLanguage
import com.example.domain.model.CurrencyOption
import com.example.domain.model.ReportPeriod
import com.example.domain.model.ThemeMode
import com.example.domain.model.TransactionModel
import com.example.domain.model.TransactionType
import com.example.domain.util.CurrencyFormatter
import com.example.domain.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LedgerCalculatorTest {

    private fun sampleTx(
        id: Long,
        type: TransactionType,
        amountMinor: Long,
        dateEpochDay: Long,
        categoryId: Long = 1L,
        paymentMethod: com.example.domain.model.PaymentMethod = com.example.domain.model.PaymentMethod.CASH,
        businessSource: com.example.domain.model.BusinessSource = com.example.domain.model.BusinessSource.GENERAL
    ) = TransactionModel(
        id = id,
        type = type,
        amountMinor = amountMinor,
        categoryId = categoryId,
        categoryNameEn = "Test",
        categoryNameBn = "পরীক্ষা",
        categoryIconKey = "category",
        categoryColorHex = 0xFF059669L,
        note = "Entry $id",
        partyName = "",
        paymentMethod = paymentMethod,
        businessSource = businessSource,
        dateEpochDay = dateEpochDay,
        timeMinutes = null,
        createdAt = 0L,
        updatedAt = 0L
    )

    @Test
    fun `currency parser handles decimals, bangla digits, and rejects invalid inputs`() {
        assertEquals(200000L, CurrencyFormatter.parseAmountToMinor("2000"))
        assertEquals(125050L, CurrencyFormatter.parseAmountToMinor("1,250.50"))
        assertEquals(150075L, CurrencyFormatter.parseAmountToMinor("১৫০০.৭৫"))
        assertNull(CurrencyFormatter.parseAmountToMinor("-100"))
        assertNull(CurrencyFormatter.parseAmountToMinor("12.345"))
        assertNull(CurrencyFormatter.parseAmountToMinor("abc"))
        assertNull(CurrencyFormatter.parseAmountToMinor(""))
    }

    @Test
    fun `dashboard summary keeps starting balance separate from net profit loss`() {
        val dec07 = DateUtils.of(2026, 12, 7)
        val dec08 = DateUtils.of(2026, 12, 8)
        val settings = AccountSettings(
            startingBalanceMinor = 5000_00L,
            startingDateEpochDay = dec07,
            currency = CurrencyOption.BDT,
            language = AppLanguage.EN,
            themeMode = ThemeMode.LIGHT,
            pinEnabled = false,
            hasStartingBalanceConfigured = true
        )
        val txs = listOf(
            sampleTx(1, TransactionType.INCOME, 2000_00L, dec07),
            sampleTx(2, TransactionType.EXPENSE, 500_00L, dec07),
            sampleTx(3, TransactionType.INCOME, 1000_00L, dec08),
            sampleTx(4, TransactionType.EXPENSE, 300_00L, dec08)
        )

        val summary = LedgerCalculator.computeDashboardSummary(txs, settings, dec08)
        assertEquals(5000_00L, summary.startingBalanceMinor)
        assertEquals(3000_00L, summary.totalIncomeMinor)
        assertEquals(800_00L, summary.totalExpenseMinor)
        // Net Profit/Loss = Total Income - Total Expense (never includes Starting Balance)
        assertEquals(2200_00L, summary.netProfitLossMinor)
        // Current Balance = Starting Balance + Total Income - Total Expense
        assertEquals(7200_00L, summary.currentBalanceMinor)
        assertEquals(1000_00L, summary.todayIncomeMinor)
        assertEquals(300_00L, summary.todayExpenseMinor)
        assertEquals(700_00L, summary.todayNetMinor)
    }

    @Test
    fun `dashboard summary breaks down cash drawer, digital bank, and credit due`() {
        val dec07 = DateUtils.of(2026, 12, 7)
        val settings = AccountSettings(
            businessName = "Rahman Store",
            startingBalanceMinor = 1000_00L,
            startingDateEpochDay = dec07,
            currency = CurrencyOption.BDT,
            language = AppLanguage.EN,
            themeMode = ThemeMode.LIGHT,
            pinEnabled = false,
            hasStartingBalanceConfigured = true
        )
        val txs = listOf(
            sampleTx(1, TransactionType.INCOME, 2000_00L, dec07, paymentMethod = com.example.domain.model.PaymentMethod.CASH),
            sampleTx(2, TransactionType.EXPENSE, 500_00L, dec07, paymentMethod = com.example.domain.model.PaymentMethod.CASH),
            sampleTx(3, TransactionType.INCOME, 1500_00L, dec07, paymentMethod = com.example.domain.model.PaymentMethod.MOBILE_BANKING),
            sampleTx(4, TransactionType.EXPENSE, 300_00L, dec07, paymentMethod = com.example.domain.model.PaymentMethod.BANK),
            sampleTx(5, TransactionType.INCOME, 800_00L, dec07, paymentMethod = com.example.domain.model.PaymentMethod.DUE),
            sampleTx(6, TransactionType.EXPENSE, 200_00L, dec07, paymentMethod = com.example.domain.model.PaymentMethod.DUE)
        )

        val summary = LedgerCalculator.computeDashboardSummary(txs, settings, dec07)
        assertEquals(2500_00L, summary.cashBalanceMinor)
        assertEquals(1200_00L, summary.digitalBankBalanceMinor)
        assertEquals(800_00L, summary.dueReceivableMinor)
        assertEquals(200_00L, summary.duePayableMinor)
        assertEquals(
            summary.currentBalanceMinor,
            summary.cashBalanceMinor + summary.digitalBankBalanceMinor + (summary.dueReceivableMinor - summary.duePayableMinor)
        )
    }

    @Test
    fun `daily ledger carries forward closing balance to next day opening balance`() {
        val dec07 = DateUtils.of(2026, 12, 7)
        val dec08 = DateUtils.of(2026, 12, 8)
        val settings = AccountSettings(
            startingBalanceMinor = 1000_00L,
            startingDateEpochDay = dec07,
            currency = CurrencyOption.BDT,
            language = AppLanguage.EN,
            themeMode = ThemeMode.SYSTEM,
            pinEnabled = false,
            hasStartingBalanceConfigured = true
        )
        val txs = listOf(
            sampleTx(1, TransactionType.INCOME, 2000_00L, dec07),
            sampleTx(2, TransactionType.EXPENSE, 500_00L, dec07),
            sampleTx(3, TransactionType.INCOME, 1000_00L, dec08),
            sampleTx(4, TransactionType.EXPENSE, 300_00L, dec08)
        )

        val ledger = LedgerCalculator.computeDailyLedger(txs, settings, dec08)
        // Sorted descending: index 0 is dec08, index 1 is dec07
        assertEquals(2, ledger.size)

        val dayDec07 = ledger[1]
        assertEquals(dec07, dayDec07.dateEpochDay)
        assertEquals(1000_00L, dayDec07.openingBalanceMinor)
        assertEquals(2000_00L, dayDec07.incomeMinor)
        assertEquals(500_00L, dayDec07.expenseMinor)
        assertEquals(1500_00L, dayDec07.netMinor)
        assertEquals(2500_00L, dayDec07.closingBalanceMinor)

        val dayDec08 = ledger[0]
        assertEquals(dec08, dayDec08.dateEpochDay)
        assertEquals(dayDec07.closingBalanceMinor, dayDec08.openingBalanceMinor)
        assertEquals(1000_00L, dayDec08.incomeMinor)
        assertEquals(300_00L, dayDec08.expenseMinor)
        assertEquals(700_00L, dayDec08.netMinor)
        assertEquals(3200_00L, dayDec08.closingBalanceMinor)
    }

    @Test
    fun `report calculator aggregates category breakdown and savings rate`() {
        val dec07 = DateUtils.of(2026, 12, 7)
        val txs = listOf(
            sampleTx(1, TransactionType.INCOME, 4000_00L, dec07, categoryId = 1L),
            sampleTx(2, TransactionType.EXPENSE, 1000_00L, dec07, categoryId = 2L)
        )
        val report = LedgerCalculator.computeReportSummary(
            transactions = txs,
            period = ReportPeriod.MONTHLY,
            anchorEpochDay = dec07,
            customStartEpochDay = dec07,
            customEndEpochDay = dec07
        )
        assertEquals(4000_00L, report.totalIncomeMinor)
        assertEquals(1000_00L, report.totalExpenseMinor)
        assertEquals(3000_00L, report.netSavingsMinor)
        assertEquals(75.0f, report.savingsRatePercent, 0.1f)
        assertEquals(1, report.expenseBreakdown.size)
        assertEquals(100.0f, report.expenseBreakdown.first().percentage, 0.1f)
    }

    @Test
    fun `dashboard and report aggregate profit and loss per telecom and MFS source`() {
        val dec07 = DateUtils.of(2026, 12, 7)
        val settings = AccountSettings(
            businessName = "Dhaka Telecom",
            startingBalanceMinor = 5000_00L,
            startingDateEpochDay = dec07,
            currency = CurrencyOption.BDT,
            language = AppLanguage.EN,
            themeMode = ThemeMode.LIGHT,
            pinEnabled = false,
            hasStartingBalanceConfigured = true
        )
        val txs = listOf(
            sampleTx(1, TransactionType.INCOME, 1200_00L, dec07, businessSource = com.example.domain.model.BusinessSource.BKASH_AGENT),
            sampleTx(2, TransactionType.EXPENSE, 200_00L, dec07, businessSource = com.example.domain.model.BusinessSource.BKASH_AGENT),
            sampleTx(3, TransactionType.INCOME, 800_00L, dec07, businessSource = com.example.domain.model.BusinessSource.GP),
            sampleTx(4, TransactionType.INCOME, 300_00L, dec07, businessSource = com.example.domain.model.BusinessSource.NAGAD_PERSONAL),
            sampleTx(5, TransactionType.EXPENSE, 450_00L, dec07, businessSource = com.example.domain.model.BusinessSource.NAGAD_PERSONAL)
        )

        val summary = LedgerCalculator.computeDashboardSummary(txs, settings, dec07)
        val bkash = summary.sourceBreakdown.first { it.source == com.example.domain.model.BusinessSource.BKASH_AGENT }
        val gp = summary.sourceBreakdown.first { it.source == com.example.domain.model.BusinessSource.GP }
        val nagad = summary.sourceBreakdown.first { it.source == com.example.domain.model.BusinessSource.NAGAD_PERSONAL }

        assertEquals(1000_00L, bkash.netProfitLossMinor)
        assertEquals(800_00L, gp.netProfitLossMinor)
        assertEquals(-150_00L, nagad.netProfitLossMinor)

        val report = LedgerCalculator.computeReportSummary(
            transactions = txs,
            period = ReportPeriod.DAILY,
            anchorEpochDay = dec07,
            customStartEpochDay = dec07,
            customEndEpochDay = dec07
        )
        assertEquals(3, report.sourceBreakdown.size)
        assertEquals(1650_00L, report.netSavingsMinor)
    }

    @Test
    fun `monthly summary report calculates profit margin, MoM deltas, and rolling balances`() {
        val nov15 = DateUtils.of(2026, 11, 15)
        val dec05 = DateUtils.of(2026, 12, 5)
        val dec06 = DateUtils.of(2026, 12, 6)
        val settings = AccountSettings(
            businessName = "Smart Point",
            startingBalanceMinor = 5000_00L,
            startingDateEpochDay = nov15,
            currency = CurrencyOption.BDT,
            language = AppLanguage.EN,
            themeMode = ThemeMode.LIGHT,
            pinEnabled = false,
            hasStartingBalanceConfigured = true
        )
        val txs = listOf(
            // Nov: +2000, -1000 -> Nov net +1000 -> Dec opening = 5000 + 1000 = 6000
            sampleTx(1, TransactionType.INCOME, 2000_00L, nov15, categoryId = 1L),
            sampleTx(2, TransactionType.EXPENSE, 1000_00L, nov15, categoryId = 2L),
            // Dec 05: +3000, -500 -> daily net +2500 (profitable day)
            sampleTx(3, TransactionType.INCOME, 3000_00L, dec05, categoryId = 1L, businessSource = com.example.domain.model.BusinessSource.BKASH_AGENT),
            sampleTx(4, TransactionType.EXPENSE, 500_00L, dec05, categoryId = 2L, businessSource = com.example.domain.model.BusinessSource.BKASH_AGENT),
            // Dec 06: +1000, -1500 -> daily net -500 (loss day)
            sampleTx(5, TransactionType.INCOME, 1000_00L, dec06, categoryId = 1L, businessSource = com.example.domain.model.BusinessSource.GP),
            sampleTx(6, TransactionType.EXPENSE, 1500_00L, dec06, categoryId = 2L, businessSource = com.example.domain.model.BusinessSource.GP)
        )

        val availableMonths = LedgerCalculator.availableReportMonths(txs, dec06)
        assertEquals(listOf(2026 to 12, 2026 to 11), availableMonths)

        val decReport = LedgerCalculator.computeMonthlySummaryReport(txs, settings, 2026, 12)
        assertEquals(6000_00L, decReport.openingBalanceMinor)
        assertEquals(4000_00L, decReport.totalIncomeMinor)
        assertEquals(2000_00L, decReport.totalExpenseMinor)
        assertEquals(2000_00L, decReport.netProfitLossMinor)
        assertEquals(8000_00L, decReport.closingBalanceMinor)
        assertEquals(50.0f, decReport.profitMarginPercent, 0.1f)
        assertEquals(100.0f, decReport.incomeChangePercent!!, 0.1f)
        assertEquals(100.0f, decReport.expenseChangePercent!!, 0.1f)
        assertEquals(2, decReport.activeDaysCount)
        assertEquals(1, decReport.profitableDaysCount)
        assertEquals(1, decReport.lossDaysCount)
        assertEquals(2000_00L, decReport.avgDailyIncomeMinor)
        assertEquals(1000_00L, decReport.avgDailyExpenseMinor)
        assertEquals(2, decReport.sourceBreakdown.size)
        assertEquals(2, decReport.dailyEntries.size)
    }

    @Test
    fun `negative net profit loss formats with minus sign and reduces end balance`() {
        val dec10 = DateUtils.of(2026, 12, 10)
        val settings = AccountSettings(
            businessName = "Loss Test Point",
            startingBalanceMinor = 5000_00L,
            startingDateEpochDay = dec10,
            currency = CurrencyOption.BDT,
            language = AppLanguage.BN,
            themeMode = ThemeMode.LIGHT,
            pinEnabled = false,
            hasStartingBalanceConfigured = true
        )
        val txs = listOf(
            sampleTx(1, TransactionType.EXPENSE, 6500_00L, dec10, categoryId = 2L),
            sampleTx(2, TransactionType.INCOME, 2000_00L, dec10, categoryId = 1L)
        )

        val summary = LedgerCalculator.computeDashboardSummary(txs, settings, dec10)
        assertEquals(5000_00L, summary.startingBalanceMinor)
        assertEquals(6500_00L, summary.totalExpenseMinor)
        assertEquals(2000_00L, summary.totalIncomeMinor)
        assertEquals(-4500_00L, summary.netProfitLossMinor)
        assertEquals(500_00L, summary.currentBalanceMinor)

        val formattedLoss = CurrencyFormatter.formatMinor(
            summary.netProfitLossMinor,
            CurrencyOption.BDT,
            AppLanguage.BN,
            showPlusSign = true
        )
        assertEquals("-৳ ৪,৫০০", formattedLoss)

        val ledger = LedgerCalculator.computeDailyLedger(txs, settings, dec10)
        assertEquals(1, ledger.size)
        assertEquals(5000_00L, ledger.first().openingBalanceMinor)
        assertEquals(500_00L, ledger.first().closingBalanceMinor)
        assertEquals(-4500_00L, ledger.first().netMinor)
    }
}
