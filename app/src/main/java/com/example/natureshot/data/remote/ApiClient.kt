package com.example.natureshot.data.remote

import com.example.natureshot.data.local.TokenManager
import com.example.natureshot.data.remote.api.*
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = runBlocking { tokenManager.getToken() }

        val requestBuilder = originalRequest.newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}

class ErrorInterceptor(private val onUnauthorized: () -> Unit) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        if (response.code == 401 || response.code == 403) {
            onUnauthorized()
        }
        return response
    }
}

object ApiClient {

    private const val BASE_URL = "http://10.0.2.2:3000/api/"

    private var retrofit: Retrofit? = null

    fun getRetrofit(tokenManager: TokenManager, onUnauthorized: () -> Unit = {}): Retrofit {
        if (retrofit == null) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(tokenManager))
                .addInterceptor(ErrorInterceptor(onUnauthorized))
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!
    }

    fun getAuthApi(tokenManager: TokenManager, onUnauthorized: () -> Unit): AuthApiService {
        return getRetrofit(tokenManager, onUnauthorized).create(AuthApiService::class.java)
    }

    fun getUserApi(tokenManager: TokenManager, onUnauthorized: () -> Unit): UserApiService {
        return getRetrofit(tokenManager, onUnauthorized).create(UserApiService::class.java)
    }

    fun getPhotoApi(tokenManager: TokenManager, onUnauthorized: () -> Unit): PhotoApiService {
        return getRetrofit(tokenManager, onUnauthorized).create(PhotoApiService::class.java)
    }

    fun getCommentApi(tokenManager: TokenManager, onUnauthorized: () -> Unit): CommentApiService {
        return getRetrofit(tokenManager, onUnauthorized).create(CommentApiService::class.java)
    }

    fun getFavoriteApi(tokenManager: TokenManager, onUnauthorized: () -> Unit): FavoriteApiService {
        return getRetrofit(tokenManager, onUnauthorized).create(FavoriteApiService::class.java)
    }

    fun getAdminApi(tokenManager: TokenManager, onUnauthorized: () -> Unit): AdminApiService {
        return getRetrofit(tokenManager, onUnauthorized).create(AdminApiService::class.java)
    }
}
