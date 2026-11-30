package com.xavierstudio.app.features

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xavierstudio.app.data.copyText
import com.xavierstudio.app.ui.*
import java.security.SecureRandom
import kotlin.math.ln
import kotlin.math.roundToInt

private const val UP = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
private const val LO = "abcdefghijklmnopqrstuvwxyz"
private const val DG = "0123456789"
private const val SY = "!@#$%^&*()-_=+[]{};:,.?"

private val rnd = SecureRandom()

private fun generate(len: Int, sets: List<String>): String {
    if (sets.isEmpty()) return ""
    val pool = sets.joinToString("")
    val chars = ArrayList<Char>(len)
    sets.forEach { chars.add(it[rnd.nextInt(it.length)]) }
    while (chars.size < len) chars.add(pool[rnd.nextInt(pool.length)])
    for (i in chars.indices.reversed()) {
        val j = rnd.nextInt(i + 1)
        val t = chars[i]; chars[i] = chars[j]; chars[j] = t
    }
    return chars.joinToString("")
}

@Composable
fun PasswordTool() {
    val ctx = LocalContext.current
    val p = LocalXs.current
    var len by rememberSaveable { mutableIntStateOf(16) }
    var up by rememberSaveable { mutableStateOf(true) }
    var lo by rememberSaveable { mutableStateOf(true) }
    var dg by rememberSaveable { mutableStateOf(true) }
    var sy by rememberSaveable { mutableStateOf(true) }
    var seed by rememberSaveable { mutableIntStateOf(0) }
    val sets = listOfNotNull(UP.takeIf { up }, LO.takeIf { lo }, DG.takeIf { dg }, SY.takeIf { sy })
    val pwd = remember(len, up, lo, dg, sy, seed) { generate(len, sets) }
    val bits = if (sets.isEmpty()) 0.0 else len * ln(sets.joinToString("").length.toDouble()) / ln(2.0)
    val (label, frac, fill) = when {
        bits < 50 -> Triple("Lemah", 0.25f, Pink)
        bits < 70 -> Triple("Sedang", 0.5f, Amber)
        bits < 100 -> Triple("Kuat", 0.8f, Lime)
        else -> Triple("Sangat kuat", 1f, Cyan)
    }

    XsCard(fill = p.surface) {
        XsLabel("Kata sandi")
        XsText(pwd.ifEmpty { "Pilih minimal satu jenis karakter" }, size = 20.sp, weight = FontWeight.Bold, mono = true)
    }
    val shape = RoundedCornerShape(6.dp)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        XsLabel("Kekuatan: $label (${bits.roundToInt()} bit)")
        Box(Modifier.fillMaxWidth().height(14.dp).border(2.dp, p.line, shape).clip6()) {
            Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(fill))
        }
    }
    Column {
        XsLabel("Panjang: $len")
        Slider(
            value = len.toFloat(), onValueChange = { len = it.roundToInt() }, valueRange = 8f..64f,
            colors = SliderDefaults.colors(
                thumbColor = p.ink, activeTrackColor = p.accent, inactiveTrackColor = p.muted.copy(alpha = 0.35f),
            ),
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        XsLabel("Karakter")
        FlowRowChips(up, lo, dg, sy, { up = !up }, { lo = !lo }, { dg = !dg }, { sy = !sy })
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        XsButton("Acak ulang", { seed++ }, Modifier.weight(1f), fill = Cyan)
        XsButton("Salin", { copyText(ctx, "sandi", pwd) }, Modifier.weight(1f), enabled = pwd.isNotEmpty())
    }
    XsNote("Dibuat di perangkatmu dengan pengacak aman (SecureRandom). Kata sandi tidak disimpan.")
}

@Composable
private fun FlowRowChips(
    up: Boolean, lo: Boolean, dg: Boolean, sy: Boolean,
    tUp: () -> Unit, tLo: () -> Unit, tDg: () -> Unit, tSy: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        XsChip("A-Z", up, tUp); XsChip("a-z", lo, tLo); XsChip("0-9", dg, tDg); XsChip("!@#", sy, tSy)
    }
}

private fun Modifier.clip6(): Modifier = this.then(Modifier.clip(RoundedCornerShape(6.dp)))
