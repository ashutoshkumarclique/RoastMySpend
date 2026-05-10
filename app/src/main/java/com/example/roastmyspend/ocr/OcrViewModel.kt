package com.example.roastmyspend.ocr

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.example.roastmyspend.model.Transaction
import com.example.roastmyspend.parser.TransactionParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

sealed interface OcrUiState {
    object Idle : OcrUiState
    object Loading : OcrUiState
    data class Success(val text: String, val transactions: List<Transaction>) : OcrUiState
    data class Error(val message: String) : OcrUiState
}

class OcrViewModel : ViewModel() {
    var uiState: OcrUiState by mutableStateOf(OcrUiState.Idle)
        private set

    fun onImageSelected(imageUri: Uri, context: Context) {
        Log.d("RoastDebug", "Image selected: $imageUri")
        uiState = OcrUiState.Loading
        Log.d("RoastDebug", "OCR started")

        viewModelScope.launch {
            try {
                val text = withContext(Dispatchers.IO) {
                    recognizeTextFromImage(context, imageUri)
                }

                Log.d("RoastDebug", "OCR success: ${text.take(200)}")
                uiState = if (text.isBlank()) {
                    OcrUiState.Success("No text was found in the selected image.", emptyList())
                } else {
                    val transactions = TransactionParser.parse(text)
                    OcrUiState.Success(text, transactions)
                }
            } catch (error: Exception) {
                Log.d("RoastDebug", "OCR failure", error)
                uiState = OcrUiState.Error("Could not read text: ${error.message}")
            }
        }
    }

    private suspend fun recognizeTextFromImage(context: Context, imageUri: Uri): String {
        val image = InputImage.fromFilePath(context, imageUri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        return suspendCancellableCoroutine { continuation ->
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val resultText = visionText.text
                    continuation.resume(resultText)
                }
                .addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }
        }
    }
}
