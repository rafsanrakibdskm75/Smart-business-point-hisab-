package com.example.data.export

import com.example.domain.model.AccountSettings
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeSkin
import com.example.domain.model.BusinessSource
import com.example.domain.model.CategoryModel
import com.example.domain.model.CurrencyOption
import com.example.domain.model.DailyLedgerEntry
import com.example.domain.model.DashboardSummary
import com.example.domain.model.PaymentMethod
import com.example.domain.model.ThemeMode
import com.example.domain.model.TransactionModel
import com.example.domain.model.TransactionType
import com.example.domain.util.CurrencyFormatter
import com.example.domain.util.DateUtils
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class BackupPayload(
    val businessName: String,
    val startingBalanceMinor: Long,
    val startingDateEpochDay: Long,
    val hasStartingBalanceConfigured: Boolean,
    val currency: CurrencyOption,
    val language: AppLanguage,
    val themeMode: ThemeMode,
    val themeSkin: AppThemeSkin,
    val customTags: List<String>,
    val categories: List<CategoryModel>,
    val transactions: List<TransactionModel>
)

object ExportBackupEngine {

    private const val BACKUP_SCHEMA_VERSION = 4

    fun writeCsv(
        outputStream: OutputStream,
        transactions: List<TransactionModel>,
        dailyLedger: List<DailyLedgerEntry>,
        summary: DashboardSummary,
        settings: AccountSettings
    ) {
        val lang = settings.language
        val currencyCode = settings.currency.code
        // UTF-8 BOM so Microsoft Excel / Google Sheets render Bangla characters cleanly
        outputStream.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
        val sb = StringBuilder()

        // Section 1: Summary
        val bizName = settings.businessName.ifBlank { "Hisab Business Point" }
        sb.appendLine(csvRow(listOf("Hisab Financial Summary", bizName)))
        sb.appendLine(csvRow(listOf("Currency", currencyCode)))
        sb.appendLine(csvRow(listOf("Starting Date", DateUtils.formatIsoDate(summary.startingDateEpochDay))))
        sb.appendLine(csvRow(listOf("Starting Balance", CurrencyFormatter.formatPlainDecimal(summary.startingBalanceMinor))))
        sb.appendLine(csvRow(listOf("Total Income", CurrencyFormatter.formatPlainDecimal(summary.totalIncomeMinor))))
        sb.appendLine(csvRow(listOf("Total Expense", CurrencyFormatter.formatPlainDecimal(summary.totalExpenseMinor))))
        sb.appendLine(csvRow(listOf("Net Profit/Loss", CurrencyFormatter.formatPlainDecimal(summary.netProfitLossMinor))))
        sb.appendLine(csvRow(listOf("Current Balance", CurrencyFormatter.formatPlainDecimal(summary.currentBalanceMinor))))
        sb.appendLine()

        if (summary.sourceBreakdown.isNotEmpty()) {
            sb.appendLine(csvRow(listOf("Service / Operator Profit & Loss")))
            sb.appendLine(csvRow(listOf("Service / Source", "Income", "Expense / Loss", "Net Profit / Loss", "Entries")))
            for (row in summary.sourceBreakdown) {
                sb.appendLine(
                    csvRow(
                        listOf(
                            row.source.localizedName(lang),
                            CurrencyFormatter.formatPlainDecimal(row.incomeMinor),
                            CurrencyFormatter.formatPlainDecimal(row.expenseMinor),
                            CurrencyFormatter.formatPlainDecimal(row.netProfitLossMinor),
                            row.transactionCount.toString()
                        )
                    )
                )
            }
            sb.appendLine()
        }

        // Section 2: Daily Ledger
        sb.appendLine(csvRow(listOf("Daily Ledger")))
        sb.appendLine(csvRow(listOf("Date", "Opening Balance", "Income", "Expense", "Net Profit/Loss", "Closing Balance")))
        for (entry in dailyLedger) {
            sb.appendLine(
                csvRow(
                    listOf(
                        DateUtils.formatIsoDate(entry.dateEpochDay),
                        CurrencyFormatter.formatPlainDecimal(entry.openingBalanceMinor),
                        CurrencyFormatter.formatPlainDecimal(entry.incomeMinor),
                        CurrencyFormatter.formatPlainDecimal(entry.expenseMinor),
                        CurrencyFormatter.formatPlainDecimal(entry.netMinor),
                        CurrencyFormatter.formatPlainDecimal(entry.closingBalanceMinor)
                    )
                )
            )
        }
        sb.appendLine()

        // Section 3: Transactions
        sb.appendLine(csvRow(listOf("Transactions")))
        sb.appendLine(csvRow(listOf("Date", "Time", "Type", "Service / Source", "Category", "Payment Mode", "Customer/Supplier", "Tags", "Description", "Amount ($currencyCode)")))
        for (tx in transactions) {
            sb.appendLine(
                csvRow(
                    listOf(
                        DateUtils.formatIsoDate(tx.dateEpochDay),
                        if (tx.timeMinutes != null) DateUtils.formatTime(tx.timeMinutes, AppLanguage.EN) else "",
                        tx.type.name,
                        tx.businessSource.localizedName(lang),
                        tx.localizedCategoryName(lang),
                        tx.paymentMethod.localizedName(lang),
                        tx.partyName,
                        tx.tags.joinToString(", "),
                        tx.note,
                        CurrencyFormatter.formatPlainDecimal(tx.amountMinor)
                    )
                )
            )
        }

        outputStream.write(sb.toString().toByteArray(Charsets.UTF_8))
        outputStream.flush()
    }

