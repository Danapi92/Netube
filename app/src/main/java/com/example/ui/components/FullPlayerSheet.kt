package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.data.model.MediaTrack
import com.example.data.model.MediaType
import com.example.data.model.PlaylistWithTracks
import com.example.playback.PlaybackUiState
import com.example.ui.PlayerAiInsightState
import com.example.ui.theme.DeepBlueContainer
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonVioletBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SubtleBorder

@SuppressLint("SetJavaScriptEnabled")
@OptIn(UnstableApi::class)
@Composable
fun FullPlayerOverlay(
    state: PlaybackUiState,
    player: Player?,
    isFavorite: Boolean,
    playlists: List<PlaylistWithTracks>,
    upNextItems: List<MediaTrack>,
    insightState: PlayerAiInsightState,
    onClose: () -> Unit,
    onPlayTrack: (MediaTrack, List<MediaTrack>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleAudioOnly: (Boolean) -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onAddToPlaylist: (Long, MediaTrack) -> Unit,
    onSummarizeWithAi: (MediaTrack) -> Unit,
    onGenerateSubtitlesWithAi: (MediaTrack) -> Unit,
    onSpeedChange: (Float) -> Unit
) {
    val context = LocalContext.current
    val track = state.currentTrack ?: return
    var showAddToPlaylistDialog by remember { mutableStateOf(false) }
    var showDescription by remember { mutableStateOf(false) }

    val isYouTubeOfficial = track.youtubeVideoId != null
    val isVideoVisible = !isYouTubeOfficial && track.mediaType == MediaType.VIDEO && !state.audioOnlyMode && player != null

    val initials = track.creator
        .split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifEmpty { "NT" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .testTag("full_player_overlay")
    ) {
        // Top Header + Sticky Video/Artwork Stage (YouTube Watch Page Pattern)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("full_player_close")
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Perkecil pemutar"
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ElevatedCard,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Text(
                    text = when {
                        isYouTubeOfficial -> "YOUTUBE RESMI • BEBAS MODIFIKASI"
                        state.audioOnlyMode -> "AUDIO BACKGROUND • ${state.audioQuality.badge}"
                        else -> "${track.mediaType.name} • ${state.audioQuality.badge}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            IconButton(
                onClick = onOpenEqualizer,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("full_player_equalizer")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Equalizer,
                    contentDescription = "Buka Equalizer",
                    tint = NeonVioletBright
                )
            }
        }

        // Sticky Video / Music Visual Stage
        if (isYouTubeOfficial) {
            val videoId = track.youtubeVideoId.orEmpty()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.cacheMode = WebSettings.LOAD_DEFAULT
                            webChromeClient = WebChromeClient()
                            webViewClient = WebViewClient()
                        }
                    },
                    update = { webView ->
                        val embedHtml = """
                            <!DOCTYPE html>
                            <html>
                            <body style="margin:0;padding:0;background:#000000;overflow:hidden;">
                            <iframe width="100%" height="100%"
                                style="position:fixed;top:0;left:0;width:100%;height:100%;border:0;"
                                src="https://www.youtube.com/embed/$videoId?playsinline=1&autoplay=1&rel=0"
                                allow="autoplay; encrypted-media; picture-in-picture"
                                allowfullscreen></iframe>
                            </body>
                            </html>
                        """.trimIndent()
                        if (webView.tag != videoId) {
                            webView.tag = videoId
                            webView.loadDataWithBaseURL(
                                "https://www.youtube.com",
                                embedHtml,
                                "text/html",
                                "utf-8",
                                null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else if (isVideoVisible) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            this.player = player
                        }
                    },
                    update = { view ->
                        if (view.player !== player) {
                            view.player = player
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                MediaArtwork(
                    track = track,
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .aspectRatio(1f),
                    cornerRadius = 24.dp,
                    showNeonScrim = true
                )
            }
        }

        // Scrollable Watch Page Details + Controls + AI + Up Next
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Video/Song Title + Expandable Description (YouTube Style)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDescription = !showDescription },
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = if (showDescription) 4 else 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${track.category} • ${track.durationLabel} • ${if (showDescription) "Tutup deskripsi" else "Selengkapnya..."}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AnimatedVisibility(visible = showDescription) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ElevatedCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        Text(
                            text = "${track.description}\n\nLisensi: ${track.licenseSource}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Channel Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(NeonPurple, ElectricCyan))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initials, style = MaterialTheme.typography.labelLarge, color = ObsidianBlack)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = track.creator,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isYouTubeOfficial) "Channel YouTube Resmi" else "Kreator Open Media",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isYouTubeOfficial) {
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://www.youtube.com/watch?v=${track.youtubeVideoId}")
                            )
                            context.startActivity(intent)
                        },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.7f))
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("YouTube")
                    }
                }
            }

            // YouTube-Style Horizontal Scrollable Action Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlayerActionPill(
                    icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    label = if (isFavorite) "Disukai" else "Suka",
                    tint = if (isFavorite) ErrorRose else MaterialTheme.colorScheme.onSurface,
                    highlighted = isFavorite,
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("full_player_favorite")
                )

                PlayerActionPill(
                    icon = Icons.Rounded.PlaylistAdd,
                    label = "Simpan",
                    tint = ElectricCyan,
                    onClick = { showAddToPlaylistDialog = true },
                    modifier = Modifier.testTag("full_player_add_playlist")
                )

                PlayerActionPill(
                    icon = Icons.Rounded.AutoAwesome,
                    label = "Ringkas AI",
                    tint = NeonVioletBright,
                    onClick = { onSummarizeWithAi(track) },
                    modifier = Modifier.testTag("player_ai_summary_button")
                )

                PlayerActionPill(
                    icon = Icons.Rounded.Subtitles,
                    label = "Subtitle ID",
                    tint = ElectricCyan,
                    onClick = { onGenerateSubtitlesWithAi(track) },
                    modifier = Modifier.testTag("player_ai_subtitle_button")
                )

                if (!isYouTubeOfficial && track.mediaType == MediaType.VIDEO) {
                    PlayerActionPill(
                        icon = if (state.audioOnlyMode) Icons.Rounded.Headphones else Icons.Rounded.Videocam,
                        label = if (state.audioOnlyMode) "Audio Aktif" else "Audio Saja",
                        tint = ElectricCyan,
                        highlighted = state.audioOnlyMode,
                        onClick = { onToggleAudioOnly(!state.audioOnlyMode) },
                        modifier = Modifier.testTag("toggle_audio_only_button")
                    )
                }

                if (!isYouTubeOfficial) {
                    val nextSpeed = when (state.playbackSpeed) {
                        1.0f -> 1.25f
                        1.25f -> 1.5f
                        1.5f -> 0.75f
                        else -> 1.0f
                    }
                    PlayerActionPill(
                        icon = Icons.Rounded.Speed,
                        label = "${state.playbackSpeed}x",
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = { onSpeedChange(nextSpeed) }
                    )
                }

                PlayerActionPill(
                    icon = Icons.Rounded.Share,
                    label = "Bagikan",
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        val shareText = if (track.youtubeVideoId != null) {
                            "${track.title} - https://www.youtube.com/watch?v=${track.youtubeVideoId}"
                        } else {
                            "Dengarkan ${track.title} oleh ${track.creator} di NexaTube AI!"
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Bagikan via"))
                    }
                )
            }

            // Native Media3 Transport Controls (for Audio & Open Cinema Videos)
            if (!isYouTubeOfficial) {
                val durationFloat = state.durationMs.coerceAtLeast(1000L).toFloat()
                Column {
                    Slider(
                        value = state.positionMs.toFloat().coerceIn(0f, durationFloat),
                        onValueChange = { onSeekTo(it.toLong()) },
                        valueRange = 0f..durationFloat,
                        colors = SliderDefaults.colors(
                            thumbColor = ElectricCyan,
                            activeTrackColor = NeonPurple,
                            inactiveTrackColor = SubtleBorder
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            formatDurationMs(state.positionMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            formatDurationMs(state.durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleShuffle,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("player_shuffle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Acak",
                            tint = if (state.shuffleEnabled) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onSkipPrevious,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("player_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Sebelumnya",
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Surface(
                        onClick = onTogglePlayPause,
                        shape = CircleShape,
                        color = NeonPurple,
                        modifier = Modifier
                            .size(62.dp)
                            .testTag("player_play_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (state.isBuffering) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(26.dp),
                                    color = ObsidianBlack,
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (state.isPlaying) "Jeda" else "Putar",
                                    tint = ObsidianBlack,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onSkipNext,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("player_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Berikutnya",
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    IconButton(
                        onClick = onCycleRepeat,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("player_repeat_button")
                    ) {
                        val icon = if (state.repeatMode == Player.REPEAT_MODE_ONE) {
                            Icons.Rounded.RepeatOne
                        } else {
                            Icons.Rounded.Repeat
                        }
                        Icon(
                            icon,
                            contentDescription = "Ulangi",
                            tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // AI Insights Output Card (visible when requested)
            if (insightState !is PlayerAiInsightState.Idle) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (insightState) {
                            is PlayerAiInsightState.LoadingSummary,
                            is PlayerAiInsightState.LoadingSubtitles -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = ElectricCyan
                                    )
                                    Text("Gemini sedang menganalisis...", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            is PlayerAiInsightState.SummarySuccess -> {
                                Text("Ringkasan AI", style = MaterialTheme.typography.labelLarge, color = NeonVioletBright)
                                Text(insightState.summary, style = MaterialTheme.typography.bodyMedium)
                            }
                            is PlayerAiInsightState.SubtitlesSuccess -> {
                                Text(
                                    "Subtitle (${insightState.languagePair})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricCyan
                                )
                                insightState.cues.forEach { cue ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ObsidianBlack.copy(alpha = 0.55f))
                                            .padding(10.dp)
                                    ) {
                                        Text(cue.timeRange, style = MaterialTheme.typography.labelSmall, color = NeonVioletBright)
                                        Text(cue.originalText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(cue.translatedText, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                            is PlayerAiInsightState.Error -> {
                                Text(insightState.message, style = MaterialTheme.typography.bodySmall, color = ErrorRose)
                            }
                            PlayerAiInsightState.Idle -> Unit
                        }
                    }
                }
            }

            HorizontalDivider(color = SubtleBorder)

            // Up Next Feed (YouTube Watch Page signature)
            Text("Berikutnya", style = MaterialTheme.typography.titleMedium)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                upNextItems.forEach { nextItem ->
                    CompactUpNextRow(
                        track = nextItem,
                        isCurrent = nextItem.id == track.id,
                        onClick = { onPlayTrack(nextItem, upNextItems) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showAddToPlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showAddToPlaylistDialog = false },
            title = { Text("Simpan ke Playlist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (playlists.isEmpty()) {
                        Text("Belum ada playlist. Buat di halaman Library atau melalui AI Assistant.")
                    } else {
                        playlists.forEach { playlist ->
                            Surface(
                                onClick = {
                                    onAddToPlaylist(playlist.id, track)
                                    showAddToPlaylistDialog = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = ElevatedCard,
                                border = BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(playlist.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${playlist.tracks.size} item",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddToPlaylistDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun PlayerActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (highlighted) DeepVioletContainer else GlassSurface,
        border = BorderStroke(1.dp, if (highlighted) NeonPurple else SubtleBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}
