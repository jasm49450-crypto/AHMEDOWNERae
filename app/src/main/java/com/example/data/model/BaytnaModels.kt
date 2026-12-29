package com.example.data.model

enum class AppLanguage(val code: String) {
    AR("ar"),
    EN("en");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: AR
    }
}

enum class ThemePreference(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(raw: String?): ThemePreference =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

enum class ExpenseCategory {
    FOOD,
    GROCERIES,
    ELECTRICITY,
    WATER,
    INTERNET,
    TRANSPORT,
    EDUCATION,
    HEALTH,
    MAINTENANCE,
    OTHER;

    companion object {
        fun fromRaw(raw: String?): ExpenseCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OTHER
    }
}

enum class PaymentMethod {
    CASH,
    CARD,
    ZAIN_CASH,
    QI_CARD,
    BANK_TRANSFER;

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CASH
    }
}

enum class BillType {
    ELECTRICITY,
    WATER,
    INTERNET,
    RENT,
    SUBSCRIPTION,
    CUSTOM;

    companion object {
        fun fromRaw(raw: String?): BillType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CUSTOM
    }
}

enum class FamilyRole(val value: String) {
    OWNER("owner"),
    MEMBER("member");

    companion object {
        fun fromRaw(raw: String?): FamilyRole =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: MEMBER
    }
}

enum class ActivityActionType {
    EXPENSE_ADDED,
    EXPENSE_UPDATED,
    EXPENSE_DELETED,
    BUDGET_UPDATED,
    SHOPPING_LIST_CREATED,
    SHOPPING_ITEM_ADDED,
    SHOPPING_ITEM_COMPLETED,
    SHOPPING_ITEM_DELETED,
    BILL_ADDED,
    BILL_PAID,
    BILL_DELETED,
    MEMBER_JOINED,
    MEMBER_UPDATED,
    MEMBER_REMOVED;

    companion object {
        fun fromRaw(raw: String?): ActivityActionType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: EXPENSE_ADDED
    }
}

data class Family(
    val id: String = "",
    val name: String = "",
    val currency: String = "IQD",
    val createdAtMillis: Long = 0L
)

data class FamilyMember(
    val id: String = "",
    val familyId: String = "",
    val displayName: String = "",
    val role: String = FamilyRole.MEMBER.value,
    val canManageExpenses: Boolean = true,
    val canManageBudgets: Boolean = false,
    val canManageShopping: Boolean = true,
    val canManageBills: Boolean = true,
    val canExportReports: Boolean = true,
    val createdAtMillis: Long = 0L
)

data class Expense(
    val id: String = "",
    val familyId: String = "",
    val createdByMemberId: String = "",
    val createdByName: String = "",
    val title: String = "",
    val description: String = "",
    val amountIqd: Long = 0L,
    val category: String = ExpenseCategory.OTHER.name,
    val paymentMethod: String = PaymentMethod.CASH.name,
    val expenseDateMillis: Long = 0L,
    val monthKey: String = "",
    val createdAtMillis: Long = 0L
)

data class Budget(
    val id: String = "",
    val familyId: String = "",
    val monthKey: String = "",
    val totalLimitIqd: Long = 0L,
    val categoryLimits: Map<String, Long> = emptyMap(),
    val updatedByName: String = "",
    val updatedAtMillis: Long = 0L
)

data class ShoppingList(
    val id: String = "",
    val familyId: String = "",
    val title: String = "",
    val note: String = "",
    val archived: Boolean = false,
    val createdByName: String = "",
    val createdAtMillis: Long = 0L
)

data class ShoppingItem(
    val id: String = "",
    val familyId: String = "",
    val listId: String = "",
    val name: String = "",
    val quantityText: String = "",
    val estimatedPriceIqd: Long = 0L,
    val purchased: Boolean = false,
    val addedByName: String = "",
    val completedByName: String = "",
    val completedAtMillis: Long = 0L,
    val createdAtMillis: Long = 0L
)

data class Bill(
    val id: String = "",
    val familyId: String = "",
    val title: String = "",
    val billType: String = BillType.CUSTOM.name,
    val amountIqd: Long = 0L,
    val dueDateMillis: Long = 0L,
    val paid: Boolean = false,
    val paidAtMillis: Long = 0L,
    val paidByName: String = "",
    val recurringMonthly: Boolean = true,
    val notes: String = "",
    val createdByName: String = "",
    val createdAtMillis: Long = 0L
)

data class ActivityLog(
    val id: String = "",
    val familyId: String = "",
    val actorName: String = "",
    val actionType: String = "",
    val targetTitle: String = "",
    val details: String = "",
    val createdAtMillis: Long = 0L
)
