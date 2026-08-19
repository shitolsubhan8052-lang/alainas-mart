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
fun CashbookScreen(viewModel: ErpViewModel) {
    var showDepositDialog by remember { mutableStateOf(false) }
    var showRejectDialog by remember { mutableStateOf<CashbookDepositEntity?>(null) }
    var rejectReason by remember { mutableStateOf("") }

    val allEntries by viewModel.allCashbookEntries.collectAsState()
    val allDeposits by viewModel.allCashbookDeposits.collectAsState()
    val branches by viewModel.allBranches.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    val isAdmin = currentUser?.role == "Super Admin"
    val branchId = currentUser?.branch_id ?: "B001"

    // Branch filter for admin
    var selectedBranch by remember { mutableStateOf("ALL") }

    val filteredEntries = remember(allEntries, selectedBranch, branchId, isAdmin) {
        if (!isAdmin) allEntries.filter { it.branch_id == branchId }
        else if (selectedBranch == "ALL") allEntries
        else allEntries.filter { it.branch_id == selectedBranch }
    }

    val filteredDeposits = remember(allDeposits, selectedBranch, branchId, isAdmin) {
        if (!isAdmin) allDeposits.filter { it.branch_id == branchId }
        else if (selectedBranch == "ALL") allDeposits
        else allDeposits.filter { it.branch_id == selectedBranch }
    }

    // Calculations
    val totalReceived = remember(filteredEntries) { filteredEntries.sumOf { it.amount } }
    val approvedDeposits = remember(filteredDeposits) { filteredDeposits.filter { it.status == "APPROVED" }.sumOf { it.amount } }
    val awaitingDeposits = remember(filteredDeposits) { filteredDeposits.filter { it.status == "AWAITING_APPROVAL" }.sumOf { it.amount } }
    val pendingCash = (totalReceived - approvedDeposits - awaitingDeposits).coerceAtLeast(0.0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 30.dp)
    ) {
        // Cashbook Header & KPI Summary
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
                                text = "💰 Cashbook Ledger",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldPrimary
                            )
                            Text(
                                text = "Physical branch cash collection, company bank deposits & verification",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        if (!isAdmin) {
                            Button(
                                onClick = { showDepositDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114))
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Deposit Money", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // 4 Stat Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CashStatBox("Total Received", totalReceived, SuccessGreen, Modifier.weight(1f))
                        CashStatBox("Pending Deposit", pendingCash, WarningOrange, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CashStatBox("Awaiting Approval", awaitingDeposits, InfoBlue, Modifier.weight(1f))
                        CashStatBox("Paid / Approved", approvedDeposits, GoldPrimary, Modifier.weight(1f))
                    }
                }
            }
        }

        // Company Deposits History
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Company Deposit Submissions (${filteredDeposits.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(10.dp))

                    if (filteredDeposits.isEmpty()) {
                        Text("No company deposits recorded yet.", color = TextTertiary, fontSize = 13.sp)
                    } else {
                        filteredDeposits.forEach { dep ->
                            Surface(
                                color = DarkSurfaceElevated,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "${Formatters.money(dep.amount)} • ${dep.payment_method}",
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                                fontSize = 15.sp
                                            )
                                            Text(
                                                text = "Branch: ${dep.branch_id} • Manager: ${dep.manager_name}",
                                                color = TextSecondary,
                                                fontSize = 12.sp
                                            )
                                            if (dep.transaction_ref.isNotBlank()) {
                                                Text(
                                                    text = "Ref: ${dep.transaction_ref}",
                                                    color = TextTertiary,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }

                                        Surface(
                                            color = when (dep.status) {
                                                "APPROVED" -> SuccessContainer
                                                "REJECTED" -> DangerContainer
                                                else -> WarningContainer
                                            },
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = if (dep.status == "APPROVED") "PAID" else dep.status.replace("_", " "),
                                                color = when (dep.status) {
                                                    "APPROVED" -> SuccessGreen
                                                    "REJECTED" -> DangerRed
                                                    else -> WarningOrange
                                                },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    if (dep.rejection_reason.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Rejection note: ${dep.rejection_reason}",
                                            color = DangerRed,
                                            fontSize = 11.sp
                                        )
                                    }

                                    // Admin Approval Buttons
                                    if (isAdmin && dep.status == "AWAITING_APPROVAL") {
                                        Spacer(Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            OutlinedButton(
                                                onClick = { showRejectDialog = dep },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Reject")
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Button(
                                                onClick = { viewModel.approveCashbookDeposit(dep) },
                                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color(0xFF111114)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Approve / Mark Paid")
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

        // Money Received Ledger
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Received Cash Transactions (${filteredEntries.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(10.dp))

                    if (filteredEntries.isEmpty()) {
                        Text("No cash transactions logged.", color = TextTertiary, fontSize = 13.sp)
                    } else {
                        filteredEntries.take(30).forEach { entry ->
                            Surface(
                                color = DarkSurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("${entry.source_type} • ${entry.source_ref}", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                                        Text("By: ${entry.created_by} • ${Formatters.formatDateTime(entry.created_at)}", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Text(Formatters.money(entry.amount), fontWeight = FontWeight.Black, color = SuccessGreen, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal: Submit Company Deposit Dialog
    if (showDepositDialog) {
        var depAmount by remember { mutableStateOf(if (pendingCash > 0) String.format(java.util.Locale.US, "%.2f", pendingCash) else "") }
        var depMethod by remember { mutableStateOf("Cash") }
        var depRef by remember { mutableStateOf("") }
        var depNote by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showDepositDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Submit Company Deposit",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Text(
                        text = "Available cash pending deposit: ${Formatters.money(pendingCash)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = depAmount,
                        onValueChange = { depAmount = it },
                        label = { Text("Deposit Amount (৳) *") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    var methodExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = methodExpanded,
                        onExpandedChange = { methodExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = depMethod,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Payment Method") },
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
                            listOf("Cash", "Mobile Banking", "Bank").forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m, color = TextPrimary) },
                                    onClick = {
                                        depMethod = m
                                        methodExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (depMethod != "Cash") {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = depRef,
                            onValueChange = { depRef = it },
                            label = { Text("Transaction / Reference No *") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = depNote,
                        onValueChange = { depNote = it },
                        label = { Text("Optional Note") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { showDepositDialog = false }, modifier = Modifier.weight(1f)) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                val amount = depAmount.toDoubleOrNull() ?: return@Button
                                viewModel.submitCashbookDeposit(amount, depMethod, depRef, "", depNote)
                                showDepositDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114)),
                            enabled = (depAmount.toDoubleOrNull() ?: 0.0) > 0.0
                        ) {
                            Text("Submit", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Modal: Reject Deposit
    showRejectDialog?.let { dep ->
        Dialog(onDismissRequest = { showRejectDialog = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Reject Deposit Submission", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DangerRed)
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
                                viewModel.rejectCashbookDeposit(dep, rejectReason)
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

@Composable
fun CashStatBox(
    title: String,
    amount: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DarkSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 11.sp, color = TextSecondary, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Text(Formatters.money(amount), fontWeight = FontWeight.Black, fontSize = 15.sp, color = color, maxLines = 1)
        }
    }
}
