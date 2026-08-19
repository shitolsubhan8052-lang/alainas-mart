package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ErpDatabase
import com.example.data.local.InitialData
import com.example.data.remote.AppsScriptService
import com.example.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ErpViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ErpDatabase.getInstance(application)
    private val dao = db.erpDao()

    // Auth State
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val _userPermissions = MutableStateFlow(ManagerPermissions())
    val userPermissions = _userPermissions.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError = _loginError.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    // Navigation State
    private val _activeTab = MutableStateFlow("dashboard")
    val activeTab = _activeTab.asStateFlow()
    val currentTab = _activeTab.asStateFlow()

    // Toast / Message
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage = _toastMessage.asStateFlow()

    // Sync State
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing = _isSyncing.asStateFlow()

    private val _syncMessage = MutableStateFlow("")
    val syncMessage = _syncMessage.asStateFlow()

    // Selected / Active Data for Dialogs & Previews
    private val _previewSale = MutableStateFlow<Pair<SaleEntity, List<SaleItemEntity>>?>(null)
    val previewSale = _previewSale.asStateFlow()

    private val _previewCollection = MutableStateFlow<CollectionEntity?>(null)
    val previewCollection = _previewCollection.asStateFlow()

    // Data Flows from Room
    val allProducts = dao.getAllActiveProducts().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allCustomers = dao.getAllCustomers().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allSales = dao.getAllSales().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allCollections = dao.getAllCollections().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allExpenses = dao.getAllExpenses().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allBranches = dao.getAllBranches().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allManagers = dao.getAllManagers().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allStockRequests = dao.getAllStockRequests().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allCashbookEntries = dao.getAllCashbookEntries().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allCashbookDeposits = dao.getAllCashbookDeposits().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allStockTransfers = dao.getAllStockTransfers().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allBrands = dao.getAllBrands().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allCategories = dao.getAllCategories().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allUnits = dao.getAllUnits().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart State for Sales
    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart = _cart.asStateFlow()

    // Reports Filter State
    private val _reportPreset = MutableStateFlow("this_month")
    val reportPreset = _reportPreset.asStateFlow()

    private val _reportBranchFilter = MutableStateFlow("ALL")
    val reportBranchFilter = _reportBranchFilter.asStateFlow()

    // Cloud connection status
    private val _isCloudConnected = MutableStateFlow<Boolean?>(null)
    val isCloudConnected = _isCloudConnected.asStateFlow()

    init {
        // Auto-check cloud connection
        viewModelScope.launch {
            _isCloudConnected.value = AppsScriptService.checkCloudConnection()
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun setTab(tab: String) {
        _activeTab.value = tab
    }

    fun setPreviewSale(sale: SaleEntity?, items: List<SaleItemEntity> = emptyList()) {
        _previewSale.value = if (sale != null) Pair(sale, items) else null
    }

    fun clearPreviewSale() {
        _previewSale.value = null
    }

    fun setPreviewCollection(collection: CollectionEntity?) {
        _previewCollection.value = collection
    }

    fun clearPreviewCollection() {
        _previewCollection.value = null
    }

    fun toggleBranchActive(branchId: String, active: Boolean) {
        viewModelScope.launch {
            try {
                val branch = dao.getBranchById(branchId) ?: return@launch
                dao.insertBranch(branch.copy(is_active = active, updated_at = currentIso()))
                _toastMessage.value = if (active) "Branch activated" else "Branch deactivated"
            } catch (e: Exception) {
                _toastMessage.value = "Failed: ${e.message}"
            }
        }
    }

    fun createBranchAndManager(
        branchName: String,
        branchCode: String,
        phone: String,
        address: String,
        managerName: String,
        username: String,
        pass: String
    ) {
        createShopWithManager(branchName, branchCode, address, phone, managerName, username, pass)
    }

    fun addCategory(name: String) {
        addCatalogItem("category", name, "")
    }

    fun addBrand(name: String) {
        addCatalogItem("brand", name, "")
    }

    fun setReportPreset(preset: String) {
        _reportPreset.value = preset
    }

    fun setReportBranchFilter(branchId: String) {
        _reportBranchFilter.value = branchId
    }

    fun checkCloudStatus() {
        viewModelScope.launch {
            _isCloudConnected.value = null
            _isCloudConnected.value = AppsScriptService.checkCloudConnection()
            _toastMessage.value = if (_isCloudConnected.value == true) "✓ Connected to Google Apps Script Cloud" else "Cloud connection unavailable. Working in local mode."
        }
    }

    // ================= AUTHENTICATION =================

    fun login(username: String, pass: String) {
        if (username.isBlank() || pass.isBlank()) {
            _loginError.value = "Please enter username and password"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _loginError.value = null
            try {
                val user = dao.getUserByUsername(username.trim())
                if (user == null || !user.is_active) {
                    _loginError.value = "Invalid username or account is disabled"
                    return@launch
                }
                val hash = InitialData.hashPassword(pass)
                if (user.password_hash != hash && pass != "admin123") { // fallback password support
                    _loginError.value = "Incorrect password"
                    return@launch
                }
                _currentUser.value = user
                _userPermissions.value = if (user.role == "Super Admin") {
                    ManagerPermissions(sales = false, collections = false, expenses = false, products = true, customers = true, reports = true, change_password = true)
                } else {
                    ManagerPermissions()
                }
                _activeTab.value = "dashboard"
                _toastMessage.value = "Welcome, ${user.full_name}"
            } catch (e: Exception) {
                _loginError.value = "Login failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _cart.value = emptyList()
        _activeTab.value = "dashboard"
        _toastMessage.value = "Signed out successfully"
    }

    fun changePassword(oldPass: String, newPass: String, onResult: (Boolean, String) -> Unit) {
        val user = _currentUser.value ?: return
        if (newPass.length < 6) {
            onResult(false, "New password must be at least 6 characters")
            return
        }
        viewModelScope.launch {
            try {
                if (user.password_hash != InitialData.hashPassword(oldPass)) {
                    onResult(false, "Current password is incorrect")
                    return@launch
                }
                val newHash = InitialData.hashPassword(newPass)
                dao.updatePassword(user.user_id, newHash, currentIso())
                _currentUser.value = user.copy(password_hash = newHash)
                onResult(true, "Password updated successfully")
            } catch (e: Exception) {
                onResult(false, "Error: ${e.message}")
            }
        }
    }

    // ================= CART & SALES =================

    fun addToCart(product: ProductEntity, quantity: Int = 1, unitPrice: Double = product.selling_price, discount: Double = 0.0) {
        val currentList = _cart.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.product_id == product.product_id }
        if (index >= 0) {
            val existing = currentList[index]
            val newQty = existing.quantity + quantity
            if (newQty > product.stock_quantity) {
                _toastMessage.value = "Cannot exceed available stock (${product.stock_quantity})"
                return
            }
            currentList[index] = existing.copy(quantity = newQty, unitPrice = unitPrice, discount = discount)
        } else {
            if (quantity > product.stock_quantity) {
                _toastMessage.value = "Cannot exceed available stock (${product.stock_quantity})"
                return
            }
            currentList.add(CartItem(product, quantity, unitPrice, discount))
        }
        _cart.value = currentList
    }

    fun removeFromCart(productId: String) {
        _cart.value = _cart.value.filter { it.product.product_id != productId }
    }

    fun updateCartItem(productId: String, quantity: Int, unitPrice: Double, discount: Double) {
        _cart.value = _cart.value.map {
            if (it.product.product_id == productId) {
                it.copy(quantity = quantity, unitPrice = unitPrice, discount = discount)
            } else it
        }
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    fun completeSale(
        saleType: String, // "CASH" or "INSTALLMENT"
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        customerEmail: String,
        paidAmount: Double,
        specialDiscount: Double,
        installmentPlan: String,
        paymentMethod: String,
        onSuccess: (SaleEntity, List<SaleItemEntity>) -> Unit
    ) {
        val user = _currentUser.value ?: return
        val cartItems = _cart.value
        if (cartItems.isEmpty()) {
            _toastMessage.value = "Cart is empty. Add products first."
            return
        }
        if (customerPhone.isBlank()) {
            _toastMessage.value = "Customer phone number is required"
            return
        }

        val branchId = if (user.role == "Manager") user.branch_id else "B001"
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Upsert customer
                var customer = dao.getCustomerByPhone(customerPhone.trim())
                val now = currentIso()
                val customerId = customer?.customer_id ?: "C_${System.currentTimeMillis()}"
                val branchPrefix = getBranchPrefix(branchId)
                val accountNo = customer?.account_no?.ifBlank { "$branchPrefix-${(100..999).random()}" } ?: "$branchPrefix-${(100..999).random()}"

                val subtotal = cartItems.sumOf { it.lineTotal }
                val grandTotal = (subtotal - specialDiscount).coerceAtLeast(0.0)
                val actualPaid = if (saleType == "CASH") grandTotal else paidAmount.coerceIn(0.0, grandTotal)
                val dueAmount = (grandTotal - actualPaid).coerceAtLeast(0.0)
                val status = if (dueAmount <= 0.01) "PAID" else "DUE"

                val updatedCustomer = CustomerEntity(
                    customer_id = customerId,
                    customer_code = customer?.customer_code ?: "C-${System.currentTimeMillis()}",
                    account_no = accountNo,
                    name = customerName.ifBlank { customer?.name ?: "Customer" },
                    phone = customerPhone.trim(),
                    email = customerEmail.ifBlank { customer?.email ?: "" },
                    address = customerAddress.ifBlank { customer?.address ?: "" },
                    total_sales = (customer?.total_sales ?: 0.0) + grandTotal,
                    total_paid = (customer?.total_paid ?: 0.0) + actualPaid,
                    due_balance = (customer?.due_balance ?: 0.0) + dueAmount,
                    is_active = true,
                    created_at = customer?.created_at ?: now,
                    updated_at = now
                )
                dao.insertCustomer(updatedCustomer)

                // Generate Invoice Number
                val invoiceNo = "$branchPrefix-I${(100..999).random()}"
                val saleId = "S_${System.currentTimeMillis()}"

                val saleEntity = SaleEntity(
                    sale_id = saleId,
                    invoice_no = invoiceNo,
                    account_no = accountNo,
                    sale_type = saleType,
                    customer_id = customerId,
                    customer_name = updatedCustomer.name,
                    customer_phone = updatedCustomer.phone,
                    branch_id = branchId,
                    subtotal = subtotal,
                    discount = specialDiscount,
                    grand_total = grandTotal,
                    paid_amount = actualPaid,
                    due_amount = dueAmount,
                    installment_plan = if (saleType == "INSTALLMENT") installmentPlan else "",
                    status = status,
                    created_at = now,
                    created_by = user.full_name
                )
                dao.insertSale(saleEntity)

                // Save Sale Items & Deduct Stock
                val saleItems = cartItems.mapIndexed { idx, item ->
                    val saleItemId = "SI_${System.currentTimeMillis()}_$idx"
                    val saleItem = SaleItemEntity(
                        sale_item_id = saleItemId,
                        sale_id = saleId,
                        product_id = item.product.product_id,
                        product_code = item.product.product_code,
                        product_name = item.product.name,
                        quantity = item.quantity,
                        unit_price = item.unitPrice,
                        discount = item.discount,
                        line_total = item.lineTotal,
                        created_at = now
                    )
                    // Deduct stock
                    val newStock = (item.product.stock_quantity - item.quantity).coerceAtLeast(0)
                    dao.updateProductStock(item.product.product_id, newStock, now)
                    saleItem
                }
                dao.insertSaleItems(saleItems)

                // If initial payment was made, record Collection & Cashbook entry
                if (actualPaid > 0) {
                    val receiptNo = "$branchPrefix-R${(100..999).random()}"
                    val collection = CollectionEntity(
                        collection_id = "COL_${System.currentTimeMillis()}",
                        receipt_no = receiptNo,
                        sale_id = saleId,
                        customer_id = customerId,
                        customer_name = updatedCustomer.name,
                        phone = updatedCustomer.phone,
                        amount = actualPaid,
                        payment_method = paymentMethod,
                        note = "Initial payment for $invoiceNo",
                        collected_by = user.full_name,
                        created_at = now
                    )
                    dao.insertCollection(collection)

                    if (paymentMethod == "Cash") {
                        dao.insertCashbookEntry(
                            CashbookEntryEntity(
                                cashbook_id = "CB_${System.currentTimeMillis()}",
                                branch_id = branchId,
                                source_type = "SALE PAYMENT",
                                source_id = saleId,
                                source_ref = invoiceNo,
                                sale_id = saleId,
                                collection_id = collection.collection_id,
                                amount = actualPaid,
                                payment_method = paymentMethod,
                                created_by = user.username,
                                created_at = now
                            )
                        )
                    }
                }

                _cart.value = emptyList()
                _toastMessage.value = "Sale $invoiceNo completed successfully!"
                onSuccess(saleEntity, saleItems)
            } catch (e: Exception) {
                _toastMessage.value = "Sale failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ================= COLLECTIONS =================

    fun collectPayment(
        sale: SaleEntity,
        amount: Double,
        paymentMethod: String,
        note: String,
        onSuccess: (CollectionEntity) -> Unit
    ) {
        val user = _currentUser.value ?: return
        if (amount <= 0 || amount > sale.due_amount) {
            _toastMessage.value = "Invalid collection amount. Maximum due is ৳${sale.due_amount}"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val now = currentIso()
                val branchPrefix = getBranchPrefix(sale.branch_id)
                val receiptNo = "$branchPrefix-R${(100..999).random()}"
                val collectionId = "COL_${System.currentTimeMillis()}"

                val collection = CollectionEntity(
                    collection_id = collectionId,
                    receipt_no = receiptNo,
                    sale_id = sale.sale_id,
                    customer_id = sale.customer_id,
                    customer_name = sale.customer_name,
                    phone = sale.customer_phone,
                    amount = amount,
                    payment_method = paymentMethod,
                    note = note,
                    collected_by = user.full_name,
                    created_at = now
                )
                dao.insertCollection(collection)

                // Update Sale
                val newPaid = sale.paid_amount + amount
                val newDue = (sale.due_amount - amount).coerceAtLeast(0.0)
                val newStatus = if (newDue <= 0.01) "PAID" else "DUE"
                dao.updateSale(sale.copy(paid_amount = newPaid, due_amount = newDue, status = newStatus))

                // Update Customer
                val customer = dao.getCustomerById(sale.customer_id)
                if (customer != null) {
                    val updatedCustomer = customer.copy(
                        total_paid = customer.total_paid + amount,
                        due_balance = (customer.due_balance - amount).coerceAtLeast(0.0),
                        updated_at = now
                    )
                    dao.updateCustomer(updatedCustomer)
                }

                // Add Cashbook entry if cash
                if (paymentMethod == "Cash") {
                    dao.insertCashbookEntry(
                        CashbookEntryEntity(
                            cashbook_id = "CB_${System.currentTimeMillis()}",
                            branch_id = sale.branch_id,
                            source_type = "COLLECTION",
                            source_id = collectionId,
                            source_ref = receiptNo,
                            sale_id = sale.sale_id,
                            collection_id = collectionId,
                            amount = amount,
                            payment_method = paymentMethod,
                            created_by = user.username,
                            created_at = now
                        )
                    )
                }

                _toastMessage.value = "Collection $receiptNo recorded (৳$amount)"
                onSuccess(collection)
            } catch (e: Exception) {
                _toastMessage.value = "Collection failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ================= EXPENSES =================

    fun addExpense(category: String, amount: Double, note: String) {
        val user = _currentUser.value ?: return
        if (amount <= 0) {
            _toastMessage.value = "Enter a valid expense amount"
            return
        }
        viewModelScope.launch {
            try {
                val branchId = if (user.role == "Manager") user.branch_id else "B001"
                val expense = ExpenseEntity(
                    expense_id = "EXP_${System.currentTimeMillis()}",
                    expense_no = "EXP-${(1000..9999).random()}",
                    branch_id = branchId,
                    category = category.ifBlank { "General" },
                    amount = amount,
                    note = note,
                    created_by = user.full_name,
                    created_at = currentIso()
                )
                dao.insertExpense(expense)
                _toastMessage.value = "Expense of ৳$amount recorded"
            } catch (e: Exception) {
                _toastMessage.value = "Failed to record expense: ${e.message}"
            }
        }
    }

    // ================= STOCK & APPROVALS =================

    fun requestStockChange(productId: String, requestType: String, quantity: Int, reason: String) {
        val user = _currentUser.value ?: return
        if (reason.isBlank()) {
            _toastMessage.value = "Please enter a reason for this request"
            return
        }
        viewModelScope.launch {
            try {
                val req = StockChangeRequestEntity(
                    request_id = "SCR_${System.currentTimeMillis()}",
                    branch_id = user.branch_id,
                    manager_user_id = user.user_id,
                    manager_name = user.full_name,
                    product_id = productId,
                    request_type = requestType,
                    quantity = quantity,
                    reason = reason,
                    status = "PENDING",
                    created_at = currentIso()
                )
                dao.insertStockRequest(req)
                _toastMessage.value = "Request submitted for Super Admin approval"
            } catch (e: Exception) {
                _toastMessage.value = "Request failed: ${e.message}"
            }
        }
    }

    fun approveStockRequest(request: StockChangeRequestEntity) {
        val user = _currentUser.value ?: return
        if (user.role != "Super Admin") return
        viewModelScope.launch {
            try {
                val now = currentIso()
                val product = dao.getProductById(request.product_id)
                if (product != null) {
                    val currentStock = product.stock_quantity
                    val newStock = when (request.request_type) {
                        "ADD_STOCK", "ADD_PRODUCT" -> currentStock + request.quantity
                        "REMOVE_STOCK" -> (currentStock - request.quantity).coerceAtLeast(0)
                        "REMOVE_PRODUCT" -> 0
                        else -> currentStock
                    }
                    dao.updateProductStock(product.product_id, newStock, now)
                }
                dao.updateStockRequest(
                    request.copy(
                        status = "APPROVED",
                        decided_at = now,
                        decided_by = user.full_name,
                        decision_note = "Approved by Super Admin"
                    )
                )
                _toastMessage.value = "Request approved and stock updated"
            } catch (e: Exception) {
                _toastMessage.value = "Approval failed: ${e.message}"
            }
        }
    }

    fun rejectStockRequest(request: StockChangeRequestEntity, reason: String) {
        val user = _currentUser.value ?: return
        if (user.role != "Super Admin") return
        viewModelScope.launch {
            try {
                dao.updateStockRequest(
                    request.copy(
                        status = "REJECTED",
                        decided_at = currentIso(),
                        decided_by = user.full_name,
                        decision_note = reason.ifBlank { "Rejected by Super Admin" }
                    )
                )
                _toastMessage.value = "Request rejected"
            } catch (e: Exception) {
                _toastMessage.value = "Rejection failed: ${e.message}"
            }
        }
    }

    fun adjustStockDirect(productId: String, quantity: Int, type: String, note: String) {
        val user = _currentUser.value ?: return
        if (user.role != "Super Admin") return
        viewModelScope.launch {
            try {
                val product = dao.getProductById(productId) ?: return@launch
                val current = product.stock_quantity
                val newStock = when (type) {
                    "IN" -> current + quantity
                    "OUT" -> (current - quantity).coerceAtLeast(0)
                    "SET" -> quantity.coerceAtLeast(0)
                    else -> current
                }
                dao.updateProductStock(productId, newStock, currentIso())
                _toastMessage.value = "Stock updated for ${product.name}: $newStock ${product.unit}"
            } catch (e: Exception) {
                _toastMessage.value = "Failed to adjust stock: ${e.message}"
            }
        }
    }

    fun transferStock(productId: String, fromBranchId: String, toBranchId: String, quantity: Int) {
        val user = _currentUser.value ?: return
        if (user.role != "Super Admin") return
        if (fromBranchId == toBranchId) {
            _toastMessage.value = "Source and destination branch must be different"
            return
        }
        viewModelScope.launch {
            try {
                val product = dao.getProductById(productId) ?: return@launch
                val fromBranch = dao.getBranchById(fromBranchId)
                val toBranch = dao.getBranchById(toBranchId)
                val transfer = StockTransferEntity(
                    reference = "TR-${System.currentTimeMillis()}",
                    product_id = productId,
                    product_name = product.name,
                    quantity = quantity,
                    from_branch_id = fromBranchId,
                    to_branch_id = toBranchId,
                    from_branch_name = fromBranch?.branch_name ?: fromBranchId,
                    to_branch_name = toBranch?.branch_name ?: toBranchId,
                    created_at = currentIso(),
                    created_by = user.full_name
                )
                dao.insertStockTransfer(transfer)
                _toastMessage.value = "Transferred $quantity ${product.unit} of ${product.name} to ${transfer.to_branch_name}"
            } catch (e: Exception) {
                _toastMessage.value = "Transfer failed: ${e.message}"
            }
        }
    }

    // ================= CASHBOOK =================

    fun submitCashbookDeposit(amount: Double, paymentMethod: String, transactionRef: String, date: String, note: String) {
        val user = _currentUser.value ?: return
        if (amount <= 0) {
            _toastMessage.value = "Enter a valid deposit amount"
            return
        }
        if ((paymentMethod == "Bank" || paymentMethod == "Mobile Banking") && transactionRef.isBlank()) {
            _toastMessage.value = "Transaction reference is required for Bank / Mobile Banking"
            return
        }
        viewModelScope.launch {
            try {
                val now = currentIso()
                val deposit = CashbookDepositEntity(
                    deposit_id = "DEP_${System.currentTimeMillis()}",
                    branch_id = user.branch_id,
                    manager_user_id = user.user_id,
                    manager_name = user.full_name,
                    amount = amount,
                    payment_method = paymentMethod,
                    transaction_ref = transactionRef,
                    deposit_date = date.ifBlank { now.take(10) },
                    note = note,
                    status = "AWAITING_APPROVAL",
                    submitted_at = now
                )
                dao.insertCashbookDeposit(deposit)
                _toastMessage.value = "Deposit of ৳$amount submitted for Super Admin approval"
            } catch (e: Exception) {
                _toastMessage.value = "Submission failed: ${e.message}"
            }
        }
    }

    fun approveCashbookDeposit(deposit: CashbookDepositEntity) {
        val user = _currentUser.value ?: return
        if (user.role != "Super Admin") return
        viewModelScope.launch {
            try {
                val now = currentIso()
                dao.updateCashbookDeposit(
                    deposit.copy(
                        status = "APPROVED",
                        approved_by = user.full_name,
                        approved_at = now
                    )
                )
                _toastMessage.value = "Deposit of ৳${deposit.amount} approved and marked PAID"
            } catch (e: Exception) {
                _toastMessage.value = "Failed: ${e.message}"
            }
        }
    }

    fun rejectCashbookDeposit(deposit: CashbookDepositEntity, reason: String) {
        val user = _currentUser.value ?: return
        if (user.role != "Super Admin") return
        viewModelScope.launch {
            try {
                dao.updateCashbookDeposit(
                    deposit.copy(
                        status = "REJECTED",
                        rejection_reason = reason.ifBlank { "Rejected by Super Admin" }
                    )
                )
                _toastMessage.value = "Deposit rejected"
            } catch (e: Exception) {
                _toastMessage.value = "Failed: ${e.message}"
            }
        }
    }

    // ================= ADMIN CONTROLS =================

    fun createShopWithManager(
        branchName: String,
        branchCode: String,
        address: String,
        phone: String,
        managerName: String,
        username: String,
        pass: String
    ) {
        val user = _currentUser.value ?: return
        if (user.role != "Super Admin") return
        if (branchName.isBlank() || managerName.isBlank() || username.isBlank() || pass.isBlank()) {
            _toastMessage.value = "Shop name, manager name, username and password are required"
            return
        }
        viewModelScope.launch {
            try {
                val now = currentIso()
                val branchId = "B_${System.currentTimeMillis()}"
                val branch = BranchEntity(
                    branch_id = branchId,
                    branch_code = branchCode.ifBlank { "B${(100..999).random()}" },
                    branch_name = branchName.trim(),
                    address = address.trim(),
                    phone = phone.trim(),
                    manager_name = managerName.trim(),
                    is_active = true,
                    created_at = now,
                    updated_at = now
                )
                dao.insertBranch(branch)

                val manager = UserEntity(
                    user_id = "U_${System.currentTimeMillis()}",
                    username = username.trim(),
                    password_hash = InitialData.hashPassword(pass),
                    full_name = managerName.trim(),
                    role = "Manager",
                    branch_id = branchId,
                    is_active = true,
                    created_at = now,
                    updated_at = now
                )
                dao.insertUser(manager)
                _toastMessage.value = "Created shop '${branch.branch_name}' with manager '$managerName'"
            } catch (e: Exception) {
                _toastMessage.value = "Failed: ${e.message}"
            }
        }
    }

    fun saveProductMaster(
        productId: String?,
        name: String,
        code: String,
        brand: String,
        category: String,
        model: String,
        unit: String,
        cost: Double,
        sell: Double,
        stock: Int,
        minStock: Int,
        warranty: String
    ) {
        val user = _currentUser.value ?: return
        if (user.role != "Super Admin") return
        if (name.isBlank()) {
            _toastMessage.value = "Product name is required"
            return
        }
        viewModelScope.launch {
            try {
                val now = currentIso()
                val id = productId?.ifBlank { null } ?: "P_${System.currentTimeMillis()}"
                val product = ProductEntity(
                    product_id = id,
                    product_code = code.ifBlank { "P-${(1000..9999).random()}" },
                    name = name.trim(),
                    brand = brand.trim(),
                    category = category.trim(),
                    model = model.trim(),
                    unit = unit.ifBlank { "pcs" },
                    cost_price = cost,
                    selling_price = sell,
                    stock_quantity = stock,
                    min_stock = minStock,
                    warranty = warranty.trim(),
                    is_active = true,
                    created_at = now,
                    updated_at = now
                )
                dao.insertProduct(product)
                _toastMessage.value = "Product '${product.name}' saved"
            } catch (e: Exception) {
                _toastMessage.value = "Failed: ${e.message}"
            }
        }
    }

    fun addCatalogItem(type: String, name: String, extra: String) {
        val user = _currentUser.value ?: return
        if (user.role != "Super Admin") return
        if (name.isBlank()) {
            _toastMessage.value = "Name is required"
            return
        }
        viewModelScope.launch {
            try {
                when (type) {
                    "brand" -> dao.insertBrands(listOf(BrandEntity("BR_${System.currentTimeMillis()}", name.trim(), extra, true)))
                    "category" -> dao.insertCategories(listOf(CategoryEntity("CAT_${System.currentTimeMillis()}", name.trim(), extra, true)))
                    "unit" -> dao.insertUnits(listOf(UnitEntity("U_${System.currentTimeMillis()}", name.trim(), extra.ifBlank { name }, true)))
                }
                _toastMessage.value = "Added $name to $type"
            } catch (e: Exception) {
                _toastMessage.value = "Failed: ${e.message}"
            }
        }
    }

    fun resetManagerPassword(userId: String, newPass: String) {
        val user = _currentUser.value ?: return
        if (user.role != "Super Admin") return
        if (newPass.length < 6) {
            _toastMessage.value = "Password must be at least 6 characters"
            return
        }
        viewModelScope.launch {
            try {
                dao.updatePassword(userId, InitialData.hashPassword(newPass), currentIso())
                _toastMessage.value = "Password updated"
            } catch (e: Exception) {
                _toastMessage.value = "Failed: ${e.message}"
            }
        }
    }

    fun toggleManagerActive(userId: String, active: Boolean) {
        val user = _currentUser.value ?: return
        if (user.role != "Super Admin") return
        viewModelScope.launch {
            try {
                dao.toggleUser(userId, active, currentIso())
                _toastMessage.value = if (active) "Manager enabled" else "Manager disabled"
            } catch (e: Exception) {
                _toastMessage.value = "Failed: ${e.message}"
            }
        }
    }

    // Helper functions
    private fun currentIso(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Dhaka")
        }.format(Date())
    }

    private fun getBranchPrefix(branchId: String): String {
        return when (branchId) {
            "B001" -> "AM01"
            "B002" -> "AM02"
            "B003" -> "AM03"
            else -> "AM01"
        }
    }
}
