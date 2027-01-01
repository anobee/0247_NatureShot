package com.example.natureshot.data.repository

import android.content.Context
import com.example.natureshot.data.local.TokenManager
import com.example.natureshot.data.model.AdminStats
import com.example.natureshot.data.model.Comment
import com.example.natureshot.data.model.Photo
import com.example.natureshot.data.model.Report
import com.example.natureshot.data.model.User
import com.example.natureshot.data.remote.ApiClient
import com.example.natureshot.data.remote.ApiErrorParser
import com.example.natureshot.data.remote.dto.toDomain
import com.example.natureshot.data.remote.request.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class NatureShotRepository(context: Context) {

    val tokenManager = TokenManager(context)

    private val onUnauthorized: () -> Unit = {
        CoroutineScope(Dispatchers.IO).launch {
            tokenManager.clearSession()
            _currentUser.value = null
        }
    }

    private val authApi = ApiClient.getAuthApi(tokenManager, onUnauthorized)
    private val userApi = ApiClient.getUserApi(tokenManager, onUnauthorized)
    private val photoApi = ApiClient.getPhotoApi(tokenManager, onUnauthorized)
    private val commentApi = ApiClient.getCommentApi(tokenManager, onUnauthorized)
    private val favoriteApi = ApiClient.getFavoriteApi(tokenManager, onUnauthorized)
    private val adminApi = ApiClient.getAdminApi(tokenManager, onUnauthorized)

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _photos = MutableStateFlow<List<Photo>>(emptyList())
    val photos: StateFlow<List<Photo>> = _photos.asStateFlow()

    private val _userPhotos = MutableStateFlow<List<Photo>>(emptyList())
    val userPhotos: StateFlow<List<Photo>> = _userPhotos.asStateFlow()

    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    private val _favorites = MutableStateFlow<List<Photo>>(emptyList())
    val favorites: StateFlow<List<Photo>> = _favorites.asStateFlow()

    private val _adminStats = MutableStateFlow<AdminStats?>(null)
    val adminStats: StateFlow<AdminStats?> = _adminStats.asStateFlow()

    private val _adminUsers = MutableStateFlow<List<User>>(emptyList())
    val adminUsers: StateFlow<List<User>> = _adminUsers.asStateFlow()

    private val _adminReports = MutableStateFlow<List<Report>>(emptyList())
    val adminReports: StateFlow<List<Report>> = _adminReports.asStateFlow()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            val token = tokenManager.getToken()
            if (!token.isNullOrBlank()) {
                fetchMyProfile()
            }
        }
    }

    // --- Authentication ---

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val response = authApi.login(LoginRequest(email = email, password = password))
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val authData = body.data
                val user = authData.user.toDomain()
                tokenManager.saveSession(authData.token, user.role.name.lowercase(), user.id)
                _currentUser.value = user
                Result.success(user)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal masuk ke akun")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi ke server gagal. Pastikan backend NatureShot berjalan."))
        }
    }

    suspend fun register(
        name: String,
        email: String,
        password: String,
        whatsappNumber: String? = null,
        bio: String? = null
    ): Result<User> {
        return try {
            val request = RegisterRequest(
                name = name,
                email = email,
                password = password,
                whatsappNumber = whatsappNumber?.ifBlank { null },
                bio = bio?.ifBlank { null }
            )
            val response = authApi.register(request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val authData = body.data
                val user = authData.user.toDomain()
                tokenManager.saveSession(authData.token, user.role.name.lowercase(), user.id)
                _currentUser.value = user
                Result.success(user)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal mendaftarkan akun baru")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi ke server gagal"))
        }
    }

    suspend fun logout() {
        try {
            authApi.logout()
        } catch (_: Exception) {}
        tokenManager.clearSession()
        _currentUser.value = null
    }

    suspend fun fetchMyProfile(): Result<User> {
        return try {
            val response = userApi.getMyProfile()
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val user = body.data.user.toDomain()
                _currentUser.value = user
                Result.success(user)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memuat profil")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun updateProfile(name: String?, bio: String?, whatsappNumber: String?): Result<User> {
        return try {
            val request = UpdateProfileRequest(
                name = name?.ifBlank { null },
                bio = bio?.ifBlank { null },
                whatsappNumber = whatsappNumber?.ifBlank { null }
            )
            val response = userApi.updateProfile(request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val user = body.data.user.toDomain()
                _currentUser.value = user
                Result.success(user)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memperbarui profil")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun updateProfileWithAvatar(
        avatarFile: File?,
        name: String?,
        bio: String?,
        whatsappNumber: String?
    ): Result<User> {
        return try {
            val avatarPart = avatarFile?.let {
                val requestFile = it.asRequestBody("image/*".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("avatar", it.name, requestFile)
            }
            val nameBody = name?.toRequestBody("text/plain".toMediaTypeOrNull())
            val bioBody = bio?.toRequestBody("text/plain".toMediaTypeOrNull())
            val waBody = whatsappNumber?.toRequestBody("text/plain".toMediaTypeOrNull())

            val response = userApi.updateProfileWithAvatar(avatarPart, nameBody, bioBody, waBody)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val user = body.data.user.toDomain()
                _currentUser.value = user
                Result.success(user)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memperbarui profil/foto avatar")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        return try {
            val response = userApi.changePassword(ChangePasswordRequest(currentPassword, newPassword))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal mengganti kata sandi")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun getUserProfile(userId: Long): Result<User> {
        return try {
            val response = userApi.getUserProfile(userId)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val user = body.data.user.toDomain()
                Result.success(user)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Pengguna tidak ditemukan")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun fetchUserPhotos(userId: Long): Result<List<Photo>> {
        return try {
            val response = userApi.getUserPhotos(userId)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val list = body.data.photos.map { it.toDomain() }
                _userPhotos.value = list
                Result.success(list)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memuat foto fotografer")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    // --- Photos ---

    suspend fun fetchPhotos(
        search: String? = null,
        location: String? = null,
        hasPrice: Boolean? = null,
        sort: String? = "newest"
    ): Result<List<Photo>> {
        return try {
            val response = photoApi.getPhotos(
                search = search?.ifBlank { null },
                location = location?.ifBlank { null },
                hasPrice = hasPrice,
                sort = sort
            )
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val photoList = body.data.photos.map { it.toDomain() }
                _photos.value = photoList
                Result.success(photoList)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memuat daftar foto")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun uploadPhoto(
        imageFile: File,
        title: String,
        description: String?,
        location: String?,
        price: Double?
    ): Result<Photo> {
        return try {
            val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
            val imagePart = MultipartBody.Part.createFormData("image", imageFile.name, requestFile)

            val titleBody = title.toRequestBody("text/plain".toMediaTypeOrNull())
            val descBody = description?.toRequestBody("text/plain".toMediaTypeOrNull())
            val locBody = location?.toRequestBody("text/plain".toMediaTypeOrNull())
            val priceBody = price?.toString()?.toRequestBody("text/plain".toMediaTypeOrNull())

            val response = photoApi.uploadPhoto(imagePart, titleBody, descBody, locBody, priceBody)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val photo = body.data.photo.toDomain()
                _photos.value = listOf(photo) + _photos.value
                Result.success(photo)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal mengunggah foto")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal saat mengunggah foto"))
        }
    }

    suspend fun getPhotoDetail(photoId: Long): Result<Photo> {
        return try {
            val response = photoApi.getPhotoDetail(photoId)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val photo = body.data.photo.toDomain()
                Result.success(photo)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Foto tidak ditemukan")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun updatePhoto(
        photoId: Long,
        title: String?,
        description: String?,
        location: String?,
        price: Double?
    ): Result<Photo> {
        return try {
            val request = UpdatePhotoRequest(title, description, location, price)
            val response = photoApi.updatePhoto(photoId, request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val updatedPhoto = body.data.photo.toDomain()
                _photos.value = _photos.value.map { if (it.id == photoId) updatedPhoto else it }
                Result.success(updatedPhoto)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memperbarui foto")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun deletePhoto(photoId: Long): Result<Unit> {
        return try {
            val response = photoApi.deletePhoto(photoId)
            if (response.isSuccessful) {
                _photos.value = _photos.value.filter { it.id != photoId }
                Result.success(Unit)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal menghapus foto")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun reportPhoto(photoId: Long, reason: String): Result<Unit> {
        return try {
            val response = photoApi.reportPhoto(photoId, ReportPhotoRequest(reason))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal melaporkan foto")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    // --- Comments ---

    suspend fun fetchComments(photoId: Long): Result<List<Comment>> {
        return try {
            val response = commentApi.getComments(photoId)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val list = body.data.comments.map { it.toDomain() }
                _comments.value = list
                Result.success(list)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memuat komentar")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun addComment(photoId: Long, content: String): Result<Comment> {
        return try {
            val response = commentApi.addComment(photoId, PostCommentRequest(content))
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val comment = body.data.comment.toDomain()
                _comments.value = _comments.value + comment
                Result.success(comment)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal menambahkan komentar")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun deleteComment(commentId: Long): Result<Unit> {
        return try {
            val response = commentApi.deleteComment(commentId)
            if (response.isSuccessful) {
                _comments.value = _comments.value.filter { it.id != commentId }
                Result.success(Unit)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal menghapus komentar")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    // --- Favorites ---

    suspend fun fetchFavorites(): Result<List<Photo>> {
        return try {
            val response = favoriteApi.getFavorites()
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val list = body.data.photos.map { it.toDomain() }
                _favorites.value = list
                Result.success(list)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memuat daftar favorit")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun toggleFavorite(photoId: Long, currentIsFavorite: Boolean): Result<Unit> {
        return try {
            if (currentIsFavorite) {
                val response = favoriteApi.removeFavorite(photoId)
                if (response.isSuccessful) {
                    _favorites.value = _favorites.value.filter { it.id != photoId }
                    updatePhotoFavoriteStatus(photoId, false)
                    Result.success(Unit)
                } else {
                    val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal menghapus favorit")
                    Result.failure(Exception(errMsg))
                }
            } else {
                val response = favoriteApi.addFavorite(photoId)
                if (response.isSuccessful) {
                    fetchFavorites()
                    updatePhotoFavoriteStatus(photoId, true)
                    Result.success(Unit)
                } else {
                    val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal menambahkan favorit")
                    Result.failure(Exception(errMsg))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    private fun updatePhotoFavoriteStatus(photoId: Long, isFav: Boolean) {
        _photos.value = _photos.value.map { photo ->
            if (photo.id == photoId) {
                val newCount = if (isFav) photo.favoriteCount + 1 else (photo.favoriteCount - 1).coerceAtLeast(0)
                photo.copy(isFavorited = isFav, favoriteCount = newCount)
            } else photo
        }
    }

    // --- Admin ---

    suspend fun fetchAdminDashboardStats(): Result<AdminStats> {
        return try {
            val response = adminApi.getDashboardStats()
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val stats = body.data.stats.toDomain()
                _adminStats.value = stats
                Result.success(stats)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memuat statistik admin")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun fetchAdminUsers(search: String? = null, role: String? = null, isActive: Boolean? = null): Result<List<User>> {
        return try {
            val response = adminApi.getAdminUsers(search = search, role = role, isActive = isActive)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val list = body.data.users.map { it.toDomain() }
                _adminUsers.value = list
                Result.success(list)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memuat pengguna")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun updateAdminUser(userId: Long, isActive: Boolean?, role: String?): Result<User> {
        return try {
            val response = adminApi.updateAdminUser(userId, AdminUpdateUserRequest(isActive = isActive, role = role))
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val updated = body.data.user.toDomain()
                _adminUsers.value = _adminUsers.value.map { if (it.id == userId) updated else it }
                Result.success(updated)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memperbarui status pengguna")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun deleteAdminUser(userId: Long): Result<Unit> {
        return try {
            val response = adminApi.deleteAdminUser(userId)
            if (response.isSuccessful) {
                _adminUsers.value = _adminUsers.value.filter { it.id != userId }
                Result.success(Unit)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal menghapus pengguna")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun deleteAdminPhoto(photoId: Long): Result<Unit> {
        return try {
            val response = adminApi.deleteAdminPhoto(photoId)
            if (response.isSuccessful) {
                _photos.value = _photos.value.filter { it.id != photoId }
                Result.success(Unit)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal menghapus foto")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun fetchAdminReports(status: String? = null): Result<List<Report>> {
        return try {
            val response = adminApi.getAdminReports(status = status)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val list = body.data.reports.map { it.toDomain() }
                _adminReports.value = list
                Result.success(list)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memuat laporan")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }

    suspend fun reviewAdminReport(reportId: Long, status: String, deletePhoto: Boolean?): Result<Unit> {
        return try {
            val response = adminApi.reviewAdminReport(reportId, AdminReviewReportRequest(status, deletePhoto))
            if (response.isSuccessful) {
                _adminReports.value = _adminReports.value.filter { it.id != reportId }
                Result.success(Unit)
            } else {
                val errMsg = ApiErrorParser.parseErrorMessage(response.errorBody(), "Gagal memproses laporan")
                Result.failure(Exception(errMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Koneksi server gagal"))
        }
    }
}
