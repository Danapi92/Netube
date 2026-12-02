package com.example.data.catalog

import com.example.R
import com.example.data.model.MediaTrack
import com.example.data.model.MediaType
import com.example.data.remote.YouTubeCatalogCache

object LegalMediaCatalog {

    val allItems: List<MediaTrack> = listOf(
        MediaTrack(
            id = "mus_midnight_lofi",
            title = "Hujan Tengah Malam (Lo-Fi Sleep)",
            creator = "Nexa Soundscapes",
            mediaType = MediaType.MUSIC,
            category = "Tidur & Santai",
            moodTags = listOf("tidur", "santai", "tenang", "malam", "hujan", "lo-fi"),
            durationLabel = "00:36",
            durationSeconds = 36,
            streamUrl = "",
            artworkRes = R.drawable.img_cover_lofi,
            rawResId = R.raw.track_midnight_lofi,
            description = "Alunan synth lembut dan ritme lo-fi hangat untuk menemani waktu istirahat, meditasi, atau tidur nyenyak tanpa gangguan iklan.",
            licenseSource = "NexaTube Studio Audio (Offline-Ready)",
            accentColorIndex = 2
        ),
        MediaTrack(
            id = "mus_senja_akustik",
            title = "Rindu di Ujung Senja (Akustik Melow)",
            creator = "Nusa Harmony Collective",
            mediaType = MediaType.MUSIC,
            category = "Akustik & Emosi",
            moodTags = listOf("sedih", "galau", "indonesia", "akustik", "malam", "melow"),
            durationLabel = "00:36",
            durationSeconds = 36,
            streamUrl = "",
            artworkRes = R.drawable.img_cover_lofi,
            rawResId = R.raw.track_senja_akustik,
            description = "Komposisi instrumental melankolis bernuansa senja tropis untuk momen refleksi dan lagu sedih penuh perasaan.",
            licenseSource = "NexaTube Studio Audio (Offline-Ready)",
            accentColorIndex = 0
        ),
        MediaTrack(
            id = "mus_neon_pulse",
            title = "Neon Velocity — Workout Synth",
            creator = "PulseWave FM",
            mediaType = MediaType.MUSIC,
            category = "Olahraga & Energi",
            moodTags = listOf("olahraga", "lari", "gym", "semangat", "energi", "elektronik"),
            durationLabel = "00:36",
            durationSeconds = 36,
            streamUrl = "",
            artworkRes = R.drawable.img_cover_synthwave,
            rawResId = R.raw.track_neon_pulse,
            description = "Ketukan synthwave bertempo cepat dengan bass punchy untuk memacu adrenalin saat lari, gym, atau latihan kardio.",
            licenseSource = "NexaTube Studio Audio (Offline-Ready)",
            accentColorIndex = 1
        ),
        MediaTrack(
            id = "mus_deep_focus",
            title = "Quantum Flow — Deep Work Focus",
            creator = "Aether Labs Audio",
            mediaType = MediaType.MUSIC,
            category = "Fokus & Belajar",
            moodTags = listOf("fokus", "belajar", "coding", "kerja", "tenang", "ambient"),
            durationLabel = "00:36",
            durationSeconds = 36,
            streamUrl = "",
            artworkRes = R.drawable.img_ai_studio_orb,
            rawResId = R.raw.track_deep_focus,
            description = "Tekstur elektronik minimalis berpola konsisten yang dirancang untuk menjaga konsentrasi penuh saat belajar atau bekerja.",
            licenseSource = "NexaTube Studio Audio (Offline-Ready)",
            accentColorIndex = 1
        ),
        MediaTrack(
            id = "mus_cyber_sprint",
            title = "Cybernetic Sprint 140 BPM",
            creator = "Vortex Grid",
            mediaType = MediaType.MUSIC,
            category = "Olahraga & Energi",
            moodTags = listOf("olahraga", "fitness", "hiit", "cepat", "neon", "elektronik"),
            durationLabel = "00:36",
            durationSeconds = 36,
            streamUrl = "",
            artworkRes = R.drawable.img_cover_synthwave,
            rawResId = R.raw.track_cyber_sprint,
            description = "Energi elektronik futuristik bertempo 140 BPM untuk sesi HIIT, bersepeda, atau peregangan pagi.",
            licenseSource = "NexaTube Studio Audio (Offline-Ready)",
            accentColorIndex = 0
        ),
        MediaTrack(
            id = "mus_starlight_drift",
            title = "Starlight Drift — Tidur & Meditasi",
            creator = "Lunar Echoes",
            mediaType = MediaType.MUSIC,
            category = "Tidur & Santai",
            moodTags = listOf("tidur", "meditasi", "santai", "rileks", "ambient"),
            durationLabel = "00:36",
            durationSeconds = 36,
            streamUrl = "",
            artworkRes = R.drawable.img_hero_cosmos,
            rawResId = R.raw.track_starlight_drift,
            description = "Harmoni ambient luar angkasa yang halus untuk membantu menenangkan pikiran sebelum tidur.",
            licenseSource = "NexaTube Studio Audio (Offline-Ready)",
            accentColorIndex = 2
        ),
        MediaTrack(
            id = "mus_nusantara_rain",
            title = "Jejak Gerimis — Indie Chill",
            creator = "Senandung Digital",
            mediaType = MediaType.MUSIC,
            category = "Akustik & Emosi",
            moodTags = listOf("sedih", "indonesia", "santai", "hujan", "rindu", "akustik"),
            durationLabel = "00:36",
            durationSeconds = 36,
            streamUrl = "",
            artworkRes = R.drawable.img_cover_lofi,
            rawResId = R.raw.track_nusantara_rain,
            description = "Melodi pentatonis lembut bernuansa sendu dan hangat, pas didengarkan saat hujan turun di sore hari.",
            licenseSource = "NexaTube Studio Audio (Offline-Ready)",
            accentColorIndex = 0
        ),
        MediaTrack(
            id = "mus_aurora_synth",
            title = "Aurora Overdrive — Night Drive",
            creator = "Kinetix Synth",
            mediaType = MediaType.MUSIC,
            category = "Fokus & Belajar",
            moodTags = listOf("malam", "berkendara", "synthwave", "fokus", "neon"),
            durationLabel = "00:36",
            durationSeconds = 36,
            streamUrl = "",
            artworkRes = R.drawable.img_cover_synthwave,
            rawResId = R.raw.track_aurora_synth,
            description = "Groove retro-futuristik dengan pad analog luas untuk perjalanan malam atau sesi kreatif.",
            licenseSource = "NexaTube Studio Audio (Offline-Ready)",
            accentColorIndex = 1
        ),
        MediaTrack(
            id = "vid_big_buck_bunny",
            title = "Big Buck Bunny — Open Cinema 4K",
            creator = "Blender Foundation",
            mediaType = MediaType.VIDEO,
            category = "Animasi & Sinema",
            moodTags = listOf("santai", "keluarga", "komedi", "alam"),
            durationLabel = "09:56",
            durationSeconds = 596,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            artworkRes = R.drawable.img_hero_cosmos,
            remoteArtworkUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg",
            description = "Film animasi pendek open-source legendaris dari Blender Institute tentang kelinci raksasa yang membela ketenangan hutan dari tiga pengganggu.",
            licenseSource = "Creative Commons Attribution 3.0",
            accentColorIndex = 0
        ),
        MediaTrack(
            id = "vid_tears_of_steel",
            title = "Tears of Steel — Sci-Fi Cyber Visuals",
            creator = "Blender Studio",
            mediaType = MediaType.VIDEO,
            category = "Sci-Fi & Tech",
            moodTags = listOf("futuristik", "aksi", "fokus", "sinematik"),
            durationLabel = "12:14",
            durationSeconds = 734,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            artworkRes = R.drawable.img_cover_synthwave,
            remoteArtworkUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/TearsOfSteel.jpg",
            description = "Karya fiksi ilmiah live-action dan VFX open-source berlatar Amsterdam futuristik dengan skor musik atmosferik yang intens.",
            licenseSource = "Creative Commons Attribution 3.0",
            accentColorIndex = 1
        ),
        MediaTrack(
            id = "vid_sintel",
            title = "Sintel — Perjalanan Epik Fantasi",
            creator = "Blender Open Movie",
            mediaType = MediaType.VIDEO,
            category = "Animasi & Sinema",
            moodTags = listOf("sedih", "emosional", "epik", "sinematik"),
            durationLabel = "14:48",
            durationSeconds = 888,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            artworkRes = R.drawable.img_cover_lofi,
            remoteArtworkUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/Sintel.jpg",
            description = "Kisah menyentuh tentang seorang pengelana muda bernama Sintel yang mencari sahabat naganya, diiringi orkestra sinematik penuh emosi.",
            licenseSource = "Creative Commons Attribution 3.0",
            accentColorIndex = 2
        ),
        MediaTrack(
            id = "vid_elephants_dream",
            title = "Elephants Dream — Surreal Soundscapes",
            creator = "Orange Open Movie",
            mediaType = MediaType.VIDEO,
            category = "Sci-Fi & Tech",
            moodTags = listOf("eksperimental", "ambient", "malam", "fokus"),
            durationLabel = "10:53",
            durationSeconds = 653,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            artworkRes = R.drawable.img_ai_studio_orb,
            remoteArtworkUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ElephantsDream.jpg",
            description = "Eksplorasi visual surealis tentang dua karakter di dalam mesin raksasa imajinatif, cocok dinikmati dalam mode video maupun audio-only.",
            licenseSource = "Creative Commons Attribution 2.5",
            accentColorIndex = 0
        )
    )

