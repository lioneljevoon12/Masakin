package com.leon.masakin.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeMatcherTest {
    private val bawang = item("bawang putih", 3.0, "siung", id = 1)
    private val telur = item("telur", 2.0, "butir", id = 2)
    private val tempe = item("tempe", 200.0, "g", id = 3)
    private val kecap = item("kecap manis", 2.0, "sdm", id = 4)
    private val garam = item("garam", null, null, staple = true, id = 90)
    private val minyak = item("minyak goreng", 2.0, "sdm", staple = true, id = 91)

    @Test
    fun `persentase dihitung dari bahan non-staple`() {
        val r = recipe("Uji", ingredients = listOf(bawang, telur, tempe, kecap, garam))
        val result = RecipeMatcher.match(r, setOf(1, 2, 3))
        assertEquals(0.75, result.matchPercent, 1e-9)
        assertEquals(75, result.percentLabel)
        assertEquals(listOf("kecap manis"), result.missingIngredients.map { it.name })
        assertEquals(3, result.matchedIngredients.size)
    }

    @Test
    fun `bahan staple tidak dihitung walau tidak ada di kulkas`() {
        val r = recipe("Uji", ingredients = listOf(telur, garam, minyak))
        val result = RecipeMatcher.match(r, setOf(2))
        assertEquals(1.0, result.matchPercent, 1e-9)
        assertTrue(result.isReady)
        assertTrue(result.missingIngredients.isEmpty())
    }

    @Test
    fun `staple di kulkas tidak menaikkan persentase`() {
        val r = recipe("Uji", ingredients = listOf(telur, tempe, garam))
        val result = RecipeMatcher.match(r, setOf(90))
        assertEquals(0.0, result.matchPercent, 1e-9)
    }

    @Test
    fun `resep tanpa bahan non-staple dianggap 100 persen`() {
        val r = recipe("Air putih", ingredients = listOf(garam, minyak))
        assertEquals(1.0, RecipeMatcher.match(r, emptySet()).matchPercent, 1e-9)
    }

    @Test
    fun `persentase 2 dari 3 dibulatkan ke 67`() {
        val r = recipe("Uji", ingredients = listOf(bawang, telur, tempe))
        assertEquals(67, RecipeMatcher.match(r, setOf(1, 2)).percentLabel)
    }

    @Test
    fun `resep 0 persen tidak ditampilkan`() {
        val a = recipe("A", ingredients = listOf(bawang, telur))
        val b = recipe("B", ingredients = listOf(tempe, kecap))
        val ranked = RecipeMatcher.rank(listOf(a, b), setOf(1))
        assertEquals(listOf("A"), ranked.map { it.recipe.name })
    }

    @Test
    fun `kulkas kosong menghasilkan daftar kosong`() {
        val a = recipe("A", ingredients = listOf(bawang, telur))
        assertTrue(RecipeMatcher.rank(listOf(a), emptySet()).isEmpty())
    }

    @Test
    fun `urutan persentase turun`() {
        val half = recipe("Setengah", ingredients = listOf(bawang, tempe))
        val full = recipe("Penuh", ingredients = listOf(bawang, telur))
        val third = recipe("Sepertiga", ingredients = listOf(bawang, tempe, kecap))
        val ranked = RecipeMatcher.rank(listOf(third, half, full), setOf(1, 2))
        assertEquals(listOf("Penuh", "Setengah", "Sepertiga"), ranked.map { it.recipe.name })
    }

    @Test
    fun `persentase sama diurutkan dari bahan kurang paling sedikit`() {
        // Kulkas {bawang, telur}: A = 1 dari 2 (kurang 1), B = 2 dari 4 (kurang 2); keduanya 50%.
        val a = recipe("A", ingredients = listOf(bawang, tempe))
        val b = recipe("B", ingredients = listOf(bawang, telur, tempe, kecap))
        val ranked = RecipeMatcher.rank(listOf(b, a), setOf(1, 2))
        assertEquals(listOf(0.5, 0.5), ranked.map { it.matchPercent })
        assertEquals(listOf("A", "B"), ranked.map { it.recipe.name })
    }

    @Test
    fun `persentase dan bahan kurang sama diurutkan dari waktu masak tercepat`() {
        val lambat = recipe("Lambat", minutes = 60, ingredients = listOf(bawang, telur))
        val cepat = recipe("Cepat", minutes = 10, ingredients = listOf(bawang, telur))
        val ranked = RecipeMatcher.rank(listOf(lambat, cepat), setOf(1))
        assertEquals(listOf("Cepat", "Lambat"), ranked.map { it.recipe.name })
    }

    @Test
    fun `resep siap masak ditandai`() {
        val ready = recipe("Siap", ingredients = listOf(bawang, garam))
        val notReady = recipe("Belum", ingredients = listOf(bawang, telur))
        val ranked = RecipeMatcher.rank(listOf(ready, notReady), setOf(1))
        assertTrue(ranked.first { it.recipe.name == "Siap" }.isReady)
        assertFalse(ranked.first { it.recipe.name == "Belum" }.isReady)
    }
}
