package com.lin0721.linmusic.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.isActive

private const val CYCLE_NS = 900_000_000L

// 各柱错峰，首尾共用同一段插值。时间按实际帧间隔推进，不依赖刷新率。
private val heights = arrayOf(
    floatArrayOf(14f, 16f, 21f, 12f, 4f, 11f, 19f, 15f, 6f, 9f),
    floatArrayOf(24f, 20f, 10f, 4f, 13f, 19f, 9f, 6f, 13f, 21f),
    floatArrayOf(13f, 4f, 3f, 9f, 20f, 16f, 7f, 13f, 22f, 21f),
    floatArrayOf(20f, 23f, 23f, 12f, 5f, 9f, 15f, 5f, 8f, 15f)
)

internal fun barHeight(bar: Int, phase: Float): Float {
    val points = heights[bar]
    val position = phase * points.size
    val index = position.toInt()
    val t = position - index
    val start = points[index % points.size]
    val end = points[(index + 1) % points.size]
    val delta = end - start
    val incoming = slope(start - points[(index + points.lastIndex) % points.size], delta)
    val outgoing = slope(delta, points[(index + 2) % points.size] - end)
    // 分段三次 Hermite 插值，同向运动时保持速度连续，只在峰谷处减速到零。
    val remaining = 1f - t
    return start + delta * t * t * (3f - 2f * t) +
        t * remaining * (remaining * incoming - t * outgoing)
}

private fun slope(left: Float, right: Float): Float {
    if (left * right <= 0f) return 0f
    return 2f * left * right / (left + right)
}

@Composable
fun PlayingEqualizerBars(color: Color, animate: Boolean, modifier: Modifier = Modifier) {
    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(animate) {
        if (!animate) return@LaunchedEffect
        val initial = phase
        val start = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { now ->
                phase = (initial + ((now - start) % CYCLE_NS).toFloat() / CYCLE_NS) % 1f
            }
        }
    }
    // 仅读取绘制阶段的进度，避免每帧重排歌单。
    Canvas(modifier.size(16.dp)) {
        val unit = size.minDimension / 24f
        for (bar in heights.indices) {
            val height = barHeight(bar, phase) * unit
            drawRect(color, Offset((1 + 6 * bar) * unit, size.height - height), Size(4 * unit, height))
        }
    }
}
