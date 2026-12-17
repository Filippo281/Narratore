package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NarratorExternalBg
import com.example.ui.theme.NarratorExternalColor
import com.example.ui.theme.NarratorInternalFixedBg
import com.example.ui.theme.NarratorInternalFixedColor
import com.example.ui.theme.NarratorInternalMultipleBg
import com.example.ui.theme.NarratorInternalMultipleColor
import com.example.ui.theme.NarratorInternalVariableBg
import com.example.ui.theme.NarratorInternalVariableColor
import com.example.ui.theme.NarratorOmniscientBg
import com.example.ui.theme.NarratorOmniscientColor

enum class NarratorType(
    val title: String,
    val shortTitle: String,
    val degreeBadge: String,
    val cameraTitle: String,
    val cameraDescription: String,
    val accentColor: Color,
    val containerColor: Color
) {
    OMNISCIENT(
        title = "Narratore onnisciente",
        shortTitle = "Onnisciente",
        degreeBadge = "Grado zero",
        cameraTitle = "Telecamera panoramica totale",
        cameraDescription = "Vede tutto dall'alto, conosce pensieri, ricordi e sentimenti di tutti i personaggi e può anticipare gli avvenimenti.",
        accentColor = NarratorOmniscientColor,
        containerColor = NarratorOmniscientBg
    ),
    INTERNAL_FIXED(
        title = "Narratore interno fisso",
        shortTitle = "Interno fisso",
        degreeBadge = "Primo grado • 1ª persona",
        cameraTitle = "Telecamera fissa sul protagonista",
        cameraDescription = "Segue sempre lo stesso personaggio che racconta in prima persona ciò che vede, pensa e prova.",
        accentColor = NarratorInternalFixedColor,
        containerColor = NarratorInternalFixedBg
    ),
    INTERNAL_MULTIPLE(
        title = "Narratore interno multiplo",
        shortTitle = "Interno multiplo",
        degreeBadge = "Primo grado • Più voci",
        cameraTitle = "Più telecamere in parallelo",
        cameraDescription = "Più personaggi raccontano separatamente in prima persona la propria versione dello stesso episodio.",
        accentColor = NarratorInternalMultipleColor,
        containerColor = NarratorInternalMultipleBg
    ),
    INTERNAL_VARIABLE(
        title = "Narratore interno variabile",
        shortTitle = "Interno variabile",
        degreeBadge = "Primo grado • Sguardo mobile",
        cameraTitle = "Telecamera che cambia personaggio",
        cameraDescription = "Un unico racconto cambia punto di vista durante la storia, passando dai pensieri e dagli occhi di un personaggio a quelli di un altro.",
        accentColor = NarratorInternalVariableColor,
        containerColor = NarratorInternalVariableBg
    ),
    EXTERNAL(
        title = "Narratore esterno",
        shortTitle = "Esterno",
        degreeBadge = "Osservatore oggettivo",
        cameraTitle = "Telecamera esterna fissa",
        cameraDescription = "Osserva la scena solo da fuori: registra azioni, gesti, dialoghi ed espressioni senza mai entrare nei pensieri.",
        accentColor = NarratorExternalColor,
        containerColor = NarratorExternalBg
    )
}

data class NarratorLesson(
    val type: NarratorType,
    val definition: String,
    val degreeExplanation: String,
    val features: List<String>,
    val exampleTitle: String,
    val exampleStory: String,
    val visualCue: String,
    val checkQuestion: String,
    val checkOptions: List<String>,
    val correctOptionIndex: Int,
    val checkExplanation: String
)

data class BoothVersion(
    val letter: String,
    val type: NarratorType,
    val subtitle: String,
    val storyText: String,
    val whoTells: String,
    val grammarPerson: String,
    val whatNarratorKnows: String,
    val whatReaderKnows: String
)

data class DetectiveCase(
    val id: Int,
    val title: String,
    val difficulty: Int, // 1 = Base, 2 = Intermedio, 3 = Esperto
    val topic: String,
    val passage: String,
    val correctType: NarratorType,
    val clues: List<String>,
    val explanation: String
)

data class MatchScenario(
    val id: String,
    val title: String,
    val subtitle: String,
    val premise: String,
    val excerpts: List<MatchExcerpt>
)

data class MatchExcerpt(
    val id: String,
    val correctType: NarratorType,
    val text: String,
    val clueNote: String
)

data class CreativeChallenge(
    val id: String,
    val code: String,
    val title: String,
    val targetNarrator: NarratorType,
    val prompt: String,
    val minWords: Int,
    val starters: List<String>,
    val selfCheckItems: List<String>
)

enum class ExamQuestionKind(val label: String) {
    MULTIPLE_CHOICE("Domanda teorica"),
    CLASSIFY_PASSAGE("Analisi di brano"),
    SPOT_ERROR("Caccia all'errore")
}

data class FinalExamQuestion(
    val id: Int,
    val kind: ExamQuestionKind,
    val topic: String,
    val prompt: String,
    val passage: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class BadgeItem(
    val id: String,
    val title: String,
    val description: String,
    val requiredCondition: String
)

data class CriterionFeedback(
    val criterion: String,
    val status: String, // "Ottimo", "Quasi", "Da migliorare"
    val comment: String
)

data class TextEvaluationResult(
    val encouragingSummary: String,
    val overallBadge: String,
    val criteria: List<CriterionFeedback>,
    val suggestions: List<String>,
    val sourceLabel: String
)