    /**
     * Generates a valid multi-sheet OOXML .xlsx workbook (Summary, Daily Ledger, Transactions)
     * using ZipOutputStream with zero external dependencies.
     */
    fun writeXlsx(
        outputStream: OutputStream,
        transactions: List<TransactionModel>,
        dailyLedger: List<DailyLedgerEntry>,
        summary: DashboardSummary,
        settings: AccountSettings
    ) {
        val lang = settings.language
        val currencyCode = settings.currency.code

        val bizName = settings.businessName.ifBlank { "Hisab Business Point" }
        val summaryRows = buildList {
            add(listOf(XlsxCell.Str("Hisab Financial Overview"), XlsxCell.Str(bizName)))
            add(listOf(XlsxCell.Str("Currency"), XlsxCell.Str(currencyCode)))
            add(listOf(XlsxCell.Str("Starting Date"), XlsxCell.Str(DateUtils.formatIsoDate(summary.startingDateEpochDay))))
            add(listOf(XlsxCell.Str("Starting Balance"), XlsxCell.Num(summary.startingBalanceMinor / 100.0)))
            add(listOf(XlsxCell.Str("Total Income"), XlsxCell.Num(summary.totalIncomeMinor / 100.0)))
            add(listOf(XlsxCell.Str("Total Expense"), XlsxCell.Num(summary.totalExpenseMinor / 100.0)))
            add(listOf(XlsxCell.Str("Net Profit/Loss"), XlsxCell.Num(summary.netProfitLossMinor / 100.0)))
            add(listOf(XlsxCell.Str("Current Balance"), XlsxCell.Num(summary.currentBalanceMinor / 100.0)))
            if (summary.sourceBreakdown.isNotEmpty()) {
                add(listOf(XlsxCell.Str("")))
                add(
                    listOf(
                        XlsxCell.Str("Service / Source"),
                        XlsxCell.Str("Income ($currencyCode)"),
                        XlsxCell.Str("Expense / Loss ($currencyCode)"),
                        XlsxCell.Str("Net Profit / Loss ($currencyCode)")
                    )
                )
                for (row in summary.sourceBreakdown) {
                    add(
                        listOf(
                            XlsxCell.Str(row.source.localizedName(lang)),
                            XlsxCell.Num(row.incomeMinor / 100.0),
                            XlsxCell.Num(row.expenseMinor / 100.0),
                            XlsxCell.Num(row.netProfitLossMinor / 100.0)
                        )
                    )
                }
            }
        }

        val ledgerRows = buildList {
            add(
                listOf(
                    XlsxCell.Str("Date"),
                    XlsxCell.Str("Opening Balance ($currencyCode)"),
                    XlsxCell.Str("Income ($currencyCode)"),
                    XlsxCell.Str("Expense ($currencyCode)"),
                    XlsxCell.Str("Daily Net ($currencyCode)"),
                    XlsxCell.Str("Closing Balance ($currencyCode)")
                )
            )
            for (entry in dailyLedger) {
                add(
                    listOf(
                        XlsxCell.Str(DateUtils.formatIsoDate(entry.dateEpochDay)),
                        XlsxCell.Num(entry.openingBalanceMinor / 100.0),
                        XlsxCell.Num(entry.incomeMinor / 100.0),
                        XlsxCell.Num(entry.expenseMinor / 100.0),
                        XlsxCell.Num(entry.netMinor / 100.0),
                        XlsxCell.Num(entry.closingBalanceMinor / 100.0)
                    )
                )
            }
        }

        val txRows = buildList {
            add(
                listOf(
                    XlsxCell.Str("Date"),
                    XlsxCell.Str("Time"),
                    XlsxCell.Str("Type"),
                    XlsxCell.Str("Service / Source"),
                    XlsxCell.Str("Category"),
                    XlsxCell.Str("Payment Mode"),
                    XlsxCell.Str("Customer/Supplier"),
                    XlsxCell.Str("Tags"),
                    XlsxCell.Str("Description"),
                    XlsxCell.Str("Amount ($currencyCode)")
                )
            )
            for (tx in transactions) {
                add(
                    listOf(
                        XlsxCell.Str(DateUtils.formatIsoDate(tx.dateEpochDay)),
                        XlsxCell.Str(if (tx.timeMinutes != null) DateUtils.formatTime(tx.timeMinutes, AppLanguage.EN) else ""),
                        XlsxCell.Str(tx.type.name),
                        XlsxCell.Str(tx.businessSource.localizedName(lang)),
                        XlsxCell.Str(tx.localizedCategoryName(lang)),
                        XlsxCell.Str(tx.paymentMethod.localizedName(lang)),
                        XlsxCell.Str(tx.partyName),
                        XlsxCell.Str(tx.tags.joinToString(", ")),
                        XlsxCell.Str(tx.note),
                        XlsxCell.Num(tx.amountMinor / 100.0)
                    )
                )
            }
        }

        ZipOutputStream(outputStream).use { zip ->
            writeZipEntry(zip, "[Content_Types].xml", CONTENT_TYPES_XML)
            writeZipEntry(zip, "_rels/.rels", ROOT_RELS_XML)
            writeZipEntry(zip, "xl/workbook.xml", WORKBOOK_XML)
            writeZipEntry(zip, "xl/_rels/workbook.xml.rels", WORKBOOK_RELS_XML)
            writeZipEntry(zip, "xl/styles.xml", STYLES_XML)
            writeZipEntry(zip, "xl/worksheets/sheet1.xml", buildWorksheetXml(summaryRows))
            writeZipEntry(zip, "xl/worksheets/sheet2.xml", buildWorksheetXml(ledgerRows))
            writeZipEntry(zip, "xl/worksheets/sheet3.xml", buildWorksheetXml(txRows))
        }
    }

