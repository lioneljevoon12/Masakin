package com.leon.masakin.domain.logic

/**
 * Mendeteksi lambaian tangan dari sensor jarak (dekat/jauh). Lambaian adalah tangan yang menutup
 * sensor sebentar lalu menjauh. Tertutup terlalu lama (di saku, ditempel ke telinga) bukan lambaian,
 * dan lambaian beruntun dalam waktu singkat dihitung sekali.
 */
object WaveDetector {
    const val MIN_NEAR_MS = 40L
    const val MAX_NEAR_MS = 1_200L
    const val COOLDOWN_MS = 1_000L

    data class State(
        /** Waktu sensor mulai tertutup; null bila sedang terbuka. */
        val nearSince: Long? = null,
        val lastWaveAt: Long? = null,
    )

    data class Result(val state: State, val waved: Boolean)

    fun step(state: State, near: Boolean, timeMs: Long): Result {
        if (near) {
            return Result(if (state.nearSince == null) state.copy(nearSince = timeMs) else state, waved = false)
        }
        val since = state.nearSince ?: return Result(state, waved = false)
        val released = state.copy(nearSince = null)
        val coveredFor = timeMs - since
        val inCooldown = state.lastWaveAt?.let { timeMs - it < COOLDOWN_MS } ?: false
        if (coveredFor !in MIN_NEAR_MS..MAX_NEAR_MS || inCooldown) return Result(released, waved = false)
        return Result(released.copy(lastWaveAt = timeMs), waved = true)
    }
}
