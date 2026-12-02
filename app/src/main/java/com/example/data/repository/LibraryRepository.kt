package com.example.data.repository

import com.example.data.catalog.LegalMediaCatalog
import com.example.data.local.FavoriteEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.NexaTubeDao
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistItemEntity
import com.example.data.model.MediaTrack
import com.example.data.model.PlaylistWithTracks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class LibraryRepository(private val dao: NexaTubeDao) {

    val favoriteIds: Flow<Set<String>> = dao.observeFavorites()
        .map { list -> list.map { it.trackId }.toSet() }

    val favoriteTracks: Flow<List<MediaTrack>> = dao.observeFavorites()
        .map { list -> list.mapNotNull { LegalMediaCatalog.findById(it.trackId) } }

    val historyTracks: Flow<List<MediaTrack>> = dao.observeHistory()
        .map { list -> list.mapNotNull { LegalMediaCatalog.findById(it.trackId) } }

    val playlists: Flow<List<PlaylistWithTracks>> = combine(
        dao.observePlaylists(),
        dao.observeAllPlaylistItems()
    ) { playlistEntities, itemEntities ->
        val grouped = itemEntities.groupBy { it.playlistId }
        playlistEntities.map { entity ->
            val tracks = grouped[entity.id].orEmpty()
                .sortedBy { it.position }
                .mapNotNull { LegalMediaCatalog.findById(it.trackId) }
            PlaylistWithTracks(
                id = entity.id,
                name = entity.name,
                description = entity.description,
                isAiGenerated = entity.isAiGenerated,
                tracks = tracks
            )
        }
    }

    suspend fun toggleFavorite(trackId: String) {
        if (dao.isFavorite(trackId)) {
            dao.deleteFavorite(trackId)
        } else {
            dao.insertFavorite(FavoriteEntity(trackId = trackId))
        }
    }

    suspend fun recordHistory(trackId: String, progressMs: Long = 0L) {
        dao.upsertHistory(HistoryEntity(trackId = trackId, playedAt = System.currentTimeMillis(), progressMs = progressMs))
    }

    suspend fun clearHistory() {
        dao.clearHistory()
    }

    suspend fun createPlaylist(
        name: String,
        description: String,
        trackIds: List<String>,
        isAiGenerated: Boolean = false
    ): Long {
        val id = dao.insertPlaylist(
            PlaylistEntity(
                name = name,
                description = description,
                isAiGenerated = isAiGenerated
            )
        )
        val items = trackIds.distinct().mapIndexed { index, trackId ->
            PlaylistItemEntity(playlistId = id, trackId = trackId, position = index)
        }
        if (items.isNotEmpty()) {
            dao.insertPlaylistItems(items)
        }
        return id
    }

    suspend fun addTrackToPlaylist(playlistId: Long, trackId: String, position: Int) {
        dao.insertPlaylistItems(
            listOf(PlaylistItemEntity(playlistId = playlistId, trackId = trackId, position = position))
        )
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        dao.removeTrackFromPlaylist(playlistId, trackId)
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.deletePlaylistItems(playlistId)
        dao.deletePlaylist(playlistId)
    }

    suspend fun seedInitialPlaylistIfEmpty(currentPlaylists: List<PlaylistWithTracks>) {
        if (currentPlaylists.isEmpty()) {
            createPlaylist(
                name = "Neon Night Mix",
                description = "Koleksi musik elektronik dan animasi sci-fi bebas iklan.",
                trackIds = listOf("mus_aurora_synth", "mus_neon_pulse", "vid_tears_of_steel"),
                isAiGenerated = false
            )
        }
    }
}
