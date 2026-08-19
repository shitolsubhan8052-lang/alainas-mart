package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import com.example.util.Formatters
import com.example.viewmodel.ErpViewModel

@Composable
fun DashboardScreen(viewModel: ErpViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val products by viewModel.allProducts.collectAsState()
    val customers by viewModel.allCustomers.collectAsState()
    val sales by viewModel.allSales.collectAsState()
    val collections by viewModel.allCollections.collectAsState()
    val expenses by viewModel.allExpenses.collectAsState()
    val branches by viewModel.allBranches.collectAsState()
    val managers by viewModel.allManagers.collectAsState()
    val cashbookDeposits by viewModel.allCashbookDeposits.collectAsState()
    val cashbookEntries by viewModel.allCashbookEntries.collectAsState()

    val isAdmin = currentUser?.role == "Super Admin"
    val branchId = currentUser?.branch_id ?: "B001"

    // Filter data for manager if needed
    val activeSales = if (isAdmin) sales else sales.filter { it.branch_id == branchId }
    val activeCollections = if (isAdmin) collections else collections.filter { c -> activeSales.any { it.sale_id == c.sale_id } }
    val activeExpenses = if (isAdmin) expenses else expenses.filter { it.branch_id == branchId }

    val todaySales = activeSales.filter { it.created_at.take(10) == currentDayKey() }
    val todayCollections = activeCollections.filter { it.created_at.take(10) == currentDayKey() }
    val todayExpenses = activeExpenses.filter { it.created_at.take(10) == currentDayKey() }

    val monthSales = activeSales.filter { it.created_at.take(7) == currentMonthKey() }
    val monthCollections = activeCollections.filter { it.created_at.take(7) == currentMonthKey() }
    val monthExpenses = activeExpenses.filter { it.created_at.take(7) == currentMonthKey() }

    val totalDue = if (isAdmin) customers.sumOf { it.due_balance } else activeSales.sumOf { it.due_amount }

    val stockCostValue = products.sumOf { it.stock_quantity * it.cost_price }
    val stockSellValue = products.sumOf { it.stock_quantity * it.selling_price }
    val lowStockProducts = products.filter { it.stock_quantity <= it.min_stock }

    val totalCashReceived = cashbookEntries.filter { if (isAdmin) true else it.branch_id == branchId }.sumOf { it.amount }
    val approvedDeposits = cashbookDeposits.filter { (if (isAdmin) true else it.branch_id == branchId) && it.status == "APPROVED" }.sumOf { it.amount }
    val awaitingDeposits = cashbookDeposits.filter { (if (isAdmin) true else it.branch_id == branchId) && it.status == "AWAITING_APPROVAL" }.sumOf { it.amount }
    val pendingCash = (totalCashReceived - approvedDeposits - awaitingDeposits).coerceAtLeast(0.0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)
    ) {
        // Welcome Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isAdmin) "👑 Owner Console" else "🏪 Branch Dashboard",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                        Text(
                            text = currentUser?.full_name ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (isAdmin) "Business-wide Control • All Branches" else "Branch: ${branches.find { it.branch_id == branchId }?.branch_name ?: branchId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = currentUser?.role ?: "User",
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Quick Actions for Managers
        if (!isAdmin) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Quick Actions",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.setTab("sales") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114))
                            ) {
                                Text("+ New Sale", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            Button(
                                onClick = { viewModel.setTab("collections") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated, contentColor = TextPrimary)
                            ) {
                                Text("+ Collect", fontSize = 13.sp)
                            }

                            Button(
                                onClick = { viewModel.setTab("expenses") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated, contentColor = TextPrimary)
                            ) {
                                Text("+ Expense", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        // KPI Summary Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        title = if (isAdmin) "Active Shops" else "Products",
                        value = if (isAdmin) "${branches.count { it.is_active }}" else "${products.size}",
                        icon = Icons.Default.Storefront,
                        modifier = Modifier.weight(1f),
                        valueColor = GoldPrimary
                    )
                    KpiStatCard(
                        title = if (isAdmin) "Active Managers" else "Customers",
                        value = if (isAdmin) "${managers.count { it.is_active }}" else "${customers.size}",
                        icon = Icons.Default.People,
                        modifier = Modifier.weight(1f),
                        valueColor = TextPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        title = "Today's Sales",
                        value = Formatters.money(todaySales.sumOf { it.grand_total }),
                        icon = Icons.Default.Receipt,
                        modifier = Modifier.weight(1f),
                        valueColor = SuccessGreen
                    )
                    KpiStatCard(
                        title = "Today's Collection",
                        value = Formatters.money(todayCollections.sumOf { it.amount }),
                        icon = Icons.Default.AttachMoney,
                        modifier = Modifier.weight(1f),
                        valueColor = GoldPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        title = "Today's Expenses",
                        value = Formatters.money(todayExpenses.sumOf { it.amount }),
                        icon = Icons.Default.Payments,
                        modifier = Modifier.weight(1f),
                        valueColor = DangerRed
                    )
                    KpiStatCard(
                        title = "Total Customer Due",
                        value = Formatters.money(totalDue),
                        icon = Icons.Default.Warning,
                        modifier = Modifier.weight(1f),
                        valueColor = WarningOrange
                    )
                }
            }
        }

        // Monthly Performance Card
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
                            text = "This Month Performance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = currentMonthLabel(),
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldLight
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PerformanceMetric(
                            label = "Sales",
                            amount = monthSales.sumOf { it.grand_total },
                            modifier = Modifier.weight(1f)
                        )
                        PerformanceMetric(
                            label = "Collection",
                            amount = monthCollections.sumOf { it.amount },
                            modifier = Modifier.weight(1f)
                        )
                        PerformanceMetric(
                            label = "Expenses",
                            amount = monthExpenses.sumOf { it.amount },
                            modifier = Modifier.weight(1f)
                        )
                        PerformanceMetric(
                            label = "Net Margin",
                            amount = monthCollections.sumOf { it.amount } - monthExpenses.sumOf { it.amount },
                            modifier = Modifier.weight(1f),
                            highlight = true
                        )
                    }
                }
            }
        }

        // Cashbook & Stock Status
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "💰 Cashbook & Stock Valuation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CashStat(label = "Pending Deposit", amount = pendingCash, color = WarningOrange, modifier = Modifier.weight(1f))
                        CashStat(label = "Awaiting Approval", amount = awaitingDeposits, color = InfoBlue, modifier = Modifier.weight(1f))
                        CashStat(label = "Approved / Paid", amount = approvedDeposits, color = SuccessGreen, modifier = Modifier.weight(1f))
                    }

                    if (isAdmin) {
                        HorizontalDivider(color = DarkBorder, modifier = Modifier.padding(vertical = 12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Stock Cost Value:", color = TextSecondary, fontSize = 13.sp)
                            Text(Formatters.money(stockCostValue), fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Stock Selling Value:", color = TextSecondary, fontSize = 13.sp)
                            Text(Formatters.money(stockSellValue), fontWeight = FontWeight.Bold, color = GoldLight, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Potential Stock Margin:", color = TextSecondary, fontSize = 13.sp)
                            Text(Formatters.money(stockSellValue - stockCostValue), fontWeight = FontWeight.Bold, color = SuccessGreen, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Low Stock Alert
        if (lowStockProducts.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DangerContainer),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF6B2222))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = DangerRed)
                            Text(
                                text = "Low Stock Alert (${lowStockProducts.size} Items)",
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        lowStockProducts.take(4).forEach { p ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(p.name, color = TextPrimary, fontSize = 13.sp, maxLines = 1, modifier = Modifier.weight(1f))
                                Text(
                                    "${p.stock_quantity} ${p.unit} (Min: ${p.min_stock})",
                                    color = DangerRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KpiStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    valueColor: Color = TextPrimary
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Icon(icon, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = valueColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PerformanceMetric(
    label: String,
    amount: Double,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        color = if (highlight) GoldContainer else DarkSurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 11.sp, color = if (highlight) GoldPrimary else TextTertiary)
            Spacer(Modifier.height(4.dp))
            Text(
                Formatters.money(amount),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (highlight) GoldPrimary else TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CashStat(
    label: String,
    amount: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DarkSurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 11.sp, color = TextTertiary, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Text(Formatters.money(amount), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = color, maxLines = 1)
        }
    }
}

private fun currentDayKey(): String = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
private fun currentMonthKey(): String = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.US).format(java.util.Date())
private fun currentMonthLabel(): String = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.US).format(java.util.Date())
