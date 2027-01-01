package com.example.natureshot.data.model

enum class UserRole {
    USER,
    ADMIN;

    companion object {
        fun fromString(roleStr: String?): UserRole {
            return if (roleStr?.equals("admin", ignoreCase = true) == true) ADMIN else USER
        }
    }
}

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val role: UserRole = UserRole.USER,
    val bio: String = "",
    val whatsappNumber: String = "",
    val whatsappLink: String = "",
    val avatarUrl: String = "",
    val isActive: Boolean = true,
    val photosCount: Int = 0
)

data class Photo(
    val id: Long,
    val userId: Long,
    val authorName: String,
    val authorAvatarUrl: String = "",
    val authorWhatsappNumber: String = "",
    val authorWhatsappLink: String = "",
    val title: String,
    val description: String = "",
    val location: String = "",
    val category: String = "Lainnya",
    val price: Double? = null,
    val imageUrl: String,
    val createdAt: String = "",
    val favoriteCount: Int = 0,
    val commentCount: Int = 0,
    val isFavorited: Boolean = false,
    val reportsCount: Int = 0
)

data class Comment(
    val id: Long,
    val photoId: Long,
    val userId: Long,
    val userName: String,
    val userAvatarUrl: String = "",
    val text: String,
    val createdAt: String = ""
)

data class Report(
    val id: Long,
    val photoId: Long,
    val photoTitle: String,
    val photoImageUrl: String,
    val reason: String,
    val status: String,
    val reporterName: String,
    val reporterEmail: String = "",
    val createdAt: String = ""
)

data class AdminStats(
    val totalUsers: Int = 0,
    val activeUsers: Int = 0,
    val totalPhotos: Int = 0,
    val totalComments: Int = 0,
    val totalFavorites: Int = 0,
    val pendingReports: Int = 0
)
