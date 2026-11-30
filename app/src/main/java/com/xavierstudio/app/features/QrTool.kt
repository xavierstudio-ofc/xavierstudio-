package com.xavierstudio.app.features

import android.graphics.Bitmap
import android.graphics.Color as AColor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.xavierstudio.app.data.*
import com.xavierstudio.app.ui.*
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

private fun makeQr(text: String, px: Int = 768): Bitmap {
    val m = QRCodeWriter().encode(
        text, BarcodeFormat.QR_CODE, px, px,
        mapOf(EncodeHintType.MARGIN to 2, EncodeHintType.CHARACTER_SET to "UTF-8"),
    )
    val pixels = IntArray(px * px) { i -> if (m.get(i % px, i / px)) AColor.rgb(14, 14, 16) else AColor.WHITE }
    return Bitmap.createBitmap(pixels, px, px, Bitmap.Config.ARGB_8888)
}

@Composable
fun QrTool() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = LocalXs.current
    var text by rememberSaveable { mutableStateOf("") }
    val result = remember(text) {
        if (text.isBlank()) null else runCatching { makeQr(text.take(1000)) }
    }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        val b = result?.getOrNull()
        if (uri != null && b != null) scope.launch {
            val bytes = ByteArrayOutputStream().also { b.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
            writeBytesTo(ctx, uri, bytes).onSuccess { toast(ctx, "QR tersimpan") }
                .onFailure { toast(ctx, it.friendly()) }
        }
    }

    XsField(text, { text = it }, "Isi QR", placeholder = "Teks atau tautan (maks. 1000 karakter)", minLines = 3)
    result?.onSuccess { b ->
        val shape = RoundedCornerShape(10.dp)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Image(
                b.asImageBitmap(), "Kode QR", Modifier.widthIn(max = 320.dp).fillMaxWidth().aspectRatio(1f)
                    .border(2.dp, p.line, shape).clip(shape).background(Color.White),
                contentScale = ContentScale.Fit, filterQuality = FilterQuality.None,
            )
        }
        XsButton("Simpan PNG", { saver.launch("qr-${System.currentTimeMillis()}.png") }, Modifier.fillMaxWidth(), fill = Amber)
    }?.onFailure { XsError("Teks terlalu panjang untuk dijadikan QR.") }
    XsNote("QR dibuat di perangkatmu, tanpa internet.")
}
