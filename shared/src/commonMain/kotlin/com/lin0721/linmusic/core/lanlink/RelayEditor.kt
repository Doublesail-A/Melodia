package com.lin0721.linmusic.core.lanlink

import androidx.compose.runtime.*
import com.lin0721.linmusic.core.i18n.S
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow

class RelayDraft internal constructor(current: RelayConfig?) {
    var host by mutableStateOf(current?.host.orEmpty())
    var port by mutableStateOf(current?.port?.toString() ?: "9443")
    var token by mutableStateOf(current?.token.orEmpty())
    var error by mutableStateOf<String?>(null)
        internal set
}

@Composable
fun RelayEditor(
    config: Flow<RelayConfig?>,
    save: suspend (RelayConfig?) -> Unit,
    trigger: @Composable (String, () -> Unit) -> Unit,
    dialog: @Composable (RelayDraft, () -> Unit, () -> Unit, (() -> Unit)?) -> Unit
) {
    val strings = S.settingsDetail.networkStorage
    var open by remember { mutableStateOf(false) }
    val current by config.collectAsState(null)
    trigger(strings.relayButton + (current?.let { " · " + it.host } ?: "")) { open = true }
    if (!open) return
    val scope = rememberCoroutineScope()
    val draft = remember(current) { RelayDraft(current) }
    fun submit(value: RelayConfig?) {
        scope.launch {
            try {
                save(value)
                open = false
            } catch (_: java.io.IOException) {
                draft.error = strings.relayError
            }
        }
    }
    dialog(
        draft,
        { open = false },
        {
            val value = runCatching {
                RelayConfig(draft.host.trim(), draft.port.toInt(), draft.token.trim())
            }.getOrNull()
            if (value == null) draft.error = strings.relayInvalid else submit(value)
        },
        if (current == null) null else ({ submit(null) })
    )
}
