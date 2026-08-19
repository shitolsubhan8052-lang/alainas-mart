package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import com.example.util.DocumentUtils
import com.example.util.Formatters
import com.example.viewmodel.ErpViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(viewModel: ErpViewModel) {
    var saleMode by remember { mutableStateOf("CASH") } // CASH or INSTALLMENT

    // Customer Form State
    var customerSearchQuery by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var customerEmail by remember { mutableStateOf("") }
    var customerAddress by remember { mutableStateOf("") }
    var customerAccountNo by remember { mutableStateOf("") }

    // Product Picker State
    var productSearchQuery by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var productExpanded by remember { mutableStateOf(false) }
    var quantityText by remember { mutableStateOf("1") }
    var priceText by remember { mutableStateOf("") }
    var discountText by remember { mutableStateOf("0") }

    // Payment State
    var installmentPlan by remember { mutableStateOf("3 Months") }
    var paidAmountText by remember { mutableStateOf("") }
    var specialDiscountText by remember { mutableStateOf("0") }
    var paymentMethod by remember { mutableStateOf("Cash") }

    val products by viewModel.allProducts.collectAsState()
    val customers by viewModel.allCustomers.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val allSales by viewModel.allSales.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val allBranches by viewModel.allBranches.collectAsState()

    val context = LocalContext.current
    val branchId = currentUser?.branch_id ?: "B001"
    val branchSales = if (currentUser?.role == "Super Admin") allSales else allSales.filter { it.branch_id == branchId }

    // Filter products
    val filteredProducts = remember(products, productSearchQuery) {
        if (productSearchQuery.isBlank()) products
        else products.filter {
            it.name.contains(productSearchQuery, ignoreCase = true) ||
            it.brand.contains(productSearchQuery, ignoreCase = true) ||
            it.model.contains(productSearchQuery, ignoreCase = true) ||
            it.product_code.contains(productSearchQuery, ignoreCase = true)
        }
    }

    // Filter customers
    val filteredCustomers = remember(customers, customerSearchQuery) {
        if (customerSearchQuery.isBlank()) emptyList()
        else customers.filter {
            it.name.contains(customerSearchQuery, ignoreCase = true) ||
            it.phone.contains(customerSearchQuery, ignoreCase = true) ||
            it.account_no.contains(customerSearchQuery, ignoreCase = true)
        }.take(5)
    }

    // Grand total calculation
    val cartSubtotal = remember(cart) { cart.sumOf { it.lineTotal } }
    val specialDiscount = specialDiscountText.toDoubleOrNull() ?: 0.0
    val grandTotal = (cartSubtotal - specialDiscount).coerceAtLeast(0.0)

    LaunchedEffect(saleMode, grandTotal) {
        if (saleMode == "CASH") {
            paidAmountText = String.format(java.util.Locale.US, "%.2f", grandTotal)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 30.dp)
    ) {
        // Sale Type Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurfaceElevated, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TabButton(
                    title = "💵 Cash Sale",
                    selected = saleMode == "CASH",
                    onClick = {
                        saleMode = "CASH"
                        paidAmountText = String.format(java.util.Locale.US, "%.2f", grandTotal)
                    },
                    modifier = Modifier.weight(1f)
                )
                TabButton(
                    title = "📅 Installment Sale",
                    selected = saleMode == "INSTALLMENT",
                    onClick = {
                        saleMode = "INSTALLMENT"
                        paidAmountText = ""
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Customer Details Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Customer Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Spacer(Modifier.height(10.dp))

                    // Customer Search Autocomplete
                    OutlinedTextField(
                        value = customerSearchQuery,
                        onValueChange = { customerSearchQuery = it },
                        label = { Text("Search Existing Customer (Name / Phone / Account)") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldPrimary) },
                        trailingIcon = {
                            if (customerSearchQuery.isNotBlank()) {
                                IconButton(onClick = { customerSearchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Autocomplete Search Results
                    if (filteredCustomers.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkSurfaceElevated, RoundedCornerShape(8.dp))
                                .border(1.dp, DarkBorder, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            filteredCustomers.forEach { c ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            customerName = c.name
                                            customerPhone = c.phone
                                            customerEmail = c.email
                                            customerAddress = c.address
                                            customerAccountNo = c.account_no
                                            customerSearchQuery = ""
                                        }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(c.name, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 14.sp)
                                        Text("${c.phone} • ${c.account_no} • Due: ${Formatters.money(c.due_balance)}", color = TextSecondary, fontSize = 12.sp)
                                    }
                                    Surface(color = GoldContainer, shape = RoundedCornerShape(4.dp)) {
                                        Text("Select", color = GoldPrimary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { customerPhone = it },
                            label = { Text("Phone *") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("Name") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = customerAccountNo.ifBlank { "Auto generated" },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Account No") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = customerAddress,
                            onValueChange = { customerAddress = it },
                            label = { Text("Address") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }
        }

        // Items & Product Picker Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Add Products to Cart",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Spacer(Modifier.height(10.dp))

                    // Search & Select Product
                    OutlinedTextField(
                        value = productSearchQuery,
                        onValueChange = {
                            productSearchQuery = it
                            productExpanded = true
                        },
                        label = { Text("Search Product (Name, Brand, Model...)") },
                        leadingIcon = { Icon(Icons.Default.Inventory2, contentDescription = null, tint = GoldPrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Product Dropdown Menu
                    ExposedDropdownMenuBox(
                        expanded = productExpanded,
                        onExpandedChange = { productExpanded = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        OutlinedTextField(
                            value = selectedProduct?.let { "${it.name} — ${Formatters.money(it.selling_price)} (${it.stock_quantity} in stock)" } ?: "Select product",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = productExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = productExpanded,
                            onDismissRequest = { productExpanded = false },
                            modifier = Modifier.background(DarkSurfaceElevated)
                        ) {
                            filteredProducts.forEach { p ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(p.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            Text("${p.brand} ${p.model} • Stock: ${p.stock_quantity} ${p.unit} • Price: ${Formatters.money(p.selling_price)}", color = TextSecondary, fontSize = 12.sp)
                                        }
                                    },
                                    onClick = {
                                        selectedProduct = p
                                        priceText = p.selling_price.toString()
                                        productExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Quantity, Unit Price, Item Discount
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = quantityText,
                            onValueChange = { quantityText = it },
                            label = { Text("Qty") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it },
                            label = { Text("Price (৳)") },
                            modifier = Modifier.weight(1.3f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = discountText,
                            onValueChange = { discountText = it },
                            label = { Text("Disc") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val prod = selectedProduct
                            if (prod == null) {
                                return@Button
                            }
                            val qty = quantityText.toIntOrNull() ?: 1
                            val price = priceText.toDoubleOrNull() ?: prod.selling_price
                            val disc = discountText.toDoubleOrNull() ?: 0.0
                            viewModel.addToCart(prod, qty, price, disc)
                            // reset
                            quantityText = "1"
                            discountText = "0"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldContainer, contentColor = GoldPrimary),
                        enabled = selectedProduct != null
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("+ Add to Cart", fontWeight = FontWeight.Bold)
                    }

                    // Cart List Preview
                    if (cart.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Text("Cart Items (${cart.size})", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))

                        cart.forEach { item ->
                            Surface(
                                color = DarkSurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.product.name, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                                        Text("${item.quantity} x ${Formatters.money(item.unitPrice)} ${if (item.discount > 0) "(-৳${item.discount})" else ""}", color = TextSecondary, fontSize = 12.sp)
                                    }
                                    Text(Formatters.money(item.lineTotal), fontWeight = FontWeight.Bold, color = GoldPrimary, fontSize = 14.sp)
                                    Spacer(Modifier.width(8.dp))
                                    IconButton(
                                        onClick = { viewModel.removeFromCart(item.product.product_id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = DangerRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Payment & Complete Sale Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Payment & Checkout",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Spacer(Modifier.height(10.dp))

                    if (saleMode == "INSTALLMENT") {
                        Text("Installment Plan", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("8 Weeks", "3 Months", "6 Months", "12 Months").forEach { plan ->
                                FilterChip(
                                    selected = installmentPlan == plan,
                                    onClick = { installmentPlan = plan },
                                    label = { Text(plan, fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = paidAmountText,
                            onValueChange = { paidAmountText = it },
                            label = { Text("Paid Amount (৳)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            readOnly = saleMode == "CASH"
                        )

                        // Payment Method Selector
                        var methodExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = methodExpanded,
                            onExpandedChange = { methodExpanded = it },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = paymentMethod,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Method") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = methodExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = methodExpanded,
                                onDismissRequest = { methodExpanded = false },
                                modifier = Modifier.background(DarkSurfaceElevated)
                            ) {
                                listOf("Cash", "Mobile Banking", "Bank").forEach { method ->
                                    DropdownMenuItem(
                                        text = { Text(method, color = TextPrimary) },
                                        onClick = {
                                            paymentMethod = method
                                            methodExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Grand Total Summary Box
                    Surface(
                        color = DarkSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Grand Total:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                                Text(Formatters.money(grandTotal), fontWeight = FontWeight.Black, fontSize = 20.sp, color = GoldPrimary)
                            }
                            if (saleMode == "INSTALLMENT") {
                                val paid = paidAmountText.toDoubleOrNull() ?: 0.0
                                val due = (grandTotal - paid).coerceAtLeast(0.0)
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Initial Paid:", color = TextSecondary, fontSize = 13.sp)
                                    Text(Formatters.money(paid), color = TextPrimary, fontSize = 13.sp)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Remaining Due:", fontWeight = FontWeight.Bold, color = DangerRed, fontSize = 13.sp)
                                    Text(Formatters.money(due), fontWeight = FontWeight.Bold, color = DangerRed, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val paid = if (saleMode == "CASH") grandTotal else (paidAmountText.toDoubleOrNull() ?: 0.0)
                            viewModel.completeSale(
                                saleType = saleMode,
                                customerName = customerName,
                                customerPhone = customerPhone,
                                customerAddress = customerAddress,
                                customerEmail = customerEmail,
                                paidAmount = paid,
                                specialDiscount = specialDiscount,
                                installmentPlan = installmentPlan,
                                paymentMethod = paymentMethod
                            ) { sale, items ->
                                // Reset form and open preview dialog
                                customerName = ""
                                customerPhone = ""
                                customerAddress = ""
                                customerEmail = ""
                                customerAccountNo = ""
                                paidAmountText = ""
                                viewModel.setPreviewSale(sale, items)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("complete_sale_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114)),
                        enabled = cart.isNotEmpty() && customerPhone.isNotBlank()
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Complete & Print Sale", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }

        // Recent Sales History
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Recent Sales Invoices (${branchSales.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(10.dp))

                    if (branchSales.isEmpty()) {
                        Text("No sales recorded yet.", color = TextTertiary, fontSize = 13.sp)
                    } else {
                        branchSales.take(20).forEach { sale ->
                            Surface(
                                color = DarkSurfaceElevated,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(sale.invoice_no, fontWeight = FontWeight.Bold, color = GoldPrimary, fontSize = 14.sp)
                                            Spacer(Modifier.width(6.dp))
                                            Surface(
                                                color = if (sale.status == "PAID") SuccessContainer else DangerContainer,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    sale.status,
                                                    color = if (sale.status == "PAID") SuccessGreen else DangerRed,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text("${sale.customer_name} • ${sale.customer_phone}", color = TextPrimary, fontSize = 13.sp)
                                        Text("Total: ${Formatters.money(sale.grand_total)} • Paid: ${Formatters.money(sale.paid_amount)} • Due: ${Formatters.money(sale.due_amount)}", color = TextSecondary, fontSize = 12.sp)
                                    }

                                    IconButton(
                                        onClick = {
                                            val branch = allBranches.find { it.branch_id == sale.branch_id }
                                            val html = DocumentUtils.generateSaleInvoiceHtml(sale, emptyList(), null, branch)
                                            DocumentUtils.printHtml(context, html, "Invoice_${sale.invoice_no}")
                                        }
                                    ) {
                                        Icon(Icons.Default.Print, contentDescription = "Print Invoice", tint = GoldPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TabButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) GoldPrimary else Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color(0xFF111114) else TextSecondary,
                fontSize = 14.sp
            )
        }
    }
}
