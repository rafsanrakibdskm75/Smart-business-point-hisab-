package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [CategoryEntity::class, TransactionEntity::class],
    version = 4,
    exportSchema = false
)
abstract class HisabDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN tags TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN partyName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE transactions ADD COLUMN paymentMethod TEXT NOT NULL DEFAULT 'CASH'")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN businessSource TEXT NOT NULL DEFAULT 'GENERAL'")
            }
        }

        @Volatile
        private var INSTANCE: HisabDatabase? = null

        fun getInstance(context: Context): HisabDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HisabDatabase::class.java,
                    "hisab_ledger.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { database ->
                                    if (database.categoryDao().count() == 0) {
                                        database.categoryDao().insertAll(defaultCategories())
                                    }
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun defaultCategories(): List<CategoryEntity> = listOf(
            // Income / Profit categories
            CategoryEntity(nameEn = "Recharge Commission", nameBn = "রিচার্জ কমিশন", type = "INCOME", iconKey = "trending_up", colorHex = 0xFF059669L, isCustom = false),
            CategoryEntity(nameEn = "MFS Cash-In/Out Profit", nameBn = "বিকাশ/নগদ লাভ", type = "INCOME", iconKey = "payments", colorHex = 0xFFE2136EL, isCustom = false),
            CategoryEntity(nameEn = "SIM & Bill Pay", nameBn = "সিম ও বিল পে", type = "INCOME", iconKey = "receipt_long", colorHex = 0xFF0284C7L, isCustom = false),
            CategoryEntity(nameEn = "Shop Sales", nameBn = "দোকান বিক্রি", type = "INCOME", iconKey = "storefront", colorHex = 0xFF0D9488L, isCustom = false),
            CategoryEntity(nameEn = "Service & Commission", nameBn = "সার্ভিস ও কমিশন", type = "INCOME", iconKey = "work", colorHex = 0xFF16A34AL, isCustom = false),
            CategoryEntity(nameEn = "Other Earnings", nameBn = "অন্যান্য আয়", type = "INCOME", iconKey = "wallet", colorHex = 0xFF475569L, isCustom = false),
            // Expense / Cost / Loss categories
            CategoryEntity(nameEn = "Load / Stock Purchase", nameBn = "লোড / মাল ক্রয়", type = "EXPENSE", iconKey = "shopping_bag", colorHex = 0xFFEA580CL, isCustom = false),
            CategoryEntity(nameEn = "Loss / Shortage", nameBn = "লস / ঘাটতি", type = "EXPENSE", iconKey = "category", colorHex = 0xFFDC2626L, isCustom = false),
            CategoryEntity(nameEn = "Shop Rent & Bills", nameBn = "দোকান ভাড়া ও বিল", type = "EXPENSE", iconKey = "home", colorHex = 0xFFD97706L, isCustom = false),
            CategoryEntity(nameEn = "Staff & Salary", nameBn = "স্টাফ বেতন", type = "EXPENSE", iconKey = "family_restroom", colorHex = 0xFF4F46E5L, isCustom = false),
            CategoryEntity(nameEn = "Transport & Delivery", nameBn = "যাতায়াত ও ডেলিভারি", type = "EXPENSE", iconKey = "directions_bus", colorHex = 0xFF2563EBL, isCustom = false),
            CategoryEntity(nameEn = "Other Expense", nameBn = "অন্যান্য ব্যয়", type = "EXPENSE", iconKey = "receipt_long", colorHex = 0xFF64748BL, isCustom = false)
        )
    }
}
