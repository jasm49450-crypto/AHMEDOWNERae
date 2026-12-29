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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ActivityActionType
import com.example.data.model.ActivityLog
import com.example.data.model.AppLanguage
import com.example.data.model.Family
import com.example.data.model.FamilyMember
import com.example.data.model.FamilyRole
import com.example.data.model.ThemePreference
import com.example.ui.components.BaytnaCard
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.i18n.BaytnaStrings
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TealPrimary
import com.example.ui.viewmodel.HouseholdUiState
import com.example.util.Formatters

@Composable
fun MoreHubScreen(
    strings: BaytnaStrings,
    unpaidBillsCount: Int,
    onOpenBills: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenFamily: () -> Unit,
    onOpenActivity: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.navMore, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        item {
            HubRowCard(
                title = strings.navBills,
                subtitle = if (unpaidBillsCount > 0) "$unpaidBillsCount ${strings.unpaidTab}" else strings.billsTitle,
                icon = Icons.Filled.Receipt,
                onClick = onOpenBills,
                testTag = "more_bills_card"
            )
        }
        item {
            HubRowCard(
                title = strings.navReports,
                subtitle = strings.reportsTitle,
                icon = Icons.Filled.Assessment,
                onClick = onOpenReports,
                testTag = "more_reports_card"
            )
        }
        item {
            HubRowCard(
                title = strings.navFamily,
                subtitle = strings.familySettingsTitle,
                icon = Icons.Filled.FamilyRestroom,
                onClick = onOpenFamily,
                testTag = "more_family_card"
            )
        }
        item {
            HubRowCard(
                title = strings.navActivity,
                subtitle = strings.activityLogTitle,
                icon = Icons.Filled.History,
                onClick = onOpenActivity,
                testTag = "more_activity_card"
            )
        }
    }
}

