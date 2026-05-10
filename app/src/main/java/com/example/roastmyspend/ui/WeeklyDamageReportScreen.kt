package com.example.roastmyspend.ui

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.roastmyspend.model.DamageReport
import com.example.roastmyspend.ui.theme.RoastMySpendTheme
import com.example.roastmyspend.weeklyreport.WeeklyDamageReportViewModel
import com.example.roastmyspend.weeklyreport.WeeklyReportUiState

@Composable
fun WeeklyDamageReportScreen(
    onBack: () -> Unit,
    viewModel: WeeklyDamageReportViewModel = viewModel()
) {
    val context = LocalContext.current
    var hasLoaded by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        if (!hasLoaded) {
            viewModel.loadWeeklyReport(context)
            hasLoaded = true
        }
        onDispose { }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF121212) // Dark background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("← Back", color = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Weekly Damage Report",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            when (val state = viewModel.uiState) {
                is WeeklyReportUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFFBB86FC))
                    }
                }
                is WeeklyReportUiState.Success -> {
                    DamageReportContent(state.report)
                }
                is WeeklyReportUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.message,
                            color = Color.Red,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is WeeklyReportUiState.NoData -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "No transactions found for this week",
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Scan some SMS transactions first to see your report!",
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DamageReportContent(report: DamageReport) {
    val context = LocalContext.current
    var showSharePreview by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
        ) {
            Column(
                modifier = Modifier.padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "💸 Total Damage",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "₹${String.format("%.0f", report.totalSpending)}",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color(0xFFBB86FC),
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = report.damageLevel.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFF2C94C),
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${report.shareHeadline}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "📊 Category Breakdown",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                report.categoryTotals.forEach { (category, amount) ->
                    val percentage = report.categoryPercentages[category] ?: 0.0
                    Column(modifier = Modifier.padding(vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${String.format("%.1f", percentage)}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                            Text(
                                text = "${String.format("%.0f", percentage)}%",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFFBB86FC),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .background(Color(0xFF2A2A2A), RoundedCornerShape(12.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((percentage / 100).toFloat().coerceIn(0f, 1f))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFFBB86FC), Color(0xFF7C3AED))
                                        ),
                                        RoundedCornerShape(12.dp)
                                    )
                            )
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🏆 Top Category",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = report.topCategory,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFBB86FC),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "👑 Top Merchant",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = report.topMerchant,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFBB86FC),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🎭 Your Financial Personality",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = report.personalityTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFFFD700),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "🔥 The Roast",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                report.roastLines.forEach { roastLine ->
                    Text(
                        text = "• $roastLine",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFFF6B6B),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }

        if (showSharePreview) {
            ShareCardPreview(report)
        }

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Share this report",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Button(
            onClick = { shareReport(context, report) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBB86FC))
        ) {
            Text(
                text = "Share Weekly Damage Report 💀",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Debug button to save to gallery
        Button(
            onClick = { saveShareCardToGallery(context, report) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
        ) {
            Text(
                text = "Save Share Card to Gallery 🖼️",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        TextButton(
            onClick = { showSharePreview = !showSharePreview },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (showSharePreview) "Hide Share Card Preview" else "Preview Share Card",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFBB86FC),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ShareCardPreview(report: DamageReport) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2830))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "RoastMySpend Weekly Wrap",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFFBB86FC),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = report.damageLevel,
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFFFF6B6B),
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = report.shareHeadline,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Top Habit: ${report.topCategory}",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )
            Text(
                text = "Biggest Villain: ${report.topMerchant}",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = report.personalityTitle,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFFFD700),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            report.roastLines.take(2).forEach { roastLine ->
                Text(
                    text = "• $roastLine",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFFF6B6B),
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}





private fun shareReport(context: Context, report: DamageReport) {
    try {
        Log.d("RoastDebug", "Share button clicked")

        val bitmap = createPolishedShareCardBitmap(report)
        Log.d("RoastDebug", "Bitmap created: ${bitmap.width}x${bitmap.height}")

        val imageUri = saveBitmapToCache(context, bitmap)
        Log.d("RoastDebug", "FileProvider URI created: $imageUri")

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        Log.d("RoastDebug", "Share intent created with type: ${sendIntent.type}")

        val packageManager = context.packageManager
        val resolvedActivity = sendIntent.resolveActivity(packageManager)

        if (resolvedActivity == null) {
            Log.e("RoastDebug", "No app can handle share intent")
            Toast.makeText(context, "No apps available to share images", Toast.LENGTH_LONG).show()
            return
        }

        Log.d("RoastDebug", "Resolved activity: ${resolvedActivity.packageName}")

        // Create chooser with title
        val chooser = Intent.createChooser(sendIntent, "Share Weekly Damage Report 💀")
        Log.d("RoastDebug", "Share chooser created, launching...")

        // Launch the share chooser
        context.startActivity(chooser)
        Log.d("RoastDebug", "Share chooser launched successfully")

    } catch (e: Exception) {
        Log.e("RoastDebug", "Exception in shareReport: ${e.message}", e)
        Toast.makeText(context, "Share failed: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

private fun createShareCardBitmap(report: DamageReport): Bitmap {
    try {
        Log.d("RoastDebug", "Creating share card bitmap manually")

        val width = 1080
        val height = 1600

        // Create bitmap and canvas
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw dark gradient background with more premium colors
        val backgroundPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(
                    0xFF0D0D0D.toInt(), // Deep black
                    0xFF1A1A1A.toInt(), // Dark gray
                    0xFF2D2D2D.toInt(), // Medium dark
                    0xFF1A1A1A.toInt()  // Back to dark gray
                ),
                floatArrayOf(0f, 0.3f, 0.7f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)

        // Add a subtle inner glow effect
        val glowPaint = Paint().apply {
            color = 0x33BB86FC.toInt() // Semi-transparent purple
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }
        val glowRect = RectF(40f, 40f, width - 40f, height - 40f)
        canvas.drawRoundRect(glowRect, 40f, 40f, glowPaint)

        // Setup text paints
        val titlePaint = Paint().apply {
            color = 0xFFBB86FC.toInt()
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val damageLevelPaint = Paint().apply {
            color = 0xFFFF6B6B.toInt()
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val personalityPaint = Paint().apply {
            color = 0xFFFFD700.toInt()
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val bodyPaint = Paint().apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        val grayPaint = Paint().apply {
            color = 0xFF888888.toInt()
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        val roastPaint = Paint().apply {
            color = 0xFFFF6B6B.toInt()
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        // Draw content
        var yPosition = 120f

        // Title with emoji
        canvas.drawText("🔥 RoastMySpend Weekly Wrap 🔥", 60f, yPosition, titlePaint)
        yPosition += 100f

        // Damage level with skull emoji
        canvas.drawText("💀 ${report.damageLevel.uppercase()} 💀", 60f, yPosition, damageLevelPaint)
        yPosition += 90f

        // Personality title with crown
        canvas.drawText("👑 ${report.personalityTitle} 👑", 60f, yPosition, personalityPaint)
        yPosition += 100f

        // Top habit with fire emoji
        canvas.drawText("🔥 Top Habit: ${report.topCategory}", 60f, yPosition, bodyPaint)
        yPosition += 60f

        // Biggest villain with devil emoji
        canvas.drawText("😈 Biggest Villain: ${report.topMerchant}", 60f, yPosition, bodyPaint)
        yPosition += 100f

        // Roast lines with bullet points
        report.roastLines.take(2).forEach { roastLine ->
            canvas.drawText("💥 $roastLine", 60f, yPosition, roastPaint)
            yPosition += 70f
        }

        // Add footer text
        yPosition += 50f
        val footerPaint = Paint().apply {
            color = 0xFF666666.toInt()
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            isAntiAlias = true
        }
        canvas.drawText("#RoastMySpend #MoneyMatters", 60f, yPosition, footerPaint)

        // Add premium border with gradient
        val borderPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), 0f,
                intArrayOf(0xFFBB86FC.toInt(), 0xFFFF6B6B.toInt(), 0xFFFFD700.toInt()),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
            style = Paint.Style.STROKE
            strokeWidth = 6f
            isAntiAlias = true
        }
        val borderRect = RectF(30f, 30f, width - 30f, height - 30f)
        canvas.drawRoundRect(borderRect, 48f, 48f, borderPaint)

        Log.d("RoastDebug", "Share card bitmap created manually: ${bitmap.width}x${bitmap.height}")
        return bitmap

    } catch (e: Exception) {
        Log.e("RoastDebug", "Error creating share card bitmap manually: ${e.message}", e)
        throw e
    }
}

private fun createPolishedShareCardBitmap(report: DamageReport): Bitmap {
    try {
        val width = 1080
        val height = 1600
        Log.d("RoastDebug", "Creating polished share card bitmap: ${width}x$height")

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val backgroundPaint = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                height.toFloat(),
                intArrayOf(
                    0xFF07070B.toInt(),
                    0xFF15111F.toInt(),
                    0xFF21162A.toInt(),
                    0xFF0B0B10.toInt()
                ),
                floatArrayOf(0f, 0.34f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)

        val topGlowPaint = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                width.toFloat(),
                620f,
                intArrayOf(0x55BB86FC, 0x33FF6B6B, 0x00000000),
                floatArrayOf(0f, 0.42f, 1f),
                Shader.TileMode.CLAMP
            )
            isAntiAlias = true
        }
        canvas.drawOval(RectF(-260f, -220f, width + 220f, 700f), topGlowPaint)

        val titlePaint = Paint().apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 58f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val eyebrowPaint = Paint().apply {
            color = 0xFFB8A7FF.toInt()
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val personalityPaint = Paint().apply {
            color = 0xFFFFD166.toInt()
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val labelPaint = Paint().apply {
            color = 0xFFB7B3C7.toInt()
            textSize = 25f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val valuePaint = Paint().apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val badgeTextPaint = Paint().apply {
            color = 0xFF120B16.toInt()
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val roastPaint = Paint().apply {
            color = 0xFFFFF4F4.toInt()
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val footerPaint = Paint().apply {
            color = 0xFFE8E4F2.toInt()
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val panelPaint = Paint().apply {
            color = 0xCC17131F.toInt()
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val panelStrokePaint = Paint().apply {
            color = 0x33FFFFFF
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }
        val badgePaint = Paint().apply {
            shader = LinearGradient(
                250f,
                590f,
                width - 250f,
                666f,
                intArrayOf(0xFFFFD166.toInt(), 0xFFFF6B6B.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
            isAntiAlias = true
        }

        val vignettePaint = Paint().apply {
            color = 0x66000000
            style = Paint.Style.STROKE
            strokeWidth = 58f
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(28f, 28f, width - 28f, height - 28f), 54f, 54f, vignettePaint)

        canvas.drawText("WEEKLY DAMAGE REPORT \uD83D\uDC80", width / 2f, 155f, titlePaint)
        canvas.drawText("YOUR FINANCIAL PERSONALITY", width / 2f, 255f, eyebrowPaint)

        val personalityPanel = RectF(78f, 292f, width - 78f, 548f)
        canvas.drawRoundRect(personalityPanel, 34f, 34f, panelPaint)
        canvas.drawRoundRect(personalityPanel, 34f, 34f, panelStrokePaint)
        drawWrappedCenteredText(
            canvas = canvas,
            text = report.personalityTitle,
            centerX = width / 2f,
            baselineY = 392f,
            paint = personalityPaint,
            maxWidth = personalityPanel.width() - 96f,
            lineGap = 8f
        )

        val badgeRect = RectF(250f, 590f, width - 250f, 666f)
        canvas.drawRoundRect(badgeRect, 38f, 38f, badgePaint)
        canvas.drawText(
            "${report.damageLevel.uppercase()} DAMAGE",
            width / 2f,
            badgeRect.centerY() + 10f,
            badgeTextPaint
        )

        drawInfoCard(
            canvas = canvas,
            rect = RectF(78f, 720f, 506f, 930f),
            label = "TOP CATEGORY",
            value = report.topCategory,
            panelPaint = panelPaint,
            strokePaint = panelStrokePaint,
            labelPaint = labelPaint,
            valuePaint = valuePaint
        )
        drawInfoCard(
            canvas = canvas,
            rect = RectF(574f, 720f, width - 78f, 930f),
            label = "TOP MERCHANT",
            value = report.topMerchant,
            panelPaint = panelPaint,
            strokePaint = panelStrokePaint,
            labelPaint = labelPaint,
            valuePaint = valuePaint
        )

        val roastPanel = RectF(78f, 990f, width - 78f, 1354f)
        canvas.drawRoundRect(roastPanel, 34f, 34f, panelPaint)
        canvas.drawRoundRect(roastPanel, 34f, 34f, panelStrokePaint)
        canvas.drawText("THE ROAST", roastPanel.left + 42f, roastPanel.top + 64f, labelPaint)

        var roastY = roastPanel.top + 124f
        report.roastLines.take(2).forEachIndexed { index, roastLine ->
            roastY = drawWrappedText(
                canvas = canvas,
                text = "${index + 1}. $roastLine",
                x = roastPanel.left + 42f,
                baselineY = roastY,
                paint = roastPaint,
                maxWidth = roastPanel.width() - 84f,
                lineGap = 8f
            ) + 34f
        }

        canvas.drawText("RoastMySpend", width / 2f, 1476f, footerPaint)

        val borderPaint = Paint().apply {
            shader = LinearGradient(
                0f,
                0f,
                width.toFloat(),
                0f,
                intArrayOf(0xFFBB86FC.toInt(), 0xFFFF6B6B.toInt(), 0xFFFFD166.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
            style = Paint.Style.STROKE
            strokeWidth = 5f
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(30f, 30f, width - 30f, height - 30f), 48f, 48f, borderPaint)

        Log.d("RoastDebug", "Polished share card bitmap created: ${bitmap.width}x${bitmap.height}")
        return bitmap
    } catch (e: Exception) {
        Log.e("RoastDebug", "Error creating polished share card bitmap: ${e.message}", e)
        throw e
    }
}

private fun drawInfoCard(
    canvas: Canvas,
    rect: RectF,
    label: String,
    value: String,
    panelPaint: Paint,
    strokePaint: Paint,
    labelPaint: Paint,
    valuePaint: Paint
) {
    canvas.drawRoundRect(rect, 30f, 30f, panelPaint)
    canvas.drawRoundRect(rect, 30f, 30f, strokePaint)
    canvas.drawText(label, rect.left + 30f, rect.top + 52f, labelPaint)
    drawWrappedText(
        canvas = canvas,
        text = value,
        x = rect.left + 30f,
        baselineY = rect.top + 112f,
        paint = valuePaint,
        maxWidth = rect.width() - 60f,
        lineGap = 8f
    )
}

private fun drawWrappedText(
    canvas: Canvas,
    text: String,
    x: Float,
    baselineY: Float,
    paint: Paint,
    maxWidth: Float,
    lineGap: Float
): Float {
    val lines = wrapText(text, paint, maxWidth)
    var y = baselineY
    lines.forEach { line ->
        canvas.drawText(line, x, y, paint)
        y += paint.textSize + lineGap
    }
    return y - paint.textSize - lineGap
}

private fun drawWrappedCenteredText(
    canvas: Canvas,
    text: String,
    centerX: Float,
    baselineY: Float,
    paint: Paint,
    maxWidth: Float,
    lineGap: Float
): Float {
    val originalAlign = paint.textAlign
    paint.textAlign = Paint.Align.CENTER
    val lines = wrapText(text, paint, maxWidth)
    var y = baselineY
    lines.forEach { line ->
        canvas.drawText(line, centerX, y, paint)
        y += paint.textSize + lineGap
    }
    paint.textAlign = originalAlign
    return y - paint.textSize - lineGap
}

private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
    val words = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    if (words.isEmpty()) return emptyList()

    val lines = mutableListOf<String>()
    var line = ""
    words.forEach { word ->
        val candidate = if (line.isEmpty()) word else "$line $word"
        if (paint.measureText(candidate) <= maxWidth) {
            line = candidate
        } else {
            if (line.isNotEmpty()) lines.add(line)
            line = word
        }
    }
    if (line.isNotEmpty()) lines.add(line)
    return lines
}

private fun saveBitmapToCache(context: Context, bitmap: Bitmap): Uri {
    try {
        Log.d("RoastDebug", "Saving bitmap to cache")

        val cacheDir = File(context.cacheDir, "share_images").apply {
            mkdirs()
            Log.d("RoastDebug", "Cache directory created/verified: $absolutePath")
        }

        val file = File(cacheDir, "weekly_damage_report_${System.currentTimeMillis()}.png")
        Log.d("RoastDebug", "Target file: ${file.absolutePath}")

        FileOutputStream(file).use { outputStream ->
            val success = bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            if (!success) {
                throw Exception("Bitmap compression failed")
            }
            Log.d("RoastDebug", "Bitmap compressed and saved successfully")
        }

        val fileSize = file.length()
        Log.d("RoastDebug", "File size: $fileSize bytes")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        Log.d("RoastDebug", "FileProvider URI created: $uri")

        return uri

    } catch (e: Exception) {
        Log.e("RoastDebug", "Error saving bitmap to cache: ${e.message}", e)
        Toast.makeText(context, "Save failed: ${e.message}", Toast.LENGTH_LONG).show()
        throw e
    }
}

private fun saveShareCardToGallery(context: Context, report: DamageReport) {
    var imageUri: Uri? = null
    try {
        Log.d("RoastDebug", "Save to gallery button clicked")
        Toast.makeText(context, "Saving to gallery...", Toast.LENGTH_SHORT).show()

        val bitmap = createPolishedShareCardBitmap(report)
        Log.d("RoastDebug", "Bitmap created for gallery: ${bitmap.width}x${bitmap.height}")

        val fileName = "roastmyspend_report_${System.currentTimeMillis()}.png"
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/RoastMySpend")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: throw IllegalStateException("MediaStore insert returned null")

        Log.d("RoastDebug", "MediaStore image URI created: $imageUri")

        resolver.openOutputStream(imageUri)?.use { outputStream ->
            val success = bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            if (!success) {
                throw IllegalStateException("Bitmap compression failed")
            }
        } ?: throw IllegalStateException("Unable to open MediaStore output stream")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val publishedValues = ContentValues().apply {
                put(MediaStore.Images.Media.IS_PENDING, 0)
            }
            resolver.update(imageUri, publishedValues, null, null)
        }

        Log.d("RoastDebug", "Saved public MediaStore URI: $imageUri")
        Toast.makeText(context, "Saved to Gallery", Toast.LENGTH_SHORT).show()

    } catch (e: Exception) {
        Log.e("RoastDebug", "Error saving to gallery: ${e.message}", e)
        imageUri?.let { uri ->
            context.contentResolver.delete(uri, null, null)
            Log.d("RoastDebug", "Deleted failed MediaStore item: $uri")
        }
        Toast.makeText(context, "Gallery save failed: ${e.message}", Toast.LENGTH_LONG).show()
    }
}



private fun getSpendingLevel(amount: Double): String {
    return when {
        amount >= 50000 -> "Dangerous"
        amount >= 25000 -> "High"
        amount >= 10000 -> "Medium"
        amount >= 5000 -> "Low"
        else -> "Minimal"
    }
}
