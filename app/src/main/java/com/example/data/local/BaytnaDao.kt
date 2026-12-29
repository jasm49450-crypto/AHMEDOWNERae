package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BaytnaDao {
    // Families
    @Query("SELECT * FROM families ORDER BY createdAtMillis ASC")
    fun observeFamilies(): Flow<List<FamilyEntity>>

    @Query("SELECT COUNT(*) FROM families")
    suspend fun countFamilies(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamily(family: FamilyEntity)

    @Update
    suspend fun updateFamily(family: FamilyEntity)

    // Members
    @Query("SELECT * FROM family_members WHERE familyId = :familyId ORDER BY CASE WHEN role = 'owner' THEN 0 ELSE 1 END, createdAtMillis ASC")
    fun observeMembers(familyId: String): Flow<List<FamilyMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMemberEntity)

    @Update
    suspend fun updateMember(member: FamilyMemberEntity)

    @Query("DELETE FROM family_members WHERE id = :memberId")
    suspend fun deleteMember(memberId: String)

    // Expenses
    @Query("SELECT * FROM expenses WHERE familyId = :familyId ORDER BY expenseDateMillis DESC")
    fun observeExpenses(familyId: String): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :expenseId")
    suspend fun deleteExpense(expenseId: String)

    // Budgets
    @Query("SELECT * FROM budgets WHERE familyId = :familyId ORDER BY monthKey DESC")
    fun observeBudgets(familyId: String): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity)

    // Shopping Lists & Items
    @Query("SELECT * FROM shopping_lists WHERE familyId = :familyId ORDER BY createdAtMillis DESC")
    fun observeShoppingLists(familyId: String): Flow<List<ShoppingListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingList(list: ShoppingListEntity)

    @Query("SELECT * FROM shopping_items WHERE familyId = :familyId ORDER BY purchased ASC, createdAtMillis DESC")
    fun observeShoppingItems(familyId: String): Flow<List<ShoppingItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItem(item: ShoppingItemEntity)

    @Update
    suspend fun updateShoppingItem(item: ShoppingItemEntity)

    @Query("DELETE FROM shopping_items WHERE id = :itemId")
    suspend fun deleteShoppingItem(itemId: String)

    // Bills
    @Query("SELECT * FROM bills WHERE familyId = :familyId ORDER BY paid ASC, dueDateMillis ASC")
    fun observeBills(familyId: String): Flow<List<BillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: BillEntity)

    @Update
    suspend fun updateBill(bill: BillEntity)

    @Query("DELETE FROM bills WHERE id = :billId")
    suspend fun deleteBill(billId: String)

    // Immutable Activity Logs
    @Query("SELECT * FROM activity_logs WHERE familyId = :familyId ORDER BY createdAtMillis DESC")
    fun observeActivityLogs(familyId: String): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity)
}
