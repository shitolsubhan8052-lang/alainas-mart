package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.*
import com.example.ui.theme.*
import com.example.util.Formatters
import com.example.viewmodel.ErpViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(viewModel: ErpViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var selectedBrand by remember { mutableStateOf("ALL") }

    // Dialog states
    var showRequestDialog by remember { mutableStateOf(false) }
    var showAddMasterDialog by remember { mutableStateOf(false) }
    var showAdjustStockDialog by remember { mutableStateOf<ProductEntity?>(null) }
    var showRejectDialog by remember { mutableStateOf<StockChangeRequestEntity?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    val products by viewModel.allProducts.collectAsState()
    val categories by viewModel.allCategories.collectAsState()
    val brands by viewModel.allBrands.collectAsState()
    val stockRequests by viewModel.allStockRequests.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    val isAdmin = currentUser?.role == "Super Admin"

    // Filter products
    val filteredProducts = remember(products, searchQuery, selectedCategory, selectedBrand) {
        products.filter { p ->
            val matchSearch = searchQuery.isBlank() ||
                p.name.contains(searchQuery, ignoreCase = true) ||
                p.brand.contains(searchQuery, ignoreCase = true) ||
                p.model.contains(searchQuery, ignoreCase = true) ||
                p.product_code.contains(searchQuery, ignoreCase = true)

            val matchCategory = selectedCategory == "ALL" || p.category.equals(selectedCategory, ignoreCase = true)
            val matchBrand = selectedBrand == "ALL" || p.brand.equals(selectedBrand, ignoreCase = true)

            matchSearch && matchCategory && matchBrand
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 30.dp)
    ) {
        // Toolbar & Action Buttons
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isAdmin) "🏢 Products & Master Stock" else "📦 Products & Branch Stock",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldPrimary
                            )
                            Text(
                                text = if (isAdmin) "Super Admin controls global stock & approvals" else "Stock updates automatically through sales",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        if (!isAdmin) {
                            Button(
                                onClick = { showRequestDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114))
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Request Stock", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        } else {
                            Button(
                                onClick = { showAddMasterDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114))
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("+ Add Product", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Search Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search products by name, code, brand...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldPrimary) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    // Category Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == "ALL",
                            onClick = { selectedCategory = "ALL" },
                            label = { Text("All Categories") }
                        )
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat.category_name,
                                onClick = { selectedCategory = cat.category_name },
                                label = { Text(cat.category_name) }
                            )
                        }
                    }
                }
            }
        }

        // Pending Approval Requests for Super Admin
        if (isAdmin) {
            val pendingRequests = stockRequests.filter { it.status == "PENDING" }
            if (pendingRequests.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = GoldContainer),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = GoldPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Pending Manager Stock Requests (${pendingRequests.size})",
                                    fontWeight = FontWeight.Bold,
                                    color = GoldPrimary,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(Modifier.height(10.dp))

                            pendingRequests.forEach { req ->
                                val matchedProduct = products.find { it.product_id == req.product_id }
                                Surface(
                                    color = DarkSurface,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${matchedProduct?.name ?: req.product_id} (${req.request_type})",
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = "Qty: ${req.quantity}",
                                                fontWeight = FontWeight.Bold,
                                                color = GoldPrimary
                                            )
                                        }
                                        Text(
                                            text = "Branch: ${req.branch_id} • Manager: ${req.manager_name}",
                                            color = TextSecondary,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = "Reason: ${req.reason}",
                                            color = TextTertiary,
                                            fontSize = 12.sp
                                        )
                                        Spacer(Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedButton(
                                                onClick = { showRejectDialog = req },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Reject")
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Button(
                                                onClick = { viewModel.approveStockRequest(req) },
                                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color(0xFF111114)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Approve")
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

        // Manager My Requests
        if (!isAdmin) {
            val myRequests = stockRequests.filter { it.manager_user_id == currentUser?.user_id }
            if (myRequests.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "📨 My Stock Requests",
                                fontWeight = FontWeight.Bold,
                                color = GoldPrimary,
                                fontSize = 14.sp
                            )
                            Spacer(Modifier.height(8.dp))

                            myRequests.take(4).forEach { req ->
                                val matchedProduct = products.find { it.product_id == req.product_id }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${matchedProduct?.name ?: req.product_id} • ${req.request_type}",
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary,
                                            fontSize = 13.sp
                                        )
                                        Text("Qty: ${req.quantity} • ${req.reason}", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Surface(
                                        color = when (req.status) {
                                            "APPROVED" -> SuccessContainer
                                            "REJECTED" -> DangerContainer
                                            else -> WarningContainer
                                        },
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = req.status,
                                            color = when (req.status) {
                                                "APPROVED" -> SuccessGreen
                                                "REJECTED" -> DangerRed
                                                else -> WarningOrange
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Product Catalog Items List
        items(filteredProducts, key = { it.product_id }) { product ->
            val isLowStock = product.stock_quantity <= product.min_stock
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isLowStock) Color(0xFF6B3A14) else DarkBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = product.name,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${product.brand} • ${product.category} ${if (product.model.isNotBlank()) "• ${product.model}" else ""}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Code: ${product.product_code} ${if (product.warranty.isNotBlank()) "• Warranty: ${product.warranty}" else ""}",
                            color = TextTertiary,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Sell: ${Formatters.money(product.selling_price)}",
                                fontWeight = FontWeight.Bold,
                                color = GoldPrimary,
                                fontSize = 14.sp
                            )
                            if (isAdmin) {
                                Text(
                                    text = "Cost: ${Formatters.money(product.cost_price)}",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Surface(
                            color = if (isLowStock) WarningContainer else SuccessContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "${product.stock_quantity} ${product.unit}",
                                color = if (isLowStock) WarningOrange else SuccessGreen,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        if (isAdmin) {
                            Spacer(Modifier.height(6.dp))
                            TextButton(
                                onClick = { showAdjustStockDialog = product },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text("Adjust", color = GoldLight, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal: Manager Stock Request Dialog
    if (showRequestDialog) {
        var reqType by remember { mutableStateOf("ADD_STOCK") }
        var reqProduct by remember { mutableStateOf(products.firstOrNull()) }
        var reqQty by remember { mutableStateOf("1") }
        var reqReason by remember { mutableStateOf("") }
        var reqProductExpanded by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showRequestDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "📨 Request Product / Stock Change",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Text(
                        text = "Super Admin approval is required before stock updates.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(14.dp))

                    Text("Request Type", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("ADD_STOCK" to "Add Stock", "REMOVE_STOCK" to "Remove").forEach { (type, label) ->
                            FilterChip(
                                selected = reqType == type,
                                onClick = { reqType = type },
                                label = { Text(label, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Product Selector
                    ExposedDropdownMenuBox(
                        expanded = reqProductExpanded,
                        onExpandedChange = { reqProductExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = reqProduct?.let { "${it.name} (Stock: ${it.stock_quantity})" } ?: "Select product",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Product") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = reqProductExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = reqProductExpanded,
                            onDismissRequest = { reqProductExpanded = false },
                            modifier = Modifier.background(DarkSurfaceElevated)
                        ) {
                            products.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.name} — Stock: ${p.stock_quantity}", color = TextPrimary) },
                                    onClick = {
                                        reqProduct = p
                                        reqProductExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = reqQty,
                        onValueChange = { reqQty = it },
                        label = { Text("Quantity") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = reqReason,
                        onValueChange = { reqReason = it },
                        label = { Text("Reason for Request *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showRequestDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                val p = reqProduct ?: return@Button
                                val q = reqQty.toIntOrNull() ?: 1
                                viewModel.requestStockChange(p.product_id, reqType, q, reqReason)
                                showRequestDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114)),
                            enabled = reqReason.isNotBlank() && reqProduct != null
                        ) {
                            Text("Send Request", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Modal: Super Admin Direct Stock Adjustment
    showAdjustStockDialog?.let { product ->
        var adjType by remember { mutableStateOf("IN") }
        var adjQty by remember { mutableStateOf("1") }
        var adjNote by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAdjustStockDialog = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "📦 Admin Stock Adjustment",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Current Global Stock: ${product.stock_quantity} ${product.unit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("IN" to "+ Add", "OUT" to "- Reduce", "SET" to "= Set Exact").forEach { (type, label) ->
                            FilterChip(
                                selected = adjType == type,
                                onClick = { adjType = type },
                                label = { Text(label, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = adjQty,
                        onValueChange = { adjQty = it },
                        label = { Text("Quantity") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = adjNote,
                        onValueChange = { adjNote = it },
                        label = { Text("Adjustment Note") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showAdjustStockDialog = null },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                val q = adjQty.toIntOrNull() ?: 0
                                viewModel.adjustStockDirect(product.product_id, q, adjType, adjNote)
                                showAdjustStockDialog = null
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114))
                        ) {
                            Text("Update Stock", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Modal: Admin Add Master Product
    if (showAddMasterDialog) {
        var pName by remember { mutableStateOf("") }
        var pCode by remember { mutableStateOf("") }
        var pBrand by remember { mutableStateOf("") }
        var pCat by remember { mutableStateOf("") }
        var pModel by remember { mutableStateOf("") }
        var pCost by remember { mutableStateOf("") }
        var pSell by remember { mutableStateOf("") }
        var pStock by remember { mutableStateOf("0") }
        var pWarranty by remember { mutableStateOf("1 Year") }

        Dialog(onDismissRequest = { showAddMasterDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "➕ Add Master Product",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Product Name *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = pBrand, onValueChange = { pBrand = it }, label = { Text("Brand") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                        OutlinedTextField(value = pCat, onValueChange = { pCat = it }, label = { Text("Category") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = pCost, onValueChange = { pCost = it }, label = { Text("Cost Price") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(10.dp))
                        OutlinedTextField(value = pSell, onValueChange = { pSell = it }, label = { Text("Selling Price *") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(10.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = pStock, onValueChange = { pStock = it }, label = { Text("Opening Stock") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(10.dp))
                        OutlinedTextField(value = pWarranty, onValueChange = { pWarranty = it }, label = { Text("Warranty") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { showAddMasterDialog = false }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                viewModel.saveProductMaster(
                                    productId = null,
                                    name = pName,
                                    code = pCode,
                                    brand = pBrand,
                                    category = pCat,
                                    model = pModel,
                                    unit = "pcs",
                                    cost = pCost.toDoubleOrNull() ?: 0.0,
                                    sell = pSell.toDoubleOrNull() ?: 0.0,
                                    stock = pStock.toIntOrNull() ?: 0,
                                    minStock = 1,
                                    warranty = pWarranty
                                )
                                showAddMasterDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114)),
                            enabled = pName.isNotBlank() && pSell.isNotBlank()
                        ) {
                            Text("Save Product", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Modal: Reject Stock Request Reason
    showRejectDialog?.let { req ->
        Dialog(onDismissRequest = { showRejectDialog = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Reject Stock Request", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DangerRed)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        label = { Text("Reason for rejection") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showRejectDialog = null }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                        Button(
                            onClick = {
                                viewModel.rejectStockRequest(req, rejectReason)
                                showRejectDialog = null
                                rejectReason = ""
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                        ) { Text("Confirm Reject") }
                    }
                }
            }
        }
    }
}
