package com.xavierstudio.app.features

import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.xavierstudio.app.data.*
import com.xavierstudio.app.ui.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.random.Random

private val sizes = listOf(
    "1:1" to (768 to 768), "3:4" to (768 to 1024), "4:3" to (1024 to 768), "16:9" to (1024 to 576),
)

@Composable
fun TextToImageTool() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = LocalXs.current
    var prompt by rememberSaveable { mutableStateOf("") }
    var sizeIdx by rememberSaveable { mutableIntStateOf(0) }
    var model by rememberSaveable { mutableStateOf("flux") }
    var loading by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    var data by remember { mutableStateOf<ByteArray?>(null) }
    var bmp by remember { mutableStateOf<Bitmap?>(null) }
    val recent = remember { mutableStateListOf<String>().also { it.addAll(LocalStore.recent(ctx, "t2i")) } }

    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/jpeg")) { uri ->
        val d = data
        if (uri != null && d != null) scope.launch {
            writeBytesTo(ctx, uri, d)
                .onSuccess { toast(ctx, "Gambar tersimpan") }
                .onFailure { err = it.friendly() }
        }
    }

    fun generate() {
        val q = prompt.trim()
        if (q.isEmpty() || loading) return
        loading = true
        err = null
        scope.launch {
            try {
                val (w, h) = sizes[sizeIdx].second
                val url = "https://image.pollinations.ai/prompt/${Uri.encode(q.take(500))}" +
                    "?width=$w&height=$h&seed=${Random.nextInt(1, 999_999)}&model=$model&nologo=true&safe=true"
                val bytes = Net.bytes(url, 15_000_000)
                val b = withContext(Dispatchers.Default) { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }
                    ?: throw IOException("Respons bukan gambar")
                data = bytes
                bmp = b
                LocalStore.pushRecent(ctx, "t2i", q)
                recent.clear()
                recent.addAll(LocalStore.recent(ctx, "t2i"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                err = e.friendly()
            } finally {
                loading = false
            }
        }
    }

    XsField(prompt, { prompt = it }, "Deskripsi gambar", placeholder = "mis. kucing astronaut gaya neon", minLines = 3)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        XsLabel("Rasio")
        ChipGroup(sizes.indices.toList(), sizeIdx, { sizes[it].first }) { sizeIdx = it }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        XsLabel("Model")
        ChipGroup(listOf("flux", "turbo"), model, { it }) { model = it }
    }
    XsButton(
        if (loading) "Membuat…" else "Buat gambar", { generate() },
        Modifier.fillMaxWidth(), enabled = !loading && prompt.isNotBlank(),
    )
    if (loading) XsNote("Menunggu layanan gambar, bisa sampai sekitar 30 detik.")
    err?.let { XsError(it) }

    bmp?.let { b ->
        val shape = RoundedCornerShape(10.dp)
        Image(
            bitmap = b.asImageBitmap(),
            contentDescription = "Hasil gambar",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxWidth().aspectRatio(b.width.toFloat() / b.height)
                .border(2.dp, p.line, shape).clip(shape),
        )
        XsButton("Simpan gambar", { saver.launch("xavier-${System.currentTimeMillis()}.jpg") }, Modifier.fillMaxWidth(), fill = Cyan)
    }

    if (recent.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            XsLabel("Riwayat prompt (tersimpan di HP)")
            ChipGroup(recent.toList(), null, { it }) { prompt = it }
            XsButton("Hapus riwayat", { LocalStore.clearRecent(ctx, "t2i"); recent.clear() }, fill = p.surface)
        }
    }
    XsNote("Gambar dibuat oleh layanan pihak ketiga (Pollinations.ai). Teks yang kamu tulis dikirim ke layanan tersebut. Filter konten aman diaktifkan.")
}
