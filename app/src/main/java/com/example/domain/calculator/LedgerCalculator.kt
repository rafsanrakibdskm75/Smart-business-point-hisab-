package com.example.domain.calculator

import com.example.domain.model.AccountSettings
import com.example.domain.model.AppLanguage
import com.example.domain.model.CategoryBreakdownItem
import com.example.domain.model.ChartBucket
import com.example.domain.model.DailyLedgerEntry
import com.example.domain.model.DashboardSummary
import com.example.domain.model.MonthlySummaryReport
import com.example.domain.model.ReportPeriod
import com.example.domain.model.ReportSummary
import com.example.domain.model.SourceProfitLossSummary
import com.example.domain.model.TransactionModel
import com.example.domain.model.TransactionType
import com.example.domain.util.CurrencyFormatter
import com.example.domain.util.DateUtils
import java.util.TreeMap

object LedgerCalculator {

    /**
     * Enforces:
     * - Total Balance = Starting Balance + Total Income - Total Expense
     * - Net Profit/Loss = Total Income - Total Expense (never includes Starting Balance)
     */
    fun computeDashboardSummary(
        transactions: List<TransactionModel>,
        settings: AccountSettings,
        todayEpochDay: Long
    ): DashboardSummary {
        var totalIncome = 0L
        var totalExpense = 0L
        var todayIncome = 0L
        var todayExpense = 0L
        var cashNet = 0L
        var digitalBankNet = 0L
        var dueReceivable = 0L
        var duePayable = 0L

        for (tx in transactions) {
            when (tx.type) {
                TransactionType.INCOME -> {
                    totalIncome += tx.amountMinor
                    if (tx.dateEpochDay == todayEpochDay) todayIncome += tx.amountMinor
                    when (tx.paymentMethod) {
                        com.example.domain.model.PaymentMethod.CASH -> cashNet += tx.amountMinor
                        com.example.domain.model.PaymentMethod.MOBILE_BANKING,
                        com.example.domain.model.PaymentMethod.BANK -> digitalBankNet += tx.amountMinor
                        com.example.domain.model.PaymentMethod.DUE -> dueReceivable += tx.amountMinor
                    }
                }
                TransactionType.EXPENSE -> {
                    totalExpense += tx.amountMinor
                    if (tx.dateEpochDay == todayEpochDay) todayExpense += tx.amountMinor
                    when (tx.paymentMethod) {
                        com.example.domain.model.PaymentMethod.CASH -> cashNet -= tx.amountMinor
                        com.example.domain.model.PaymentMethod.MOBILE_BANKING,
                        com.example.domain.model.PaymentMethod.BANK -> digitalBankNet -= tx.amountMinor
                        com.example.domain.model.PaymentMethod.DUE -> duePayable += tx.amountMinor
                    }
                }
            }
        }

        val netProfitLoss = totalIncome - totalExpense
        val currentBalance = settings.startingBalanceMinor + netProfitLoss
        val todayNet = todayIncome - todayExpense

        return DashboardSummary(
            startingBalanceMinor = settings.startingBalanceMinor,
            startingDateEpochDay = settings.startingDateEpochDay,
            totalIncomeMinor = totalIncome,
            totalExpenseMinor = totalExpense,
            currentBalanceMinor = currentBalance,
            netProfitLossMinor = netProfitLoss,
            todayIncomeMinor = todayIncome,
            todayExpenseMinor = todayExpense,
            todayNetMinor = todayNet,
            cashBalanceMinor = settings.startingBalanceMinor + cashNet,
            digitalBankBalanceMinor = digitalBankNet,
            dueReceivableMinor = dueReceivable,
            duePayableMinor = duePayable,
            sourceBreakdown = buildSourceBreakdown(transactions),
            transactionCount = transactions.size
        )
    }

