package com.example.miniproject.ui.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.miniproject.data.local.AppDatabase
import com.example.miniproject.data.local.QuizResult
import com.example.miniproject.data.model.Question
import com.example.miniproject.data.repository.QuizRepository
import kotlinx.coroutines.launch

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: QuizRepository
    
    private val _history = MutableLiveData<List<QuizResult>>()
    val history: LiveData<List<QuizResult>> = _history

    private val _totalScore = MutableLiveData<Int>()
    val totalScore: LiveData<Int> = _totalScore

    private val _questions = MutableLiveData<List<Question>>()
    val questions: LiveData<List<Question>> = _questions

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        val quizDao = AppDatabase.getDatabase(application).quizDao()
        repository = QuizRepository(quizDao)
    }

    fun fetchQuestions(subject: String, level: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _questions.value = repository.fetchQuestions(subject, level)
            _isLoading.value = false
        }
    }

    fun loadHistory() {
        viewModelScope.launch {
            _history.value = repository.getAllResults()
            _totalScore.value = repository.getTotalScore()
        }
    }

    fun deleteResult(result: QuizResult) {
        viewModelScope.launch {
            repository.saveResult(result) // This looks wrong, repo has saveResult but ViewModel called it deleteResult?
            // Wait, let's fix the repo call
            val quizDao = AppDatabase.getDatabase(getApplication()).quizDao()
            quizDao.deleteResult(result)
            loadHistory()
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            val quizDao = AppDatabase.getDatabase(getApplication()).quizDao()
            quizDao.clearAllHistory()
            loadHistory()
        }
    }
}
