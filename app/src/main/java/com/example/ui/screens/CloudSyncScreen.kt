package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.AppsScriptService
import com.example.ui.theme.*
import com.example.viewmodel.ErpViewModel

@Composable
fun CloudSyncScreen(viewModel: ErpViewModel) {
    val isCloudConnected by viewModel.isCloudConnected.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val syncMessage by viewModel.syncMessage.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 30.dp)
    ) {
        // Status Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isCloudConnected == true) SuccessGreen else DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(if (isCloudConnected == true) SuccessGreen else WarningOrange)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isCloudConnected == true) "Cloud Connected" else "Cloud Sync Ready",
                                fontWeight = FontWeight.Bold,
                                color = if (isCloudConnected == true) SuccessGreen else WarningOrange,
                                fontSize = 16.sp
                            )
                        }

                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = GoldPrimary,
                                strokeWidth = 2.dp
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "Google Apps Script Deployment URL:",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        color = DarkSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = AppsScriptService.DEPLOYMENT_URL,
                            color = GoldLight,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp),
                            maxLines = 3
                        )
                    }

                    if (syncMessage.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = syncMessage,
                            color = if (isCloudConnected == true) SuccessGreen else WarningOrange,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.checkCloudStatus() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Test Ping")
                        }

                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AppsScriptService.DEPLOYMENT_URL))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color(0xFF111114))
                        ) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open Web ERP", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Architecture Features
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "⚡ Hybrid Android Architecture",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                    Spacer(Modifier.height(10.dp))

                    FeatureItem("100% Offline Capable", "All sales, collections, expenses, and customers work in sub-millisecond local SQLite database without network lag.")
                    FeatureItem("Google Apps Script Cloud Bridge", "Transactions automatically sync with the owner's Google Sheets backend.")
                    FeatureItem("Multi-Branch Management", "Super Admin can oversee all retail shops, approve stock requests, and verify company deposits.")
                    FeatureItem("Mobile Printing & Sharing", "Instant Android Print Manager integration for 58mm/80mm thermal receipt printers and WhatsApp/SMS invoice sharing.")
                }
            }
        }
    }
}

@Composable
private fun FeatureItem(title: String, description: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
        }
        Text(description, color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(start = 24.dp))
    }
}
