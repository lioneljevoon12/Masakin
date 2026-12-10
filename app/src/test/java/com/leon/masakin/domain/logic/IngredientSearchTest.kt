package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Ingredient
import com.leon.masakin.domain.model.IngredientCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IngredientSearchTest {
    private fun ing(id: Long, name: String) = Ingredient(id, name, IngredientCategories.OTHER, false)

    private val master = listOf(
        ing(1, "bawang putih"), ing(2, "bawang merah"), ing(3, "bawang bombay"),
        ing(4, "daun bawang"), ing(5, "telur"), ing(6, "tepung terigu"),
    )

    @Test
    fun `normalisasi lowercase trim dan rapatkan spasi`() {
        assertEquals("bawang putih", IngredientSearch.normalize("  Bawang   PUTIH "))
    }

    @Test
    fun `saran memakai contains tanpa peduli huruf besar`() {
        val result = IngredientSearch.suggestions(master, "BAWANG", emptySet())
        assertEquals(setOf("bawang putih", "bawang merah", "bawang bombay", "daun bawang"), result.map { it.name }.toSet())
    }

    @Test
    fun `awalan didahulukan lalu urut abjad`() {
        val result = IngredientSearch.suggestions(master, "bawang", emptySet())
        assertEquals(listOf("bawang bombay", "bawang merah", "bawang putih", "daun bawang"), result.map { it.name })
    }

    @Test
    fun `bahan yang sudah di kulkas tidak disarankan`() {
        val result = IngredientSearch.suggestions(master, "bawang", setOf(1, 2))
        assertEquals(listOf("bawang bombay", "daun bawang"), result.map { it.name })
    }

    @Test
    fun `query kosong tidak menghasilkan saran`() {
        assertTrue(IngredientSearch.suggestions(master, "   ", emptySet()).isEmpty())
    }

    @Test
    fun `jumlah saran dibatasi`() {
        val many = (1..20).map { ing(it.toLong(), "bahan $it") }
        assertEquals(6, IngredientSearch.suggestions(many, "bahan", emptySet()).size)
    }

    @Test
    fun `tawaran bahan baru hanya bila belum ada di master`() {
        assertTrue(IngredientSearch.canCreate(master, "ikan salmon"))
        assertFalse(IngredientSearch.canCreate(master, "Telur "))
        assertFalse(IngredientSearch.canCreate(master, "   "))
    }
}
