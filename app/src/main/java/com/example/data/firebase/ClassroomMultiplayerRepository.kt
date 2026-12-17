package com.example.data.firebase

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

@Keep
@IgnoreExtraProperties
data class ClassroomGame(
    val hostUid: String = "",
    val roomCode: String = "",
    val title: String = "",
    val status: String = "waiting",
    val currentQuestionIndex: Int = 0,
    val totalQuestions: Int = 8,
    val secondsPerQuestion: Int = 25,
    val teamCount: Int = 2,
    val teamRedName: String = "Squadra Rossa",
    val teamBlueName: String = "Squadra Blu",
    val teamGreenName: String = "Squadra Verde",
    val teamAmberName: String = "Squadra Oro",
    val teamRedScore: Int = 0,
    val teamBlueScore: Int = 0,
    val teamGreenScore: Int = 0,
    val teamAmberScore: Int = 0,
    val roundOpen: Boolean = false,
    val lastAnswerTeam: String = "",
    val lastAnswerCorrect: Boolean = false,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class ClassroomMultiplayerRepository(private val db: FirebaseFirestore) {

    // CRITICAL: Always initialize with R.string.firestore_database_id (never parameterless getInstance())
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Effettua l'accesso con Google per usare la modalità multiplayer online.")
        }
        return uid
    }

    fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString(6) {
            repeat(6) {
                append(chars[Random.nextInt(chars.length)])
            }
        }
    }

    fun observeMyRooms(): Flow<List<ClassroomGame>> = flow {
        val uid = requireUserId()
        val path = "classroom_games"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        doc.toObject(
                            ClassroomGame::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }.sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRoom(roomCode: String): Flow<ClassroomGame?> = flow {
        val uid = requireUserId()
        val normalized = roomCode.trim().uppercase()
        val path = "classroom_games/$normalized"
        emitAll(
            db.collection("classroom_games").document(normalized)
                .snapshots()
                .map { doc ->
                    if (!doc.exists()) null
                    else doc.toObject(
                        ClassroomGame::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createRoom(
        title: String,
        teamCount: Int,
        secondsPerQuestion: Int,
        totalQuestions: Int,
        teamRedName: String,
        teamBlueName: String,
        teamGreenName: String,
        teamAmberName: String
    ): Result<String> {
        val roomCode = generateRoomCode()
        val docPath = "classroom_games/$roomCode"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().ifBlank { "Sfida in Classe" }.take(80)
            val safeTeamCount = teamCount.coerceIn(2, 4)
            val safeSeconds = secondsPerQuestion.coerceIn(10, 60)
            val safeTotal = totalQuestions.coerceIn(1, 15)

            val payload = mapOf(
                "hostUid" to uid,
                "roomCode" to roomCode,
                "title" to cleanTitle,
                "status" to "waiting",
                "currentQuestionIndex" to 0,
                "totalQuestions" to safeTotal,
                "secondsPerQuestion" to safeSeconds,
                "teamCount" to safeTeamCount,
                "teamRedName" to teamRedName.trim().ifBlank { "Squadra Rossa" }.take(30),
                "teamBlueName" to teamBlueName.trim().ifBlank { "Squadra Blu" }.take(30),
                "teamGreenName" to teamGreenName.trim().ifBlank { "Squadra Verde" }.take(30),
                "teamAmberName" to teamAmberName.trim().ifBlank { "Squadra Oro" }.take(30),
                "teamRedScore" to 0,
                "teamBlueScore" to 0,
                "teamGreenScore" to 0,
                "teamAmberScore" to 0,
                "roundOpen" to false,
                "lastAnswerTeam" to "",
                "lastAnswerCorrect" to false,
                "memberUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("classroom_games").document(roomCode).set(payload).await()
            Result.success(roomCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinRoom(rawCode: String): Result<String> {
        val roomCode = rawCode.trim().uppercase()
        val docPath = "classroom_games/$roomCode"
        return try {
            val uid = requireUserId()
            require(roomCode.matches(Regex("^[A-Z0-9]{4,10}$"))) {
                "Inserisci un codice stanza valido (es. NAR42A)."
            }
            val docRef = db.collection("classroom_games").document(roomCode)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("Nessuna stanza trovata con codice $roomCode."))
            }
            val game = snap.toObject(
                ClassroomGame::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalStateException("Dati della stanza non validi."))

            if (uid !in game.memberUids) {
                if (game.status == "finished") {
                    return Result.failure(IllegalStateException("Questa sfida è già terminata."))
                }
                if (game.memberUids.size >= 30) {
                    return Result.failure(IllegalStateException("La stanza ha raggiunto il limite massimo di partecipanti."))
                }
                val updatedMembers = game.memberUids + uid
                docRef.update(
                    mapOf(
                        "memberUids" to updatedMembers,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(roomCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun startOrNextRound(roomCode: String, nextQuestionIndex: Int): Result<Unit> {
        val docPath = "classroom_games/$roomCode"
        return try {
            requireUserId()
            db.collection("classroom_games").document(roomCode).update(
                mapOf(
                    "status" to "active",
                    "currentQuestionIndex" to nextQuestionIndex.coerceIn(0, 20),
                    "roundOpen" to true,
                    "lastAnswerTeam" to "",
                    "lastAnswerCorrect" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitTeamAnswer(
        roomCode: String,
        teamIndex: Int,
        teamName: String,
        newTeamScore: Int,
        correct: Boolean
    ): Result<Unit> {
        val docPath = "classroom_games/$roomCode"
        return try {
            requireUserId()
            val scoreField = when (teamIndex) {
                0 -> "teamRedScore"
                1 -> "teamBlueScore"
                2 -> "teamGreenScore"
                else -> "teamAmberScore"
            }
            val safeScore = newTeamScore.coerceIn(0, 100000)
            db.collection("classroom_games").document(roomCode).update(
                mapOf(
                    scoreField to safeScore,
                    "roundOpen" to false,
                    "lastAnswerTeam" to teamName.take(30),
                    "lastAnswerCorrect" to correct,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun finishRoom(roomCode: String): Result<Unit> {
        val docPath = "classroom_games/$roomCode"
        return try {
            requireUserId()
            db.collection("classroom_games").document(roomCode).update(
                mapOf(
                    "status" to "finished",
                    "roundOpen" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncUserProgress(
        totalXp: Int,
        completedSections: Int,
        bestFinalScore: Int
    ): Result<Unit> {
        var docPath = "users/unauthenticated/progress/main"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid/progress/main"
            val payload = mapOf(
                "userId" to uid,
                "totalXp" to totalXp.coerceIn(0, 1000000),
                "completedSections" to completedSections.coerceIn(0, 10),
                "bestFinalScore" to bestFinalScore.coerceIn(0, 100),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("progress").document("main")
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
