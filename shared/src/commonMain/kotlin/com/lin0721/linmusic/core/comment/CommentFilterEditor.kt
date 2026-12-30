package com.lin0721.linmusic.core.comment

import androidx.compose.runtime.*
import com.lin0721.linmusic.core.i18n.S
import kotlinx.coroutines.launch


class CommentFilterDraft internal constructor(initial: CommentFilterOptions) {
    var words by mutableStateOf(initial.words.joinToString("\n"))
    private var removed by mutableStateOf(emptySet<String>())
    private val authors = initial.authors
    val visibleAuthors get() = authors - removed
    var failed by mutableStateOf(false)
        internal set

    fun unblock(id: String) {
        removed = removed + id
    }

    internal suspend fun saveTo(store: CommentFilterStore) = store.save(words, removed)
}

@Composable
fun CommentFilterStore.FilterEditor(
    trigger: @Composable (String, () -> Unit) -> Unit,
    dialog: @Composable (CommentFilterDraft, () -> Unit, () -> Unit) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    trigger(S.social.comment.filterLabel) { open = true }
    if (!open) return
    val initial = options.collectAsState(null).value ?: return
    val scope = rememberCoroutineScope()
    val draft = remember { CommentFilterDraft(initial) }
    dialog(draft, { open = false }) {
        scope.launch {
            try {
                draft.saveTo(this@FilterEditor)
                open = false
            } catch (_: java.io.IOException) {
                draft.failed = true
            }
        }
    }
}
