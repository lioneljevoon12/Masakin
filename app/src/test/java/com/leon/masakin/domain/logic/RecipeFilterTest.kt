package com.leon.masakin.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Test

class RecipeFilterTest {
    private val recipes = listOf(
        recipe("Nasi Goreng Teri", category = "Nasi & Mie", favorite = true),
        recipe("Mie Goreng Jawa", category = "Nasi & Mie"),
        recipe("Ayam Goreng Kuning", category = "Lauk", favorite = true),
        recipe("Sayur Asem", category = "Sayur & Sup"),
    )

    private fun names(list: List<com.leon.masakin.domain.model.Recipe>) = list.map { it.name }

    @Test
    fun `pencarian nama tidak peka huruf besar kecil`() {
        val result = RecipeFilter.filter(recipes, "GORENG", null, false)
        assertEquals(listOf("Nasi Goreng Teri", "Mie Goreng Jawa", "Ayam Goreng Kuning"), names(result))
    }

    @Test
    fun `query kosong atau spasi menampilkan semua`() {
        assertEquals(4, RecipeFilter.filter(recipes, "  ", null, false).size)
    }

    @Test
    fun `filter kategori`() {
        assertEquals(2, RecipeFilter.filter(recipes, "", "Nasi & Mie", false).size)
    }

    @Test
    fun `filter favorit`() {
        val result = RecipeFilter.filter(recipes, "", null, favoritesOnly = true)
        assertEquals(listOf("Nasi Goreng Teri", "Ayam Goreng Kuning"), names(result))
    }

    @Test
    fun `filter digabung`() {
        val result = RecipeFilter.filter(recipes, "goreng", "Nasi & Mie", favoritesOnly = true)
        assertEquals(listOf("Nasi Goreng Teri"), names(result))
    }

    @Test
    fun `tidak ada yang cocok menghasilkan daftar kosong`() {
        assertEquals(emptyList<String>(), names(RecipeFilter.filter(recipes, "rendang", null, false)))
    }

    @Test
    fun `daftar kategori unik dan terurut`() {
        assertEquals(listOf("Lauk", "Nasi & Mie", "Sayur & Sup"), RecipeFilter.categories(recipes))
    }
}
