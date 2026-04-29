package com.example.miniproject.data.local

import androidx.room.*

@Dao
interface QuizDao {
    @Insert
    suspend fun insertResult(result: QuizResult)

    @Delete
    suspend fun deleteResult(result: QuizResult)

    @Query("DELETE FROM quiz_results")
    suspend fun clearAllHistory()

    @Query("SELECT * FROM quiz_results ORDER BY date DESC")
    suspend fun getAllResults(): List<QuizResult>

    @Query("SELECT SUM(score) FROM quiz_results")
    suspend fun getTotalScore(): Int?

    @Query("SELECT * FROM subject_progress WHERE subject = :subject")
    suspend fun getProgress(subject: String): SubjectProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateProgress(progress: SubjectProgress)

    @Query("SELECT * FROM quiz_results WHERE subject = :subject AND level = :level ORDER BY score DESC LIMIT 1")
    suspend fun getBestScore(subject: String, level: Int): QuizResult?

    // User Profile Room Operations
    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getUserProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfile)

    @Query("UPDATE user_profile SET isLoggedIn = :isLoggedIn WHERE id = 1")
    suspend fun setLoggedIn(isLoggedIn: Boolean)

    @Query("DELETE FROM user_profile")
    suspend fun clearUserProfile()
}
