package com.lin0721.linmusic.desktop.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test

class RecentGridTest {
    @Test
    fun resizingPreservesOrderAndNeverCreatesAThirdRow() {
        for (columns in listOf(4, 3, 2, 3, 4)) {
            for (size in 0..12) {
                val items = List(size) { it }
                val rows = recentGridRows(items, columns)
                assertEquals(items.take(2 * columns), rows.flatten())
                assertEquals((minOf(size, 2 * columns) + columns - 1) / columns, rows.size)
                rows.dropLast(1).forEach { assertEquals(columns, it.size) }
            }
        }
    }
}
