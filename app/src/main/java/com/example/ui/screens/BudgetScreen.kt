package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Budget
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.ui.components.BaytnaCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.i18n.BaytnaStrings
import com.example.ui.theme.DangerRed
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WarningAmber
import com.example.util.Formatters

@Composable
fun BudgetScreen(
    budgets: List<Budget>,
    expenses: List<Expense>,
    monthKey: String,
    canManage: Boolean,
    strings: BaytnaStrings,
    onShiftMonth: (Int) -> Unit,
    onSaveBudget: (String, Long, Map<String, Long>) -> Unit,
    showEditorInitially: Boolean = false,
    onConsumedInitialDialog: () -> Unit = {}
) {
    var showEditor by remember(showEditorInitially) { mutableStateOf(showEditorInitially) }

    val currentBudget = remember(budgets, monthKey) {
        budgets.firstOrNull { it.monthKey == monthKey }
    }
    val monthExpenses = remember(expenses, monthKey) {
        expenses.filter { it.monthKey == monthKey }
    }
    val totalSpent = remember(monthExpenses) { monthExpenses.sumOf { it.amountIqd } }
    val spentByCategory = remember(monthExpenses) {
        monthExpenses.groupBy { ExpenseCategory.fromRaw(it.category) }
            .mapValues { (_, list) -> list.sumOf { it.amountIqd } }
    }

    Scaffold(
        floatingActionButton = {
            if (canManage) {
                FloatingActionButton(
                    onClick = { showEditor = true },
                    containerColor = TealPrimary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.testTag("fab_edit_budget")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = strings.editBudget)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MonthSelectorBar(
                    monthKey = monthKey,
                    language = strings.language,
                    onPrevious = { onShiftMonth(-1) },
                    onNext = { onShiftMonth(1) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!canManage) {
                item {
                    Text(
                        text = strings.noPermissionHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (currentBudget == null) {
                item {
                    EmptyStateCard(
                        message = strings.noBudgetSet,
                        actionLabel = if (canManage) strings.editBudget else null,
                        onAction = if (canManage) { { showEditor = true } } else null
                    )
                }
            } else {
                val limit = currentBudget.totalLimitIqd
                val remaining = limit - totalSpent
                val ratio = if (limit > 0) (totalSpent.toFloat() / limit.toFloat()).coerceIn(0f, 1f) else 0f
                val pct = if (limit > 0) ((totalSpent.toDouble() / limit.toDouble()) * 100).toInt() else 0
                val barColor = when {
                    limit > 0 && totalSpent > limit -> DangerRed
                    limit > 0 && totalSpent >= (limit * 0.8).toLong() -> WarningAmber
                    else -> TealPrimary
                }

                item {
                    BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Savings, contentDescription = null, tint = TealPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.monthlyBudget,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = barColor
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = Formatters.formatIqd(limit, strings.language),
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = barColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${strings.spentLabel}: ${Formatters.formatIqd(totalSpent, strings.language)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = MonoFontFamily
                            )
                            Text(
                                text = if (remaining >= 0) {
                                    "${strings.remainingLabel}: ${Formatters.formatIqd(remaining, strings.language)}"
                                } else {
                                    "${strings.overByLabel}: ${Formatters.formatIqd(-remaining, strings.language)}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (remaining >= 0) SuccessGreen else DangerRed
                            )
                        }
                        if (limit > 0 && totalSpent >= (limit * 0.8).toLong()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = barColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = barColor, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (totalSpent > limit) strings.budgetAlertExceeded else strings.budgetAlertNear,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = barColor
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = strings.categoryLimitsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(ExpenseCategory.entries) { cat ->
                    val catLimit = currentBudget.categoryLimits[cat.name] ?: 0L
                    val catSpent = spentByCategory[cat] ?: 0L
                    if (catLimit > 0L || catSpent > 0L) {
                        val catRatio = if (catLimit > 0L) (catSpent.toFloat() / catLimit.toFloat()).coerceIn(0f, 1f) else 1f
                        val catBarColor = when {
                            catLimit == 0L -> MaterialTheme.colorScheme.outline
                            catSpent > catLimit -> DangerRed
                            catSpent >= (catLimit * 0.8).toLong() -> WarningAmber
                            else -> TealPrimary
                        }
                        BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(categoryColor(cat).copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = categoryIcon(cat),
                                            contentDescription = null,
                                            tint = categoryColor(cat),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = strings.categoryLabel(cat),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = if (catLimit > 0L) {
                                        "${Formatters.formatCompactIqd(catSpent, strings.language)} / ${Formatters.formatCompactIqd(catLimit, strings.language)}"
                                    } else {
                                        Formatters.formatIqd(catSpent, strings.language)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = MonoFontFamily
                                )
                            }
                            if (catLimit > 0L) {
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { catRatio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    color = catBarColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    strokeCap = StrokeCap.Round
                                )
                                if (catSpent >= (catLimit * 0.8).toLong()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (catSpent > catLimit) strings.budgetAlertExceeded else strings.budgetAlertNear,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = catBarColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        BudgetEditorDialog(
            strings = strings,
            monthKey = monthKey,
            initial = currentBudget,
            onDismiss = {
                showEditor = false
                onConsumedInitialDialog()
            },
            onSave = { total, catLimits ->
                onSaveBudget(monthKey, total, catLimits)
                showEditor = false
                onConsumedInitialDialog()
            }
        )
    }
}

@Composable
private fun BudgetEditorDialog(
    strings: BaytnaStrings,
    monthKey: String,
    initial: Budget?,
    onDismiss: () -> Unit,
    onSave: (Long, Map<String, Long>) -> Unit
) {
    var totalLimitText by remember { mutableStateOf(initial?.totalLimitIqd?.takeIf { it > 0L }?.toString() ?: "") }
    val catTexts = remember {
        mutableStateMapOf<ExpenseCategory, String>().apply {
            ExpenseCategory.entries.forEach { cat ->
                val v = initial?.categoryLimits?.get(cat.name) ?: 0L
                this[cat] = if (v > 0L) v.toString() else ""
            }
        }
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${strings.editBudget} • ${Formatters.formatMonthLabel(monthKey, strings.language)}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = totalLimitText,
                    onValueChange = { s -> totalLimitText = s.filter { it.isDigit() } },
                    label = { Text(strings.totalMonthlyLimitLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_total_input")
                )
                Text(strings.categoryLimitsTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                ExpenseCategory.entries.forEach { cat ->
                    OutlinedTextField(
                        value = catTexts[cat] ?: "",
                        onValueChange = { s -> catTexts[cat] = s.filter { it.isDigit() } },
                        label = { Text(strings.categoryLabel(cat)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (errorMsg != null) {
                    Text(errorMsg.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val total = totalLimitText.toLongOrNull() ?: 0L
                    if (total <= 0L) {
                        errorMsg = strings.invalidAmountError
                    } else {
                        val map = catTexts.entries
                            .mapNotNull { (cat, raw) -> raw.toLongOrNull()?.takeIf { it > 0L }?.let { cat.name to it } }
                            .toMap()
                        onSave(total, map)
                    }
                },
                modifier = Modifier.testTag("budget_save_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
