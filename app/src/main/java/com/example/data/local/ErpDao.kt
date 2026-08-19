package com.example.data.local

import androidx.room.*
import com.example.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ErpDao {

    // Users
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = 'Manager'")
    fun getAllManagers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET password_hash = :newHash, updated_at = :now WHERE user_id = :userId")
    suspend fun updatePassword(userId: String, newHash: String, now: String)

    @Query("UPDATE users SET is_active = :active, updated_at = :now WHERE user_id = :userId")
    suspend fun toggleUser(userId: String, active: Boolean, now: String)

    // Products
    @Query("SELECT * FROM products WHERE is_active = 1 ORDER BY name ASC")
    fun getAllActiveProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE product_id = :id LIMIT 1")
    suspend fun getProductById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("UPDATE products SET stock_quantity = :stock, updated_at = :now WHERE product_id = :productId")
    suspend fun updateProductStock(productId: String, stock: Int, now: String)

    // Customers
    @Query("SELECT * FROM customers WHERE is_active = 1 ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE customer_id = :id LIMIT 1")
    suspend fun getCustomerById(id: String): CustomerEntity?

    @Query("SELECT * FROM customers WHERE phone = :phone LIMIT 1")
    suspend fun getCustomerByPhone(phone: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity)

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    // Sales
    @Query("SELECT * FROM sales ORDER BY created_at DESC")
    fun getAllSales(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE branch_id = :branchId ORDER BY created_at DESC")
    fun getSalesByBranch(branchId: String): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE sale_id = :saleId LIMIT 1")
    suspend fun getSaleById(saleId: String): SaleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: SaleEntity)

    @Update
    suspend fun updateSale(sale: SaleEntity)

    // Sale Items
    @Query("SELECT * FROM sale_items WHERE sale_id = :saleId")
    suspend fun getSaleItemsBySaleId(saleId: String): List<SaleItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItems(items: List<SaleItemEntity>)

    // Collections
    @Query("SELECT * FROM collections ORDER BY created_at DESC")
    fun getAllCollections(): Flow<List<CollectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: CollectionEntity)

    // Expenses
    @Query("SELECT * FROM expenses ORDER BY created_at DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE branch_id = :branchId ORDER BY created_at DESC")
    fun getExpensesByBranch(branchId: String): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    // Branches
    @Query("SELECT * FROM branches ORDER BY branch_code ASC")
    fun getAllBranches(): Flow<List<BranchEntity>>

    @Query("SELECT * FROM branches WHERE branch_id = :branchId LIMIT 1")
    suspend fun getBranchById(branchId: String): BranchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranches(branches: List<BranchEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranch(branch: BranchEntity)

    @Update
    suspend fun updateBranch(branch: BranchEntity)

    // Branch Assignments
    @Query("SELECT * FROM branch_product_assignments WHERE branch_id = :branchId AND is_active = 1")
    fun getActiveAssignmentsForBranch(branchId: String): Flow<List<BranchAssignmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: BranchAssignmentEntity)

    // Stock Change Requests
    @Query("SELECT * FROM stock_change_requests ORDER BY created_at DESC")
    fun getAllStockRequests(): Flow<List<StockChangeRequestEntity>>

    @Query("SELECT * FROM stock_change_requests WHERE manager_user_id = :managerId ORDER BY created_at DESC")
    fun getStockRequestsByManager(managerId: String): Flow<List<StockChangeRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockRequest(request: StockChangeRequestEntity)

    @Update
    suspend fun updateStockRequest(request: StockChangeRequestEntity)

    // Cashbook Entries
    @Query("SELECT * FROM cashbook_entries ORDER BY created_at DESC")
    fun getAllCashbookEntries(): Flow<List<CashbookEntryEntity>>

    @Query("SELECT * FROM cashbook_entries WHERE branch_id = :branchId ORDER BY created_at DESC")
    fun getCashbookEntriesByBranch(branchId: String): Flow<List<CashbookEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashbookEntry(entry: CashbookEntryEntity)

    // Cashbook Deposits
    @Query("SELECT * FROM cashbook_deposits ORDER BY submitted_at DESC")
    fun getAllCashbookDeposits(): Flow<List<CashbookDepositEntity>>

    @Query("SELECT * FROM cashbook_deposits WHERE branch_id = :branchId ORDER BY submitted_at DESC")
    fun getCashbookDepositsByBranch(branchId: String): Flow<List<CashbookDepositEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashbookDeposit(deposit: CashbookDepositEntity)

    @Update
    suspend fun updateCashbookDeposit(deposit: CashbookDepositEntity)

    // Stock Transfers
    @Query("SELECT * FROM stock_transfers ORDER BY created_at DESC")
    fun getAllStockTransfers(): Flow<List<StockTransferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockTransfer(transfer: StockTransferEntity)

    // Catalogs
    @Query("SELECT * FROM brands WHERE is_active = 1")
    fun getAllBrands(): Flow<List<BrandEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrands(brands: List<BrandEntity>)

    @Query("SELECT * FROM product_categories WHERE is_active = 1")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Query("SELECT * FROM units WHERE is_active = 1")
    fun getAllUnits(): Flow<List<UnitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnits(units: List<UnitEntity>)
}
