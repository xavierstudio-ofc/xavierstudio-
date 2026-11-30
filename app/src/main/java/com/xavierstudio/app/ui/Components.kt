@file:OptIn(ExperimentalLayoutApi::class)

package com.xavierstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun XsText(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 14.sp,
    weight: FontWeight = FontWeight.Normal,
    mono: Boolean = false,
    color: Color = LocalXs.current.ink,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = size,
        fontWeight = weight,
        fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        lineHeight = size * 1.35f,
    )
}

@Composable
fun XsLabel(text: String) =
    XsText(text.uppercase(), size = 11.sp, weight = FontWeight.Bold, mono = true, color = LocalXs.current.muted)

@Composable
fun XsCard(
    modifier: Modifier = Modifier,
    fill: Color = LocalXs.current.surface,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val base = if (onClick != null)
        modifier.clickable(interactionSource = src, indication = null, role = Role.Button, onClick = onClick)
    else modifier
    Column(
        base.brutal(fill, press = if (pressed) 3.dp else 0.dp).padding(14.dp),
        content = content,
    )
}

@Composable
fun XsButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fill: Color = LocalXs.current.accent,
    enabled: Boolean = true,
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    Box(
        modifier
            .alpha(if (enabled) 1f else 0.45f)
            .clickable(interactionSource = src, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .brutal(fill, press = if (pressed && enabled) 3.dp else 0.dp),
        contentAlignment = Alignment.Center,
    ) {
        XsText(
            text.uppercase(), size = 13.sp, weight = FontWeight.Bold, mono = true, color = OnAccent,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}

@Composable
fun XsChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val p = LocalXs.current
    Box(
        Modifier
            .widthIn(max = 280.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 44.dp)
            .brutal(if (selected) p.accent else p.surface, radius = 8.dp, shadow = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        XsText(
            text, size = 12.sp, weight = FontWeight.Bold, mono = true, maxLines = 1,
            color = if (selected) OnAccent else p.ink,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
fun <T> ChipGroup(options: List<T>, selected: T?, label: (T) -> String, onSelect: (T) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { XsChip(label(it), it == selected) { onSelect(it) } }
    }
}

@Composable
fun XsTag(text: String, fill: Color) {
    val p = LocalXs.current
    val shape = RoundedCornerShape(6.dp)
    Box(Modifier.background(fill, shape).border(2.dp, p.line, shape).padding(horizontal = 8.dp, vertical = 3.dp)) {
        XsText(text.uppercase(), size = 10.sp, weight = FontWeight.Bold, mono = true, color = OnAccent)
    }
}

@Composable
fun XsField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    minLines: Int = 1,
    maxLines: Int = if (minLines > 1) 12 else 1,
    keyboard: KeyboardType = KeyboardType.Text,
    mono: Boolean = false,
) {
    val p = LocalXs.current
    Column(modifier) {
        XsLabel(label)
        Spacer(Modifier.height(6.dp))
        BasicTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth().brutal(p.surface, shadow = 3.dp).padding(12.dp),
            textStyle = TextStyle(
                color = p.ink, fontSize = 15.sp,
                fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
            ),
            cursorBrush = SolidColor(p.ink),
            minLines = minLines,
            maxLines = maxLines,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty() && placeholder.isNotEmpty()) XsText(placeholder, color = p.muted)
                    inner()
                }
            },
        )
    }
}

@Composable
fun XsNote(text: String) {
    val p = LocalXs.current
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(p.line))
        XsText(text, size = 12.sp, color = p.muted, modifier = Modifier.padding(start = 10.dp))
    }
}

@Composable
fun XsError(text: String) {
    XsCard(fill = Pink) { XsText(text, weight = FontWeight.Bold, color = OnAccent) }
}

@Composable
fun XsTopBar(title: String, onBack: (() -> Unit)?, subtitle: String? = null) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (onBack != null) {
            Box(
                Modifier
                    .size(52.dp)
                    .semantics { contentDescription = "Kembali" }
                    .clickable(role = Role.Button, onClick = onBack)
                    .brutal(LocalXs.current.accent),
                contentAlignment = Alignment.Center,
            ) { XsText("←", size = 22.sp, weight = FontWeight.Black, color = OnAccent) }
        }
        Column(Modifier.weight(1f)) {
            XsText(title, size = 22.sp, weight = FontWeight.Black, maxLines = 2)
            if (subtitle != null) XsText(subtitle, size = 12.sp, mono = true, color = LocalXs.current.muted)
        }
    }
}

@Composable
fun ScreenScaffold(
    title: String,
    onBack: (() -> Unit)?,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = LocalXs.current
    Box(
        Modifier.fillMaxSize().background(p.bg).windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(Modifier.widthIn(max = 760.dp).fillMaxSize().padding(horizontal = 16.dp)) {
            XsTopBar(title, onBack, subtitle)
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                content = content,
            )
        }
    }
}
