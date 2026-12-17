package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.NarratologyContentPart2
import com.example.data.firebase.ClassroomGame
import com.example.data.firebase.GoogleSignInButton
import com.example.data.firebase.signOutGoogle
import com.example.data.local.LabProgressState
import com.example.model.NarratorType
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
import com.example.viewmodel.ActiveRoomUiState
import com.example.viewmodel.MultiplayerRoomsUiState
import com.example.viewmodel.MultiplayerViewModel
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay

@Composable
fun OnlineMultiplayerHost(
    currentUser: FirebaseUser?,
    progress: LabProgressState,
    onMatchCompleted: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var authError by remember { mutableStateOf<String?>(null) }

    if (currentUser == null) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = "Sfida Multiplayer Online in Tempo Reale",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Accedi con Google per creare una stanza sulla LIM con codice condivisibile, oppure collegarti da un altro tablet o smartphone in classe!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                GoogleSignInButton(
                    label = "Accedi con Google per giocare online",
                    onAuthSuccess = { authError = null },
                    onAuthError = { err -> authError = err },
                    modifier = Modifier.fillMaxWidth()
                )
                if (!authError.isNullOrBlank()) {
                    Surface(
                        color = ErrorRedBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = authError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    } else {
        val uid = currentUser.uid
        // Strict key(uid) + keyed ViewModel prevents listener leaks across accounts
        key(uid) {
            val mpViewModel: MultiplayerViewModel = viewModel(
                key = uid,
                factory = MultiplayerViewModel.Factory(context)
            )
            OnlineMultiplayerContent(
                user = currentUser,
                progress = progress,
                viewModel = mpViewModel,
                onSignOut = {
                    signOutGoogle(credentialManager, scope)
                },
                onMatchCompleted = onMatchCompleted
            )
        }
    }
}

@Composable
private fun OnlineMultiplayerContent(
    user: FirebaseUser,
    progress: LabProgressState,
    viewModel: MultiplayerViewModel,
    onSignOut: () -> Unit,
    onMatchCompleted: () -> Unit
) {
    val roomsState by viewModel.myRoomsState.collectAsStateWithLifecycle()
    val activeRoomState by viewModel.activeRoomState.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    var roomTitle by remember { mutableStateOf("Sfida 2ª Media") }
    var teamCount by remember { mutableIntStateOf(2) }
    var secondsPerQ by remember { mutableIntStateOf(25) }
    var joinCode by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // ACCOUNT BAR + CLOUD SYNC
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.displayName ?: "Account Google attivo",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = user.email ?: "Connesso a Firestore",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = {
                        viewModel.syncProgressToCloud(
                            totalXp = progress.xp,
                            completedSections = progress.completedSectionsCount,
                            bestFinalScore = progress.finalExamBestPercent
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = "Salva cloud", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sync")
                }
                Spacer(modifier = Modifier.width(6.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Esci", modifier = Modifier.size(16.dp))
                }
            }
        }

        if (!actionError.isNullOrBlank()) {
            Surface(color = ErrorRedBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = actionError!!,
                    color = ErrorRed,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        if (!actionMessage.isNullOrBlank()) {
            Surface(color = SuccessGreenBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = actionMessage!!,
                    color = SuccessGreen,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        when (val roomState = activeRoomState) {
            is ActiveRoomUiState.Active -> {
                LiveOnlineRoomPanel(
                    game = roomState.game,
                    currentUid = user.uid,
                    isBusy = isBusy,
                    onStartOrNext = { nextIdx -> viewModel.startOrNextRound(roomState.game.roomCode, nextIdx) },
                    onSubmitAnswer = { teamIdx, teamName, newScore, correct ->
                        viewModel.submitTeamAnswer(roomState.game.roomCode, teamIdx, teamName, newScore, correct)
                    },
                    onFinish = {
                        viewModel.finishRoom(roomState.game.roomCode)
                        onMatchCompleted()
                    },
                    onBackToLobby = { viewModel.leaveCurrentRoomView() }
                )
            }
            is ActiveRoomUiState.Loading -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is ActiveRoomUiState.Error -> {
                Surface(color = ErrorRedBg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(roomState.message, color = ErrorRed)
                        OutlinedButton(onClick = { viewModel.leaveCurrentRoomView() }) {
                            Text("Torna alla lobby")
                        }
                    }
                }
            }
            is ActiveRoomUiState.None -> {
                // JOIN ROOM CARD
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Partecipa con codice LIM", style = MaterialTheme.typography.titleMedium)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = joinCode,
                                onValueChange = { joinCode = it.uppercase().take(10) },
                                label = { Text("Codice stanza (es. NAR42A)") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("join_room_code_input")
                            )
                            Button(
                                onClick = { viewModel.joinRoom(joinCode) },
                                enabled = !isBusy && joinCode.trim().length >= 4,
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .testTag("join_room_button")
                            ) {
                                Text("Entra")
                            }
                        }
                    }
                }

                // CREATE NEW ROOM CARD
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Crea nuova stanza per la classe", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = roomTitle,
                            onValueChange = { roomTitle = it.take(80) },
                            label = { Text("Nome della sfida") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(2, 3, 4).forEach { count ->
                                FilterChip(
                                    selected = teamCount == count,
                                    onClick = { teamCount = count },
                                    label = { Text("$count squadre") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 25, 35).forEach { sec ->
                                FilterChip(
                                    selected = secondsPerQ == sec,
                                    onClick = { secondsPerQ = sec },
                                    label = { Text("${sec}s / round") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                        Button(
                            onClick = {
                                viewModel.createRoom(
                                    title = roomTitle,
                                    teamCount = teamCount,
                                    secondsPerQuestion = secondsPerQ,
                                    totalQuestions = 8,
                                    teamRedName = "Squadra Rossa",
                                    teamBlueName = "Squadra Blu",
                                    teamGreenName = "Squadra Verde",
                                    teamAmberName = "Squadra Oro"
                                )
                            },
                            enabled = !isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("create_online_room_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Genera stanza sulla LIM")
                        }
                    }
                }

                // MY ACTIVE ROOMS
                when (val rs = roomsState) {
                    is MultiplayerRoomsUiState.Success -> {
                        if (rs.rooms.isNotEmpty()) {
                            Text("Le tue stanze recenti", style = MaterialTheme.typography.titleSmall)
                            rs.rooms.take(5).forEach { room ->
                                Surface(
                                    onClick = { viewModel.openRoom(room.roomCode) },
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("${room.title} (${room.roomCode})", style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "Stato: ${room.status} • ${room.memberUids.size} connessi",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text("Apri", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    is MultiplayerRoomsUiState.Error -> {
                        Text(rs.message, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                    }
                    is MultiplayerRoomsUiState.Loading -> Unit
                }
            }
        }
    }
}

@Composable
private fun LiveOnlineRoomPanel(
    game: ClassroomGame,
    currentUid: String,
    isBusy: Boolean,
    onStartOrNext: (Int) -> Unit,
    onSubmitAnswer: (teamIdx: Int, teamName: String, newScore: Int, correct: Boolean) -> Unit,
    onFinish: () -> Unit,
    onBackToLobby: () -> Unit
) {
    val isHost = game.hostUid == currentUid
    val cases = NarratologyContentPart2.detectiveCases
    val activeCase = cases[game.currentQuestionIndex % cases.size]
    var selectedTeamIdx by remember { mutableIntStateOf(0) }
    var timeLeft by remember(game.currentQuestionIndex, game.roundOpen) {
        mutableIntStateOf(game.secondsPerQuestion)
    }

    LaunchedEffect(game.currentQuestionIndex, game.roundOpen) {
        if (game.status == "active" && game.roundOpen) {
            timeLeft = game.secondsPerQuestion
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
        }
    }

    val teamEntries = listOf(
        Triple(game.teamRedName, game.teamRedScore, TeamRedColor),
        Triple(game.teamBlueName, game.teamBlueScore, TeamBlueColor),
        Triple(game.teamGreenName, game.teamGreenScore, TeamGreenColor),
        Triple(game.teamAmberName, game.teamAmberScore, TeamAmberColor)
    ).take(game.teamCount.coerceIn(2, 4))

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // CODE BANNER
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(game.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        "Partecipanti: ${game.memberUids.size} • Domanda ${game.currentQuestionIndex + 1}/${game.totalQuestions}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDBEAFE)
                    )
                }
                Surface(color = GoldStar, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = game.roomCode,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF1A1D24),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // LIVE TEAM SCOREBOARD
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            teamEntries.forEachIndexed { idx, (name, score, color) ->
                val picked = idx == selectedTeamIdx
                Surface(
                    onClick = { selectedTeamIdx = idx },
                    color = if (picked) color else color.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, color),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (picked) Color.White else color,
                            maxLines = 1
                        )
                        Text(
                            text = "$score pt",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (picked) Color.White else color,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (game.status == "waiting") {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("In attesa di iniziare sulla LIM!", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Condividi il codice ${game.roomCode} con le squadre. Quando siete pronti, il docente avvia il primo round!",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (isHost) {
                        Button(
                            onClick = { onStartOrNext(0) },
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) {
                            Text("Avvia Round 1")
                        }
                    }
                }
            }
        } else if (game.status == "active") {
            // TIMER
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (game.roundOpen) "Tempo rimasto: ${timeLeft}s" else "Round concluso!",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (timeLeft <= 6 && game.roundOpen) ErrorRed else MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Squadra selezionata: ${teamEntries[selectedTeamIdx.coerceIn(0, teamEntries.lastIndex)].first}",
                    style = MaterialTheme.typography.labelMedium,
                    color = teamEntries[selectedTeamIdx.coerceIn(0, teamEntries.lastIndex)].third
                )
            }
            LinearProgressIndicator(
                progress = { (timeLeft.toFloat() / game.secondsPerQuestion.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
            )

            StoryPassageCard(
                title = "ROUND ${game.currentQuestionIndex + 1} • ${activeCase.title}",
                text = activeCase.passage,
                highlightClues = if (!game.roundOpen) activeCase.clues else emptyList()
            )

            if (game.roundOpen && timeLeft > 0) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NarratorType.entries.forEach { option ->
                        Button(
                            onClick = {
                                val safeIdx = selectedTeamIdx.coerceIn(0, teamEntries.lastIndex)
                                val (teamName, currentScore, _) = teamEntries[safeIdx]
                                val correct = option == activeCase.correctType
                                val bonus = if (correct) 100 + timeLeft * 4 else 0
                                onSubmitAnswer(safeIdx, teamName, currentScore + bonus, correct)
                            },
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                        ) {
                            Icon(option.icon(), contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(option.title)
                        }
                    }
                }
            } else {
                Surface(
                    color = if (game.lastAnswerCorrect) SuccessGreenBg else GoldStarBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (game.lastAnswerTeam.isNotBlank()) {
                                if (game.lastAnswerCorrect) "${game.lastAnswerTeam} ha indovinato!"
                                else "${game.lastAnswerTeam} ha sbagliato! Era ${activeCase.correctType.title}."
                            } else "Tempo scaduto! Era ${activeCase.correctType.title}.",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (game.lastAnswerCorrect) SuccessGreen else Color(0xFF92400E)
                        )
                        Text(activeCase.explanation, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (isHost) {
                    val isLast = game.currentQuestionIndex + 1 >= game.totalQuestions
                    Button(
                        onClick = {
                            if (isLast) onFinish() else onStartOrNext(game.currentQuestionIndex + 1)
                        },
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) {
                        Text(if (isLast) "Mostra Podio Finale" else "Prossimo Round")
                    }
                }
            }
        } else {
            // FINISHED PODIUM
            val sorted = teamEntries.sortedByDescending { it.second }
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = GoldStarBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(48.dp))
                    Text("Classifica Finale Online!", style = MaterialTheme.typography.headlineSmall)
                    sorted.forEachIndexed { pos, (name, score, color) ->
                        Surface(color = Color.White, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${pos + 1}°  $name", fontWeight = FontWeight.Bold, color = color)
                                Text("$score pt", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onBackToLobby,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Text("Esci dalla stanza")
        }
    }
}
