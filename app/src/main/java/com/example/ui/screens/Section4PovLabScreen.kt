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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.components.NarratorCameraDiagram
import com.example.ui.components.StoryPassageCard
import com.example.ui.components.icon
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.viewmodel.EvaluationUiState
import kotlinx.coroutines.launch

@Composable
fun Section4PovLabScreen(
    progress: LabProgressState,
    savedTexts: Map<String, StudentTextEntity>,
    evaluationState: EvaluationUiState,
    onSaveDraft: (key: String, text: String) -> Unit,
    onVerifyAi: (NarratorType, String) -> Unit,
    onVerifyOffline: (NarratorType, String) -> Unit,
    onClearEvaluation: () -> Unit,
    onBack: () -> Unit
) {
    var selectedMode by remember { mutableStateOf(NarratorType.OMNISCIENT) }
    val draftKey = "pov_${selectedMode.name}"
    var editorText by remember(selectedMode) {
        mutableStateOf(savedTexts[draftKey]?.content ?: "")
    }

    LaunchedEffect(savedTexts[draftKey]?.content, selectedMode) {
        val stored = savedTexts[draftKey]?.content
        if (editorText.isEmpty() && !stored.isNullOrEmpty()) {
            editorText = stored
        }
    }

    val wordCount = remember(editorText) {
        editorText.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val modeTaskLabel = when (selectedMode) {
        NarratorType.OMNISCIENT -> "Trasforma il brano in un racconto con narratore onnisciente."
        NarratorType.INTERNAL_FIXED -> "Trasforma il brano con narratore interno fisso (Elena in 1ª persona)."
        NarratorType.INTERNAL_MULTIPLE -> "Trasforma il brano con narratore interno multiplo (Elena e il professore)."
        NarratorType.INTERNAL_VARIABLE -> "Trasforma il brano con narratore interno variabile (passa da Elena al professore o ai compagni)."
        NarratorType.EXTERNAL -> "Trasforma il brano con narratore esterno (solo ciò che si vede e si sente)."
    }

    Scaffold(
        topBar = {
            LabSectionTopBar(
                title = "Sezione 4 • Punto di Vista",
                subtitle = "${progress.povCompletedModes.size}/5 trasformazioni provate",
                xp = progress.xp,
                onBack = {
                    if (editorText.isNotBlank()) onSaveDraft(draftKey, editorText)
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
                // SOURCE PASSAGE
                item {
                    StoryPassageCard(
                        title = "BRANO DI PARTENZA • IL RITARDO DI ELENA",
                        text = NarratologyContentPart1.POV_SOURCE_STORY,
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                }

                // 5 MODE CHIPS
                item {
                    Text(
                        text = "1. Scegli il narratore per la trasformazione",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NarratorType.entries) { mode ->
                            val isSelected = mode == selectedMode
                            val done = mode.name in progress.povCompletedModes
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (editorText.isNotBlank()) onSaveDraft(draftKey, editorText)
                                    selectedMode = mode
                                    onClearEvaluation()
                                },
                                label = { Text(mode.shortTitle) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (done) Icons.Default.CheckCircle else mode.icon(),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = mode.accentColor,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("pov_mode_${mode.name}")
                            )
                        }
                    }
                }

                // CAMERA REMINDER + TIPS
                item {
                    NarratorCameraDiagram(type = selectedMode)
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = selectedMode.containerColor.copy(alpha = 0.55f)),
                        border = BorderStroke(1.dp, selectedMode.accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = selectedMode.accentColor
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = modeTaskLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = selectedMode.accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            NarratologyContentPart1.povTipsFor(selectedMode).forEach { tip ->
                                Text(
                                    text = "• $tip",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // TEXT EDITOR
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "2. Scrivi qui la tua trasformazione",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "$wordCount parole • salvataggio automatico",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editorText,
                        onValueChange = { updated ->
                            editorText = updated
                            onSaveDraft(draftKey, updated)
                        },
                        placeholder = {
                            Text("Riscrivi la scena di Elena applicando il punto di vista scelto...")
                        },
                        minLines = 6,
                        maxLines = 14,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pov_text_editor")
                    )
                }

                // ACTION BUTTONS
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onVerifyAi(selectedMode, editorText) },
                            enabled = evaluationState !is EvaluationUiState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("verify_my_text_ai_button")
                        ) {
                            if (evaluationState is EvaluationUiState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Il docente AI sta leggendo il tuo testo...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("VERIFICA IL MIO TESTO (Docente AI)")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onVerifyOffline(selectedMode, editorText) },
                                enabled = evaluationState !is EvaluationUiState.Loading,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("verify_my_text_offline_button")
                            ) {
                                Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Verifica offline")
                            }
                            OutlinedButton(
                                onClick = {
                                    if (editorText.isNotBlank()) {
                                        clipboard.setText(AnnotatedString(editorText))
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Testo copiato negli appunti!")
                                        }
                                    }
                                },
                                enabled = editorText.isNotBlank(),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("copy_pov_text_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copia testo", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copia")
                            }
                        }
                    }
                }

                // FEEDBACK RESULT OR ERROR
                item {
                    when (evaluationState) {
                        is EvaluationUiState.Idle -> Unit
                        is EvaluationUiState.Loading -> {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Controllo persona grammaticale, punto di vista, informazioni accessibili e coerenza narrativa...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        is EvaluationUiState.Error -> {
                            Surface(
                                color = ErrorRedBg,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, ErrorRed),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Attenzione",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ErrorRed
                                    )
                                    Text(
                                        text = evaluationState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ErrorRed
                                    )
                                }
                            }
                        }
                        is EvaluationUiState.Success -> {
                            EvaluationResultCard(result = evaluationState.result)
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
