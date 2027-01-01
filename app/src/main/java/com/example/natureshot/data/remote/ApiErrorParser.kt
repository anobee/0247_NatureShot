package com.example.natureshot.data.remote

import com.example.natureshot.data.remote.dto.ApiResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.ResponseBody

object ApiErrorParser {
    fun parseErrorMessage(errorBody: ResponseBody?, defaultMsg: String = "Terjadi kesalahan pada server"): String {
        if (errorBody == null) return defaultMsg
        return try {
            val jsonString = errorBody.string()
            val type = object : TypeToken<ApiResponse<Any>>() {}.type
            val apiResponse: ApiResponse<Any>? = Gson().fromJson(jsonString, type)

            if (apiResponse != null) {
                val firstFieldError = apiResponse.errors?.firstOrNull()?.message
                if (!firstFieldError.isNullOrBlank()) {
                    return firstFieldError
                }
                if (!apiResponse.message.isNullOrBlank()) {
                    return apiResponse.message
                }
            }
            defaultMsg
        } catch (_: Exception) {
            defaultMsg
        }
    }
}
