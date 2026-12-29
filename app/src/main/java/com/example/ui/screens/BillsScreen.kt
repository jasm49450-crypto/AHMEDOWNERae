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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.Bill
import com.example.data.model.BillType
import com.example.ui.components.BaytnaCard
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.billTypeIcon
import com.example.ui.i18n.BaytnaStrings
import com.example.ui.theme.DangerRed
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WarningAmber
import com.example.util.Formatters

@Composable
fun BillsScreen(
    bills: List<Bill>,
    canManage: Boolean,
    strings: BaytnaStrings,
    onAddBill: (String, BillType, Long, Long, Boolean, String) -> Unit,
    onMarkPaid: (Bill, Boolean) -> Unit,
    onDeleteBill: (Bill) -> Unit,
    showAddInitially: Boolean = false,
    onConsumedInitialDialog: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember(showAddInitially) { mutableStateOf(showAddInitially) }
    var pendingPayBill by remember { mutableStateOf<Bill?>(null) }
    var pendingDelete by remember { mutableStateOf<Bill?>(null) }

    val now = System.currentTimeMillis()
    val sevenDaysMs = 7L * 24L * 60L * 60L * 1000L

    val unpaidBills = remember(bills) { bills.filter { !it.paid } }
    val paidBills = remember(bills) { bills.filter { it.paid }.sortedByDescending { it.paidAtMillis } }
    val reminderBills = remember(unpaidBills, now) {
        unpaidBills.filter { it.dueDateMillis <= now + sevenDaysMs }
    }

    val shownBills = if (selectedTab == 0) unpaidBills else paidBills

    Scaffold(
        floatingActionButton = {
            if (canManage) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = TealPrimary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.testTag("fab_add_bill")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = strings.addBill)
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
                Text(
                    text = strings.billsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (reminderBills.isNotEmpty()) {
                item {
                    Surface(
                        color = WarningAmber.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = WarningAmber)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.inAppRemindersTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = WarningAmber
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            reminderBills.take(3).forEach { bill ->
                                val isOverdue = bill.dueDateMillis < now
                                Text(
                                    text = "• ${bill.title} — ${Formatters.formatIqd(bill.amountIqd, strings.language)} (${if (isOverdue) strings.overdueBadge else strings.upcomingBadge})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            item {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("${strings.unpaidTab} (${unpaidBills.size})") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("${strings.paidHistoryTab} (${paidBills.size})") }
                    )
                }
            }

            if (shownBills.isEmpty()) {
                item {
                    EmptyStateCard(
                        message = if (selectedTab == 0) strings.unpaidTab else strings.paidHistoryTab,
                        actionLabel = if (canManage && selectedTab == 0) strings.addBill else null,
                        onAction = if (canManage && selectedTab == 0) { { showAddDialog = true } } else null
                    )
                }
            } else {
                items(shownBills, key = { it.id }) { bill ->
                    val bType = BillType.fromRaw(bill.billType)
                    val isOverdue = !bill.paid && bill.dueDateMillis < now
                    val isUpcoming = !bill.paid && !isOverdue && bill.dueDateMillis <= now + sevenDaysMs
                    BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(TealPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(billTypeIcon(bType), contentDescription = null, tint = TealPrimary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = bill.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (bill.recurringMonthly) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(Icons.Filled.Repeat, contentDescription = strings.recurringMonthlyLabel, modifier = Modifier.size(16.dp), tint = TealPrimary)
                                    }
                                }
                                Text(
                                    text = strings.billTypeLabel(bType),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TealPrimary
                                )
                                Text(
                                    text = "${strings.dueDateLabel}: ${Formatters.formatDate(bill.dueDateMillis, strings.language)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (bill.paid && bill.paidByName.isNotBlank()) {
                                    Text(
                                        text = "${strings.paidBadge}: ${bill.paidByName} • ${Formatters.formatDate(bill.paidAtMillis, strings.language)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SuccessGreen
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Formatters.formatIqd(bill.amountIqd, strings.language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val badgeText = when {
                                    bill.paid -> strings.paidBadge
                                    isOverdue -> strings.overdueBadge
                                    isUpcoming -> strings.upcomingBadge
                                    else -> null
                                }
                                val badgeColor = when {
                                    bill.paid -> SuccessGreen
                                    isOverdue -> DangerRed
                                    else -> WarningAmber
                                }
                                if (badgeText != null) {
                                    Surface(
                                        color = badgeColor.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = badgeText,
                                            color = badgeColor,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (canManage) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!bill.paid) {
                                    Button(
                                        onClick = { pendingPayBill = bill },
                                        modifier = Modifier.testTag("pay_bill_${bill.id}")
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.markAsPaid)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                IconButton(onClick = { pendingDelete = bill }) {
                                    Icon(Icons.Filled.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddBillDialog(
            strings = strings,
            onDismiss = {
                showAddDialog = false
                onConsumedInitialDialog()
            },
            onSave = { title, type, amt, due, recurring, notes ->
                onAddBill(title, type, amt, due, recurring, notes)
                showAddDialog = false
                onConsumedInitialDialog()
            }
        )
    }

    val toPay = pendingPayBill
    if (toPay != null) {
        var alsoRecordExpense by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { pendingPayBill = null },
            title = { Text(strings.markAsPaid, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${toPay.title} — ${Formatters.formatIqd(toPay.amountIqd, strings.language)}")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = alsoRecordExpense, onCheckedChange = { alsoRecordExpense = it })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (strings.language == AppLanguage.AR) "تسجيل الفاتورة كمصروف في هذا الشهر أيضاً" else "Also record this payment as an expense",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onMarkPaid(toPay, alsoRecordExpense)
                    pendingPayBill = null
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { pendingPayBill = null }) { Text(strings.cancel) }
            }
        )
    }

    val toDelete = pendingDelete
    if (toDelete != null) {
        ConfirmDeleteDialog(
            strings = strings,
            onConfirm = {
                onDeleteBill(toDelete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddBillDialog(
    strings: BaytnaStrings,
    onDismiss: () -> Unit,
    onSave: (String, BillType, Long, Long, Boolean, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var billType by remember { mutableStateOf(BillType.ELECTRICITY) }
    var amountText by remember { mutableStateOf("") }
    var dueDateMillis by remember { mutableLongStateOf(System.currentTimeMillis() + 3L * 24 * 60 * 60 * 1000) }
    var recurring by remember { mutableStateOf(true) }
    var notes by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addBill, fontWeight = FontWeight.Bold) },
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
                    modifier = Modifier.fillMaxWidth().testTag("bill_title_input")
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { s -> amountText = s.filter { it.isDigit() } },
                    label = { Text(strings.amountIqd) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("bill_amount_input")
                )
                Text(strings.billTypeLabel, style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(BillType.entries) { bt ->
                        FilterChip(
                            selected = billType == bt,
                            onClick = { billType = bt },
                            label = { Text(strings.billTypeLabel(bt)) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${strings.dueDateLabel}: ${Formatters.formatDate(dueDateMillis, strings.language)}")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.recurringMonthlyLabel, style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = recurring, onCheckedChange = { recurring = it })
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.notesLabel) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (err != null) {
                    Text(err.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    if (title.isBlank()) err = strings.requiredFieldError
                    else if (amt <= 0L) err = strings.invalidAmountError
                    else onSave(title, billType, amt, dueDateMillis, recurring, notes)
                },
                modifier = Modifier.testTag("bill_save_button")
            ) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dueDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { dueDateMillis = it }
                        showDatePicker = false
                    }
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
            }
        ) { DatePicker(state = pickerState) }
    }
}
