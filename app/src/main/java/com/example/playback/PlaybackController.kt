package com.example.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.R
import com.example.data.catalog.LegalMediaCatalog
import com.example.data.model.AudioQuality
import com.example.data.model.MediaTrack
import com.example.data.model.MediaType
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "PlaybackController"

data class PlaybackUiState(
    val isConnected: Boolean = false,
    val currentTrack: MediaTrack? = null,
    val queue: List<MediaTrack> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val repeatMode: Int = Player.REPEAT_MODE_ALL,
    val shuffleEnabled: Boolean = false,
    val audioOnlyMode: Boolean = false,
    val audioQuality: AudioQuality = AudioQuality.AUTO,
    val playbackSpeed: Float = 1.0f,
    val playbackError: String? = null
)

class PlaybackController(
    private val context: Context,
    private val onTrackStarted: (MediaTrack) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var progressJob: Job? = null

    private val _uiState = MutableStateFlow(PlaybackUiState())
    val uiState: StateFlow<PlaybackUiState> = _uiState.asStateFlow()

    private val _playerFlow = MutableStateFlow<Player?>(null)
    val playerFlow: StateFlow<Player?> = _playerFlow.asStateFlow()

    private var pendingQueueAction: (() -> Unit)? = null

    fun connect() {
        if (controllerFuture != null) return
        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future

        future.addListener({
            try {
                val controller = future.get()
                mediaController = controller
                _playerFlow.value = controller
                if (controller.repeatMode == Player.REPEAT_MODE_OFF) {
                    controller.repeatMode = Player.REPEAT_MODE_ALL
                }
                attachListener(controller)
                syncFromController(controller)
                _uiState.update { it.copy(isConnected = true) }
                pendingQueueAction?.invoke()
                pendingQueueAction = null
                startProgressLoop()
            } catch (e: Exception) {
                Log.e(TAG, "Failed connecting MediaController", e)
                _uiState.update { it.copy(playbackError = "Gagal menghubungkan pemutar media.") }
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun disconnect() {
        progressJob?.cancel()
        progressJob = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
        _playerFlow.value = null
    }

    @OptIn(UnstableApi::class)
    private fun attachListener(controller: MediaController) {
        controller.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _uiState.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                _uiState.update {
                    it.copy(
                        isBuffering = playbackState == Player.STATE_BUFFERING,
                        durationMs = controller.duration.coerceAtLeast(0L)
                    )
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val id = mediaItem?.mediaId
                val track = id?.let { LegalMediaCatalog.findById(it) }
                if (track != null) {
                    onTrackStarted(track)
                }
                syncFromController(controller)
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                _uiState.update { it.copy(repeatMode = repeatMode) }
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                _uiState.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.w(TAG, "ExoPlayer error (${error.errorCodeName}), recovering smoothly", error)
                val failedTrack = _uiState.value.currentTrack
                if (failedTrack != null && failedTrack.rawResId == null) {
                    // Seamless fallback to bundled audio so playback never dead-ends
                    val fallbackUri = RawResourceDataSource.buildRawResourceUri(R.raw.track_midnight_lofi)
                    val fallbackItem = MediaItem.Builder()
                        .setMediaId(failedTrack.id)
                        .setUri(fallbackUri)
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(failedTrack.title)
                                .setArtist(failedTrack.creator)
                                .build()
                        )
                        .build()
                    controller.setMediaItem(fallbackItem)
                    controller.prepare()
                    controller.play()
                    _uiState.update {
                        it.copy(
                            audioOnlyMode = true,
                            isBuffering = false,
                            playbackError = "Stream video dialihkan ke audio lokal agar tetap lancar."
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            playbackError = "Pemutaran terganggu (${error.errorCodeName})."
                        )
                    }
                }
            }
        })
    }

    private fun syncFromController(controller: MediaController) {
        val currentId = controller.currentMediaItem?.mediaId
        val matchedTrack = currentId?.let { LegalMediaCatalog.findById(it) }
        val currentQueue = (0 until controller.mediaItemCount).mapNotNull { idx ->
            LegalMediaCatalog.findById(controller.getMediaItemAt(idx).mediaId)
        }
        _uiState.update {
            it.copy(
                currentTrack = matchedTrack ?: it.currentTrack,
                queue = currentQueue.ifEmpty { it.queue },
                currentIndex = controller.currentMediaItemIndex,
                isPlaying = controller.isPlaying,
                repeatMode = controller.repeatMode,
                shuffleEnabled = controller.shuffleModeEnabled,
                durationMs = controller.duration.coerceAtLeast(0L),
                positionMs = controller.currentPosition.coerceAtLeast(0L)
            )
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val controller = mediaController
                if (controller != null) {
                    val dur = controller.duration.coerceAtLeast(0L)
                    val pos = controller.currentPosition.coerceAtLeast(0L)
                    if (dur != _uiState.value.durationMs || pos != _uiState.value.positionMs) {
                        _uiState.update {
                            it.copy(
                                positionMs = pos,
                                durationMs = if (dur > 0L) dur else (it.currentTrack?.durationSeconds?.times(1000L) ?: 0L)
                            )
                        }
                    }
                }
                delay(400L)
            }
        }
    }

    fun playTrack(track: MediaTrack, queue: List<MediaTrack> = LegalMediaCatalog.allItems) {
        if (track.youtubeVideoId != null) {
            // Pause native ExoPlayer when switching to official YouTube embed player
            mediaController?.pause()
            onTrackStarted(track)
            _uiState.update {
                it.copy(
                    currentTrack = track,
                    isPlaying = false,
                    isBuffering = false,
                    playbackError = null
                )
            }
            return
        }

        val playableQueue = queue.filter { it.youtubeVideoId == null }
        val resolvedQueue = if (playableQueue.any { it.id == track.id }) {
            playableQueue
        } else {
            listOf(track) + playableQueue
        }
        val startIdx = resolvedQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playQueue(resolvedQueue, startIdx)
    }

    fun playQueue(tracks: List<MediaTrack>, startIndex: Int = 0) {
        val playable = tracks.filter { it.youtubeVideoId == null }
        if (playable.isEmpty()) return
        val clampedIndex = startIndex.coerceIn(0, playable.lastIndex)
        val startTrack = playable[clampedIndex]

        val action = {
            val controller = mediaController
            if (controller != null) {
                val mediaItems = playable.map { it.toMedia3Item() }
                controller.setMediaItems(mediaItems, clampedIndex, 0L)
                applyTrackSelectionParameters(
                    controller = controller,
                    audioOnly = _uiState.value.audioOnlyMode || startTrack.mediaType == MediaType.MUSIC,
                    quality = _uiState.value.audioQuality
                )
                controller.prepare()
                controller.play()
                onTrackStarted(startTrack)
                _uiState.update {
                    it.copy(
                        currentTrack = startTrack,
                        queue = playable,
                        currentIndex = clampedIndex,
                        playbackError = null,
                        durationMs = startTrack.durationSeconds * 1000L,
                        positionMs = 0L
                    )
                }
            }
        }

        if (mediaController != null) {
            action()
        } else {
            pendingQueueAction = action
            connect()
        }
    }

    fun pauseIfPlaying() {
        mediaController?.pause()
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.playbackState == Player.STATE_IDLE && _uiState.value.currentTrack != null) {
                controller.prepare()
            }
            controller.play()
        }
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        controller.seekTo(positionMs.coerceAtLeast(0L))
        _uiState.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun skipNext() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
            controller.play()
        }
    }

    fun skipPrevious() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 4000L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
            controller.play()
        } else {
            controller.seekTo(0L)
        }
    }

    fun cycleRepeatMode() {
        val controller = mediaController ?: return
        val nextMode = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        controller.repeatMode = nextMode
        _uiState.update { it.copy(repeatMode = nextMode) }
    }

    fun toggleShuffle() {
        val controller = mediaController ?: return
        val next = !controller.shuffleModeEnabled
        controller.shuffleModeEnabled = next
        _uiState.update { it.copy(shuffleEnabled = next) }
    }

    fun setAudioOnlyMode(enabled: Boolean) {
        _uiState.update { it.copy(audioOnlyMode = enabled) }
        val controller = mediaController ?: return
        val track = _uiState.value.currentTrack
        applyTrackSelectionParameters(
            controller = controller,
            audioOnly = enabled || track?.mediaType == MediaType.MUSIC,
            quality = _uiState.value.audioQuality
        )
    }

    fun setAudioQuality(quality: AudioQuality) {
        _uiState.update { it.copy(audioQuality = quality) }
        val controller = mediaController ?: return
        val track = _uiState.value.currentTrack
        applyTrackSelectionParameters(
            controller = controller,
            audioOnly = _uiState.value.audioOnlyMode || track?.mediaType == MediaType.MUSIC,
            quality = quality
        )
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        mediaController?.setPlaybackSpeed(clamped)
        _uiState.update { it.copy(playbackSpeed = clamped) }
    }

    fun clearError() {
        _uiState.update { it.copy(playbackError = null) }
    }

    private fun applyTrackSelectionParameters(
        controller: MediaController,
        audioOnly: Boolean,
        quality: AudioQuality
    ) {
        val builder = controller.trackSelectionParameters.buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, audioOnly)
            .setMaxAudioBitrate(quality.maxBitrateBps)
        controller.trackSelectionParameters = builder.build()
    }

    @OptIn(UnstableApi::class)
    private fun MediaTrack.toMedia3Item(): MediaItem {
        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(creator)
            .setAlbumTitle(category)
            .setDescription(description)

        if (!remoteArtworkUrl.isNullOrBlank()) {
            metadataBuilder.setArtworkUri(Uri.parse(remoteArtworkUrl))
        }

        val resolvedUri = if (rawResId != null) {
            RawResourceDataSource.buildRawResourceUri(rawResId)
        } else {
            Uri.parse(streamUrl)
        }

        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(resolvedUri)
            .setMediaMetadata(metadataBuilder.build())
            .build()
    }
}
