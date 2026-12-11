package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Difficulties
import com.leon.masakin.domain.model.MealTimes
import com.leon.masakin.domain.model.Recipe
import com.leon.masakin.domain.model.Regions
import com.leon.masakin.domain.model.Techniques
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeCriteriaTest {
    private val rendang = recipe(
        "Rendang", region = Regions.SUMATRA, difficulty = Difficulties.HARD, spiciness = 2,
        technique = Techniques.BOIL,
    )
    private val sayurAsem = recipe(
        "Sayur Asem", region = Regions.SUNDA, spiciness = 1, technique = Techniques.BOIL, vegetarian = true,
    )
    private val mendoan = recipe(
        "Mendoan", region = Regions.JAWA, mealTime = MealTimes.SNACK, vegetarian = true,
    )
    private val nasiGoreng = recipe(
        "Nasi Goreng", mealTime = MealTimes.BREAKFAST, spiciness = 3, favorite = true,
    )
    private val all = listOf(rendang, sayurAsem, mendoan, nasiGoreng)

    private fun names(list: List<Recipe>) = list.map { it.name }

    @Test
    fun `kriteria kosong menampilkan semua resep`() {
        assertEquals(4, RecipeFilter.filter(all, RecipeCriteria()).size)
    }

    @Test
    fun `filter daerah`() {
        val result = RecipeFilter.filter(all, RecipeCriteria(regions = setOf(Regions.SUMATRA)))
        assertEquals(listOf("Rendang"), names(result))
    }

    @Test
    fun `beberapa daerah digabung dengan atau`() {
        val result = RecipeFilter.filter(all, RecipeCriteria(regions = setOf(Regions.SUNDA, Regions.JAWA)))
        assertEquals(listOf("Sayur Asem", "Mendoan"), names(result))
    }

    @Test
    fun `filter tingkat kesulitan`() {
        val result = RecipeFilter.filter(all, RecipeCriteria(difficulties = setOf(Difficulties.HARD)))
        assertEquals(listOf("Rendang"), names(result))
    }

    @Test
    fun `filter waktu makan`() {
        val result = RecipeFilter.filter(all, RecipeCriteria(mealTimes = setOf(MealTimes.SNACK)))
        assertEquals(listOf("Mendoan"), names(result))
    }

    @Test
    fun `filter teknik masak`() {
        val result = RecipeFilter.filter(all, RecipeCriteria(techniques = setOf(Techniques.BOIL)))
        assertEquals(listOf("Rendang", "Sayur Asem"), names(result))
    }

    @Test
    fun `batas pedas menyertakan resep di bawah atau sama dengan batas`() {
        val result = RecipeFilter.filter(all, RecipeCriteria(maxSpiciness = 1))
        assertEquals(listOf("Sayur Asem", "Mendoan"), names(result))
    }

    @Test
    fun `batas pedas nol hanya resep tidak pedas`() {
        assertEquals(listOf("Mendoan"), names(RecipeFilter.filter(all, RecipeCriteria(maxSpiciness = 0))))
    }

    @Test
    fun `hanya vegetarian`() {
        val result = RecipeFilter.filter(all, RecipeCriteria(vegetarianOnly = true))
        assertEquals(listOf("Sayur Asem", "Mendoan"), names(result))
    }

    @Test
    fun `antar atribut digabung dengan dan`() {
        val result = RecipeFilter.filter(
            all,
            RecipeCriteria(vegetarianOnly = true, techniques = setOf(Techniques.BOIL)),
        )
        assertEquals(listOf("Sayur Asem"), names(result))
    }

    @Test
    fun `filter atribut digabung dengan pencarian dan favorit`() {
        val result = RecipeFilter.filter(
            all,
            RecipeCriteria(query = "goreng", favoritesOnly = true, mealTimes = setOf(MealTimes.BREAKFAST)),
        )
        assertEquals(listOf("Nasi Goreng"), names(result))
    }

    @Test
    fun `tidak ada yang cocok memberi daftar kosong`() {
        val result = RecipeFilter.filter(all, RecipeCriteria(regions = setOf(Regions.BALI)))
        assertTrue(result.isEmpty())
    }

    @Test
    fun `advancedCount menghitung filter lanjutan saja`() {
        val criteria = RecipeCriteria(
            query = "x", category = "Lauk", favoritesOnly = true,
            regions = setOf(Regions.JAWA), maxSpiciness = 1, vegetarianOnly = true,
        )
        assertEquals(3, criteria.advancedCount)
        assertEquals(0, RecipeCriteria().advancedCount)
    }

    @Test
    fun `clearAdvanced mempertahankan pencarian kategori dan favorit`() {
        val cleared = RecipeCriteria(
            query = "x", category = "Lauk", favoritesOnly = true,
            regions = setOf(Regions.JAWA), vegetarianOnly = true,
        ).clearAdvanced()
        assertEquals(RecipeCriteria(query = "x", category = "Lauk", favoritesOnly = true), cleared)
    }

    @Test
    fun `toggled menambah lalu menghapus nilai`() {
        val added = emptySet<String>().toggled("Jawa")
        assertEquals(setOf("Jawa"), added)
        assertEquals(emptySet<String>(), added.toggled("Jawa"))
    }
}
