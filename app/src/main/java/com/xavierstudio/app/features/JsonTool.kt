package com.xavierstudio.app.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xavierstudio.app.data.copyText
import com.xavierstudio.app.ui.*
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

@Composable
fun JsonTool() {
    val ctx = LocalContext.current
    val p = LocalXs.current
    var input by rememberSaveable { mutableStateOf("") }
    var output by rememberSaveable { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    fun fmt(indent: Int) {
        err = null
        try {
            val v = JSONTokener(input.trim()).nextValue()
            val s = when (v) {
                is JSONObject -> if (indent > 0) v.toString(indent) else v.toString()
                is JSONArray -> if (indent > 0) v.toString(indent) else v.toString()
                else -> throw IllegalArgumentException("Harus berupa objek { } atau array [ ].")
            }
            output = s.replace("\\/", "/")
        } catch (e: Exception) {
            output = ""
            err = "JSON tidak valid: " + (e.message ?: "format salah")
        }
    }

    XsField(input, { input = it }, "Input JSON", placeholder = "{\"nama\":\"Xavier\"}", minLines = 6, maxLines = 14, mono = true)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        XsButton("Rapikan", { fmt(2) }, Modifier.weight(1f), enabled = input.isNotBlank())
        XsButton("Padatkan", { fmt(0) }, Modifier.weight(1f), fill = Cyan, enabled = input.isNotBlank())
    }
    err?.let { XsError(it) }
    if (output.isNotEmpty()) {
        XsCard {
            XsLabel("Hasil")
            XsText(output, size = 13.sp, mono = true)
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            XsButton("Salin hasil", { copyText(ctx, "json", output) }, Modifier.fillMaxWidth())
            XsButton("Pakai sebagai input", { input = output }, Modifier.fillMaxWidth(), fill = p.surface)
        }
    }
    XsNote("Diproses sepenuhnya di perangkatmu, tanpa internet.")
}
