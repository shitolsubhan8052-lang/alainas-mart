package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.*
import com.example.ui.theme.*
import com.example.util.DocumentUtils
import com.example.util.Formatters

@Composable
fun InvoicePreviewDialog(
    sale: SaleEntity,
    items: List<SaleItemEntity>,
    customer: CustomerEntity?,
    branch: BranchEntity?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f)
                .padding(8.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (sale.sale_type == "INSTALLMENT") "Installment Invoice" else "Cash Invoice",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                        Text(
                            text = "Invoice: ${sale.invoice_no}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                HorizontalDivider(color = DarkBorder, modifier = Modifier.padding(vertical = 10.dp))

                // Invoice Body Preview
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .background(Color(0xFF181820), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    // Business & Customer Info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "ALAINA'S MART",
                                fontWeight = FontWeight.Black,
                                color = GoldPrimary,
                                fontSize = 16.sp
                            )
                            Text(
                                text = branch?.branch_name ?: sale.branch_id,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = branch?.phone ?: "+880 1711-000001",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextTertiary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Surface(
                                color = if (sale.status == "PAID") SuccessContainer else DangerContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = sale.status,
                                    color = if (sale.status == "PAID") SuccessGreen else DangerRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = Formatters.formatDateTime(sale.created_at),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextTertiary
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Customer Card
                    Surface(
                        color = DarkSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Customer: ${customer?.name ?: sale.customer_name}",
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Phone: ${customer?.phone ?: sale.customer_phone}  |  Account: ${customer?.account_no ?: sale.account_no}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            if (!customer?.address.isNullOrBlank()) {
                                Text(
                                    text = "Address: ${customer?.address}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextTertiary
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Purchased Items
                    Text(
                        text = "Purchased Items",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(6.dp))

                    items.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${index + 1}. ${item.product_name}",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "${item.quantity} x ${Formatters.money(item.unit_price)}",
                                    color = TextTertiary,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = Formatters.money(item.line_total),
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                fontSize = 13.sp
                            )
                        }
                        HorizontalDivider(color = DarkBorderSubtle, modifier = Modifier.padding(vertical = 2.dp))
                    }

                    Spacer(Modifier.height(10.dp))

                    // Totals
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal", color = TextSecondary)
                        Text(Formatters.money(sale.subtotal), color = TextPrimary)
                    }
                    if (sale.discount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Discount", color = TextSecondary)
                            Text("-${Formatters.money(sale.discount)}", color = SuccessGreen)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Grand Total", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                        Text(Formatters.money(sale.grand_total), fontWeight = FontWeight.Black, color = GoldPrimary, fontSize = 16.sp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Paid Amount", color = TextSecondary)
                        Text(Formatters.money(sale.paid_amount), color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    if (sale.due_amount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Remaining Due", color = DangerRed, fontWeight = FontWeight.Bold)
                            Text(Formatters.money(sale.due_amount), color = DangerRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Actions: Print & Share
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val shareText = "Alaina's Mart Invoice: ${sale.invoice_no}\nCustomer: ${sale.customer_name}\nTotal: ${Formatters.money(sale.grand_total)}\nPaid: ${Formatters.money(sale.paid_amount)}\nDue: ${Formatters.money(sale.due_amount)}"
                            DocumentUtils.shareText(context, shareText, "Share Invoice ${sale.invoice_no}")
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }

                    Button(
                        onClick = {
                            val html = DocumentUtils.generateSaleInvoiceHtml(sale, items, customer, branch)
                            DocumentUtils.printHtml(context, html, "Invoice_${sale.invoice_no}")
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114))
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Print / PDF", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CollectionReceiptDialog(
    collection: CollectionEntity,
    sale: SaleEntity?,
    customer: CustomerEntity?,
    branch: BranchEntity?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Money Receipt",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                HorizontalDivider(color = DarkBorder, modifier = Modifier.padding(vertical = 10.dp))

                Surface(
                    color = SuccessContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Collected Amount",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SuccessGreen
                        )
                        Text(
                            text = Formatters.money(collection.amount),
                            fontWeight = FontWeight.Black,
                            fontSize = 26.sp,
                            color = SuccessGreen
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurfaceElevated, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Receipt No:", color = TextSecondary, fontSize = 13.sp)
                        Text(collection.receipt_no, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Customer:", color = TextSecondary, fontSize = 13.sp)
                        Text(customer?.name ?: collection.customer_name, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Phone:", color = TextSecondary, fontSize = 13.sp)
                        Text(customer?.phone ?: collection.phone, color = TextPrimary, fontSize = 13.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Payment Method:", color = TextSecondary, fontSize = 13.sp)
                        Text(collection.payment_method, fontWeight = FontWeight.SemiBold, color = GoldPrimary, fontSize = 13.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Date:", color = TextSecondary, fontSize = 13.sp)
                        Text(Formatters.formatDateTime(collection.created_at), color = TextTertiary, fontSize = 12.sp)
                    }
                    if (sale != null) {
                        HorizontalDivider(color = DarkBorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Remaining Due:", color = DangerRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(Formatters.money(sale.due_amount), color = DangerRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val text = "Alaina's Mart Collection Receipt: ${collection.receipt_no}\nCustomer: ${collection.customer_name}\nAmount: ${Formatters.money(collection.amount)}\nMethod: ${collection.payment_method}"
                            DocumentUtils.shareText(context, text, "Share Receipt")
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }

                    Button(
                        onClick = {
                            val html = DocumentUtils.generateCollectionReceiptHtml(collection, sale, customer, branch)
                            DocumentUtils.printHtml(context, html, "Receipt_${collection.receipt_no}")
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114))
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Print / PDF", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
