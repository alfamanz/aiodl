package com.salz.aiodl.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

object GalleryDownloader {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    data class SavedFile(
        val uri: Uri,
        val displayName: String,
        val location: String
    )

    fun download(
        context: Context,
        url: String,
        fileName: String,
        mimeType: String,
        isAudio: Boolean,
        onProgress: (Float?) -> Unit
    ): SavedFile {
        val resolver = context.contentResolver
        val collection: Uri = if (isAudio) {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }
        val relativeDir = if (isAudio) {
            "${Environment.DIRECTORY_MUSIC}/AIODL"
        } else {
            "${Environment.DIRECTORY_DCIM}/AIODL"
        }

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection, values)
            ?: throw IOException("Gagal membuat file di galeri.")

        try {
            val request = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 " +
                        "(KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                .header("Accept", "*/*")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Server membalas HTTP ${response.code}.")
                }
                val body = response.body ?: throw IOException("Respons kosong dari server.")
                val total = body.contentLength().takeIf { it > 0L }
                val out = resolver.openOutputStream(uri)
                    ?: throw IOException("Tidak bisa membuka file tujuan.")
                out.use { output ->
                    body.byteStream().use { input ->
                        val buffer = ByteArray(64 * 1024)
                        var written = 0L
                        var lastUpdate = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            written += read
                            if (total != null) {
                                val now = System.currentTimeMillis()
                                if (now - lastUpdate > 150L) {
                                    lastUpdate = now
                                    onProgress((written.toFloat() / total).coerceIn(0f, 1f))
                                }
                            }
                        }
                        output.flush()
                    }
                }
            }

            val done = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            resolver.update(uri, done, null, null)
            return SavedFile(uri, fileName, relativeDir)
        } catch (e: Exception) {
            try {
                resolver.delete(uri, null, null)
            } catch (_: Exception) {
            }
            throw e
        }
    }
}
