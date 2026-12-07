package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.CategoryBreakdownItem
import com.example.domain.model.CurrencyOption
import com.example.domain.model.MonthlySummaryReport
import com.example.domain.util.CurrencyFormatter
import com.example.domain.util.DateUtils
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LocalHisabColors
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyReportSheet(
    report: MonthlySummaryReport,
    availableMonths: List<Pair<Int, Int>>,
    currency: CurrencyOption,
    language: AppLanguage,
    businessName: String,
    onSelectMonth: (Int, Int) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onSavePdf: () -> Unit,
    onSharePdf: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val hisabColors = LocalHisabColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isProfit = report.netProfitLossMinor >= 0L
    val netColor = if (isProfit) hisabColors.income else hisabColors.expense
    val netContainer = if (isProfit) hisabColors.incomeContainer else hisabColors.expenseContainer
    val marginStr = formatPct(report.profitMarginPercent, language)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sheet Header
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
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = strings.monthlyStatementTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = businessName.ifBlank { strings.defaultBusinessTitle },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = strings.cancel)
                }
            }

            // Month Navigator (< Month Year >)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onShiftMonth(-1) },
                        modifier = Modifier.testTag("monthly_report_prev_month")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Month")
                    }
                    Text(
                        text = DateUtils.formatMonthYear(report.year, report.month, language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { onShiftMonth(1) },
                        modifier = Modifier.testTag("monthly_report_next_month")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Month")
                    }
                }
            }

            if (availableMonths.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableMonths.forEach { (yr, mo) ->
                        val selected = yr == report.year && mo == report.month
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectMonth(yr, mo) },
                            label = { Text(DateUtils.formatMonthYear(yr, mo, language)) }
                        )
                    }
                }
            }

            // Scrollable Statement Body
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Start Balance & End Balance Pair
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatementKpiBox(
                        title = strings.startingBalance,
                        value = CurrencyFormatter.formatMinor(report.openingBalanceMinor, currency, language),
                        delta = null,
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    StatementKpiBox(
                        title = strings.endBalance,
                        value = CurrencyFormatter.formatMinor(report.closingBalanceMinor, currency, language),
                        delta = null,
                        valueColor = if (report.closingBalanceMinor < 0L) hisabColors.expense else MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Expense & Income Pair
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatementKpiBox(
                        title = strings.totalExpense,
                        value = CurrencyFormatter.formatMinor(report.totalExpenseMinor, currency, language),
                        delta = report.expenseChangePercent?.let {
                            "${if (it >= 0) "+" else ""}${formatPct(it, language)}% ${strings.vsPreviousMonth}"
                        },
                        valueColor = hisabColors.expense,
                        containerColor = hisabColors.expenseContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatementKpiBox(
                        title = strings.totalIncome,
                        value = CurrencyFormatter.formatMinor(report.totalIncomeMinor, currency, language),
                        delta = report.incomeChangePercent?.let {
                            "${if (it >= 0) "+" else ""}${formatPct(it, language)}% ${strings.vsPreviousMonth}"
                        },
                        valueColor = hisabColors.income,
                        containerColor = hisabColors.incomeContainer,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Profit / Loss (- = Loss) & Profit Margin Pair
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatementKpiBox(
                        title = if (isProfit) strings.netProfit else strings.netLoss,
                        value = CurrencyFormatter.formatMinor(
                            report.netProfitLossMinor,
                            currency,
                            language,
                            showPlusSign = true
                        ),
                        delta = if (isProfit) strings.profitBadge else strings.lossBadge,
                        valueColor = netColor,
                        containerColor = netContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatementKpiBox(
                        title = strings.profitMarginLabel,
                        value = "$marginStr%",
                        delta = strings.monthlyStatementFormula,
                        valueColor = netColor,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Opening / Closing & Activity Metrics Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, hisabColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricRow(
                            label = strings.openingBalance,
                            value = CurrencyFormatter.formatMinor(report.openingBalanceMinor, currency, language)
                        )
                        MetricRow(
                            label = strings.closingBalance,
                            value = CurrencyFormatter.formatMinor(report.closingBalanceMinor, currency, language),
                            bold = true
                        )
                        HorizontalDivider(color = hisabColors.cardBorder.copy(alpha = 0.6f))
                        MetricRow(
                            label = strings.activeDaysLabel,
                            value = if (language == AppLanguage.BN) {
                                CurrencyFormatter.toBanglaDigits(report.activeDaysCount.toString())
                            } else {
                                report.activeDaysCount.toString()
                            }
                        )
                        MetricRow(
                            label = strings.profitableVsLossDays,
                            value = if (language == AppLanguage.BN) {
                                "${CurrencyFormatter.toBanglaDigits(report.profitableDaysCount.toString())} / ${CurrencyFormatter.toBanglaDigits(report.lossDaysCount.toString())}"
                            } else {
                                "${report.profitableDaysCount} / ${report.lossDaysCount}"
                            }
                        )
                        MetricRow(
                            label = strings.avgDailyIncomeLabel,
                            value = CurrencyFormatter.formatMinor(report.avgDailyIncomeMinor, currency, language),
                            valueColor = hisabColors.income
                        )
                        MetricRow(
                            label = strings.avgDailyExpenseLabel,
                            value = CurrencyFormatter.formatMinor(report.avgDailyExpenseMinor, currency, language),
                            valueColor = hisabColors.expense
                        )
                    }
                }

                // Service / Operator Profit & Loss Breakdown
                if (report.sourceBreakdown.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, hisabColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.serviceProfitLossTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            report.sourceBreakdown.forEach { row ->
                                val rowProfit = row.netProfitLossMinor >= 0L
                                val rowColor = if (rowProfit) hisabColors.income else hisabColors.expense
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
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(Color(row.source.colorHex))
                                        )
                                        Text(
                                            text = row.source.localizedName(language),
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = CurrencyFormatter.formatMinor(
                                            row.netProfitLossMinor,
                                            currency,
                                            language,
                                            showPlusSign = true
                                        ),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = hisabColors.numericFont),
                                        color = rowColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                if (report.incomeBreakdown.isNotEmpty()) {
                    StatementCategorySection(
                        title = strings.topIncomeCategories,
                        items = report.incomeBreakdown,
                        currency = currency,
                        language = language
                    )
                }

                if (report.expenseBreakdown.isNotEmpty()) {
                    StatementCategorySection(
                        title = strings.topExpenseCategories,
                        items = report.expenseBreakdown,
                        currency = currency,
                        language = language
                    )
                }
            }

            // Bottom Action Bar: Save PDF | Share PDF
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSavePdf,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("monthly_report_save_pdf_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.savePdf, maxLines = 1)
                }
                Button(
                    onClick = onSharePdf,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("monthly_report_share_pdf_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.sharePdf, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun StatementKpiBox(
    title: String,
    value: String,
    delta: String?,
    valueColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    val hisabColors = LocalHisabColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, hisabColors.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = hisabColors.numericFont),
                color = valueColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!delta.isNullOrBlank()) {
                Text(
                    text = delta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MetricRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    val hisabColors = LocalHisabColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = hisabColors.numericFont),
            color = valueColor,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun StatementCategorySection(
    title: String,
    items: List<CategoryBreakdownItem>,
    currency: CurrencyOption,
    language: AppLanguage
) {
    val hisabColors = LocalHisabColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, hisabColors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            items.forEach { item ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.localizedName(language),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${CurrencyFormatter.formatMinor(item.amountMinor, currency, language)} (${formatPct(item.percentage, language)}%)",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = hisabColors.numericFont),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (item.percentage / 100f).coerceIn(0f, 1f) },
                        color = Color(item.colorHex),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }
        }
    }
}

private fun formatPct(value: Float, language: AppLanguage): String {
    val raw = String.format(Locale.US, "%.1f", value)
    return if (language == AppLanguage.BN) CurrencyFormatter.toBanglaDigits(raw) else raw
}
