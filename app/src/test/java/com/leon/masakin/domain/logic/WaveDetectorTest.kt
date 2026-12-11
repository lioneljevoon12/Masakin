package com.leon.masakin.domain.logic

import com.leon.masakin.domain.logic.WaveDetector.State
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WaveDetectorTest {
    /** Menjalankan urutan (dekat?, waktu) dan mengembalikan waktu-waktu terjadinya lambaian. */
    private fun run(vararg samples: Pair<Boolean, Long>): List<Long> {
        var state = State()
        val waves = mutableListOf<Long>()
        samples.forEach { (near, time) ->
            val result = WaveDetector.step(state, near, time)
            state = result.state
            if (result.waved) waves += time
        }
        return waves
    }

    @Test
    fun `tangan menutup sebentar lalu menjauh dihitung lambaian`() {
        assertEquals(listOf(400L), run(false to 0, true to 100, false to 400))
    }

    @Test
    fun `sensor tertutup tanpa dilepas belum lambaian`() {
        assertTrue(run(false to 0, true to 100, true to 900).isEmpty())
    }

    @Test
    fun `tertutup terlalu lama seperti di saku bukan lambaian`() {
        assertTrue(run(false to 0, true to 100, false to 100 + WaveDetector.MAX_NEAR_MS + 1).isEmpty())
    }

    @Test
    fun `tertutup di batas waktu maksimum masih lambaian`() {
        assertEquals(1, run(true to 0, false to WaveDetector.MAX_NEAR_MS).size)
    }

    @Test
    fun `kedipan sensor yang terlalu singkat diabaikan`() {
        assertTrue(run(true to 100, false to 100 + WaveDetector.MIN_NEAR_MS - 1).isEmpty())
    }

    @Test
    fun `dua lambaian dalam masa jeda dihitung sekali`() {
        val waves = run(true to 0, false to 200, true to 300, false to 500)
        assertEquals(listOf(200L), waves)
    }

    @Test
    fun `lambaian setelah masa jeda dihitung lagi`() {
        val waves = run(true to 0, false to 200, true to 1500, false to 1700)
        assertEquals(listOf(200L, 1700L), waves)
    }

    @Test
    fun `sinyal jauh berulang tanpa didahului dekat tidak memicu`() {
        assertTrue(run(false to 0, false to 100, false to 200).isEmpty())
    }

    @Test
    fun `sinyal dekat berulang tidak mereset waktu mulai`() {
        val state = WaveDetector.step(State(), true, 100).state
        val again = WaveDetector.step(state, true, 500).state
        assertEquals(100L, again.nearSince)
        assertFalse(WaveDetector.step(again, true, 900).waved)
    }
}
