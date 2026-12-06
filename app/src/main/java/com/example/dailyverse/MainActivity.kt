package com.example.dailyverse

import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Bundle
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class DailyVerse(
    val text: String,
    val reference: String
)

private val sampleVerses = listOf(
    DailyVerse("Let your path be guided like a lamp lighting each step ahead.", "Psalm 119:105 (Paraphrase)"),
    DailyVerse("Stay steady and courageous; you never have to walk alone.", "Joshua 1:9 (Paraphrase)"),
    DailyVerse("Trust with your whole heart instead of leaning only on your own plans.", "Proverbs 3:5 (Paraphrase)"),
    DailyVerse("Peace beyond understanding can guard both your heart and mind.", "Philippians 4:7 (Paraphrase)"),
    DailyVerse("Start each morning knowing fresh mercy and grace meet you today.", "Lamentations 3:22-23 (Paraphrase)"),
    DailyVerse("Strength grows when you wait patiently and keep moving forward.", "Isaiah 40:31 (Paraphrase)"),
    DailyVerse("Let kindness and patience shape everything you do today.", "1 Corinthians 13:4 (Paraphrase)"),
    DailyVerse("Even in difficult seasons, hope anchors the soul.", "Hebrews 6:19 (Paraphrase)"),
    DailyVerse("Give thanks in every season and notice the good already around you.", "1 Thessalonians 5:18 (Paraphrase)"),
    DailyVerse("A gentle answer calms tension and brings clarity.", "Proverbs 15:1 (Paraphrase)"),
    DailyVerse("Do not let worry steal today's peace; focus on the step in front of you.", "Matthew 6:34 (Paraphrase)"),
    DailyVerse("Whatever you build today, put your whole heart into it.", "Colossians 3:23 (Paraphrase)")
)

fun applyVerseToLockScreen(context: Context, verse: DailyVerse) {
    val metrics = context.resources.displayMetrics
    val width = maxOf(metrics.widthPixels, 1080)
    val height = maxOf(metrics.heightPixels, 2400)

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val bgPaint = Paint().apply {
        shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            Color.parseColor("#0F172A"),
            Color.parseColor("#1E293B"),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    val horizontalPadding = (width * 0.12f).toInt()
    val textWidth = width - (horizontalPadding * 2)

    val versePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = width * 0.056f
        typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
    }

    val quoteText = "\"${verse.text}\""
    val staticLayout = StaticLayout.Builder
        .obtain(quoteText, 0, quoteText.length, versePaint, textWidth)
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setLineSpacing(12f, 1.15f)
        .build()

    val startY = (height * 0.52f) - (staticLayout.height / 2f)
    canvas.save()
    canvas.translate(horizontalPadding.toFloat(), startY)
    staticLayout.draw(canvas)
    canvas.restore()

    val refPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3B8")
        textSize = width * 0.038f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val refY = startY + staticLayout.height + (width * 0.08f)
    canvas.drawText("- ${verse.reference}", width / 2f, refY, refPaint)

    val wallpaperManager = WallpaperManager.getInstance(context)
    wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
    bitmap.recycle()
}

class DailyVerseWorker(
    appContext: Context,
    params: WorkerParameters
) : Worker(appContext, params) {
    override fun doWork(): Result {
        return try {
            val index = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % sampleVerses.size
            applyVerseToLockScreen(applicationContext, sampleVerses[index])
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val workRequest = PeriodicWorkRequestBuilder<DailyVerseWorker>(12, TimeUnit.HOURS).build()
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "daily_verse_lockscreen",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )

        setContent {
            val colors = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            MaterialTheme(colorScheme = colors) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DailyVerseScreen()
                }
            }
        }
    }
}

@Composable
fun DailyVerseScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val today = remember { Calendar.getInstance() }
    val dateLabel = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(today.time)
    }
    val initialIndex = remember {
        today.get(Calendar.DAY_OF_YEAR) % sampleVerses.size
    }

    var currentIndex by remember { mutableIntStateOf(initialIndex) }
    var statusMessage by remember { mutableStateOf("") }
    val verse = sampleVerses[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "DAILY VERSE",
            style = MaterialTheme.typography.labelLarge,
            letterSpacing = 2.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = dateLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "\"${verse.text}\"",
                    style = MaterialTheme.typography.headlineSmall,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    lineHeight = 32.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "- ${verse.reference}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                statusMessage = "Updating lock screen..."
                scope.launch {
                    val result = withContext(Dispatchers.IO) {
                        runCatching { applyVerseToLockScreen(context, verse) }
                    }
                    statusMessage = if (result.isSuccess) {
                        "Lock screen updated! Lock your phone to see it."
                    } else {
                        "Error: ${result.exceptionOrNull()?.message}"
                    }
                }
            }
        ) {
            Text("Set as Lock Screen")
        }

        if (statusMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    currentIndex = (currentIndex + 1) % sampleVerses.size
                    statusMessage = ""
                }
            ) {
                Text("Next Verse")
            }

            OutlinedButton(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "\"${verse.text}\" - ${verse.reference}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share verse"))
                }
            ) {
                Text("Share")
            }
        }
    }
}
