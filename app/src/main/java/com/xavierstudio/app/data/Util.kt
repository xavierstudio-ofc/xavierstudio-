package com.xavierstudio.app.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

fun toast(ctx: Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()

/** Android 13+ menampilkan konfirmasi salin sendiri; di bawahnya kita tampilkan toast sendiri. */
fun copyText(ctx: Context, label: String, text: String) {
    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    if (Build.VERSION.SDK_INT < 33) toast(ctx, "Disalin")
}

fun shareText(ctx: Context, text: String) {
    val i = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    ctx.startActivity(Intent.createChooser(i, null))
}

fun Throwable.friendly(): String = when (this) {
    is UnknownHostException, is ConnectException -> "Tidak ada koneksi internet."
    is SocketTimeoutException -> "Koneksi habis waktu, coba lagi."
    is SSLException -> "Koneksi aman gagal. Periksa tanggal & jam perangkat."
    else -> message ?: "Terjadi kesalahan."
}

suspend fun writeBytesTo(ctx: Context, uri: Uri, bytes: ByteArray): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
        val out = ctx.contentResolver.openOutputStream(uri) ?: throw java.io.IOException("Tidak bisa menulis berkas")
        out.use { it.write(bytes) }
    }
}

fun queryNameSize(ctx: Context, uri: Uri): Pair<String, Long> {
    var name = "berkas"
    var size = -1L
    try {
        ctx.contentResolver.query(uri, null, null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val ni = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val si = c.getColumnIndex(OpenableColumns.SIZE)
                if (ni >= 0) name = c.getString(ni) ?: name
                if (si >= 0 && !c.isNull(si)) size = c.getLong(si)
            }
        }
    } catch (_: Exception) {
    }
    return name to size
}

fun formatBytes(b: Long): String = when {
    b < 1024 -> "$b B"
    b < 1024 * 1024 -> "${b / 1024} KB"
    else -> String.format(java.util.Locale.US, "%.1f MB", b / 1048576.0)
}
