package com.example.natureshot.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.natureshot.data.model.User
import com.example.natureshot.data.model.UserRole
import com.example.natureshot.ui.components.ConfirmDeleteDialog
import com.example.natureshot.ui.viewmodel.AdminViewModel

@Composable
fun AdminScreen(
    adminViewModel: AdminViewModel,
    currentUser: User?
) {
    LaunchedEffect(currentUser) {
        if (currentUser?.role == UserRole.ADMIN) {
            adminViewModel.fetchStats()
            adminViewModel.fetchUsers()
            adminViewModel.fetchReports()
        }
    }

    if (currentUser?.role != UserRole.ADMIN) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Akses Dibatasi",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Halaman ini hanya dapat diakses oleh Administrator NatureShot.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Ringkasan", "Pengguna", "Laporan", "Foto & Komentar")

    val stats by adminViewModel.stats.collectAsState()
    val users by adminViewModel.users.collectAsState()
    val photos by adminViewModel.photos.collectAsState()
    val comments by adminViewModel.comments.collectAsState()
    val reports by adminViewModel.reports.collectAsState()
    val isLoading by adminViewModel.isLoading.collectAsState()

    var photoToDeleteId by remember { mutableStateOf<Long?>(null) }
    var commentToDeleteId by remember { mutableStateOf<Long?>(null) }
    var userToDeleteId by remember { mutableStateOf<Long?>(null) }
    var snackbarHostState = remember { SnackbarHostState() }
    var snackbarMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMsg = null
        }
    }

    if (photoToDeleteId != null) {
        ConfirmDeleteDialog(
            title = "Moderasi Hapus Foto",
            message = "Sebagai admin, Anda akan menghapus foto ini secara permanen dari server.",
            onConfirm = {
                val pId = photoToDeleteId!!
                photoToDeleteId = null
                adminViewModel.deletePhoto(pId) { res ->
                    res.onSuccess { snackbarMsg = "Foto berhasil dihapus" }
                        .onFailure { snackbarMsg = it.message }
                }
            },
            onDismiss = { photoToDeleteId = null }
        )
    }

    if (commentToDeleteId != null) {
        ConfirmDeleteDialog(
            title = "Moderasi Hapus Komentar",
            message = "Sebagai admin, Anda akan menghapus komentar ini secara permanen.",
            onConfirm = {
                val cId = commentToDeleteId!!
                commentToDeleteId = null
                adminViewModel.deleteComment(cId) { res ->
                    res.onSuccess { snackbarMsg = "Komentar berhasil dihapus" }
                        .onFailure { snackbarMsg = it.message }
                }
            },
            onDismiss = { commentToDeleteId = null }
        )
    }

    if (userToDeleteId != null) {
        ConfirmDeleteDialog(
            title = "Hapus Akun Pengguna",
            message = "Sebagai admin, Anda akan menghapus akun pengguna ini secara permanen dari database.",
            onConfirm = {
                val uId = userToDeleteId!!
                userToDeleteId = null
                adminViewModel.deleteUser(uId) { res ->
                    res.onSuccess { snackbarMsg = "Akun pengguna berhasil dihapus" }
                        .onFailure { snackbarMsg = it.message }
                }
            },
            onDismiss = { userToDeleteId = null }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Header Admin Dashboard
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Panel Kontrol Admin",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Pengelolaan REST API & moderasi komunitas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    adminViewModel.fetchStats()
                    adminViewModel.fetchUsers()
                    adminViewModel.fetchReports()
                }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh Data")
                }
            }

            // Tabs Bar
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val icon = when (index) {
                                    0 -> Icons.Default.Shield
                                    1 -> Icons.Default.Group
                                    2 -> Icons.Default.Flag
                                    else -> Icons.Default.Image
                                }
                                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (selectedTabIndex) {
                0 -> {
                    // Dashboard Stats Overview
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Statistik Sistem (Live API)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatCard(
                                title = "Total Pengguna",
                                value = "${stats?.totalUsers ?: 0}",
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.primaryContainer
                            )
                            StatCard(
                                title = "Akun Aktif",
                                value = "${stats?.activeUsers ?: 0}",
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatCard(
                                title = "Total Foto",
                                value = "${stats?.totalPhotos ?: 0}",
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            )
                            StatCard(
                                title = "Laporan Pending",
                                value = "${stats?.pendingReports ?: 0}",
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.errorContainer
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatCard(
                                title = "Total Komentar",
                                value = "${stats?.totalComments ?: 0}",
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            )
                            StatCard(
                                title = "Total Favorit",
                                value = "${stats?.totalFavorites ?: 0}",
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
                1 -> {
                    // Users Management List
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(users, key = { it.id }) { user ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (user.isActive) MaterialTheme.colorScheme.primaryContainer
                                                else MaterialTheme.colorScheme.errorContainer
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = user.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${user.email} • ${if (user.role == UserRole.ADMIN) "Admin" else "User"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    // Toggle Status Switch
                                    Switch(
                                        checked = user.isActive,
                                        onCheckedChange = { newStatus ->
                                            adminViewModel.updateUser(user.id, isActive = newStatus, role = null) { res ->
                                                res.onSuccess { snackbarMsg = "Status pengguna diperbarui" }
                                                    .onFailure { snackbarMsg = it.message }
                                            }
                                        }
                                    )

                                    if (user.id != currentUser.id) {
                                        IconButton(onClick = { userToDeleteId = user.id }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Hapus Akun Pengguna",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    // Reports Review List
                    if (reports.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada laporan foto dari pengguna.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(reports, key = { it.id }) { report ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Flag,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Laporan untuk \"${report.photoTitle}\"",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Surface(
                                                color = if (report.status == "pending") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = report.status.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = "Alasan: ${report.reason}",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "Pelapor: ${report.reporterName} (${report.reporterEmail})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        if (report.status == "pending") {
                                            Spacer(modifier = Modifier.height(12.dp))

                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = {
                                                        adminViewModel.reviewReport(report.id, "reviewed", deletePhoto = true) { res ->
                                                            res.onSuccess { snackbarMsg = "Foto ditinjau & dihapus." }
                                                                .onFailure { snackbarMsg = it.message }
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("Hapus Foto", fontSize = 12.sp)
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        adminViewModel.reviewReport(report.id, "dismissed", deletePhoto = false) { res ->
                                                            res.onSuccess { snackbarMsg = "Laporan diabaikan." }
                                                                .onFailure { snackbarMsg = it.message }
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("Abaikan", fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    // Photos & Comments List
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text("Moderasi Foto Komunitas", fontWeight = FontWeight.Bold)
                        }
                        items(photos, key = { "photo_${it.id}" }) { photo ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = photo.imageUrl,
                                        contentDescription = photo.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = photo.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Oleh: ${photo.authorName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    IconButton(onClick = { photoToDeleteId = photo.id }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Hapus Foto",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
    }
}