@Composable
private fun HubRowCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    BaytnaCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(TealPrimary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = TealPrimary)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun FamilySettingsScreen(
    state: HouseholdUiState.Ready,
    isOwner: Boolean,
    themePreference: ThemePreference,
    strings: BaytnaStrings,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onSwitchFamily: (String) -> Unit,
    onCreateFamily: (String, String) -> Unit,
    onRenameFamily: (Family, String) -> Unit,
    onSwitchMember: (String) -> Unit,
    onAddMember: (String, Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onUpdatePermissions: (FamilyMember, Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onRemoveMember: (FamilyMember) -> Unit
) {
    var showCreateFamilyDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var pendingRemove by remember { mutableStateOf<FamilyMember?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(strings.familySettingsTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        // Local device persistence banner
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Storage, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.localStorageNotice, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Language & Theme Card
        item {
            BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = strings.language == AppLanguage.AR,
                        onClick = { onLanguageChange(AppLanguage.AR) },
                        label = { Text("العربية (RTL)") },
                        modifier = Modifier.testTag("lang_ar_chip")
                    )
                    FilterChip(
                        selected = strings.language == AppLanguage.EN,
                        onClick = { onLanguageChange(AppLanguage.EN) },
                        label = { Text("English (LTR)") },
                        modifier = Modifier.testTag("lang_en_chip")
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(strings.themeLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = themePreference == ThemePreference.SYSTEM,
                        onClick = { onThemeChange(ThemePreference.SYSTEM) },
                        label = { Text(strings.themeSystem) }
                    )
                    FilterChip(
                        selected = themePreference == ThemePreference.LIGHT,
                        onClick = { onThemeChange(ThemePreference.LIGHT) },
                        label = { Text(strings.themeLight) }
                    )
                    FilterChip(
                        selected = themePreference == ThemePreference.DARK,
                        onClick = { onThemeChange(ThemePreference.DARK) },
                        label = { Text(strings.themeDark) }
                    )
                }
            }
        }

        // Household Switcher + Create / Rename
        item {
            BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            state.activeFamily.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (isOwner) {
                            IconButton(
                                onClick = { showRenameDialog = true },
                                modifier = Modifier.testTag("rename_family_button")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = strings.renameFamilyBtn, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    TextButton(
                        onClick = { showCreateFamilyDialog = true },
                        modifier = Modifier.testTag("create_family_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.createFamilyBtn)
                    }
                }
                if (state.families.size > 1) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.families, key = { it.id }) { fam ->
                            FilterChip(
                                selected = fam.id == state.activeFamily.id,
                                onClick = { onSwitchFamily(fam.id) },
                                label = { Text(fam.name) }
                            )
                        }
                    }
                }
            }
        }

        // Active Member Switcher
        if (state.members.isNotEmpty()) {
            item {
                BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.activeMemberLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.members, key = { it.id }) { member ->
                            FilterChip(
                                selected = member.id == state.activeMember?.id,
                                onClick = { onSwitchMember(member.id) },
                                label = { Text(member.displayName) },
                                modifier = Modifier.testTag("switch_member_${member.id}")
                            )
                        }
                    }
                }
            }
        }

        // Members & Permissions Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.membersTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (isOwner) {
                    TextButton(
                        onClick = { showAddMemberDialog = true },
                        modifier = Modifier.testTag("add_member_button")
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.addMemberBtn)
                    }
                }
            }
        }

        items(state.members, key = { it.id }) { member ->
            val memberIsOwner = member.role == FamilyRole.OWNER.value
            BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(member.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (memberIsOwner) strings.ownerRole else strings.memberRole,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (memberIsOwner) GoldAccent else TealPrimary
                        )
                    }
                    if (isOwner && !memberIsOwner && member.id != state.activeMember?.id) {
                        IconButton(onClick = { pendingRemove = member }) {
                            Icon(Icons.Filled.Delete, contentDescription = strings.removeMember, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                if (isOwner && !memberIsOwner) {
                    Spacer(modifier = Modifier.height(10.dp))
                    PermissionToggleRow(strings.permExpenses, member.canManageExpenses) { v ->
                        onUpdatePermissions(member, v, member.canManageBudgets, member.canManageShopping, member.canManageBills, member.canExportReports)
                    }
                    PermissionToggleRow(strings.permBudgets, member.canManageBudgets) { v ->
                        onUpdatePermissions(member, member.canManageExpenses, v, member.canManageShopping, member.canManageBills, member.canExportReports)
                    }
                    PermissionToggleRow(strings.permShopping, member.canManageShopping) { v ->
                        onUpdatePermissions(member, member.canManageExpenses, member.canManageBudgets, v, member.canManageBills, member.canExportReports)
                    }
                    PermissionToggleRow(strings.permBills, member.canManageBills) { v ->
                        onUpdatePermissions(member, member.canManageExpenses, member.canManageBudgets, member.canManageShopping, v, member.canExportReports)
                    }
                    PermissionToggleRow(strings.permReports, member.canExportReports) { v ->
                        onUpdatePermissions(member, member.canManageExpenses, member.canManageBudgets, member.canManageShopping, member.canManageBills, v)
                    }
                }
            }
        }
    }

    if (showCreateFamilyDialog) {
        var famName by remember { mutableStateOf("") }
        var ownerName by remember { mutableStateOf(state.activeMember?.displayName ?: "") }
        AlertDialog(
            onDismissRequest = { showCreateFamilyDialog = false },
            title = { Text(strings.createFamilyTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = famName,
                        onValueChange = { famName = it },
                        label = { Text(strings.familyNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it },
                        label = { Text(strings.yourNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (famName.isNotBlank()) {
                        onCreateFamily(famName, ownerName)
                        showCreateFamilyDialog = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFamilyDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showRenameDialog) {
        var newName by remember { mutableStateOf(state.activeFamily.name) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text(strings.renameFamilyBtn, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text(strings.familyNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newName.isNotBlank()) {
                        onRenameFamily(state.activeFamily, newName)
                        showRenameDialog = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showAddMemberDialog) {
        var memberName by remember { mutableStateOf("") }
        var permExpenses by remember { mutableStateOf(true) }
        var permBudgets by remember { mutableStateOf(false) }
        var permShopping by remember { mutableStateOf(true) }
        var permBills by remember { mutableStateOf(true) }
        var permReports by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showAddMemberDialog = false },
            title = { Text(strings.addMemberBtn, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = memberName,
                        onValueChange = { memberName = it },
                        label = { Text(strings.memberNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    PermissionToggleRow(strings.permExpenses, permExpenses) { permExpenses = it }
                    PermissionToggleRow(strings.permBudgets, permBudgets) { permBudgets = it }
                    PermissionToggleRow(strings.permShopping, permShopping) { permShopping = it }
                    PermissionToggleRow(strings.permBills, permBills) { permBills = it }
                    PermissionToggleRow(strings.permReports, permReports) { permReports = it }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (memberName.isNotBlank()) {
                        onAddMember(memberName, permExpenses, permBudgets, permShopping, permBills, permReports)
                        showAddMemberDialog = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showAddMemberDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    val toRemove = pendingRemove
    if (toRemove != null) {
        ConfirmDeleteDialog(
            strings = strings,
            onConfirm = {
                onRemoveMember(toRemove)
                pendingRemove = null
            },
            onDismiss = { pendingRemove = null }
        )
    }
}

@Composable
private fun PermissionToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun ActivityLogScreen(
    logs: List<ActivityLog>,
    strings: BaytnaStrings
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(strings.activityLogTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.auditImmutableNotice, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (logs.isEmpty()) {
            item {
                EmptyStateCard(message = strings.activityLogTitle)
            }
        } else {
            items(logs, key = { it.id }) { log ->
                val action = ActivityActionType.fromRaw(log.actionType)
                val ts = log.createdAtMillis
                BaytnaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(TealPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = log.actorName.take(1).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = TealPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${log.actorName} • ${strings.actionLabel(action)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (log.details.isNotBlank()) "${log.targetTitle} (${log.details})" else log.targetTitle,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (ts > 0L) {
                                Text(
                                    text = Formatters.formatDateTime(ts, strings.language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
