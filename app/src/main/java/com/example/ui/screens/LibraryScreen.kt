package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.auth.GoogleUserProfile
import com.example.data.catalog.LegalMediaCatalog
import com.example.data.model.AudioQuality
import com.example.data.model.MediaTrack
import com.example.data.model.PlaylistWithTracks
import com.example.ui.components.InstagramFollowCard
import com.example.ui.theme.DeepBlueContainer
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonVioletBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.SuccessMint

@Composable
fun LibraryScreen(
    userProfile: GoogleUserProfile,
    playlists: List<PlaylistWithTracks>,
    favorites: List<MediaTrack>,
    history: List<MediaTrack>,
    favoriteIds: Set<String>,
    currentTrackId: String?,
    isPlaying: Boolean,
    audioQuality: AudioQuality,
    onPlayTrack: (MediaTrack, List<MediaTrack>) -> Unit,
    onPlayPlaylist: (PlaylistWithTracks) -> Unit,
    onCreatePlaylist: (String, String, List<MediaTrack>) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onClearHistory: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("library_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Library Pribadi", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Disimpan lokal di Room Database",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = { showCreateDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonPurple,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("library_create_playlist_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Playlist")
            }
        }

        // Google Account Summary Card
        Surface(
            onClick = onOpenProfile,
            shape = RoundedCornerShape(18.dp),
            color = ElevatedCard,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp)
                .testTag("library_profile_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GoogleUserAvatar(userProfile = userProfile, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userProfile.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = userProfile.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("library_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Keluar akun",
                        tint = ErrorRose
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Sub-tabs: Playlist, Favorit, Riwayat
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Playlist (${playlists.size})", "Favorit (${favorites.size})", "Riwayat (${history.size})")
                .forEachIndexed { index, label ->
                    FilterChip(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepVioletContainer,
                            selectedLabelColor = NeonVioletBright
                        ),
                        modifier = Modifier.testTag("library_tab_$index")
                    )
                }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    if (playlists.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                icon = Icons.Rounded.QueueMusic,
                                title = "Belum ada playlist",
                                subtitle = "Buat playlist baru atau minta NexaAI membuatkannya untuk Anda."
                            )
                        }
                    } else {
                        items(playlists, key = { it.id }) { playlist ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ElevatedCard,
                                border = BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    playlist.name,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (playlist.isAiGenerated) {
                                                    Icon(
                                                        Icons.Rounded.AutoAwesome,
                                                        contentDescription = "Dibuat AI",
                                                        tint = ElectricCyan,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                playlist.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Row {
                                            IconButton(
                                                onClick = { onPlayPlaylist(playlist) },
                                                enabled = playlist.tracks.isNotEmpty(),
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    Icons.Rounded.PlayArrow,
                                                    contentDescription = "Putar Playlist",
                                                    tint = ElectricCyan
                                                )
                                            }
                                            IconButton(
                                                onClick = { onDeletePlaylist(playlist.id) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Hapus Playlist",
                                                    tint = ErrorRose
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "${playlist.tracks.size} media tersimpan",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonVioletBright
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (favorites.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                icon = Icons.Rounded.FavoriteBorder,
                                title = "Belum ada favorit",
                                subtitle = "Ketuk ikon hati pada lagu atau video untuk menyimpannya di sini."
                            )
                        }
                    } else {
                        items(favorites, key = { it.id }) { track ->
                            MediaListCard(
                                track = track,
                                isCurrent = track.id == currentTrackId,
                                isPlaying = track.id == currentTrackId && isPlaying,
                                isFavorite = track.id in favoriteIds,
                                onClick = { onPlayTrack(track, favorites) },
                                onToggleFavorite = { onToggleFavorite(track.id) }
                            )
                        }
                    }
                }
                else -> {
                    if (history.isEmpty()) {
                        item {
                            EmptyLibraryCard(
                                icon = Icons.Rounded.History,
                                title = "Riwayat masih kosong",
                                subtitle = "Video dan musik yang Anda putar akan muncul otomatis di sini."
                            )
                        }
                    } else {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = onClearHistory) {
                                    Text("Bersihkan Riwayat", color = ErrorRose)
                                }
                            }
                        }
                        items(history, key = { it.id }) { track ->
                            MediaListCard(
                                track = track,
                                isCurrent = track.id == currentTrackId,
                                isPlaying = track.id == currentTrackId && isPlaying,
                                isFavorite = track.id in favoriteIds,
                                onClick = { onPlayTrack(track, history) },
                                onToggleFavorite = { onToggleFavorite(track.id) }
                            )
                        }
                    }
                }
            }

            // Audio Quality & Legal Catalog Integrity Card
            item {
                Spacer(Modifier.height(6.dp))
                Surface(
                    onClick = onOpenEqualizer,
                    shape = RoundedCornerShape(18.dp),
                    color = DeepBlueContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Equalizer,
                            contentDescription = null,
                            tint = ElectricCyan
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Kualitas Audio & Equalizer", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Saat ini: ${audioQuality.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = SuccessMint
                        )
                        Column {
                            Text("Katalog Legal & 100% Bebas Iklan", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Seluruh stream berasal dari konten Creative Commons & Open Audio resmi tanpa iklan banner/pop-up dan mendukung pemutaran latar belakang penuh.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                InstagramFollowCard()
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Buat Playlist Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Playlist") },
                        singleLine = true,
                        modifier = Modifier.testTag("new_playlist_name_input")
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Deskripsi singkat (opsional)") },
                        maxLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreatePlaylist(name, desc, LegalMediaCatalog.music.take(2))
                            showCreateDialog = false
                        }
                    },
                    enabled = name.isNotBlank()
                ) {
                    Text("Buat")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari Akun Google?") },
            text = { Text("Anda perlu memilih akun Google lagi jika ingin masuk kembali ke NexaTube AI.") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorRose,
                        contentColor = androidx.compose.ui.graphics.Color.White
                    )
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun EmptyLibraryCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ElevatedCard,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = NeonVioletBright, modifier = Modifier.size(36.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
