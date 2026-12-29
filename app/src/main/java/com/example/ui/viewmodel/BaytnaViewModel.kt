package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ActivityLog
import com.example.data.model.AppLanguage
import com.example.data.model.Bill
import com.example.data.model.BillType
import com.example.data.model.Budget
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.Family
import com.example.data.model.FamilyMember
import com.example.data.model.FamilyRole
import com.example.data.model.PaymentMethod
import com.example.data.model.ShoppingItem
import com.example.data.model.ShoppingList
import com.example.data.model.ThemePreference
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.LocalBaytnaRepository
import com.example.util.Formatters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface HouseholdUiState {
    data object Loading : HouseholdUiState
    data class Ready(
        val families: List<Family>,
        val activeFamily: Family,
        val activeMember: FamilyMember?,
        val members: List<FamilyMember>,
        val expenses: List<Expense>,
        val budgets: List<Budget>,
        val shoppingLists: List<ShoppingList>,
        val shoppingItems: List<ShoppingItem>,
        val bills: List<Bill>,
        val activityLogs: List<ActivityLog>
    ) : HouseholdUiState

    data class Error(val message: String) : HouseholdUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class BaytnaViewModel(
    private val repository: LocalBaytnaRepository,
    private val prefsStore: UserPreferencesStore
) : ViewModel() {

    private val _selectedMonthKey = MutableStateFlow(Formatters.currentMonthKey())
    val selectedMonthKey: StateFlow<String> = _selectedMonthKey.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages = _messages.asSharedFlow()

    val language: StateFlow<AppLanguage> = prefsStore.languageFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = AppLanguage.AR
    )

    val themePreference: StateFlow<ThemePreference> = prefsStore.themeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ThemePreference.SYSTEM
    )

    init {
        viewModelScope.launch {
            val lang = prefsStore.languageFlow.first()
            repository.ensureDefaultHousehold(lang == AppLanguage.AR)
        }
    }

    val uiState: StateFlow<HouseholdUiState> = combine(
        repository.observeFamilies(),
        prefsStore.activeFamilyIdFlow,
        prefsStore.activeMemberIdFlow
    ) { families, savedFamilyId, savedMemberId ->
        Triple(families, savedFamilyId, savedMemberId)
    }.flatMapLatest { (families, savedFamilyId, savedMemberId) ->
        val activeFamily = families.firstOrNull { it.id == savedFamilyId } ?: families.firstOrNull()
        if (activeFamily == null) {
            flowOf<HouseholdUiState>(HouseholdUiState.Loading)
        } else {
            combine(
                repository.observeMembers(activeFamily.id),
                repository.observeExpenses(activeFamily.id),
                repository.observeBudgets(activeFamily.id),
                repository.observeShoppingLists(activeFamily.id),
                repository.observeShoppingItems(activeFamily.id),
                repository.observeBills(activeFamily.id),
                repository.observeActivityLogs(activeFamily.id)
            ) { results ->
                @Suppress("UNCHECKED_CAST")
                val members = results[0] as List<FamilyMember>
                @Suppress("UNCHECKED_CAST")
                val expenses = results[1] as List<Expense>
                @Suppress("UNCHECKED_CAST")
                val budgets = results[2] as List<Budget>
                @Suppress("UNCHECKED_CAST")
                val lists = results[3] as List<ShoppingList>
                @Suppress("UNCHECKED_CAST")
                val items = results[4] as List<ShoppingItem>
                @Suppress("UNCHECKED_CAST")
                val bills = results[5] as List<Bill>
                @Suppress("UNCHECKED_CAST")
                val logs = results[6] as List<ActivityLog>

                val activeMember = members.firstOrNull { it.id == savedMemberId }
                    ?: members.firstOrNull { it.role == FamilyRole.OWNER.value }
                    ?: members.firstOrNull()

                HouseholdUiState.Ready(
                    families = families,
                    activeFamily = activeFamily,
                    activeMember = activeMember,
                    members = members,
                    expenses = expenses,
                    budgets = budgets,
                    shoppingLists = lists,
                    shoppingItems = items,
                    bills = bills,
                    activityLogs = logs
                )
            }
        }
    }.catch { error ->
        if (error is CancellationException) throw error
        Log.w(TAG, "Failed to load local household", error)
        emit(HouseholdUiState.Error(error.localizedMessage ?: "Database error"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HouseholdUiState.Loading
    )

    fun selectMonth(monthKey: String) {
        _selectedMonthKey.value = monthKey
    }

    fun shiftMonth(delta: Int) {
        _selectedMonthKey.value = Formatters.shiftMonthKey(_selectedMonthKey.value, delta)
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            prefsStore.setLanguage(lang)
        }
    }

    fun setTheme(theme: ThemePreference) {
        viewModelScope.launch {
            prefsStore.setTheme(theme)
        }
    }

    fun switchFamily(familyId: String) {
        viewModelScope.launch {
            prefsStore.setActiveFamilyId(familyId)
        }
    }

    fun switchActiveMember(memberId: String) {
        viewModelScope.launch {
            prefsStore.setActiveMemberId(memberId)
        }
    }

    fun createFamily(familyName: String, ownerName: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createFamily(familyName, ownerName)
            _isBusy.value = false
            res.fold(
                onSuccess = { newId ->
                    prefsStore.setActiveFamilyId(newId)
                    onSuccess()
                },
                onFailure = { _messages.tryEmit(it.localizedMessage ?: "Error creating family") }
            )
        }
    }

    fun renameFamily(family: Family, newName: String, actorName: String) {
        viewModelScope.launch {
            val res = repository.renameFamily(family, newName, actorName)
            res.onFailure { _messages.tryEmit(it.localizedMessage ?: "Failed to rename family") }
        }
    }

    fun addMember(
        family: Family,
        actorName: String,
        displayName: String,
        canManageExpenses: Boolean = true,
        canManageBudgets: Boolean = false,
        canManageShopping: Boolean = true,
        canManageBills: Boolean = true,
        canExportReports: Boolean = true
    ) {
        viewModelScope.launch {
            val res = repository.addMember(
                family = family,
                actorName = actorName,
                displayName = displayName,
                canManageExpenses = canManageExpenses,
                canManageBudgets = canManageBudgets,
                canManageShopping = canManageShopping,
                canManageBills = canManageBills,
                canExportReports = canExportReports
            )
            res.onFailure { _messages.tryEmit(it.localizedMessage ?: "Failed to add member") }
        }
    }

    fun updateMemberPermissions(
        family: Family,
        member: FamilyMember,
        actorName: String,
        canManageExpenses: Boolean,
        canManageBudgets: Boolean,
        canManageShopping: Boolean,
        canManageBills: Boolean,
        canExportReports: Boolean
    ) {
        viewModelScope.launch {
            val res = repository.updateMemberPermissions(
                family, member, actorName,
                canManageExpenses, canManageBudgets, canManageShopping, canManageBills, canExportReports
            )
            res.onFailure { _messages.tryEmit(it.localizedMessage ?: "Failed to update member") }
        }
    }

    fun removeMember(family: Family, member: FamilyMember, actorName: String) {
        viewModelScope.launch {
            val res = repository.removeMember(family, member, actorName)
            res.onFailure { _messages.tryEmit(it.localizedMessage ?: "Failed to remove member") }
        }
    }

    fun addExpense(
        family: Family,
        actorMemberId: String,
        actorName: String,
        title: String,
        description: String,
        amountIqd: Long,
        category: ExpenseCategory,
        paymentMethod: PaymentMethod,
        expenseDateMillis: Long,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addExpense(
                family, actorMemberId, actorName, title, description, amountIqd, category, paymentMethod, expenseDateMillis
            )
            _isBusy.value = false
            res.fold(
                onSuccess = { onSuccess() },
                onFailure = { _messages.tryEmit(it.localizedMessage ?: "Failed to save expense") }
            )
        }
    }

    fun updateExpense(
        family: Family,
        actorName: String,
        original: Expense,
        title: String,
        description: String,
        amountIqd: Long,
        category: ExpenseCategory,
        paymentMethod: PaymentMethod,
        expenseDateMillis: Long,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateExpense(
                family, actorName, original, title, description, amountIqd, category, paymentMethod, expenseDateMillis
            )
            _isBusy.value = false
            res.fold(
                onSuccess = { onSuccess() },
                onFailure = { _messages.tryEmit(it.localizedMessage ?: "Failed to update expense") }
            )
        }
    }

    fun deleteExpense(family: Family, actorName: String, expense: Expense) {
        viewModelScope.launch {
            val res = repository.deleteExpense(family, actorName, expense)
            res.onFailure { _messages.tryEmit(it.localizedMessage ?: "Failed to delete expense") }
        }
    }

    fun saveBudget(
        family: Family,
        actorName: String,
        monthKey: String,
        totalLimitIqd: Long,
        categoryLimits: Map<String, Long>,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveBudget(family, actorName, monthKey, totalLimitIqd, categoryLimits)
            _isBusy.value = false
            res.fold(
                onSuccess = { onSuccess() },
                onFailure = { _messages.tryEmit(it.localizedMessage ?: "Failed to save budget") }
            )
        }
    }

    fun createShoppingList(family: Family, actorName: String, title: String, note: String, onCreated: (String) -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createShoppingList(family, actorName, title, note)
            _isBusy.value = false
            res.fold(
                onSuccess = { onCreated(it) },
                onFailure = { _messages.tryEmit(it.localizedMessage ?: "Failed to create list") }
            )
        }
    }

    fun addShoppingItem(
        family: Family,
        actorName: String,
        listId: String,
        name: String,
        quantityText: String,
        estimatedPriceIqd: Long,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addShoppingItem(family, actorName, listId, name, quantityText, estimatedPriceIqd)
            _isBusy.value = false
            res.fold(
                onSuccess = { onSuccess() },
                onFailure = { _messages.tryEmit(it.localizedMessage ?: "Failed to add item") }
            )
        }
    }

    fun updateShoppingItem(
        original: ShoppingItem,
        name: String,
        quantityText: String,
        estimatedPriceIqd: Long,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateShoppingItem(original, name, quantityText, estimatedPriceIqd)
            _isBusy.value = false
            res.fold(
                onSuccess = { onSuccess() },
                onFailure = { _messages.tryEmit(it.localizedMessage ?: "Failed to update item") }
            )
        }
    }

    fun toggleShoppingItem(family: Family, actorName: String, item: ShoppingItem) {
        viewModelScope.launch {
            val res = repository.toggleShoppingItemPurchased(family, actorName, item)
            res.onFailure { _messages.tryEmit(it.localizedMessage ?: "Failed to update item") }
        }
    }

    fun deleteShoppingItem(family: Family, actorName: String, item: ShoppingItem) {
        viewModelScope.launch {
            val res = repository.deleteShoppingItem(family, actorName, item)
            res.onFailure { _messages.tryEmit(it.localizedMessage ?: "Failed to delete item") }
        }
    }

    fun addBill(
        family: Family,
        actorName: String,
        title: String,
        billType: BillType,
        amountIqd: Long,
        dueDateMillis: Long,
        recurringMonthly: Boolean,
        notes: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addBill(family, actorName, title, billType, amountIqd, dueDateMillis, recurringMonthly, notes)
            _isBusy.value = false
            res.fold(
                onSuccess = { onSuccess() },
                onFailure = { _messages.tryEmit(it.localizedMessage ?: "Failed to add bill") }
            )
        }
    }

    fun markBillPaid(family: Family, actorMemberId: String, actorName: String, bill: Bill, alsoRecordAsExpense: Boolean) {
        viewModelScope.launch {
            val res = repository.markBillPaid(family, actorMemberId, actorName, bill, alsoRecordAsExpense)
            res.onFailure { _messages.tryEmit(it.localizedMessage ?: "Failed to pay bill") }
        }
    }

    fun deleteBill(family: Family, actorName: String, bill: Bill) {
        viewModelScope.launch {
            val res = repository.deleteBill(family, actorName, bill)
            res.onFailure { _messages.tryEmit(it.localizedMessage ?: "Failed to delete bill") }
        }
    }

    fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    private companion object {
        const val TAG = "BaytnaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

fun HouseholdUiState.Ready.actorName(): String =
    activeMember?.displayName?.takeIf { it.isNotBlank() } ?: "مدير العائلة"

fun HouseholdUiState.Ready.actorMemberId(): String =
    activeMember?.id ?: LocalBaytnaRepository.DEFAULT_OWNER_ID

fun HouseholdUiState.Ready.isOwner(): Boolean =
    activeMember == null || activeMember.role == FamilyRole.OWNER.value

fun HouseholdUiState.Ready.canManageExpenses(): Boolean =
    isOwner() || (activeMember?.canManageExpenses == true)

fun HouseholdUiState.Ready.canManageBudgets(): Boolean =
    isOwner() || (activeMember?.canManageBudgets == true)

fun HouseholdUiState.Ready.canManageShopping(): Boolean =
    isOwner() || (activeMember?.canManageShopping == true)

fun HouseholdUiState.Ready.canManageBills(): Boolean =
    isOwner() || (activeMember?.canManageBills == true)

fun HouseholdUiState.Ready.canExportReports(): Boolean =
    isOwner() || (activeMember?.canExportReports == true)
