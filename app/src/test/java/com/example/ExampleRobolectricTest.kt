package com.example

import android.content.Context
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import androidx.test.core.app.ApplicationProvider
import com.example.data.export.ExportBackupEngine
import com.example.data.export.MonthlyPdfExporter
import com.example.domain.calculator.LedgerCalculator
import com.example.domain.model.AccountSettings
import com.example.domain.model.AppLanguage
import com.example.domain.model.CategoryModel
import com.example.domain.model.CurrencyOption
import com.example.domain.model.ThemeMode
import com.example.domain.model.TransactionModel
import com.example.domain.model.TransactionType
import com.example.domain.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.util.zip.ZipInputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Hisab`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Hisab", appName)
        assertEquals("com.nstudio.smarthisabapp", context.packageName)
    }

    @Test
    fun `export csv, xlsx, and json backup round-trip`() {
        val dec07 = DateUtils.of(2026, 12, 7)
        val settings = AccountSettings(
            businessName = "Bismillah Mart",
            startingBalanceMinor = 5000_00L,
            startingDateEpochDay = dec07,
            currency = CurrencyOption.BDT,
            language = AppLanguage.EN,
            themeMode = ThemeMode.LIGHT,
            themeSkin = com.example.domain.model.AppThemeSkin.ROYAL_INDIGO,
            customTags = listOf("Urgent", "Reimbursable"),
            pinEnabled = false,
            hasStartingBalanceConfigured = true
        )
        val categories = listOf(
            CategoryModel(1L, "Salary", "বেতন", TransactionType.INCOME, "work", 0xFF059669L, false),
            CategoryModel(2L, "Food", "খাবার", TransactionType.EXPENSE, "restaurant", 0xFFDC2626L, false)
        )
        val txs = listOf(
            TransactionModel(
                id = 1L,
                type = TransactionType.INCOME,
                amountMinor = 2000_00L,
                categoryId = 1L,
                categoryNameEn = "Salary",
                categoryNameBn = "বেতন",
                categoryIconKey = "work",
                categoryColorHex = 0xFF059669L,
                note = "Monthly salary",
                partyName = "Karim Traders",
                paymentMethod = com.example.domain.model.PaymentMethod.MOBILE_BANKING,
                businessSource = com.example.domain.model.BusinessSource.BKASH_AGENT,
                tags = listOf("Business", "Urgent"),
                dateEpochDay = dec07,
                timeMinutes = 540,
                createdAt = 1000L,
                updatedAt = 1000L
            )
        )
        val summary = LedgerCalculator.computeDashboardSummary(txs, settings, dec07)
        val ledger = LedgerCalculator.computeDailyLedger(txs, settings, dec07)

        // CSV verification
        val csvStream = ByteArrayOutputStream()
        ExportBackupEngine.writeCsv(csvStream, txs, ledger, summary, settings)
        val csvText = csvStream.toString("UTF-8")
        assertTrue(csvText.contains("Bismillah Mart"))
        assertTrue(csvText.contains("Monthly salary"))
        assertTrue(csvText.contains("Karim Traders"))
        assertTrue(csvText.contains("Mobile Pay"))
        assertTrue(csvText.contains("bKash Agent"))
        assertTrue(csvText.contains("Business, Urgent"))

        // XLSX verification
        val xlsxStream = ByteArrayOutputStream()
        ExportBackupEngine.writeXlsx(xlsxStream, txs, ledger, summary, settings)
        val zipEntries = mutableSetOf<String>()
        ZipInputStream(ByteArrayInputStream(xlsxStream.toByteArray())).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                zipEntries.add(entry.name)
                entry = zip.nextEntry
            }
        }
        assertTrue(zipEntries.contains("xl/workbook.xml"))
        assertTrue(zipEntries.contains("xl/worksheets/sheet1.xml"))
        assertTrue(zipEntries.contains("xl/worksheets/sheet2.xml"))
        assertTrue(zipEntries.contains("xl/worksheets/sheet3.xml"))

        // JSON backup & restore round-trip
        val backupJson = ExportBackupEngine.encodeBackupJson(settings, categories, txs)
        val decoded = ExportBackupEngine.decodeBackupJson(backupJson)
        assertEquals("Bismillah Mart", decoded.businessName)
        assertEquals(5000_00L, decoded.startingBalanceMinor)
        assertEquals(com.example.domain.model.AppThemeSkin.ROYAL_INDIGO, decoded.themeSkin)
        assertEquals(listOf("Urgent", "Reimbursable"), decoded.customTags)
        assertEquals(2, decoded.categories.size)
        assertEquals(1, decoded.transactions.size)
        assertEquals(2000_00L, decoded.transactions.first().amountMinor)
        assertEquals("Karim Traders", decoded.transactions.first().partyName)
        assertEquals(com.example.domain.model.PaymentMethod.MOBILE_BANKING, decoded.transactions.first().paymentMethod)
        assertEquals(com.example.domain.model.BusinessSource.BKASH_AGENT, decoded.transactions.first().businessSource)
        assertEquals(listOf("Business", "Urgent"), decoded.transactions.first().tags)
    }

    @Test
    @Config(sdk = [36], shadows = [TestShadowPdfDocument::class])
    fun `monthly pdf exporter writes valid PDF document bytes and paginates`() {
        TestShadowPdfDocument.reset()
        val dec07 = DateUtils.of(2026, 12, 7)
        val settings = AccountSettings(
            businessName = "Bismillah Telecom",
            startingBalanceMinor = 5000_00L,
            startingDateEpochDay = dec07,
            currency = CurrencyOption.BDT,
            language = AppLanguage.EN,
            themeMode = ThemeMode.LIGHT,
            pinEnabled = false,
            hasStartingBalanceConfigured = true
        )
        // Generate 28 days of entries so pagination across >1 PDF page is exercised
        val txs = (1..28).flatMap { day ->
            val epoch = DateUtils.of(2026, 12, day)
            listOf(
                TransactionModel(
                    id = day * 2L - 1L,
                    type = TransactionType.INCOME,
                    amountMinor = 4000_00L,
                    categoryId = 1L,
                    categoryNameEn = "Commission",
                    categoryNameBn = "কমিশন",
                    categoryIconKey = "work",
                    categoryColorHex = 0xFF059669L,
                    note = "bKash Agent Profit",
                    partyName = "Counter",
                    paymentMethod = com.example.domain.model.PaymentMethod.MOBILE_BANKING,
                    businessSource = com.example.domain.model.BusinessSource.BKASH_AGENT,
                    tags = emptyList(),
                    dateEpochDay = epoch,
                    timeMinutes = 600,
                    createdAt = 1000L,
                    updatedAt = 1000L
                ),
                TransactionModel(
                    id = day * 2L,
                    type = TransactionType.EXPENSE,
                    amountMinor = 1000_00L,
                    categoryId = 2L,
                    categoryNameEn = "Shop Rent",
                    categoryNameBn = "দোকান ভাড়া",
                    categoryIconKey = "home",
                    categoryColorHex = 0xFFDC2626L,
                    note = "Daily cost",
                    partyName = "Supplier",
                    paymentMethod = com.example.domain.model.PaymentMethod.CASH,
                    businessSource = com.example.domain.model.BusinessSource.GENERAL,
                    tags = emptyList(),
                    dateEpochDay = epoch,
                    timeMinutes = 700,
                    createdAt = 2000L,
                    updatedAt = 2000L
                )
            )
        }
        val monthlyReport = LedgerCalculator.computeMonthlySummaryReport(txs, settings, 2026, 12)
        val pdfOut = ByteArrayOutputStream()
        MonthlyPdfExporter.writeMonthlyReportPdf(pdfOut, monthlyReport, settings, dec07)

        val pdfBytes = pdfOut.toByteArray()
        assertTrue("Expected non-empty PDF output", pdfBytes.isNotEmpty())
        val header = String(pdfBytes, 0, minOf(5, pdfBytes.size), Charsets.US_ASCII)
        assertEquals("%PDF-", header)
        assertTrue("Expected multi-page PDF rendering", TestShadowPdfDocument.finishedPagesCount >= 2)
        assertTrue("Expected PdfDocument.close() to be called", TestShadowPdfDocument.closed)
    }

    @Implements(PdfDocument::class)
    class TestShadowPdfDocument {
        companion object {
            var finishedPagesCount = 0
            var closed = false
            fun reset() {
                finishedPagesCount = 0
                closed = false
            }
        }

        private var activePage: PdfDocument.Page? = null

        @Implementation
        fun __constructor__() {
            // No-op on JVM test environment
        }

        @Implementation
        fun startPage(pageInfo: PdfDocument.PageInfo): PdfDocument.Page {
            val ctor = PdfDocument.Page::class.java.getDeclaredConstructor(
                Canvas::class.java,
                PdfDocument.PageInfo::class.java
            )
            ctor.isAccessible = true
            val page = ctor.newInstance(Canvas(), pageInfo)
            activePage = page
            return page
        }

        @Implementation
        fun finishPage(page: PdfDocument.Page) {
            if (activePage === page) {
                finishedPagesCount++
                activePage = null
            }
        }

        @Implementation
        fun writeTo(out: OutputStream) {
            out.write("%PDF-1.4\n%HisabTestPDF\n%%EOF\n".toByteArray(Charsets.US_ASCII))
        }

        @Implementation
        fun close() {
            closed = true
        }
    }
}
