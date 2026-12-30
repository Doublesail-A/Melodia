package com.lin0721.linmusic.desktop.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lin0721.linmusic.core.i18n.S
import com.lin0721.linmusic.desktop.ui.components.DesktopDialog
import com.lin0721.linmusic.desktop.ui.components.DialogTextField
import com.lin0721.linmusic.desktop.ui.components.DialogButton
import com.lin0721.linmusic.desktop.ui.theme.DesktopColors
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.flow.Flow
import com.lin0721.linmusic.core.lanlink.RelayConfig
import com.lin0721.linmusic.core.lanlink.RelayEditor

@Composable
internal fun RelaySettingsEditor(config: Flow<RelayConfig?>, save: suspend (RelayConfig?) -> Unit) {
    val strings = S.settingsDetail.networkStorage
    RelayEditor(config, save, trigger = { label, open ->
        DialogButton(label, open)
    }) { draft, dismiss, confirm, remove ->
        DesktopDialog(
            title = strings.relayTitle,
            onDismiss = dismiss,
            actions = {
                DialogButton(S.common.cancel, dismiss)
                DialogButton(S.common.save, confirm, primary = true)
            }
        ) {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(strings.relayHelp, color = DesktopColors.TextPrimary)
                Text(strings.relayHost, color = DesktopColors.TextPrimary)
                DialogTextField(
                    value = draft.host,
                    onValueChange = { draft.host = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(strings.relayPort, color = DesktopColors.TextPrimary)
                DialogTextField(
                    value = draft.port,
                    onValueChange = { draft.port = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(strings.relayToken, color = DesktopColors.TextPrimary)
                DialogTextField(
                    value = draft.token,
                    onValueChange = { draft.token = it },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (remove != null) DialogButton(strings.relayRemove, remove)
                draft.error?.let { Text(it, color = DesktopColors.TextPrimary) }
            }
        }
    }
}
