package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FamilyEntity::class,
        FamilyMemberEntity::class,
        ExpenseEntity::class,
        BudgetEntity::class,
        ShoppingListEntity::class,
        ShoppingItemEntity::class,
        BillEntity::class,
        ActivityLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BaytnaDatabase : RoomDatabase() {
    abstract fun baytnaDao(): BaytnaDao

    companion object {
        @Volatile
        private var INSTANCE: BaytnaDatabase? = null

        fun getInstance(context: Context): BaytnaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BaytnaDatabase::class.java,
                    "baytna_household.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
