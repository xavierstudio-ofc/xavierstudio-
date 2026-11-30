package com.xavierstudio.app.ui

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xavierstudio.app.data.LocalStore
import com.xavierstudio.app.data.formatBytes
import com.xavierstudio.app.features.Category
import com.xavierstudio.app.features.Feature
import com.xavierstudio.app.features.features
import com.xavierstudio.app.features.featuresOf

@Suppress("DEPRECATION")
private fun appVersion(ctx: Context): String = try {
    val pm = ctx.packageManager
    val info = if (Build.VERSION.SDK_INT >= 33)
        pm.getPackageInfo(ctx.packageName, PackageManager.PackageInfoFlags.of(0))
    else pm.getPackageInfo(ctx.packageName, 0)
    info.versionName ?: "1.0"
} catch (e: Exception) {
    "1.0"
}

@Composable
private fun GridScreen(content: @Composable () -> Unit) {
    val p = LocalXs.current
    Box(
        Modifier.fillMaxSize().background(p.bg).windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) { Box(Modifier.widthIn(max = 1100.dp).fillMaxSize()) { content() } }
}

@Composable
fun HomeScreen(onCategory: (Category) -> Unit, onSettings: () -> Unit) {
    val p = LocalXs.current
    val ctx = LocalContext.current
    GridScreen {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(300.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.padding(top = 12.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    XsTag("v${appVersion(ctx)}", Lime)
                    XsText("XavierStudio™", size = 34.sp, weight = FontWeight.Black)
                    XsText(
                        "${Category.entries.size} kategori · ${features.size} alat",
                        size = 13.sp, mono = true, color = p.muted,
                    )
                }
            }
            items(Category.entries.toList()) { c ->
                XsCard(Modifier.fillMaxWidth(), fill = c.color, onClick = { onCategory(c) }) {
                    XsText(c.code, size = 12.sp, weight = FontWeight.Bold, mono = true, color = OnAccent)
                    Spacer(Modifier.height(18.dp))
                    XsText(c.title, size = 24.sp, weight = FontWeight.Black, color = OnAccent)
                    XsText(c.subtitle, size = 13.sp, color = OnAccent)
                    Spacer(Modifier.height(14.dp))
                    XsText("${featuresOf(c).size} ALAT  →", size = 12.sp, weight = FontWeight.Bold, mono = true, color = OnAccent)
                }
            }
            item {
                XsCard(Modifier.fillMaxWidth(), onClick = onSettings) {
                    XsText("04", size = 12.sp, weight = FontWeight.Bold, mono = true, color = p.muted)
                    Spacer(Modifier.height(18.dp))
                    XsText("Pengaturan", size = 24.sp, weight = FontWeight.Black)
                    XsText("Data, privasi, info perangkat", size = 13.sp, color = p.muted)
                    Spacer(Modifier.height(14.dp))
                    XsText("BUKA  →", size = 12.sp, weight = FontWeight.Bold, mono = true)
                }
            }
        }
    }
}

@Composable
fun CategoryScreen(cat: Category, onBack: () -> Unit, onTool: (Feature) -> Unit) {
    val p = LocalXs.current
    GridScreen {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(320.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { XsTopBar(cat.title, onBack, cat.subtitle) }
            items(featuresOf(cat)) { f ->
                XsCard(Modifier.fillMaxWidth(), onClick = { onTool(f) }) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(56.dp).brutal(cat.color, shadow = 3.dp),
                            contentAlignment = Alignment.Center,
                        ) { XsText(f.glyph, size = 14.sp, weight = FontWeight.Black, mono = true, color = OnAccent) }
                        Column(Modifier.weight(1f)) {
                            XsText(f.title, size = 17.sp, weight = FontWeight.Bold)
                            XsText(f.desc, size = 13.sp, color = p.muted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToolScreen(f: Feature, onBack: () -> Unit) {
    ScreenScaffold(f.title, onBack, f.desc) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            XsTag(if (f.online) "Butuh internet" else "Offline", if (f.online) Cyan else Lime)
            XsTag("Android ${f.minSdk}+", Amber)
        }
        if (f.supported) f.content()
        else XsError("Fitur ini membutuhkan Android API ${f.minSdk} atau lebih baru. Perangkatmu API ${Build.VERSION.SDK_INT}.")
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val p = LocalXs.current
    var usage by remember { mutableLongStateOf(LocalStore.usageBytes(ctx)) }
    var confirm by remember { mutableStateOf(false) }

    ScreenScaffold("Pengaturan", onBack, "Data, privasi, info perangkat") {
        XsCard {
            XsLabel("Perangkat")
            XsText("Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", mono = true)
            Spacer(Modifier.height(8.dp))
            XsLabel("Versi aplikasi")
            XsText(appVersion(ctx), mono = true)
            Spacer(Modifier.height(8.dp))
            XsLabel("Alat aktif di perangkat ini")
            XsText("${features.count { it.supported }} dari ${features.size}", mono = true)
        }
        XsCard {
            XsLabel("Data di HP ini")
            XsText(formatBytes(usage), size = 22.sp, weight = FontWeight.Black, mono = true)
            Spacer(Modifier.height(6.dp))
            XsText(
                "Catatan dan riwayat disimpan di penyimpanan privat aplikasi. Saat aplikasi dihapus, semua data ikut terhapus. Backup cloud dimatikan.",
                size = 13.sp, color = p.muted,
            )
        }
        if (!confirm) {
            XsButton("Hapus semua data", { confirm = true }, Modifier.fillMaxWidth(), fill = Pink)
        } else {
            XsCard(fill = Pink) {
                XsText("Hapus semua catatan dan riwayat? Tidak bisa dibatalkan.", weight = FontWeight.Bold, color = OnAccent)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                XsButton("Ya, hapus", {
                    LocalStore.clearAll(ctx); usage = LocalStore.usageBytes(ctx); confirm = false
                }, Modifier.weight(1f), fill = Pink)
                XsButton("Batal", { confirm = false }, Modifier.weight(1f), fill = p.surface)
            }
        }
        XsCard {
            XsLabel("Privasi")
            XsText(
                "Tanpa akun, iklan, atau analitik. Alat offline tidak mengirim apa pun. Alat bertanda \"Butuh internet\" hanya mengirim input yang kamu masukkan ke layanan terkait: Pollinations.ai (gambar), Catbox.moe (unggah berkas), dan GitHub (profil/repo).",
                size = 13.sp,
            )
        }
    }
}
