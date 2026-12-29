package com.lin0721.linmusic.core.comment

import androidx.compose.runtime.Composable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember

import com.lin0721.linmusic.core.comment.domain.CommentFloorState
import com.lin0721.linmusic.core.comment.ui.CommentsState
import com.lin0721.linmusic.core.model.CommentItem
import com.lin0721.linmusic.core.model.CommentUser

internal fun CommentUser.key() = if (userId != 0L) "$platform:id:$userId"
    else nickname.trim().takeIf { it.isNotEmpty() }?.let { "$platform:name:$it" }

data class CommentFilter(val authors: Set<String>, val words: List<String>) {
    private fun hidden(user: CommentUser?, text: String?) =
        user?.key() in authors || words.any { text?.contains(it, ignoreCase = true) == true }

    fun visible(items: List<CommentItem>): List<CommentItem> {
        if (authors.isEmpty() && words.isEmpty()) return items
        return items.mapNotNull { item ->
            if (hidden(item.user, item.content)) return@mapNotNull null
            val quotes = item.beReplied ?: return@mapNotNull item
            item.copy(beReplied = quotes.filterNot { hidden(it.user, it.content) })
        }
    }

    fun apply(state: CommentsState): CommentsState = when (state) {
        is CommentsState.Success -> state.copy(hotComments = visible(state.hotComments), comments = visible(state.comments))
        else -> state
    }

    fun applyFloor(state: CommentFloorState): CommentFloorState {
        if (state !is CommentFloorState.Success) return state
        val owner = visible(listOf(state.ownerComment)).firstOrNull() ?: return CommentFloorState.Idle
        return state.copy(ownerComment = owner, replies = visible(state.replies))
    }
}

@Serializable
data class CommentFilterOptions(
    val authors: Map<String, String> = emptyMap(),
    val words: List<String> = emptyList()
) {
    fun filter() = CommentFilter(authors.keys, words)
}

class CommentFilterStore(private val data: DataStore<Preferences>) {
    private val key = stringPreferencesKey("comment_filters")

    private fun read(prefs: Preferences): CommentFilterOptions =
        prefs[key]?.let { raw ->
            runCatching { Json.decodeFromString<CommentFilterOptions>(raw) }.getOrNull()
        } ?: CommentFilterOptions()

    val options = data.data.map(::read).distinctUntilChanged()

    suspend fun block(author: CommentUser) {
        val id = author.key() ?: return
        try {
            update { copy(authors = authors + (id to author.nickname.ifBlank { id })) }
        } catch (e: java.io.IOException) {
            com.lin0721.linmusic.core.log.AppLogger.w("CommentFilter", "保存屏蔽作者失败", e)
        }
    }

    suspend fun save(words: String, removed: Set<String>) {
        val values = words.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }.toList()
        update { copy(words = values, authors = authors - removed) }
    }

    private suspend fun update(transform: CommentFilterOptions.() -> CommentFilterOptions) {
        data.edit { prefs -> prefs[key] = Json.encodeToString(CommentFilterOptions.serializer(), read(prefs).transform()) }
    }
}

// 只过滤显示结果，保留原始页、游标和点赞状态。
@Composable
fun CommentFilterStore.visibleComments(state: CommentsState): CommentsState {
    val current = options.collectAsState(null).value ?: return state
    return remember(state, current) { current.filter().apply(state) }
}

@Composable
fun CommentFilterStore.visibleFloor(state: CommentFloorState): CommentFloorState {
    val current = options.collectAsState(null).value ?: return state
    return remember(state, current) { current.filter().applyFloor(state) }
}
