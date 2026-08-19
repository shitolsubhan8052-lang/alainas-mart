package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val user_id: String,
    val username: String,
    val password_hash: String,
    val full_name: String,
    val role: String, // "Super Admin" or "Manager"
    val branch_id: String,
    val is_active: Boolean = true,
    val created_at: String = "",
    val updated_at: String = ""
)

data class ManagerPermissions(
    val sales: Boolean = true,
    val collections: Boolean = true,
    val expenses: Boolean = true,
    val products: Boolean = true,
    val customers: Boolean = true,
    val reports: Boolean = true,
    val change_password: Boolean = false
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val product_id: String,
    val product_code: String,
    val barcode: String = "",
    val sku: String = "",
    val name: String,
    val brand: String = "",
    val category: String = "",
    val model: String = "",
    val unit: String = "pcs",
    val cost_price: Double = 0.0,
    val selling_price: Double = 0.0,
    val stock_quantity: Int = 0,
    val min_stock: Int = 1,
    val warranty: String = "",
    val supplier: String = "",
    val description: String = "",
    val image_url: String = "",
    val is_active: Boolean = true,
    val created_at: String = "",
    val updated_at: String = ""
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val customer_id: String,
    val customer_code: String,
    val account_no: String = "",
    val name: String,
    val phone: String,
    val email: String = "",
    val address: String = "",
    val total_sales: Double = 0.0,
    val total_paid: Double = 0.0,
    val due_balance: Double = 0.0,
    val is_active: Boolean = true,
    val created_at: String = "",
    val updated_at: String = ""
)

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey val sale_id: String,
    val invoice_no: String,
    val account_no: String = "",
    val sale_type: String, // "CASH" or "INSTALLMENT"
    val customer_id: String,
    val customer_name: String,
    val customer_phone: String,
    val branch_id: String,
    val subtotal: Double,
    val discount: Double,
    val grand_total: Double,
    val paid_amount: Double,
    val due_amount: Double,
    val installment_plan: String = "",
    val status: String = "PAID", // "PAID" or "DUE"
    val created_at: String,
    val created_by: String
)

@Entity(tableName = "sale_items")
data class SaleItemEntity(
    @PrimaryKey val sale_item_id: String,
    val sale_id: String,
    val product_id: String,
    val product_code: String,
    val product_name: String,
    val quantity: Int,
    val unit_price: Double,
    val discount: Double = 0.0,
    val line_total: Double,
    val created_at: String
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey val collection_id: String,
    val receipt_no: String,
    val sale_id: String,
    val customer_id: String,
    val customer_name: String,
    val phone: String,
    val amount: Double,
    val payment_method: String = "Cash",
    val note: String = "",
    val collected_by: String,
    val created_at: String
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val expense_id: String,
    val expense_no: String,
    val branch_id: String,
    val category: String = "General",
    val amount: Double,
    val note: String = "",
    val created_by: String,
    val created_at: String
)

@Entity(tableName = "branches")
data class BranchEntity(
    @PrimaryKey val branch_id: String,
    val branch_code: String,
    val branch_name: String,
    val address: String = "",
    val phone: String = "",
    val manager_name: String = "",
    val is_active: Boolean = true,
    val created_at: String = "",
    val updated_at: String = ""
)

@Entity(tableName = "branch_product_assignments")
data class BranchAssignmentEntity(
    @PrimaryKey val assignment_id: String,
    val branch_id: String,
    val product_id: String,
    val is_active: Boolean = true,
    val assigned_at: String = "",
    val assigned_by: String = ""
)

@Entity(tableName = "stock_change_requests")
data class StockChangeRequestEntity(
    @PrimaryKey val request_id: String,
    val branch_id: String,
    val manager_user_id: String,
    val manager_name: String,
    val product_id: String,
    val request_type: String, // "ADD_STOCK", "REMOVE_STOCK", "ADD_PRODUCT", "REMOVE_PRODUCT"
    val quantity: Int,
    val reason: String,
    val status: String = "PENDING", // "PENDING", "APPROVED", "REJECTED"
    val created_at: String,
    val decided_at: String = "",
    val decided_by: String = "",
    val decision_note: String = ""
)

