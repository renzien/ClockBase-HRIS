package com.renzien.clockbase.data.remote

import com.renzien.clockbase.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Mengunggah foto selfie / struk reimburse ke Cloudflare KV via Pages Functions (https://clockbase-media.pages.dev).
 * Endpoint & secret dibaca dari BuildConfig (local.properties) agar aman untuk repo GitHub Public.
 */
class CloudflareR2Service(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()
) {
    suspend fun uploadImage(
        file: File,
        folder: String, // "selfie" atau "reimburse"
        fileName: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val baseUrl = BuildConfig.CLOUDFLARE_MEDIA_URL.trim().trimEnd('/')
            val uploadSecret = BuildConfig.CLOUDFLARE_UPLOAD_SECRET.trim()

            if (baseUrl.isBlank() || uploadSecret.isBlank() || baseUrl.contains("YOUR_WORKER")) {
                return@runCatching file.toURI().toString()
            }

            val bytes = file.readBytes()
            val body = bytes.toRequestBody("image/jpeg".toMediaType())
            val uploadUrl = "$baseUrl/upload/$folder/$fileName"

            val request = Request.Builder()
                .url(uploadUrl)
                .header("X-Upload-Key", uploadSecret)
                .put(body)
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("Gagal unggah foto ke Cloudflare (${response.code}): $raw")
                }
                val json = JSONObject(raw)
                json.getString("url")
            }
        }
    }
}
