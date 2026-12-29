package com.example.util

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import com.example.data.model.AppLanguage
import com.example.data.model.Bill
import com.example.data.model.Budget
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.ShoppingItem
import com.example.ui.i18n.BaytnaStrings
import java.io.File
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Formatters {
    private val latinSymbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ','
    }
    private val numberFormat = DecimalFormat("#,###", latinSymbols)

    fun formatIqd(amount: Long, language: AppLanguage): String {
        val formatted = numberFormat.format(amount)
        return if (language == AppLanguage.AR) "$formatted د.ع" else "$formatted IQD"
    }

    fun formatCompactIqd(amount: Long, language: AppLanguage): String {
        val suffix = if (language == AppLanguage.AR) "د.ع" else "IQD"
        return when {
            amount >= 1_000_000L -> {
                val m = amount / 1_000_000.0
                String.format(Locale.US, "%.1fM %s", m, suffix)
            }
            amount >= 1_000L -> {
                val k = amount / 1_000.0
                if (amount % 1_000L == 0L) "${amount / 1_000L}K $suffix"
                else String.format(Locale.US, "%.1fK %s", k, suffix)
            }
            else -> "$amount $suffix"
        }
    }

    fun currentMonthKey(): String {
        val cal = Calendar.getInstance()
        return String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun monthKeyFromMillis(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun shiftMonthKey(monthKey: String, deltaMonths: Int): String {
        val parts = monthKey.split("-")
        if (parts.size != 2) return currentMonthKey()
        val year = parts[0].toIntOrNull() ?: 2026
        val month = (parts[1].toIntOrNull() ?: 1) - 1
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun formatMonthLabel(monthKey: String, language: AppLanguage): String {
        val parts = monthKey.split("-")
        if (parts.size != 2) return monthKey
        val year = parts[0].toIntOrNull() ?: return monthKey
        val monthIdx = (parts[1].toIntOrNull() ?: 1) - 1
        val arMonths = listOf(
            "كانون الثاني", "شباط", "آذار", "نيسان", "أيار", "حزيران",
            "تموز", "آب", "أيلول", "تشرين الأول", "تشرين الثاني", "كانون الأول"
        )
        val enMonths = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        val name = if (language == AppLanguage.AR) {
            arMonths.getOrElse(monthIdx) { monthKey }
        } else {
            enMonths.getOrElse(monthIdx) { monthKey }
        }
        return "$name $year"
    }

    fun formatDate(millis: Long, language: AppLanguage): String {
        if (millis <= 0L) return "-"
        val locale = if (language == AppLanguage.AR) Locale.forLanguageTag("ar-IQ") else Locale.US
        return SimpleDateFormat("dd MMM yyyy", locale).format(Date(millis))
    }

    fun formatDateTime(millis: Long, language: AppLanguage): String {
        if (millis <= 0L) return "-"
        val locale = if (language == AppLanguage.AR) Locale.forLanguageTag("ar-IQ") else Locale.US
        return SimpleDateFormat("dd MMM yyyy • HH:mm", locale).format(Date(millis))
    }

    fun formatTodayHeader(language: AppLanguage): String {
        val locale = if (language == AppLanguage.AR) Locale.forLanguageTag("ar-IQ") else Locale.US
        return SimpleDateFormat("EEEE، d MMMM yyyy", locale).format(Date())
    }

    fun buildCsvReport(
        familyName: String,
        monthKey: String,
        expenses: List<Expense>,
        budget: Budget?,
        bills: List<Bill>,
        shoppingItems: List<ShoppingItem>,
        strings: BaytnaStrings
    ): String {
        val sb = StringBuilder()
        // UTF-8 BOM for Excel Arabic support
        sb.append('\uFEFF')
        sb.appendLine("BAYTNA Financial Report,$familyName,$monthKey")
        sb.appendLine()
        sb.appendLine("EXPENSES")
        sb.appendLine("Date,Title,Category,Payment Method,Amount (IQD),Recorded By,Description")
        expenses.forEach { e ->
            val cat = strings.categoryLabel(ExpenseCategory.fromRaw(e.category))
            val safeTitle = e.title.replace("\"", "\"\"")
            val safeDesc = e.description.replace("\"", "\"\"")
            val safeBy = e.createdByName.replace("\"", "\"\"")
            sb.appendLine(
                "\"${formatDate(e.expenseDateMillis, strings.language)}\",\"$safeTitle\",\"$cat\",\"${e.paymentMethod}\",${e.amountIqd},\"$safeBy\",\"$safeDesc\""
            )
        }
        sb.appendLine()
        val totalSpent = expenses.sumOf { it.amountIqd }
        sb.appendLine("SUMMARY")
        sb.appendLine("Total Expenses (IQD),$totalSpent")
        sb.appendLine("Monthly Budget (IQD),${budget?.totalLimitIqd ?: 0L}")
        sb.appendLine("Unpaid Bills (IQD),${bills.filter { !it.paid }.sumOf { it.amountIqd }}")
        sb.appendLine("Purchased Shopping Items,${shoppingItems.count { it.purchased }}")
        return sb.toString()
    }

    fun shareCsvFile(context: Context, fileName: String, csvContent: String, chooserTitle: String): Boolean {
        return try {
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val file = File(dir, fileName)
            file.writeText(csvContent, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, fileName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun printFinancialReport(
        context: Context,
        familyName: String,
        monthKey: String,
        expenses: List<Expense>,
        budget: Budget?,
        bills: List<Bill>,
        strings: BaytnaStrings
    ) {
        val dirAttr = if (strings.language == AppLanguage.AR) "rtl" else "ltr"
        val totalSpent = expenses.sumOf { it.amountIqd }
        val budgetLimit = budget?.totalLimitIqd ?: 0L
        val unpaidTotal = bills.filter { !it.paid }.sumOf { it.amountIqd }

        val rowsHtml = expenses.joinToString("") { e ->
            "<tr><td>${formatDate(e.expenseDateMillis, strings.language)}</td>" +
                "<td>${escapeHtml(e.title)}</td>" +
                "<td>${escapeHtml(strings.categoryLabel(ExpenseCategory.fromRaw(e.category)))}</td>" +
                "<td>${escapeHtml(e.createdByName)}</td>" +
                "<td>${formatIqd(e.amountIqd, strings.language)}</td></tr>"
        }

        val html = """
            <!DOCTYPE html>
            <html dir="$dirAttr">
            <head>
              <meta charset="utf-8"/>
              <style>
                body { font-family: sans-serif; padding: 24px; color: #0F172A; }
                h1 { color: #0F2942; margin-bottom: 4px; }
                .sub { color: #0D9488; margin-bottom: 20px; font-weight: bold; }
                .cards { display: flex; gap: 16px; margin-bottom: 24px; }
                .card { border: 1px solid #CBD5E1; border-radius: 8px; padding: 12px 16px; flex: 1; }
                table { width: 100%; border-collapse: collapse; margin-top: 12px; }
                th, td { border-bottom: 1px solid #E2E8F0; padding: 8px; text-align: start; font-size: 13px; }
                th { background: #0F2942; color: #FFFFFF; }
              </style>
            </head>
            <body>
              <h1>${escapeHtml(strings.appTitle)} — ${escapeHtml(familyName)}</h1>
              <div class="sub">${escapeHtml(formatMonthLabel(monthKey, strings.language))}</div>
              <div class="cards">
                <div class="card"><div>${escapeHtml(strings.totalMonthlyExpenses)}</div><strong>${formatIqd(totalSpent, strings.language)}</strong></div>
                <div class="card"><div>${escapeHtml(strings.monthlyBudget)}</div><strong>${formatIqd(budgetLimit, strings.language)}</strong></div>
                <div class="card"><div>${escapeHtml(strings.unpaidBillsTotal)}</div><strong>${formatIqd(unpaidTotal, strings.language)}</strong></div>
              </div>
              <table>
                <thead><tr><th>${escapeHtml(strings.date)}</th><th>${escapeHtml(strings.title)}</th><th>${escapeHtml(strings.category)}</th><th>${escapeHtml(strings.recordedBy)}</th><th>${escapeHtml(strings.amountIqd)}</th></tr></thead>
                <tbody>$rowsHtml</tbody>
              </table>
            </body>
            </html>
        """.trimIndent()

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val jobName = "Baytna_${familyName}_$monthKey"
                val adapter = view.createPrintDocumentAdapter(jobName)
                printManager.print(jobName, adapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    private fun escapeHtml(text: String): String =
        text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
}
