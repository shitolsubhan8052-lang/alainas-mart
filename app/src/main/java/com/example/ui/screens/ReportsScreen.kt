package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import com.example.util.DocumentUtils
import com.example.util.Formatters
import com.example.viewmodel.ErpViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(viewModel: ErpViewModel) {
    var period by remember { mutableStateOf("THIS_MONTH") } // TODAY, LAST_7_DAYS, THIS_MONTH, ALL
    var selectedBranchFilter by remember { mutableStateOf("ALL") }

    val sales by viewModel.allSales.collectAsState()
    val collections by viewModel.allCollections.collectAsState()
    val expenses by viewModel.allExpenses.collectAsState()
    val customers by viewModel.allCustomers.collectAsState()
    val products by viewModel.allProducts.collectAsState()
    val branches by viewModel.allBranches.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    val context = LocalContext.current
    val isAdmin = currentUser?.role == "Super Admin"
    val branchId = currentUser?.branch_id ?: "B001"

    // Filter by branch
    val scopedSales = remember(sales, isAdmin, branchId, selectedBranchFilter) {
        if (!isAdmin) sales.filter { it.branch_id == branchId }
        else if (selectedBranchFilter == "ALL") sales
        else sales.filter { it.branch_id == selectedBranchFilter }
    }

    val scopedCollections = remember(collections, scopedSales) {
        scopedCollectionsForSales(collections, scopedSales)
    }

    val scopedExpenses = remember(expenses, isAdmin, branchId, selectedBranchFilter) {
        if (!isAdmin) expenses.filter { it.branch_id == branchId }
        else if (selectedBranchFilter == "ALL") expenses
        else expenses.filter { it.branch_id == selectedBranchFilter }
    }

    // Filter by period
    val filteredSales = remember(scopedSales, period) {
        filterByPeriod(scopedSales, period) { it.created_at }
    }

    val filteredCollections = remember(scopedCollections, period) {
        filterByPeriod(scopedCollections, period) { it.created_at }
    }

    val filteredExpenses = remember(scopedExpenses, period) {
        filterByPeriod(scopedExpenses, period) { it.created_at }
    }

    // Metric aggregates
    val totalSalesAmount = remember(filteredSales) { filteredSales.sumOf { it.grand_total } }
    val totalCollected = remember(filteredCollections) { filteredCollections.sumOf { it.amount } }
    val totalExp = remember(filteredExpenses) { filteredExpenses.sumOf { it.amount } }
    val netCashFlow = totalCollected - totalExp
    val cashSalesCount = remember(filteredSales) { filteredSales.count { it.sale_type == "CASH" } }
    val installmentSalesCount = remember(filteredSales) { filteredSales.count { it.sale_type == "INSTALLMENT" } }

    val dueCustomers = remember(customers) { customers.filter { it.due_balance > 0.01 }.sortedByDescending { it.due_balance } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 30.dp)
    ) {
        // Filter Controls Card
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
                            text = "📊 Business Analytics & Reports",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )

                        IconButton(
                            onClick = {
                                val reportText = buildString {
                                    appendLine("=== ALAINA'S MART REPORT (${period}) ===")
                                    appendLine("Sales: ${Formatters.money(totalSalesAmount)} (${filteredSales.size} invoices)")
                                    appendLine("Collections: ${Formatters.money(totalCollected)}")
                                    appendLine("Expenses: ${Formatters.money(totalExp)}")
                                    appendLine("Net Cash Flow: ${Formatters.money(netCashFlow)}")
                                    appendLine("Total Outstanding Due: ${Formatters.money(dueCustomers.sumOf { it.due_balance })}")
                                }
                                DocumentUtils.shareText(context, reportText, "Share Business Report")
                            }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share Report", tint = GoldPrimary)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Period Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "TODAY" to "Today",
                            "LAST_7_DAYS" to "Last 7 Days",
                            "THIS_MONTH" to "This Month",
                            "ALL" to "All Time"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = period == key,
                                onClick = { period = key },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }
        }

        // Summary KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReportCard("Total Sales", Formatters.money(totalSalesAmount), "${filteredSales.size} Invoices", GoldPrimary, Modifier.weight(1f))
                    ReportCard("Total Collected", Formatters.money(totalCollected), "${filteredCollections.size} Receipts", SuccessGreen, Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReportCard("Total Expenses", Formatters.money(totalExp), "${filteredExpenses.size} Vouchers", DangerRed, Modifier.weight(1f))
                    ReportCard("Net Cash Flow", Formatters.money(netCashFlow), if (netCashFlow >= 0) "Profitable" else "Deficit", if (netCashFlow >= 0) SuccessGreen else DangerRed, Modifier.weight(1f))
                }
            }
        }

        // Sales Breakdown Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Sales Type Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = DarkSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("💵 Cash Sales", color = TextSecondary, fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                                Text("$cashSalesCount Invoices", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                                Text(Formatters.money(filteredSales.filter { it.sale_type == "CASH" }.sumOf { it.grand_total }), color = GoldPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Surface(
                            color = DarkSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("📅 Installment Sales", color = TextSecondary, fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                                Text("$installmentSalesCount Invoices", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                                Text(Formatters.money(filteredSales.filter { it.sale_type == "INSTALLMENT" }.sumOf { it.grand_total }), color = WarningOrange, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Customers with Outstanding Dues & Follow-up Actions
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (dueCustomers.isNotEmpty()) Color(0xFF6B2B1B) else DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "⚠️ Outstanding Due Customers (${dueCustomers.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DangerRed
                            )
                            Text(
                                text = "Total Due: ${Formatters.money(dueCustomers.sumOf { it.due_balance })}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    if (dueCustomers.isEmpty()) {
                        Text("No outstanding customer dues! 🎉", color = SuccessGreen, fontSize = 13.sp)
                    } else {
                        dueCustomers.take(15).forEach { customer ->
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
                                        Text(customer.name, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 14.sp)
                                        Text("Phone: ${customer.phone} • Account: ${customer.account_no}", color = TextSecondary, fontSize = 12.sp)
                                        Text("Due: ${Formatters.money(customer.due_balance)}", fontWeight = FontWeight.Bold, color = DangerRed, fontSize = 13.sp)
                                    }

                                    Row {
                                        // Call Button
                                        IconButton(
                                            onClick = {
                                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${customer.phone}"))
                                                context.startActivity(intent)
                                            }
                                        ) {
                                            Icon(Icons.Default.Phone, contentDescription = "Call Customer", tint = SuccessGreen)
                                        }

                                        // Share SMS Reminder
                                        IconButton(
                                            onClick = {
                                                val msg = "Dear ${customer.name}, your outstanding due at Alaina's Mart is ${Formatters.money(customer.due_balance)}. Please visit our showroom to settle. Thank you!"
                                                DocumentUtils.shareText(context, msg, "Send Payment Reminder")
                                            }
                                        ) {
                                            Icon(Icons.Default.Message, contentDescription = "Send Reminder", tint = GoldPrimary)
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

@Composable
fun ReportCard(
    title: String,
    amount: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Text(amount, fontWeight = FontWeight.Black, fontSize = 18.sp, color = color)
            Text(subtitle, color = TextTertiary, fontSize = 11.sp)
        }
    }
}

private fun scopedCollectionsForSales(collections: List<CollectionEntity>, sales: List<SaleEntity>): List<CollectionEntity> {
    val saleIds = sales.map { it.sale_id }.toSet()
    return collections.filter { saleIds.contains(it.sale_id) }
}

private fun <T> filterByPeriod(items: List<T>, period: String, dateSelector: (T) -> String): List<T> {
    val now = Date()
    val sdfDay = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val sdfMonth = SimpleDateFormat("yyyy-MM", Locale.US)

    val todayStr = sdfDay.format(now)
    val thisMonthStr = sdfMonth.format(now)

    return when (period) {
        "TODAY" -> items.filter { dateSelector(it).startsWith(todayStr) }
        "THIS_MONTH" -> items.filter { dateSelector(it).startsWith(thisMonthStr) }
        "LAST_7_DAYS" -> {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }
            val weekAgoStr = sdfDay.format(cal.time)
            items.filter { dateSelector(it) >= weekAgoStr }
        }
        else -> items
    }
}
