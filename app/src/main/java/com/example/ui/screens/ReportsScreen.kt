package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.CategoryBreakdownItem
import com.example.domain.model.ChartBucket
import com.example.domain.model.CurrencyOption
import com.example.domain.model.ReportPeriod
import com.example.domain.model.SourceProfitLossSummary
import com.example.domain.util.CurrencyFormatter
import com.example.domain.util.DateUtils
import com.example.ui.HisabUiState
import com.example.ui.components.CategoryIconMapper
import com.example.ui.components.HisabDatePickerDialog
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LocalHisabColors
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

@Composable
fun ReportsScreen(
    uiState: HisabUiState,
    onPeriodChange: (ReportPeriod) -> Unit,
    onShiftAnchor: (Int) -> Unit,
    onCustomRangeChange: (Long, Long) -> Unit,
    onOpenMonthlyReport: () -> Unit,
    onQuickShareMonthlyPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val hisabColors = LocalHisabColors.current
    val settings = uiState.settings
    val lang = settings.language
    val currency = settings.currency
    val report = uiState.reportSummary
    val activePeriod = uiState.reportFilters.period

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    if (showStartPicker) {
        HisabDatePickerDialog(
            initialEpochDay = uiState.reportFilters.customStartEpochDay,
            onDismiss = { showStartPicker = false },
            onDateSelected = { newStart ->
                onCustomRangeChange(newStart, uiState.reportFilters.customEndEpochDay)
            }
        )
    }

    if (showEndPicker) {
        HisabDatePickerDialog(
            initialEpochDay = uiState.reportFilters.customEndEpochDay,
            onDismiss = { showEndPicker = false },
            onDateSelected = { newEnd ->
                onCustomRangeChange(uiState.reportFilters.customStartEpochDay, newEnd)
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
                    text = strings.reportsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Monthly Summary Report & PDF Generator Card
            item {
                val monthly = uiState.monthlyReport
                val isProfit = monthly.netProfitLossMinor >= 0L
                val marginColor = if (isProfit) hisabColors.income else hisabColors.expense
                val marginContainer = if (isProfit) hisabColors.incomeContainer else hisabColors.expenseContainer
                val rawMargin = String.format(Locale.US, "%.1f", monthly.profitMarginPercent)
                val marginDisplay = if (lang == AppLanguage.BN) {
                    CurrencyFormatter.toBanglaDigits(rawMargin)
                } else {
                    rawMargin
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reports_monthly_statement_card")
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = strings.monthlyStatementTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = DateUtils.formatMonthYear(monthly.year, monthly.month, lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = marginContainer
                            ) {
                                Text(
                                    text = "${strings.profitMarginLabel}: $marginDisplay%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = marginColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${strings.startingBalance}: ${
                                        CurrencyFormatter.formatMinor(monthly.openingBalanceMinor, currency, lang)
                                    }",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${strings.endBalance}: ${
                                        CurrencyFormatter.formatMinor(monthly.closingBalanceMinor, currency, lang)
                                    }",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                    fontWeight = FontWeight.Bold,
                                    color = if (monthly.closingBalanceMinor < 0L) hisabColors.expense else MaterialTheme.colorScheme.onSurface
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
                                    text = CurrencyFormatter.formatMinor(monthly.totalExpenseMinor, currency, lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = hisabColors.numericFont),
                                    color = hisabColors.expense,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.income,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = CurrencyFormatter.formatMinor(monthly.totalIncomeMinor, currency, lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = hisabColors.numericFont),
                                    color = hisabColors.income,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isProfit) strings.netProfit else strings.netLoss,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = marginColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = CurrencyFormatter.formatMinor(
                                        monthly.netProfitLossMinor,
                                        currency,
                                        lang,
                                        showPlusSign = true
                                    ),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = hisabColors.numericFont),
                                    color = marginColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenMonthlyReport,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_monthly_report_button")
                            ) {
                                Icon(
                                    Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(strings.viewMonthlyReport, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onQuickShareMonthlyPdf,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("quick_share_monthly_pdf_button")
                            ) {
                                Icon(
                                    Icons.Default.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(strings.sharePdf, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Period Selector Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val periods = listOf(
                        ReportPeriod.DAILY to strings.periodDaily,
                        ReportPeriod.WEEKLY to strings.periodWeekly,
                        ReportPeriod.MONTHLY to strings.periodMonthly,
                        ReportPeriod.YEARLY to strings.periodYearly,
                        ReportPeriod.CUSTOM to strings.periodCustom
                    )
                    periods.forEach { (period, label) ->
                        FilterChip(
                            selected = activePeriod == period,
                            onClick = { onPeriodChange(period) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("report_period_${period.name.lowercase()}")
                        )
                    }
                }
            }

            // Period Date Range Navigation or Custom Range Pickers
            item {
                if (activePeriod == ReportPeriod.CUSTOM) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showStartPicker = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${strings.startDate}: ${DateUtils.formatShortDate(report.rangeStartEpochDay, lang)}")
                        }
                        OutlinedButton(
                            onClick = { showEndPicker = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${strings.endDate}: ${DateUtils.formatShortDate(report.rangeEndEpochDay, lang)}")
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, hisabColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { onShiftAnchor(-1) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous")
                            }
                            Text(
                                text = when (activePeriod) {
                                    ReportPeriod.MONTHLY -> {
                                        val parts = DateUtils.toParts(report.rangeStartEpochDay)
                                        DateUtils.formatMonthYear(parts.year, parts.month, lang)
                                    }
                                    ReportPeriod.YEARLY -> {
                                        val year = DateUtils.toParts(report.rangeStartEpochDay).year.toString()
                                        if (lang == AppLanguage.BN) CurrencyFormatter.toBanglaDigits(year) else year
                                    }
                                    else -> "${DateUtils.formatShortDate(report.rangeStartEpochDay, lang)} - ${
                                        DateUtils.formatShortDate(report.rangeEndEpochDay, lang)
                                    }"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            IconButton(onClick = { onShiftAnchor(1) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
                            }
                        }
                    }
                }
            }

            // Total Savings Overview Card
            item {
                val netColor = if (report.netSavingsMinor >= 0) hisabColors.income else hisabColors.expense
                val rateFormatted = if (lang == AppLanguage.BN) {
                    CurrencyFormatter.toBanglaDigits(String.format("%.1f", report.savingsRatePercent))
                } else {
                    String.format("%.1f", report.savingsRatePercent)
                }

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
                                text = strings.savingsOverview,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (report.netSavingsMinor >= 0) hisabColors.incomeContainer else hisabColors.expenseContainer
                            ) {
                                Text(
                                    text = "${strings.savingsRate}: $rateFormatted%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = netColor,
                                    fontWeight = FontWeight.SemiBold,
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
                                    text = CurrencyFormatter.formatMinor(report.totalExpenseMinor, currency, lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = hisabColors.numericFont),
                                    color = hisabColors.expense,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.income,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = CurrencyFormatter.formatMinor(report.totalIncomeMinor, currency, lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = hisabColors.numericFont),
                                    color = hisabColors.income,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (report.netSavingsMinor >= 0L) strings.netProfit else strings.netLoss,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = netColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = CurrencyFormatter.formatMinor(
                                        report.netSavingsMinor,
                                        currency,
                                        lang,
                                        showPlusSign = true
                                    ),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = hisabColors.numericFont),
                                    color = netColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        val ratio = if (report.totalIncomeMinor > 0L) {
                            (report.totalExpenseMinor.toFloat() / report.totalIncomeMinor.toFloat()).coerceIn(0f, 1f)
                        } else if (report.totalExpenseMinor > 0L) 1f else 0f
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = hisabColors.expense,
                            trackColor = hisabColors.incomeContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

            // Income vs Expense Grouped Bar Chart
            item {
                IncomeVsExpenseChartCard(
                    title = strings.incomeVsExpenseChart,
                    buckets = report.buckets,
                    currency = currency,
                    language = lang,
                    emptyText = strings.noChartData
                )
            }

            // Net Profit / Loss Trend Chart
            item {
                NetProfitLossChartCard(
                    title = strings.netProfitLossChart,
                    buckets = report.buckets,
                    currency = currency,
                    language = lang,
                    emptyText = strings.noChartData
                )
            }

            // Service / Operator Profit & Loss Breakdown
            item {
                ServiceProfitLossReportCard(
                    title = strings.serviceProfitLossTitle,
                    items = report.sourceBreakdown,
                    currency = currency,
                    language = lang,
                    emptyText = strings.noChartData
                )
            }

            // Category-Wise Expense Breakdown
            item {
                CategoryBreakdownCard(
                    title = strings.categoryExpenseBreakdown,
                    items = report.expenseBreakdown,
                    currency = currency,
                    language = lang,
                    emptyText = strings.noChartData
                )
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun IncomeVsExpenseChartCard(
    title: String,
    buckets: List<ChartBucket>,
    currency: CurrencyOption,
    language: AppLanguage,
    emptyText: String
) {
    val strings = LocalStrings.current
    val hisabColors = LocalHisabColors.current
    val hasValues = buckets.any { it.incomeMinor > 0L || it.expenseMinor > 0L }
    var selectedIdx by remember(buckets) { mutableIntStateOf(buckets.lastIndex.coerceAtLeast(0)) }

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
                Text(title, style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendDot(color = hisabColors.income, label = strings.income)
                    LegendDot(color = hisabColors.expense, label = strings.expense)
                }
            }

            if (!hasValues) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                val maxVal = max(1L, buckets.maxOf { max(it.incomeMinor, it.expenseMinor) }).toFloat()
                val animProgress by animateFloatAsState(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 450),
                    label = "barAnim"
                )
                val gridColor = hisabColors.cardBorder

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                ) {
                    val slotWidth = size.width / buckets.size.coerceAtLeast(1)
                    val barWidth = (slotWidth * 0.28f).coerceAtMost(24.dp.toPx())
                    val chartHeight = size.height - 8.dp.toPx()

                    // Horizontal subtle guidelines
                    for (step in 0..3) {
                        val y = chartHeight * (step / 3f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    buckets.forEachIndexed { idx, bucket ->
                        val centerX = slotWidth * idx + slotWidth / 2f
                        val incHeight = (bucket.incomeMinor / maxVal) * chartHeight * animProgress
                        val expHeight = (bucket.expenseMinor / maxVal) * chartHeight * animProgress

                        if (incHeight > 0f) {
                            drawRoundRect(
                                color = hisabColors.income,
                                topLeft = Offset(centerX - barWidth - 2.dp.toPx(), chartHeight - incHeight),
                                size = Size(barWidth, incHeight),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                        if (expHeight > 0f) {
                            drawRoundRect(
                                color = hisabColors.expense,
                                topLeft = Offset(centerX + 2.dp.toPx(), chartHeight - expHeight),
                                size = Size(barWidth, expHeight),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                    }
                }

                // Tappable bucket labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    buckets.forEachIndexed { idx, bucket ->
                        val isSelected = idx == selectedIdx
                        Text(
                            text = bucket.localizedLabel(language),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { selectedIdx = idx }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                buckets.getOrNull(selectedIdx)?.let { active ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = active.localizedLabel(language),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${strings.income}: ${CurrencyFormatter.formatMinor(active.incomeMinor, currency, language)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                color = hisabColors.income
                            )
                            Text(
                                text = "${strings.expense}: ${CurrencyFormatter.formatMinor(active.expenseMinor, currency, language)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                color = hisabColors.expense
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NetProfitLossChartCard(
    title: String,
    buckets: List<ChartBucket>,
    currency: CurrencyOption,
    language: AppLanguage,
    emptyText: String
) {
    val hisabColors = LocalHisabColors.current
    val hasValues = buckets.any { it.netMinor != 0L }
    val primaryColor = MaterialTheme.colorScheme.primary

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
            Text(title, style = MaterialTheme.typography.titleMedium)

            if (!hasValues) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                val maxAbs = max(1L, buckets.maxOf { abs(it.netMinor) }).toFloat()
                val gridColor = hisabColors.cardBorder

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val midY = size.height / 2f
                    val amplitude = (size.height / 2f) - 12.dp.toPx()

                    drawLine(
                        color = gridColor,
                        start = Offset(0f, midY),
                        end = Offset(size.width, midY),
                        strokeWidth = 1.5.dp.toPx()
                    )

                    val stepX = if (buckets.size > 1) size.width / (buckets.size - 1) else size.width
                    val path = Path()
                    val points = buckets.mapIndexed { idx, bucket ->
                        val x = if (buckets.size == 1) size.width / 2f else idx * stepX
                        val y = midY - (bucket.netMinor / maxAbs) * amplitude
                        Offset(x, y)
                    }

                    points.forEachIndexed { idx, pt ->
                        if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                    }
                    if (points.size > 1) {
                        drawPath(
                            path = path,
                            color = primaryColor,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    points.forEachIndexed { idx, pt ->
                        val dotColor = if (buckets[idx].netMinor >= 0) hisabColors.income else hisabColors.expense
                        drawCircle(color = dotColor, radius = 5.dp.toPx(), center = pt)
                    }
                }

                // Latest / peak net summary row
                val latest = buckets.lastOrNull()
                if (latest != null) {
                    val latestColor = if (latest.netMinor >= 0) hisabColors.income else hisabColors.expense
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${buckets.first().localizedLabel(language)} → ${latest.localizedLabel(language)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = CurrencyFormatter.formatMinor(
                                latest.netMinor,
                                currency,
                                language,
                                showPlusSign = true
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = hisabColors.numericFont),
                            color = latestColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(
    title: String,
    items: List<CategoryBreakdownItem>,
    currency: CurrencyOption,
    language: AppLanguage,
    emptyText: String
) {
    val hisabColors = LocalHisabColors.current
    val total = items.sumOf { it.amountMinor }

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
            Text(title, style = MaterialTheme.typography.titleMedium)

            if (items.isEmpty() || total <= 0L) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            } else {
                // Donut Chart
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(150.dp)) {
                        var startAngle = -90f
                        val strokeWidth = 24.dp.toPx()
                        items.forEach { item ->
                            val sweep = (item.amountMinor.toFloat() / total.toFloat()) * 360f
                            drawArc(
                                color = Color(item.colorHex),
                                startAngle = startAngle,
                                sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                            startAngle += sweep
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = CurrencyFormatter.formatMinor(total, currency, language),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = hisabColors.numericFont),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Category List
                items.forEach { item ->
                    val pctText = if (language == AppLanguage.BN) {
                        "${CurrencyFormatter.toBanglaDigits(String.format("%.1f", item.percentage))}%"
                    } else {
                        "${String.format("%.1f", item.percentage)}%"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(item.colorHex).copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = CategoryIconMapper.iconFor(item.iconKey),
                                contentDescription = null,
                                tint = Color(item.colorHex),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.localizedName(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${CurrencyFormatter.formatMinor(item.amountMinor, currency, language)} ($pctText)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = hisabColors.numericFont),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (item.percentage / 100f).coerceIn(0f, 1f) },
                                color = Color(item.colorHex),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceProfitLossReportCard(
    title: String,
    items: List<SourceProfitLossSummary>,
    currency: CurrencyOption,
    language: AppLanguage,
    emptyText: String
) {
    val strings = LocalStrings.current
    val hisabColors = LocalHisabColors.current
    val maxVolume = max(1L, items.maxOfOrNull { max(it.incomeMinor, it.expenseMinor) } ?: 1L)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, hisabColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reports_service_profit_loss_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)

            if (items.isEmpty()) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                items.forEachIndexed { idx, row ->
                    if (idx > 0) {
                        HorizontalDivider(color = hisabColors.cardBorder.copy(alpha = 0.6f))
                    }
                    val isProfit = row.netProfitLossMinor >= 0L
                    val netColor = if (isProfit) hisabColors.income else hisabColors.expense
                    val netContainer = if (isProfit) hisabColors.incomeContainer else hisabColors.expenseContainer
                    val srcColor = Color(row.source.colorHex)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(srcColor)
                                )
                                Text(
                                    text = row.source.localizedName(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = netContainer
                            ) {
                                Text(
                                    text = "${if (isProfit) strings.profitBadge else strings.lossBadge} ${
                                        CurrencyFormatter.formatMinor(
                                            row.netProfitLossMinor,
                                            currency,
                                            language,
                                            showPlusSign = true
                                        )
                                    }",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                                    color = netColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${strings.income}: ${CurrencyFormatter.formatMinor(row.incomeMinor, currency, language)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = hisabColors.numericFont),
                                color = hisabColors.income
                            )
                            Text(
                                text = "${strings.expense}: ${CurrencyFormatter.formatMinor(row.expenseMinor, currency, language)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = hisabColors.numericFont),
                                color = hisabColors.expense
                            )
                        }

                        val barRatio = ((max(row.incomeMinor, row.expenseMinor)).toFloat() / maxVolume.toFloat()).coerceIn(0.04f, 1f)
                        LinearProgressIndicator(
                            progress = { barRatio },
                            color = netColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
