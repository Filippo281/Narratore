package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.ClassroomGame
import com.example.data.firebase.ClassroomMultiplayerRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface MultiplayerRoomsUiState {
    data object Loading : MultiplayerRoomsUiState
    data class Success(val rooms: List<ClassroomGame>) : MultiplayerRoomsUiState
    data class Error(val message: String) : MultiplayerRoomsUiState
}

sealed interface ActiveRoomUiState {
    data object None : ActiveRoomUiState
    data object Loading : ActiveRoomUiState
    data class Active(val game: ClassroomGame) : ActiveRoomUiState
    data class Error(val message: String) : ActiveRoomUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class MultiplayerViewModel(
    private val repo: ClassroomMultiplayerRepository
) : ViewModel() {

    val myRoomsState: StateFlow<MultiplayerRoomsUiState> = repo.observeMyRooms()
        .map<List<ClassroomGame>, MultiplayerRoomsUiState> { MultiplayerRoomsUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            emit(MultiplayerRoomsUiState.Error(root.message ?: "Errore nel caricamento delle stanze."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = MultiplayerRoomsUiState.Loading
        )

    private val _selectedRoomCode = MutableStateFlow<String?>(null)
    val selectedRoomCode: StateFlow<String?> = _selectedRoomCode.asStateFlow()

    val activeRoomState: StateFlow<ActiveRoomUiState> = _selectedRoomCode
        .flatMapLatest { code ->
            if (code.isNullOrBlank()) {
                flowOf(ActiveRoomUiState.None)
            } else {
                repo.observeRoom(code)
                    .map<ClassroomGame?, ActiveRoomUiState> { game ->
                        if (game == null) ActiveRoomUiState.Error("Stanza non trovata o eliminata.")
                        else ActiveRoomUiState.Active(game)
                    }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val root = firestoreError ?: error
                        emit(ActiveRoomUiState.Error(root.message ?: "Connessione alla stanza interrotta."))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ActiveRoomUiState.None
        )

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun clearMessages() {
        _actionError.value = null
        _actionMessage.value = null
    }

    fun openRoom(roomCode: String) {
        _selectedRoomCode.value = roomCode.trim().uppercase()
    }

    fun leaveCurrentRoomView() {
        _selectedRoomCode.value = null
    }

    fun createRoom(
        title: String,
        teamCount: Int,
        secondsPerQuestion: Int,
        totalQuestions: Int,
        teamRedName: String,
        teamBlueName: String,
        teamGreenName: String,
        teamAmberName: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionError.value = null
            val result = repo.createRoom(
                title = title,
                teamCount = teamCount,
                secondsPerQuestion = secondsPerQuestion,
                totalQuestions = totalQuestions,
                teamRedName = teamRedName,
                teamBlueName = teamBlueName,
                teamGreenName = teamGreenName,
                teamAmberName = teamAmberName
            )
            _isBusy.value = false
            result.onSuccess { code ->
                _selectedRoomCode.value = code
                _actionMessage.value = "Stanza $code pronta! Condividi il codice sulla LIM."
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Impossibile creare la stanza."
            }
        }
    }

    fun joinRoom(roomCode: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionError.value = null
            val result = repo.joinRoom(roomCode)
            _isBusy.value = false
            result.onSuccess { code ->
                _selectedRoomCode.value = code
                _actionMessage.value = "Sei entrato nella stanza $code!"
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Impossibile entrare nella stanza."
            }
        }
    }

    fun startOrNextRound(roomCode: String, nextIndex: Int) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.startOrNextRound(roomCode, nextIndex)
            _isBusy.value = false
            result.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Errore nell'avvio del round."
            }
        }
    }

    fun submitTeamAnswer(
        roomCode: String,
        teamIndex: Int,
        teamName: String,
        newScore: Int,
        correct: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.submitTeamAnswer(roomCode, teamIndex, teamName, newScore, correct)
            _isBusy.value = false
            result.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Errore nell'invio della risposta."
            }
        }
    }

    fun finishRoom(roomCode: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.finishRoom(roomCode)
            _isBusy.value = false
            result.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Errore nella chiusura della sfida."
            }
        }
    }

    fun syncProgressToCloud(totalXp: Int, completedSections: Int, bestFinalScore: Int) {
        viewModelScope.launch {
            val result = repo.syncUserProgress(totalXp, completedSections, bestFinalScore)
            result.onSuccess {
                _actionMessage.value = "Progressi sincronizzati nel cloud!"
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Sincronizzazione non riuscita."
            }
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MultiplayerViewModel(
                repo = ClassroomMultiplayerRepository(context.applicationContext)
            ) as T
        }
    }
}
