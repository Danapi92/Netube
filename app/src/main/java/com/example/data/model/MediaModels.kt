package com.example.data.model

import androidx.annotation.DrawableRes

enum class MediaType {
    VIDEO,
    MUSIC
}

enum class AudioQuality(
    val label: String,
    val badge: String,
    val maxBitrateBps: Int,
    val description: String
) {
    AUTO("Otomatis (Adaptif)", "AUTO", Int.MAX_VALUE, "Menyesuaikan bitrate dengan jaringan"),
    ULTRA("Studio HD (320 kbps)", "320K", 320_000, "Detail audio maksimal untuk headphone"),
    BALANCED("Seimbang (160 kbps)", "160K", 160_000, "Jernih & hemat kuota harian"),
    SAVER("Hemat Data (96 kbps)", "96K", 96_000, "Ringan untuk koneksi lambat")
}

enum class EqPreset(
    val label: String,
    val bandOffsetsMb: List<Int>
) {
    FLAT("Flat Studio", listOf(0, 0, 0, 0, 0)),
    BASS_BOOST("Deep Bass", listOf(550, 350, 50, -50, 100)),
    NEON_CLUB("Neon Club", listOf(450, 200, -100, 250, 450)),
    VOCAL_CLARITY("Vocal Focus", listOf(-150, 50, 400, 350, 150)),
    LATE_NIGHT("Late Night", listOf(200, 150, 100, -150, -250))
}

data class MediaTrack(
    val id: String,
    val title: String,
    val creator: String,
    val mediaType: MediaType,
    val category: String,
    val moodTags: List<String>,
    val durationLabel: String,
    val durationSeconds: Int,
    val streamUrl: String,
    @DrawableRes val artworkRes: Int,
    val remoteArtworkUrl: String? = null,
    val rawResId: Int? = null,
    val youtubeVideoId: String? = null,
    val description: String,
    val licenseSource: String,
    val accentColorIndex: Int = 0
)

data class SubtitleCue(
    val timeRange: String,
    val originalText: String,
    val translatedText: String
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val recommendedTracks: List<MediaTrack> = emptyList(),
    val generatedPlaylistTitle: String? = null,
    val subtitleCues: List<SubtitleCue> = emptyList(),
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)

data class PlaylistWithTracks(
    val id: Long,
    val name: String,
    val description: String,
    val isAiGenerated: Boolean,
    val tracks: List<MediaTrack>
)
