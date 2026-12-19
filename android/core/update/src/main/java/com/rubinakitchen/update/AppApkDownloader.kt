package com.rubinakitchen.update

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.ConnectionSpec
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

class AppApkDownloader {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    /**
     * Streams an APK over HTTPS into [dest] (via a `.tmp` sibling file),
     * reporting download progress (`0f..1f` or `null` if size is unknown),
     * and returns the lowercase 64-char SHA-256 hex digest of the downloaded file.
     */
    suspend fun download(
        url: String,
        dest: File,
        onProgress: (Float?) -> Unit,
    ): String = withContext(Dispatchers.IO) {
        val parsed = url.toHttpUrlOrNull()
            ?: throw IllegalArgumentException("Invalid update URL")
        require(parsed.isHttps) { "Update URL must use HTTPS" }

        dest.parentFile?.mkdirs()
        val tmp = File(dest.parentFile, "${dest.name}.tmp")
        if (tmp.exists()) tmp.delete()

        val request = Request.Builder()
            .url(parsed)
            .get()
            .build()

        val call = client.newCall(request)
        val response = awaitResponse(call)
        try {
            response.use { res ->
                if (!res.request.url.isHttps) {
                    throw IOException("Refusing non-HTTPS redirect")
                }
                if (!res.isSuccessful) {
                    throw IOException("Download failed with HTTP ${res.code}")
                }
                val contentType = res.header("Content-Type").orEmpty()
                if (contentType.contains("text/html", ignoreCase = true)) {
                    throw IOException("Unexpected HTML response while downloading APK")
                }
                val body = res.body ?: throw IOException("Empty download response")
                val totalBytes = body.contentLength()
                val digest = MessageDigest.getInstance("SHA-256")
                val buffer = ByteArray(8 * 1024)
                var bytesReadTotal = 0L

                onProgress(if (totalBytes > 0L) 0f else null)

                body.byteStream().use { input ->
                    FileOutputStream(tmp).use { output ->
                        while (true) {
                            coroutineContext.ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            bytesReadTotal += read
                            if (totalBytes > 0L) {
                                onProgress((bytesReadTotal.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                        output.flush()
                    }
                }

                coroutineContext.ensureActive()
                if (dest.exists() && !dest.delete()) {
                    throw IOException("Could not replace existing update file")
                }
                if (!tmp.renameTo(dest)) {
                    throw IOException("Could not finalize downloaded update file")
                }
                digest.digest().toHex()
            }
        } catch (t: Throwable) {
            tmp.delete()
            if (t is CancellationException) throw t
            throw t
        }
    }

    companion object {
        fun sha256Of(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(8 * 1024)
            FileInputStream(file).use { input ->
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    digest.update(buffer, 0, read)
                }
            }
            return digest.digest().toHex()
        }

        private fun ByteArray.toHex(): String = buildString(size * 2) {
            for (b in this@toHex) {
                val i = b.toInt() and 0xFF
                append(HEX_CHARS[i ushr 4])
                append(HEX_CHARS[i and 0x0F])
            }
        }

        private const val HEX_CHARS = "0123456789abcdef"
    }

    private suspend fun awaitResponse(call: Call): Response = suspendCancellableCoroutine { cont ->
        cont.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (cont.isActive) cont.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                if (cont.isActive) {
                    cont.resume(response)
                } else {
                    response.close()
                }
            }
        })
    }
}
