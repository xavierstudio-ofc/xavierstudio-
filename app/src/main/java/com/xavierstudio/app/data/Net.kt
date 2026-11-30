package com.xavierstudio.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

object Net {
    const val UA = "XavierStudio/1.0 (Android)"

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .build()
    }

    fun req(url: String): Request.Builder = Request.Builder().url(url).header("User-Agent", UA)

    /** GET teks. Mengembalikan (kode HTTP, isi). */
    suspend fun text(url: String, accept: String? = null): Pair<Int, String> = withContext(Dispatchers.IO) {
        val b = req(url)
        if (accept != null) b.header("Accept", accept)
        client.newCall(b.build()).execute().use { it.code to (it.body?.string() ?: "") }
    }

    /** GET biner dengan batas ukuran. */
    suspend fun bytes(url: String, max: Long): ByteArray = withContext(Dispatchers.IO) {
        client.newCall(req(url).build()).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("Server membalas ${resp.code}")
            val body = resp.body ?: throw IOException("Respons kosong")
            if (body.contentLength() > max) throw IOException("Berkas terlalu besar")
            val out = ByteArrayOutputStream()
            body.byteStream().use { ins ->
                val buf = ByteArray(8192)
                var total = 0L
                while (true) {
                    val n = ins.read(buf)
                    if (n == -1) break
                    total += n
                    if (total > max) throw IOException("Berkas terlalu besar")
                    out.write(buf, 0, n)
                }
            }
            out.toByteArray()
        }
    }
}
