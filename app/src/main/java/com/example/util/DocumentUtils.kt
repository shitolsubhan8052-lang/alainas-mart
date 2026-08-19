package com.example.util

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.model.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object Formatters {
    private val bdtFormat = NumberFormat.getNumberInstance(Locale("en", "BD")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    fun money(amount: Double): String {
        return "৳ " + bdtFormat.format(amount)
    }

    fun formatDateTime(iso: String): String {
        return try {
            val input = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val output = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
            val date = input.parse(iso.take(19)) ?: return iso
            output.format(date)
        } catch (e: Exception) {
            iso.take(16).replace("T", " ")
        }
    }

    fun formatDateOnly(iso: String): String {
        return try {
            val input = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val output = SimpleDateFormat("dd MMM yyyy", Locale.US)
            val date = input.parse(iso.take(10)) ?: return iso
            output.format(date)
        } catch (e: Exception) {
            iso.take(10)
        }
    }
}

object DocumentUtils {

    fun generateSaleInvoiceHtml(
        sale: SaleEntity,
        items: List<SaleItemEntity>,
        customer: CustomerEntity?,
        branch: BranchEntity?
    ): String {
        val rows = items.mapIndexed { idx, item ->
            """
            <tr>
                <td>${idx + 1}</td>
                <td><strong>${item.product_name}</strong><br><small style="color:#666">${item.product_code}</small></td>
                <td style="text-align:center">${item.quantity}</td>
                <td style="text-align:right">${Formatters.money(item.unit_price)}</td>
                <td style="text-align:right">${Formatters.money(item.discount)}</td>
                <td style="text-align:right"><strong>${Formatters.money(item.line_total)}</strong></td>
            </tr>
            """.trimIndent()
        }.joinToString("")

        return """
        <!DOCTYPE html>
        <html>
        <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <style>
            body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; margin: 0; padding: 20px; color: #111; background: #fff; }
            .header { border-bottom: 2px solid #b88a18; padding-bottom: 12px; margin-bottom: 16px; display: flex; justify-content: space-between; }
            .logo { font-size: 22px; font-weight: 900; color: #111; }
            .tagline { font-size: 11px; color: #666; }
            .title { text-align: right; }
            .title h2 { margin: 0; font-size: 18px; color: #b88a18; }
            .info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-bottom: 16px; font-size: 13px; }
            .box { border: 1px solid #ddd; border-radius: 8px; padding: 10px; background: #fafafa; }
            table { width: 100%; border-collapse: collapse; margin-top: 14px; font-size: 13px; }
            th { background: #f4f4f6; text-align: left; padding: 8px; border-bottom: 2px solid #ddd; }
            td { padding: 8px; border-bottom: 1px solid #eee; }
            .totals { width: 60%; margin-left: auto; margin-top: 14px; font-size: 13px; }
            .totals td { border: none; padding: 4px 8px; }
            .grand-total { font-size: 16px; font-weight: bold; border-top: 2px solid #111 !important; color: #111; }
            .due-row { color: #d32f2f; font-weight: bold; }
            .footer { margin-top: 30px; border-top: 1px solid #eee; padding-top: 12px; text-align: center; font-size: 11px; color: #777; }
            .stamp { display: inline-block; padding: 4px 8px; border: 1px solid #49c878; color: #155724; background: #d4edda; border-radius: 4px; font-weight: bold; font-size: 12px; }
            .stamp.due { border-color: #f5c6cb; color: #721c24; background: #f8d7da; }
        </style>
        </head>
        <body>
            <div class="header">
                <div>
                    <div class="logo">ALAINA'S MART</div>
                    <div class="tagline">${branch?.branch_name ?: "Branch"}<br>${branch?.address ?: "Dhaka, Bangladesh"}<br>Phone: ${branch?.phone ?: "+880 1711-000001"}</div>
                </div>
                <div class="title">
                    <h2>${if (sale.sale_type == "INSTALLMENT") "INSTALLMENT INVOICE" else "CASH INVOICE"}</h2>
                    <div>Invoice: <strong>${sale.invoice_no}</strong></div>
                    <div>Account: <strong>${sale.account_no}</strong></div>
                    <div>Date: ${Formatters.formatDateTime(sale.created_at)}</div>
                    <div style="margin-top: 6px;"><span class="stamp ${if (sale.status == "DUE") "due" else ""}">${sale.status}</span></div>
                </div>
            </div>

            <div class="info-grid">
                <div class="box">
                    <strong>Customer Details:</strong><br>
                    Name: ${customer?.name ?: sale.customer_name}<br>
                    Phone: ${customer?.phone ?: sale.customer_phone}<br>
                    Account No: ${customer?.account_no ?: sale.account_no}<br>
                    Address: ${customer?.address ?: "—"}
                </div>
                <div class="box">
                    <strong>Sale & Executive Details:</strong><br>
                    Type: ${sale.sale_type}<br>
                    ${if (sale.installment_plan.isNotBlank()) "Plan: " + sale.installment_plan + "<br>" else ""}
                    Branch: ${branch?.branch_name ?: sale.branch_id}<br>
                    Executive: ${sale.created_by}
                </div>
            </div>

            <table>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Product Description</th>
                        <th style="text-align:center">Qty</th>
                        <th style="text-align:right">Price</th>
                        <th style="text-align:right">Disc</th>
                        <th style="text-align:right">Total</th>
                    </tr>
                </thead>
                <tbody>
                    $rows
                </tbody>
            </table>

            <table class="totals">
                <tr><td>Subtotal</td><td style="text-align:right">${Formatters.money(sale.subtotal)}</td></tr>
                ${if (sale.discount > 0) "<tr><td>Special Discount</td><td style=\"text-align:right\">-" + Formatters.money(sale.discount) + "</td></tr>" else ""}
                <tr class="grand-total"><td>Grand Total</td><td style="text-align:right">${Formatters.money(sale.grand_total)}</td></tr>
                <tr><td>Paid Amount</td><td style="text-align:right">${Formatters.money(sale.paid_amount)}</td></tr>
                <tr class="due-row"><td>Remaining Due</td><td style="text-align:right">${Formatters.money(sale.due_amount)}</td></tr>
            </table>

            <div class="footer">
                Thank you for shopping at Alaina's Mart!<br>
                For any warranty inquiries, please preserve this invoice copy.
            </div>
        </body>
        </html>
        """.trimIndent()
    }

    fun generateCollectionReceiptHtml(
        collection: CollectionEntity,
        sale: SaleEntity?,
        customer: CustomerEntity?,
        branch: BranchEntity?
    ): String {
        return """
        <!DOCTYPE html>
        <html>
        <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <style>
            body { font-family: sans-serif; margin: 0; padding: 20px; color: #111; }
            .header { border-bottom: 2px solid #b88a18; padding-bottom: 12px; margin-bottom: 16px; }
            .receipt-box { border: 1px solid #ccc; border-radius: 8px; padding: 16px; background: #fff; }
            .title { color: #b88a18; font-size: 18px; font-weight: bold; margin-bottom: 12px; }
            .row { display: flex; justify-content: space-between; padding: 6px 0; border-bottom: 1px solid #f0f0f0; }
            .amount-box { background: #f0f9eb; border: 1px solid #c2e7b0; padding: 12px; border-radius: 8px; text-align: center; margin: 16px 0; }
            .amount { font-size: 22px; font-weight: bold; color: #2e7d32; }
            .footer { margin-top: 24px; text-align: center; font-size: 11px; color: #777; }
        </style>
        </head>
        <body>
            <div class="header">
                <h2>ALAINA'S MART</h2>
                <small>${branch?.branch_name ?: "Branch"}</small>
            </div>
            <div class="receipt-box">
                <div class="title">MONEY RECEIPT - ${collection.receipt_no}</div>
                <div class="row"><span>Date:</span><strong>${Formatters.formatDateTime(collection.created_at)}</strong></div>
                <div class="row"><span>Customer:</span><strong>${customer?.name ?: collection.customer_name}</strong></div>
                <div class="row"><span>Phone:</span><strong>${customer?.phone ?: collection.phone}</strong></div>
                <div class="row"><span>Account No:</span><strong>${customer?.account_no ?: "—"}</strong></div>
                <div class="row"><span>Invoice Ref:</span><strong>${sale?.invoice_no ?: collection.sale_id}</strong></div>
                <div class="row"><span>Payment Method:</span><strong>${collection.payment_method}</strong></div>
                ${if (collection.note.isNotBlank()) "<div class=\"row\"><span>Note:</span><strong>" + collection.note + "</strong></div>" else ""}
                
                <div class="amount-box">
                    <div>Collected Amount</div>
                    <div class="amount">${Formatters.money(collection.amount)}</div>
                </div>

                ${if (sale != null) """
                <div class="row"><span>Sale Grand Total:</span><strong>${Formatters.money(sale.grand_total)}</strong></div>
                <div class="row"><span>Total Paid To Date:</span><strong>${Formatters.money(sale.paid_amount)}</strong></div>
                <div class="row"><span style="color:#d32f2f">Remaining Due:</span><strong style="color:#d32f2f">${Formatters.money(sale.due_amount)}</strong></div>
                """ else ""}

                <div class="row" style="margin-top: 14px;"><span>Collected By:</span><strong>${collection.collected_by}</strong></div>
            </div>
            <div class="footer">Computer generated receipt • Alaina's Mart ERP</div>
        </body>
        </html>
        """.trimIndent()
    }

    fun printHtml(context: Context, html: String, jobName: String) {
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                val printAdapter = webView.createPrintDocumentAdapter(jobName)
                printManager?.print(jobName, printAdapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    fun shareText(context: Context, text: String, title: String = "Share Invoice") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }
}
