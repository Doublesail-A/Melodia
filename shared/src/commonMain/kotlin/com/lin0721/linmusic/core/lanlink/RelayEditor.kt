package com.lin0721.linmusic.core.lanlink

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.lin0721.linmusic.core.i18n.S
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Composable
private fun Label(text: String, color: Color, click: (() -> Unit)? = null) {
    BasicText(text, if (click == null) Modifier else Modifier.clickable(onClick = click).padding(10.dp),
        style = TextStyle(color = color, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium))
}

@Composable
private fun Field(value: String, fg: Color, password: Boolean = false, change: (String) -> Unit) {
    BasicTextField(
        value, change, Modifier.fillMaxWidth().border(1.dp, fg.copy(alpha = .4f), RoundedCornerShape(8.dp)).padding(12.dp),
        textStyle = TextStyle(color = fg, fontSize = 15.sp, lineHeight = 21.sp),
        cursorBrush = SolidColor(fg), singleLine = true,
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None
    )
}

@Composable
fun RelayEditor(
    config: Flow<RelayConfig?>,
    save: suspend (RelayConfig?) -> Unit,
    fg: Color,
    bg: Color,
    accent: Color
) {
    val strings = S.settingsDetail.networkStorage
    var open by remember { mutableStateOf(false) }
    val current by config.collectAsState(null)
    val label = strings.relayButton + (current?.let { " · " + it.host } ?: "")
    Label(label, accent) { open = true }
    if (!open) return
    val scope = rememberCoroutineScope()
    var host by remember(current) { mutableStateOf(current?.host.orEmpty()) }
    var port by remember(current) { mutableStateOf(current?.port?.toString() ?: "9443") }
    var token by remember(current) { mutableStateOf(current?.token.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    fun submit(value: RelayConfig?) {
        scope.launch {
            try {
                save(value)
                open = false
            } catch (_: java.io.IOException) {
                error = strings.relayError
            }
        }
    }
    Dialog(onDismissRequest = { open = false }) {
        Column(
            Modifier.widthIn(max = 430.dp).background(bg, RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Label(strings.relayHelp, fg)
            Label(strings.relayHost, fg)
            Field(host, fg) { host = it }
            Label(strings.relayPort, fg)
            Field(port, fg) { port = it }
            Label(strings.relayToken, fg)
            Field(token, fg, password = true) { token = it }
            if (current != null) Label(strings.relayRemove, accent) { submit(null) }
            error?.let { Label(it, fg) }
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                Label(S.common.cancel, fg) { open = false }
                Label(S.common.save, accent) {
                    val value = runCatching { RelayConfig(host.trim(), port.toInt(), token.trim()) }.getOrNull()
                    if (value == null) error = strings.relayInvalid else submit(value)
                }
            }
        }
    }
}
