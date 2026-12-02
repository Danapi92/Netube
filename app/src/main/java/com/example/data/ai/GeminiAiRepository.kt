package com.example.data.ai

import android.util.Log
import com.example.data.catalog.LegalMediaCatalog
import com.example.data.model.MediaTrack
import com.example.data.model.SubtitleCue
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiAiRepository"
private const val MODEL_NAME = "gemini-3.8-flash"
private const val AI_TIMEOUT_MS = 60_000L

data class SmartPlaylistResult(
    val title: String,
    val summary: String,
    val tracks: List<MediaTrack>
)

data class SubtitleGenerationResult(
    val languagePair: String,
    val cues: List<SubtitleCue>
)

class GeminiAiRepository {

    private val chatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content {
                text(
                    """
                    Kamu adalah NexaAI, asisten musik dan video pintar di aplikasi NexaTube AI (pemutar media bebas iklan & legal).
                    Jawablah secara ramah, ringkas, dan natural dalam Bahasa Indonesia (atau ikuti bahasa pengguna).
                    Gunakan katalog legal berikut saat merekomendasikan musik atau video, dan sebutkan judul tepatnya bila relevan:
                    ${LegalMediaCatalog.buildAiCatalogContext()}
                    """.trimIndent()
                )
            }
        )
    }

    private val smartPlaylistSchema = Schema.obj(
        properties = mapOf(
            "playlistTitle" to Schema.string(description = "Judul playlist singkat dan kreatif"),
            "moodSummary" to Schema.string(description = "Penjelasan singkat suasana hati dan alasan pemilihan lagu/video"),
            "trackIds" to Schema.array(
                items = Schema.string(description = "ID item dari katalog yang cocok"),
                description = "Daftar 2 sampai 5 ID item katalog yang paling sesuai"
            )
        )
    )

    private val smartPlaylistModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = smartPlaylistSchema
            }
        )
    }

    private val subtitleSchema = Schema.obj(
        properties = mapOf(
            "languagePair" to Schema.string(description = "Pasangan bahasa subtitle, misal English -> Indonesia"),
            "cues" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "timeRange" to Schema.string(description = "Rentang waktu seperti 00:00 - 00:15"),
                        "originalText" to Schema.string(description = "Narasi atau lirik asli"),
                        "translatedText" to Schema.string(description = "Terjemahan Bahasa Indonesia yang alami")
                    )
                ),
                description = "5 sampai 8 baris subtitle berurutan"
            )
        )
    )

    private val subtitleModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = subtitleSchema
            }
        )
    }

    fun streamAssistantReply(
        userPrompt: String,
        currentlyPlaying: MediaTrack?
    ): Flow<String> = flow {
        val contextNote = if (currentlyPlaying != null) {
            "\n[Konteks Media Sedang Diputar: \"${currentlyPlaying.title}\" oleh ${currentlyPlaying.creator} (${currentlyPlaying.mediaType.name}, kategori ${currentlyPlaying.category}). Deskripsi: ${currentlyPlaying.description}]"
        } else {
            ""
        }

        val accumulated = StringBuilder()
        try {
            withTimeout(AI_TIMEOUT_MS) {
                chatModel.generateContentStream(userPrompt + contextNote).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("AI tidak mengembalikan teks jawaban.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Streaming chat timed out", e)
            throw IllegalStateException("Permintaan AI melebihi batas waktu 60 detik. Silakan coba lagi.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Streaming chat failed", e)
            throw e
        }
    }

    suspend fun generateSmartPlaylist(userRequest: String): SmartPlaylistResult {
        val prompt = """
            Permintaan pengguna: "$userRequest"
            Pilih 2 sampai 5 item PALING COCOK dari katalog di bawah ini (gunakan ID persisnya).
            Jika permintaan menyebut tidur/santai, pilih kategori Tidur & Santai atau musik tenang.
            Jika menyebut sedih/galau/Indonesia/akustik, pilih kategori Akustik & Emosi atau video emosional.
            Jika menyebut olahraga/gym/lari/energi, pilih kategori Olahraga & Energi.
            Katalog tersedia:
            ${LegalMediaCatalog.buildAiCatalogContext()}
        """.trimIndent()

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                smartPlaylistModel.generateContent(prompt)
            }
            val jsonText = response.text ?: throw IllegalStateException("Model mengembalikan JSON kosong.")
            val json = JSONObject(jsonText)
            val title = json.optString("playlistTitle", "Mix Pilihan AI")
            val summary = json.optString("moodSummary", "Playlist kurasi pintar sesuai permintaan Anda.")
            val idsArray = json.optJSONArray("trackIds")
            val resolvedTracks = buildList {
                if (idsArray != null) {
                    for (i in 0 until idsArray.length()) {
                        val id = idsArray.optString(i)
                        LegalMediaCatalog.findById(id)?.let { add(it) }
                    }
                }
            }.distinctBy { it.id }

            SmartPlaylistResult(
                title = title,
                summary = summary,
                tracks = resolvedTracks.ifEmpty { LegalMediaCatalog.music.take(3) }
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Smart playlist generation timed out", e)
            throw IllegalStateException("Pembuatan playlist AI melebihi batas waktu 60 detik.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Smart playlist generation failed", e)
            throw e
        }
    }

    suspend fun summarizeMedia(track: MediaTrack): String {
        val prompt = """
            Ringkas video/musik berikut secara terstruktur dalam Bahasa Indonesia (maksimal 4 poin singkat + 1 kesimpulan suasana):
            Judul: ${track.title}
            Kreator: ${track.creator}
            Tipe: ${track.mediaType.name}
            Kategori: ${track.category}
            Tag Mood: ${track.moodTags.joinToString(", ")}
            Durasi: ${track.durationLabel}
            Deskripsi: ${track.description}
            Lisensi: ${track.licenseSource}
        """.trimIndent()

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                chatModel.generateContent(prompt)
            }
            response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Ringkasan kosong dari model.")
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Media summary timed out", e)
            throw IllegalStateException("Ringkasan AI melebihi batas waktu 60 detik.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Media summary failed", e)
            throw e
        }
    }

    suspend fun generateTranslatedSubtitles(
        track: MediaTrack,
        targetLanguage: String = "Indonesia"
    ): SubtitleGenerationResult {
        val prompt = """
            Buatkan 6 segmen subtitle & terjemahan sinkron untuk media berikut dalam format bilingual (Inggris -> $targetLanguage):
            Judul: ${track.title}
            Kreator: ${track.creator}
            Tipe: ${track.mediaType.name}
            Durasi: ${track.durationLabel}
            Deskripsi: ${track.description}
            Pastikan timeRange realistis mulai dari 00:00 dan sesuai konteks cerita atau suasana musiknya.
        """.trimIndent()

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                subtitleModel.generateContent(prompt)
            }
            val jsonText = response.text ?: throw IllegalStateException("Subtitle JSON kosong.")
            val json = JSONObject(jsonText)
            val langPair = json.optString("languagePair", "English -> $targetLanguage")
            val cuesJson = json.optJSONArray("cues")
            val cues = buildList {
                if (cuesJson != null) {
                    for (i in 0 until cuesJson.length()) {
                        val obj = cuesJson.optJSONObject(i) ?: continue
                        add(
                            SubtitleCue(
                                timeRange = obj.optString("timeRange", "00:00 - 00:15"),
                                originalText = obj.optString("originalText", ""),
                                translatedText = obj.optString("translatedText", "")
                            )
                        )
                    }
                }
            }
            if (cues.isEmpty()) {
                throw IllegalStateException("Model tidak menghasilkan baris subtitle.")
            }
            SubtitleGenerationResult(languagePair = langPair, cues = cues)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Subtitle generation timed out", e)
            throw IllegalStateException("Pembuatan subtitle AI melebihi batas waktu 60 detik.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Subtitle generation failed", e)
            throw e
        }
    }
}
