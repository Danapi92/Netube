package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import com.example.data.ai.GeminiAiRepository
import com.example.data.catalog.LegalMediaCatalog
import com.example.data.local.NexaTubeDatabase
import com.example.data.model.AiChatMessage
import com.example.data.model.AudioQuality
import com.example.data.model.EqPreset
import com.example.data.model.MediaTrack
import com.example.data.model.MediaType
import com.example.data.model.PlaylistWithTracks
import com.example.data.model.SubtitleCue
import com.example.data.preferences.PlayerPreferencesRepository
import com.example.data.remote.YouTubeRepository
import com.example.data.repository.LibraryRepository
import com.example.playback.EqualizerManager
import com.example.playback.EqualizerState
import com.example.playback.PlaybackController
import com.example.playback.PlaybackUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "NexaTubeViewModel"

sealed interface PlayerAiInsightState {
    data object Idle : PlayerAiInsightState
    data object LoadingSummary : PlayerAiInsightState
    data class SummarySuccess(val trackId: String, val summary: String) : PlayerAiInsightState
    data object LoadingSubtitles : PlayerAiInsightState
    data class SubtitlesSuccess(
        val trackId: String,
        val languagePair: String,
        val cues: List<SubtitleCue>
    ) : PlayerAiInsightState
    data class Error(val message: String) : PlayerAiInsightState
}

class NexaTubeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = NexaTubeDatabase.getInstance(application)
    private val libraryRepository = LibraryRepository(database.nexaTubeDao())
    private val prefsRepository = PlayerPreferencesRepository(application)
    private val aiRepository = GeminiAiRepository()
    private val youtubeRepository = YouTubeRepository()

    val isYouTubeApiKeyConfigured: Boolean
        get() = youtubeRepository.isApiKeyConfigured

    val playbackController = PlaybackController(application) { startedTrack ->
        viewModelScope.launch {
            libraryRepository.recordHistory(startedTrack.id)
        }
    }

    val playbackState: StateFlow<PlaybackUiState> = playbackController.uiState
    val playerFlow: StateFlow<Player?> = playbackController.playerFlow
    val equalizerState: StateFlow<EqualizerState> = EqualizerManager.state

    val favoriteIds: StateFlow<Set<String>> = libraryRepository.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val favoriteTracks: StateFlow<List<MediaTrack>> = libraryRepository.favoriteTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyTracks: StateFlow<List<MediaTrack>> = libraryRepository.historyTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistWithTracks>> = libraryRepository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchHistory: StateFlow<List<String>> = prefsRepository.searchHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _submittedQuery = MutableStateFlow("")
    val submittedQuery: StateFlow<String> = _submittedQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _homeChip = MutableStateFlow("Semua")
    val homeChip: StateFlow<String> = _homeChip.asStateFlow()

    private val _youtubeTrending = MutableStateFlow<List<MediaTrack>>(emptyList())
    val youtubeTrending: StateFlow<List<MediaTrack>> = _youtubeTrending.asStateFlow()

    private val _youtubeSearchResults = MutableStateFlow<List<MediaTrack>>(emptyList())
    val youtubeSearchResults: StateFlow<List<MediaTrack>> = _youtubeSearchResults.asStateFlow()

    private val _isYouTubeLoading = MutableStateFlow(false)
    val isYouTubeLoading: StateFlow<Boolean> = _isYouTubeLoading.asStateFlow()

    val filteredCatalog: StateFlow<List<MediaTrack>> = combine(
        _searchQuery,
        _submittedQuery,
        _selectedCategory,
        _youtubeSearchResults,
        _youtubeTrending
    ) { draftQuery, submitted, category, ytResults, ytTrending ->
        val activeQuery = submitted.ifBlank { draftQuery }
        val local = LegalMediaCatalog.search(activeQuery, category)
        val ytPool = if (activeQuery.isNotBlank() && ytResults.isNotEmpty()) ytResults else ytTrending
        when (category) {
            "YouTube Resmi" -> ytPool
            "Musik" -> if (activeQuery.isNotBlank() && ytResults.isNotEmpty()) local + ytResults else local
            "Semua" -> if (activeQuery.isNotBlank() && ytResults.isNotEmpty()) ytResults + local else local + ytTrending.take(4)
            else -> local
        }.distinctBy { it.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LegalMediaCatalog.allItems)

    val upNextItems: StateFlow<List<MediaTrack>> = combine(
        playbackState,
        _youtubeSearchResults,
        _youtubeTrending
    ) { state, ytSearch, ytTrend ->
        val currentId = state.currentTrack?.id
        val pool = (state.queue + ytSearch + ytTrend + LegalMediaCatalog.allItems)
            .distinctBy { it.id }
            .filterNot { it.id == currentId }
        pool.take(10)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LegalMediaCatalog.allItems)

    private val _chatMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                id = "welcome_msg",
                isUser = false,
                text = "Halo! Saya **NexaAI**, asisten musik dan video pintar Anda. Tanyakan suasana hati Anda, minta playlist otomatis, ringkasan video, atau subtitle terjemahan."
            )
        )
    )
    val chatMessages: StateFlow<List<AiChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiBusy = MutableStateFlow(false)
    val isAiBusy: StateFlow<Boolean> = _isAiBusy.asStateFlow()

    private val _playerInsightState = MutableStateFlow<PlayerAiInsightState>(PlayerAiInsightState.Idle)
    val playerInsightState: StateFlow<PlayerAiInsightState> = _playerInsightState.asStateFlow()

    private val _isFullPlayerVisible = MutableStateFlow(false)
    val isFullPlayerVisible: StateFlow<Boolean> = _isFullPlayerVisible.asStateFlow()

    private val _isEqualizerVisible = MutableStateFlow(false)
    val isEqualizerVisible: StateFlow<Boolean> = _isEqualizerVisible.asStateFlow()

    private val _bannerNotice = MutableStateFlow<String?>(null)
    val bannerNotice: StateFlow<String?> = _bannerNotice.asStateFlow()

    init {
        playbackController.connect()
        viewModelScope.launch {
            val savedQuality = prefsRepository.audioQualityFlow.first()
            val savedPreset = prefsRepository.eqPresetFlow.first()
            val savedAudioOnly = prefsRepository.audioOnlyDefaultFlow.first()
            playbackController.setAudioQuality(savedQuality)
            playbackController.setAudioOnlyMode(savedAudioOnly)
            EqualizerManager.applyPreset(savedPreset)

            val existing = libraryRepository.playlists.first()
            libraryRepository.seedInitialPlaylistIfEmpty(existing)
        }
        if (youtubeRepository.isApiKeyConfigured) {
            loadYouTubeTrending()
        }
    }

    override fun onCleared() {
        playbackController.disconnect()
        super.onCleared()
    }

    fun selectHomeChip(chip: String) {
        _homeChip.value = chip
        if (chip == "YouTube" && _youtubeTrending.value.isEmpty() && youtubeRepository.isApiKeyConfigured) {
            loadYouTubeTrending()
        }
    }

    fun loadYouTubeTrending() {
        if (!youtubeRepository.isApiKeyConfigured) return
        viewModelScope.launch {
            _isYouTubeLoading.value = true
            youtubeRepository.fetchTrendingMusic()
                .onSuccess { list ->
                    _youtubeTrending.value = list
                }
                .onFailure { err ->
                    Log.w(TAG, "YouTube trending skipped/failed: ${err.message}")
                }
            _isYouTubeLoading.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        _submittedQuery.value = ""
        if (query.isBlank()) {
            _youtubeSearchResults.value = emptyList()
        }
    }

    fun editSearchInput() {
        _submittedQuery.value = ""
    }

    fun submitSearch(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        _searchQuery.value = clean
        _submittedQuery.value = clean
        viewModelScope.launch {
            prefsRepository.addSearchQuery(clean)
        }
        if (youtubeRepository.isApiKeyConfigured) {
            searchYouTubeCatalog(clean)
        }
    }

    fun removeSearchHistoryItem(query: String) {
        viewModelScope.launch {
            prefsRepository.removeSearchQuery(query)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            prefsRepository.clearSearchHistory()
        }
    }

    fun searchYouTubeCatalog(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        if (!youtubeRepository.isApiKeyConfigured) {
            _bannerNotice.value = "Tambahkan youtube_api_key di panel Secrets AI Studio untuk hasil YouTube resmi."
            return
        }
        viewModelScope.launch {
            _isYouTubeLoading.value = true
            val musicOnly = _selectedCategory.value == "Musik"
            youtubeRepository.searchYouTube(clean, musicOnly = musicOnly)
                .onSuccess { results ->
                    _youtubeSearchResults.value = results
                }
                .onFailure { err ->
                    _bannerNotice.value = "Pencarian YouTube gagal: ${err.localizedMessage ?: "Periksa API key & kuota."}"
                }
            _isYouTubeLoading.value = false
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        if (category == "YouTube Resmi" && _youtubeTrending.value.isEmpty() && youtubeRepository.isApiKeyConfigured) {
            loadYouTubeTrending()
        } else if (_submittedQuery.value.isNotBlank() && youtubeRepository.isApiKeyConfigured) {
            searchYouTubeCatalog(_submittedQuery.value)
        }
    }

    fun playMedia(track: MediaTrack, queue: List<MediaTrack> = LegalMediaCatalog.allItems) {
        playbackController.playTrack(track, queue)
        if (track.youtubeVideoId != null || (track.mediaType == MediaType.VIDEO && !playbackState.value.audioOnlyMode)) {
            _isFullPlayerVisible.value = true
        }
        _playerInsightState.value = PlayerAiInsightState.Idle
    }

    fun playQueue(tracks: List<MediaTrack>, startIndex: Int = 0, openPlayer: Boolean = false) {
        if (tracks.isEmpty()) return
        playbackController.playQueue(tracks, startIndex)
        if (openPlayer) {
            _isFullPlayerVisible.value = true
        }
        _playerInsightState.value = PlayerAiInsightState.Idle
    }

    fun openFullPlayer() {
        if (playbackState.value.currentTrack != null) {
            _isFullPlayerVisible.value = true
        }
    }

    fun closeFullPlayer() {
        _isFullPlayerVisible.value = false
    }

    fun openEqualizer() {
        _isEqualizerVisible.value = true
    }

    fun closeEqualizer() {
        _isEqualizerVisible.value = false
    }

    fun toggleFavorite(trackId: String) {
        viewModelScope.launch {
            libraryRepository.toggleFavorite(trackId)
        }
    }

    fun createPlaylist(name: String, description: String, tracks: List<MediaTrack>, isAiGenerated: Boolean = false) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            libraryRepository.createPlaylist(
                name = cleanName,
                description = description.ifBlank { "Playlist pribadi NexaTube AI" },
                trackIds = tracks.map { it.id },
                isAiGenerated = isAiGenerated
            )
            _bannerNotice.value = "Playlist \"$cleanName\" disimpan ke Library."
        }
    }

    fun addTrackToPlaylist(playlistId: Long, track: MediaTrack) {
        viewModelScope.launch {
            val target = playlists.value.find { it.id == playlistId }
            val nextPos = target?.tracks?.size ?: 0
            libraryRepository.addTrackToPlaylist(playlistId, track.id, nextPos)
            _bannerNotice.value = "\"${track.title}\" ditambahkan ke ${target?.name ?: "playlist"}."
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            libraryRepository.deletePlaylist(playlistId)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            libraryRepository.clearHistory()
            _bannerNotice.value = "Riwayat tontonan dibersihkan."
        }
    }

    fun setAudioQuality(quality: AudioQuality) {
        playbackController.setAudioQuality(quality)
        viewModelScope.launch {
            prefsRepository.setAudioQuality(quality)
        }
    }

    fun toggleAudioOnlyMode(enabled: Boolean) {
        playbackController.setAudioOnlyMode(enabled)
        viewModelScope.launch {
            prefsRepository.setAudioOnlyDefault(enabled)
        }
    }

    fun applyEqPreset(preset: EqPreset) {
        EqualizerManager.applyPreset(preset)
        viewModelScope.launch {
            prefsRepository.setEqPreset(preset)
        }
    }

    fun setEqBandLevel(bandIndex: Int, levelMb: Int) {
        EqualizerManager.setBandLevel(bandIndex, levelMb)
    }

    fun dismissBannerNotice() {
        _bannerNotice.value = null
    }

    fun sendAiMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _isAiBusy.value) return

        val userMsg = AiChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = prompt
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val lower = prompt.lowercase()

        val wantsPlaylistOrMusic = listOf(
            "putarkan", "playlist", "carikan", "rekomendasi", "lagu", "musik",
            "tidur", "olahraga", "sedih", "fokus", "santai", "mix"
        ).any { lower.contains(it) }

        val wantsSubtitle = listOf("subtitle", "terjemah", "terjemahan", "lirik").any { lower.contains(it) }

        _chatMessages.update {
            it + userMsg + AiChatMessage(
                id = assistantMsgId,
                isUser = false,
                text = "",
                isStreaming = true
            )
        }
        _isAiBusy.value = true

        viewModelScope.launch {
            try {
                when {
                    wantsSubtitle -> {
                        val target = playbackState.value.currentTrack
                            ?: LegalMediaCatalog.videos.first()
                        val subResult = aiRepository.generateTranslatedSubtitles(target)
                        updateAssistantMessage(assistantMsgId) {
                            it.copy(
                                text = "Subtitle bilingual (${subResult.languagePair}) untuk **${target.title}**:",
                                subtitleCues = subResult.cues,
                                recommendedTracks = listOf(target),
                                isStreaming = false
                            )
                        }
                    }
                    wantsPlaylistOrMusic -> {
                        val playlistResult = aiRepository.generateSmartPlaylist(prompt)
                        updateAssistantMessage(assistantMsgId) {
                            it.copy(
                                text = playlistResult.summary,
                                generatedPlaylistTitle = playlistResult.title,
                                recommendedTracks = playlistResult.tracks,
                                isStreaming = false
                            )
                        }
                        if (lower.startsWith("putarkan") && playlistResult.tracks.isNotEmpty()) {
                            playbackController.playQueue(playlistResult.tracks, 0)
                        }
                    }
                    else -> {
                        aiRepository.streamAssistantReply(
                            userPrompt = prompt,
                            currentlyPlaying = playbackState.value.currentTrack
                        ).collect { partial ->
                            updateAssistantMessage(assistantMsgId) {
                                it.copy(text = partial, isStreaming = true)
                            }
                        }
                        updateAssistantMessage(assistantMsgId) {
                            it.copy(isStreaming = false)
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI interaction failed", e)
                updateAssistantMessage(assistantMsgId) {
                    it.copy(
                        text = e.localizedMessage ?: "Gagal menghubungi Gemini AI. Pastikan koneksi dan App Check aktif.",
                        isStreaming = false,
                        isError = true
                    )
                }
            } finally {
                _isAiBusy.value = false
            }
        }
    }

    fun summarizeCurrentMedia(track: MediaTrack) {
        viewModelScope.launch {
            _playerInsightState.value = PlayerAiInsightState.LoadingSummary
            try {
                val summary = aiRepository.summarizeMedia(track)
                _playerInsightState.value = PlayerAiInsightState.SummarySuccess(track.id, summary)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Summarize failed", e)
                _playerInsightState.value = PlayerAiInsightState.Error(
                    e.localizedMessage ?: "Gagal membuat ringkasan AI."
                )
            }
        }
    }

    fun generateSubtitlesForCurrentMedia(track: MediaTrack, targetLanguage: String = "Indonesia") {
        viewModelScope.launch {
            _playerInsightState.value = PlayerAiInsightState.LoadingSubtitles
            try {
                val result = aiRepository.generateTranslatedSubtitles(track, targetLanguage)
                _playerInsightState.value = PlayerAiInsightState.SubtitlesSuccess(
                    trackId = track.id,
                    languagePair = result.languagePair,
                    cues = result.cues
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Subtitle gen failed", e)
                _playerInsightState.value = PlayerAiInsightState.Error(
                    e.localizedMessage ?: "Gagal membuat subtitle AI."
                )
            }
        }
    }

    private fun updateAssistantMessage(id: String, transform: (AiChatMessage) -> AiChatMessage) {
        _chatMessages.update { list ->
            list.map { msg -> if (msg.id == id) transform(msg) else msg }
        }
    }
}
