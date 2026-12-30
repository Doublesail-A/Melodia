package com.lin0721.linmusic.feature.settings.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lin0721.linmusic.core.i18n.S
import androidx.compose.material3.AlertDialog
import com.lin0721.linmusic.core.ui.components.MelodiaTextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.flow.Flow
import com.lin0721.linmusic.core.lanlink.RelayConfig
import com.lin0721.linmusic.core.lanlink.RelayEditor

@Composable
internal fun RelaySettingsEditor(config: Flow<RelayConfig?>, save: suspend (RelayConfig?) -> Unit) {
    val strings = S.settingsDetail.networkStorage
    RelayEditor(config, save, trigger = { label, open ->
        MelodiaTextButton(onClick = open) { Text(label) }
    }) { draft, dismiss, confirm, remove ->
        AlertDialog(
            title = { Text(strings.relayTitle) },
            onDismissRequest = dismiss,
            dismissButton = { MelodiaTextButton(onClick = dismiss) { Text(S.common.cancel) } },
            confirmButton = { MelodiaTextButton(onClick = confirm) { Text(S.common.save) } },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(strings.relayHelp)
                    OutlinedTextField(
                        value = draft.host,
                        onValueChange = { draft.host = it },
                        label = { Text(strings.relayHost) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draft.port,
                        onValueChange = { draft.port = it },
                        label = { Text(strings.relayPort) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draft.token,
                        onValueChange = { draft.token = it },
                        label = { Text(strings.relayToken) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (remove != null) MelodiaTextButton(onClick = remove) { Text(strings.relayRemove) }
                    draft.error?.let { Text(it) }
                }
            }
        )
    }
}
