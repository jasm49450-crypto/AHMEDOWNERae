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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.ShoppingItem
import com.example.data.model.ShoppingList
import com.example.ui.components.BaytnaCard
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.i18n.BaytnaStrings
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealPrimary
import com.example.util.Formatters

@Composable
fun ShoppingScreen(
    shoppingLists: List<ShoppingList>,
    shoppingItems: List<ShoppingItem>,
    canManage: Boolean,
    strings: BaytnaStrings,
    onCreateList: (String, String, (String) -> Unit) -> Unit,
    onAddItem: (String, String, String, Long) -> Unit,
    onUpdateItem: (ShoppingItem, String, String, Long) -> Unit,
    onTogglePurchased: (ShoppingItem) -> Unit,
    onDeleteItem: (ShoppingItem) -> Unit,
    showAddItemInitially: Boolean = false,
    onConsumedInitialDialog: () -> Unit = {}
) {
    var selectedListId by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateListDialog by remember { mutableStateOf(false) }
    var showAddItemDialog by remember(showAddItemInitially) { mutableStateOf(showAddItemInitially) }
    var editingItem by remember { mutableStateOf<ShoppingItem?>(null) }
    var pendingDelete by remember { mutableStateOf<ShoppingItem?>(null) }

    LaunchedEffect(shoppingLists) {
        if (selectedListId == null || shoppingLists.none { it.id == selectedListId }) {
            selectedListId = shoppingLists.firstOrNull()?.id
        }
    }

    val activeListId = selectedListId ?: shoppingLists.firstOrNull()?.id
    val listItems = remember(shoppingItems, activeListId) {
        if (activeListId == null) emptyList() else shoppingItems.filter { it.listId == activeListId }
    }
    val displayedItems = remember(listItems, selectedTab) {
        if (selectedTab == 0) listItems.filter { !it.purchased } else listItems.filter { it.purchased }
    }
    val pendingEst = remember(listItems) { listItems.filter { !it.purchased }.sumOf { it.estimatedPriceIqd } }

    Scaffold(
        floatingActionButton = {
            if (canManage && activeListId != null) {
                FloatingActionButton(
                    onClick = { showAddItemDialog = true },
                    containerColor = TealPrimary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.testTag("fab_add_shopping_item")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = strings.addShoppingItem)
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.shoppingListsTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (canManage) {
                        AssistChip(
                            onClick = { showCreateListDialog = true },
                            label = { Text(strings.createList) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.height(48.dp).testTag("create_shopping_list_button")
                        )
                    }
                }
            }

            if (shoppingLists.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(shoppingLists, key = { it.id }) { list ->
                            FilterChip(
                                selected = list.id == activeListId,
                                onClick = { selectedListId = list.id },
                                label = { Text(list.title) }
                            )
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${listItems.count { !it.purchased }} ${strings.pendingItemsCount}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = Formatters.formatIqd(pendingEst, strings.language),
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item {
                    TabRow(selectedTabIndex = selectedTab) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("${strings.activeItemsTab} (${listItems.count { !it.purchased }})") }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("${strings.historyItemsTab} (${listItems.count { it.purchased }})") }
                        )
                    }
                }
            }

            if (shoppingLists.isEmpty()) {
                item {
                    EmptyStateCard(
                        message = strings.shoppingListsTitle,
                        actionLabel = if (canManage) strings.createList else null,
                        onAction = if (canManage) { { showCreateListDialog = true } } else null
                    )
                }
            } else if (displayedItems.isEmpty()) {
                item {
                    EmptyStateCard(
                        message = if (selectedTab == 0) strings.activeItemsTab else strings.historyItemsTab,
                        actionLabel = if (canManage && selectedTab == 0) strings.addShoppingItem else null,
                        onAction = if (canManage && selectedTab == 0) { { showAddItemDialog = true } } else null
                    )
                }
            } else {
                items(displayedItems, key = { it.id }) { item ->
                    BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = item.purchased,
                                onCheckedChange = if (canManage) { _ -> onTogglePurchased(item) } else null,
                                modifier = Modifier.testTag("shopping_check_${item.id}")
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.name} (${item.quantityText})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = if (item.purchased) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text(
                                    text = "${strings.addedByLabel}: ${item.addedByName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (item.purchased && item.completedByName.isNotBlank()) {
                                    Text(
                                        text = "${strings.purchasedByLabel}: ${item.completedByName} • ${Formatters.formatDate(item.completedAtMillis, strings.language)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SuccessGreen
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                if (item.estimatedPriceIqd > 0L) {
                                    Text(
                                        text = Formatters.formatIqd(item.estimatedPriceIqd, strings.language),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (canManage) {
                                    Row {
                                        IconButton(onClick = { editingItem = item }) {
                                            Icon(Icons.Filled.Edit, contentDescription = strings.edit, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { pendingDelete = item }) {
                                            Icon(Icons.Filled.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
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

    if (showCreateListDialog) {
        var title by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateListDialog = false },
            title = { Text(strings.createList, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(strings.listTitleLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("shopping_list_title_input")
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(strings.notesLabel) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onCreateList(title, note) { newId -> selectedListId = newId }
                            showCreateListDialog = false
                        }
                    },
                    modifier = Modifier.testTag("shopping_list_save_button")
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateListDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showAddItemDialog) {
        if (activeListId == null) {
            showAddItemDialog = false
            showCreateListDialog = true
            onConsumedInitialDialog()
        } else {
            ShoppingItemDialog(
                strings = strings,
                initial = null,
                onDismiss = {
                    showAddItemDialog = false
                    onConsumedInitialDialog()
                },
                onSave = { name, qty, price ->
                    onAddItem(activeListId, name, qty, price)
                    showAddItemDialog = false
                    onConsumedInitialDialog()
                }
            )
        }
    }

    val toEdit = editingItem
    if (toEdit != null) {
        ShoppingItemDialog(
            strings = strings,
            initial = toEdit,
            onDismiss = { editingItem = null },
            onSave = { name, qty, price ->
                onUpdateItem(toEdit, name, qty, price)
                editingItem = null
            }
        )
    }

    val toDelete = pendingDelete
    if (toDelete != null) {
        ConfirmDeleteDialog(
            strings = strings,
            onConfirm = {
                onDeleteItem(toDelete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun ShoppingItemDialog(
    strings: BaytnaStrings,
    initial: ShoppingItem?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var quantity by remember { mutableStateOf(initial?.quantityText ?: "1") }
    var priceText by remember { mutableStateOf(initial?.estimatedPriceIqd?.takeIf { it > 0L }?.toString() ?: "") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addShoppingItem else strings.edit, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.itemNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("shopping_item_name_input")
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text(strings.quantityLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { s -> priceText = s.filter { it.isDigit() } },
                    label = { Text(strings.estimatedPriceLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                    if (name.isBlank()) {
                        err = strings.requiredFieldError
                    } else {
                        val price = priceText.toLongOrNull() ?: 0L
                        onSave(name, quantity.ifBlank { "1" }, price)
                    }
                },
                modifier = Modifier.testTag("shopping_item_save_button")
            ) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
