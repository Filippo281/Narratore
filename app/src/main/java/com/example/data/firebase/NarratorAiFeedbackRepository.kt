package com.example.data.firebase

import android.util.Log
import com.example.model.CriterionFeedback
import com.example.model.NarratorType
import com.example.model.TextEvaluationResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "NarratorAiFeedback"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class NarratorAiFeedbackRepository {

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "overallBadge" to Schema.string(
                description = "Breve etichetta incoraggiante in italiano (es. 'Ottima prova!', 'Buon lavoro, ci sei quasi!', 'Ottimo spunto da rifinire')"
            ),
            "encouragingSummary" to Schema.string(
                description = "Messaggio caldo, chiaro e incoraggiante di 2-3 frasi adatto a uno studente di 12-13 anni, senza mai riscrivere il testo al posto suo."
            ),
            "criteria" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "criterion" to Schema.string(description = "Nome del criterio valutato"),
                        "status" to Schema.enumeration(
                            values = listOf("Ottimo", "Quasi", "Da migliorare"),
                            description = "Livello raggiunto per il singolo criterio"
                        ),
                        "comment" to Schema.string(description = "Breve osservazione concreta riferita al testo dello studente")
                    )
                ),
                description = "Valutazione dei 5 criteri narratologici richiesti"
            ),
            "suggestions" to Schema.array(
                items = Schema.string(),
                description = "2-3 consigli pratici e domande guida per aiutare lo studente a migliorare da solo, senza riscrivere il racconto."
            )
        )
    )

    private val teacherSystemInstruction = content {
        text(
            """
            Sei un docente di Italiano della scuola secondaria di primo grado (classe seconda, studenti di 12-13 anni), esperto di narratologia.
            Il tuo tono è sempre incoraggiante, chiaro, costruttivo e mai punitivo.
            REGOLE FONDAMENTALI:
            1. NON riscrivere mai il testo automaticamente al posto dello studente: offri solo osservazioni mirate, domande guida e spunti concreti per migliorare.
            2. Non dare una valutazione definitiva basata su un solo criterio: considera l'insieme dei 5 criteri (coerenza con il narratore scelto, persona grammaticale, coerenza del punto di vista, informazioni accessibili al narratore, coerenza narrativa).
            3. Mantieni massima precisione terminologica:
               - Narratore onnisciente (grado zero): in 3ª persona, conosce i pensieri/sentimenti di tutti i personaggi e può anticipare eventi.
               - Narratore interno fisso: in 1ª persona, un solo personaggio racconta ciò che vede, pensa e prova (non può sapere con certezza cosa pensano gli altri!).
               - Narratore interno multiplo: più personaggi raccontano separatamente in 1ª persona la propria versione.
               - Narratore interno variabile: cambia punto di vista durante lo stesso racconto passando dai pensieri di un personaggio a quelli di un altro.
               - Narratore esterno: osserva solo da fuori azioni, gesti, parole ed espressioni, SENZA entrare nei pensieri o nei sentimenti nascosti.
            4. Rispondi sempre in italiano semplice e coinvolgente, rispettando esattamente lo schema JSON richiesto.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = evaluationSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = teacherSystemInstruction
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = teacherSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun runStreamingJsonWithFallback(prompt: String): String {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                val buffer = StringBuilder()
                primaryModel.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }

        return withTimeout(FALLBACK_TIMEOUT_MS) {
            val buffer = StringBuilder()
            fallbackModel.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
    }

    suspend fun evaluateWithGemini(
        taskDescription: String,
        targetNarrator: NarratorType,
        studentText: String
    ): Result<TextEvaluationResult> {
        val prompt = """
            CONSEGNA: $taskDescription
            TIPO DI NARRATORE RICHIESTO: ${targetNarrator.title} (${targetNarrator.degreeBadge})
            DESCRIZIONE DEL NARRATORE: ${targetNarrator.cameraDescription}

            TESTO SCRITTO DALLO STUDENTE:
            \"\"\"
            $studentText
            \"\"\"

            Analizza il testo dello studente valutando ESATTAMENTE questi 5 criteri:
            1. Coerenza con il tipo di narratore scelto
            2. Uso corretto della persona grammaticale
            3. Coerenza del punto di vista
            4. Informazioni accessibili al narratore
            5. Coerenza narrativa complessiva

            Ricorda: NON riscrivere il testo al posto dello studente, ma dai consigli incoraggianti e domande guida per aiutarlo a migliorarlo.
        """.trimIndent()

        return try {
            val jsonString = runStreamingJsonWithFallback(prompt)
            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Il docente AI ha restituito una risposta vuota."))
            }
            val json = JSONObject(jsonString)
            val overallBadge = json.optString("overallBadge", "Buon lavoro!")
            val summary = json.optString("encouragingSummary", "Ottimo impegno nella scrittura!")
            val criteriaArr = json.optJSONArray("criteria")
            val criteriaList = buildList {
                if (criteriaArr != null) {
                    for (i in 0 until criteriaArr.length()) {
                        val obj = criteriaArr.getJSONObject(i)
                        add(
                            CriterionFeedback(
                                criterion = obj.optString("criterion", "Criterio ${i + 1}"),
                                status = obj.optString("status", "Quasi"),
                                comment = obj.optString("comment", "")
                            )
                        )
                    }
                }
            }
            val suggArr = json.optJSONArray("suggestions")
            val suggestions = buildList {
                if (suggArr != null) {
                    for (i in 0 until suggArr.length()) {
                        add(suggArr.getString(i))
                    }
                }
            }
            Result.success(
                TextEvaluationResult(
                    encouragingSummary = summary,
                    overallBadge = overallBadge,
                    criteria = criteriaList,
                    suggestions = suggestions,
                    sourceLabel = "Feedback docente AI"
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini evaluation timed out", e)
            Result.failure(
                IllegalStateException("La verifica AI ha impiegato troppo tempo. Riprova tra qualche secondo oppure usa la verifica offline rapida.")
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini evaluation failed", e)
            Result.failure(e)
        }
    }

    /**
     * Explicit offline classroom rule-based check so the app works reliably even without internet.
     */
    fun evaluateOfflineHeuristic(
        targetNarrator: NarratorType,
        studentText: String
    ): TextEvaluationResult {
        val text = studentText.trim()
        val lower = text.lowercase()
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        val wordCount = words.size

        val firstPersonMarkers = Regex("\\b(io|mi|mio|mia|miei|mie|ho|sono|entro|poso|guardo|penso|sento|avevo|entrai|posai|dissi|pensai|vidi|sapevo)\\b")
        val firstPersonHits = firstPersonMarkers.findAll(lower).count()

        val innerThoughtMarkers = Regex("\\b(pensava|pensò|sapeva|sentiva|temeva|sperava|ricordava|si chiese|dentro di sé|nel profondo|non sapeva che|in cuor suo|immaginava|provava)\\b")
        val innerThoughtHits = innerThoughtMarkers.findAll(lower).count()

        val futureAnticipationMarkers = Regex("\\b(non sapeva ancora|di lì a poco|più tardi avrebbe|presto avrebbe|un giorno avrebbe|ancora non immaginava)\\b")
        val anticipationHits = futureAnticipationMarkers.findAll(lower).count()

        val multiVoiceMarkers = Regex("(elena:|professore:|prof:|versione di|punto di vista di|---)")
        val hasMultiVoiceHeaders = multiVoiceMarkers.containsMatchIn(lower) || text.split("\n\n").size >= 2

        val criteria = mutableListOf<CriterionFeedback>()
        val tips = mutableListOf<String>()

        when (targetNarrator) {
            NarratorType.OMNISCIENT -> {
                val p3Ok = firstPersonHits == 0
                criteria += CriterionFeedback(
                    "Uso della persona grammaticale",
                    if (p3Ok) "Ottimo" else "Da migliorare",
                    if (p3Ok) "Hai usato correttamente la terza persona." else "Ci sono verbi o pronomi in prima persona: il narratore onnisciente di solito narra in terza persona."
                )
                criteria += CriterionFeedback(
                    "Accesso ai pensieri e anticipazioni",
                    if (innerThoughtHits >= 2 || anticipationHits >= 1) "Ottimo" else "Quasi",
                    if (innerThoughtHits >= 2) "Bene! Fai conoscere al lettore i pensieri o i sentimenti dei personaggi."
                    else "Prova a entrare nella mente di più personaggi (Elena, il professore, i compagni) e magari ad anticipare qualcosa."
                )
                if (innerThoughtHits < 2) tips += "Chiediti: cosa sta pensando il professore mentre guarda Elena? E cosa prova Elena mentre cammina verso l'ultimo banco?"
                if (anticipationHits == 0) tips += "Per rendere il narratore davvero onnisciente (grado zero), puoi aggiungere un piccolo indizio sul futuro, come «nessuno sapeva ancora che...»."
            }
            NarratorType.INTERNAL_FIXED -> {
                val p1Ok = firstPersonHits >= 2
                criteria += CriterionFeedback(
                    "Uso della prima persona",
                    if (p1Ok) "Ottimo" else "Da migliorare",
                    if (p1Ok) "La voce di Elena in prima persona è ben riconoscibile." else "Aggiungi verbi e pronomi in prima persona (io, mi, mio, ho, sento) per far parlare Elena."
                )
                criteria += CriterionFeedback(
                    "Limite del punto di vista",
                    if (innerThoughtHits <= 1) "Ottimo" else "Quasi",
                    if (innerThoughtHits <= 1) "Rispetti lo sguardo di un solo personaggio." else "Attenzione: Elena non può leggere con certezza la mente del professore o dei compagni, può solo fare ipotesi!"
                )
                if (!p1Ok) tips += "Trasforma le frasi da «Elena entra» a «Entro in classe...» raccontando ciò che vedi con i suoi occhi."
                if (innerThoughtHits > 1) tips += "Se descrivi gli altri, usa espressioni come «sembrava arrabbiato» oppure «forse pensavano che...»."
            }
            NarratorType.INTERNAL_MULTIPLE -> {
                criteria += CriterionFeedback(
                    "Presenza di più voci",
                    if (hasMultiVoiceHeaders) "Ottimo" else "Da migliorare",
                    if (hasMultiVoiceHeaders) "Si distinguono più blocchi/versioni dello stesso episodio." else "Separa chiaramente le due versioni (es. «ELENA: ...» e «IL PROFESSORE: ...»)."
                )
                criteria += CriterionFeedback(
                    "Uso della prima persona",
                    if (firstPersonHits >= 3) "Ottimo" else "Quasi",
                    if (firstPersonHits >= 3) "Entrambi i personaggi sembrano raccontare in prima persona." else "Verifica che sia Elena sia il professore usino la prima persona («io», «mi», «ho»)."
                )
                if (!hasMultiVoiceHeaders) tips += "Dividi il testo in due paragrafi con il nome del personaggio che parla all'inizio di ciascuna versione."
                tips += "Fai emergere una piccola differenza tra come Elena vive il ritardo e come lo interpreta il professore."
            }
            NarratorType.INTERNAL_VARIABLE -> {
                val paragraphs = text.split("\n").filter { it.isNotBlank() }.size
                criteria += CriterionFeedback(
                    "Passaggio del punto di vista",
                    if (paragraphs >= 2 || innerThoughtHits >= 2) "Ottimo" else "Quasi",
                    if (paragraphs >= 2) "Il testo è organizzato in momenti distinti in cui lo sguardo può spostarsi." else "Prova a dividere il racconto in 2-3 capoversi, passando dallo sguardo di Elena a quello del professore o di un compagno."
                )
                criteria += CriterionFeedback(
                    "Coerenza del focus interno",
                    if (innerThoughtHits >= 1) "Ottimo" else "Quasi",
                    if (innerThoughtHits >= 1) "Mostri le percezioni interne dei personaggi su cui si posa la telecamera." else "Aggiungi pensieri o sensazioni prima di un personaggio e poi di un altro."
                )
                tips += "Segnala il cambio di «telecamera» andando a capo quando passi dal punto di vista di Elena a quello del professore o di un compagno."
            }
            NarratorType.EXTERNAL -> {
                val noThoughts = innerThoughtHits == 0
                val p3Ok = firstPersonHits == 0
                criteria += CriterionFeedback(
                    "Sguardo solo dall'esterno",
                    if (noThoughts) "Ottimo" else "Da migliorare",
                    if (noThoughts) "Bravissimo! Non sei entrato nei pensieri dei personaggi." else "Attenzione: compaiono verbi legati a pensieri o sentimenti interni. La telecamera esterna riprende solo ciò che si vede e si sente!"
                )
                criteria += CriterionFeedback(
                    "Uso della terza persona oggettiva",
                    if (p3Ok) "Ottimo" else "Da migliorare",
                    if (p3Ok) "La terza persona mantiene la giusta distanza oggettiva." else "Evita la prima persona: il narratore esterno non partecipa alla scena."
                )
                if (!noThoughts) tips += "Sostituisci pensieri e sentimenti (es. «era nervosa») con gesti visibili (es. «tamburellava le dita sul banco»)."
                tips += "Aggiungi dettagli sonori o visivi: il rumore della porta, lo sguardo del prof, il fruscio degli zaini."
            }
        }

        val lengthStatus = when {
            wordCount >= 35 -> "Ottimo"
            wordCount >= 18 -> "Quasi"
            else -> "Da migliorare"
        }
        criteria += CriterionFeedback(
            "Ricchezza e coerenza narrativa",
            lengthStatus,
            "Hai scritto $wordCount parole. " + if (wordCount >= 35) "Il brano è ben sviluppato e completo." else "Prova ad arricchire ancora un po' la scena con dettagli coerenti."
        )
        if (wordCount < 35) tips += "Prova ad aggiungere almeno 2-3 frasi in più per sviluppare meglio la scena di Elena in classe."

        val ottimoCount = criteria.count { it.status == "Ottimo" }
        val badge = when {
            ottimoCount >= 3 -> "Ottima trasformazione!"
            ottimoCount >= 2 -> "Buon lavoro, ci sei quasi!"
            else -> "Buon inizio: rifiniamo qualche dettaglio!"
        }
        val summary = "Hai svolto la prova con il ${targetNarrator.title.lowercase()} ($wordCount parole). " +
            "Controlla i criteri qui sotto e usa i suggerimenti per rendere il tuo punto di vista ancora più preciso!"

        return TextEvaluationResult(
            encouragingSummary = summary,
            overallBadge = badge,
            criteria = criteria,
            suggestions = tips.distinct().take(3),
            sourceLabel = "Analisi rapida offline"
        )
    }
}
