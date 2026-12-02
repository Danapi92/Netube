package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.auth.GoogleUserProfile
import com.example.data.catalog.LegalMediaCatalog
import com.example.data.model.MediaTrack
import com.example.data.model.MediaType
import com.example.ui.components.MediaArtwork
import com.example.ui.components.NeonEqualizerBars
import com.example.ui.components.YouTubeStyleVideoCard
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonVioletBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SubtleBorder

@Composable
fun HomeScreen(
    userProfile: GoogleUserProfile,
    selectedChip: String,
    currentTrackId: String?,
    isPlaying: Boolean,
    favoriteIds: Set<String>,
    youtubeTrending: List<MediaTrack>,
    isYouTubeApiKeyConfigured: Boolean,
    onSelectChip: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onPlayTrack: (MediaTrack, List<MediaTrack>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenEqualizer: () -> Unit,
    onNavigateToAi: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val homeChips = listOf(
        "Semua",
        "Musik",
        "Video",
        "YouTube",
        "Tidur & Santai",
        "Olahraga & Energi",
        "Fokus & Belajar",
        "Akustik & Emosi"
    )

    val feedItems = when (selectedChip) {
        "Semua" -> (youtubeTrending + LegalMediaCatalog.allItems).distinctBy { it.id }
        "Musik" -> LegalMediaCatalog.music + youtubeTrending
        "Video" -> LegalMediaCatalog.videos
        "YouTube" -> youtubeTrending.ifEmpty { LegalMediaCatalog.videos }
        else -> LegalMediaCatalog.search("", selectedChip)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen")
    ) {
        // YouTube-Style Top App Bar: Brand Play Icon + Search Icon + AI & EQ Shortcuts
        Surface(
            color = ObsidianBlack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(listOf(NeonPurple, ElectricCyan))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "NexaTube AI Logo",
                                tint = ObsidianBlack,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "NexaTube",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DeepVioletContainer
                        ) {
                            Text(
                                text = "AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonVioletBright,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        IconButton(
                            onClick = onNavigateToAi,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_ai_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Asisten AI",
                                tint = NeonVioletBright
                            )
                        }

                        IconButton(
                            onClick = onOpenEqualizer,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_equalizer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Equalizer,
                                contentDescription = "Equalizer",
                                tint = ElectricCyan
                            )
                        }

                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Telusuri YouTube & Musik",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        IconButton(
                            onClick = onOpenProfile,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_profile_button")
                        ) {
                            GoogleUserAvatar(
                                userProfile = userProfile,
                                size = 30.dp
                            )
                        }
                    }
                }

                // YouTube-Style Horizontal Filter Chips Bar
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(homeChips) { chip ->
                        val selected = selectedChip == chip
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectChip(chip) },
                            label = { Text(chip) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ElevatedCard,
                                selectedContainerColor = Color.White,
                                selectedLabelColor = ObsidianBlack,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SubtleBorder
                            ),
                            modifier = Modifier.testTag("home_chip_$chip")
                        )
                    }
                }
            }
        }

        // Main YouTube-Style Vertical Feed
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (!isYouTubeApiKeyConfigured && selectedChip == "YouTube") {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ElevatedCard,
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Katalog YouTube Resmi Siap", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tambahkan youtube_api_key di panel Secrets AI Studio lalu muat ulang aplikasi untuk menampilkan video trending YouTube langsung di sini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(feedItems, key = { it.id }) { item ->
                YouTubeStyleVideoCard(
                    track = item,
                    isCurrent = item.id == currentTrackId,
                    isPlaying = item.id == currentTrackId && isPlaying,
                    isFavorite = item.id in favoriteIds,
                    onClick = { onPlayTrack(item, feedItems) },
                    onToggleFavorite = { onToggleFavorite(item.id) }
                )
            }
        }
    }
}

@Composable
fun MediaListCard(
    track: MediaTrack,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("media_item_${track.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isCurrent) DeepVioletContainer.copy(alpha = 0.45f) else ElevatedCard,
        border = BorderStroke(
            1.dp,
            if (isCurrent) NeonPurple else SubtleBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center) {
                MediaArtwork(
                    track = track,
                    modifier = Modifier.size(58.dp),
                    cornerRadius = 12.dp
                )
                if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianBlack.copy(alpha = 0.72f))
                            .padding(4.dp)
                    ) {
                        NeonEqualizerBars(isPlaying = isPlaying)
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isCurrent) ElectricCyan else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${track.creator} • ${track.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${track.durationLabel} • ${if (track.mediaType == MediaType.MUSIC) "Offline-Ready" else track.licenseSource}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonVioletBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("favorite_btn_${track.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "Hapus dari favorit" else "Tambah ke favorit",
                    tint = if (isFavorite) ErrorRose else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
