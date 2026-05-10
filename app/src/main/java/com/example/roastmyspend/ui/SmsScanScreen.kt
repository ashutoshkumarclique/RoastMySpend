package com.example.roastmyspend.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.roastmyspend.sms.SmsScanUiState
import com.example.roastmyspend.sms.SmsScanViewModel
import android.content.pm.PackageManager
import android.util.Log

@Composable
fun SmsScanScreen(
    onBack: () -> Unit,
    viewModel: SmsScanViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    val context = LocalContext.current

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d("RoastDebug", "READ_SMS permission granted")
            viewModel.scanSmsTransactions(context)
        } else {
            Log.d("RoastDebug", "READ_SMS permission denied")
            // Check if we should show rationale or it's permanently denied
            if (androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(
                    context as android.app.Activity,
                    Manifest.permission.READ_SMS
                )
            ) {
                viewModel.setPermissionDenied()
            } else {
                viewModel.setPermissionPermanentlyDenied()
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SMS Transactions",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "Scan your transactional messages and review parsed spend entries.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Button(
                onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED) {
                        viewModel.scanSmsTransactions(context)
                    } else {
                        Log.d("RoastDebug", "READ_SMS permission requested")
                        permissionLauncher.launch(Manifest.permission.READ_SMS)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Scan SMS Transactions")
            }

            TextButton(onClick = onBack) {
                Text(text = "Back")
            }

            Spacer(modifier = Modifier.height(24.dp))

            when (uiState) {
                SmsScanUiState.Idle -> {
                    Text(
                        text = "Tap the button to scan SMS transactions. This is a privacy-friendly demo.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                SmsScanUiState.Loading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Scanning SMS...",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                SmsScanUiState.PermissionDenied -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "SMS permission is needed to scan transactions.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(8.dp)
                        )
                        Text(
                            text = "Please grant permission when prompted.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(8.dp)
                        )
                        OutlinedButton(
                            onClick = {
                                Log.d("RoastDebug", "READ_SMS permission requested again")
                                permissionLauncher.launch(Manifest.permission.READ_SMS)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Request Permission Again")
                        }
                    }
                }
                SmsScanUiState.PermissionPermanentlyDenied -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "SMS permission was denied.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(8.dp)
                        )
                        Text(
                            text = "To scan SMS transactions, please enable the permission in app settings.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(8.dp)
                        )
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Open App Settings")
                        }
                    }
                }
                is SmsScanUiState.Success -> {
                    if (uiState.stats.cleanedTransactions.isNotEmpty()) {
                        Text(
                            text = "Final Cleaned Transactions",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "Merchant • Amount • Reference",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        uiState.stats.cleanedTransactions.forEach { transaction ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Merchant: ${transaction.merchant}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Amount: ${transaction.amount}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Reference: ${transaction.transactionId ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Text(
                        text = "Scanned: ${uiState.stats.scannedCount} | Parsed: ${uiState.stats.parsedCount} | Rejected: ${uiState.stats.rejectedCount}",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    if (uiState.acceptedTransactions.isEmpty() && uiState.reviewNeededTransactions.isEmpty()) {
                        Text(
                            text = "No transactional SMS were detected.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    uiState.acceptedTransactions.forEach { transaction ->
                        TransactionCard(transaction = transaction)
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    if (uiState.reviewNeededTransactions.isNotEmpty()) {
                        Text(
                            text = "Review Needed",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                        Text(
                            text = "These transactions are lower confidence and should be reviewed before accepting.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        uiState.reviewNeededTransactions.forEach { transaction ->
                            TransactionCard(transaction = transaction)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
                is SmsScanUiState.Error -> {
                    Text(
                        text = uiState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}
