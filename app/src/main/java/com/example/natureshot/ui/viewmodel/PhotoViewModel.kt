package com.example.natureshot.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.natureshot.data.model.Comment
import com.example.natureshot.data.model.Photo
import com.example.natureshot.data.repository.NatureShotRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class PhotoViewModel(private val repository: NatureShotRepository) : ViewModel() {

    val photos: StateFlow<List<Photo>> = repository.photos
    val userPhotos: StateFlow<List<Photo>> = repository.userPhotos
    val comments: StateFlow<List<Comment>> = repository.comments
    val favorites: StateFlow<List<Photo>> = repository.favorites

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    init {
        loadPhotos()
    }

    fun loadPhotos(
        search: String? = searchQuery.value,
        location: String? = null,
        hasPrice: Boolean? = null,
        sort: String? = "newest"
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.fetchPhotos(search = search, location = location, hasPrice = hasPrice, sort = sort)
            _isLoading.value = false
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        loadPhotos(search = query)
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun fetchUserPhotos(userId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.fetchUserPhotos(userId)
            _isLoading.value = false
        }
    }

    fun uploadPhoto(
        imageFile: File,
        title: String,
        description: String?,
        location: String?,
        price: Double?,
        onResult: (Result<Photo>) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.uploadPhoto(imageFile, title, description, location, price)
            _isLoading.value = false
            onResult(res)
        }
    }

    fun updatePhoto(
        photoId: Long,
        title: String?,
        description: String?,
        location: String?,
        price: Double?,
        onResult: (Result<Photo>) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.updatePhoto(photoId, title, description, location, price)
            _isLoading.value = false
            onResult(res)
        }
    }

    fun deletePhoto(photoId: Long, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.deletePhoto(photoId)
            _isLoading.value = false
            onResult(res)
        }
    }

    fun reportPhoto(photoId: Long, reason: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.reportPhoto(photoId, reason)
            _isLoading.value = false
            onResult(res)
        }
    }

    fun fetchComments(photoId: Long) {
        viewModelScope.launch {
            repository.fetchComments(photoId)
        }
    }

    fun addComment(photoId: Long, content: String, onResult: (Result<Comment>) -> Unit) {
        viewModelScope.launch {
            val res = repository.addComment(photoId, content)
            onResult(res)
        }
    }

    fun deleteComment(commentId: Long, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = repository.deleteComment(commentId)
            onResult(res)
        }
    }

    fun fetchFavorites() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.fetchFavorites()
            _isLoading.value = false
        }
    }

    fun toggleFavorite(photoId: Long, isCurrentFavorite: Boolean, onResult: (Result<Unit>) -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.toggleFavorite(photoId, isCurrentFavorite)
            onResult(res)
        }
    }

    class Factory(private val repository: NatureShotRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PhotoViewModel(repository) as T
        }
    }
}
