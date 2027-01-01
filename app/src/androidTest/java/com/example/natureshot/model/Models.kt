package com.example.natureshot.model

enum class UserRole {
    USER,
    ADMIN
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val password: String,
    val role: UserRole = UserRole.USER,
    val bio: String = "",
    val whatsappNumber: String = "",
    val avatarUrl: String = ""
)

data class Photo(
    val id: String,
    val userId: String,
    val authorName: String,
    val authorAvatarUrl: String = "",
    val title: String,
    val description: String,
    val location: String,
    val category: String = "Lainnya",
    val price: Double? = null,
    val imageUrl: String,
    val createdAt: Long = System.currentTimeMillis(),
    val favoriteCount: Int = 0
)

data class Comment(
    val id: String,
    val photoId: String,
    val userId: String,
    val userName: String,
    val userAvatarUrl: String = "",
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class Favorite(
    val userId: String,
    val photoId: String
)
