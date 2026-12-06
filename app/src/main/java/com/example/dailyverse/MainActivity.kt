package com.example.dailyverse

import android.content.Intent
import android.os.Bundle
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
    val today = remember { Calendar.getInstance() }
    val dateLabel = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(today.time)
    }
    val initialIndex = remember {
        today.get(Calendar.DAY_OF_YEAR) % sampleVerses.size
    }

    var currentIndex by remember { mutableIntStateOf(initialIndex) }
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

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    currentIndex = (currentIndex + 1) % sampleVerses.size
                }
            ) {
                Text("Next Verse")
            }

            Button(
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
