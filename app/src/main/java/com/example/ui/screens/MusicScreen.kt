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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.data.catalog.LegalMediaCatalog
import com.example.data.model.MediaTrack
import com.example.playback.EqualizerState
import com.example.playback.PlaybackUiState
import com.example.ui.components.MediaArtwork
import com.example.ui.components.NeonEqualizerBars
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.DeepBlueContainer
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonVioletBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SubtleBorder

@Composable
fun MusicScreen(
    playbackState: PlaybackUiState,
    eqState: EqualizerState,
    favoriteIds: Set<String>,
    onPlayTrack: (MediaTrack, List<MediaTrack>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleAudioOnly: (Boolean) -> Unit,
    onOpenEqualizer: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTrack = playbackState.currentTrack ?: LegalMediaCatalog.music.first()
    val hasLoadedTrack = playbackState.currentTrack != null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("music_screen"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Pemutar Musik", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Tetap berputar di latar belakang & layar terkunci",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    onClick = onOpenEqualizer,
                    shape = RoundedCornerShape(12.dp),
                    color = DeepVioletContainer,
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("music_eq_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Equalizer,
                            contentDescription = "Equalizer",
                            tint = NeonVioletBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = eqState.activePreset.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonVioletBright
                        )
                    }
                }
            }
        }

        // Featured Stage Player Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ElevatedCard,
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        listOf(NeonPurple.copy(alpha = 0.7f), ElectricCyan.copy(alpha = 0.6f))
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(DeepVioletContainer.copy(alpha = 0.35f), ElevatedCard)
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MediaArtwork(
                            track = activeTrack,
                            modifier = Modifier.size(76.dp),
                            cornerRadius = 16.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = DeepBlueContainer
                                ) {
                                    Text(
                                        text = playbackState.audioQuality.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (hasLoadedTrack && playbackState.isPlaying) {
                                    NeonEqualizerBars(isPlaying = true)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = activeTrack.title,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeTrack.creator,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val dur = (if (hasLoadedTrack) playbackState.durationMs else activeTrack.durationSeconds * 1000L)
                        .coerceAtLeast(1000L)
                    val pos = if (hasLoadedTrack) playbackState.positionMs else 0L

                    Column {
                        Slider(
                            value = pos.toFloat().coerceIn(0f, dur.toFloat()),
                            onValueChange = { if (hasLoadedTrack) onSeekTo(it.toLong()) },
                            valueRange = 0f..dur.toFloat(),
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
                                formatDurationMs(pos),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                formatDurationMs(dur),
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
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.Rounded.Shuffle,
                                contentDescription = "Acak",
                                tint = if (playbackState.shuffleEnabled) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onSkipPrevious,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Sebelumnya")
                        }
                        Surface(
                            onClick = {
                                if (hasLoadedTrack) {
                                    onTogglePlayPause()
                                } else {
                                    onPlayTrack(activeTrack, LegalMediaCatalog.music)
                                }
                            },
                            shape = CircleShape,
                            color = NeonPurple,
                            modifier = Modifier
                                .size(56.dp)
                                .testTag("music_stage_play_pause")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (hasLoadedTrack && playbackState.isPlaying) {
                                        Icons.Rounded.Pause
                                    } else {
                                        Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = "Putar atau Jeda",
                                    tint = ObsidianBlack,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onSkipNext,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Berikutnya")
                        }
                        IconButton(
                            onClick = onCycleRepeat,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            val icon = if (playbackState.repeatMode == Player.REPEAT_MODE_ONE) {
                                Icons.Rounded.RepeatOne
                            } else {
                                Icons.Rounded.Repeat
                            }
                            Icon(
                                icon,
                                contentDescription = "Ulangi",
                                tint = if (playbackState.repeatMode != Player.REPEAT_MODE_OFF) {
                                    ElectricCyan
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }

                    // Audio-only toggle row
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianBlack.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    tint = ElectricCyan
                                )
                                Column {
                                    Text("Mode Audio Saja (Hemat Kuota)", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Putar video sebagai audio latar belakang",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = playbackState.audioOnlyMode,
                                onCheckedChange = onToggleAudioOnly,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBlack,
                                    checkedTrackColor = ElectricCyan
                                ),
                                modifier = Modifier.testTag("music_audio_only_switch")
                            )
                        }
                    }

                    Button(
                        onClick = onOpenEqualizer,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepBlueContainer,
                            contentColor = ElectricCyan
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("music_open_quality_eq")
                    ) {
                        Icon(Icons.Rounded.Equalizer, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Atur Equalizer & Kualitas (${playbackState.audioQuality.label})")
                    }
                }
            }
        }

        item {
            Text("Daftar Lagu Bebas Iklan", style = MaterialTheme.typography.titleLarge)
        }

        items(LegalMediaCatalog.music, key = { it.id }) { track ->
            MediaListCard(
                track = track,
                isCurrent = track.id == playbackState.currentTrack?.id,
                isPlaying = track.id == playbackState.currentTrack?.id && playbackState.isPlaying,
                isFavorite = track.id in favoriteIds,
                onClick = { onPlayTrack(track, LegalMediaCatalog.music) },
                onToggleFavorite = { onToggleFavorite(track.id) }
            )
        }
    }
}
