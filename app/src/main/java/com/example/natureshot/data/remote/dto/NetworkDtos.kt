package com.example.natureshot.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: T?,
    @SerializedName("errors") val errors: List<FieldErrorDto>?,
    @SerializedName("meta") val meta: MetaDto?
)

data class FieldErrorDto(
    @SerializedName("field") val field: String,
    @SerializedName("message") val message: String
)

data class MetaDto(
    @SerializedName("page") val page: Int,
    @SerializedName("limit") val limit: Int,
    @SerializedName("total") val total: Int,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("has_next") val hasNext: Boolean,
    @SerializedName("has_prev") val hasPrev: Boolean
)

data class AuthResponseDto(
    @SerializedName("user") val user: UserDto,
    @SerializedName("token") val token: String
)

data class UserDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("bio") val bio: String?,
    @SerializedName("avatar_url") val avatarUrl: String?,
    @SerializedName("whatsapp_number") val whatsappNumber: String?,
    @SerializedName("whatsapp_link") val whatsappLink: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("email") val email: String?,
    @SerializedName("role") val role: String?,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("photos_count") val photosCount: Int?,
    @SerializedName("comments_count") val commentsCount: Int?,
    @SerializedName("is_active") val isActive: Boolean?
)

data class PhotoDto(
    @SerializedName("id") val id: Long,
    @SerializedName("user_id") val userId: Long,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("location") val location: String?,
    @SerializedName("price") val price: Double?,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("favorites_count") val favoritesCount: Int = 0,
    @SerializedName("comments_count") val commentsCount: Int = 0,
    @SerializedName("is_favorited") val isFavorited: Boolean = false,
    @SerializedName("reports_count") val reportsCount: Int? = null,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("owner") val owner: PhotoOwnerDto?
)

data class PhotoOwnerDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("bio") val bio: String?,
    @SerializedName("avatar_url") val avatarUrl: String?,
    @SerializedName("whatsapp_number") val whatsappNumber: String?,
    @SerializedName("whatsapp_link") val whatsappLink: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("is_active") val isActive: Boolean?
)

data class CommentDto(
    @SerializedName("id") val id: Long,
    @SerializedName("photo_id") val photoId: Long,
    @SerializedName("user_id") val userId: Long,
    @SerializedName("content") val content: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("photo_title") val photoTitle: String?,
    @SerializedName("author") val author: CommentAuthorDto?
)

data class CommentAuthorDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("avatar_url") val avatarUrl: String?,
    @SerializedName("email") val email: String?
)

data class ReportDto(
    @SerializedName("id") val id: Long,
    @SerializedName("photo_id") val photoId: Long,
    @SerializedName("reporter_id") val reporterId: Long?,
    @SerializedName("reason") val reason: String,
    @SerializedName("status") val status: String,
    @SerializedName("reviewed_by") val reviewedBy: Long?,
    @SerializedName("reviewed_at") val reviewedAt: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("photo") val photo: ReportPhotoSummaryDto?,
    @SerializedName("reporter") val reporter: ReportReporterSummaryDto?
)

data class ReportPhotoSummaryDto(
    @SerializedName("id") val id: Long,
    @SerializedName("title") val title: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("owner_id") val ownerId: Long?,
    @SerializedName("owner_name") val ownerName: String?
)

data class ReportReporterSummaryDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String
)

data class AdminDashboardStatsDto(
    @SerializedName("total_users") val totalUsers: Int,
    @SerializedName("active_users") val activeUsers: Int,
    @SerializedName("total_photos") val totalPhotos: Int,
    @SerializedName("total_comments") val totalComments: Int,
    @SerializedName("total_favorites") val totalFavorites: Int,
    @SerializedName("pending_reports") val pendingReports: Int
)

data class PhotosDataWrapper(
    @SerializedName("photos") val photos: List<PhotoDto>
)

data class CommentsDataWrapper(
    @SerializedName("comments") val comments: List<CommentDto>
)

data class UsersDataWrapper(
    @SerializedName("users") val users: List<UserDto>
)

data class UserDataWrapper(
    @SerializedName("user") val user: UserDto
)

data class PhotoDataWrapper(
    @SerializedName("photo") val photo: PhotoDto
)

data class CommentDataWrapper(
    @SerializedName("comment") val comment: CommentDto
)

data class ReportDataWrapper(
    @SerializedName("report") val report: ReportDto
)

data class ReportsDataWrapper(
    @SerializedName("reports") val reports: List<ReportDto>
)

data class StatsDataWrapper(
    @SerializedName("stats") val stats: AdminDashboardStatsDto
)
