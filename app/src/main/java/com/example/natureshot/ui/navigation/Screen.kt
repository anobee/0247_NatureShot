package com.example.natureshot.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object PhotoDetail : Screen("photo_detail/{photoId}") {
        fun createRoute(photoId: Long) = "photo_detail/$photoId"
    }
    object UploadPhoto : Screen("upload_photo")
    object EditPhoto : Screen("edit_photo/{photoId}") {
        fun createRoute(photoId: Long) = "edit_photo/$photoId"
    }
    object Favorites : Screen("favorites")
    object Profile : Screen("profile/{userId}") {
        fun createRoute(userId: Long) = "profile/$userId"
    }
    object EditProfile : Screen("edit_profile")
    object Admin : Screen("admin")
}
