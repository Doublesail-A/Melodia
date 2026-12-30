package com.lin0721.linmusic.desktop.player

internal enum class OutputActivity { UNKNOWN, BUSY, QUIET }
internal enum class OutputAction { NONE, PAUSE, SHARE, RESTORE }

// 仅管理临时退让，不写用户的独占设置。时间来自单调时钟。
internal class ExclusiveOutputArbitrator {
    private var graceUntil = 0L
    private var quietSince: Long? = null
    var sharing = false
        private set

    fun manualResume(now: Long) {
        reset()
        graceUntil = now + 2_000
    }

    fun reset() {
        graceUntil = 0L
        quietSince = null
        sharing = false
    }

    fun update(activity: OutputActivity, now: Long, playing: Boolean, allowSharing: Boolean): OutputAction {
        if (activity != OutputActivity.QUIET) quietSince = null
        if (sharing) {
            if (activity == OutputActivity.QUIET && playing) {
                val start = quietSince ?: now.also { quietSince = it }
                if (now - start >= 3_000) {
                    reset()
                    return OutputAction.RESTORE
                }
            }
            return OutputAction.NONE
        }
        if (activity != OutputActivity.BUSY || (playing && now < graceUntil)) return OutputAction.NONE
        if (!playing || !allowSharing) return OutputAction.PAUSE
        sharing = true
        return OutputAction.SHARE
    }
}
