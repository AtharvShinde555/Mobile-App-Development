package com.example.miniproject.data.model

import com.google.gson.annotations.SerializedName

data class Question(
    val id: Int,
    val subject: String,
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

// OpenTDB Models
data class TriviaResponse(
    @SerializedName("response_code") val responseCode: Int,
    @SerializedName("results") val results: List<TriviaQuestion>
)

data class TriviaQuestion(
    @SerializedName("category") val category: String,
    @SerializedName("type") val type: String,
    @SerializedName("difficulty") val difficulty: String,
    @SerializedName("question") val question: String,
    @SerializedName("correct_answer") val correctAnswer: String,
    @SerializedName("incorrect_answers") val incorrectAnswers: List<String>
)

// The Trivia API Models (Alternative API)
data class TheTriviaApiQuestion(
    val id: String,
    val question: TheTriviaApiText,
    val correctAnswer: String,
    val incorrectAnswers: List<String>,
    val category: String,
    val tags: List<String>,
    val difficulty: String
)

data class TheTriviaApiText(
    val text: String
)
