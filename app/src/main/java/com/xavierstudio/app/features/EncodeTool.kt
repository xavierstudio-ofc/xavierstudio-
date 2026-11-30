package com.xavierstudio.app.features

import android.util.Base64
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xavierstudio.app.data.copyText
import com.xavierstudio.app.ui.*
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest

private val ops = listOf("Base64 ➜", "Base64 ⇦", "URL ➜", "URL ⇦", "MD5", "SHA-1", "SHA-256", "SHA-512")

private fun hash(algo: String, s: String): String =
    MessageDigest.getInstance(algo).digest(s.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

private fun compute(op: String, s: String): Result<String> = runCatching {
    when (op) {
        "Base64 ➜" -> Base64.encodeToString(s.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        "Base64 ⇦" -> String(Base64.decode(s.trim(), Base64.DEFAULT), Charsets.UTF_8)
        "URL ➜" -> URLEncoder.encode(s, "UTF-8")
        "URL ⇦" -> URLDecoder.decode(s, "UTF-8")
        "MD5" -> hash("MD5", s)
        "SHA-1" -> hash("SHA-1", s)
        "SHA-256" -> hash("SHA-256", s)
        else -> hash("SHA-512", s)
    }
}

@Composable
fun EncodeTool() {
    val ctx = LocalContext.current
    val p = LocalXs.current
    var input by rememberSaveable { mutableStateOf("") }
    var op by rememberSaveable { mutableStateOf(ops[0]) }
    val result = remember(input, op) { if (input.isEmpty()) null else compute(op, input) }

    XsField(input, { input = it }, "Teks", placeholder = "Ketik atau tempel teks", minLines = 4, mono = true)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        XsLabel("Operasi")
        ChipGroup(ops, op, { it }) { op = it }
    }
    result?.onSuccess { out ->
        XsCard {
            XsLabel("Hasil")
            XsText(out, size = 13.sp, mono = true)
        }
        XsButton("Salin hasil", { copyText(ctx, "hasil", out) }, Modifier.fillMaxWidth())
    }?.onFailure { XsError("Input tidak valid untuk operasi ini.") }
    if (op == "MD5" || op == "SHA-1") XsNote("MD5 dan SHA-1 hanya cocok untuk checksum, bukan untuk keamanan kata sandi.")
    XsNote("Diproses sepenuhnya di perangkatmu, tanpa internet.")
}
