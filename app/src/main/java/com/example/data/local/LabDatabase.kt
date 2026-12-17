package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "lab_progress")
data class LabProgressEntity(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 0,
    val learnedNarratorsCsv: String = "",
    val boothVisitedCsv: String = "",
    val boothCompared: Boolean = false,
    val detectiveSolvedCsv: String = "",
    val detectiveCorrectCount: Int = 0,
    val povCompletedModesCsv: String = "",
    val creativeCompletedCsv: String = "",
    val bonusMatchCompletedCsv: String = "",
    val finalExamCompleted: Boolean = false,
    val finalExamBestPercent: Int = 0,
    val limChallengesPlayed: Int = 0
)

@Entity(tableName = "student_texts")
data class StudentTextEntity(
    @PrimaryKey val key: String,
    val content: String,
    val selfCheckCsv: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface LabDao {
    @Query("SELECT * FROM lab_progress WHERE id = 1")
    fun observeProgress(): Flow<LabProgressEntity?>

    @Query("SELECT * FROM lab_progress WHERE id = 1")
    suspend fun getProgressOnce(): LabProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: LabProgressEntity)

    @Query("SELECT * FROM student_texts")
    fun observeAllTexts(): Flow<List<StudentTextEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveText(entry: StudentTextEntity)

    @Query("DELETE FROM lab_progress")
    suspend fun clearProgress()

    @Query("DELETE FROM student_texts")
    suspend fun clearTexts()
}

@Database(
    entities = [LabProgressEntity::class, StudentTextEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LabDatabase : RoomDatabase() {
    abstract fun labDao(): LabDao

    companion object {
        @Volatile
        private var INSTANCE: LabDatabase? = null

        fun getInstance(context: Context): LabDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LabDatabase::class.java,
                    "chi_racconta_lab.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
