package com.leon.masakin.data.seed

import com.leon.masakin.domain.logic.DietCheck
import com.leon.masakin.domain.logic.LabelMapper
import com.leon.masakin.domain.logic.SubstitutionSuggester
import com.leon.masakin.domain.model.Difficulties
import com.leon.masakin.domain.model.IngredientCategories
import com.leon.masakin.domain.model.MealTimes
import com.leon.masakin.domain.model.Regions
import com.leon.masakin.domain.model.Spiciness
import com.leon.masakin.domain.model.Techniques
import com.leon.masakin.domain.model.Units
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class SeedFileTest {
    private val seed: SeedFile by lazy {
        // Unit test berjalan dengan working dir = folder modul app.
        val file = File("src/main/assets/recipes_seed.json")
        SeedParser.parse(file.readText())
    }

    @Test
    fun `seed berisi minimal 40 resep`() {
        assertTrue("jumlah resep: ${seed.recipes.size}", seed.recipes.size >= 40)
    }

    @Test
    fun `semua bahan resep ada di master ingredients`() {
        val master = seed.ingredients.map { it.name }.toSet()
        seed.recipes.forEach { recipe ->
            recipe.ingredients.forEach {
                assertTrue("${recipe.name}: '${it.name}' tidak ada di master", it.name in master)
            }
        }
    }

    @Test
    fun `semua satuan termasuk daftar yang dikenal`() {
        seed.recipes.flatMap { it.ingredients }.mapNotNull { it.unit }.forEach {
            assertTrue("satuan tidak dikenal: $it", it in Units.KNOWN)
        }
    }

    @Test
    fun `tidak ada resep tanpa langkah dan jumlah bahan serta langkah wajar`() {
        seed.recipes.forEach { recipe ->
            assertTrue("${recipe.name}: bahan ${recipe.ingredients.size}", recipe.ingredients.size in 5..12)
            assertTrue("${recipe.name}: langkah ${recipe.steps.size}", recipe.steps.size in 4..8)
        }
    }

    @Test
    fun `minimal 15 bahan non-staple dipakai lebih dari satu resep`() {
        val staples = seed.ingredients.filter { it.isStaple }.map { it.name }.toSet()
        val shared = seed.recipes.flatMap { r -> r.ingredients.map { it.name } }
            .filter { it !in staples }
            .groupingBy { it }.eachCount()
            .count { it.value > 1 }
        assertTrue("bahan non-staple bersama: $shared", shared >= 15)
    }

    @Test
    fun `kategori bahan dan resep terisi dan bahan staple tersedia`() {
        assertTrue(seed.ingredients.all { it.category in IngredientCategories.ALL })
        assertTrue(seed.ingredients.any { it.isStaple })
        assertEquals(seed.recipes.size, seed.recipes.map { it.name }.toSet().size)
    }

    @Test
    fun `parser menolak bahan resep yang tidak ada di master dengan pesan jelas`() {
        val bad = """{"ingredients":[{"name":"garam","category":"Bumbu","isStaple":true}],
            "recipes":[{"name":"Uji","category":"Lauk","servings":1,"cookTimeMinutes":5,
            "region":"Nusantara","difficulty":"Mudah","spiciness":0,"mealTime":"Makan Utama","technique":"Goreng",
            "ingredients":[{"name":"naga","amount":1,"unit":"g"}],"steps":[{"text":"x"}]}]}"""
        try {
            SeedParser.parse(bad)
            fail("seharusnya gagal")
        } catch (e: SeedException) {
            assertTrue(e.message!!.contains("naga"))
            assertTrue(e.message!!.contains("Uji"))
        }
    }

    @Test
    fun `parser menolak satuan tidak dikenal`() {
        val bad = """{"ingredients":[{"name":"garam","category":"Bumbu"}],
            "recipes":[{"name":"Uji","category":"Lauk","servings":1,"cookTimeMinutes":5,
            "region":"Nusantara","difficulty":"Mudah","spiciness":0,"mealTime":"Makan Utama","technique":"Goreng",
            "ingredients":[{"name":"garam","amount":1,"unit":"gelas"}],"steps":[{"text":"x"}]}]}"""
        try {
            SeedParser.parse(bad)
            fail("seharusnya gagal")
        } catch (e: SeedException) {
            assertTrue(e.message!!.contains("gelas"))
        }
    }

    @Test
    fun `parser menolak resep tanpa langkah`() {
        val bad = """{"ingredients":[{"name":"garam","category":"Bumbu"}],
            "recipes":[{"name":"Uji","category":"Lauk","servings":1,"cookTimeMinutes":5,
            "region":"Nusantara","difficulty":"Mudah","spiciness":0,"mealTime":"Makan Utama","technique":"Goreng",
            "ingredients":[{"name":"garam"}],"steps":[]}]}"""
        try {
            SeedParser.parse(bad)
            fail("seharusnya gagal")
        } catch (e: SeedException) {
            assertFalse(e.message.isNullOrBlank())
        }
    }

    @Test
    fun `setiap resep punya atribut daerah kesulitan pedas waktu makan dan teknik yang valid`() {
        seed.recipes.forEach { recipe ->
            assertTrue("${recipe.name}: daerah", recipe.region in Regions.ALL)
            assertTrue("${recipe.name}: kesulitan", recipe.difficulty in Difficulties.ALL)
            assertTrue("${recipe.name}: pedas", recipe.spiciness in Spiciness.NONE..Spiciness.MAX)
            assertTrue("${recipe.name}: waktu makan", recipe.mealTime in MealTimes.ALL)
            assertTrue("${recipe.name}: teknik", recipe.technique in Techniques.ALL)
        }
    }

    @Test
    fun `atribut resep cukup beragam untuk dijadikan filter`() {
        assertTrue(seed.recipes.map { it.region }.toSet().size >= 4)
        assertEquals(Difficulties.ALL.toSet(), seed.recipes.map { it.difficulty }.toSet())
        assertEquals(MealTimes.ALL.toSet(), seed.recipes.map { it.mealTime }.toSet())
        assertTrue(seed.recipes.map { it.technique }.toSet().size >= 4)
        assertTrue(seed.recipes.any { it.spiciness == 0 } && seed.recipes.any { it.spiciness >= 2 })
        assertTrue(seed.recipes.count { DietCheck.isVegetarian(it.ingredients.map { i -> i.name }) } >= 5)
    }

    @Test
    fun `parser menolak daerah yang tidak dikenal`() {
        val bad = """{"ingredients":[{"name":"garam","category":"Bumbu"}],
            "recipes":[{"name":"Uji","category":"Lauk","servings":1,"cookTimeMinutes":5,
            "region":"Atlantis","difficulty":"Mudah","spiciness":0,"mealTime":"Makan Utama","technique":"Goreng",
            "ingredients":[{"name":"garam"}],"steps":[{"text":"x"}]}]}"""
        try {
            SeedParser.parse(bad)
            fail("seharusnya gagal")
        } catch (e: SeedException) {
            assertTrue(e.message!!.contains("Atlantis"))
        }
    }

    @Test
    fun `parser menolak tingkat pedas di luar rentang`() {
        val bad = """{"ingredients":[{"name":"garam","category":"Bumbu"}],
            "recipes":[{"name":"Uji","category":"Lauk","servings":1,"cookTimeMinutes":5,
            "region":"Jawa","difficulty":"Mudah","spiciness":9,"mealTime":"Makan Utama","technique":"Goreng",
            "ingredients":[{"name":"garam"}],"steps":[{"text":"x"}]}]}"""
        try {
            SeedParser.parse(bad)
            fail("seharusnya gagal")
        } catch (e: SeedException) {
            assertTrue(e.message!!.contains("pedas"))
        }
    }

    @Test
    fun `semua bahan dan pengganti di tabel saran ada di master ingredients`() {
        val master = seed.ingredients.map { it.name }.toSet()
        SubstitutionSuggester.all.forEach { (name, options) ->
            assertTrue("'$name' tidak ada di master", name in master)
            options.forEach { assertTrue("pengganti '$it' untuk '$name' tidak ada di master", it in master) }
        }
    }

    @Test
    fun `semua tujuan pemetaan label kamera ada di master ingredients`() {
        val master = seed.ingredients.map { it.name }.toSet()
        LabelMapper.targetNames.forEach { assertTrue("'$it' tidak ada di master", it in master) }
    }
}
