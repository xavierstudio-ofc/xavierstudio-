package com.xavierstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.offset

val OnAccent = Color(0xFF0E0E10)
val Lime = Color(0xFFC6FF3D)
val Cyan = Color(0xFF7DE3FF)
val Pink = Color(0xFFFF9EC7)
val Amber = Color(0xFFFFD84D)

@Immutable
class XsPalette(
    val bg: Color,
    val surface: Color,
    val ink: Color,
    val line: Color,
    val shadow: Color,
    val muted: Color,
    val accent: Color,
    val dark: Boolean,
)

private val LightPalette = XsPalette(
    bg = Color(0xFFF4F1EA), surface = Color(0xFFFFFFFF), ink = Color(0xFF0E0E10),
    line = Color(0xFF0E0E10), shadow = Color(0xFF0E0E10), muted = Color(0xFF5A5A62),
    accent = Lime, dark = false,
)
private val DarkPalette = XsPalette(
    bg = Color(0xFF121214), surface = Color(0xFF1C1C20), ink = Color(0xFFF4F1EA),
    line = Color(0xFFF4F1EA), shadow = Color(0xFF3A3A42), muted = Color(0xFFA2A2AA),
    accent = Lime, dark = true,
)

val LocalXs = staticCompositionLocalOf { LightPalette }

@Composable
fun XavierTheme(content: @Composable () -> Unit) {
    val p = if (isSystemInDarkTheme()) DarkPalette else LightPalette
    val scheme = if (p.dark) darkColorScheme(primary = Lime, onPrimary = OnAccent)
    else lightColorScheme(primary = Lime, onPrimary = OnAccent)
    CompositionLocalProvider(LocalXs provides p) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

/** Gaya neobrutalism: border tebal + bayangan solid tanpa blur. `press` menggeser kartu ke arah bayangan. */
@Composable
fun Modifier.brutal(
    fill: Color,
    radius: Dp = 10.dp,
    shadow: Dp = 4.dp,
    border: Dp = 2.dp,
    press: Dp = 0.dp,
): Modifier {
    val p = LocalXs.current
    val shape = RoundedCornerShape(radius)
    return this
        .padding(end = shadow, bottom = shadow)
        .drawBehind {
            val s = shadow.toPx()
            drawRoundRect(
                color = p.shadow,
                topLeft = Offset(s, s),
                size = size,
                cornerRadius = CornerRadius(radius.toPx()),
            )
        }
        .offset(press, press)
        .background(fill, shape)
        .border(border, p.line, shape)
}