    /**
     * Computes chronological Daily Ledger where:
     * - Daily Net = Daily Income - Daily Expense
     * - Daily Closing Balance = Daily Opening Balance + Daily Income - Daily Expense
     * - Next day's Opening Balance = Previous day's Closing Balance
     * Returned sorted descending by date (newest first) for display.
     */
    fun computeDailyLedger(
        transactions: List<TransactionModel>,
        settings: AccountSettings,
        todayEpochDay: Long
    ): List<DailyLedgerEntry> {
        val groupedByDay = TreeMap<Long, MutableList<TransactionModel>>()
        for (tx in transactions) {
            groupedByDay.getOrPut(tx.dateEpochDay) { mutableListOf() }.add(tx)
        }

        // Ensure starting date and today are present in the ledger timeline so opening/today rows are visible
        groupedByDay.putIfAbsent(settings.startingDateEpochDay, mutableListOf())
        if (todayEpochDay >= settings.startingDateEpochDay) {
            groupedByDay.putIfAbsent(todayEpochDay, mutableListOf())
        }

        val entriesAscending = ArrayList<DailyLedgerEntry>(groupedByDay.size)
        var runningBalance = 0L
        var startingInjected = false

        for ((epochDay, dayTxs) in groupedByDay) {
            if (!startingInjected && epochDay >= settings.startingDateEpochDay) {
                runningBalance += settings.startingBalanceMinor
                startingInjected = true
            }

            val opening = runningBalance
            var dayIncome = 0L
            var dayExpense = 0L
            for (tx in dayTxs) {
                when (tx.type) {
                    TransactionType.INCOME -> dayIncome += tx.amountMinor
                    TransactionType.EXPENSE -> dayExpense += tx.amountMinor
                }
            }
            val dayNet = dayIncome - dayExpense
            val closing = opening + dayNet
            runningBalance = closing

            entriesAscending.add(
                DailyLedgerEntry(
                    dateEpochDay = epochDay,
                    openingBalanceMinor = opening,
                    incomeMinor = dayIncome,
                    expenseMinor = dayExpense,
                    netMinor = dayNet,
                    closingBalanceMinor = closing,
                    transactionCount = dayTxs.size,
                    isStartingDate = epochDay == settings.startingDateEpochDay
                )
            )
        }

        return entriesAscending.asReversed()
    }

    fun computeReportSummary(
        transactions: List<TransactionModel>,
        period: ReportPeriod,
        anchorEpochDay: Long,
        customStartEpochDay: Long,
        customEndEpochDay: Long
    ): ReportSummary {
        val (rangeStart, rangeEnd) = when (period) {
            ReportPeriod.DAILY -> DateUtils.addDays(anchorEpochDay, -6) to anchorEpochDay
            ReportPeriod.WEEKLY -> DateUtils.addDays(DateUtils.startOfWeekEpochDay(anchorEpochDay), -21) to
                DateUtils.addDays(DateUtils.startOfWeekEpochDay(anchorEpochDay), 6)
            ReportPeriod.MONTHLY -> DateUtils.startOfMonthEpochDay(anchorEpochDay) to
                DateUtils.endOfMonthEpochDay(anchorEpochDay)
            ReportPeriod.YEARLY -> DateUtils.startOfYearEpochDay(anchorEpochDay) to
                DateUtils.endOfYearEpochDay(anchorEpochDay)
            ReportPeriod.CUSTOM -> {
                val s = minOf(customStartEpochDay, customEndEpochDay)
                val e = maxOf(customStartEpochDay, customEndEpochDay)
                s to e
            }
        }

        val inRange = transactions.filter { it.dateEpochDay in rangeStart..rangeEnd }

        var totalIncome = 0L
        var totalExpense = 0L
        for (tx in inRange) {
            when (tx.type) {
                TransactionType.INCOME -> totalIncome += tx.amountMinor
                TransactionType.EXPENSE -> totalExpense += tx.amountMinor
            }
        }

        val netSavings = totalIncome - totalExpense
        val savingsRate = if (totalIncome > 0L) {
            ((netSavings.toDouble() / totalIncome.toDouble()) * 100.0).toFloat()
        } else {
            0f
        }

        val buckets = buildChartBuckets(
            transactions = inRange,
            period = period,
            rangeStart = rangeStart,
            rangeEnd = rangeEnd
        )

        val expenseBreakdown = buildCategoryBreakdown(inRange, TransactionType.EXPENSE, totalExpense)
        val incomeBreakdown = buildCategoryBreakdown(inRange, TransactionType.INCOME, totalIncome)
        val sourceBreakdown = buildSourceBreakdown(inRange)

        return ReportSummary(
            totalIncomeMinor = totalIncome,
            totalExpenseMinor = totalExpense,
            netSavingsMinor = netSavings,
            savingsRatePercent = savingsRate,
            buckets = buckets,
            expenseBreakdown = expenseBreakdown,
            incomeBreakdown = incomeBreakdown,
            sourceBreakdown = sourceBreakdown,
            rangeStartEpochDay = rangeStart,
            rangeEndEpochDay = rangeEnd
        )
    }

