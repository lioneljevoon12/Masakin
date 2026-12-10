package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.TimerStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerLogicTest {
    private fun running(total: Int = 120, now: Long = 10_000) = TimerLogic.start(1, "Langkah 1: Tumis", total, now)

    @Test
    fun `timer baru berjalan dan berakhir tepat setelah durasi`() {
        val t = running(total = 120, now = 10_000)
        assertEquals(TimerStatus.Running, t.status)
        assertEquals(130_000L, t.endAtElapsedRealtime)
        assertEquals(120_000L, TimerLogic.remainingMillis(t, 10_000))
    }

    @Test
    fun `sisa waktu dihitung dari jam yang diberikan`() {
        val t = running(total = 120, now = 10_000)
        assertEquals(90_000L, TimerLogic.remainingMillis(t, 40_000))
        assertEquals(90, TimerLogic.remainingSeconds(t, 40_000))
    }

    @Test
    fun `sisa waktu dibulatkan ke atas agar 0 hanya saat selesai`() {
        val t = running(total = 10, now = 0)
        assertEquals(1, TimerLogic.remainingSeconds(t, 9_500)) // 0,5 detik tersisa
        assertEquals(0, TimerLogic.remainingSeconds(t, 10_000))
    }

    @Test
    fun `sisa waktu tidak pernah negatif`() {
        val t = running(total = 5, now = 0)
        assertEquals(0L, TimerLogic.remainingMillis(t, 999_999))
    }

    @Test
    fun `jeda membekukan sisa waktu`() {
        val t = TimerLogic.pause(running(total = 120, now = 0), now = 30_000)
        assertEquals(TimerStatus.Paused, t.status)
        assertEquals(90_000L, t.remainingWhenPaused)
        // Berapa pun waktu berlalu, sisa tetap sama.
        assertEquals(90_000L, TimerLogic.remainingMillis(t, 500_000))
    }

    @Test
    fun `lanjut meneruskan dari sisa waktu saat jeda`() {
        val paused = TimerLogic.pause(running(total = 120, now = 0), now = 30_000)
        val resumed = TimerLogic.resume(paused, now = 100_000)
        assertEquals(TimerStatus.Running, resumed.status)
        assertEquals(190_000L, resumed.endAtElapsedRealtime)
        assertEquals(60_000L, TimerLogic.remainingMillis(resumed, 130_000))
    }

    @Test
    fun `tick menyelesaikan timer saat waktu habis dan tidak sebelumnya`() {
        val t = running(total = 10, now = 0)
        assertEquals(TimerStatus.Running, TimerLogic.tick(t, 9_999).status)
        assertEquals(TimerStatus.Finished, TimerLogic.tick(t, 10_000).status)
        assertEquals(TimerStatus.Finished, TimerLogic.tick(t, 20_000).status)
    }

    @Test
    fun `timer yang dijeda tidak selesai walau waktu terus berjalan`() {
        val paused = TimerLogic.pause(running(total = 10, now = 0), now = 2_000)
        assertEquals(TimerStatus.Paused, TimerLogic.tick(paused, 1_000_000).status)
    }

    @Test
    fun `reset mengembalikan durasi penuh dalam keadaan jeda`() {
        val finished = TimerLogic.tick(running(total = 60, now = 0), 60_000)
        val reset = TimerLogic.reset(finished)
        assertEquals(TimerStatus.Paused, reset.status)
        assertEquals(60_000L, TimerLogic.remainingMillis(reset, 999_999))
        val again = TimerLogic.resume(reset, now = 70_000)
        assertEquals(130_000L, again.endAtElapsedRealtime)
    }

    @Test
    fun `jeda dan lanjut pada status yang salah tidak mengubah apa pun`() {
        val paused = TimerLogic.pause(running(), 11_000)
        assertEquals(paused, TimerLogic.pause(paused, 12_000))
        val r = running()
        assertEquals(r, TimerLogic.resume(r, 12_000))
    }

    @Test
    fun `maksimal 5 timer aktif dan yang selesai tidak dihitung`() {
        val five = (1..5).map { TimerLogic.start(it, "T$it", 60, 0) }
        assertFalse(TimerLogic.canAdd(five))
        val oneFinished = five.toMutableList().also { it[0] = TimerLogic.tick(it[0], 60_000) }
        assertTrue(TimerLogic.canAdd(oneFinished))
        assertTrue(TimerLogic.canAdd(five.take(4)))
        val paused = five.take(4) + TimerLogic.pause(five[4], 1_000)
        assertFalse(TimerLogic.canAdd(paused))
    }

    @Test
    fun `format durasi menit dan jam`() {
        assertEquals("2:00", TimerLogic.formatDuration(120))
        assertEquals("0:45", TimerLogic.formatDuration(45))
        assertEquals("0:00", TimerLogic.formatDuration(0))
        assertEquals("1:05:00", TimerLogic.formatDuration(3900))
        assertEquals("0:00", TimerLogic.formatDuration(-5))
    }

    @Test
    fun `judul pendek diambil dari kalimat pertama dan dipotong bila panjang`() {
        assertEquals("Tumis bumbu hingga harum", TimerLogic.shortTitle("Tumis bumbu hingga harum."))
        assertEquals("Rebus mie", TimerLogic.shortTitle("Rebus mie, tiriskan."))
        val long = TimerLogic.shortTitle("Masukkan santan dan garam sambil terus diaduk perlahan")
        assertTrue(long.endsWith("…"))
        assertEquals(29, long.length)
    }
}
