package com.xavierstudio.app.features

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xavierstudio.app.data.*
import com.xavierstudio.app.ui.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private class Profile(
    val login: String, val name: String, val bio: String, val location: String, val company: String,
    val blog: String, val created: String, val repos: Int, val followers: Int, val following: Int,
    val avatar: Bitmap?, val top: List<String>,
)

private val USER_RE = Regex("^[A-Za-z0-9](?:[A-Za-z0-9-]{0,38})$")

@Composable
fun GithubProfileTool() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = LocalXs.current
    var user by rememberSaveable { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    var profile by remember { mutableStateOf<Profile?>(null) }
    val recent = remember { mutableStateListOf<String>().also { it.addAll(LocalStore.recent(ctx, "gh_users")) } }

    fun search(name: String = user) {
        val u = name.trim().removePrefix("@")
        if (loading) return
        if (!USER_RE.matches(u)) { err = "Username GitHub tidak valid."; return }
        loading = true; err = null
        scope.launch {
            try {
                val acc = "application/vnd.github+json"
                val (code, body) = Net.text("https://api.github.com/users/$u", acc)
                when {
                    code == 404 -> err = "Pengguna tidak ditemukan."
                    code == 403 || code == 429 -> err = "Batas permintaan GitHub tercapai. Coba lagi nanti."
                    code != 200 -> err = "GitHub membalas $code."
                    else -> {
                        val o = JSONObject(body)
                        val repos = try {
                            val (c2, b2) = Net.text("https://api.github.com/users/$u/repos?per_page=5&sort=updated", acc)
                            if (c2 == 200) JSONArray(b2).let { a ->
                                List(a.length()) { i ->
                                    val r = a.getJSONObject(i)
                                    val lang = r.optString("language").takeIf { it != "null" && it.isNotBlank() }
                                    "${r.optString("name")}  ★${r.optInt("stargazers_count")}" + (lang?.let { " · $it" } ?: "")
                                }
                            } else emptyList()
                        } catch (e: CancellationException) { throw e } catch (e: Exception) { emptyList() }
                        val avatar = try {
                            val b = Net.bytes(o.optString("avatar_url") + "&s=200", 2_000_000)
                            BitmapFactory.decodeByteArray(b, 0, b.size)
                        } catch (e: CancellationException) { throw e } catch (e: Exception) { null }
                        fun s(k: String) = o.optString(k).takeIf { it != "null" } ?: ""
                        profile = Profile(
                            o.optString("login"), s("name"), s("bio"), s("location"), s("company"), s("blog"),
                            s("created_at").take(10), o.optInt("public_repos"), o.optInt("followers"),
                            o.optInt("following"), avatar, repos,
                        )
                        LocalStore.pushRecent(ctx, "gh_users", u)
                        recent.clear(); recent.addAll(LocalStore.recent(ctx, "gh_users"))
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

    XsField(user, { user = it }, "Username GitHub", placeholder = "mis. torvalds")
    XsButton(if (loading) "Mencari…" else "Cari profil", { search() }, Modifier.fillMaxWidth(), enabled = !loading && user.isNotBlank())
    err?.let { XsError(it) }

    profile?.let { pr ->
        XsCard {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                pr.avatar?.let {
                    val shape = RoundedCornerShape(10.dp)
                    Image(it.asImageBitmap(), "Foto profil", Modifier.size(72.dp).border(2.dp, p.line, shape).clip(shape))
                }
                Column(Modifier.weight(1f)) {
                    XsText(pr.name.ifBlank { pr.login }, size = 18.sp, weight = FontWeight.Black)
                    XsText("@${pr.login}", size = 13.sp, mono = true, color = p.muted)
                }
            }
            if (pr.bio.isNotBlank()) { Spacer(Modifier.height(10.dp)); XsText(pr.bio) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("Repo" to pr.repos, "Pengikut" to pr.followers, "Mengikuti" to pr.following).forEachIndexed { i, (l, v) ->
                XsCard(Modifier.weight(1f), fill = listOf(Lime, Cyan, Pink)[i]) {
                    XsText(v.toString(), size = 20.sp, weight = FontWeight.Black, mono = true, color = OnAccent)
                    XsText(l, size = 11.sp, mono = true, color = OnAccent, maxLines = 1)
                }
            }
        }
        XsCard {
            listOf("Lokasi" to pr.location, "Perusahaan" to pr.company, "Situs" to pr.blog, "Bergabung" to pr.created)
                .filter { it.second.isNotBlank() }.forEach { (k, v) ->
                    XsLabel(k); XsText(v, mono = true); Spacer(Modifier.height(8.dp))
                }
        }
        if (pr.top.isNotEmpty()) XsCard {
            XsLabel("Repo terbaru diperbarui")
            Spacer(Modifier.height(6.dp))
            pr.top.forEach { XsText(it, mono = true, size = 13.sp); Spacer(Modifier.height(4.dp)) }
        }
    }
    if (recent.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            XsLabel("Pencarian terakhir (tersimpan di HP)")
            ChipGroup(recent.toList(), null, { it }) { user = it; search(it) }
            XsButton("Hapus riwayat", { LocalStore.clearRecent(ctx, "gh_users"); recent.clear() }, fill = p.surface)
        }
    }
    XsNote("Data diambil dari API publik GitHub (tanpa login). Batas sekitar 60 permintaan per jam per jaringan.")
}
