package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ActivityActionType
import com.example.data.model.AppLanguage
import com.example.data.model.ExpenseCategory
import com.example.data.model.ThemePreference
import com.example.ui.components.BarChartPoint
import com.example.ui.components.BaytnaCard
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.CategorySlice
import com.example.ui.components.HeroFinanceCard
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.MonthlyBarChart
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.i18n.BaytnaStrings
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealLight
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.HouseholdUiState
import com.example.util.Formatters

@Composable
fun DashboardScreen(
    state: HouseholdUiState.Ready,
    monthKey: String,
    strings: BaytnaStrings,
    themePreference: ThemePreference,
    onShiftMonth: (Int) -> Unit,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onQuickAddExpense: () -> Unit,
    onQuickAddBill: () -> Unit,
    onQuickAddShopping: () -> Unit,
    onQuickEditBudget: () -> Unit,
    onNavigateToExpenses: () -> Unit,
    onNavigateToBills: () -> Unit,
    onNavigateToShopping: () -> Unit,
    onNavigateToActivity: () -> Unit
) {
    val monthExpenses = remember(state.expenses, monthKey) {
        state.expenses.filter { it.monthKey == monthKey }
    }
    val totalMonthExpenses = remember(monthExpenses) { monthExpenses.sumOf { it.amountIqd } }
    val monthBudget = remember(state.budgets, monthKey) {
        state.budgets.firstOrNull { it.monthKey == monthKey }
    }
    val budgetLimit = monthBudget?.totalLimitIqd ?: 0L
    val remainingBudget = budgetLimit - totalMonthExpenses

    val unpaidBills = remember(state.bills) { state.bills.filter { !it.paid } }
    val unpaidBillsTotal = remember(unpaidBills) { unpaidBills.sumOf { it.amountIqd } }
    val pendingShoppingItems = remember(state.shoppingItems) { state.shoppingItems.filter { !it.purchased } }
    val pendingShoppingEst = remember(pendingShoppingItems) { pendingShoppingItems.sumOf { it.estimatedPriceIqd } }

    val categorySlices = remember(monthExpenses) {
        monthExpenses
            .groupBy { ExpenseCategory.fromRaw(it.category) }
            .map { (cat, list) ->
                CategorySlice(cat, list.sumOf { it.amountIqd }, categoryColor(cat))
            }
            .sortedByDescending { it.amountIqd }
    }

    val monthlyPoints = remember(state.expenses, monthKey, strings.language) {
        (-5..0).map { offset ->
            val key = Formatters.shiftMonthKey(monthKey, offset)
            val sum = state.expenses.filter { it.monthKey == key }.sumOf { it.amountIqd }
            val shortLabel = key.takeLast(2)
            BarChartPoint(label = shortLabel, amountIqd = sum)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.activeFamily.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = Formatters.formatTodayHeader(strings.language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleLanguage,
                            modifier = Modifier.testTag("dashboard_language_button")
                        ) {
                            Icon(Icons.Filled.Language, contentDescription = strings.languageLabel)
                        }
                        IconButton(
                            onClick = onCycleTheme,
                            modifier = Modifier.testTag("dashboard_theme_button")
                        ) {
                            Icon(Icons.Filled.DarkMode, contentDescription = strings.themeLabel)
                        }
                    }
                }
            }

            // Month Switcher
            item {
                MonthSelectorBar(
                    monthKey = monthKey,
                    language = strings.language,
                    onPrevious = { onShiftMonth(-1) },
                    onNext = { onShiftMonth(1) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Hero Monthly Overview Card
            item {
                HeroFinanceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.totalMonthlyExpenses,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Formatters.formatIqd(totalMonthExpenses, strings.language),
                                style = MaterialTheme.typography.displaySmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Surface(
                            color = GoldAccent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = Formatters.formatMonthLabel(monthKey, strings.language),
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldLight,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (budgetLimit > 0L) {
                        val ratio = (totalMonthExpenses.toFloat() / budgetLimit.toFloat()).coerceIn(0f, 1f)
                        val progressColor = when {
                            totalMonthExpenses > budgetLimit -> Color(0xFFF87171)
                            totalMonthExpenses >= (budgetLimit * 0.8).toLong() -> GoldLight
                            else -> TealLight
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${strings.remainingBudget}: ${Formatters.formatIqd(remainingBudget, strings.language)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (remainingBudget < 0) Color(0xFFFCA5A5) else TealLight
                            )
                            Text(
                                text = "${((totalMonthExpenses.toDouble() / budgetLimit.toDouble()) * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = MonoFontFamily,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = progressColor,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            strokeCap = StrokeCap.Round
                        )
                        if (totalMonthExpenses >= (budgetLimit * 0.8).toLong()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.WarningAmber,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (totalMonthExpenses > budgetLimit) strings.budgetAlertExceeded else strings.budgetAlertNear,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldLight
                                )
                            }
                        }
                    } else {
                        Text(
                            text = strings.noBudgetSet,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }
            }

            // KPI Row (Unpaid Bills + Shopping Summary)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BaytnaCard(
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToBills
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Receipt, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.unpaidBillsTotal,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = Formatters.formatIqd(unpaidBillsTotal, strings.language),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (unpaidBillsTotal > 0) DangerRed else SuccessGreen
                        )
                        Text(
                            text = "${unpaidBills.size} ${strings.unpaidTab}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    BaytnaCard(
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToShopping
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.shoppingSummary,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${pendingShoppingItems.size} ${strings.pendingItemsCount}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = Formatters.formatIqd(pendingShoppingEst, strings.language),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Quick Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.quickActions,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            QuickActionChip(
                                label = strings.addExpense,
                                icon = Icons.Filled.Add,
                                onClick = onQuickAddExpense,
                                testTag = "quick_add_expense"
                            )
                        }
                        item {
                            QuickActionChip(
                                label = strings.addBill,
                                icon = Icons.Filled.Receipt,
                                onClick = onQuickAddBill,
                                testTag = "quick_add_bill"
                            )
                        }
                        item {
                            QuickActionChip(
                                label = strings.addShoppingItem,
                                icon = Icons.Filled.AddShoppingCart,
                                onClick = onQuickAddShopping,
                                testTag = "quick_add_shopping"
                            )
                        }
                        item {
                            QuickActionChip(
                                label = strings.editBudget,
                                icon = Icons.Filled.Savings,
                                onClick = onQuickEditBudget,
                                testTag = "quick_edit_budget"
                            )
                        }
                    }
                }
            }

            // Charts Row (Side-by-side on tablets, stacked on phones)
            if (isWide) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BaytnaCard(modifier = Modifier.weight(1f)) {
                            Text(strings.expenseBreakdown, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            CategoryDonutChart(categorySlices, totalMonthExpenses, strings)
                        }
                        BaytnaCard(modifier = Modifier.weight(1f)) {
                            Text(strings.monthlySpendingChart, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            MonthlyBarChart(monthlyPoints, strings.language)
                        }
                    }
                }
            } else {
                item {
                    BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(strings.expenseBreakdown, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        CategoryDonutChart(categorySlices, totalMonthExpenses, strings)
                    }
                }
                item {
                    BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(strings.monthlySpendingChart, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        MonthlyBarChart(monthlyPoints, strings.language)
                    }
                }
            }

            // Recent Transactions
            item {
                BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.recentTransactions, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = onNavigateToExpenses) {
                            Text(strings.viewAll)
                        }
                    }
                    if (monthExpenses.isEmpty()) {
                        Text(
                            text = strings.noExpensesYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        monthExpenses.take(5).forEach { expense ->
                            val cat = ExpenseCategory.fromRaw(expense.category)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(categoryColor(cat).copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = categoryIcon(cat),
                                        contentDescription = null,
                                        tint = categoryColor(cat),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = expense.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${expense.createdByName} • ${Formatters.formatDate(expense.expenseDateMillis, strings.language)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = Formatters.formatIqd(expense.amountIqd, strings.language),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Recent Family Activity Overview
            item {
                BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.familyActivityOverview, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = onNavigateToActivity) {
                            Text(strings.viewAll)
                        }
                    }
                    state.activityLogs.take(4).forEach { log ->
                        val action = ActivityActionType.fromRaw(log.actionType)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(TealPrimary)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${log.actorName}: ${strings.actionLabel(action)} — ${log.targetTitle}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    AssistChip(
        onClick = onClick,
        label = { Text(label, fontWeight = FontWeight.SemiBold) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp)) },
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    )
}
