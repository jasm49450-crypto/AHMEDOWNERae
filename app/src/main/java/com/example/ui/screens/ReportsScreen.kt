package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Bill
import com.example.data.model.Budget
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.ShoppingItem
import com.example.ui.components.BarChartPoint
import com.example.ui.components.BaytnaCard
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.CategorySlice
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.MonthlyBarChart
import com.example.ui.components.categoryColor
import com.example.ui.i18n.BaytnaStrings
import com.example.ui.theme.DangerRed
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.TealPrimary
import com.example.util.Formatters
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ReportsScreen(
    familyName: String,
    monthKey: String,
    expenses: List<Expense>,
    budgets: List<Budget>,
    bills: List<Bill>,
    shoppingItems: List<ShoppingItem>,
    canExport: Boolean,
    strings: BaytnaStrings,
    onShiftMonth: (Int) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var periodTab by remember { mutableIntStateOf(2) } // 0: Daily, 1: Weekly, 2: Monthly

    val monthExpenses = remember(expenses, monthKey) {
        expenses.filter { it.monthKey == monthKey }
    }
    val monthTotal = remember(monthExpenses) { monthExpenses.sumOf { it.amountIqd } }
    val monthBudget = remember(budgets, monthKey) { budgets.firstOrNull { it.monthKey == monthKey } }

    val categorySlices = remember(monthExpenses) {
        monthExpenses.groupBy { ExpenseCategory.fromRaw(it.category) }
            .map { (cat, list) -> CategorySlice(cat, list.sumOf { it.amountIqd }, categoryColor(cat)) }
            .sortedByDescending { it.amountIqd }
    }

    val chartPoints = remember(expenses, monthKey, periodTab) {
        when (periodTab) {
            0 -> { // Last 7 days
                val sdf = SimpleDateFormat("dd", Locale.US)
                (6 downTo 0).map { daysAgo ->
                    val cal = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, -daysAgo)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val start = cal.timeInMillis
                    val end = start + 24L * 60L * 60L * 1000L
                    val sum = expenses.filter { it.expenseDateMillis in start until end }.sumOf { it.amountIqd }
                    BarChartPoint(sdf.format(Date(start)), sum)
                }
            }
            1 -> { // Last 4 weeks
                (3 downTo 0).map { weeksAgo ->
                    val end = System.currentTimeMillis() - weeksAgo * 7L * 24 * 60 * 60 * 1000
                    val start = end - 7L * 24 * 60 * 60 * 1000
                    val sum = expenses.filter { it.expenseDateMillis in start..end }.sumOf { it.amountIqd }
                    BarChartPoint("W${4 - weeksAgo}", sum)
                }
            }
            else -> { // Last 6 months
                (-5..0).map { offset ->
                    val key = Formatters.shiftMonthKey(monthKey, offset)
                    val sum = expenses.filter { it.monthKey == key }.sumOf { it.amountIqd }
                    BarChartPoint(key.takeLast(2), sum)
                }
            }
        }
    }

    val purchasedTotal = remember(shoppingItems) {
        shoppingItems.filter { it.purchased }.sumOf { it.estimatedPriceIqd }
    }
    val pendingShoppingTotal = remember(shoppingItems) {
        shoppingItems.filter { !it.purchased }.sumOf { it.estimatedPriceIqd }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.reportsTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            MonthSelectorBar(
                monthKey = monthKey,
                language = strings.language,
                onPrevious = { onShiftMonth(-1) },
                onNext = { onShiftMonth(1) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (canExport) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val csv = Formatters.buildCsvReport(
                                familyName = familyName,
                                monthKey = monthKey,
                                expenses = monthExpenses,
                                budget = monthBudget,
                                bills = bills,
                                shoppingItems = shoppingItems,
                                strings = strings
                            )
                            val ok = Formatters.shareCsvFile(
                                context = context,
                                fileName = "baytna_report_$monthKey.csv",
                                csvContent = csv,
                                chooserTitle = strings.exportCsv
                            )
                            onNotify(if (ok) strings.csvExportedSuccess else strings.csvExportFailed)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_csv_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.exportCsv)
                    }
                    OutlinedButton(
                        onClick = {
                            Formatters.printFinancialReport(
                                context = context,
                                familyName = familyName,
                                monthKey = monthKey,
                                expenses = monthExpenses,
                                budget = monthBudget,
                                bills = bills,
                                strings = strings
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("print_report_button")
                    ) {
                        Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.printReport)
                    }
                }
            }
        }

        item {
            BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                TabRow(selectedTabIndex = periodTab) {
                    Tab(selected = periodTab == 0, onClick = { periodTab = 0 }, text = { Text(strings.dailyPeriod) })
                    Tab(selected = periodTab == 1, onClick = { periodTab = 1 }, text = { Text(strings.weeklyPeriod) })
                    Tab(selected = periodTab == 2, onClick = { periodTab = 2 }, text = { Text(strings.monthlyPeriod) })
                }
                Spacer(modifier = Modifier.height(14.dp))
                MonthlyBarChart(points = chartPoints, language = strings.language)
            }
        }

        item {
            BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                Text(strings.expenseBreakdown, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                CategoryDonutChart(categorySlices, monthTotal, strings)
            }
        }

        item {
            BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                Text(strings.budgetVsActual, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                val limit = monthBudget?.totalLimitIqd ?: 0L
                if (limit <= 0L) {
                    Text(strings.noBudgetSet, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val ratio = (monthTotal.toFloat() / limit.toFloat()).coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${strings.spentLabel}: ${Formatters.formatIqd(monthTotal, strings.language)}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.bodySmall)
                        Text("${strings.monthlyBudget}: ${Formatters.formatIqd(limit, strings.language)}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = if (monthTotal > limit) DangerRed else TealPrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }

        item {
            BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                Text(strings.shoppingSpendSummary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(strings.historyItemsTab, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = Formatters.formatIqd(purchasedTotal, strings.language),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(strings.activeItemsTab, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = Formatters.formatIqd(pendingShoppingTotal, strings.language),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
