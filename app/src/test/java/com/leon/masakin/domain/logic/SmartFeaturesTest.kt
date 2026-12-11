package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Units
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartFeaturesTest {
    // ---- saran pengganti
    @Test
    fun `bahan dengan pengganti memberi saran`() {
        val suggestion = SubstitutionSuggester.suggest("bawang bombay", emptySet())
        assertEquals(listOf("bawang merah"), suggestion?.options)
    }

    @Test
    fun `bahan tanpa pengganti memberi null`() {
        assertNull(SubstitutionSuggester.suggest("ayam", emptySet()))
    }

    @Test
    fun `pengganti yang ada di kulkas ditandai`() {
        val suggestion = SubstitutionSuggester.suggest("kangkung", setOf("bayam", "telur"))!!
        assertEquals(listOf("bayam", "sawi hijau"), suggestion.options)
        assertEquals(listOf("bayam"), suggestion.inPantry)
    }

    @Test
    fun `bahan tidak menjadi pengganti dirinya sendiri`() {
        SubstitutionSuggester.all.forEach { (name, options) ->
            assertTrue("$name memuat dirinya", name !in options)
            assertTrue("$name tanpa pilihan", options.isNotEmpty())
        }
    }

    // ---- filter kurang bahan
    private val ready = recipe("Siap", ingredients = listOf(item("telur", 1.0, Units.BUTIR, id = 1)))
    private val missingOne = recipe(
        "Kurang satu",
        ingredients = listOf(item("telur", 1.0, Units.BUTIR, id = 1), item("tomat", 1.0, Units.BUAH, id = 2)),
    )
    private val missingTwo = recipe(
        "Kurang dua",
        ingredients = listOf(
            item("telur", 1.0, Units.BUTIR, id = 1),
            item("tomat", 1.0, Units.BUAH, id = 2),
            item("kol", 1.0, Units.BUAH, id = 3),
        ),
    )
    private val ranked = RecipeMatcher.rank(listOf(ready, missingOne, missingTwo), setOf(1L))

    @Test
    fun `tanpa batas semua hasil tampil`() {
        assertEquals(3, RecipeMatcher.filterByMissing(ranked, null).size)
    }

    @Test
    fun `batas nol hanya yang siap masak`() {
        assertEquals(listOf("Siap"), RecipeMatcher.filterByMissing(ranked, 0).map { it.recipe.name })
    }

    @Test
    fun `batas satu menyertakan siap dan kurang satu`() {
        assertEquals(
            listOf("Siap", "Kurang satu"),
            RecipeMatcher.filterByMissing(ranked, 1).map { it.recipe.name },
        )
    }

    @Test
    fun `batas dua menyertakan semuanya`() {
        assertEquals(3, RecipeMatcher.filterByMissing(ranked, 2).size)
    }

    // ---- acak resep
    @Test
    fun `daftar kosong tidak menghasilkan pilihan`() {
        assertNull(RecipePicker.pick(emptyList(), setOf(1L)))
    }

    @Test
    fun `kulkas kosong memilih dari semua resep`() {
        val picked = RecipePicker.pick(listOf(ready, missingOne), emptySet(), Random(7))
        assertNotNull(picked)
        assertTrue(picked in listOf(ready, missingOne))
    }

    @Test
    fun `memilih resep yang siap masak bila ada`() {
        repeat(20) { seed ->
            assertEquals("Siap", RecipePicker.pick(listOf(missingTwo, ready, missingOne), setOf(1L), Random(seed))?.name)
        }
    }

    @Test
    fun `tanpa yang siap memilih yang persentasenya tertinggi`() {
        // kulkas hanya punya tomat: missingOne 50%, missingTwo 33%, ready 0%.
        repeat(20) { seed ->
            val picked = RecipePicker.pick(listOf(ready, missingOne, missingTwo), setOf(2L), Random(seed))
            assertEquals("Kurang satu", picked?.name)
        }
    }

    @Test
    fun `semua tidak cocok tetap menghasilkan pilihan`() {
        assertNotNull(RecipePicker.pick(listOf(ready, missingOne), setOf(99L), Random(1)))
    }

    // ---- rencana mingguan
    @Test
    fun `rencana memuat bahan kurang tiap resep dan melewati yang ada di kulkas`() {
        val plan = ShoppingPlanner.planEntries(listOf(missingOne, missingTwo), setOf(1L))
        assertEquals(listOf(2L), plan.getValue(missingOne.id).map { it.ingredientId })
        assertEquals(listOf(2L, 3L), plan.getValue(missingTwo.id).map { it.ingredientId })
    }

    @Test
    fun `resep yang lengkap tetap ada di rencana dengan daftar kosong`() {
        val plan = ShoppingPlanner.planEntries(listOf(ready), setOf(1L))
        assertEquals(mapOf(ready.id to emptyList<com.leon.masakin.domain.model.ShoppingEntry>()), plan)
    }
}
