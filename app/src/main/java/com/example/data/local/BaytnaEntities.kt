package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ActivityLog
import com.example.data.model.Bill
import com.example.data.model.Budget
import com.example.data.model.Expense
import com.example.data.model.Family
import com.example.data.model.FamilyMember
import com.example.data.model.ShoppingItem
import com.example.data.model.ShoppingList
import org.json.JSONObject

@Entity(tableName = "families")
data class FamilyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val currency: String,
    val createdAtMillis: Long
)

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey val id: String,
    val familyId: String,
    val displayName: String,
    val role: String,
    val canManageExpenses: Boolean,
    val canManageBudgets: Boolean,
    val canManageShopping: Boolean,
    val canManageBills: Boolean,
    val canExportReports: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val familyId: String,
    val createdByMemberId: String,
    val createdByName: String,
    val title: String,
    val description: String,
    val amountIqd: Long,
    val category: String,
    val paymentMethod: String,
    val expenseDateMillis: Long,
    val monthKey: String,
    val createdAtMillis: Long
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val id: String,
    val familyId: String,
    val monthKey: String,
    val totalLimitIqd: Long,
    val categoryLimitsJson: String,
    val updatedByName: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "shopping_lists")
data class ShoppingListEntity(
    @PrimaryKey val id: String,
    val familyId: String,
    val title: String,
    val note: String,
    val archived: Boolean,
    val createdByName: String,
    val createdAtMillis: Long
)

@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey val id: String,
    val familyId: String,
    val listId: String,
    val name: String,
    val quantityText: String,
    val estimatedPriceIqd: Long,
    val purchased: Boolean,
    val addedByName: String,
    val completedByName: String,
    val completedAtMillis: Long,
    val createdAtMillis: Long
)

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey val id: String,
    val familyId: String,
    val title: String,
    val billType: String,
    val amountIqd: Long,
    val dueDateMillis: Long,
    val paid: Boolean,
    val paidAtMillis: Long,
    val paidByName: String,
    val recurringMonthly: Boolean,
    val notes: String,
    val createdByName: String,
    val createdAtMillis: Long
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey val id: String,
    val familyId: String,
    val actorName: String,
    val actionType: String,
    val targetTitle: String,
    val details: String,
    val createdAtMillis: Long
)

fun FamilyEntity.toDomain() = Family(id, name, currency, createdAtMillis)

fun FamilyMemberEntity.toDomain() = FamilyMember(
    id, familyId, displayName, role,
    canManageExpenses, canManageBudgets, canManageShopping, canManageBills, canExportReports,
    createdAtMillis
)

fun ExpenseEntity.toDomain() = Expense(
    id, familyId, createdByMemberId, createdByName, title, description,
    amountIqd, category, paymentMethod, expenseDateMillis, monthKey, createdAtMillis
)

fun BudgetEntity.toDomain(): Budget {
    val map = mutableMapOf<String, Long>()
    try {
        val json = JSONObject(categoryLimitsJson)
        val keys = json.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = json.optLong(k, 0L)
            if (v > 0L) map[k] = v
        }
    } catch (_: Exception) {
    }
    return Budget(id, familyId, monthKey, totalLimitIqd, map, updatedByName, updatedAtMillis)
}

fun encodeCategoryLimits(limits: Map<String, Long>): String {
    val json = JSONObject()
    limits.forEach { (k, v) -> if (v > 0L) json.put(k, v) }
    return json.toString()
}

fun ShoppingListEntity.toDomain() = ShoppingList(id, familyId, title, note, archived, createdByName, createdAtMillis)

fun ShoppingItemEntity.toDomain() = ShoppingItem(
    id, familyId, listId, name, quantityText, estimatedPriceIqd,
    purchased, addedByName, completedByName, completedAtMillis, createdAtMillis
)

fun BillEntity.toDomain() = Bill(
    id, familyId, title, billType, amountIqd, dueDateMillis,
    paid, paidAtMillis, paidByName, recurringMonthly, notes, createdByName, createdAtMillis
)

fun ActivityLogEntity.toDomain() = ActivityLog(id, familyId, actorName, actionType, targetTitle, details, createdAtMillis)
