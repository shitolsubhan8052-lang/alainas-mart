package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.*
import com.example.ui.theme.*
import com.example.viewmodel.ErpViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminControlScreen(viewModel: ErpViewModel) {
    var showNewShopDialog by remember { mutableStateOf(false) }
    var showStockTransferDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showAddBrandDialog by remember { mutableStateOf(false) }

    val branches by viewModel.allBranches.collectAsState()
    val managers by viewModel.allManagers.collectAsState()
    val products by viewModel.allProducts.collectAsState()
    val categories by viewModel.allCategories.collectAsState()
    val brands by viewModel.allBrands.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 30.dp)
    ) {
        // Owner Console Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "👑 Super Admin Owner Console",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldPrimary
                            )
                            Text(
                                text = "Manage retail branches, manager credentials & global master data",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showNewShopDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114))
                        ) {
                            Icon(Icons.Default.AddBusiness, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("+ Add Shop", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = { showStockTransferDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSurface, contentColor = TextPrimary)
                        ) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Stock Transfer", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Active Shops & Managers List
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🏪 Branches & Manager Accounts (${branches.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(10.dp))

                    branches.forEach { branch ->
                        val manager = managers.find { it.branch_id == branch.branch_id }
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
                                        Text(branch.branch_name, fontWeight = FontWeight.Bold, color = GoldPrimary, fontSize = 15.sp)
                                        Spacer(Modifier.width(6.dp))
                                        Surface(
                                            color = if (branch.is_active) SuccessContainer else DangerContainer,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                if (branch.is_active) "Active" else "Inactive",
                                                color = if (branch.is_active) SuccessGreen else DangerRed,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text("Location: ${branch.address} • Phone: ${branch.phone}", color = TextSecondary, fontSize = 12.sp)
                                    if (manager != null) {
                                        Text("Manager: ${manager.full_name} (@${manager.username})", color = TextTertiary, fontSize = 12.sp)
                                    }
                                }

                                IconButton(
                                    onClick = { viewModel.toggleBranchActive(branch.branch_id, !branch.is_active) }
                                ) {
                                    Icon(
                                        if (branch.is_active) Icons.Default.CheckCircle else Icons.Default.Block,
                                        contentDescription = "Toggle status",
                                        tint = if (branch.is_active) SuccessGreen else DangerRed
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Master Categories & Brands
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
                        Text(
                            text = "🏷️ Categories & Brands Catalog",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Row {
                            TextButton(onClick = { showAddCategoryDialog = true }) {
                                Text("+ Category", color = GoldPrimary, fontSize = 12.sp)
                            }
                            TextButton(onClick = { showAddBrandDialog = true }) {
                                Text("+ Brand", color = GoldPrimary, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text("Categories (${categories.size}):", color = TextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        categories.joinToString(", ") { it.category_name },
                        color = TextPrimary,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    Text("Brands (${brands.size}):", color = TextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        brands.joinToString(", ") { it.brand_name },
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    // Modal: Add New Shop + Manager
    if (showNewShopDialog) {
        var shopName by remember { mutableStateOf("") }
        var shopCode by remember { mutableStateOf("AM03") }
        var shopPhone by remember { mutableStateOf("") }
        var shopAddress by remember { mutableStateOf("") }
        var mgrName by remember { mutableStateOf("") }
        var mgrUsername by remember { mutableStateOf("") }
        var mgrPassword by remember { mutableStateOf("123456") }

        Dialog(onDismissRequest = { showNewShopDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("➕ Create New Shop & Manager", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GoldPrimary)
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("Shop Name *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = shopCode, onValueChange = { shopCode = it }, label = { Text("Code") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                        OutlinedTextField(value = shopPhone, onValueChange = { shopPhone = it }, label = { Text("Phone") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = shopAddress, onValueChange = { shopAddress = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))

                    HorizontalDivider(color = DarkBorder, modifier = Modifier.padding(vertical = 10.dp))

                    Text("Manager Account Credentials", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = mgrName, onValueChange = { mgrName = it }, label = { Text("Manager Full Name *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = mgrUsername, onValueChange = { mgrUsername = it }, label = { Text("Username *") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                        OutlinedTextField(value = mgrPassword, onValueChange = { mgrPassword = it }, label = { Text("Password *") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { showNewShopDialog = false }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                        Button(
                            onClick = {
                                viewModel.createBranchAndManager(shopName, shopCode, shopPhone, shopAddress, mgrName, mgrUsername, mgrPassword)
                                showNewShopDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114)),
                            enabled = shopName.isNotBlank() && mgrUsername.isNotBlank()
                        ) {
                            Text("Create Shop", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Modal: Stock Transfer Dialog
    if (showStockTransferDialog) {
        var fromBranch by remember { mutableStateOf(branches.firstOrNull()?.branch_id ?: "") }
        var toBranch by remember { mutableStateOf(branches.getOrNull(1)?.branch_id ?: "") }
        var transferProduct by remember { mutableStateOf(products.firstOrNull()) }
        var transferQty by remember { mutableStateOf("1") }
        var transferProductExpanded by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showStockTransferDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("🔄 Transfer Stock Between Branches", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GoldPrimary)
                    Spacer(Modifier.height(12.dp))

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = fromBranch, onValueChange = { fromBranch = it }, label = { Text("From Branch") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                        OutlinedTextField(value = toBranch, onValueChange = { toBranch = it }, label = { Text("To Branch") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp))
                    }

                    Spacer(Modifier.height(8.dp))

                    ExposedDropdownMenuBox(
                        expanded = transferProductExpanded,
                        onExpandedChange = { transferProductExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = transferProduct?.name ?: "Select product",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Product") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = transferProductExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = transferProductExpanded,
                            onDismissRequest = { transferProductExpanded = false },
                            modifier = Modifier.background(DarkSurfaceElevated)
                        ) {
                            products.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text("${p.name} (Stock: ${p.stock_quantity})", color = TextPrimary) },
                                    onClick = {
                                        transferProduct = p
                                        transferProductExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = transferQty,
                        onValueChange = { transferQty = it },
                        label = { Text("Quantity") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { showStockTransferDialog = false }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                        Button(
                            onClick = {
                                val p = transferProduct ?: return@Button
                                val q = transferQty.toIntOrNull() ?: 1
                                viewModel.transferStock(productId = p.product_id, fromBranchId = fromBranch, toBranchId = toBranch, quantity = q)
                                showStockTransferDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114))
                        ) {
                            Text("Confirm Transfer", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Modal: Add Category
    if (showAddCategoryDialog) {
        var catName by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showAddCategoryDialog = false }) {
            Card(colors = CardDefaults.cardColors(containerColor = DarkSurface), shape = RoundedCornerShape(18.dp), modifier = Modifier.padding(8.dp)) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Add Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GoldPrimary)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = catName, onValueChange = { catName = it }, label = { Text("Category Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showAddCategoryDialog = false }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                        Button(
                            onClick = {
                                viewModel.addCategory(catName)
                                showAddCategoryDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114)),
                            enabled = catName.isNotBlank()
                        ) { Text("Save") }
                    }
                }
            }
        }
    }

    // Modal: Add Brand
    if (showAddBrandDialog) {
        var brandName by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showAddBrandDialog = false }) {
            Card(colors = CardDefaults.cardColors(containerColor = DarkSurface), shape = RoundedCornerShape(18.dp), modifier = Modifier.padding(8.dp)) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Add Brand", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GoldPrimary)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = brandName, onValueChange = { brandName = it }, label = { Text("Brand Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showAddBrandDialog = false }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                        Button(
                            onClick = {
                                viewModel.addBrand(brandName)
                                showAddBrandDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114)),
                            enabled = brandName.isNotBlank()
                        ) { Text("Save") }
                    }
                }
            }
        }
    }
}
