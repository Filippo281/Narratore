package com.example.data.local

import com.example.model.NarratorType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class LabProgressState(
    val xp: Int = 0,
    val learnedNarrators: Set<String> = emptySet(),
    val boothVisited: Set<String> = emptySet(),
    val boothCompared: Boolean = false,
    val detectiveSolved: Set<Int> = emptySet(),
    val detectiveCorrectCount: Int = 0,
    val povCompletedModes: Set<String> = emptySet(),
    val creativeCompleted: Set<String> = emptySet(),
    val bonusMatchCompleted: Set<String> = emptySet(),
    val finalExamCompleted: Boolean = false,
    val finalExamBestPercent: Int = 0,
    val limChallengesPlayed: Int = 0
) {
    val section1Done: Boolean get() = learnedNarrators.size >= 5
    val section2Done: Boolean get() = boothVisited.size >= 3 || boothCompared
    val section3Done: Boolean get() = detectiveSolved.size >= 10
    val section4Done: Boolean get() = povCompletedModes.isNotEmpty()
    val section5Done: Boolean get() = creativeCompleted.isNotEmpty()
    val section6Done: Boolean get() = finalExamCompleted

    val completedSectionsCount: Int
        get() = listOf(
            section1Done,
            section2Done,
            section3Done,
            section4Done,
            section5Done,
            section6Done
        ).count { it }

    val overallProgress: Float
        get() = (
            (learnedNarrators.size.coerceAtMost(5) / 5f) +
                ((boothVisited.size.coerceAtMost(5) / 5f) * 0.7f + if (boothCompared) 0.3f else 0f) +
                (detectiveSolved.size.coerceAtMost(15) / 15f) +
                (povCompletedModes.size.coerceAtMost(2) / 2f) +
                (creativeCompleted.size.coerceAtMost(3) / 3f) +
                (if (finalExamCompleted) 1f else 0f)
            ) / 6f

    val levelNumber: Int
        get() = when {
            xp >= 600 -> 5
            xp >= 400 -> 4
            xp >= 240 -> 3
            xp >= 100 -> 2
            else -> 1
        }

    val levelTitle: String
        get() = when (levelNumber) {
            5 -> "Regista della Narrazione"
            4 -> "Detective Esperto"
            3 -> "Esploratore del Punto di Vista"
            2 -> "Apprendista Narratore"
            else -> "Lettore Curioso"
        }

    val unlockedBadgeIds: Set<String>
        get() = buildSet {
            if (learnedNarrators.size >= 5) add("occhio_narratore")
            if (detectiveCorrectCount >= 8) add("detective_pov")
            if (povCompletedModes.contains(NarratorType.INTERNAL_FIXED.name) ||
                creativeCompleted.contains("challenge_b")
            ) add("maestro_prima_persona")
            if (boothCompared || bonusMatchCompleted.isNotEmpty()) add("regista_narrazione")
            if (creativeCompleted.contains("challenge_a") ||
                povCompletedModes.contains(NarratorType.OMNISCIENT.name)
            ) add("scrittore_onnisciente")
            if (finalExamBestPercent >= 75) add("campione_verifica")
            if (limChallengesPlayed >= 1) add("campione_lim")
        }
}

class LocalProgressRepository(private val dao: LabDao) {

    val progressFlow: Flow<LabProgressState> = dao.observeProgress().map { entity ->
        entity?.toState() ?: LabProgressState()
    }

    val savedTextsFlow: Flow<Map<String, StudentTextEntity>> = dao.observeAllTexts().map { list ->
        list.associateBy { it.key }
    }

    private suspend fun updateProgress(transform: (LabProgressState) -> LabProgressState) {
        val current = dao.getProgressOnce()?.toState() ?: LabProgressState()
        val updated = transform(current)
        dao.saveProgress(updated.toEntity())
    }

    suspend fun markNarratorLearned(type: NarratorType) {
        updateProgress { state ->
            val added = type.name !in state.learnedNarrators
            state.copy(
                learnedNarrators = state.learnedNarrators + type.name,
                xp = if (added) state.xp + 20 else state.xp
            )
        }
    }

    suspend fun markBoothVersionVisited(type: NarratorType) {
        updateProgress { state ->
            val added = type.name !in state.boothVisited
            state.copy(
                boothVisited = state.boothVisited + type.name,
                xp = if (added) state.xp + 10 else state.xp
            )
        }
    }