    val videos: List<MediaTrack>
        get() = allItems.filter { it.mediaType == MediaType.VIDEO }

    val music: List<MediaTrack>
        get() = allItems.filter { it.mediaType == MediaType.MUSIC }

    val categories: List<String> = listOf(
        "Semua",
        "Video",
        "Musik",
        "YouTube Resmi",
        "Tidur & Santai",
        "Olahraga & Energi",
        "Fokus & Belajar",
        "Akustik & Emosi",
        "Animasi & Sinema",
        "Sci-Fi & Tech"
    )

    fun findById(id: String): MediaTrack? =
        allItems.find { it.id == id } ?: YouTubeCatalogCache.findById(id)

    fun search(query: String, category: String = "Semua"): List<MediaTrack> {
        val q = query.trim().lowercase()
        return allItems.filter { item ->
            val matchesCategory = when (category) {
                "Semua" -> true
                "Video" -> item.mediaType == MediaType.VIDEO
                "Musik" -> item.mediaType == MediaType.MUSIC
                "YouTube Resmi" -> false
                else -> item.category == category
            }
            val matchesQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.creator.lowercase().contains(q) ||
                item.category.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.moodTags.any { it.contains(q) }
            matchesCategory && matchesQuery
        }
    }

    fun buildAiCatalogContext(): String = allItems.joinToString("\n") { track ->
        "- id=\"${track.id}\" | type=${track.mediaType.name} | title=\"${track.title}\" | creator=\"${track.creator}\" | category=\"${track.category}\" | moods=${track.moodTags.joinToString(",")} | duration=${track.durationLabel}"
    }
}
