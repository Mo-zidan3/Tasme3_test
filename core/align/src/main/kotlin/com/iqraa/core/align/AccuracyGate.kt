package com.iqraa.core.align

/**
 * §13.4 accuracy gate — the ONE shared gate every screen renders word states through.
 * The recognition-accuracy gate (≥60 held-out correct phone clips, ≥3 speakers, §13
 * evidence accepted by Mo) is NOT met, so WRONG must never RENDER as wrong anywhere:
 * the recite screen (`AppRoot.encodingOf`) and the summary (`SummaryScreen`) both
 * show it as CLOSE until [MET] flips.
 *
 * Display-only by design — the tracker still derives [WordState.WRONG] and §15 keeps
 * storing it (session counts and WordFlagEntity rows are untouched); only what the
 * user sees is gated here. Flip [MET] ONLY when Mo accepts the §13 evidence file.
 */
object AccuracyGate {
    /** True only after the §13 evidence is accepted — the single place to flip. */
    const val MET: Boolean = false

    /**
     * The state to RENDER for [state]: WRONG renders CLOSE while the gate is unmet;
     * every other state renders itself. [met] exists so tests can prove the met-gate
     * path too.
     */
    fun displayed(
        state: WordState,
        met: Boolean = MET,
    ): WordState = if (!met && state == WordState.WRONG) WordState.CLOSE else state

    /**
     * The CLOSE/WRONG counts to RENDER for stored counts [close]/[wrong]: while the
     * gate is unmet the stored wrong words are counted and shown as CLOSE (the summary
     * then hides its wrong row when the shown count is 0); once met the stored counts
     * render as-is. §15 rows are never rewritten — this is display-only, like
     * [displayed].
     */
    fun displayedCounts(
        close: Int,
        wrong: Int,
        met: Boolean = MET,
    ): Pair<Int, Int> =
        if (met) {
            close to wrong
        } else {
            (close + wrong) to 0
        }
}
