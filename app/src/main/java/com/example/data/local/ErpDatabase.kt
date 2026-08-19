package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        ProductEntity::class,
        CustomerEntity::class,
        SaleEntity::class,
        SaleItemEntity::class,
        CollectionEntity::class,
        ExpenseEntity::class,
        BranchEntity::class,
        BranchAssignmentEntity::class,
        StockChangeRequestEntity::class,
        CashbookEntryEntity::class,
        CashbookDepositEntity::class,
        StockTransferEntity::class,
        BrandEntity::class,
        CategoryEntity::class,
        UnitEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ErpDatabase : RoomDatabase() {

    abstract fun erpDao(): ErpDao

    companion object {
        @Volatile
        private var INSTANCE: ErpDatabase? = null

        fun getInstance(context: Context): ErpDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ErpDatabase::class.java,
                    "alainas_mart_erp.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = getInstance(context).erpDao()
                                dao.insertBranches(InitialData.defaultBranches)
                                InitialData.defaultUsers.forEach { dao.insertUser(it) }
                                dao.insertBrands(InitialData.defaultBrands)
                                dao.insertCategories(InitialData.defaultCategories)
                                dao.insertUnits(InitialData.defaultUnits)
                                dao.insertProducts(InitialData.defaultProducts)
                                InitialData.defaultCustomers.forEach { dao.insertCustomer(it) }
                                // Assign default products to Branch 1 & 2
                                InitialData.defaultProducts.forEach { p ->
                                    dao.insertAssignment(
                                        BranchAssignmentEntity(
                                            assignment_id = "BPA_B001_${p.product_id}",
                                            branch_id = "B001",
                                            product_id = p.product_id,
                                            is_active = true,
                                            assigned_at = "2026-01-01T00:00:00.000Z",
                                            assigned_by = "SYSTEM"
                                        )
                                    )
                                    dao.insertAssignment(
                                        BranchAssignmentEntity(
                                            assignment_id = "BPA_B002_${p.product_id}",
                                            branch_id = "B002",
                                            product_id = p.product_id,
                                            is_active = true,
                                            assigned_at = "2026-01-01T00:00:00.000Z",
                                            assigned_by = "SYSTEM"
                                        )
                                    )
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