    fun encodeBackupJson(
        settings: AccountSettings,
        categories: List<CategoryModel>,
        transactions: List<TransactionModel>
    ): String {
        val root = JSONObject().apply {
            put("app", "Hisab")
            put("schemaVersion", BACKUP_SCHEMA_VERSION)
            put("exportedAt", System.currentTimeMillis())
            put("settings", JSONObject().apply {
                put("businessName", settings.businessName)
                put("startingBalanceMinor", settings.startingBalanceMinor)
                put("startingDateEpochDay", settings.startingDateEpochDay)
                put("hasStartingBalanceConfigured", settings.hasStartingBalanceConfigured)
                put("currencyCode", settings.currency.code)
                put("languageCode", settings.language.code)
                put("themeMode", settings.themeMode.name)
                put("themeSkinId", settings.themeSkin.id)
                put("customTags", JSONArray().apply { settings.customTags.forEach { put(it) } })
            })
            put("categories", JSONArray().apply {
                for (cat in categories) {
                    put(JSONObject().apply {
                        put("id", cat.id)
                        put("nameEn", cat.nameEn)
                        put("nameBn", cat.nameBn)
                        put("type", cat.type.name)
                        put("iconKey", cat.iconKey)
                        put("colorHex", cat.colorHex)
                        put("isCustom", cat.isCustom)
                    })
                }
            })
            put("transactions", JSONArray().apply {
                for (tx in transactions) {
                    put(JSONObject().apply {
                        put("id", tx.id)
                        put("type", tx.type.name)
                        put("amountMinor", tx.amountMinor)
                        put("categoryId", tx.categoryId)
                        put("note", tx.note)
                        put("partyName", tx.partyName)
                        put("paymentMethod", tx.paymentMethod.name)
                        put("businessSource", tx.businessSource.name)
                        put("tags", JSONArray().apply { tx.tags.forEach { put(it) } })
                        put("dateEpochDay", tx.dateEpochDay)
                        if (tx.timeMinutes != null) put("timeMinutes", tx.timeMinutes) else put("timeMinutes", JSONObject.NULL)
                        put("createdAt", tx.createdAt)
                        put("updatedAt", tx.updatedAt)
                    })
                }
            })
        }
        return root.toString(2)
    }

