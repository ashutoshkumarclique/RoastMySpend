package com.example.roastmyspend.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.roastmyspend.ocr.OcrUiState
import com.example.roastmyspend.ocr.OcrViewModel

@Composable
fun OcrScreen(
    viewModel: OcrViewModel,
    onPickImageClick: () -> Unit,
) {
    val uiState = viewModel.uiState
    val scrollState = rememberScrollState()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onPickImageClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Select image from gallery")
            }

            Spacer(modifier = Modifier.height(20.dp))

            when (uiState) {
                OcrUiState.Idle -> {
                    Text(
                        text = "Tap the button to choose an image. The app will read any text it finds.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                OcrUiState.Loading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Scanning image...",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                is OcrUiState.Success -> {
                    Text(
                        text = "Extracted text:",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = uiState.text,
                            modifier = Modifier
                                .padding(12.dp)
                        )
                    }

                    Text(
                        text = "Parsed transactions:",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (uiState.transactions.isEmpty()) {
                        Text(
                            text = "No transactions were detected in the OCR text.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(8.dp)
                        )
                    } else {
                        uiState.transactions.forEach { transaction ->
                            TransactionCard(transaction = transaction)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
                is OcrUiState.Error -> {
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