    fun availableReportMonths(
        transactions: List<TransactionModel>,
        todayEpochDay: Long
    ): List<Pair<Int, Int>> {
        val set = linkedSetOf<Pair<Int, Int>>()
        val todayParts = DateUtils.toParts(todayEpochDay)
        set.add(todayParts.year to todayParts.month)
        for (tx in transactions) {
            val parts = DateUtils.toParts(tx.dateEpochDay)
            set.add(parts.year to parts.month)
        }
        return set.sortedWith(compareByDescending<Pair<Int, Int>> { it.first }.thenByDescending { it.second })
    }

    fun computeMonthlySummaryReport(
        transactions: List<TransactionModel>,
        settings: AccountSettings,
        year: Int,
        month: Int
    ): MonthlySummaryReport {
        val monthStart = DateUtils.of(year, month, 1)
        val monthEnd = DateUtils.endOfMonthEpochDay(monthStart)

        val prevStart = DateUtils.startOfMonthEpochDay(DateUtils.addMonths(monthStart, -1))
        val prevEnd = DateUtils.endOfMonthEpochDay(prevStart)

        val inMonth = transactions.filter { it.dateEpochDay in monthStart..monthEnd }
        val inPrevMonth = transactions.filter { it.dateEpochDay in prevStart..prevEnd }

        var totalIncome = 0L
        var totalExpense = 0L
        for (tx in inMonth) {
            when (tx.type) {
                TransactionType.INCOME -> totalIncome += tx.amountMinor
                TransactionType.EXPENSE -> totalExpense += tx.amountMinor
            }
        }
        val netProfitLoss = totalIncome - totalExpense
        val profitMargin = when {
            totalIncome > 0L -> ((netProfitLoss.toDouble() / totalIncome.toDouble()) * 100.0).toFloat()
            totalExpense > 0L -> -100f
            else -> 0f
        }

        var prevIncome = 0L
        var prevExpense = 0L
        for (tx in inPrevMonth) {
            when (tx.type) {
                TransactionType.INCOME -> prevIncome += tx.amountMinor
                TransactionType.EXPENSE -> prevExpense += tx.amountMinor
            }
        }
        val prevNet = prevIncome - prevExpense

        // Compute opening balance right before monthStart
        var openingBalance = if (settings.startingDateEpochDay < monthStart) settings.startingBalanceMinor else 0L
        for (tx in transactions) {
            if (tx.dateEpochDay < monthStart) {
                when (tx.type) {
                    TransactionType.INCOME -> openingBalance += tx.amountMinor
                    TransactionType.EXPENSE -> openingBalance -= tx.amountMinor
                }
            }
        }
        val startingAddedInMonth = if (settings.startingDateEpochDay in monthStart..monthEnd) {
            settings.startingBalanceMinor
        } else {
            0L
        }
        val closingBalance = openingBalance + startingAddedInMonth + netProfitLoss

        // Daily breakdown strictly for this month
        val byDay = TreeMap<Long, MutableList<TransactionModel>>()
        for (tx in inMonth) {
            byDay.getOrPut(tx.dateEpochDay) { mutableListOf() }.add(tx)
        }
        val dailyAsc = ArrayList<DailyLedgerEntry>(byDay.size)
        var running = openingBalance
        var startingInjected = settings.startingDateEpochDay < monthStart
        var profitableDays = 0
        var lossDays = 0
        for ((day, dayTxs) in byDay) {
            if (!startingInjected && day >= settings.startingDateEpochDay) {
                running += settings.startingBalanceMinor
                startingInjected = true
            }
            val dayOpen = running
            var dInc = 0L
            var dExp = 0L
            for (tx in dayTxs) {
                when (tx.type) {
                    TransactionType.INCOME -> dInc += tx.amountMinor
                    TransactionType.EXPENSE -> dExp += tx.amountMinor
                }
            }
            val dNet = dInc - dExp
            if (dNet > 0L) profitableDays++ else if (dNet < 0L) lossDays++
            val dClose = dayOpen + dNet
            running = dClose
            dailyAsc.add(
                DailyLedgerEntry(
                    dateEpochDay = day,
                    openingBalanceMinor = dayOpen,
                    incomeMinor = dInc,
                    expenseMinor = dExp,
                    netMinor = dNet,
                    closingBalanceMinor = dClose,
                    transactionCount = dayTxs.size,
                    isStartingDate = day == settings.startingDateEpochDay
                )
            )
        }

        val activeDays = byDay.size
        val avgIncome = if (activeDays > 0) totalIncome / activeDays else 0L
        val avgExpense = if (activeDays > 0) totalExpense / activeDays else 0L

        return MonthlySummaryReport(
            year = year,
            month = month,
            rangeStartEpochDay = monthStart,
            rangeEndEpochDay = monthEnd,
            openingBalanceMinor = openingBalance,
            closingBalanceMinor = closingBalance,
            totalIncomeMinor = totalIncome,
            totalExpenseMinor = totalExpense,
            netProfitLossMinor = netProfitLoss,
            profitMarginPercent = profitMargin,
            prevMonthIncomeMinor = prevIncome,
            prevMonthExpenseMinor = prevExpense,
            prevMonthNetMinor = prevNet,
            incomeChangePercent = computePercentDelta(totalIncome, prevIncome),
            expenseChangePercent = computePercentDelta(totalExpense, prevExpense),
            activeDaysCount = activeDays,
            transactionCount = inMonth.size,
            avgDailyIncomeMinor = avgIncome,
            avgDailyExpenseMinor = avgExpense,
            profitableDaysCount = profitableDays,
            lossDaysCount = lossDays,
            incomeBreakdown = buildCategoryBreakdown(inMonth, TransactionType.INCOME, totalIncome),
            expenseBreakdown = buildCategoryBreakdown(inMonth, TransactionType.EXPENSE, totalExpense),
            sourceBreakdown = buildSourceBreakdown(inMonth),
            dailyEntries = dailyAsc.asReversed()
        )
    }

