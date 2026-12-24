package com.scriptsmiths.karyakarsa.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Galat dari server atau jaringan.
 *
 * [status] bernilai 0 bila server tidak terjangkau sama sekali; [code] memuat kode galat
 * dari backend (mis. WRONG_PASSWORD, USERNAME_TAKEN) atau NETWORK untuk gangguan jaringan.
 */
class ApiException(
    val status: Int,
    val code: String,
    override val message: String,
    val body: JSONObject? = null
) : Exception(message) {
    val tidakTerhubung: Boolean get() = status == 0
    val sesiBerakhir: Boolean get() = status == 401
}

/**
 * Klien HTTP sederhana untuk backend KaryaKarsa (PHP + MySQL).
 *
 * Sengaja memakai HttpURLConnection dan org.json bawaan Android — tanpa pustaka tambahan —
 * agar proses build tidak bergantung pada unduhan dependensi baru.
 */
class ApiClient(
    private val baseUrl: String,
    private val tokenProvider: suspend () -> String?
) {

    suspend fun get(path: String): JSONObject = request("GET", path, null)

    suspend fun post(path: String, body: JSONObject? = null, withAuth: Boolean = true): JSONObject =
        request("POST", path, body ?: JSONObject(), withAuth)

    suspend fun put(path: String, body: JSONObject): JSONObject = request("PUT", path, body)

    suspend fun delete(path: String): JSONObject = request("DELETE", path, null)

    private suspend fun request(
        method: String,
        path: String,
        body: JSONObject?,
        withAuth: Boolean = true
    ): JSONObject {
        val token = if (withAuth) tokenProvider() else null
        return withContext(Dispatchers.IO) {
            val koneksi = try {
                URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection
            } catch (e: IOException) {
                throw tidakTerhubung(e)
            }
            try {
                koneksi.requestMethod = method
                koneksi.connectTimeout = 6_000
                koneksi.readTimeout = 10_000
                koneksi.setRequestProperty("Accept", "application/json")
                if (token != null) koneksi.setRequestProperty("Authorization", "Bearer $token")
                if (body != null) {
                    koneksi.doOutput = true
                    koneksi.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    koneksi.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }

                val status = koneksi.responseCode
                val stream = if (status in 200..299) koneksi.inputStream else koneksi.errorStream
                val teks = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                val json = try {
                    JSONObject(teks)
                } catch (e: JSONException) {
                    throw ApiException(status, "BAD_RESPONSE", "Balasan server tidak dikenali (HTTP $status)")
                }
                if (status !in 200..299) {
                    throw ApiException(
                        status = status,
                        code = json.optString("code", "ERROR"),
                        message = json.optString("message", "Permintaan gagal (HTTP $status)"),
                        body = json
                    )
                }
                json
            } catch (e: IOException) {
                throw tidakTerhubung(e)
            } finally {
                koneksi.disconnect()
            }
        }
    }

    private fun tidakTerhubung(e: IOException): ApiException {
        Log.w("ApiClient", "Gagal menghubungi $baseUrl", e)
        return galatJaringan()
    }

    private fun galatJaringan() = ApiException(
        status = 0,
        code = "NETWORK",
        message = "Tidak dapat terhubung ke server ($baseUrl). Pastikan Apache & MySQL XAMPP menyala dan izin 'Jaringan lokal' diberikan."
    )
}
