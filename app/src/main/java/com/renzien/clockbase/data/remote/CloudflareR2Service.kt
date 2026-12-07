package com.renzien.clockbase.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File

/**
 * Mengunggah foto selfie / struk reimburse ke Cloudflare R2 melalui Cloudflare Worker.
 * Jika WORKER_BASE_URL masih default (belum di-deploy), otomatis mengembalikan path lokal
 * agar pengujian aplikasi tetap lancar tanpa crash.
 */
class CloudflareR2Service(
    private val client: OkHttpClient = OkHttpClient()
) {
    companion object {
        // Ganti setelah deploy Worker Cloudflare kamu (contoh: https://clockbase-media-worker.namamu.workers.dev)
        const val WORKER_BASE_URL = "https://YOUR_WORKER.workers.dev"
        const val UPLOAD_SECRET = "YOUR_UPLOAD_SECRET"
    }

    suspend fun uploadImage(
        file: File,
        folder: String, // "selfie" atau "reimburse"
        fileName: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (WORKER_BASE_URL.contains("YOUR_WORKER")) {
                // Mode lokal sementara sebelum Worker R2 di-deploy
                return@runCatching file.toURI().toString()
            }

            val bytes = file.readBytes()
            val body = bytes.toRequestBody("image/jpeg".toMediaType())
            val uploadUrl = "$WORKER_BASE_URL/upload/$folder/$fileName"

            val request = Request.Builder()
                .url(uploadUrl)
                .header("X-Upload-Key", UPLOAD_SECRET)
                .put(body)
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("Gagal unggah foto ke Cloudflare R2 (${response.code}): $raw")
                }
                val json = JSONObject(raw)
                json.getString("url")
            }
        }
    }
}