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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.PaymentMethod
import com.example.ui.components.BaytnaCard
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.i18n.BaytnaStrings
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TealPrimary
import com.example.util.Formatters

@Composable
fun ExpensesScreen(
    expenses: List<Expense>,
    monthKey: String,
    canManage: Boolean,
    strings: BaytnaStrings,
    onShiftMonth: (Int) -> Unit,
    onAddExpense: (String, String, Long, ExpenseCategory, PaymentMethod, Long) -> Unit,
    onUpdateExpense: (Expense, String, String, Long, ExpenseCategory, PaymentMethod, Long) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    showCreateDialogInitially: Boolean = false,
    onConsumedInitialDialog: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ExpenseCategory?>(null) }
    var editingExpense by remember { mutableStateOf<Expense?>(null) }
    var showAddDialog by remember(showCreateDialogInitially) { mutableStateOf(showCreateDialogInitially) }
    var pendingDelete by remember { mutableStateOf<Expense?>(null) }

    val filteredExpenses = remember(expenses, monthKey, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        expenses.filter { e ->
            e.monthKey == monthKey &&
                (selectedCategory == null || ExpenseCategory.fromRaw(e.category) == selectedCategory) &&
                (q.isEmpty() ||
                    e.title.lowercase().contains(q) ||
                    e.description.lowercase().contains(q) ||
                    e.createdByName.lowercase().contains(q))
        }
    }

    val totalFiltered = remember(filteredExpenses) { filteredExpenses.sumOf { it.amountIqd } }

    Scaffold(
        floatingActionButton = {
            if (canManage) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = TealPrimary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.testTag("fab_add_expense")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = strings.addExpense)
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

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchExpensesHint) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_search_input")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text(strings.allCategories) }
                        )
                    }
                    items(ExpenseCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(strings.categoryLabel(cat)) }
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${filteredExpenses.size} • ${strings.totalMonthlyExpenses}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = Formatters.formatIqd(totalFiltered, strings.language),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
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

            if (filteredExpenses.isEmpty()) {
                item {
                    EmptyStateCard(
                        message = strings.noExpensesYet,
                        actionLabel = if (canManage) strings.addExpense else null,
                        onAction = if (canManage) { { showAddDialog = true } } else null
                    )
                }
            } else {
                items(filteredExpenses, key = { it.id }) { expense ->
                    val cat = ExpenseCategory.fromRaw(expense.category)
                    val pm = PaymentMethod.fromRaw(expense.paymentMethod)
                    BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(categoryColor(cat).copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryIcon(cat),
                                    contentDescription = null,
                                    tint = categoryColor(cat),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = expense.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${strings.categoryLabel(cat)} • ${strings.paymentMethodLabel(pm)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TealPrimary
                                )
                                if (expense.description.isNotBlank()) {
                                    Text(
                                        text = expense.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${strings.recordedBy}: ${expense.createdByName} • ${Formatters.formatDate(expense.expenseDateMillis, strings.language)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Formatters.formatIqd(expense.amountIqd, strings.language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                                if (canManage) {
                                    Row {
                                        IconButton(
                                            onClick = { editingExpense = expense },
                                            modifier = Modifier.testTag("edit_expense_${expense.id}")
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = strings.edit, modifier = Modifier.size(20.dp))
                                        }
                                        IconButton(
                                            onClick = { pendingDelete = expense },
                                            modifier = Modifier.testTag("delete_expense_${expense.id}")
                                        ) {
                                            Icon(
                                                Icons.Filled.Delete,
                                                contentDescription = strings.delete,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ExpenseEditorDialog(
            strings = strings,
            initial = null,
            onDismiss = {
                showAddDialog = false
                onConsumedInitialDialog()
            },
            onSave = { t, desc, amt, cat, pm, dateMillis ->
                onAddExpense(t, desc, amt, cat, pm, dateMillis)
                showAddDialog = false
                onConsumedInitialDialog()
            }
        )
    }

    val toEdit = editingExpense
    if (toEdit != null) {
        ExpenseEditorDialog(
            strings = strings,
            initial = toEdit,
            onDismiss = { editingExpense = null },
            onSave = { t, desc, amt, cat, pm, dateMillis ->
                onUpdateExpense(toEdit, t, desc, amt, cat, pm, dateMillis)
                editingExpense = null
            }
        )
    }

    val toDelete = pendingDelete
    if (toDelete != null) {
        ConfirmDeleteDialog(
            strings = strings,
            onConfirm = {
                onDeleteExpense(toDelete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseEditorDialog(
    strings: BaytnaStrings,
    initial: Expense?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, ExpenseCategory, PaymentMethod, Long) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var amountText by remember { mutableStateOf(initial?.amountIqd?.toString() ?: "") }
    var category by remember { mutableStateOf(ExpenseCategory.fromRaw(initial?.category)) }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.fromRaw(initial?.paymentMethod)) }
    var dateMillis by remember { mutableLongStateOf(initial?.expenseDateMillis?.takeIf { it > 0L } ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) strings.addExpense else strings.edit,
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
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.title) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_title_input")
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input -> amountText = input.filter { it.isDigit() } },
                    label = { Text(strings.amountIqd) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_amount_input")
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${strings.date}: ${Formatters.formatDate(dateMillis, strings.language)}")
                }

                Text(strings.category, style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ExpenseCategory.entries) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(strings.categoryLabel(cat)) }
                        )
                    }
                }

                Text(strings.paymentMethod, style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PaymentMethod.entries) { pm ->
                        FilterChip(
                            selected = paymentMethod == pm,
                            onClick = { paymentMethod = pm },
                            label = { Text(strings.paymentMethodLabel(pm)) }
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(strings.description) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(errorMsg.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    if (title.isBlank()) {
                        errorMsg = strings.requiredFieldError
                    } else if (amt <= 0L) {
                        errorMsg = strings.invalidAmountError
                    } else {
                        onSave(title, description, amt, category, paymentMethod, dateMillis)
                    }
                },
                modifier = Modifier.testTag("expense_save_button")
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

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { dateMillis = it }
                        showDatePicker = false
                    }
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
