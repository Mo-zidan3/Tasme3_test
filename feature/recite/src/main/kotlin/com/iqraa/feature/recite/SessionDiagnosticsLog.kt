package com.iqraa.feature.recite

import com.iqraa.core.align.WordState
import com.iqraa.core.align.model.Observation
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mo's phone-test debugging aid (2027-01-01): early reveals in tasmee' are not fully
 * explained by the two confirmed mechanisms (absence evidence / low-sim substitution),
 * so every window the recognizer produces and every word-state change is recorded here
 * — the real cause must be READ from a session log, not guessed.
 *
 * PRIVACY: TEXT ONLY. No audio, no PCM, no recordings ever; the log holds the words the
 * recognizer emitted plus word indices/states for THIS session, nothing else. No INTERNET
 * permission is used anywhere — export goes through the system share sheet as a plain
 * .txt from cacheDir, and the user chooses the destination. The log keeps the LAST
 * session only (a new session start clears it) and is size-capped.
 */
@Singleton
class SessionDiagnosticsLog
    @Inject
    constructor() {
        private val lock = Any()
        private var header = ""
        private val body = StringBuilder()
        private var windowCount = 0

        /** New session: clears the previous log and records the session parameters. */
        fun sessionStart(
            surah: Int,
            fromAyah: Int,
            toAyah: Int,
            mode: String,
            preset: String,
            modelId: String,
            modelRev: String,
        ) {
            synchronized(lock) {
                header =
                    "=== iqraa diagnostics ${Instant.now()} — text only, no audio ===\n" +
                    "session surah=$surah from=$fromAyah to=$toAyah mode=$mode preset=$preset " +
                    "model=$modelId rev=$modelRev\n"
                body.setLength(0)
                windowCount = 0
            }
        }

        /** One decoded window: kind, bounds and the recognized words with their timestamps. */
        fun window(obs: Observation) {
            synchronized(lock) {
                windowCount++
                val kind = if (obs.isFinal) "final" else "partial"
                val words =
                    obs.words.joinToString(" | ") { w ->
                        val ts =
                            if (w.startMs != null && w.endMs != null) {
                                "${w.startMs}-${w.endMs}"
                            } else {
                                "~"
                            }
                        "${w.text} $ts"
                    }
                appendLocked(
                    "w $windowCount kind=$kind ${obs.windowStartMs}..${obs.windowEndMs} words=[$words]",
                )
            }
        }

        /** One word-state transition (word index, Uthmani display, from → to). */
        fun stateChange(
            index: Int,
            word: String,
            from: WordState,
            to: WordState,
        ) {
            synchronized(lock) {
                appendLocked("s #$index \"$word\" $from→$to")
            }
        }

        /** The tasmee' hint marker (the word the hint revealed). */
        fun hint(
            index: Int,
            word: String,
        ) {
            synchronized(lock) {
                appendLocked("hint #$index \"$word\"")
            }
        }

        /** Session end: final §9.6 counts + whether a §15 row was saved. */
        fun sessionEnd(
            correct: Int,
            close: Int,
            wrong: Int,
            missed: Int,
            hinted: Int,
            extra: Int,
            saved: Boolean,
        ) {
            synchronized(lock) {
                appendLocked(
                    "end ${Instant.now()} correct=$correct close=$close wrong=$wrong missed=$missed " +
                        "hinted=$hinted extra=$extra saved=$saved",
                )
            }
        }

        /** The full log text (empty when no session was recorded since process start). */
        fun text(): String =
            synchronized(lock) {
                if (body.isEmpty()) {
                    return if (header.isEmpty()) "no session captured yet" else header
                }
                header + body
            }

        private fun appendLocked(line: String) {
            body.append(line).append('\n')
            if (body.length > MAX_CHARS) {
                // keep the most recent quarter — oldest lines are dropped whole
                val cut = body.length - KEEP_CHARS
                val newline = body.indexOf('\n', cut)
                body.delete(0, if (newline >= 0) newline + 1 else cut)
            }
        }

        private companion object {
            /** Size cap: a long surah session with per-window word lists stays well below this. */
            const val MAX_CHARS = 256_000

            /** Target size after a cap trim (the recent part is what matters). */
            const val KEEP_CHARS = 192_000
        }
    }
