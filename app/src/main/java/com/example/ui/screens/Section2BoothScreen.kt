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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import com.example.data.NarratologyContentPart1
import com.example.data.local.LabProgressState
import com.example.model.BoothVersion
import com.example.model.NarratorType
import com.example.ui.components.LabSectionTopBar
import com.example.ui.components.NarratorCameraDiagram
import com.example.ui.components.NarratorPillTag
import com.example.ui.components.StoryPassageCard

@Composable
fun Section2BoothScreen(
    progress: LabProgressState,
    onVisitVersion: (NarratorType) -> Unit,
    onCompareAll: () -> Unit,
    onBack: () -> Unit
) {
    val versions = NarratologyContentPart1.boothVersions
    var selectedIdx by remember { mutableIntStateOf(0) }
    var compareAllMode by remember { mutableStateOf(false) }

    LaunchedEffect(selectedIdx) {
        onVisitVersion(versions[selectedIdx].type)
    }

    Scaffold(
        topBar = {
            LabSectionTopBar(
                title = "Sezione 2 • La Cabina",
                subtitle = "5 versioni dello stesso episodio",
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
                    .widthIn(max = 920.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ILLUSTRATION + PREMISE
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = R.drawable.img_control_booth_1797521722507),
                                contentDescription = "Cabina di regia con cinque schermi narrativi",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                            )
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "SITUAZIONE DI PARTENZA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "«${NarratologyContentPart1.BOOTH_PREMISE}»",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // COMPARE ALL 5 VERSIONS TOGGLE BUTTON
                item {
                    Button(
                        onClick = {
                            compareAllMode = !compareAllMode
                            if (compareAllMode) onCompareAll()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (compareAllMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("booth_compare_all_button")
                    ) {
                        Icon(
                            imageVector = if (compareAllMode) Icons.Default.ViewCarousel else Icons.Default.Compare,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (compareAllMode) "Torna alla vista singola"
                            else "Confronta contemporaneamente le 5 versioni"
                        )
                    }
                }

                if (!compareAllMode) {
                    // SINGLE VERSION SELECTOR
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(versions) { idx, version ->
                                val selected = idx == selectedIdx
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedIdx = idx },
                                    label = { Text("${version.letter}. ${version.type.shortTitle}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = version.type.accentColor,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("booth_version_${version.letter}")
                                )
                            }
                        }
                    }

                    val current = versions[selectedIdx]
                    item {
                        NarratorCameraDiagram(type = current.type)
                    }
                    item {
                        StoryPassageCard(
                            title = "VERSIONE ${current.letter} • ${current.type.title.uppercase()}",
                            text = current.storyText,
                            accentColor = current.type.accentColor
                        )
                    }
                    item {
                        BoothAnalysisCard(version = current)
                    }
                } else {
                    // COMPARE ALL 5 SIMULTANEOUSLY
                    item {
                        Text(
                            text = "Confronto simultaneo delle 5 prospettive",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(versions) { version ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, version.type.accentColor.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Versione ${version.letter}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = version.type.accentColor
                                    )
                                    NarratorPillTag(type = version.type)
                                }
                                StoryPassageCard(
                                    text = version.storyText,
                                    accentColor = version.type.accentColor
                                )
                                BoothAnalysisCard(version = version)
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun BoothAnalysisCard(version: BoothVersion) {
    Surface(
        color = version.type.containerColor.copy(alpha = 0.65f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, version.type.accentColor.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Scheda di analisi della telecamera",
                style = MaterialTheme.typography.titleSmall,
                color = version.type.accentColor,
                fontWeight = FontWeight.Bold
            )
            AnalysisRow("Chi racconta?", version.whoTells)
            AnalysisRow("Persona grammaticale", version.grammarPerson)
            AnalysisRow("Che cosa sa il narratore?", version.whatNarratorKnows)
            AnalysisRow("Che cosa può conoscere il lettore?", version.whatReaderKnows)
        }
    }
}

@Composable
private fun AnalysisRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
