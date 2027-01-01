package com.example.natureshot.data.remote.request

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("whatsapp_number") val whatsappNumber: String? = null,
    @SerializedName("bio") val bio: String? = null
)

data class UpdateProfileRequest(
    @SerializedName("name") val name: String? = null,
    @SerializedName("bio") val bio: String? = null,
    @SerializedName("whatsapp_number") val whatsappNumber: String? = null
)

data class ChangePasswordRequest(
    @SerializedName("current_password") val currentPassword: String,
    @SerializedName("new_password") val newPassword: String
)

data class UpdatePhotoRequest(
    @SerializedName("title") val title: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("location") val location: String? = null,
    @SerializedName("price") val price: Double? = null
)

data class PostCommentRequest(
    @SerializedName("content") val content: String
)

data class ReportPhotoRequest(
    @SerializedName("reason") val reason: String
)

data class AdminUpdateUserRequest(
    @SerializedName("is_active") val isActive: Boolean? = null,
    @SerializedName("role") val role: String? = null
)

data class AdminReviewReportRequest(
    @SerializedName("status") val status: String, // "reviewed" or "dismissed"
    @SerializedName("delete_photo") val deletePhoto: Boolean? = null
)
