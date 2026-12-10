package com.leon.masakin.domain.model

enum class TimerStatus { Running, Paused, Finished }

/**
 * Timer masak. Waktu dihitung dari `SystemClock.elapsedRealtime` (dalam milidetik)
 * sehingga akurat dan tidak terpengaruh perubahan jam sistem maupun rotasi layar.
 */
data class CookTimer(
    val id: Int,
    /** Contoh: "Langkah 3: Tumis bumbu". */
    val label: String,
    val totalSeconds: Int,
    val status: TimerStatus,
    /** Berlaku saat [TimerStatus.Running]. */
    val endAtElapsedRealtime: Long,
    /** Sisa waktu (ms) saat [TimerStatus.Paused]. */
    val remainingWhenPaused: Long,
)
