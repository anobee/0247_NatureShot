package com.example.natureshot.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.natureshot.data.model.AdminStats
import com.example.natureshot.data.model.Comment
import com.example.natureshot.data.model.Photo
import com.example.natureshot.data.model.Report
import com.example.natureshot.data.model.User
import com.example.natureshot.data.repository.NatureShotRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: NatureShotRepository) : ViewModel() {

    val stats: StateFlow<AdminStats?> = repository.adminStats
    val users: StateFlow<List<User>> = repository.adminUsers
    val photos: StateFlow<List<Photo>> = repository.photos
    val comments: StateFlow<List<Comment>> = repository.comments
    val reports: StateFlow<List<Report>> = repository.adminReports

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun fetchStats() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.fetchAdminDashboardStats()
            _isLoading.value = false
        }
    }

    fun fetchUsers(search: String? = null, role: String? = null, isActive: Boolean? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.fetchAdminUsers(search, role, isActive)
            _isLoading.value = false
        }
    }

    fun updateUser(userId: Long, isActive: Boolean?, role: String?, onResult: (Result<User>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.updateAdminUser(userId, isActive, role)
            _isLoading.value = false
            onResult(res)
        }
    }

    fun deleteUser(userId: Long, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.deleteAdminUser(userId)
            _isLoading.value = false
            onResult(res)
        }
    }

    fun deletePhoto(photoId: Long, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.deleteAdminPhoto(photoId)
            _isLoading.value = false
            onResult(res)
        }
    }

    fun deleteComment(commentId: Long, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.deleteComment(commentId)
            _isLoading.value = false
            onResult(res)
        }
    }

    fun fetchReports(status: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.fetchAdminReports(status)
            _isLoading.value = false
        }
    }

    fun reviewReport(reportId: Long, status: String, deletePhoto: Boolean?, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.reviewAdminReport(reportId, status, deletePhoto)
            _isLoading.value = false
            onResult(res)
        }
    }

    class Factory(private val repository: NatureShotRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AdminViewModel(repository) as T
        }
    }
}
