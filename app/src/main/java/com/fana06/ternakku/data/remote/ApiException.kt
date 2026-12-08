package com.fana06.ternakku.data.remote

import org.json.JSONObject

class ApiException(
    message: String,
    val statusCode: Int? = null
) : Exception(message)

object ApiErrorParser {
    fun message(statusCode: Int, rawBody: String?): String {
        val parsed = runCatching {
            val json = JSONObject(rawBody.orEmpty())
            val direct = json.optString("message").takeIf { it.isNotBlank() }
            val validation = json.optJSONArray("errors")
                ?.optJSONObject(0)
                ?.optString("msg")
                ?.takeIf { it.isNotBlank() }
            direct ?: validation
        }.getOrNull()

        return parsed ?: when (statusCode) {
            400 -> "Data belum sesuai. Periksa kembali formulir."
            401 -> "Email atau password tidak sesuai."
            403 -> "Sesi tidak valid atau sudah kedaluwarsa."
            404 -> "Data yang diminta tidak ditemukan."
            500 -> "Server mengalami kendala. Coba lagi nanti."
            else -> "Permintaan gagal dengan kode HTTP $statusCode."
        }
    }
}
