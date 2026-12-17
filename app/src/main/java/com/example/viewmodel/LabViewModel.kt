package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.NarratologyContentPart1
import com.example.data.firebase.NarratorAiFeedbackRepository
import com.example.data.local.LabDatabase
import com.example.data.local.LabProgressState
import com.example.data.local.LocalProgressRepository
import com.example.data.local.StudentTextEntity
import com.example.model.NarratorType
import com.example.model.TextEvaluationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface EvaluationUiState {
    data object Idle : EvaluationUiState
    data object Loading : EvaluationUiState
    data class Success(val result: TextEvaluationResult) : EvaluationUiState
    data class Error(val message: String) : EvaluationUiState
}

class LabViewModel(
    private val localRepo: LocalProgressRepository,
    private val aiRepo: NarratorAiFeedbackRepository
) : ViewModel() {

    val progress: StateFlow<LabProgressState> = localRepo.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = LabProgressState()
    )

    val savedTexts: StateFlow<Map<String, StudentTextEntity>> = localRepo.savedTextsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyMap()
    )

    private val _povEvaluation = MutableStateFlow<EvaluationUiState>(EvaluationUiState.Idle)
    val povEvaluation: StateFlow<EvaluationUiState> = _povEvaluation.asStateFlow()

    private val _creativeEvaluation = MutableStateFlow<EvaluationUiState>(EvaluationUiState.Idle)
    val creativeEvaluation: StateFlow<EvaluationUiState> = _creativeEvaluation.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun markNarratorLearned(type: NarratorType) {
        viewModelScope.launch {
            localRepo.markNarratorLearned(type)
        }
    }

    fun markBoothVisited(type: NarratorType) {
        viewModelScope.launch {
            localRepo.markBoothVersionVisited(type)
        }
    }

    fun markBoothCompared() {
        viewModelScope.launch {
            localRepo.markBoothCompared()
        }
    }

    fun recordDetectiveAnswer(caseId: Int, correct: Boolean) {
        viewModelScope.launch {
            localRepo.recordDetectiveAnswer(caseId, correct)
        }
    }

    fun resetDetectiveProgress() {
        viewModelScope.launch {
            localRepo.resetDetectiveProgress()
        }
    }

    fun saveStudentText(key: String, text: String, selfChecks: Set<Int> = emptySet()) {
        viewModelScope.launch {
            localRepo.saveStudentText(key, text, selfChecks)
        }
    }

    fun clearPovEvaluation() {
        _povEvaluation.value = EvaluationUiState.Idle
    }

    fun clearCreativeEvaluation() {
        _creativeEvaluation.value = EvaluationUiState.Idle
    }

    fun evaluatePovTextWithAi(targetNarrator: NarratorType, studentText: String) {
        val trimmed = studentText.trim()
        if (trimmed.split(Regex("\\s+")).size < 8) {
            _povEvaluation.value = EvaluationUiState.Error(
                "Scrivi almeno un paio di frasi (8+ parole) prima di verificare il tuo testo!"
            )
            return
        }
        viewModelScope.launch {
            localRepo.saveStudentText("pov_${targetNarrator.name}", trimmed)
            _povEvaluation.value = EvaluationUiState.Loading
            val task = "Trasforma il racconto di partenza su Elena («${NarratologyContentPart1.POV_SOURCE_STORY}») usando il ${targetNarrator.title}."
            val result = aiRepo.evaluateWithGemini(task, targetNarrator, trimmed)
            result.onSuccess { eval ->
                _povEvaluation.value = EvaluationUiState.Success(eval)
                localRepo.markPovModeCompleted(targetNarrator)
            }.onFailure { err ->
                _povEvaluation.value = EvaluationUiState.Error(
                    err.localizedMessage
                        ?: "Verifica AI non riuscita. Controlla la connessione oppure prova la verifica offline rapida."
                )
            }
        }
    }

    fun evaluatePovTextOffline(targetNarrator: NarratorType, studentText: String) {
        val trimmed = studentText.trim()
        if (trimmed.split(Regex("\\s+")).size < 8) {
            _povEvaluation.value = EvaluationUiState.Error(
                "Scrivi almeno un paio di frasi (8+ parole) prima di verificare il tuo testo!"
            )
            return
        }
        viewModelScope.launch {
            localRepo.saveStudentText("pov_${targetNarrator.name}", trimmed)
            val eval = aiRepo.evaluateOfflineHeuristic(targetNarrator, trimmed)
            _povEvaluation.value = EvaluationUiState.Success(eval)
            localRepo.markPovModeCompleted(targetNarrator)
        }
    }

    fun evaluateCreativeTextWithAi(
        challengeId: String,
        prompt: String,
        targetNarrator: NarratorType,
        studentText: String
    ) {
        val trimmed = studentText.trim()
        if (trimmed.split(Regex("\\s+")).size < 12) {
            _creativeEvaluation.value = EvaluationUiState.Error(
                "Scrivi almeno 12 parole per ricevere il feedback del docente AI."
            )
            return
        }
        viewModelScope.launch {
            _creativeEvaluation.value = EvaluationUiState.Loading
            val result = aiRepo.evaluateWithGemini(prompt, targetNarrator, trimmed)
            result.onSuccess { eval ->
                _creativeEvaluation.value = EvaluationUiState.Success(eval)
                localRepo.markCreativeChallengeCompleted(challengeId)
            }.onFailure { err ->
                _creativeEvaluation.value = EvaluationUiState.Error(
                    err.localizedMessage
                        ?: "Verifica AI non riuscita. Riprova o usa la verifica rapida offline."
                )
            }
        }
    }

    fun evaluateCreativeTextOffline(
        challengeId: String,
        targetNarrator: NarratorType,
        studentText: String
    ) {
        val trimmed = studentText.trim()
        if (trimmed.split(Regex("\\s+")).size < 12) {
            _creativeEvaluation.value = EvaluationUiState.Error(
                "Scrivi almeno 12 parole prima di verificare la tua storia."
            )
            return
        }
        viewModelScope.launch {
            val eval = aiRepo.evaluateOfflineHeuristic(targetNarrator, trimmed)
            _creativeEvaluation.value = EvaluationUiState.Success(eval)
            localRepo.markCreativeChallengeCompleted(challengeId)
        }
    }

    fun markCreativeCompleted(challengeId: String) {
        viewModelScope.launch {
            localRepo.markCreativeChallengeCompleted(challengeId)
        }
    }

    fun markBonusScenarioCompleted(scenarioId: String) {
        viewModelScope.launch {
            localRepo.markBonusScenarioCompleted(scenarioId)
        }
    }

    fun recordFinalExamResult(percent: Int) {
        viewModelScope.launch {
            localRepo.recordFinalExamResult(percent)
        }
    }

    fun recordLimChallengePlayed(bonusXp: Int = 25) {
        viewModelScope.launch {
            localRepo.recordLimChallengePlayed(bonusXp)
        }
    }

    fun resetEntireJourney() {
        viewModelScope.launch {
            localRepo.resetAll()
            _povEvaluation.value = EvaluationUiState.Idle
            _creativeEvaluation.value = EvaluationUiState.Idle
            _statusBanner.value = "Percorso azzerato: puoi ricominciare da capo!"
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = LabDatabase.getInstance(context.applicationContext)
            return LabViewModel(
                localRepo = LocalProgressRepository(db.labDao()),
                aiRepo = NarratorAiFeedbackRepository()
            ) as T
        }
    }
}