@Entity(tableName = "cashbook_entries")
data class CashbookEntryEntity(
    @PrimaryKey val cashbook_id: String,
    val branch_id: String,
    val source_type: String, // "SALE PAYMENT", "COLLECTION"
    val source_id: String,
    val source_ref: String,
    val sale_id: String = "",
    val collection_id: String = "",
    val amount: Double,
    val payment_method: String = "Cash",
    val created_by: String,
    val created_at: String
)

@Entity(tableName = "cashbook_deposits")
data class CashbookDepositEntity(
    @PrimaryKey val deposit_id: String,
    val branch_id: String,
    val manager_user_id: String,
    val manager_name: String,
    val amount: Double,
    val payment_method: String = "Cash",
    val transaction_ref: String = "",
    val deposit_date: String,
    val note: String = "",
    val status: String = "AWAITING_APPROVAL", // "AWAITING_APPROVAL", "APPROVED", "REJECTED"
    val submitted_at: String,
    val approved_by: String = "",
    val approved_at: String = "",
    val rejection_reason: String = ""
)

@Entity(tableName = "stock_transfers")
data class StockTransferEntity(
    @PrimaryKey val reference: String,
    val product_id: String,
    val product_name: String,
    val quantity: Int,
    val from_branch_id: String,
    val to_branch_id: String,
    val from_branch_name: String = "",
    val to_branch_name: String = "",
    val created_at: String,
    val created_by: String
)

@Entity(tableName = "brands")
data class BrandEntity(
    @PrimaryKey val brand_id: String,
    val brand_name: String,
    val description: String = "",
    val is_active: Boolean = true
)

@Entity(tableName = "product_categories")
data class CategoryEntity(
    @PrimaryKey val category_id: String,
    val category_name: String,
    val description: String = "",
    val is_active: Boolean = true
)

@Entity(tableName = "units")
data class UnitEntity(
    @PrimaryKey val unit_id: String,
    val unit_name: String,
    val abbreviation: String = "",
    val is_active: Boolean = true
)

// UI Data Transfer Objects
data class CartItem(
    val product: ProductEntity,
    var quantity: Int = 1,
    var unitPrice: Double = product.selling_price,
    var discount: Double = 0.0
) {
    val lineTotal: Double
        get() = (quantity * unitPrice - discount).coerceAtLeast(0.0)
}

data class OwnerSummary(
    val activeBranches: Int = 0,
    val activeManagers: Int = 0,
    val totalManagers: Int = 0,
    val stockCostValue: Double = 0.0,
    val stockSellValue: Double = 0.0,
    val estimatedStockMargin: Double = 0.0,
    val cashbookPending: Double = 0.0,
    val cashbookAwaiting: Double = 0.0,
    val cashbookApproved: Double = 0.0
)

data class BranchPositionRow(
    val branch_id: String,
    val branch_code: String,
    val branch_name: String,
    val manager_name: String,
    val manager_username: String,
    val is_active: Boolean,
    val sales: Double,
    val collection: Double,
    val expenses: Double,
    val due: Double,
    val received: Double,
    val pending: Double,
    val awaiting: Double,
    val approved: Double,
    val stockCost: Double,
    val stockSell: Double
)

data class DaySummary(
    val date: String,
    val sales: Double,
    val collections: Double,
    val expenses: Double,
    val net: Double
)

data class TopProductRow(
    val name: String,
    val category: String,
    val qty: Int,
    val revenue: Double,
    val discount: Double
)

data class DueCustomerRow(
    val customer_id: String,
    val name: String,
    val phone: String,
    val sales: Double,
    val paid: Double,
    val due: Double
)