    suspend fun markBoothCompared() {
        updateProgress { state ->
            val firstTime = !state.boothCompared
            state.copy(
                boothCompared = true,
                xp = if (firstTime) state.xp + 25 else state.xp
            )
        }
    }

    suspend fun recordDetectiveAnswer(caseId: Int, correct: Boolean) {
        updateProgress { state ->
            if (caseId in state.detectiveSolved) return@updateProgress state
            state.copy(
                detectiveSolved = state.detectiveSolved + caseId,
                detectiveCorrectCount = state.detectiveCorrectCount + if (correct) 1 else 0,
                xp = state.xp + if (correct) 10 else 0
            )
        }
    }

    suspend fun resetDetectiveProgress() {
        updateProgress { state ->
            state.copy(detectiveSolved = emptySet(), detectiveCorrectCount = 0)
        }
    }

    suspend fun markPovModeCompleted(type: NarratorType) {
        updateProgress { state ->
            val added = type.name !in state.povCompletedModes
            state.copy(
                povCompletedModes = state.povCompletedModes + type.name,
                xp = if (added) state.xp + 30 else state.xp
            )
        }
    }

    suspend fun markCreativeChallengeCompleted(challengeId: String) {
        updateProgress { state ->
            val added = challengeId !in state.creativeCompleted
            state.copy(
                creativeCompleted = state.creativeCompleted + challengeId,
                xp = if (added) state.xp + 35 else state.xp
            )
        }
    }

    suspend fun markBonusScenarioCompleted(scenarioId: String) {
        updateProgress { state ->
            val added = scenarioId !in state.bonusMatchCompleted
            state.copy(
                bonusMatchCompleted = state.bonusMatchCompleted + scenarioId,
                xp = if (added) state.xp + 30 else state.xp
            )
        }
    }

    suspend fun recordFinalExamResult(percent: Int) {
        updateProgress { state ->
            val bonusXp = if (!state.finalExamCompleted) 50 else if (percent > state.finalExamBestPercent) 20 else 0
            state.copy(
                finalExamCompleted = true,
                finalExamBestPercent = maxOf(state.finalExamBestPercent, percent),
                xp = state.xp + bonusXp
            )
        }
    }

    suspend fun recordLimChallengePlayed(bonusXp: Int = 25) {
        updateProgress { state ->
            state.copy(
                limChallengesPlayed = state.limChallengesPlayed + 1,
                xp = state.xp + bonusXp
            )
        }
    }

    suspend fun saveStudentText(key: String, text: String, selfChecks: Set<Int> = emptySet()) {
        dao.saveText(
            StudentTextEntity(
                key = key,
                content = text,
                selfCheckCsv = selfChecks.sorted().joinToString(","),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetAll() {
        dao.clearProgress()
        dao.clearTexts()
    }
}

private fun String.toStringSet(): Set<String> =
    if (isBlank()) emptySet() else split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

private fun String.toIntSet(): Set<Int> =
    if (isBlank()) emptySet() else split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

private fun LabProgressEntity.toState(): LabProgressState = LabProgressState(
    xp = xp,
    learnedNarrators = learnedNarratorsCsv.toStringSet(),
    boothVisited = boothVisitedCsv.toStringSet(),
    boothCompared = boothCompared,
    detectiveSolved = detectiveSolvedCsv.toIntSet(),
    detectiveCorrectCount = detectiveCorrectCount,
    povCompletedModes = povCompletedModesCsv.toStringSet(),
    creativeCompleted = creativeCompletedCsv.toStringSet(),
    bonusMatchCompleted = bonusMatchCompletedCsv.toStringSet(),
    finalExamCompleted = finalExamCompleted,
    finalExamBestPercent = finalExamBestPercent,
    limChallengesPlayed = limChallengesPlayed
)

private fun LabProgressState.toEntity(): LabProgressEntity = LabProgressEntity(
    id = 1,
    xp = xp,
    learnedNarratorsCsv = learnedNarrators.joinToString(","),
    boothVisitedCsv = boothVisited.joinToString(","),
    boothCompared = boothCompared,
    detectiveSolvedCsv = detectiveSolved.sorted().joinToString(","),
    detectiveCorrectCount = detectiveCorrectCount,
    povCompletedModesCsv = povCompletedModes.joinToString(","),
    creativeCompletedCsv = creativeCompleted.joinToString(","),
    bonusMatchCompletedCsv = bonusMatchCompleted.joinToString(","),
    finalExamCompleted = finalExamCompleted,
    finalExamBestPercent = finalExamBestPercent,
    limChallengesPlayed = limChallengesPlayed
)
