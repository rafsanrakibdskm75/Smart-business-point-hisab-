package com.example.data.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.domain.model.AccountSettings
import com.example.domain.model.AppLanguage
import com.example.domain.model.MonthlySummaryReport
import com.example.domain.util.CurrencyFormatter
import com.example.domain.util.DateUtils
import java.io.OutputStream
import java.util.Locale

object MonthlyPdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_H = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_H * 2f)
    private const val TOP_MARGIN = 36f
    private const val BOTTOM_LIMIT = PAGE_HEIGHT - 44f

    fun writeMonthlyReportPdf(
        outputStream: OutputStream,
        report: MonthlySummaryReport,
        settings: AccountSettings,
        generatedEpochDay: Long = DateUtils.todayEpochDay()
    ) {
        val lang = settings.language
        val currency = settings.currency
        val document = PdfDocument()
        try {
            val renderer = PdfPageRenderer(document, report, settings, generatedEpochDay, lang)
            renderer.renderAll(currency)
            document.writeTo(outputStream)
            outputStream.flush()
        } finally {
            document.close()
        }
    }

    private class PdfPageRenderer(
        private val document: PdfDocument,
        private val report: MonthlySummaryReport,
        private val settings: AccountSettings,
        private val generatedEpochDay: Long,
        private val lang: AppLanguage
    ) {
        private var pageNumber = 0
        private var page: PdfDocument.Page? = null
        private var canvas: Canvas? = null
        private var y = TOP_MARGIN

        private val emerald = Color.rgb(5, 150, 105)
        private val emeraldDark = Color.rgb(6, 78, 59)
        private val incomeGreen = Color.rgb(22, 163, 74)
        private val incomeBg = Color.rgb(236, 253, 245)
        private val expenseRed = Color.rgb(220, 38, 38)
        private val expenseBg = Color.rgb(254, 242, 242)
        private val slate900 = Color.rgb(15, 23, 42)
        private val slate600 = Color.rgb(71, 85, 105)
        private val slate200 = Color.rgb(226, 232, 240)
        private val slate50 = Color.rgb(248, 250, 252)

        private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        private val subtitleWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(220, 255, 255, 255)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        private val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slate900
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slate600
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slate900
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        private val bodyBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slate900
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        private val kpiValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slate900
            textSize = 13.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
            color = slate200
        }

        fun renderAll(currency: com.example.domain.model.CurrencyOption) {
            startNewPage()
            drawHeaderBanner()

            // KPI 4-column grid: Income | Expenses | Net Profit/Loss | Profit Margin
            val cardGap = 8f
            val cardW = (CONTENT_WIDTH - cardGap * 3f) / 4f
            val cardH = 58f
            ensureSpace(cardH + 14f)

            val isProfit = report.netProfitLossMinor >= 0L
            val marginStr = formatPct(report.profitMarginPercent)
            val kpis = listOf(
                KpiBox(
                    label = if (lang == AppLanguage.BN) "মোট ব্যয়" else "Total Expenses",
                    value = CurrencyFormatter.formatMinor(report.totalExpenseMinor, currency, lang),
                    bgColor = expenseBg,
                    valueColor = expenseRed
                ),
                KpiBox(
                    label = if (lang == AppLanguage.BN) "মোট আয়" else "Total Income",
                    value = CurrencyFormatter.formatMinor(report.totalIncomeMinor, currency, lang),
                    bgColor = incomeBg,
                    valueColor = incomeGreen
                ),
                KpiBox(
                    label = when {
                        lang == AppLanguage.BN && isProfit -> "নিট লাভ"
                        lang == AppLanguage.BN -> "নিট লস"
                        isProfit -> "Net Profit"
                        else -> "Net Loss"
                    },
                    value = CurrencyFormatter.formatMinor(report.netProfitLossMinor, currency, lang, showPlusSign = true),
                    bgColor = if (isProfit) incomeBg else expenseBg,
                    valueColor = if (isProfit) incomeGreen else expenseRed
                ),
                KpiBox(
                    label = if (lang == AppLanguage.BN) "লাভের হার" else "Profit Margin",
                    value = "$marginStr%",
                    bgColor = slate50,
                    valueColor = if (isProfit) emeraldDark else expenseRed
                )
            )

            kpis.forEachIndexed { idx, box ->
                val left = MARGIN_H + idx * (cardW + cardGap)
                val rect = RectF(left, y, left + cardW, y + cardH)
                fillPaint.color = box.bgColor
                canvas!!.drawRoundRect(rect, 8f, 8f, fillPaint)
                canvas!!.drawRoundRect(rect, 8f, 8f, strokePaint)

                canvas!!.drawText(clipText(box.label, labelPaint, cardW - 14f), left + 8f, y + 18f, labelPaint)
                kpiValuePaint.color = box.valueColor
                canvas!!.drawText(clipText(box.value, kpiValuePaint, cardW - 14f), left + 8f, y + 41f, kpiValuePaint)
            }
            y += cardH + 14f

            // Start Balance & End Balance + Activity Summary Strip
            ensureSpace(56f)
            val stripRect = RectF(MARGIN_H, y, MARGIN_H + CONTENT_WIDTH, y + 48f)
            fillPaint.color = slate50
            canvas!!.drawRoundRect(stripRect, 8f, 8f, fillPaint)
            canvas!!.drawRoundRect(stripRect, 8f, 8f, strokePaint)

            val openText = "${if (lang == AppLanguage.BN) "শুরুর ব্যালেন্স:" else "Start Balance:"} ${
                CurrencyFormatter.formatMinor(report.openingBalanceMinor, currency, lang)
            }"
            val closeText = "${if (lang == AppLanguage.BN) "শেষ ব্যালেন্স:" else "End Balance:"} ${
                CurrencyFormatter.formatMinor(report.closingBalanceMinor, currency, lang)
            }"
            val avgText = "${if (lang == AppLanguage.BN) "গড় দৈনিক আয়:" else "Avg Daily In:"} ${
                CurrencyFormatter.formatMinor(report.avgDailyIncomeMinor, currency, lang)
            }"
            val daysText = if (lang == AppLanguage.BN) {
                "সক্রিয় দিন: ${CurrencyFormatter.toBanglaDigits(report.activeDaysCount.toString())}  •  এন্ট্রি: ${CurrencyFormatter.toBanglaDigits(report.transactionCount.toString())}"
            } else {
                "Active Days: ${report.activeDaysCount}  •  Entries: ${report.transactionCount}"
            }

            canvas!!.drawText(openText, MARGIN_H + 10f, y + 19f, bodyBoldPaint)
            canvas!!.drawText(closeText, MARGIN_H + CONTENT_WIDTH * 0.50f, y + 19f, bodyBoldPaint)
            canvas!!.drawText(avgText, MARGIN_H + 10f, y + 37f, labelPaint)
            canvas!!.drawText(daysText, MARGIN_H + CONTENT_WIDTH * 0.50f, y + 37f, labelPaint)
            y += 62f

            // Service / Operator Profit & Loss Table
            if (report.sourceBreakdown.isNotEmpty()) {
                drawSectionHeader(
                    if (lang == AppLanguage.BN) "সার্ভিস ও অপারেটর ভিত্তিক লাভ-লস"
                    else "Profit & Loss by Service / Operator"
                )
                drawTableHeader(
                    listOf(
                        TableCol(if (lang == AppLanguage.BN) "সার্ভিস / উৎস" else "Service / Source", 0.38f, false),
                        TableCol(if (lang == AppLanguage.BN) "আয়" else "Income", 0.21f, true),
                        TableCol(if (lang == AppLanguage.BN) "ব্যয় / লস" else "Expense", 0.20f, true),
                        TableCol(if (lang == AppLanguage.BN) "নিট লাভ/লস" else "Net Profit/Loss", 0.21f, true)
                    )
                )
                report.sourceBreakdown.forEachIndexed { idx, row ->
                    val netColor = if (row.netProfitLossMinor >= 0L) incomeGreen else expenseRed
                    drawTableRow(
                        shaded = idx % 2 == 1,
                        cells = listOf(
                            TableCell(row.source.localizedName(lang), 0.38f, false, slate900),
                            TableCell(CurrencyFormatter.formatMinor(row.incomeMinor, currency, lang), 0.21f, true, incomeGreen),
                            TableCell(CurrencyFormatter.formatMinor(row.expenseMinor, currency, lang), 0.20f, true, expenseRed),
                            TableCell(
                                CurrencyFormatter.formatMinor(row.netProfitLossMinor, currency, lang, showPlusSign = true),
                                0.21f,
                                true,
                                netColor,
                                bold = true
                            )
                        )
                    )
                }
                y += 14f
            }

            // Income Breakdown Table
            if (report.incomeBreakdown.isNotEmpty()) {
                drawSectionHeader(if (lang == AppLanguage.BN) "আয়ের খাতসমূহ" else "Income Breakdown")
                drawCategoryTable(report.incomeBreakdown, currency, incomeGreen)
                y += 14f
            }

            // Expense Breakdown Table
            if (report.expenseBreakdown.isNotEmpty()) {
                drawSectionHeader(if (lang == AppLanguage.BN) "ব্যয়ের খাতসমূহ" else "Expense Breakdown")
                drawCategoryTable(report.expenseBreakdown, currency, expenseRed)
                y += 14f
            }

            // Daily Ledger Table for the Month
            if (report.dailyEntries.isNotEmpty()) {
                drawSectionHeader(if (lang == AppLanguage.BN) "মাসের দৈনিক খতিয়ান" else "Daily Ledger Breakdown")
                drawTableHeader(
                    listOf(
                        TableCol(if (lang == AppLanguage.BN) "তারিখ" else "Date", 0.24f, false),
                        TableCol(if (lang == AppLanguage.BN) "আয়" else "Income", 0.24f, true),
                        TableCol(if (lang == AppLanguage.BN) "ব্যয়" else "Expense", 0.24f, true),
                        TableCol(if (lang == AppLanguage.BN) "দৈনিক নিট" else "Daily Net", 0.28f, true)
                    )
                )
                report.dailyEntries.forEachIndexed { idx, entry ->
                    val netColor = if (entry.netMinor >= 0L) incomeGreen else expenseRed
                    drawTableRow(
                        shaded = idx % 2 == 1,
                        cells = listOf(
                            TableCell(DateUtils.formatShortDate(entry.dateEpochDay, lang), 0.24f, false, slate900),
                            TableCell(CurrencyFormatter.formatMinor(entry.incomeMinor, currency, lang), 0.24f, true, incomeGreen),
                            TableCell(CurrencyFormatter.formatMinor(entry.expenseMinor, currency, lang), 0.24f, true, expenseRed),
                            TableCell(
                                CurrencyFormatter.formatMinor(entry.netMinor, currency, lang, showPlusSign = true),
                                0.28f,
                                true,
                                netColor,
                                bold = true
                            )
                        )
                    )
                }
            }

            finishCurrentPage()
        }

        private fun drawCategoryTable(
            items: List<com.example.domain.model.CategoryBreakdownItem>,
            currency: com.example.domain.model.CurrencyOption,
            accent: Int
        ) {
            drawTableHeader(
                listOf(
                    TableCol(if (lang == AppLanguage.BN) "ক্যাটাগরি" else "Category", 0.54f, false),
                    TableCol(if (lang == AppLanguage.BN) "পরিমাণ" else "Amount", 0.28f, true),
                    TableCol(if (lang == AppLanguage.BN) "অংশ" else "Share", 0.18f, true)
                )
            )
            items.forEachIndexed { idx, item ->
                drawTableRow(
                    shaded = idx % 2 == 1,
                    cells = listOf(
                        TableCell(item.localizedName(lang), 0.54f, false, slate900),
                        TableCell(CurrencyFormatter.formatMinor(item.amountMinor, currency, lang), 0.28f, true, accent, bold = true),
                        TableCell("${formatPct(item.percentage)}%", 0.18f, true, slate600)
                    )
                )
            }
        }

        private fun drawHeaderBanner() {
            val bannerH = 66f
            val rect = RectF(MARGIN_H, y, MARGIN_H + CONTENT_WIDTH, y + bannerH)
            fillPaint.color = emerald
            canvas!!.drawRoundRect(rect, 10f, 10f, fillPaint)

            val bizTitle = settings.businessName.ifBlank {
                if (lang == AppLanguage.BN) "হিসাব বিজনেস পয়েন্ট" else "Hisab Smart Ledger"
            }
            val monthStr = DateUtils.formatMonthYear(report.year, report.month, lang)
            val reportLabel = if (lang == AppLanguage.BN) "মাসিক আয়-ব্যয় ও লাভের রিপোর্ট" else "Monthly Summary Report"
            val rightMeta = "${settings.currency.code} (${settings.currency.symbol})  •  ${
                DateUtils.formatMediumDate(generatedEpochDay, lang)
            }"

            canvas!!.drawText(clipText(bizTitle, titlePaint, CONTENT_WIDTH - 24f), MARGIN_H + 14f, y + 26f, titlePaint)
            canvas!!.drawText("$reportLabel — $monthStr", MARGIN_H + 14f, y + 46f, subtitleWhitePaint)
            val metaWidth = subtitleWhitePaint.measureText(rightMeta)
            canvas!!.drawText(rightMeta, MARGIN_H + CONTENT_WIDTH - 14f - metaWidth, y + 24f, subtitleWhitePaint)

            y += bannerH + 14f
        }

        private fun drawSectionHeader(title: String) {
            ensureSpace(44f)
            canvas!!.drawText(title, MARGIN_H, y + 12f, sectionPaint)
            y += 18f
        }

        private fun drawTableHeader(cols: List<TableCol>) {
            ensureSpace(24f)
            val rect = RectF(MARGIN_H, y, MARGIN_H + CONTENT_WIDTH, y + 22f)
            fillPaint.color = slate200
            canvas!!.drawRect(rect, fillPaint)

            var x = MARGIN_H
            cols.forEach { col ->
                val colW = CONTENT_WIDTH * col.weight
                val p = Paint(labelPaint).apply {
                    color = slate900
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                val txt = clipText(col.title, p, colW - 12f)
                val drawX = if (col.alignRight) x + colW - 6f - p.measureText(txt) else x + 6f
                canvas!!.drawText(txt, drawX, y + 15f, p)
                x += colW
            }
            y += 22f
        }

        private fun drawTableRow(shaded: Boolean, cells: List<TableCell>) {
            ensureSpace(22f)
            if (shaded) {
                fillPaint.color = slate50
                canvas!!.drawRect(MARGIN_H, y, MARGIN_H + CONTENT_WIDTH, y + 20f, fillPaint)
            }
            var x = MARGIN_H
            cells.forEach { cell ->
                val colW = CONTENT_WIDTH * cell.weight
                val p = if (cell.bold) Paint(bodyBoldPaint) else Paint(bodyPaint)
                p.color = cell.color
                val txt = clipText(cell.text, p, colW - 12f)
                val drawX = if (cell.alignRight) x + colW - 6f - p.measureText(txt) else x + 6f
                canvas!!.drawText(txt, drawX, y + 14f, p)
                x += colW
            }
            strokePaint.color = slate200
            canvas!!.drawLine(MARGIN_H, y + 20f, MARGIN_H + CONTENT_WIDTH, y + 20f, strokePaint)
            y += 20f
        }

        private fun ensureSpace(needed: Float) {
            if (y + needed > BOTTOM_LIMIT) {
                finishCurrentPage()
                startNewPage()
            }
        }

        private fun startNewPage() {
            pageNumber++
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            page = document.startPage(pageInfo)
            canvas = page!!.canvas
            y = TOP_MARGIN
        }

        private fun finishCurrentPage() {
            val currentPage = page ?: return
            val c = canvas ?: return
            val footer = if (lang == AppLanguage.BN) {
                "হিসাব মাসিক রিপোর্ট  •  পৃষ্ঠা ${CurrencyFormatter.toBanglaDigits(pageNumber.toString())}"
            } else {
                "Generated by Hisab  •  Page $pageNumber"
            }
            c.drawText(footer, MARGIN_H, PAGE_HEIGHT - 20f, labelPaint)
            document.finishPage(currentPage)
            page = null
            canvas = null
        }

        private fun formatPct(value: Float): String {
            val raw = String.format(Locale.US, "%.1f", value)
            return if (lang == AppLanguage.BN) CurrencyFormatter.toBanglaDigits(raw) else raw
        }

        private fun clipText(text: String, paint: Paint, maxWidth: Float): String {
            if (paint.measureText(text) <= maxWidth) return text
            var end = text.length
            while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
                end--
            }
            return text.substring(0, end) + "…"
        }

        private data class KpiBox(
            val label: String,
            val value: String,
            val bgColor: Int,
            val valueColor: Int
        )

        private data class TableCol(
            val title: String,
            val weight: Float,
            val alignRight: Boolean
        )

        private data class TableCell(
            val text: String,
            val weight: Float,
            val alignRight: Boolean,
            val color: Int,
            val bold: Boolean = false
        )
    }
}