    private fun computePercentDelta(current: Long, previous: Long): Float? {
        if (previous <= 0L) return null
        return (((current - previous).toDouble() / previous.toDouble()) * 100.0).toFloat()
    }

    private fun buildChartBuckets(
        transactions: List<TransactionModel>,
        period: ReportPeriod,
        rangeStart: Long,
        rangeEnd: Long
    ): List<ChartBucket> {
        return when (period) {
            ReportPeriod.DAILY -> {
                val list = mutableListOf<ChartBucket>()
                var day = rangeStart
                while (day <= rangeEnd) {
                    val dayTxs = transactions.filter { it.dateEpochDay == day }
                    val inc = dayTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor }
                    val exp = dayTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }
                    list.add(
                        ChartBucket(
                            labelEn = DateUtils.formatShortDate(day, AppLanguage.EN),
                            labelBn = DateUtils.formatShortDate(day, AppLanguage.BN),
                            incomeMinor = inc,
                            expenseMinor = exp,
                            netMinor = inc - exp
                        )
                    )
                    day++
                }
                list
            }
            ReportPeriod.WEEKLY -> {
                val list = mutableListOf<ChartBucket>()
                var wStart = rangeStart
                var weekIndex = 1
                while (wStart <= rangeEnd) {
                    val wEnd = minOf(wStart + 6, rangeEnd)
                    val wTxs = transactions.filter { it.dateEpochDay in wStart..wEnd }
                    val inc = wTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor }
                    val exp = wTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }
                    list.add(
                        ChartBucket(
                            labelEn = "W$weekIndex (${DateUtils.formatShortDate(wStart, AppLanguage.EN)})",
                            labelBn = "সপ্তাহ ${CurrencyFormatter.toBanglaDigits(weekIndex.toString())}",
                            incomeMinor = inc,
                            expenseMinor = exp,
                            netMinor = inc - exp
                        )
                    )
                    wStart += 7
                    weekIndex++
                }
                list
            }
            ReportPeriod.MONTHLY -> {
                // Split month into 4-5 weekly slices for clean chart readability
                val list = mutableListOf<ChartBucket>()
                var cursor = rangeStart
                var part = 1
                while (cursor <= rangeEnd) {
                    val end = minOf(cursor + 6, rangeEnd)
                    val sliceTxs = transactions.filter { it.dateEpochDay in cursor..end }
                    val inc = sliceTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor }
                    val exp = sliceTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }
                    val d1 = DateUtils.toParts(cursor).day
                    val d2 = DateUtils.toParts(end).day
                    list.add(
                        ChartBucket(
                            labelEn = "$d1-$d2",
                            labelBn = "${CurrencyFormatter.toBanglaDigits(d1.toString())}-${CurrencyFormatter.toBanglaDigits(d2.toString())}",
                            incomeMinor = inc,
                            expenseMinor = exp,
                            netMinor = inc - exp
                        )
                    )
                    cursor = end + 1
                    part++
                }
                list
            }
            ReportPeriod.YEARLY -> {
                val year = DateUtils.toParts(rangeStart).year
                (1..12).map { m ->
                    val mStart = DateUtils.of(year, m, 1)
                    val mEnd = DateUtils.endOfMonthEpochDay(mStart)
                    val mTxs = transactions.filter { it.dateEpochDay in mStart..mEnd }
                    val inc = mTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor }
                    val exp = mTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }
                    ChartBucket(
                        labelEn = DateUtils.shortMonthLabel(m, AppLanguage.EN),
                        labelBn = DateUtils.shortMonthLabel(m, AppLanguage.BN),
                        incomeMinor = inc,
                        expenseMinor = exp,
                        netMinor = inc - exp
                    )
                }
            }
            ReportPeriod.CUSTOM -> {
                val totalDays = (rangeEnd - rangeStart + 1).coerceAtLeast(1L)
                if (totalDays <= 10L) {
                    val list = mutableListOf<ChartBucket>()
                    var day = rangeStart
                    while (day <= rangeEnd) {
                        val dayTxs = transactions.filter { it.dateEpochDay == day }
                        val inc = dayTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor }
                        val exp = dayTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }
                        list.add(
                            ChartBucket(
                                labelEn = DateUtils.formatShortDate(day, AppLanguage.EN),
                                labelBn = DateUtils.formatShortDate(day, AppLanguage.BN),
                                incomeMinor = inc,
                                expenseMinor = exp,
                                netMinor = inc - exp
                            )
                        )
                        day++
                    }
                    list
                } else {
                    val bucketCount = 6
                    val step = ((totalDays + bucketCount - 1) / bucketCount).coerceAtLeast(1L)
                    val list = mutableListOf<ChartBucket>()
                    var cursor = rangeStart
                    while (cursor <= rangeEnd) {
                        val end = minOf(cursor + step - 1, rangeEnd)
                        val sliceTxs = transactions.filter { it.dateEpochDay in cursor..end }
                        val inc = sliceTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor }
                        val exp = sliceTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }
                        list.add(
                            ChartBucket(
                                labelEn = DateUtils.formatShortDate(cursor, AppLanguage.EN),
                                labelBn = DateUtils.formatShortDate(cursor, AppLanguage.BN),
                                incomeMinor = inc,
                                expenseMinor = exp,
                                netMinor = inc - exp
                            )
                        )
                        cursor = end + 1
                    }
                    list
                }
            }
        }
    }

    private fun buildSourceBreakdown(transactions: List<TransactionModel>): List<SourceProfitLossSummary> {
        if (transactions.isEmpty()) return emptyList()
        return transactions
            .groupBy { it.businessSource }
            .map { (source, items) ->
                var inc = 0L
                var exp = 0L
                for (tx in items) {
                    when (tx.type) {
                        TransactionType.INCOME -> inc += tx.amountMinor
                        TransactionType.EXPENSE -> exp += tx.amountMinor
                    }
                }
                SourceProfitLossSummary(
                    source = source,
                    incomeMinor = inc,
                    expenseMinor = exp,
                    netProfitLossMinor = inc - exp,
                    transactionCount = items.size
                )
            }
            .sortedByDescending { it.incomeMinor + it.expenseMinor }
    }

    private fun buildCategoryBreakdown(
        transactions: List<TransactionModel>,
        type: TransactionType,
        totalForType: Long
    ): List<CategoryBreakdownItem> {
        if (totalForType <= 0L) return emptyList()
        return transactions
            .filter { it.type == type }
            .groupBy { it.categoryId }
            .map { (categoryId, items) ->
                val sum = items.sumOf { it.amountMinor }
                val sample = items.first()
                CategoryBreakdownItem(
                    categoryId = categoryId,
                    nameEn = sample.categoryNameEn,
                    nameBn = sample.categoryNameBn,
                    colorHex = sample.categoryColorHex,
                    iconKey = sample.categoryIconKey,
                    amountMinor = sum,
                    percentage = ((sum.toDouble() / totalForType.toDouble()) * 100.0).toFloat()
                )
            }
            .sortedByDescending { it.amountMinor }
    }
}
