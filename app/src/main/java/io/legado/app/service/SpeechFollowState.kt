package io.legado.app.service

import io.legado.app.help.config.AppConfig

class SpeechFollowState {

    enum class NextChapterDecision {
        ContinueWithVisibleSync,
        ContinueSpeechOnly,
        Stop
    }

    /** 手动翻页造成的临时脱离，仅当未开启“朗读不跟随页面”时有效 */
    private var manualDetached = false

    /**
     * 可见页面是否跟随朗读进度。
     * 用户开启“朗读不跟随页面”后恒为 false，朗读在后台继续、页面不动。
     */
    val followReadAloudPosition: Boolean
        get() = !AppConfig.readAloudDetachPage && !manualDetached

    fun detachForManualNavigation() {
        manualDetached = true
    }

    fun restoreForNewSpeechSession() {
        manualDetached = false
    }

    fun shouldSyncSpeechNavigation(): Boolean {
        return followReadAloudPosition
    }

    fun shouldApplySpeechProgressToVisibleReader(isSpeechPlaying: Boolean): Boolean {
        return isSpeechPlaying && followReadAloudPosition
    }

    fun nextChapterDecision(
        hasNextSpeechChapter: Boolean,
        visibleSyncMoved: Boolean
    ): NextChapterDecision {
        if (!hasNextSpeechChapter) {
            return NextChapterDecision.Stop
        }
        if (visibleSyncMoved) {
            return NextChapterDecision.ContinueWithVisibleSync
        }
        return if (followReadAloudPosition) {
            NextChapterDecision.Stop
        } else {
            NextChapterDecision.ContinueSpeechOnly
        }
    }
}
