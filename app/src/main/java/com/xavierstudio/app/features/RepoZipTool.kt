package com.xavierstudio.app.features

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import org.json.JSONObject
import java.io.IOException

private class RepoInfo(
    val owner: String, val repo: String, val branch: String, val desc: String, val stars: Int, val sizeKb: Long,
)

private val PART_RE = Regex("^[A-Za-z0-9_.-]{1,100}$")
private const val MAX_ZIP = 500L * 1024 * 1024

private fun parseRepo(input: String): Pair<String, String>? {
    val s = input.trim().removePrefix("https://").removePrefix("http://").removePrefix("www.")
        .removePrefix("github.com/").trim('/')
    val parts = s.split("/")
    if (parts.size < 2) return null
    val o = parts[0]
    val r = parts[1].removeSuffix(".git")
    return if (PART_RE.matches(o) && PART_RE.matches(r)) o to r else null
}

@Composable
fun RepoZipTool() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = LocalXs.current
    var input by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<RepoInfo?>(null) }
    var progress by remember { mutableStateOf<Long?>(null) }
    var done by remember { mutableStateOf(false) }

    fun check() {
        if (loading) return
        val (o, r) = parseRepo(input) ?: run { err = "Format: pemilik/repo atau tautan GitHub."; return }
        loading = true; err = null; info = null; done = false
        scope.launch {
            try {
                val (code, body) = Net.text("https://api.github.com/repos/$o/$r", "application/vnd.github+json")
                when {
                    code == 404 -> err = "Repo tidak ditemukan atau bersifat privat."
                    code == 403 || code == 429 -> err = "Batas permintaan GitHub tercapai. Coba lagi nanti."
                    code != 200 -> err = "GitHub membalas $code."
                    else -> {
                        val j = JSONObject(body)
                        info = RepoInfo(
                            j.optJSONObject("owner")?.optString("login") ?: o,
                            j.optString("name", r), j.optString("default_branch", "main"),
                            j.optString("description").takeIf { it != "null" } ?: "",
                            j.optInt("stargazers_count"), j.optLong("size"),
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                err = e.friendly()
            } finally {
                loading = false
            }
        }
    }

    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri: Uri? ->
        val i = info
        if (uri == null || i == null) return@rememberLauncherForActivityResult
        loading = true; err = null; progress = 0; done = false
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val url = "https://codeload.github.com/${i.owner}/${i.repo}/zip/refs/heads/${Uri.encode(i.branch, "/")}"
                    Net.client.newCall(Net.req(url).build()).execute().use { resp ->
                        if (!resp.isSuccessful) throw IOException("Unduhan gagal (${resp.code}).")
                        val body = resp.body ?: throw IOException("Respons kosong")
                        val out = ctx.contentResolver.openOutputStream(uri) ?: throw IOException("Tidak bisa menulis berkas")
                        out.use { o ->
                            body.byteStream().use { ins ->
                                val buf = ByteArray(16 * 1024)
                                var total = 0L
                                while (true) {
                                    val n = ins.read(buf)
                                    if (n == -1) break
                                    total += n
                                    if (total > MAX_ZIP) throw IOException("Ukuran melebihi 500 MB.")
                                    o.write(buf, 0, n)
                                    progress = total
                                }
                            }
                        }
                    }
                }
                done = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                err = e.friendly()
            } finally {
                loading = false
                progress = null
            }
        }
    }

    XsField(input, { input = it }, "Repo GitHub", placeholder = "pemilik/repo atau https://github.com/…", mono = true)
    XsButton(if (loading && progress == null) "Memeriksa…" else "Cek repo", { check() }, Modifier.fillMaxWidth(), enabled = !loading && input.isNotBlank())
    err?.let { XsError(it) }
    info?.let { i ->
        XsCard {
            XsText("${i.owner}/${i.repo}", size = 17.sp, weight = FontWeight.Black, mono = true)
            if (i.desc.isNotBlank()) { Spacer(Modifier.height(6.dp)); XsText(i.desc) }
            Spacer(Modifier.height(8.dp))
            XsText("Branch ${i.branch}  ·  ★${i.stars}  ·  ±${formatBytes(i.sizeKb * 1024)}", size = 12.sp, mono = true, color = p.muted)
        }
        XsButton(
            if (progress != null) "Mengunduh ${formatBytes(progress ?: 0)}" else "Simpan sebagai ZIP",
            { saver.launch("${i.repo}-${i.branch.replace('/', '-')}.zip") },
            Modifier.fillMaxWidth(), fill = Cyan, enabled = !loading && i.sizeKb * 1024 <= MAX_ZIP,
        )
        if (i.sizeKb * 1024 > MAX_ZIP) XsError("Repo lebih dari 500 MB, terlalu besar untuk diunduh di sini.")
    }
    if (done) XsCard(fill = Lime) { XsText("ZIP berhasil disimpan.", weight = FontWeight.Bold, color = OnAccent) }
    XsNote("Hanya repo publik. Berkas disimpan ke lokasi yang kamu pilih lewat pemilih berkas Android, tanpa izin penyimpanan.")
}
