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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.ui.theme.TeamAmberColor
import com.example.ui.theme.TeamBlueColor
import com.example.ui.theme.TeamGreenColor
import com.example.ui.theme.TeamRedColor
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay

private data class LocalTeam(
    val name: String,
    val color: Color,
    val score: Int = 0,
    val streak: Int = 0
)

private enum class LocalLimPhase { SETUP, PLAYING, ROUND_RESULT, PODIUM }

@Composable
fun ClassroomChallengeScreen(
    progress: LabProgressState,
    currentUser: FirebaseUser?,
    onRecordChallengePlayed: (Int) -> Unit,
    onBack: () -> Unit
) {
    var modeTab by remember { mutableIntStateOf(0) } // 0 = LIM Locale, 1 = Online Multiplayer

    Scaffold(
        topBar = {
            LabSectionTopBar(
                title = "Sfida in Classe • LIM",
                subtitle = "Quiz a tempo a squadre sui narratori",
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
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_classroom_challenge_1797521721112),
                            contentDescription = "Sfida a squadre sulla LIM",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                    }
                }

                // LOCAL LIM VS ONLINE MULTIPLAYER SWITCHER
                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = modeTab == 0,
                            onClick = { modeTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            icon = { Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("lim_local_tab")
                        ) {
                            Text("Sulla LIM (Locale)")
                        }
                        SegmentedButton(
                            selected = modeTab == 1,
                            onClick = { modeTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            icon = { Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("lim_online_tab")
                        ) {
                            Text("Stanza Online")
                        }
                    }
                }

                item {
                    if (modeTab == 0) {
                        LocalLimTeamGame(onFinishMatch = { onRecordChallengePlayed(30) })
                    } else {
                        OnlineMultiplayerHost(
                            currentUser = currentUser,
                            progress = progress,
                            onMatchCompleted = { onRecordChallengePlayed(40) }
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun LocalLimTeamGame(
    onFinishMatch: () -> Unit
) {
    var phase by remember { mutableStateOf(LocalLimPhase.SETUP) }
    var teamCount by remember { mutableIntStateOf(2) }
    var secondsPerRound by remember { mutableIntStateOf(25) }
    var totalRounds by remember { mutableIntStateOf(6) }

    var teamName0 by remember { mutableStateOf("Squadra Rossa") }
    var teamName1 by remember { mutableStateOf("Squadra Blu") }
    var teamName2 by remember { mutableStateOf("Squadra Verde") }
    var teamName3 by remember { mutableStateOf("Squadra Oro") }

    val teams = remember { mutableStateListOf<LocalTeam>() }
    var roundIdx by remember { mutableIntStateOf(0) }
    var activeTeamIdx by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(25) }
    var lastRoundMsg by remember { mutableStateOf("") }
    var lastRoundCorrect by remember { mutableStateOf(false) }

    val deck = remember(phase == LocalLimPhase.SETUP) {
        NarratologyContentPart2.detectiveCases.shuffled()
    }
    val currentCase = deck[roundIdx % deck.size]

    LaunchedEffect(phase, roundIdx) {
        if (phase == LocalLimPhase.PLAYING) {
            timeLeft = secondsPerRound
            while (timeLeft > 0 && phase == LocalLimPhase.PLAYING) {
                delay(1000L)
                timeLeft--
            }
            if (timeLeft == 0 && phase == LocalLimPhase.PLAYING) {
                lastRoundCorrect = false
                lastRoundMsg = "Tempo scaduto! Nessun punto extra in questo round."
                phase = LocalLimPhase.ROUND_RESULT
            }
        }
    }

    when (phase) {
        LocalLimPhase.SETUP -> {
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
                    Text(
                        text = "Configura la Sfida sulla LIM",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Dividi la classe in squadre! Più velocemente indovinate il narratore, più punti bonus velocità e serie guadagnate.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text("Numero di squadre", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 3, 4).forEach { n ->
                            FilterChip(
                                selected = teamCount == n,
                                onClick = { teamCount = n },
                                label = { Text("$n squadre") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = teamName0,
                        onValueChange = { teamName0 = it.take(24) },
                        label = { Text("Squadra 1 (Rossa)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = teamName1,
                        onValueChange = { teamName1 = it.take(24) },
                        label = { Text("Squadra 2 (Blu)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (teamCount >= 3) {
                        OutlinedTextField(
                            value = teamName2,
                            onValueChange = { teamName2 = it.take(24) },
                            label = { Text("Squadra 3 (Verde)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (teamCount >= 4) {
                        OutlinedTextField(
                            value = teamName3,
                            onValueChange = { teamName3 = it.take(24) },
                            label = { Text("Squadra 4 (Oro)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text("Tempo per domanda", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 25, 35).forEach { sec ->
                            FilterChip(
                                selected = secondsPerRound == sec,
                                onClick = { secondsPerRound = sec },
                                label = { Text("${sec} secondi") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    Text("Numero di brani", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 6, 10).forEach { count ->
                            FilterChip(
                                selected = totalRounds == count,
                                onClick = { totalRounds = count },
                                label = { Text("$count round") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            teams.clear()
                            val defaults = listOf(
                                LocalTeam(teamName0.ifBlank { "Squadra Rossa" }, TeamRedColor),
                                LocalTeam(teamName1.ifBlank { "Squadra Blu" }, TeamBlueColor),
                                LocalTeam(teamName2.ifBlank { "Squadra Verde" }, TeamGreenColor),
                                LocalTeam(teamName3.ifBlank { "Squadra Oro" }, TeamAmberColor)
                            )
                            teams.addAll(defaults.take(teamCount))
                            roundIdx = 0
                            activeTeamIdx = 0
                            phase = LocalLimPhase.PLAYING
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("start_lim_challenge_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("INIZIA LA SFIDA SULLA LIM!")
                    }
                }
            }
        }

        LocalLimPhase.PLAYING, LocalLimPhase.ROUND_RESULT -> {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // TEAM BUZZER / SCOREBOARD STRIP
                Text(
                    text = if (phase == LocalLimPhase.PLAYING) {
                        "Tocca la squadra che si prenota per rispondere:"
                    } else {
                        "Classifica provvisoria • Round ${roundIdx + 1}/$totalRounds"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    teams.forEachIndexed { idx, team ->
                        val selected = idx == activeTeamIdx
                        Surface(
                            onClick = { if (phase == LocalLimPhase.PLAYING) activeTeamIdx = idx },
                            color = if (selected) team.color else team.color.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(2.dp, team.color),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 72.dp)
                                .testTag("lim_team_buzzer_$idx")
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = team.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else team.color,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${team.score} pt",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) Color.White else team.color,
                                    fontWeight = FontWeight.Bold
                                )
                                if (team.streak >= 2) {
                                    Text(
                                        text = "🔥 x${team.streak}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) GoldStarBg else team.color
                                    )
                                }
                            }
                        }
                    }
                }

                // COUNTDOWN BAR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = if (timeLeft <= 6) ErrorRed else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Round ${roundIdx + 1}/$totalRounds • ${timeLeft}s",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (timeLeft <= 6) ErrorRed else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(color = GoldStarBg, shape = RoundedCornerShape(50)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(15.dp))
                            Text(
                                text = "Bonus velocità: +${timeLeft * 4} pt",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF78350F)
                            )
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { (timeLeft.toFloat() / secondsPerRound.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp)),
                    color = if (timeLeft <= 6) ErrorRed else MaterialTheme.colorScheme.secondary
                )

                // STORY CARD
                StoryPassageCard(
                    title = "BRANO ${roundIdx + 1} • ${currentCase.title}",
                    text = currentCase.passage,
                    highlightClues = if (phase == LocalLimPhase.ROUND_RESULT) currentCase.clues else emptyList(),
                    accentColor = teams[activeTeamIdx].color
                )

                if (phase == LocalLimPhase.PLAYING) {
                    Text(
                        text = "Risponde: ${teams[activeTeamIdx].name}",
                        style = MaterialTheme.typography.titleSmall,
                        color = teams[activeTeamIdx].color
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NarratorType.entries.forEach { option ->
                            Button(
                                onClick = {
                                    val team = teams[activeTeamIdx]
                                    val correct = option == currentCase.correctType
                                    if (correct) {
                                        val speedBonus = timeLeft * 4
                                        val streakBonus = if (team.streak >= 1) 25 else 0
                                        val gained = 100 + speedBonus + streakBonus
                                        teams[activeTeamIdx] = team.copy(
                                            score = team.score + gained,
                                            streak = team.streak + 1
                                        )
                                        lastRoundCorrect = true
                                        lastRoundMsg = "${team.name} conquista +$gained punti extra (100 base + $speedBonus velocità${if (streakBonus > 0) " + $streakBonus serie" else ""})!"
                                    } else {
                                        teams[activeTeamIdx] = team.copy(streak = 0)
                                        lastRoundCorrect = false
                                        lastRoundMsg = "${team.name} ha scelto ${option.shortTitle}, ma era ${currentCase.correctType.title}!"
                                    }
                                    phase = LocalLimPhase.ROUND_RESULT
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = option.accentColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 54.dp)
                                    .testTag("lim_answer_${option.name}")
                            ) {
                                Icon(option.icon(), contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(option.title, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                } else {
                    // ROUND RESULT
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (lastRoundCorrect) SuccessGreenBg else ErrorRedBg
                        ),
                        border = BorderStroke(1.5.dp, if (lastRoundCorrect) SuccessGreen else ErrorRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (lastRoundCorrect) "Punto conquistato!" else "Peccato!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (lastRoundCorrect) SuccessGreen else ErrorRed
                                )
                                NarratorPillTag(type = currentCase.correctType)
                            }
                            Text(text = lastRoundMsg, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(text = currentCase.explanation, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Button(
                        onClick = {
                            if (roundIdx + 1 < totalRounds) {
                                roundIdx++
                                activeTeamIdx = (activeTeamIdx + 1) % teams.size
                                phase = LocalLimPhase.PLAYING
                            } else {
                                phase = LocalLimPhase.PODIUM
                                onFinishMatch()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("lim_next_round_button")
                    ) {
                        Text(if (roundIdx + 1 < totalRounds) "Prossimo Round" else "Vai al Podio Finale!")
                    }
                }
            }
        }

        LocalLimPhase.PODIUM -> {
            val ranked = teams.sortedByDescending { it.score }
            val winner = ranked.firstOrNull()
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = GoldStarBg),
                border = BorderStroke(2.dp, GoldStar),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFB45309),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "Vince ${winner?.name ?: "la classe"}!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF78350F)
                    )
                    Text(
                        text = "Ottimo lavoro di squadra! +30 XP e badge «Campione della LIM» sbloccati.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF78350F)
                    )
                    ranked.forEachIndexed { pos, team ->
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, team.color.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${pos + 1}° posto • ${team.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = team.color
                                )
                                Text(
                                    text = "${team.score} pt",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { phase = LocalLimPhase.SETUP },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Nuova Sfida in Classe")
                    }
                }
            }
        }
    }
}
