package com.lin0721.linmusic.core.comment.ui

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
import com.lin0721.linmusic.core.ui.components.PlaceholderTextField
import com.lin0721.linmusic.core.comment.FilterEditor
import com.lin0721.linmusic.core.comment.CommentFilterStore

@Composable
internal fun CommentFilterButton(filters: CommentFilterStore) {
    val strings = S.social.comment
    filters.FilterEditor(trigger = { label, open ->
        MelodiaTextButton(onClick = open) { Text(label) }
    }) { draft, dismiss, confirm ->
        AlertDialog(
            title = { Text(strings.filterLabel) },
            onDismissRequest = dismiss,
            dismissButton = { MelodiaTextButton(onClick = dismiss) { Text(S.common.cancel) } },
            confirmButton = { MelodiaTextButton(onClick = confirm) { Text(S.common.save) } },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(strings.filterWords)
                    PlaceholderTextField(
                        value = draft.words,
                        onValueChange = { draft.words = it.take(4096) },
                        placeholder = strings.filterWords,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        minLines = 3,
                        maxLines = 6
                    )
                    Text(strings.filterAuthors)
                    val authors = draft.visibleAuthors
                    authors.forEach { (id, name) ->
                        val label = name + " · " + id.substringBefore(':') + " ×"
                        MelodiaTextButton(onClick = { draft.unblock(id) }) { Text(label) }
                    }
                    if (authors.isEmpty()) Text(strings.noBlockedAuthors)
                    if (draft.failed) Text(strings.filterSaveFailed)
                }
            }
        )
    }
}
