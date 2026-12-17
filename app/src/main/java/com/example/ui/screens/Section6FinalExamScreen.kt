package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NarratologyContentPart2
import com.example.data.local.LabProgressState
import com.example.ui.components.LabSectionTopBar
import com.example.ui.components.StoryPassageCard
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GoldStarBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Section6FinalExamScreen(
    progress: LabProgressState,
    onCompleteExam: (percent: Int) -> Unit,
    onBack: () -> Unit
) {
    val questions = NarratologyContentPart2.finalExamQuestions
    var currentIdx by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<Int, Int>() }
    var submitted by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            LabSectionTopBar(
                title = "Sezione 6 • Sfida Finale",
                subtitle = if (submitted) "Risultato finale" else "Domanda ${currentIdx + 1} di ${questions.size}",
                xp = progress.xp,
                onBack = onBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (!submitted) {
                val q = questions[currentIdx]
                val picked = answers[q.id]

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 880.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "${q.kind.label} • ${q.topic}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                Text(
                                    text = "${answers.size}/${questions.size} risposte",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (currentIdx + 1f) / questions.size.toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                    }

                    item {
                        Text(
                            text = "${currentIdx + 1}. ${q.prompt}",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    if (!q.passage.isNullOrBlank()) {
                        item {
                            StoryPassageCard(
                                text = q.passage,
                                accentColor = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            q.options.forEachIndexed { idx, opt ->
                                val isSelected = picked == idx
                                Surface(
                                    onClick = { answers[q.id] = idx },
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .testTag("exam_option_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = ('A' + idx).toString(),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = { if (currentIdx > 0) currentIdx-- },
                                enabled = currentIdx > 0,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Indietro")
                            }
                            if (currentIdx < questions.lastIndex) {
                                Button(
                                    onClick = { currentIdx++ },
                                    enabled = picked != null,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("exam_next_button")
                                ) {
                                    Text("Avanti")
                                }
                            } else {
                                Button(
                                    onClick = {
                                        val correctCount = questions.count { answers[it.id] == it.correctIndex }
                                        val pct = (correctCount * 100) / questions.size
                                        submitted = true
                                        onCompleteExam(pct)
                                    },
                                    enabled = answers.size == questions.size,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("exam_submit_button")
                                ) {
                                    Text("Consegna verifica")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            } else {
                // FINAL REPORT
                val correctList = questions.filter { answers[it.id] == it.correctIndex }
                val wrongList = questions.filter { answers[it.id] != it.correctIndex }
                val score = correctList.size
                val percent = (score * 100) / questions.size

                val (ratingLabel, ratingMessage, ratingColor) = when {
                    percent >= 90 -> Triple(
                        "Detective della narrazione esperto",
                        "Straordinario! Distingui con precisione ogni tipo di narratore e individui subito gli errori di punto di vista.",
                        SuccessGreen
                    )
                    percent >= 75 -> Triple(
                        "Ottimo osservatore",
                        "Bravissimo! Padroneggi quasi tutti gli strumenti del narratore: ripassa solo gli ultimi dettagli indicati qui sotto.",
                        MaterialTheme.colorScheme.primary
                    )
                    percent >= 60 -> Triple(
                        "Buon apprendista",
                        "Buona base! Riguarda la Cabina dei Narratori e allenati ancora un po' con i casi Detective.",
                        Color(0xFFB45309)
                    )
                    else -> Triple(
                        "Occorre ancora allenarsi",
                        "Nessun problema: torna alla Sezione 1 e confronta le 5 telecamere nella Sezione 2, poi riprova la sfida!",
                        ErrorRed
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 880.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(2.dp, ratingColor.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = GoldStar,
                                    modifier = Modifier.size(52.dp)
                                )
                                Text(
                                    text = "$score / ${questions.size}  ($percent%)",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = ratingColor
                                )
                                Surface(
                                    color = ratingColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = ratingLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ratingColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                                Text(
                                    text = ratingMessage,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    // ACQUIRED TOPICS
                    if (correctList.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = SuccessGreenBg.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Argomenti acquisiti (${correctList.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SuccessGreen
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        correctList.map { it.topic }.distinct().forEach { topic ->
                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "✓ $topic",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = SuccessGreen,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // TOPICS TO REVIEW
                    if (wrongList.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = GoldStarBg.copy(alpha = 0.75f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Argomenti da ripassare (${wrongList.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFF92400E)
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        wrongList.map { it.topic }.distinct().forEach { topic ->
                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "• $topic",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color(0xFF92400E),
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // DETAILED CORRECTION
                    item {
                        Text(
                            text = "Revisione delle risposte",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    itemsIndexed(questions) { idx, q ->
                        val ok = answers[q.id] == q.correctIndex
                        Surface(
                            color = if (ok) SuccessGreenBg.copy(alpha = 0.5f) else ErrorRedBg.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (ok) SuccessGreen else ErrorRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (ok) Icons.Default.CheckCircle else Icons.Default.Close,
                                        contentDescription = null,
                                        tint = if (ok) SuccessGreen else ErrorRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Domanda ${idx + 1} • ${q.topic}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (ok) SuccessGreen else ErrorRed
                                    )
                                }
                                Text(
                                    text = "Risposta corretta: ${q.options[q.correctIndex]}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = q.explanation,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    answers.clear()
                                    currentIdx = 0
                                    submitted = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .testTag("exam_retry_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ripeti la verifica")
                            }
                            Button(
                                onClick = onBack,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                            ) {
                                Text("Torna alla Home")
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
