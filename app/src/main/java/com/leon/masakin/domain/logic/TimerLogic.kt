package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.CookTimer
import com.leon.masakin.domain.model.TimerStatus
import java.util.Locale

/** Aturan timer masak. Semua fungsi murni; waktu "sekarang" selalu diberikan dari luar. */
object TimerLogic {
    const val MAX_ACTIVE_TIMERS = 5
    private const val MAX_TITLE_LENGTH = 28

    fun start(id: Int, label: String, totalSeconds: Int, now: Long): CookTimer {
        val total = totalSeconds * 1000L
        return CookTimer(id, label, totalSeconds, TimerStatus.Running, now + total, total)
    }

    /** Sisa waktu dalam milidetik, tidak pernah negatif. */
    fun remainingMillis(timer: CookTimer, now: Long): Long = when (timer.status) {
        TimerStatus.Running -> (timer.endAtElapsedRealtime - now).coerceAtLeast(0)
        TimerStatus.Paused -> timer.remainingWhenPaused
        TimerStatus.Finished -> 0
    }

    /** Sisa waktu dalam detik, dibulatkan ke atas agar tampilan baru menunjukkan 0:00 saat benar-benar selesai. */
    fun remainingSeconds(timer: CookTimer, now: Long): Int =
        ((remainingMillis(timer, now) + 999) / 1000).toInt()

    fun pause(timer: CookTimer, now: Long): CookTimer =
        if (timer.status != TimerStatus.Running) {
            timer
        } else {
            timer.copy(status = TimerStatus.Paused, remainingWhenPaused = remainingMillis(timer, now))
        }

    fun resume(timer: CookTimer, now: Long): CookTimer =
        if (timer.status != TimerStatus.Paused) {
            timer
        } else {
            timer.copy(status = TimerStatus.Running, endAtElapsedRealtime = now + timer.remainingWhenPaused)
        }

    /** Kembali ke durasi penuh dalam keadaan jeda; pengguna menekan "lanjut" untuk memulai lagi. */
    fun reset(timer: CookTimer): CookTimer {
        val total = timer.totalSeconds * 1000L
        return timer.copy(status = TimerStatus.Paused, endAtElapsedRealtime = 0, remainingWhenPaused = total)
    }

    /** Menandai timer yang sedang berjalan sebagai selesai bila waktunya sudah habis. */
    fun tick(timer: CookTimer, now: Long): CookTimer =
        if (timer.status == TimerStatus.Running && now >= timer.endAtElapsedRealtime) {
            timer.copy(status = TimerStatus.Finished, remainingWhenPaused = 0)
        } else {
            timer
        }

    /** Timer aktif = berjalan atau dijeda. Yang sudah selesai tidak dihitung. */
    fun canAdd(timers: List<CookTimer>): Boolean =
        timers.count { it.status != TimerStatus.Finished } < MAX_ACTIVE_TIMERS

    /** "2:00", "0:45", atau "1:05:00" untuk satu jam ke atas. */
    fun formatDuration(totalSeconds: Int): String {
        val seconds = totalSeconds.coerceAtLeast(0)
        val h = seconds / 3600
        val m = seconds % 3600 / 60
        val s = seconds % 60
        return if (h > 0) {
            String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s)
        } else {
            String.format(Locale.ROOT, "%d:%02d", m, s)
        }
    }

    /** Judul pendek dari kalimat langkah, mis. "Tumis bumbu hingga harum." -> "Tumis bumbu hingga harum". */
    fun shortTitle(instruction: String): String {
        val firstSentence = instruction.trim().split('.', ',').first().trim()
        return if (firstSentence.length <= MAX_TITLE_LENGTH) {
            firstSentence
        } else {
            firstSentence.take(MAX_TITLE_LENGTH).trimEnd() + "…"
        }
    }
}
