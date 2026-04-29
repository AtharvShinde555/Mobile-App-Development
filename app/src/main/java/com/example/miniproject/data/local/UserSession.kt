package com.example.miniproject.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserSession(context: Context) {
    private val quizDao = AppDatabase.getDatabase(context).quizDao()

    private suspend fun getProfile(): UserProfile = withContext(Dispatchers.IO) {
        quizDao.getUserProfile() ?: UserProfile()
    }

    suspend fun saveUsername(username: String) = withContext(Dispatchers.IO) {
        val profile = getProfile().copy(username = username)
        quizDao.saveUserProfile(profile)
    }

    suspend fun getUsername(): String = withContext(Dispatchers.IO) {
        getProfile().username
    }

    suspend fun saveProfileImage(uri: String) = withContext(Dispatchers.IO) {
        val profile = getProfile().copy(profileImageUri = uri)
        quizDao.saveUserProfile(profile)
    }

    suspend fun getProfileImage(): String? = withContext(Dispatchers.IO) {
        getProfile().profileImageUri
    }

    suspend fun saveLastScore(score: Int) = withContext(Dispatchers.IO) {
        val profile = getProfile().copy(lastScore = score)
        quizDao.saveUserProfile(profile)
    }

    suspend fun getLastScore(): Int = withContext(Dispatchers.IO) {
        getProfile().lastScore
    }

    suspend fun setLoggedIn(isLoggedIn: Boolean) = withContext(Dispatchers.IO) {
        val profile = getProfile().copy(isLoggedIn = isLoggedIn)
        quizDao.saveUserProfile(profile)
    }

    suspend fun isLoggedIn(): Boolean = withContext(Dispatchers.IO) {
        getProfile().isLoggedIn
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        quizDao.clearUserProfile()
        // Initialize a clean guest profile
        quizDao.saveUserProfile(UserProfile())
    }
}
