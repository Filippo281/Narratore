package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NarratologyContentPart1
import com.example.data.local.LabProgressState
import com.example.ui.theme.BoothTeal
import com.example.ui.theme.CinemaCoral
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GoldStarBg
import com.example.ui.theme.NarratorExternalColor
import com.example.ui.theme.NarratorInternalVariableColor
import com.example.ui.theme.NarratorOmniscientColor
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    progress: LabProgressState,
    statusBanner: String?,
    onDismissBanner: () -> Unit,
    onOpenSection1: () -> Unit,
    onOpenSection2: () -> Unit,
    onOpenSection3: () -> Unit,
    onOpenSection4: () -> Unit,
    onOpenSection5: () -> Unit,
    onOpenSection6: () -> Unit,
    onOpenBonusMatch: () -> Unit,
    onOpenClassroomChallenge: () -> Unit,
    onResetJourney: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Ricominciare il percorso?") },
            text = {
                Text("Azzerando il percorso verranno cancellati i punti XP, i badge conquistati e i testi salvati localmente. Vuoi procedere?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetJourney()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Ricomincia")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Annulla")
                }
            }
        )
    }

    Scaffold(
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (!statusBanner.isNullOrBlank()) {
                    item {
                        Surface(
                            color = SuccessGreenBg,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = statusBanner,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SuccessGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onDismissBanner) {
                                    Text("OK")
                                }
                            }
                        }
                    }
                }

                // HERO BANNER
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_studio_1797521717446),
                                contentDescription = "Illustrazione dello studio di narrazione con ragazzi e telecamere",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0x330F172A),
                                                Color(0xDD102040)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(20.dp)
                            ) {
                                Surface(
                                    color = GoldStar,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "LABORATORIO DI NARRATOLOGIA • 2ª MEDIA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF1A1D24),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "CHI RACCONTA LA STORIA?",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "Viaggio nel mondo della narrazione e del punto di vista",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }
                    }
                }

                // PROGRESS & XP CARD
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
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
                                Column {
                                    Text(
                                        text = "Livello ${progress.levelNumber} • ${progress.levelTitle}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${progress.completedSectionsCount}/6 sezioni completate • ${progress.unlockedBadgeIds.size}/${NarratologyContentPart1.allBadges.size} badge",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    color = GoldStarBg,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, GoldStar.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = Color(0xFFB45309),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${progress.xp} XP",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color(0xFF78350F),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { progress.overallProgress.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }

                // FEATURED: SFIDA IN CLASSE MULTIPLAYER (LIM)
                item {
                    Card(
                        onClick = onOpenClassroomChallenge,
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF16274D)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_classroom_challenge_card")
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(132.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_classroom_challenge_1797521721112),
                                    contentDescription = "Sfida in classe a squadre sulla LIM",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, Color(0xCC16274D))
                                            )
                                        )
                                )
                                Surface(
                                    color = CinemaCoral,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = "NOVITÀ MULTIPLAYER • LIM",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Sfida in Classe a Squadre",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Quiz a tempo sulla LIM (locale o stanza online in tempo reale) per guadagnare punti extra!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFCBD5E1)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Surface(
                                    color = GoldStar,
                                    shape = CircleShape,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Groups,
                                            contentDescription = "Avvia Sfida in Classe",
                                            tint = Color(0xFF1A1D24)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // SECTION HEADER
                item {
                    Text(
                        text = "Le 6 tappe del percorso",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // 6 MAIN SECTIONS
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionMenuCard(
                            number = "SEZIONE 1",
                            title = "Impariamo a conoscere il narratore",
                            description = "Telecamere visive, esempi narrativi e 5 domande di controllo (grado zero vs primo grado).",
                            statusText = "${progress.learnedNarrators.size}/5 completati",
                            completed = progress.section1Done,
                            accentColor = NarratorOmniscientColor,
                            icon = Icons.Default.MenuBook,
                            testTag = "section_1_card",
                            onClick = onOpenSection1
                        )
                        SectionMenuCard(
                            number = "SEZIONE 2",
                            title = "La cabina dei narratori",
                            description = "Lo zaino sparito di Marco raccontato in 5 versioni diverse, con confronto simultaneo.",
                            statusText = if (progress.boothCompared) "Confronto attivo" else "${progress.boothVisited.size}/5 viste",
                            completed = progress.section2Done,
                            accentColor = BoothTeal,
                            icon = Icons.Default.Movie,
                            testTag = "section_2_card",
                            onClick = onOpenSection2
                        )
                        SectionMenuCard(
                            number = "SEZIONE 3",
                            title = "Detective della narrazione",
                            description = "15 brani originali a difficoltà crescente: smaschera il narratore evidenziando gli indizi!",
                            statusText = "${progress.detectiveSolved.size}/15 casi (${progress.detectiveCorrectCount * 10} pt)",
                            completed = progress.section3Done,
                            accentColor = CinemaCoral,
                            icon = Icons.Default.Search,
                            testTag = "section_3_card",
                            onClick = onOpenSection3
                        )
                        SectionMenuCard(
                            number = "SEZIONE 4",
                            title = "Cambia il punto di vista",
                            description = "Trasforma il ritardo di Elena in 5 prospettive e verifica il testo con il docente AI o offline.",
                            statusText = "${progress.povCompletedModes.size}/5 trasformazioni",
                            completed = progress.section4Done,
                            accentColor = NarratorInternalVariableColor,
                            icon = Icons.Default.CompareArrows,
                            testTag = "section_4_card",
                            onClick = onOpenSection4
                        )
                        SectionMenuCard(
                            number = "SEZIONE 5",
                            title = "Scrittori in azione",
                            description = "3 sfide creative (Il mistero, Due versioni, La telecamera) con salvataggio e autovalutazione.",
                            statusText = "${progress.creativeCompleted.size}/3 sfide",
                            completed = progress.section5Done,
                            accentColor = NarratorExternalColor,
                            icon = Icons.Default.Create,
                            testTag = "section_5_card",
                            onClick = onOpenSection5
                        )
                        SectionMenuCard(
                            number = "SEZIONE 6",
                            title = "Sfida finale",
                            description = "Verifica completa di 10 domande miste con percentuale, argomenti acquisiti e da ripassare.",
                            statusText = if (progress.finalExamCompleted) "Record: ${progress.finalExamBestPercent}%" else "Da svolgere",
                            completed = progress.section6Done,
                            accentColor = StudioIndigo,
                            icon = Icons.Default.EmojiEvents,
                            testTag = "section_6_card",
                            onClick = onOpenSection6
                        )
                    }
                }

                // BONUS ACTIVITY: LA STESSA STORIA, CINQUE NARRATORI
                item {
                    Card(
                        onClick = onOpenBonusMatch,
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        border = BorderStroke(1.5.dp, BoothTeal.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bonus_match_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BoothTeal),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Extension,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ESERCIZIO EXTRA CONSIGLIATO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BoothTeal,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "La stessa storia, cinque narratori",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "Scegli una situazione (litigio, flauto sparito, rigore, biblioteca) e abbina le 5 etichette ai testi! (${progress.bonusMatchCompleted.size}/4 completate)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Apri esercizio extra",
                                tint = BoothTeal
                            )
                        }
                    }
                }

                // BADGE GALLERY
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "I tuoi Badge",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                NarratologyContentPart1.allBadges.forEach { badge ->
                                    val unlocked = badge.id in progress.unlockedBadgeIds
                                    Surface(
                                        color = if (unlocked) GoldStarBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (unlocked) GoldStar else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                        )
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (unlocked) Icons.Default.EmojiEvents else Icons.Default.WorkspacePremium,
                                                contentDescription = null,
                                                tint = if (unlocked) Color(0xFFB45309) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = badge.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (unlocked) Color(0xFF78350F) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // RESET BUTTON
                item {
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("reset_journey_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ricomincia il percorso da capo")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionMenuCard(
    number: String,
    title: String,
    description: String,
    statusText: String,
    completed: Boolean,
    accentColor: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (completed) 2.dp else 1.dp,
            color = if (completed) SuccessGreen.copy(alpha = 0.55f) else accentColor.copy(alpha = 0.25f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = number,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = if (completed) SuccessGreenBg else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            if (completed) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Completata",
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (completed) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Apri $title",
                tint = accentColor
            )
        }
    }
}
