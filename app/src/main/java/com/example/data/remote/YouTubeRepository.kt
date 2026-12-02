package com.example.data.remote

import android.text.Html
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.example.data.model.MediaTrack
import com.example.data.model.MediaType
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

private const val TAG = "YouTubeRepository"
private const val YOUTUBE_BASE_URL = "https://www.googleapis.com/youtube/v3/"

object YouTubeCatalogCache {
    private val cache = ConcurrentHashMap<String, MediaTrack>()

    fun putAll(items: List<MediaTrack>) {
        items.forEach { cache[it.id] = it }
    }

    fun findById(id: String): MediaTrack? = cache[id]
}

class YouTubeRepository {

    val isApiKeyConfigured: Boolean
        get() = resolvedApiKey().isNotEmpty()

    private fun resolvedApiKey(): String {
        val raw = BuildConfig.youtube_api_key.trim()
        return if (raw.isNotEmpty() && raw != "MY_YOUTUBE_API_KEY") raw else ""
    }

    private val apiService: YouTubeApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        Retrofit.Builder()
            .baseUrl(YOUTUBE_BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(YouTubeApiService::class.java)
    }

    suspend fun fetchTrendingMusic(): Result<List<MediaTrack>> {
        val key = resolvedApiKey()
        if (key.isEmpty()) {
            return Result.failure(IllegalStateException("youtube_api_key belum dikonfigurasi di Secrets."))
        }
        return try {
            val response = apiService.getPopularMusicVideos(apiKey = key)
            val tracks = response.items.mapNotNull { item ->
                val videoId = item.id.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val snippet = item.snippet ?: return@mapNotNull null
                snippet.toMediaTrack(videoId = videoId, category = "YouTube Trending Musik")
            }
            YouTubeCatalogCache.putAll(tracks)
            Result.success(tracks)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed fetching YouTube trending music", e)
            Result.failure(e)
        }
    }

    suspend fun searchYouTube(
        query: String,
        musicOnly: Boolean = false
    ): Result<List<MediaTrack>> {
        val key = resolvedApiKey()
        if (key.isEmpty()) {
            return Result.failure(IllegalStateException("youtube_api_key belum dikonfigurasi di Secrets."))
        }
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return Result.success(emptyList())

        return try {
            val response = apiService.searchVideos(
                query = cleanQuery,
                videoCategoryId = if (musicOnly) "10" else null,
                maxResults = 15,
                apiKey = key
            )
            val tracks = response.items.mapNotNull { item ->
                val videoId = item.id?.videoId?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val snippet = item.snippet ?: return@mapNotNull null
                snippet.toMediaTrack(
                    videoId = videoId,
                    category = if (musicOnly) "YouTube Musik" else "YouTube Resmi"
                )
            }
            YouTubeCatalogCache.putAll(tracks)
            Result.success(tracks)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "YouTube search failed for '$cleanQuery'", e)
            Result.failure(e)
        }
    }

    private fun YouTubeSnippet.toMediaTrack(videoId: String, category: String): MediaTrack {
        val decodedTitle = Html.fromHtml(title, Html.FROM_HTML_MODE_LEGACY).toString()
        val thumbUrl = thumbnails?.high?.url
            ?: thumbnails?.medium?.url
            ?: thumbnails?.defaultThumb?.url
        return MediaTrack(
            id = "yt_$videoId",
            title = decodedTitle,
            creator = channelTitle.ifBlank { "YouTube Channel" },
            mediaType = MediaType.VIDEO,
            category = category,
            moodTags = listOf("youtube", "resmi", "streaming"),
            durationLabel = "YouTube",
            durationSeconds = 240,
            streamUrl = "https://www.youtube.com/watch?v=$videoId",
            artworkRes = R.drawable.img_hero_cosmos,
            remoteArtworkUrl = thumbUrl,
            youtubeVideoId = videoId,
            description = description.ifBlank { "Video resmi dari YouTube Data API v3." },
            licenseSource = "YouTube Resmi",
            accentColorIndex = 1
        )
    }
}
