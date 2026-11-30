package com.xavierstudio.app.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xavierstudio.app.data.LocalStore
import com.xavierstudio.app.ui.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesTool() {
    val ctx = LocalContext.current
    val p = LocalXs.current
    val notes = remember { mutableStateListOf<LocalStore.Note>().also { it.addAll(LocalStore.notes(ctx)) } }
    var editing by rememberSaveable { mutableStateOf<Long?>(null) } // null = daftar, 0 = baru
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    val fmt = remember { SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()) }

    fun persist() {
        LocalStore.saveNotes(ctx, notes.toList())
        val sorted = LocalStore.notes(ctx)
        notes.clear(); notes.addAll(sorted)
    }

    val id = editing
    if (id == null) {
        XsButton("Catatan baru", { title = ""; body = ""; editing = 0L }, Modifier.fillMaxWidth())
        if (notes.isEmpty()) XsNote("Belum ada catatan. Catatan hanya tersimpan di HP ini dan terhapus saat aplikasi dihapus.")
        notes.forEach { n ->
            XsCard(Modifier.fillMaxWidth(), onClick = { title = n.title; body = n.body; editing = n.id }) {
                XsText(n.title.ifBlank { "Tanpa judul" }, weight = FontWeight.Bold, maxLines = 1)
                if (n.body.isNotBlank()) XsText(n.body, size = 13.sp, color = p.muted, maxLines = 2)
                Spacer(Modifier.height(6.dp))
                XsText(fmt.format(Date(n.updated)), size = 11.sp, mono = true, color = p.muted)
            }
        }
    } else {
        XsField(title, { title = it }, "Judul")
        XsField(body, { body = it }, "Isi", minLines = 8, maxLines = 20)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            XsButton("Simpan", {
                if (title.isNotBlank() || body.isNotBlank()) {
                    val now = System.currentTimeMillis()
                    val nid = if (id == 0L) now else id
                    val rest = notes.filter { it.id != nid }
                    notes.clear(); notes.addAll(rest + LocalStore.Note(nid, title.trim(), body, now))
                    persist()
                }
                editing = null
            }, Modifier.weight(1f))
            XsButton("Batal", { editing = null }, Modifier.weight(1f), fill = p.surface)
        }
        if (id != 0L) XsButton("Hapus catatan", {
            notes.removeAll { it.id == id }
            persist()
            editing = null
        }, Modifier.fillMaxWidth(), fill = Pink)
    }
}
