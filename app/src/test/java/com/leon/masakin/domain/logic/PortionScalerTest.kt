package com.leon.masakin.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Test

class PortionScalerTest {
    private fun text(item: com.leon.masakin.domain.model.RecipeIngredient, target: Int, metric: Boolean = false) =
        IngredientDisplay.quantityText(item, originalServings = 4, targetServings = target, metric = metric)

    @Test
    fun `gula 1 sdm ke 6 porsi jadi 1 setengah sdm`() {
        assertEquals("1½ sdm", text(item("gula pasir", 1.0, "sdm"), 6))
    }

    @Test
    fun `bawang putih 3 siung ke 6 porsi jadi 4 setengah siung`() {
        assertEquals("4½ siung", text(item("bawang putih", 3.0, "siung"), 6))
    }

    @Test
    fun `ayam 750 g ke 8 porsi jadi 1,5 kg`() {
        assertEquals("1,5 kg", text(item("ayam", 750.0, "g"), 8))
    }

    @Test
    fun `telur 2 butir ke 3 porsi jadi 2 butir karena 1,5 dibulatkan ke atas`() {
        assertEquals("2 butir", text(item("telur", 2.0, "butir"), 3))
    }

    @Test
    fun `garam secukupnya tidak berubah`() {
        assertEquals("secukupnya", text(item("garam", null, null), 12))
    }

    @Test
    fun `bahan tidak scalable tidak ikut diskalakan`() {
        val minyak = item("minyak goreng", 400.0, "ml", scalable = false)
        assertEquals("400 ml", text(minyak, 8))
    }

    @Test
    fun `hasil skala 3 sdt tampil sebagai 1 sdm`() {
        // 1,5 sdt x (8/4) = 3 sdt
        assertEquals("1 sdm", text(item("kunyit bubuk", 1.5, "sdt"), 8))
    }

    @Test
    fun `porsi sama menghasilkan takaran asli`() {
        assertEquals("300 g", text(item("nasi putih", 300.0, "g"), 4))
    }

    @Test
    fun `batas stepper porsi 1 sampai 20`() {
        assertEquals(1, PortionScaler.clampServings(0))
        assertEquals(1, PortionScaler.clampServings(-3))
        assertEquals(20, PortionScaler.clampServings(21))
        assertEquals(7, PortionScaler.clampServings(7))
    }
}
