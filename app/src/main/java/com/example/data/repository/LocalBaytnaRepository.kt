package com.example.data.repository

import com.example.data.local.ActivityLogEntity
import com.example.data.local.BaytnaDao
import com.example.data.local.BillEntity
import com.example.data.local.BudgetEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.FamilyEntity
import com.example.data.local.FamilyMemberEntity
import com.example.data.local.ShoppingItemEntity
import com.example.data.local.ShoppingListEntity
import com.example.data.local.encodeCategoryLimits
import com.example.data.local.toDomain
import com.example.data.model.ActivityActionType
import com.example.data.model.ActivityLog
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
import com.example.util.Formatters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class LocalBaytnaRepository(
    private val dao: BaytnaDao
) {
    suspend fun ensureDefaultHousehold(isArabic: Boolean) {
        if (dao.countFamilies() > 0) return
        val now = System.currentTimeMillis()
        val defaultFamilyId = DEFAULT_FAMILY_ID
        val defaultOwnerId = DEFAULT_OWNER_ID
        val familyName = if (isArabic) "بيتنا" else "Baytna Home"
        val ownerName = if (isArabic) "مدير العائلة" else "Family Owner"

        dao.insertFamily(
            FamilyEntity(
                id = defaultFamilyId,
                name = familyName,
                currency = "IQD",
                createdAtMillis = now
            )
        )
        dao.insertMember(
            FamilyMemberEntity(
                id = defaultOwnerId,
                familyId = defaultFamilyId,
                displayName = ownerName,
                role = FamilyRole.OWNER.value,
                canManageExpenses = true,
                canManageBudgets = true,
                canManageShopping = true,
                canManageBills = true,
                canExportReports = true,
                createdAtMillis = now
            )
        )
    }

    fun observeFamilies(): Flow<List<Family>> =
        dao.observeFamilies().map { list -> list.map { it.toDomain() } }

    fun observeMembers(familyId: String): Flow<List<FamilyMember>> =
        dao.observeMembers(familyId).map { list -> list.map { it.toDomain() } }

    fun observeExpenses(familyId: String): Flow<List<Expense>> =
        dao.observeExpenses(familyId).map { list -> list.map { it.toDomain() } }

    fun observeBudgets(familyId: String): Flow<List<Budget>> =
        dao.observeBudgets(familyId).map { list -> list.map { it.toDomain() } }

    fun observeShoppingLists(familyId: String): Flow<List<ShoppingList>> =
        dao.observeShoppingLists(familyId).map { list -> list.map { it.toDomain() } }

    fun observeShoppingItems(familyId: String): Flow<List<ShoppingItem>> =
        dao.observeShoppingItems(familyId).map { list -> list.map { it.toDomain() } }

    fun observeBills(familyId: String): Flow<List<Bill>> =
        dao.observeBills(familyId).map { list -> list.map { it.toDomain() } }

    fun observeActivityLogs(familyId: String): Flow<List<ActivityLog>> =
        dao.observeActivityLogs(familyId).map { list -> list.map { it.toDomain() } }

    suspend fun createFamily(familyName: String, ownerName: String): Result<String> = runCatching {
        val cleanFamily = familyName.trim()
        val cleanOwner = ownerName.trim().ifBlank { "مدير العائلة" }
        require(cleanFamily.isNotEmpty()) { "Family name cannot be empty" }
        val now = System.currentTimeMillis()
        val familyId = "fam_${UUID.randomUUID().toString().take(8)}"
        val ownerId = "mem_${UUID.randomUUID().toString().take(8)}"
        dao.insertFamily(
            FamilyEntity(
                id = familyId,
                name = cleanFamily,
                currency = "IQD",
                createdAtMillis = now
            )
        )
        dao.insertMember(
            FamilyMemberEntity(
                id = ownerId,
                familyId = familyId,
                displayName = cleanOwner,
                role = FamilyRole.OWNER.value,
                canManageExpenses = true,
                canManageBudgets = true,
                canManageShopping = true,
                canManageBills = true,
                canExportReports = true,
                createdAtMillis = now
            )
        )
        logActivity(
            familyId = familyId,
            actorName = cleanOwner,
            action = ActivityActionType.MEMBER_JOINED,
            targetTitle = cleanFamily,
            details = cleanOwner
        )
        familyId
    }

    suspend fun renameFamily(family: Family, newName: String, actorName: String): Result<Unit> = runCatching {
        val clean = newName.trim()
        require(clean.isNotEmpty()) { "Family name cannot be empty" }
        dao.updateFamily(
            FamilyEntity(
                id = family.id,
                name = clean,
                currency = family.currency,
                createdAtMillis = family.createdAtMillis
            )
        )
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.MEMBER_UPDATED,
            targetTitle = clean
        )
    }

    suspend fun addMember(
        family: Family,
        actorName: String,
        displayName: String,
        canManageExpenses: Boolean,
        canManageBudgets: Boolean,
        canManageShopping: Boolean,
        canManageBills: Boolean,
        canExportReports: Boolean
    ): Result<String> = runCatching {
        val clean = displayName.trim()
        require(clean.isNotEmpty()) { "Member name cannot be empty" }
        val id = "mem_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        dao.insertMember(
            FamilyMemberEntity(
                id = id,
                familyId = family.id,
                displayName = clean,
                role = FamilyRole.MEMBER.value,
                canManageExpenses = canManageExpenses,
                canManageBudgets = canManageBudgets,
                canManageShopping = canManageShopping,
                canManageBills = canManageBills,
                canExportReports = canExportReports,
                createdAtMillis = now
            )
        )
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.MEMBER_JOINED,
            targetTitle = clean
        )
        id
    }

    suspend fun updateMemberPermissions(
        family: Family,
        member: FamilyMember,
        actorName: String,
        canManageExpenses: Boolean,
        canManageBudgets: Boolean,
        canManageShopping: Boolean,
        canManageBills: Boolean,
        canExportReports: Boolean
    ): Result<Unit> = runCatching {
        dao.updateMember(
            FamilyMemberEntity(
                id = member.id,
                familyId = member.familyId,
                displayName = member.displayName,
                role = member.role,
                canManageExpenses = canManageExpenses,
                canManageBudgets = canManageBudgets,
                canManageShopping = canManageShopping,
                canManageBills = canManageBills,
                canExportReports = canExportReports,
                createdAtMillis = member.createdAtMillis
            )
        )
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.MEMBER_UPDATED,
            targetTitle = member.displayName
        )
    }

    suspend fun removeMember(family: Family, member: FamilyMember, actorName: String): Result<Unit> = runCatching {
        require(member.role != FamilyRole.OWNER.value) { "Cannot remove owner" }
        dao.deleteMember(member.id)
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.MEMBER_REMOVED,
            targetTitle = member.displayName
        )
    }

    suspend fun addExpense(
        family: Family,
        actorMemberId: String,
        actorName: String,
        title: String,
        description: String,
        amountIqd: Long,
        category: ExpenseCategory,
        paymentMethod: PaymentMethod,
        expenseDateMillis: Long
    ): Result<String> = runCatching {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty() && amountIqd > 0L)
        val id = "exp_${UUID.randomUUID().toString().take(10)}"
        val now = System.currentTimeMillis()
        dao.insertExpense(
            ExpenseEntity(
                id = id,
                familyId = family.id,
                createdByMemberId = actorMemberId,
                createdByName = actorName,
                title = cleanTitle,
                description = description.trim(),
                amountIqd = amountIqd,
                category = category.name,
                paymentMethod = paymentMethod.name,
                expenseDateMillis = expenseDateMillis,
                monthKey = Formatters.monthKeyFromMillis(expenseDateMillis),
                createdAtMillis = now
            )
        )
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.EXPENSE_ADDED,
            targetTitle = cleanTitle,
            details = "$amountIqd IQD"
        )
        id
    }

    suspend fun updateExpense(
        family: Family,
        actorName: String,
        original: Expense,
        title: String,
        description: String,
        amountIqd: Long,
        category: ExpenseCategory,
        paymentMethod: PaymentMethod,
        expenseDateMillis: Long
    ): Result<Unit> = runCatching {
        val cleanTitle = title.trim()
        require(cleanTitle.isNotEmpty() && amountIqd > 0L)
        dao.updateExpense(
            ExpenseEntity(
                id = original.id,
                familyId = original.familyId,
                createdByMemberId = original.createdByMemberId,
                createdByName = original.createdByName,
                title = cleanTitle,
                description = description.trim(),
                amountIqd = amountIqd,
                category = category.name,
                paymentMethod = paymentMethod.name,
                expenseDateMillis = expenseDateMillis,
                monthKey = Formatters.monthKeyFromMillis(expenseDateMillis),
                createdAtMillis = original.createdAtMillis
            )
        )
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.EXPENSE_UPDATED,
            targetTitle = cleanTitle,
            details = "$amountIqd IQD"
        )
    }

    suspend fun deleteExpense(family: Family, actorName: String, expense: Expense): Result<Unit> = runCatching {
        dao.deleteExpense(expense.id)
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.EXPENSE_DELETED,
            targetTitle = expense.title,
            details = "${expense.amountIqd} IQD"
        )
    }

    suspend fun saveBudget(
        family: Family,
        actorName: String,
        monthKey: String,
        totalLimitIqd: Long,
        categoryLimits: Map<String, Long>
    ): Result<Unit> = runCatching {
        require(totalLimitIqd >= 0L)
        val id = "${family.id}_$monthKey"
        val now = System.currentTimeMillis()
        dao.upsertBudget(
            BudgetEntity(
                id = id,
                familyId = family.id,
                monthKey = monthKey,
                totalLimitIqd = totalLimitIqd,
                categoryLimitsJson = encodeCategoryLimits(categoryLimits),
                updatedByName = actorName,
                updatedAtMillis = now
            )
        )
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.BUDGET_UPDATED,
            targetTitle = monthKey,
            details = "$totalLimitIqd IQD"
        )
    }

    suspend fun createShoppingList(
        family: Family,
        actorName: String,
        title: String,
        note: String
    ): Result<String> = runCatching {
        val clean = title.trim()
        require(clean.isNotEmpty())
        val id = "list_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        dao.insertShoppingList(
            ShoppingListEntity(
                id = id,
                familyId = family.id,
                title = clean,
                note = note.trim(),
                archived = false,
                createdByName = actorName,
                createdAtMillis = now
            )
        )
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.SHOPPING_LIST_CREATED,
            targetTitle = clean
        )
        id
    }

    suspend fun addShoppingItem(
        family: Family,
        actorName: String,
        listId: String,
        name: String,
        quantityText: String,
        estimatedPriceIqd: Long
    ): Result<String> = runCatching {
        val clean = name.trim()
        require(clean.isNotEmpty())
        val id = "item_${UUID.randomUUID().toString().take(10)}"
        val now = System.currentTimeMillis()
        dao.insertShoppingItem(
            ShoppingItemEntity(
                id = id,
                familyId = family.id,
                listId = listId,
                name = clean,
                quantityText = quantityText.trim(),
                estimatedPriceIqd = estimatedPriceIqd.coerceAtLeast(0L),
                purchased = false,
                addedByName = actorName,
                completedByName = "",
                completedAtMillis = 0L,
                createdAtMillis = now
            )
        )
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.SHOPPING_ITEM_ADDED,
            targetTitle = clean
        )
        id
    }

    suspend fun updateShoppingItem(
        original: ShoppingItem,
        name: String,
        quantityText: String,
        estimatedPriceIqd: Long
    ): Result<Unit> = runCatching {
        val clean = name.trim()
        require(clean.isNotEmpty())
        dao.updateShoppingItem(
            ShoppingItemEntity(
                id = original.id,
                familyId = original.familyId,
                listId = original.listId,
                name = clean,
                quantityText = quantityText.trim(),
                estimatedPriceIqd = estimatedPriceIqd.coerceAtLeast(0L),
                purchased = original.purchased,
                addedByName = original.addedByName,
                completedByName = original.completedByName,
                completedAtMillis = original.completedAtMillis,
                createdAtMillis = original.createdAtMillis
            )
        )
    }

    suspend fun toggleShoppingItemPurchased(
        family: Family,
        actorName: String,
        item: ShoppingItem
    ): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        val newPurchased = !item.purchased
        dao.updateShoppingItem(
            ShoppingItemEntity(
                id = item.id,
                familyId = item.familyId,
                listId = item.listId,
                name = item.name,
                quantityText = item.quantityText,
                estimatedPriceIqd = item.estimatedPriceIqd,
                purchased = newPurchased,
                addedByName = item.addedByName,
                completedByName = if (newPurchased) actorName else "",
                completedAtMillis = if (newPurchased) now else 0L,
                createdAtMillis = item.createdAtMillis
            )
        )
        if (newPurchased) {
            logActivity(
                familyId = family.id,
                actorName = actorName,
                action = ActivityActionType.SHOPPING_ITEM_COMPLETED,
                targetTitle = item.name,
                details = "${item.estimatedPriceIqd} IQD"
            )
        }
    }

    suspend fun deleteShoppingItem(
        family: Family,
        actorName: String,
        item: ShoppingItem
    ): Result<Unit> = runCatching {
        dao.deleteShoppingItem(item.id)
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.SHOPPING_ITEM_DELETED,
            targetTitle = item.name
        )
    }

    suspend fun addBill(
        family: Family,
        actorName: String,
        title: String,
        billType: BillType,
        amountIqd: Long,
        dueDateMillis: Long,
        recurringMonthly: Boolean,
        notes: String
    ): Result<String> = runCatching {
        val clean = title.trim()
        require(clean.isNotEmpty() && amountIqd > 0L)
        val id = "bill_${UUID.randomUUID().toString().take(10)}"
        val now = System.currentTimeMillis()
        dao.insertBill(
            BillEntity(
                id = id,
                familyId = family.id,
                title = clean,
                billType = billType.name,
                amountIqd = amountIqd,
                dueDateMillis = dueDateMillis,
                paid = false,
                paidAtMillis = 0L,
                paidByName = "",
                recurringMonthly = recurringMonthly,
                notes = notes.trim(),
                createdByName = actorName,
                createdAtMillis = now
            )
        )
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.BILL_ADDED,
            targetTitle = clean,
            details = "$amountIqd IQD"
        )
        id
    }

    suspend fun markBillPaid(
        family: Family,
        actorMemberId: String,
        actorName: String,
        bill: Bill,
        alsoRecordAsExpense: Boolean
    ): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        dao.updateBill(
            BillEntity(
                id = bill.id,
                familyId = bill.familyId,
                title = bill.title,
                billType = bill.billType,
                amountIqd = bill.amountIqd,
                dueDateMillis = bill.dueDateMillis,
                paid = true,
                paidAtMillis = now,
                paidByName = actorName,
                recurringMonthly = bill.recurringMonthly,
                notes = bill.notes,
                createdByName = bill.createdByName,
                createdAtMillis = bill.createdAtMillis
            )
        )
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.BILL_PAID,
            targetTitle = bill.title,
            details = "${bill.amountIqd} IQD"
        )
        if (alsoRecordAsExpense) {
            val mappedCategory = when (BillType.fromRaw(bill.billType)) {
                BillType.ELECTRICITY -> ExpenseCategory.ELECTRICITY
                BillType.WATER -> ExpenseCategory.WATER
                BillType.INTERNET -> ExpenseCategory.INTERNET
                BillType.RENT -> ExpenseCategory.MAINTENANCE
                BillType.SUBSCRIPTION, BillType.CUSTOM -> ExpenseCategory.OTHER
            }
            addExpense(
                family = family,
                actorMemberId = actorMemberId,
                actorName = actorName,
                title = bill.title,
                description = bill.notes,
                amountIqd = bill.amountIqd,
                category = mappedCategory,
                paymentMethod = PaymentMethod.CASH,
                expenseDateMillis = now
            )
        }
    }

    suspend fun deleteBill(family: Family, actorName: String, bill: Bill): Result<Unit> = runCatching {
        dao.deleteBill(bill.id)
        logActivity(
            familyId = family.id,
            actorName = actorName,
            action = ActivityActionType.BILL_DELETED,
            targetTitle = bill.title,
            details = "${bill.amountIqd} IQD"
        )
    }

    private suspend fun logActivity(
        familyId: String,
        actorName: String,
        action: ActivityActionType,
        targetTitle: String,
        details: String = ""
    ) {
        dao.insertActivityLog(
            ActivityLogEntity(
                id = "log_${UUID.randomUUID().toString().take(12)}",
                familyId = familyId,
                actorName = actorName,
                actionType = action.name,
                targetTitle = targetTitle,
                details = details,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    companion object {
        const val DEFAULT_FAMILY_ID = "fam_default"
        const val DEFAULT_OWNER_ID = "mem_owner"
    }
}
