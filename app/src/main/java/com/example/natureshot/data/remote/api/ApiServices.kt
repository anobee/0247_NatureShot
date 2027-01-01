package com.example.natureshot.data.remote.api

import com.example.natureshot.data.remote.dto.*
import com.example.natureshot.data.remote.request.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface AuthApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<AuthResponseDto>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthResponseDto>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    @GET("auth/me")
    suspend fun getMe(): Response<ApiResponse<UserDataWrapper>>
}

interface UserApiService {
    @GET("users/me")
    suspend fun getMyProfile(): Response<ApiResponse<UserDataWrapper>>

    @PUT("users/me")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<UserDataWrapper>>

    @Multipart
    @PUT("users/me")
    suspend fun updateProfileWithAvatar(
        @Part avatar: MultipartBody.Part?,
        @Part("name") name: RequestBody?,
        @Part("bio") bio: RequestBody?,
        @Part("whatsapp_number") whatsappNumber: RequestBody?
    ): Response<ApiResponse<UserDataWrapper>>

    @PATCH("users/me/password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<ApiResponse<Unit>>

    @GET("users/{id}")
    suspend fun getUserProfile(@Path("id") id: Long): Response<ApiResponse<UserDataWrapper>>

    @GET("users/{id}/photos")
    suspend fun getUserPhotos(
        @Path("id") id: Long,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ApiResponse<PhotosDataWrapper>>
}

interface PhotoApiService {
    @GET("photos")
    suspend fun getPhotos(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("search") search: String? = null,
        @Query("location") location: String? = null,
        @Query("user_id") userId: Long? = null,
        @Query("has_price") hasPrice: Boolean? = null,
        @Query("sort") sort: String? = "newest"
    ): Response<ApiResponse<PhotosDataWrapper>>

    @GET("photos/me")
    suspend fun getMyPhotos(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ApiResponse<PhotosDataWrapper>>

    @Multipart
    @POST("photos")
    suspend fun uploadPhoto(
        @Part image: MultipartBody.Part,
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody?,
        @Part("location") location: RequestBody?,
        @Part("price") price: RequestBody?
    ): Response<ApiResponse<PhotoDataWrapper>>

    @GET("photos/{id}")
    suspend fun getPhotoDetail(@Path("id") id: Long): Response<ApiResponse<PhotoDataWrapper>>

    @PUT("photos/{id}")
    suspend fun updatePhoto(
        @Path("id") id: Long,
        @Body request: UpdatePhotoRequest
    ): Response<ApiResponse<PhotoDataWrapper>>

    @DELETE("photos/{id}")
    suspend fun deletePhoto(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @POST("photos/{id}/report")
    suspend fun reportPhoto(
        @Path("id") id: Long,
        @Body request: ReportPhotoRequest
    ): Response<ApiResponse<ReportDataWrapper>>
}

interface CommentApiService {
    @GET("photos/{photoId}/comments")
    suspend fun getComments(
        @Path("photoId") photoId: Long,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
        @Query("sort") sort: String = "newest"
    ): Response<ApiResponse<CommentsDataWrapper>>

    @POST("photos/{photoId}/comments")
    suspend fun addComment(
        @Path("photoId") photoId: Long,
        @Body request: PostCommentRequest
    ): Response<ApiResponse<CommentDataWrapper>>

    @DELETE("comments/{id}")
    suspend fun deleteComment(@Path("id") id: Long): Response<ApiResponse<Unit>>
}

interface FavoriteApiService {
    @GET("favorites")
    suspend fun getFavorites(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): Response<ApiResponse<PhotosDataWrapper>>

    @POST("photos/{photoId}/favorite")
    suspend fun addFavorite(@Path("photoId") photoId: Long): Response<ApiResponse<PhotoDataWrapper>>

    @DELETE("photos/{photoId}/favorite")
    suspend fun removeFavorite(@Path("photoId") photoId: Long): Response<ApiResponse<Unit>>
}

interface AdminApiService {
    @GET("admin/dashboard")
    suspend fun getDashboardStats(): Response<ApiResponse<StatsDataWrapper>>

    @GET("admin/photos")
    suspend fun getAdminPhotos(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
        @Query("search") search: String? = null,
        @Query("user_id") userId: Long? = null
    ): Response<ApiResponse<PhotosDataWrapper>>

    @DELETE("admin/photos/{id}")
    suspend fun deleteAdminPhoto(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @GET("admin/comments")
    suspend fun getAdminComments(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
        @Query("search") search: String? = null,
        @Query("photo_id") photoId: Long? = null,
        @Query("user_id") userId: Long? = null
    ): Response<ApiResponse<CommentsDataWrapper>>

    @DELETE("admin/comments/{id}")
    suspend fun deleteAdminComment(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @GET("admin/users")
    suspend fun getAdminUsers(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
        @Query("search") search: String? = null,
        @Query("role") role: String? = null,
        @Query("is_active") isActive: Boolean? = null
    ): Response<ApiResponse<UsersDataWrapper>>

    @GET("admin/users/{id}")
    suspend fun getAdminUserDetail(@Path("id") id: Long): Response<ApiResponse<UserDataWrapper>>

    @PATCH("admin/users/{id}")
    suspend fun updateAdminUser(
        @Path("id") id: Long,
        @Body request: AdminUpdateUserRequest
    ): Response<ApiResponse<UserDataWrapper>>

    @DELETE("admin/users/{id}")
    suspend fun deleteAdminUser(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @GET("admin/reports")
    suspend fun getAdminReports(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
        @Query("status") status: String? = null
    ): Response<ApiResponse<ReportsDataWrapper>>

    @PATCH("admin/reports/{id}")
    suspend fun reviewAdminReport(
        @Path("id") id: Long,
        @Body request: AdminReviewReportRequest
    ): Response<ApiResponse<Unit>>
}
