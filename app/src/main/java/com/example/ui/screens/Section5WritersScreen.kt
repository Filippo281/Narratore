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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NarratologyContentPart1
import com.example.data.local.LabProgressState
import com.example.data.local.StudentTextEntity
import com.example.model.NarratorType
import com.example.ui.components.EvaluationResultCard
import com.example.ui.components.LabSectionTopBar
import com.example.ui.components.NarratorPillTag
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.EvaluationUiState
import kotlinx.coroutines.launch

@Composable
fun Section5WritersScreen(
    progress: LabProgressState,
    savedTexts: Map<String, StudentTextEntity>,
    evaluationState: EvaluationUiState,
    onSaveStory: (key: String, text: String, checks: Set<Int>) -> Unit,
    onMarkCompleted: (challengeId: String) -> Unit,
    onVerifyAi: (challengeId: String, prompt: String, type: NarratorType, text: String) -> Unit,
    onVerifyOffline: (challengeId: String, type: NarratorType, text: String) -> Unit,
    onClearEvaluation: () -> Unit,
    onBack: () -> Unit
) {
    val challenges = NarratologyContentPart1.creativeChallenges
    var selectedIdx by remember { mutableIntStateOf(0) }
    val challenge = challenges[selectedIdx]
    val storageKey = "creative_${challenge.id}"

    var storyText by remember(challenge.id) {
        mutableStateOf(savedTexts[storageKey]?.content ?: "")
    }
    var checkedIndices by remember(challenge.id) {
        val csv = savedTexts[storageKey]?.selfCheckCsv.orEmpty()
        mutableStateOf(
            if (csv.isBlank()) emptySet()
            else csv.split(",").mapNotNull { it.toIntOrNull() }.toSet()
        )
    }

    LaunchedEffect(savedTexts[storageKey], challenge.id) {
        val entry = savedTexts[storageKey]
        if (entry != null && storyText.isEmpty() && entry.content.isNotEmpty()) {
            storyText = entry.content
            checkedIndices = entry.selfCheckCsv.split(",").mapNotNull { it.toIntOrNull() }.toSet()
        }
    }

    val wordCount = remember(storyText) {
        storyText.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }
    val wordProgress = (wordCount.toFloat() / challenge.minWords.toFloat()).coerceIn(0f, 1f)
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            LabSectionTopBar(
                title = "Sezione 5 • Scrittori",
                subtitle = "${progress.creativeCompleted.size}/3 sfide completate",
                xp = progress.xp,
                onBack = {
                    if (storyText.isNotBlank()) onSaveStory(storageKey, storyText, checkedIndices)
                    onBack()
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                // CHALLENGE SELECTOR
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(challenges) { idx, item ->
                            val selected = idx == selectedIdx
                            val done = item.id in progress.creativeCompleted
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (storyText.isNotBlank()) onSaveStory(storageKey, storyText, checkedIndices)
                                    selectedIdx = idx
                                    onClearEvaluation()
                                },
                                label = { Text("${item.code}: ${item.title}") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.Create,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = item.targetNarrator.accentColor,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("creative_tab_${item.id}")
                            )
                        }
                    }
                }

                // PROMPT CARD
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, challenge.targetNarrator.accentColor.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${challenge.code} • ${challenge.title}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = challenge.targetNarrator.accentColor
                                )
                                NarratorPillTag(type = challenge.targetNarrator)
                            }
                            Text(
                                text = challenge.prompt,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Obiettivo parole: $wordCount / ${challenge.minWords}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (wordCount >= challenge.minWords) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (wordCount >= challenge.minWords) {
                                        Text(
                                            text = "Traguardo raggiunto!",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SuccessGreen
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { wordProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = if (wordCount >= challenge.minWords) SuccessGreen else challenge.targetNarrator.accentColor
                                )
                            }
                        }
                    }
                }

                // STARTERS
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = challenge.targetNarrator.containerColor.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Suggerimenti per iniziare (tocca per inserire nell'editor):",
                                style = MaterialTheme.typography.titleSmall,
                                color = challenge.targetNarrator.accentColor
                            )
                            challenge.starters.forEachIndexed { idx, starter ->
                                Surface(
                                    onClick = {
                                        val next = if (storyText.isBlank()) starter else "$storyText\n\n$starter"
                                        storyText = next
                                        onSaveStory(storageKey, next, checkedIndices)
                                    },
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, challenge.targetNarrator.accentColor.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("starter_${challenge.id}_$idx")
                                ) {
                                    Text(
                                        text = "«$starter»",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // EDITOR
                item {
                    OutlinedTextField(
                        value = storyText,
                        onValueChange = { updated ->
                            storyText = updated
                            onSaveStory(storageKey, updated, checkedIndices)
                        },
                        label = { Text("Il tuo racconto (${challenge.title})") },
                        placeholder = { Text("Inizia a scrivere qui la tua storia...") },
                        minLines = 8,
                        maxLines = 18,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("creative_text_editor")
                    )
                }

                // SAVE / COPY / VERIFY ACTIONS
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onSaveStory(storageKey, storyText, checkedIndices)
                                    if (wordCount >= challenge.minWords / 2) {
                                        onMarkCompleted(challenge.id)
                                    }
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Racconto salvato nel dispositivo!")
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("save_story_button")
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Salva")
                            }
                            OutlinedButton(
                                onClick = {
                                    if (storyText.isNotBlank()) {
                                        clipboard.setText(AnnotatedString(storyText))
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Racconto copiato negli appunti!")
                                        }
                                    }
                                },
                                enabled = storyText.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("copy_story_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copia testo")
                            }
                        }

                        Button(
                            onClick = {
                                onVerifyAi(challenge.id, challenge.prompt, challenge.targetNarrator, storyText)
                            },
                            enabled = evaluationState !is EvaluationUiState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("creative_verify_ai_button")
                        ) {
                            if (evaluationState is EvaluationUiState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Analisi del docente AI in corso...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Chiedi feedback al Docente AI")
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                onVerifyOffline(challenge.id, challenge.targetNarrator, storyText)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Controllo rapido offline")
                        }
                    }
                }

                // FEEDBACK DISPLAY
                if (evaluationState !is EvaluationUiState.Idle) {
                    item {
                        when (evaluationState) {
                            is EvaluationUiState.Success -> EvaluationResultCard(result = evaluationState.result)
                            is EvaluationUiState.Error -> {
                                Surface(
                                    color = ErrorRedBg,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ErrorRed),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = evaluationState.message,
                                        color = ErrorRed,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                            else -> Unit
                        }
                    }
                }

                // SELF-EVALUATION CHECKLIST
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Autovalutazione finale",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Rileggi il tuo racconto e spunta i traguardi raggiunti:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            challenge.selfCheckItems.forEachIndexed { idx, label ->
                                val isChecked = idx in checkedIndices
                                Surface(
                                    onClick = {
                                        val next = if (isChecked) checkedIndices - idx else checkedIndices + idx
                                        checkedIndices = next
                                        onSaveStory(storageKey, storyText, next)
                                        if (next.size == challenge.selfCheckItems.size && wordCount >= 30) {
                                            onMarkCompleted(challenge.id)
                                        }
                                    },
                                    color = Color.Transparent,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    ) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = null
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
