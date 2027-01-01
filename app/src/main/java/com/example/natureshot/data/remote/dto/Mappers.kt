package com.example.natureshot.data.remote.dto

import com.example.natureshot.data.model.AdminStats
import com.example.natureshot.data.model.Comment
import com.example.natureshot.data.model.Photo
import com.example.natureshot.data.model.Report
import com.example.natureshot.data.model.User
import com.example.natureshot.data.model.UserRole

fun UserDto.toDomain(): User {
    val waNumber = whatsappNumber ?: ""
    val waLink = whatsappLink ?: if (waNumber.isNotBlank()) {
        val cleanNum = waNumber.replace("+", "").replace("-", "").replace(" ", "")
        "https://wa.me/$cleanNum"
    } else ""

    return User(
        id = id,
        name = name,
        email = email ?: "",
        role = UserRole.fromString(role),
        bio = bio ?: "",
        whatsappNumber = waNumber,
        whatsappLink = waLink,
        avatarUrl = avatarUrl ?: "",
        isActive = isActive ?: true,
        photosCount = photosCount ?: 0
    )
}

fun PhotoDto.toDomain(): Photo {
    val authorNameVal = owner?.name ?: "Pengguna NatureShot"
    val authorAvatarVal = owner?.avatarUrl ?: ""
    val authorWaNumberVal = owner?.whatsappNumber ?: ""
    val authorWaLinkVal = owner?.whatsappLink ?: if (authorWaNumberVal.isNotBlank()) {
        val cleanNum = authorWaNumberVal.replace("+", "").replace("-", "").replace(" ", "")
        "https://wa.me/$cleanNum"
    } else ""

    return Photo(
        id = id,
        userId = userId,
        authorName = authorNameVal,
        authorAvatarUrl = authorAvatarVal,
        authorWhatsappNumber = authorWaNumberVal,
        authorWhatsappLink = authorWaLinkVal,
        title = title,
        description = description ?: "",
        location = location ?: "",
        category = "Lainnya", // backend location/title category
        price = price,
        imageUrl = imageUrl,
        createdAt = createdAt,
        favoriteCount = favoritesCount,
        commentCount = commentsCount,
        isFavorited = isFavorited,
        reportsCount = reportsCount ?: 0
    )
}

fun CommentDto.toDomain(): Comment {
    return Comment(
        id = id,
        photoId = photoId,
        userId = userId,
        userName = author?.name ?: "Pengguna",
        userAvatarUrl = author?.avatarUrl ?: "",
        text = content,
        createdAt = createdAt
    )
}

fun ReportDto.toDomain(): Report {
    return Report(
        id = id,
        photoId = photoId,
        photoTitle = photo?.title ?: "Foto #$photoId",
        photoImageUrl = photo?.imageUrl ?: "",
        reason = reason,
        status = status,
        reporterName = reporter?.name ?: "Pengguna",
        reporterEmail = reporter?.email ?: "",
        createdAt = createdAt
    )
}

fun AdminDashboardStatsDto.toDomain(): AdminStats {
    return AdminStats(
        totalUsers = totalUsers,
        activeUsers = activeUsers,
        totalPhotos = totalPhotos,
        totalComments = totalComments,
        totalFavorites = totalFavorites,
        pendingReports = pendingReports
    )
}
