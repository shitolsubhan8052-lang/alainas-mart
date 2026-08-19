package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun CollectionsScreen(viewModel: ErpViewModel) {
    var selectedSale by remember { mutableStateOf<SaleEntity?>(null) }
    var saleDropdownExpanded by remember { mutableStateOf(false) }
    var amountText by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("Cash") }
    var noteText by remember { mutableStateOf("") }

    val allSales by viewModel.allSales.collectAsState()
    val allCollections by viewModel.allCollections.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val allBranches by viewModel.allBranches.collectAsState()

    val context = LocalContext.current
    val branchId = currentUser?.branch_id ?: "B001"
    val branchSales = if (currentUser?.role == "Super Admin") allSales else allSales.filter { it.branch_id == branchId }
    val dueSales = remember(branchSales) { branchSales.filter { it.due_amount > 0.01 } }

    val branchCollections = if (currentUser?.role == "Super Admin") allCollections else allCollections.filter { col ->
        branchSales.any { it.sale_id == col.sale_id }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 30.dp)
    ) {
        // Collect Payment Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "💰 Collect Due Payment",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Text(
                        text = "Collect installment or credit dues against outstanding invoices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(14.dp))

                    // Select Due Sale
                    Text("Select Due Invoice", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(Modifier.height(4.dp))

                    ExposedDropdownMenuBox(
                        expanded = saleDropdownExpanded,
                        onExpandedChange = { saleDropdownExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedSale?.let { "${it.invoice_no} — ${it.customer_name} (Due: ${Formatters.money(it.due_amount)})" } ?: "Select invoice with due",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = saleDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = saleDropdownExpanded,
                            onDismissRequest = { saleDropdownExpanded = false },
                            modifier = Modifier.background(DarkSurfaceElevated)
                        ) {
                            if (dueSales.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("No due invoices found", color = TextTertiary) },
                                    onClick = { saleDropdownExpanded = false }
                                )
                            } else {
                                dueSales.forEach { sale ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text("${sale.invoice_no} • ${sale.customer_name}", fontWeight = FontWeight.Bold, color = TextPrimary)
                                                Text("Phone: ${sale.customer_phone} • Due: ${Formatters.money(sale.due_amount)}", color = DangerRed, fontSize = 12.sp)
                                            }
                                        },
                                        onClick = {
                                            selectedSale = sale
                                            amountText = String.format(java.util.Locale.US, "%.2f", sale.due_amount)
                                            saleDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Due Info Notice
                    if (selectedSale != null) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = DarkSurfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Customer: ${selectedSale?.customer_name}", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                                    Text("Phone: ${selectedSale?.customer_phone}", color = TextSecondary, fontSize = 12.sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Outstanding Due", color = DangerRed, fontSize = 11.sp)
                                    Text(Formatters.money(selectedSale?.due_amount ?: 0.0), fontWeight = FontWeight.Bold, color = DangerRed, fontSize = 15.sp)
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
                            value = amountText,
                            onValueChange = { amountText = it },
                            label = { Text("Collection Amount (৳)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp)
                        )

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

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Payment Note / Reference") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val sale = selectedSale ?: return@Button
                            val amount = amountText.toDoubleOrNull() ?: return@Button
                            viewModel.collectPayment(
                                sale = sale,
                                amount = amount,
                                paymentMethod = paymentMethod,
                                note = noteText
                            ) { collection ->
                                selectedSale = null
                                amountText = ""
                                noteText = ""
                                viewModel.setPreviewCollection(collection)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("collect_payment_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114)),
                        enabled = selectedSale != null && (amountText.toDoubleOrNull() ?: 0.0) > 0.0
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Record Collection & Print Receipt", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }

        // Collection History Table
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Collection Receipts History (${branchCollections.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(10.dp))

                    if (branchCollections.isEmpty()) {
                        Text("No collections recorded yet.", color = TextTertiary, fontSize = 13.sp)
                    } else {
                        branchCollections.take(25).forEach { col ->
                            val matchedSale = allSales.find { it.sale_id == col.sale_id }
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
                                            Text(col.receipt_no, fontWeight = FontWeight.Bold, color = GoldPrimary, fontSize = 14.sp)
                                            Spacer(Modifier.width(6.dp))
                                            Surface(
                                                color = SuccessContainer,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    col.payment_method,
                                                    color = SuccessGreen,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text("${col.customer_name} • ${col.phone}", color = TextPrimary, fontSize = 13.sp)
                                        Text("Invoice: ${matchedSale?.invoice_no ?: col.sale_id} • Date: ${Formatters.formatDateTime(col.created_at)}", color = TextSecondary, fontSize = 12.sp)
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(Formatters.money(col.amount), fontWeight = FontWeight.Black, color = SuccessGreen, fontSize = 15.sp)
                                        IconButton(
                                            onClick = {
                                                val branch = allBranches.find { it.branch_id == matchedSale?.branch_id }
                                                val html = DocumentUtils.generateCollectionReceiptHtml(col, matchedSale, null, branch)
                                                DocumentUtils.printHtml(context, html, "Receipt_${col.receipt_no}")
                                            }
                                        ) {
                                            Icon(Icons.Default.Print, contentDescription = "Print Receipt", tint = GoldPrimary)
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
}
