package com.example.miniproject.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(tableName = "quiz_results")
data class QuizResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val level: Int, // 1: Easy, 2: Medium, 3: Hard, 0: Master
    val score: Int,
    val totalQuestions: Int,
    val date: Long = System.currentTimeMillis(),
    val questionAnalysesJson: String, // Stores analysis of each question
    val location: String? = null // Store GPS location as "Lat, Long"
)

@Entity(tableName = "subject_progress")
data class SubjectProgress(
    @PrimaryKey val subject: String,
    val unlockedLevel: Int = 1 // 1, 2, or 3
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single user profile
    val username: String = "Guest",
    val profileImageUri: String? = null,
    val lastScore: Int = 0,
    val isLoggedIn: Boolean = false
)

data class QuestionAnalysis(
    val question: String,
    val selectedAnswer: String,
    val correctAnswer: String,
    val isCorrect: Boolean,
    val explanation: String
)

class Converters {
    @TypeConverter
    fun fromAnalysisList(value: List<QuestionAnalysis>): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toAnalysisList(value: String): List<QuestionAnalysis> {
        val listType = object : TypeToken<List<QuestionAnalysis>>() {}.type
        return Gson().fromJson(value, listType)
    }
}
