package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NarratologyContentPart1
import com.example.data.local.LabProgressState
import com.example.model.NarratorType
import com.example.ui.components.LabSectionTopBar
import com.example.ui.components.NarratorCameraDiagram
import com.example.ui.components.StoryPassageCard
import com.example.ui.components.icon
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg

@Composable
fun Section1LearnScreen(
    progress: LabProgressState,
    onMarkLearned: (NarratorType) -> Unit,
    onBack: () -> Unit
) {
    val lessons = NarratologyContentPart1.narratorLessons
    var selectedIdx by remember { mutableIntStateOf(0) }
    val selectedOptionByLesson = remember { mutableStateMapOf<Int, Int>() }
    val currentLesson = lessons[selectedIdx]
    val chosenOption = selectedOptionByLesson[selectedIdx]

    Scaffold(
        topBar = {
            LabSectionTopBar(
                title = "Sezione 1 • I Narratori",
                subtitle = "${progress.learnedNarrators.size}/5 schede completate",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // AUTHOR VS NARRATOR + DEGREE CALLOUT
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Regola d'oro: Autore ≠ Narratore",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = NarratologyContentPart1.AUTHOR_VS_NARRATOR_NOTE,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = NarratologyContentPart1.DEGREE_EXPLANATION_SUMMARY,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // 5 NARRATOR CHIPS
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(lessons) { idx, lesson ->
                            val isSelected = idx == selectedIdx
                            val isDone = lesson.type.name in progress.learnedNarrators
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedIdx = idx },
                                label = { Text(lesson.type.shortTitle) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isDone) Icons.Default.CheckCircle else lesson.type.icon(),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = lesson.type.accentColor,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("lesson_tab_${lesson.type.name}")
                            )
                        }
                    }
                }

                // CAMERA METAPHOR DIAGRAM
                item {
                    NarratorCameraDiagram(type = currentLesson.type)
                }

                // DEFINITION & FEATURES
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, currentLesson.type.accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = currentLesson.type.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = currentLesson.type.accentColor
                            )
                            Text(
                                text = currentLesson.definition,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Surface(
                                color = currentLesson.type.containerColor,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = currentLesson.degreeExplanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Text(
                                text = "Caratteristiche principali",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            currentLesson.features.forEach { feat ->
                                Text(
                                    text = "• $feat",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                // ORIGINAL EXAMPLE STORY
                item {
                    StoryPassageCard(
                        title = "ESEMPIO NARRATIVO • ${currentLesson.exampleTitle}",
                        text = currentLesson.exampleStory,
                        accentColor = currentLesson.type.accentColor
                    )
                }

                // VISUAL CUE
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Come riconoscerlo a colpo d'occhio",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = currentLesson.visualCue,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // CHECK QUESTION
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Quiz,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Domanda di controllo (+20 XP)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = currentLesson.checkQuestion,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            currentLesson.checkOptions.forEachIndexed { optIdx, optText ->
                                val isPicked = chosenOption == optIdx
                                val isCorrect = optIdx == currentLesson.correctOptionIndex
                                val bgColor = when {
                                    chosenOption == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    isPicked && isCorrect -> SuccessGreenBg
                                    isPicked && !isCorrect -> ErrorRedBg
                                    isCorrect -> SuccessGreenBg.copy(alpha = 0.55f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                }
                                Surface(
                                    onClick = {
                                        selectedOptionByLesson[selectedIdx] = optIdx
                                        if (optIdx == currentLesson.correctOptionIndex) {
                                            onMarkLearned(currentLesson.type)
                                        }
                                    },
                                    color = bgColor,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (isPicked) currentLesson.type.accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("lesson_check_option_$optIdx")
                                ) {
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }

                            if (chosenOption != null) {
                                val right = chosenOption == currentLesson.correctOptionIndex
                                Surface(
                                    color = if (right) SuccessGreenBg else ErrorRedBg,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (right) {
                                            "Corretto! ${currentLesson.checkExplanation}"
                                        } else {
                                            "Quasi! Riprova leggendo bene: ${currentLesson.checkExplanation}"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (right) SuccessGreen else ErrorRed,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // PREV / NEXT BUTTONS
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = { if (selectedIdx > 0) selectedIdx-- },
                            enabled = selectedIdx > 0,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Precedente")
                        }
                        Button(
                            onClick = {
                                if (selectedIdx < lessons.lastIndex) selectedIdx++ else onBack()
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(if (selectedIdx < lessons.lastIndex) "Prossimo narratore" else "Torna alla Home")
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
