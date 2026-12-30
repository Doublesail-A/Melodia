package com.lin0721.linmusic.desktop.ui.comments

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
import com.lin0721.linmusic.core.comment.FilterEditor
import com.lin0721.linmusic.core.comment.CommentFilterStore

@Composable
internal fun CommentFilterButton(filters: CommentFilterStore) {
    val strings = S.social.comment
    filters.FilterEditor(trigger = { label, open ->
        DialogButton(label, open)
    }) { draft, dismiss, confirm ->
        DesktopDialog(
            title = strings.filterLabel,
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
                Text(strings.filterWords, color = DesktopColors.TextPrimary)
                DialogTextField(
                    value = draft.words,
                    onValueChange = { draft.words = it.take(4096) },
                    placeholder = strings.filterWords,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    minLines = 3,
                    maxLines = 6
                )
                Text(strings.filterAuthors, color = DesktopColors.TextPrimary)
                val authors = draft.visibleAuthors
                authors.forEach { (id, name) ->
                    val label = name + " · " + id.substringBefore(':') + " ×"
                    DialogButton(label, { draft.unblock(id) })
                }
                if (authors.isEmpty()) Text(strings.noBlockedAuthors, color = DesktopColors.TextPrimary)
                if (draft.failed) Text(strings.filterSaveFailed, color = DesktopColors.TextPrimary)
            }
        }
    }
}
