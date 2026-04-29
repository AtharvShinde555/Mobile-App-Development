package com.example.miniproject.data.repository

import com.example.miniproject.data.local.QuizDao
import com.example.miniproject.data.local.QuizResult
import com.example.miniproject.data.model.Question
import com.example.miniproject.data.remote.RetrofitInstance
import com.example.miniproject.data.local.LocalQuestions
import android.text.Html

class QuizRepository(private val quizDao: QuizDao) {

    suspend fun fetchQuestions(subject: String, level: Int): List<Question> {
        return try {
            when (subject) {
                "Master Quiz" -> fetchFromOpenTDB(null, "medium", 50)
                "Verbal Aptitude" -> fetchFromTheTriviaApi("language_and_literature", 20)
                "Numeric Aptitude" -> fetchFromOpenTDB(19, "medium", 20) // 19 is Mathematics
                else -> {
                    // For specific engineering subjects, we can use a mix or mapping
                    fetchFromOpenTDB(18, getDifficultyString(level), 20)
                }
            }
        } catch (e: Exception) {
            // Fallback to local if API fails
            LocalQuestions.getQuestions(subject, level)
        }
    }

    private suspend fun fetchFromOpenTDB(categoryId: Int?, difficulty: String, amount: Int): List<Question> {
        val response = RetrofitInstance.triviaApi.getQuestions(
            amount = amount,
            category = categoryId,
            difficulty = difficulty
        )
        return response.results.map { trivia ->
            val options = (trivia.incorrectAnswers + trivia.correctAnswer).shuffled()
            Question(
                id = trivia.question.hashCode(),
                subject = trivia.category,
                question = Html.fromHtml(trivia.question, Html.FROM_HTML_MODE_LEGACY).toString(),
                options = options.map { Html.fromHtml(it, Html.FROM_HTML_MODE_LEGACY).toString() },
                correctAnswerIndex = options.indexOf(trivia.correctAnswer),
                explanation = "The correct answer is ${trivia.correctAnswer}. Category: ${trivia.category}"
            )
        }
    }

    private suspend fun fetchFromTheTriviaApi(category: String, limit: Int): List<Question> {
        val response = RetrofitInstance.theTriviaApi.getQuestions(
            limit = limit,
            categories = category
        )
        return response.map { trivia ->
            val options = (trivia.incorrectAnswers + trivia.correctAnswer).shuffled()
            Question(
                id = trivia.id.hashCode(),
                subject = trivia.category,
                question = trivia.question.text,
                options = options,
                correctAnswerIndex = options.indexOf(trivia.correctAnswer),
                explanation = "Category: ${trivia.category}"
            )
        }
    }

    private fun getDifficultyString(level: Int): String {
        return when (level) {
            1 -> "easy"
            2 -> "medium"
            3 -> "hard"
            else -> "medium"
        }
    }

    suspend fun saveResult(result: QuizResult) {
        quizDao.insertResult(result)
    }

    suspend fun getAllResults(): List<QuizResult> {
        return quizDao.getAllResults()
    }

    suspend fun getTotalScore(): Int {
        return quizDao.getTotalScore() ?: 0
    }
}
