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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NarratologyContentPart2
import com.example.data.local.LabProgressState
import com.example.model.NarratorType
import com.example.ui.components.LabSectionTopBar
import com.example.ui.components.NarratorPillTag
import com.example.ui.components.StoryPassageCard
import com.example.ui.components.icon
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BonusMatchScreen(
    progress: LabProgressState,
    onScenarioSolved: (scenarioId: String) -> Unit,
    onBack: () -> Unit
) {
    val scenarios = NarratologyContentPart2.matchScenarios
    var scenarioIdx by remember { mutableIntStateOf(0) }
    val scenario = scenarios[scenarioIdx]

    var selectedLabel by remember(scenario.id) { mutableStateOf<NarratorType?>(null) }
    val assignedByExcerptId = remember(scenario.id) { mutableStateMapOf<String, NarratorType>() }
    var checked by remember(scenario.id) { mutableStateOf(false) }

    val usedLabels = assignedByExcerptId.values.toSet()
    val allAssigned = assignedByExcerptId.size == scenario.excerpts.size
    val correctCount = scenario.excerpts.count { assignedByExcerptId[it.id] == it.correctType }

    Scaffold(
        topBar = {
            LabSectionTopBar(
                title = "5 Narratori • Abbinamenti",
                subtitle = "La stessa storia, cinque telecamere",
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
                // SCENARIO SELECTOR
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(scenarios) { idx, sc ->
                            val isDone = sc.id in progress.bonusMatchCompleted
                            FilterChip(
                                selected = idx == scenarioIdx,
                                onClick = { scenarioIdx = idx },
                                label = { Text(sc.title) },
                                leadingIcon = if (isDone) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else null,
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                // PREMISE & INSTRUCTIONS
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = scenario.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = scenario.premise,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Come giocare: tocca un'etichetta narratore qui sotto e poi tocca il brano corrispondente per applicarla!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 5 LABEL CHIPS TRAY
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (selectedLabel != null) {
                                    "Etichetta selezionata: ${selectedLabel!!.shortTitle} — ora tocca un brano!"
                                } else {
                                    "Scegli un'etichetta da applicare (${5 - usedLabels.size} rimaste):"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = selectedLabel?.accentColor ?: MaterialTheme.colorScheme.onSurface
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                NarratorType.entries.forEach { label ->
                                    val isSelected = selectedLabel == label
                                    val isUsed = label in usedLabels
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            if (!checked) {
                                                selectedLabel = if (isSelected) null else label
                                            }
                                        },
                                        label = {
                                            Text(if (isUsed) "${label.shortTitle} ✓" else label.shortTitle)
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = label.icon(),
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = label.accentColor,
                                            selectedLabelColor = Color.White,
                                            selectedLeadingIconColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("match_label_${label.name}")
                                    )
                                }
                            }
                        }
                    }
                }

                // 5 EXCERPT DROP TARGETS
                itemsIndexed(scenario.excerpts) { idx, excerpt ->
                    val assigned = assignedByExcerptId[excerpt.id]
                    val isCorrect = checked && assigned == excerpt.correctType
                    val isWrong = checked && assigned != excerpt.correctType

                    Card(
                        onClick = {
                            if (checked) return@Card
                            val pick = selectedLabel
                            if (pick != null) {
                                // Remove label from any previous card to keep 1-to-1 assignment clean
                                val prevKey = assignedByExcerptId.entries.firstOrNull { it.value == pick }?.key
                                if (prevKey != null) assignedByExcerptId.remove(prevKey)
                                assignedByExcerptId[excerpt.id] = pick
                                selectedLabel = null
                            } else if (assigned != null) {
                                assignedByExcerptId.remove(excerpt.id)
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isCorrect -> SuccessGreenBg.copy(alpha = 0.55f)
                                isWrong -> ErrorRedBg.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (assigned != null || selectedLabel != null) 2.dp else 1.dp,
                            color = when {
                                isCorrect -> SuccessGreen
                                isWrong -> ErrorRed
                                assigned != null -> assigned.accentColor
                                selectedLabel != null -> selectedLabel!!.accentColor.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("match_excerpt_card_$idx")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "VERSIONE ${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (assigned != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        NarratorPillTag(type = assigned)
                                        if (checked) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                                                contentDescription = null,
                                                tint = if (isCorrect) SuccessGreen else ErrorRed
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        text = if (selectedLabel != null) "Tocca per abbinare" else "Nessuna etichetta",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            StoryPassageCard(
                                text = excerpt.text,
                                accentColor = assigned?.accentColor ?: MaterialTheme.colorScheme.outline
                            )

                            if (checked) {
                                Text(
                                    text = if (isCorrect) {
                                        "Esatto! ${excerpt.clueNote}"
                                    } else {
                                        "Era ${excerpt.correctType.title}: ${excerpt.clueNote}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isCorrect) SuccessGreen else ErrorRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // VERIFY / RESET BUTTONS
                item {
                    if (checked) {
                        Surface(
                            color = if (correctCount == 5) SuccessGreenBg else MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (correctCount == 5) {
                                    "5 su 5! Perfetto, hai distinto tutte le 5 prospettive (+30 XP)!"
                                } else {
                                    "Hai abbinato correttamente $correctCount testi su 5. Leggi gli indizi e riprova!"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (correctCount == 5) SuccessGreen else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                assignedByExcerptId.clear()
                                selectedLabel = null
                                checked = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Riprova")
                        }
                        Button(
                            onClick = {
                                checked = true
                                if (correctCount == 5) {
                                    onScenarioSolved(scenario.id)
                                }
                            },
                            enabled = allAssigned && !checked,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("verify_matching_button")
                        ) {
                            Text("Verifica abbinamenti")
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
