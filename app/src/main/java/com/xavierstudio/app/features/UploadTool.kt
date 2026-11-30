package com.xavierstudio.app.features

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xavierstudio.app.data.*
import com.xavierstudio.app.ui.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source
import java.io.IOException

private const val MAX_BYTES = 200L * 1024 * 1024

private class UriBody(
    private val ctx: Context,
    private val uri: Uri,
    private val type: MediaType?,
    private val len: Long,
) : RequestBody() {
    override fun contentType() = type
    override fun contentLength() = len
    override fun writeTo(sink: BufferedSink) {
        val ins = ctx.contentResolver.openInputStream(uri) ?: throw IOException("Berkas tidak bisa dibaca")
        ins.source().use { sink.writeAll(it) }
    }
}

@Composable
fun UploadTool() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = LocalXs.current
    var picked by remember { mutableStateOf<Uri?>(null) }
    var name by remember { mutableStateOf("") }
    var size by remember { mutableLongStateOf(-1L) }
    var loading by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<String?>(null) }
    val history = remember { mutableStateListOf<String>().also { it.addAll(LocalStore.recent(ctx, "uploads")) } }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            picked = uri
            val (n, s) = queryNameSize(ctx, uri)
            name = n; size = s; result = null; err = null
        }
    }

    fun upload() {
        val uri = picked ?: return
        if (loading) return
        if (size > MAX_BYTES) { err = "Ukuran maksimal 200 MB."; return }
        loading = true; err = null; result = null
        scope.launch {
            try {
                val type = (ctx.contentResolver.getType(uri) ?: "application/octet-stream").toMediaTypeOrNull()
                val body = MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("reqtype", "fileupload")
                    .addFormDataPart("fileToUpload", name, UriBody(ctx, uri, type, size))
                    .build()
                val text = withContext(Dispatchers.IO) {
                    val rq = Net.req("https://catbox.moe/user/api.php").post(body).build()
                    Net.client.newCall(rq).execute().use { it.body?.string()?.trim().orEmpty() }
                }
                if (text.startsWith("https://")) {
                    result = text
                    LocalStore.pushRecent(ctx, "uploads", text, 10)
                    history.clear(); history.addAll(LocalStore.recent(ctx, "uploads"))
                } else err = text.ifBlank { "Layanan tidak membalas." }.take(200)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                err = e.friendly()
            } finally {
                loading = false
            }
        }
    }

    XsButton("Pilih berkas", { picker.launch("*/*") }, Modifier.fillMaxWidth(), fill = Cyan)
    if (picked != null) {
        XsCard {
            XsText(name, weight = FontWeight.Bold, maxLines = 2)
            if (size >= 0) XsText(formatBytes(size), size = 12.sp, mono = true, color = p.muted)
        }
        XsButton(if (loading) "Mengunggah…" else "Unggah & buat tautan", { upload() }, Modifier.fillMaxWidth(), enabled = !loading)
    }
    err?.let { XsError(it) }
    result?.let { url ->
        XsCard(fill = Lime) {
            XsLabel("Tautan")
            XsText(url, weight = FontWeight.Bold, mono = true, color = OnAccent)
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            XsButton("Salin tautan", { copyText(ctx, "url", url) }, Modifier.fillMaxWidth())
            XsButton("Bagikan", { shareText(ctx, url) }, Modifier.fillMaxWidth(), fill = p.surface)
        }
    }
    if (history.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            XsLabel("Riwayat tautan (tersimpan di HP)")
            ChipGroup(history.toList(), null, { it.removePrefix("https://") }) { copyText(ctx, "url", it) }
            XsButton("Hapus riwayat", { LocalStore.clearRecent(ctx, "uploads"); history.clear() }, fill = p.surface)
        }
    }
    XsNote("Berkas diunggah ke Catbox.moe dan bisa dibuka siapa pun yang memegang tautannya. Jangan unggah data pribadi atau rahasia. Maks. 200 MB.")
}
