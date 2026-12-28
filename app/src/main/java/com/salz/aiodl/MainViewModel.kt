package com.salz.aiodl

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.salz.aiodl.data.GalleryDownloader
import com.salz.aiodl.data.TikWmClient
import com.salz.aiodl.data.TikWmData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

data class AiodlUiState(
    val url: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val result: TikWmData? = null,
    val previewUrl: String? = null,
    val downloading: Boolean = false,
    val downloadProgress: Float? = null,
    val downloadLabel: String? = null,
    val savedMessage: String? = null,
    val autoMode: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(AiodlUiState())
    val state: StateFlow<AiodlUiState> = _state.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun updateUrl(value: String) {
        _state.update { it.copy(url = value, error = null) }
    }

    fun consumeMessage() {
        _message.value = null
    }

    /** Dipanggil saat user share link TikTok dari aplikasi TikTok ke AIODL. */
    fun handleSharedUrl(text: String) {
        val url = extractSharedUrl(text)
        if (url.isBlank()) return
        _state.update { it.copy(url = url, autoMode = true, error = null) }
        analyzeInternal(autoDownload = true)
    }

    fun analyze() {
        analyzeInternal(autoDownload = false)
    }

    private fun analyzeInternal(autoDownload: Boolean) {
        val raw = _state.value.url.trim()
        if (raw.isEmpty()) {
            _state.update { it.copy(error = "Tempel link TikTok dulu ya.") }
            return
        }
        if (!raw.startsWith("http://") && !raw.startsWith("https://")) {
            _state.update { it.copy(error = "Link harus diawali http:// atau https://") }
            return
        }
        if (!raw.contains("tiktok", ignoreCase = true)) {
            _state.update { it.copy(error = "Itu bukan link TikTok.") }
            return
        }

        _state.update {
            it.copy(
                loading = true,
                error = null,
                result = null,
                previewUrl = null,
                downloading = false,
                downloadProgress = null,
                downloadLabel = null,
                savedMessage = null
            )
        }
        viewModelScope.launch {
            try {
                val res = TikWmClient.api.fetchInfo(raw)
                val data = res.data
                if (res.code == 0 && data != null) {
                    _state.update { it.copy(loading = false, result = data) }
                    if (autoDownload) {
                        downloadVideo(true)
                    }
                } else {
                    _state.update {
                        it.copy(
                            loading = false,
                            error = res.msg?.takeIf { m -> m.isNotBlank() }
                                ?: "Gagal mengambil data dari TikWM."
                        )
                    }
                }
            } catch (e: IOException) {
                _state.update {
                    it.copy(
                        loading = false,
                        error = "Tidak bisa terhubung ke TikWM. Cek koneksi internet."
                    )
                }
            } catch (e: HttpException) {
                _state.update {
                    it.copy(loading = false, error = "TikWM membalas HTTP ${e.code()}.")
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(loading = false, error = e.message ?: "Terjadi kesalahan.")
                }
            }
        }
    }

    fun downloadVideo(hd: Boolean) {
        if (_state.value.downloading) return
        val data = _state.value.result ?: return
        val hdUrl = data.hdplay?.takeIf { it.isNotBlank() }
        val url = if (hd && hdUrl != null) hdUrl else data.play
        if (url.isNullOrBlank()) {
            _message.value = if (hd) "Video HD tidak tersedia untuk konten ini." else "Link video tidak tersedia."
            return
        }
        val id = data.id?.takeIf { it.isNotBlank() } ?: System.currentTimeMillis().toString()
        val isHd = hd && hdUrl != null
        val fileName = "tiktok_${id}_${if (isHd) "hd" else "sd"}.mp4"
        startDownload(url, fileName, "video/mp4", isAudio = false, label = if (isHd) "Video HD" else "Video")
    }

    fun downloadMusic() {
        if (_state.value.downloading) return
        val data = _state.value.result ?: return
        val url = data.music?.takeIf { it.isNotBlank() } ?: data.musicInfo?.play
        if (url.isNullOrBlank()) {
            _message.value = "Audio tidak tersedia."
            return
        }
        val id = data.id?.takeIf { it.isNotBlank() } ?: System.currentTimeMillis().toString()
        startDownload(
            url = url,
            fileName = "tiktok_${id}_music.mp3",
            mimeType = "audio/mpeg",
            isAudio = true,
            label = "Audio MP3"
        )
    }

    private fun startDownload(url: String, fileName: String, mimeType: String, isAudio: Boolean, label: String) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    downloading = true,
                    downloadProgress = null,
                    downloadLabel = label,
                    savedMessage = null,
                    error = null
                )
            }
            try {
                val saved = withContext(Dispatchers.IO) {
                    GalleryDownloader.download(
                        context = getApplication(),
                        url = url,
                        fileName = fileName,
                        mimeType = mimeType,
                        isAudio = isAudio,
                        onProgress = { progress ->
                            _state.update { current ->
                                if (current.downloading) current.copy(downloadProgress = progress) else current
                            }
                        }
                    )
                }
                val location = if (isAudio) "Music/AIODL" else "DCIM/AIODL"
                _state.update {
                    it.copy(
                        downloading = false,
                        downloadProgress = null,
                        downloadLabel = null,
                        savedMessage = "$label tersimpan di Galeri ($location)"
                    )
                }
                _message.value = "$label tersimpan di Galeri"
            } catch (e: Exception) {
                _state.update {
                    it.copy(downloading = false, downloadProgress = null, downloadLabel = null)
                }
                _message.value = "Gagal mengunduh: ${e.message ?: "kesalahan tidak diketahui"}"
            }
        }
    }

    fun showPreview() {
        val data = _state.value.result ?: return
        val url = data.hdplay?.takeIf { it.isNotBlank() } ?: data.play
        if (url.isNullOrBlank()) {
            _message.value = "Video tidak bisa diputar."
            return
        }
        _state.update { it.copy(previewUrl = url) }
    }

    fun closePreview() {
        _state.update { it.copy(previewUrl = null) }
    }

    private fun extractSharedUrl(text: String): String {
        val match = Regex("https?://\\S+").find(text)
        return (match?.value ?: text).trim().trimEnd('.', ',', ')')
    }
}
