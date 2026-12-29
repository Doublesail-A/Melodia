package com.lin0721.linmusic.core.comment

import com.lin0721.linmusic.core.comment.domain.CommentFloorState
import com.lin0721.linmusic.core.comment.ui.CommentsState
import com.lin0721.linmusic.core.model.BeRepliedComment
import com.lin0721.linmusic.core.model.CommentItem
import com.lin0721.linmusic.core.model.CommentUser
import com.lin0721.linmusic.core.source.MusicPlatform
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CommentFilterTest {
    private val author = CommentUser(42, "same name")
    private val hidden = CommentItem(1, author, "hello")
    private val other = CommentItem(2, author.copy(platform = MusicPlatform.QQ), "hello")
    private val filter = CommentFilter(setOf("NETEASE:id:42"), listOf("spam", "屏蔽词"))

    @Test
    fun filtersAuthorsWordsAndQuotesButPreservesPagination() {
        val quote = other.copy(beReplied = listOf(BeRepliedComment(author, "hello")))
        val state = CommentsState.Success(listOf(hidden), listOf(hidden, quote, other.copy(content = "SPAM!"),
            other.copy(content = "带屏蔽词")), 200, cursor = "next", hasMore = true)
        val visible = filter.apply(state) as CommentsState.Success
        assertTrue(visible.hotComments.isEmpty())
        assertEquals(listOf(quote.copy(beReplied = emptyList())), visible.comments)
        assertEquals("next", visible.cursor)
        assertTrue(visible.hasMore)
        assertEquals(4, state.comments.size)
    }

    @Test
    fun hidesOwnerAndFiltersReplies() {
        val floor = CommentFloorState.Success(hidden, listOf(other, hidden), false)
        assertEquals(CommentFloorState.Idle, filter.applyFloor(floor))
        val visible = filter.applyFloor(floor.copy(ownerComment = other)) as CommentFloorState.Success
        assertEquals(listOf(other), visible.replies)
    }
}