    fun decodeBackupJson(rawJson: String): BackupPayload {
        val root = JSONObject(rawJson)
        val appName = root.optString("app")
        require(appName == "Hisab") { "Invalid backup file format" }

        val settingsObj = root.getJSONObject("settings")
        val categoriesArr = root.getJSONArray("categories")
        val txArr = root.getJSONArray("transactions")

        val categories = mutableListOf<CategoryModel>()
        for (i in 0 until categoriesArr.length()) {
            val obj = categoriesArr.getJSONObject(i)
            categories.add(
                CategoryModel(
                    id = obj.getLong("id"),
                    nameEn = obj.getString("nameEn"),
                    nameBn = obj.optString("nameBn", obj.getString("nameEn")),
                    type = TransactionType.valueOf(obj.getString("type")),
                    iconKey = obj.optString("iconKey", "category"),
                    colorHex = obj.optLong("colorHex", 0xFF059669L),
                    isCustom = obj.optBoolean("isCustom", false)
                )
            )
        }

        val catMap = categories.associateBy { it.id }
        val transactions = mutableListOf<TransactionModel>()
        for (i in 0 until txArr.length()) {
            val obj = txArr.getJSONObject(i)
            val amount = obj.getLong("amountMinor")
            require(amount > 0L) { "Invalid transaction amount in backup" }
            val catId = obj.getLong("categoryId")
            val cat = catMap[catId]
            val timeVal = if (obj.isNull("timeMinutes")) null else obj.getInt("timeMinutes")
            val tagsArr = obj.optJSONArray("tags")
            val parsedTags = buildList {
                if (tagsArr != null) {
                    for (t in 0 until tagsArr.length()) {
                        val tag = tagsArr.optString(t).trim()
                        if (tag.isNotEmpty()) add(tag)
                    }
                }
            }
            transactions.add(
                TransactionModel(
                    id = obj.optLong("id", 0L),
                    type = TransactionType.valueOf(obj.getString("type")),
                    amountMinor = amount,
                    categoryId = catId,
                    categoryNameEn = cat?.nameEn ?: "Other",
                    categoryNameBn = cat?.nameBn ?: "অন্যান্য",
                    categoryIconKey = cat?.iconKey ?: "category",
                    categoryColorHex = cat?.colorHex ?: 0xFF64748BL,
                    note = obj.optString("note", ""),
                    partyName = obj.optString("partyName", ""),
                    paymentMethod = PaymentMethod.fromName(obj.optString("paymentMethod")),
                    businessSource = BusinessSource.fromName(obj.optString("businessSource")),
                    tags = parsedTags,
                    dateEpochDay = obj.getLong("dateEpochDay"),
                    timeMinutes = timeVal,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }

        val customTagsArr = settingsObj.optJSONArray("customTags")
        val parsedCustomTags = buildList {
            if (customTagsArr != null) {
                for (i in 0 until customTagsArr.length()) {
                    val tag = customTagsArr.optString(i).trim()
                    if (tag.isNotEmpty()) add(tag)
                }
            }
        }

        return BackupPayload(
            businessName = settingsObj.optString("businessName", ""),
            startingBalanceMinor = settingsObj.optLong("startingBalanceMinor", 0L),
            startingDateEpochDay = settingsObj.optLong("startingDateEpochDay", DateUtils.todayEpochDay()),
            hasStartingBalanceConfigured = settingsObj.optBoolean("hasStartingBalanceConfigured", true),
            currency = CurrencyOption.fromCode(settingsObj.optString("currencyCode")),
            language = AppLanguage.fromCode(settingsObj.optString("languageCode")),
            themeMode = runCatching { ThemeMode.valueOf(settingsObj.optString("themeMode")) }.getOrDefault(ThemeMode.SYSTEM),
            themeSkin = AppThemeSkin.fromId(settingsObj.optString("themeSkinId")),
            customTags = parsedCustomTags,
            categories = categories,
            transactions = transactions
        )
    }

    private fun csvRow(fields: List<String>): String =
        fields.joinToString(",") { value ->
            val escaped = value.replace("\"", "\"\"")
            "\"$escaped\""
        }

    private sealed interface XlsxCell {
        data class Str(val value: String) : XlsxCell
        data class Num(val value: Double) : XlsxCell
    }

    private fun writeZipEntry(zip: ZipOutputStream, path: String, content: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun buildWorksheetXml(rows: List<List<XlsxCell>>): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")
        rows.forEachIndexed { rowIdx, row ->
            val rNum = rowIdx + 1
            sb.append("""<row r="$rNum">""")
            row.forEachIndexed { colIdx, cell ->
                val ref = "${columnLetters(colIdx)}$rNum"
                val styleAttr = if (rowIdx == 0) """ s="1"""" else ""
                when (cell) {
                    is XlsxCell.Str -> {
                        sb.append("""<c r="$ref" t="inlineStr"$styleAttr><is><t>${escapeXml(cell.value)}</t></is></c>""")
                    }
                    is XlsxCell.Num -> {
                        sb.append("""<c r="$ref"$styleAttr><v>${cell.value}</v></c>""")
                    }
                }
            }
            sb.append("</row>")
        }
        sb.append("</sheetData></worksheet>")
        return sb.toString()
    }

    private fun columnLetters(index: Int): String {
        var idx = index
        val sb = StringBuilder()
        while (idx >= 0) {
            sb.append(('A' + (idx % 26)))
            idx = (idx / 26) - 1
        }
        return sb.reverse().toString()
    }

    private fun escapeXml(input: String): String =
        input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")

    private const val CONTENT_TYPES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet3.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""

    private const val ROOT_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private const val WORKBOOK_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Summary" sheetId="1" r:id="rId1"/>
    <sheet name="Daily Ledger" sheetId="2" r:id="rId2"/>
    <sheet name="Transactions" sheetId="3" r:id="rId3"/>
  </sheets>
</workbook>"""

    private const val WORKBOOK_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet3.xml"/>
  <Relationship Id="rId4" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    private const val STYLES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><name val="Calibri"/></font>
  </fonts>
  <fills count="2">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
  </fills>
  <borders count="1">
    <border><left/><right/><top/><bottom/><diagonal/></border>
  </borders>
  <cellStyleXfs count="1">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
  </cellStyleXfs>
  <cellXfs count="2">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/>
  </cellXfs>
</styleSheet>"""
}
