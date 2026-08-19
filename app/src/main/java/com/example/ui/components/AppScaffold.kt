package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BranchEntity
import com.example.model.UserEntity
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.ErpViewModel

data class NavItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(viewModel: ErpViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val isCloudConnected by viewModel.isCloudConnected.collectAsState()
    val allBranches by viewModel.allBranches.collectAsState()

    // Invoice & Collection Preview Dialogs
    val previewSaleState by viewModel.previewSale.collectAsState()
    val previewCollectionState by viewModel.previewCollection.collectAsState()
    val allCustomers by viewModel.allCustomers.collectAsState()
    val allSales by viewModel.allSales.collectAsState()

    val isAdmin = currentUser?.role == "Super Admin"
    val branch = allBranches.find { it.branch_id == currentUser?.branch_id }

    val navItems = remember(isAdmin) {
        if (isAdmin) {
            listOf(
                NavItem("dashboard", "Home", Icons.Default.Dashboard),
                NavItem("sales", "Sales", Icons.Default.ShoppingCart),
                NavItem("products", "Products", Icons.Default.Inventory2),
                NavItem("cashbook", "Cashbook", Icons.Default.AccountBalanceWallet),
                NavItem("reports", "Reports", Icons.Default.Assessment),
                NavItem("admin", "Console", Icons.Default.AdminPanelSettings)
            )
        } else {
            listOf(
                NavItem("dashboard", "Home", Icons.Default.Dashboard),
                NavItem("sales", "Sales", Icons.Default.ShoppingCart),
                NavItem("collections", "Collect", Icons.Default.AttachMoney),
                NavItem("products", "Stock", Icons.Default.Inventory2),
                NavItem("expenses", "Expense", Icons.Default.Payments),
                NavItem("cashbook", "Cashbook", Icons.Default.AccountBalanceWallet)
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(GoldPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("AM", color = Color(0xFF111114), fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Alaina's Mart",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldPrimary
                            )
                            Text(
                                text = if (isAdmin) "Owner Console" else (branch?.branch_name ?: currentUser?.branch_id ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                actions = {
                    // Cloud Status icon button
                    IconButton(
                        onClick = { viewModel.setTab("cloud") }
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(Icons.Default.CloudSync, contentDescription = "Cloud Status", tint = GoldLight)
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isCloudConnected == true) SuccessGreen else WarningOrange)
                            )
                        }
                    }

                    // Logout Button
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = DangerRed)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSurface,
                    titleContentColor = TextPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                contentColor = TextSecondary,
                tonalElevation = 8.dp
            ) {
                navItems.forEach { item ->
                    val selected = activeTab == item.id
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.setTab(item.id) },
                        icon = {
                            Icon(
                                item.icon,
                                contentDescription = item.label,
                                tint = if (selected) GoldPrimary else TextSecondary
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                color = if (selected) GoldPrimary else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = GoldContainer
                        )
                    )
                }
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                "dashboard" -> DashboardScreen(viewModel = viewModel)
                "sales" -> SalesScreen(viewModel = viewModel)
                "collections" -> CollectionsScreen(viewModel = viewModel)
                "products" -> ProductsScreen(viewModel = viewModel)
                "expenses" -> ExpensesScreen(viewModel = viewModel)
                "cashbook" -> CashbookScreen(viewModel = viewModel)
                "reports" -> ReportsScreen(viewModel = viewModel)
                "admin" -> AdminControlScreen(viewModel = viewModel)
                "cloud" -> CloudSyncScreen(viewModel = viewModel)
                else -> DashboardScreen(viewModel = viewModel)
            }
        }

        // Sale Invoice Preview Dialog
        previewSaleState?.let { (sale, items) ->
            val customer = allCustomers.find { it.account_no == sale.account_no || it.phone == sale.customer_phone }
            val saleBranch = allBranches.find { it.branch_id == sale.branch_id }
            InvoicePreviewDialog(
                sale = sale,
                items = items,
                customer = customer,
                branch = saleBranch,
                onDismiss = { viewModel.clearPreviewSale() }
            )
        }

        // Collection Receipt Preview Dialog
        previewCollectionState?.let { col ->
            val matchedSale = allSales.find { it.sale_id == col.sale_id }
            val customer = allCustomers.find { it.phone == col.phone }
            val colBranch = allBranches.find { it.branch_id == matchedSale?.branch_id }
            CollectionReceiptDialog(
                collection = col,
                sale = matchedSale,
                customer = customer,
                branch = colBranch,
                onDismiss = { viewModel.clearPreviewCollection() }
            )
        }
    }
}
