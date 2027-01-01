package com.example.natureshot.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.natureshot.data.model.User
import com.example.natureshot.data.repository.NatureShotRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class AuthViewModel(private val repository: NatureShotRepository) : ViewModel() {

    val currentUser: StateFlow<User?> = repository.currentUser

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun login(email: String, password: String, onResult: (Result<User>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val res = repository.login(email, password)
            _isLoading.value = false
            res.onFailure { _errorMessage.value = it.message }
            onResult(res)
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        whatsappNumber: String? = null,
        bio: String? = null,
        onResult: (Result<User>) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val res = repository.register(name, email, password, whatsappNumber, bio)
            _isLoading.value = false
            res.onFailure { _errorMessage.value = it.message }
            onResult(res)
        }
    }

    fun logout(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.logout()
            _isLoading.value = false
            onComplete()
        }
    }

    fun updateProfile(name: String?, bio: String?, whatsappNumber: String?, onResult: (Result<User>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val res = repository.updateProfile(name, bio, whatsappNumber)
            _isLoading.value = false
            res.onFailure { _errorMessage.value = it.message }
            onResult(res)
        }
    }

    fun updateProfileWithAvatar(
        avatarFile: File?,
        name: String?,
        bio: String?,
        whatsappNumber: String?,
        onResult: (Result<User>) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val res = repository.updateProfileWithAvatar(avatarFile, name, bio, whatsappNumber)
            _isLoading.value = false
            res.onFailure { _errorMessage.value = it.message }
            onResult(res)
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val res = repository.changePassword(currentPassword, newPassword)
            _isLoading.value = false
            res.onFailure { _errorMessage.value = it.message }
            onResult(res)
        }
    }

    class Factory(private val repository: NatureShotRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(repository) as T
        }
    }
}
