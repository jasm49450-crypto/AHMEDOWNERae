package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.BaytnaDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.ThemePreference
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.LocalBaytnaRepository
import com.example.ui.components.EmptyStateCard
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.ActivityLogScreen
import com.example.ui.screens.BillsScreen
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.FamilySettingsScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ShoppingScreen
import com.example.ui.theme.BaytnaTheme
import com.example.ui.viewmodel.BaytnaViewModel
import com.example.ui.viewmodel.HouseholdUiState
import com.example.ui.viewmodel.actorMemberId
import com.example.ui.viewmodel.actorName
import com.example.ui.viewmodel.canExportReports
import com.example.ui.viewmodel.canManageBills
import com.example.ui.viewmodel.canManageBudgets
import com.example.ui.viewmodel.canManageExpenses
import com.example.ui.viewmodel.canManageShopping
import com.example.ui.viewmodel.isOwner

enum class BaytnaTab(val route: String) {
    DASHBOARD("dashboard"),
    EXPENSES("expenses"),
    BUDGET("budget"),
    SHOPPING("shopping"),
    MORE("more"),
    BILLS("bills"),
    REPORTS("reports"),
    FAMILY("family"),
    ACTIVITY("activity")
}

@Composable
fun BaytnaApp() {
    val viewModel: BaytnaViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dao = BaytnaDatabase.getInstance(app).baytnaDao()
                BaytnaViewModel(
                    repository = LocalBaytnaRepository(dao),
                    prefsStore = UserPreferencesStore(app)
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val monthKey by viewModel.selectedMonthKey.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val themePref by viewModel.themePreference.collectAsStateWithLifecycle()
    val strings = remember(language) { stringsFor(language) }
    val layoutDir = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    val isDark = when (themePref) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var currentTab by remember { mutableStateOf(BaytnaTab.DASHBOARD) }
    var pendingExpenseDialog by remember { mutableStateOf(false) }
    var pendingBudgetDialog by remember { mutableStateOf(false) }
    var pendingShoppingDialog by remember { mutableStateOf(false) }
    var pendingBillDialog by remember { mutableStateOf(false) }

    val isSecondaryPhoneScreen = currentTab in setOf(
        BaytnaTab.BILLS, BaytnaTab.REPORTS, BaytnaTab.FAMILY, BaytnaTab.ACTIVITY
    )
    BackHandler(enabled = isSecondaryPhoneScreen) {
        currentTab = BaytnaTab.DASHBOARD
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        BaytnaTheme(darkTheme = isDark) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (val state = uiState) {
                        is HouseholdUiState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }

                        is HouseholdUiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                EmptyStateCard(message = state.message)
                            }
                        }

                        is HouseholdUiState.Ready -> {
                            val unpaidBillsCount = state.bills.count { !it.paid }
                            val actorName = state.actorName()
                            val actorMemberId = state.actorMemberId()

                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val useRail = maxWidth >= 600.dp

                                val content: @Composable () -> Unit = {
                                    when (currentTab) {
                                        BaytnaTab.DASHBOARD -> DashboardScreen(
                                            state = state,
                                            monthKey = monthKey,
                                            strings = strings,
                                            themePreference = themePref,
                                            onShiftMonth = viewModel::shiftMonth,
                                            onToggleLanguage = {
                                                viewModel.setLanguage(if (language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR)
                                            },
                                            onCycleTheme = {
                                                val next = when (themePref) {
                                                    ThemePreference.SYSTEM -> ThemePreference.LIGHT
                                                    ThemePreference.LIGHT -> ThemePreference.DARK
                                                    ThemePreference.DARK -> ThemePreference.SYSTEM
                                                }
                                                viewModel.setTheme(next)
                                            },
                                            onQuickAddExpense = {
                                                pendingExpenseDialog = true
                                                currentTab = BaytnaTab.EXPENSES
                                            },
                                            onQuickAddBill = {
                                                pendingBillDialog = true
                                                currentTab = BaytnaTab.BILLS
                                            },
                                            onQuickAddShopping = {
                                                pendingShoppingDialog = true
                                                currentTab = BaytnaTab.SHOPPING
                                            },
                                            onQuickEditBudget = {
                                                pendingBudgetDialog = true
                                                currentTab = BaytnaTab.BUDGET
                                            },
                                            onNavigateToExpenses = { currentTab = BaytnaTab.EXPENSES },
                                            onNavigateToBills = { currentTab = BaytnaTab.BILLS },
                                            onNavigateToShopping = { currentTab = BaytnaTab.SHOPPING },
                                            onNavigateToActivity = { currentTab = BaytnaTab.ACTIVITY }
                                        )

                                        BaytnaTab.EXPENSES -> ExpensesScreen(
                                            expenses = state.expenses,
                                            monthKey = monthKey,
                                            canManage = state.canManageExpenses(),
                                            strings = strings,
                                            onShiftMonth = viewModel::shiftMonth,
                                            onAddExpense = { t, desc, amt, cat, pm, dateMs ->
                                                viewModel.addExpense(
                                                    state.activeFamily, actorMemberId, actorName,
                                                    t, desc, amt, cat, pm, dateMs
                                                )
                                            },
                                            onUpdateExpense = { exp, t, desc, amt, cat, pm, dateMs ->
                                                viewModel.updateExpense(
                                                    state.activeFamily, actorName, exp,
                                                    t, desc, amt, cat, pm, dateMs
                                                )
                                            },
                                            onDeleteExpense = { exp ->
                                                viewModel.deleteExpense(state.activeFamily, actorName, exp)
                                            },
                                            showCreateDialogInitially = pendingExpenseDialog,
                                            onConsumedInitialDialog = { pendingExpenseDialog = false }
                                        )

                                        BaytnaTab.BUDGET -> BudgetScreen(
                                            budgets = state.budgets,
                                            expenses = state.expenses,
                                            monthKey = monthKey,
                                            canManage = state.canManageBudgets(),
                                            strings = strings,
                                            onShiftMonth = viewModel::shiftMonth,
                                            onSaveBudget = { mk, total, catLimits ->
                                                viewModel.saveBudget(state.activeFamily, actorName, mk, total, catLimits)
                                            },
                                            showEditorInitially = pendingBudgetDialog,
                                            onConsumedInitialDialog = { pendingBudgetDialog = false }
                                        )

                                        BaytnaTab.SHOPPING -> ShoppingScreen(
                                            shoppingLists = state.shoppingLists,
                                            shoppingItems = state.shoppingItems,
                                            canManage = state.canManageShopping(),
                                            strings = strings,
                                            onCreateList = { title, note, onCreated ->
                                                viewModel.createShoppingList(state.activeFamily, actorName, title, note, onCreated)
                                            },
                                            onAddItem = { listId, name, qty, price ->
                                                viewModel.addShoppingItem(state.activeFamily, actorName, listId, name, qty, price)
                                            },
                                            onUpdateItem = { item, name, qty, price ->
                                                viewModel.updateShoppingItem(item, name, qty, price)
                                            },
                                            onTogglePurchased = { item ->
                                                viewModel.toggleShoppingItem(state.activeFamily, actorName, item)
                                            },
                                            onDeleteItem = { item ->
                                                viewModel.deleteShoppingItem(state.activeFamily, actorName, item)
                                            },
                                            showAddItemInitially = pendingShoppingDialog,
                                            onConsumedInitialDialog = { pendingShoppingDialog = false }
                                        )

                                        BaytnaTab.MORE -> MoreHubScreen(
                                            strings = strings,
                                            unpaidBillsCount = unpaidBillsCount,
                                            onOpenBills = { currentTab = BaytnaTab.BILLS },
                                            onOpenReports = { currentTab = BaytnaTab.REPORTS },
                                            onOpenFamily = { currentTab = BaytnaTab.FAMILY },
                                            onOpenActivity = { currentTab = BaytnaTab.ACTIVITY }
                                        )

                                        BaytnaTab.BILLS -> BillsScreen(
                                            bills = state.bills,
                                            canManage = state.canManageBills(),
                                            strings = strings,
                                            onAddBill = { t, bt, amt, due, rec, notes ->
                                                viewModel.addBill(state.activeFamily, actorName, t, bt, amt, due, rec, notes)
                                            },
                                            onMarkPaid = { bill, alsoExp ->
                                                viewModel.markBillPaid(state.activeFamily, actorMemberId, actorName, bill, alsoExp)
                                            },
                                            onDeleteBill = { bill ->
                                                viewModel.deleteBill(state.activeFamily, actorName, bill)
                                            },
                                            showAddInitially = pendingBillDialog,
                                            onConsumedInitialDialog = { pendingBillDialog = false }
                                        )

                                        BaytnaTab.REPORTS -> ReportsScreen(
                                            familyName = state.activeFamily.name,
                                            monthKey = monthKey,
                                            expenses = state.expenses,
                                            budgets = state.budgets,
                                            bills = state.bills,
                                            shoppingItems = state.shoppingItems,
                                            canExport = state.canExportReports(),
                                            strings = strings,
                                            onShiftMonth = viewModel::shiftMonth,
                                            onNotify = viewModel::emitMessage
                                        )

                                        BaytnaTab.FAMILY -> FamilySettingsScreen(
                                            state = state,
                                            isOwner = state.isOwner(),
                                            themePreference = themePref,
                                            strings = strings,
                                            onLanguageChange = viewModel::setLanguage,
                                            onThemeChange = viewModel::setTheme,
                                            onSwitchFamily = viewModel::switchFamily,
                                            onCreateFamily = { famName, ownerName ->
                                                viewModel.createFamily(famName, ownerName)
                                            },
                                            onRenameFamily = { family, newName ->
                                                viewModel.renameFamily(family, newName, actorName)
                                            },
                                            onSwitchMember = viewModel::switchActiveMember,
                                            onAddMember = { name, e, b, s, bi, r ->
                                                viewModel.addMember(state.activeFamily, actorName, name, e, b, s, bi, r)
                                            },
                                            onUpdatePermissions = { member, e, b, s, bi, r ->
                                                viewModel.updateMemberPermissions(state.activeFamily, member, actorName, e, b, s, bi, r)
                                            },
                                            onRemoveMember = { member ->
                                                viewModel.removeMember(state.activeFamily, member, actorName)
                                            }
                                        )

                                        BaytnaTab.ACTIVITY -> ActivityLogScreen(
                                            logs = state.activityLogs,
                                            strings = strings
                                        )
                                    }
                                }

                                if (useRail) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            val railItems = listOf(
                                                Triple(BaytnaTab.DASHBOARD, strings.navDashboard, Icons.Filled.Dashboard),
                                                Triple(BaytnaTab.EXPENSES, strings.navExpenses, Icons.Filled.AccountBalanceWallet),
                                                Triple(BaytnaTab.BUDGET, strings.navBudget, Icons.Filled.Savings),
                                                Triple(BaytnaTab.SHOPPING, strings.navShopping, Icons.Filled.ShoppingCart),
                                                Triple(BaytnaTab.BILLS, strings.navBills, Icons.Filled.Receipt),
                                                Triple(BaytnaTab.REPORTS, strings.navReports, Icons.Filled.Assessment),
                                                Triple(BaytnaTab.FAMILY, strings.navFamily, Icons.Filled.FamilyRestroom),
                                                Triple(BaytnaTab.ACTIVITY, strings.navActivity, Icons.Filled.History)
                                            )
                                            railItems.forEach { (tab, label, icon) ->
                                                NavigationRailItem(
                                                    selected = currentTab == tab,
                                                    onClick = { currentTab = tab },
                                                    icon = {
                                                        if (tab == BaytnaTab.BILLS && unpaidBillsCount > 0) {
                                                            BadgedBox(badge = { Badge { Text("$unpaidBillsCount") } }) {
                                                                Icon(icon, contentDescription = label)
                                                            }
                                                        } else {
                                                            Icon(icon, contentDescription = label)
                                                        }
                                                    },
                                                    label = { Text(label) },
                                                    modifier = Modifier.testTag("nav_rail_${tab.route}")
                                                )
                                            }
                                        }
                                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                            content()
                                        }
                                    }
                                } else {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            content()
                                        }
                                        NavigationBar {
                                            val bottomItems = listOf(
                                                Triple(BaytnaTab.DASHBOARD, strings.navDashboard, Icons.Filled.Dashboard),
                                                Triple(BaytnaTab.EXPENSES, strings.navExpenses, Icons.Filled.AccountBalanceWallet),
                                                Triple(BaytnaTab.BUDGET, strings.navBudget, Icons.Filled.Savings),
                                                Triple(BaytnaTab.SHOPPING, strings.navShopping, Icons.Filled.ShoppingCart),
                                                Triple(BaytnaTab.MORE, strings.navMore, Icons.Filled.MoreHoriz)
                                            )
                                            bottomItems.forEach { (tab, label, icon) ->
                                                val isSelected = currentTab == tab ||
                                                    (tab == BaytnaTab.MORE && isSecondaryPhoneScreen)
                                                NavigationBarItem(
                                                    selected = isSelected,
                                                    onClick = { currentTab = tab },
                                                    icon = {
                                                        if (tab == BaytnaTab.MORE && unpaidBillsCount > 0) {
                                                            BadgedBox(badge = { Badge { Text("$unpaidBillsCount") } }) {
                                                                Icon(icon, contentDescription = label)
                                                            }
                                                        } else {
                                                            Icon(icon, contentDescription = label)
                                                        }
                                                    },
                                                    label = { Text(label) },
                                                    modifier = Modifier.testTag("nav_bar_${tab.route}")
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
    }
}
