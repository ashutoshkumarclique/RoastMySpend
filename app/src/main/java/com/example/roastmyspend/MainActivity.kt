package com.example.roastmyspend

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import androidx.activity.viewModels
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.roastmyspend.ocr.OcrViewModel
import com.example.roastmyspend.ui.AppScreen
import com.example.roastmyspend.ui.OcrScreen
import com.example.roastmyspend.ui.SmsHomeScreen
import com.example.roastmyspend.ui.SmsScanScreen
import com.example.roastmyspend.ui.WeeklyDamageReportScreen
import com.example.roastmyspend.ui.theme.RoastMySpendTheme

class MainActivity : ComponentActivity() {
    private val ocrViewModel: OcrViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
            val launcher = rememberLauncherForActivityResult(
                contract = GetContent()
            ) { uri ->
                if  (uri != null) {
                    Log.d("MainActivity", "Image URI selected: $uri")
                    Toast.makeText(context, "Image selected", Toast.LENGTH_SHORT).show()
                    ocrViewModel.onImageSelected(uri, context)
                } else {
                    Log.d("MainActivity", "No image selected")
                    Toast.makeText(context, "No image selected", Toast.LENGTH_SHORT).show()
                }
            }

            RoastMySpendTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (currentScreen) {
                        AppScreen.Home -> SmsHomeScreen(
                            onScanClick = { currentScreen = AppScreen.SmsScan },
                            onImportScreenshotClick = { currentScreen = AppScreen.Ocr },
                            onWeeklyReportClick = { currentScreen = AppScreen.WeeklyDamageReport }
                        )
                        AppScreen.SmsScan -> SmsScanScreen(
                            onBack = { currentScreen = AppScreen.Home }
                        )
                        AppScreen.Ocr -> OcrScreen(
                            viewModel = ocrViewModel,
                            onPickImageClick = {
                                Log.d("RoastDebug", "Select image button clicked")
                                Toast.makeText(context, "Button clicked", Toast.LENGTH_SHORT).show()
                                launcher.launch("image/*")
                            }
                        )
                        AppScreen.WeeklyDamageReport -> WeeklyDamageReportScreen(
                            onBack = { currentScreen = AppScreen.Home }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true)
@Composable
fun OcrScreenPreview() {
    RoastMySpendTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            OcrScreen(
                viewModel = OcrViewModel(),
                onPickImageClick = {}
            )
        }
    }
}
