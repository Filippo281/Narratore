package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NarratologyContentPart2
import com.example.data.local.LabProgressState
import com.example.model.NarratorType
import com.example.ui.components.LabSectionTopBar
import com.example.ui.components.NarratorPillTag
import com.example.ui.components.StoryPassageCard
import com.example.ui.components.icon
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GoldStarBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg

@Composable
fun Section3DetectiveScreen(
    progress: LabProgressState,
    onRecordAnswer: (caseId: Int, correct: Boolean) -> Unit,
    onResetCases: () -> Unit,
    onBack: () -> Unit
) {
    val allCases = NarratologyContentPart2.detectiveCases
    var difficultyFilter by remember { mutableIntStateOf(0) } // 0 = Tutti, 1, 2, 3
    val visibleCases = remember(difficultyFilter) {
        if (difficultyFilter == 0) allCases else allCases.filter { it.difficulty == difficultyFilter }
    }
    var currentIndex by remember(difficultyFilter) { mutableIntStateOf(0) }
    val sessionAnswers = remember { mutableStateMapOf<Int, NarratorType>() }

    val activeCase = visibleCases[currentIndex.coerceIn(0, visibleCases.lastIndex)]
    val chosenAnswer = sessionAnswers[activeCase.id]
    val isAnswered = chosenAnswer != null
    val isCorrect = chosenAnswer == activeCase.correctType

    Scaffold(
        topBar = {
            LabSectionTopBar(
                title = "Sezione 3 • Detective",
                subtitle = "${progress.detectiveCorrectCount * 10} pt • ${progress.detectiveSolved.size}/15 risolti",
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 880.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // BANNER & DIFFICULTY FILTER
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = R.drawable.img_detective_clues_1797521722076),
                                contentDescription = "Detective della narrazione con lente d'ingrandimento",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(125.dp)
                                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                            )
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Caso ${currentIndex + 1} di ${visibleCases.size}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Punteggio: ${progress.detectiveCorrectCount * 10} / 150 pt",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFFB45309)
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (currentIndex + 1f) / visibleCases.size.toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val filters = listOf(0 to "Tutti (15)", 1 to "Base", 2 to "Intermedio", 3 to "Esperto")
                                    items(filters.size) { i ->
                                        val (lvl, label) = filters[i]
                                        FilterChip(
                                            selected = difficultyFilter == lvl,
                                            onClick = { difficultyFilter = lvl },
                                            label = { Text(label) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // CASE METADATA & PASSAGE (WITH CLUE HIGHLIGHTING AFTER ANSWER!)
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val diffLabel = when (activeCase.difficulty) {
                            1 -> "Livello Base"
                            2 -> "Livello Intermedio"
                            else -> "Livello Esperto"
                        }
                        Surface(
                            color = GoldStarBg,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = diffLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF78350F),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = activeCase.topic,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                item {
                    StoryPassageCard(
                        title = "CASO #${activeCase.id} • ${activeCase.title}",
                        text = activeCase.passage,
                        highlightClues = if (isAnswered) activeCase.clues else emptyList(),
                        accentColor = if (isAnswered) activeCase.correctType.accentColor else MaterialTheme.colorScheme.primary
                    )
                }

                // 5 NARRATOR OPTIONS
                item {
                    Text(
                        text = "Chi sta raccontando questa storia? (+10 pt)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NarratorType.entries.forEach { option ->
                            val isSelectedOption = chosenAnswer == option
                            val isRightOption = option == activeCase.correctType
                            val cardColor = when {
                                !isAnswered -> MaterialTheme.colorScheme.surface
                                isSelectedOption && isRightOption -> SuccessGreenBg
                                isSelectedOption && !isRightOption -> ErrorRedBg
                                isRightOption -> SuccessGreenBg.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                            }
                            val borderColor = when {
                                !isAnswered -> option.accentColor.copy(alpha = 0.35f)
                                isRightOption -> SuccessGreen
                                isSelectedOption -> ErrorRed
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            }
                            Surface(
                                onClick = {
                                    if (!isAnswered) {
                                        sessionAnswers[activeCase.id] = option
                                        onRecordAnswer(activeCase.id, option == activeCase.correctType)
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = cardColor,
                                border = BorderStroke(1.5.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("detective_option_${option.name}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = option.icon(),
                                        contentDescription = null,
                                        tint = option.accentColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = option.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = option.degreeBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isAnswered && isRightOption) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Risposta corretta",
                                            tint = SuccessGreen
                                        )
                                    } else if (isAnswered && isSelectedOption) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Risposta errata",
                                            tint = ErrorRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // FEEDBACK & HIGHLIGHTED CLUES EXPLANATION
                if (isAnswered) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCorrect) SuccessGreenBg else ErrorRedBg
                            ),
                            border = BorderStroke(1.5.dp, if (isCorrect) SuccessGreen else ErrorRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (isCorrect) "Ottimo fiuto! +10 punti" else "Indizio sfuggito!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isCorrect) SuccessGreen else ErrorRed
                                    )
                                    NarratorPillTag(type = activeCase.correctType)
                                }
                                Text(
                                    text = activeCase.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    color = Color(0xFFFEF08A),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = null,
                                            tint = Color(0xFF854D0E),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Indizi evidenziati nel brano: ${activeCase.clues.joinToString(" • ")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF422006),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // NAVIGATION CONTROLS
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = { if (currentIndex > 0) currentIndex-- },
                            enabled = currentIndex > 0,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Caso precedente")
                        }
                        Button(
                            onClick = {
                                if (currentIndex < visibleCases.lastIndex) {
                                    currentIndex++
                                } else {
                                    sessionAnswers.clear()
                                    currentIndex = 0
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("detective_next_button")
                        ) {
                            Text(
                                if (currentIndex < visibleCases.lastIndex) "Prossimo caso"
                                else "Rigioca questi casi"
                            )
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = {
                            sessionAnswers.clear()
                            currentIndex = 0
                            onResetCases()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Azzera i 15 casi e riparti")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
