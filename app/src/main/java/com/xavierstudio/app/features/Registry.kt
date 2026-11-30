package com.xavierstudio.app.features

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.xavierstudio.app.ui.Amber
import com.xavierstudio.app.ui.Cyan
import com.xavierstudio.app.ui.Pink

enum class Category(val id: String, val title: String, val subtitle: String, val code: String, val color: Color) {
    MEDIA("media", "Media AI", "Buat gambar & bagikan berkas", "01", Pink),
    DEV("dev", "Developer", "GitHub, JSON, enkode & hash", "02", Cyan),
    UTIL("util", "Utilitas", "Alat harian yang jalan offline", "03", Amber),
}

class Feature(
    val id: String,
    val category: Category,
    val title: String,
    val desc: String,
    val glyph: String,
    val online: Boolean,
    val minSdk: Int = 21,
    val content: @Composable () -> Unit,
) {
    /** Fitur otomatis dinonaktifkan di Android yang lebih lama dari minSdk-nya. */
    val supported: Boolean get() = Build.VERSION.SDK_INT >= minSdk
}

val features: List<Feature> = listOf(
    Feature("t2i", Category.MEDIA, "Teks ke Gambar", "Buat gambar dari deskripsi teks.", "IMG", true) { TextToImageTool() },
    Feature("upload", Category.MEDIA, "Berkas ke Tautan", "Unggah berkas, dapatkan tautan.", "URL", true) { UploadTool() },
    Feature("ghprofile", Category.DEV, "Profil GitHub", "Lihat info publik akun GitHub.", "GH", true) { GithubProfileTool() },
    Feature("repozip", Category.DEV, "Repo ke ZIP", "Unduh repo publik sebagai ZIP.", "ZIP", true) { RepoZipTool() },
    Feature("json", Category.DEV, "Rapikan JSON", "Validasi, rapikan, dan padatkan JSON.", "{ }", false) { JsonTool() },
    Feature("encode", Category.DEV, "Enkode & Hash", "Base64, URL, MD5, SHA.", "B64", false) { EncodeTool() },
    Feature("qr", Category.UTIL, "Pembuat QR", "Ubah teks atau tautan jadi QR.", "QR", false) { QrTool() },
    Feature("password", Category.UTIL, "Pembuat Sandi", "Kata sandi acak yang kuat.", "PWD", false) { PasswordTool() },
    Feature("notes", Category.UTIL, "Catatan", "Catatan pribadi, tersimpan di HP.", "TXT", false) { NotesTool() },
)

fun featuresOf(c: Category) = features.filter { it.category == c }
