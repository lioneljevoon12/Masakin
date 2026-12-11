package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Ingredient
import com.leon.masakin.domain.model.IngredientCategories
import com.leon.masakin.domain.model.Quantity
import com.leon.masakin.domain.model.ShoppingItem
import com.leon.masakin.domain.model.Units
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingAggregatorTest {
    private fun ing(id: Long, name: String, category: String = IngredientCategories.OTHER) =
        Ingredient(id, name, category, isStaple = false)

    private var nextId = 1L

    private fun row(
        ingredient: Ingredient,
        amount: Double?,
        unit: String?,
        recipeId: Long? = 1,
        checked: Boolean = false,
    ) = ShoppingItem(nextId++, ingredient, recipeId, amount, unit, checked)

    private val ayam = ing(1, "ayam", IngredientCategories.PROTEIN)
    private val bawang = ing(2, "bawang merah", IngredientCategories.SPICE)
    private val wortel = ing(3, "wortel", IngredientCategories.VEGETABLE)

    private fun text(items: List<ShoppingItem>): List<String> =
        ShoppingAggregator.aggregate(items).toBuy.flatMap { it.lines }.map { QuantityFormatter.format(it.quantity) }

    @Test
    fun `1000 g ditambah 500 g menjadi 1,5 kg`() {
        val result = text(listOf(row(ayam, 1000.0, Units.G), row(ayam, 500.0, Units.G, recipeId = 2)))
        assertEquals(listOf("1,5 kg"), result)
    }

    @Test
    fun `g dan kg dijumlahkan`() {
        val result = text(listOf(row(ayam, 500.0, Units.G), row(ayam, 1.0, Units.KG)))
        assertEquals(listOf("1,5 kg"), result)
    }

    @Test
    fun `volume campuran dikonversi ke ml`() {
        val result = text(listOf(row(bawang, 2.0, Units.SDM), row(bawang, 1.0, Units.SDT)))
        assertEquals(listOf("35 ml"), result)
    }

    @Test
    fun `satuan volume sama tidak diubah`() {
        val result = text(listOf(row(bawang, 2.0, Units.SDM), row(bawang, 3.0, Units.SDM)))
        assertEquals(listOf("5 sdm"), result)
    }

    @Test
    fun `satuan hitung identik dijumlahkan`() {
        val result = text(listOf(row(bawang, 3.0, Units.SIUNG), row(bawang, 2.0, Units.SIUNG)))
        assertEquals(listOf("5 siung"), result)
    }

    @Test
    fun `satuan hitung berbeda tetap terpisah`() {
        val result = text(listOf(row(bawang, 3.0, Units.SIUNG), row(bawang, 1.0, Units.BUAH)))
        assertEquals(listOf("3 siung", "1 buah"), result)
    }

    @Test
    fun `massa dan hitung tidak digabung`() {
        val lines = ShoppingAggregator.aggregate(
            listOf(row(ayam, 500.0, Units.G), row(ayam, 2.0, Units.POTONG)),
        ).toBuy.single().lines
        assertEquals(2, lines.size)
    }

    @Test
    fun `tanpa jumlah digabung menjadi secukupnya`() {
        val lines = ShoppingAggregator.aggregate(
            listOf(row(bawang, null, null), row(bawang, null, null, recipeId = 2)),
        ).toBuy.single().lines
        assertEquals(1, lines.size)
        assertNull(lines.single().quantity.amount)
        assertEquals("secukupnya", QuantityFormatter.format(lines.single().quantity))
    }

    @Test
    fun `secukupnya tidak dijumlahkan dengan takaran`() {
        val lines = ShoppingAggregator.aggregate(
            listOf(row(bawang, 3.0, Units.SIUNG), row(bawang, null, null, recipeId = 2)),
        ).toBuy.single().lines
        assertEquals(2, lines.size)
    }

    @Test
    fun `bahan berbeda tidak digabung`() {
        val lines = ShoppingAggregator.aggregate(
            listOf(row(ayam, 500.0, Units.G), row(wortel, 500.0, Units.G)),
        ).toBuy.flatMap { it.lines }
        assertEquals(2, lines.size)
    }

    @Test
    fun `baris gabungan menyimpan semua id mentah`() {
        val a = row(ayam, 500.0, Units.G)
        val b = row(ayam, 250.0, Units.G, recipeId = 2)
        val line = ShoppingAggregator.aggregate(listOf(a, b)).toBuy.single().lines.single()
        assertEquals(listOf(a.id, b.id), line.itemIds)
    }

    @Test
    fun `kelompok mengikuti urutan kategori`() {
        val groups = ShoppingAggregator.aggregate(
            listOf(row(bawang, 1.0, Units.SIUNG), row(ayam, 500.0, Units.G), row(wortel, 2.0, Units.BUAH)),
        ).toBuy
        assertEquals(
            listOf(IngredientCategories.VEGETABLE, IngredientCategories.PROTEIN, IngredientCategories.SPICE),
            groups.map { it.category },
        )
    }

    @Test
    fun `kategori tak dikenal ditaruh paling akhir`() {
        val aneh = ing(9, "aneh", "Kategori Baru")
        val groups = ShoppingAggregator.aggregate(listOf(row(aneh, 1.0, Units.BUAH), row(ayam, 1.0, Units.KG))).toBuy
        assertEquals("Kategori Baru", groups.last().category)
    }

    @Test
    fun `dalam satu kategori diurutkan menurut nama`() {
        val bayam = ing(4, "bayam", IngredientCategories.VEGETABLE)
        val lines = ShoppingAggregator.aggregate(
            listOf(row(wortel, 1.0, Units.BUAH), row(bayam, 1.0, Units.IKAT)),
        ).toBuy.single().lines
        assertEquals(listOf("bayam", "wortel"), lines.map { it.ingredient.name })
    }

    @Test
    fun `yang dicentang pindah ke bagian sudah dibeli`() {
        val result = ShoppingAggregator.aggregate(
            listOf(row(ayam, 500.0, Units.G, checked = true), row(wortel, 2.0, Units.BUAH)),
        )
        assertEquals(listOf("wortel"), result.toBuy.flatMap { it.lines }.map { it.ingredient.name })
        assertEquals(listOf("ayam"), result.bought.map { it.ingredient.name })
        assertTrue(result.bought.single().checked)
    }

    @Test
    fun `bagian yang sudah dibeli tidak tercampur dengan tambahan baru`() {
        val result = ShoppingAggregator.aggregate(
            listOf(row(ayam, 500.0, Units.G, checked = true), row(ayam, 300.0, Units.G, recipeId = 2)),
        )
        assertEquals("500 g", QuantityFormatter.format(result.bought.single().quantity))
        assertEquals("300 g", QuantityFormatter.format(result.toBuy.single().lines.single().quantity))
    }

    @Test
    fun `daftar kosong`() {
        assertTrue(ShoppingAggregator.aggregate(emptyList()).isEmpty)
    }

    @Test
    fun `teks bagikan hanya memuat yang belum dibeli per kategori`() {
        val list = ShoppingAggregator.aggregate(
            listOf(
                row(ayam, 1000.0, Units.G),
                row(ayam, 500.0, Units.G, recipeId = 2),
                row(wortel, 2.0, Units.BUAH),
                row(bawang, 3.0, Units.SIUNG, checked = true),
            ),
        )
        val expected = "Belanja\n\nSayuran\n- 2 buah wortel\n\nProtein\n- 1,5 kg ayam"
        assertEquals(expected, ShoppingShareText.build(list, "Belanja"))
    }

    @Test
    fun `teks bagikan daftar kosong hanya judul`() {
        assertEquals("Belanja", ShoppingShareText.build(ShoppingAggregator.aggregate(emptyList()), "Belanja"))
    }

    @Test
    fun `planner melewati bahan di kulkas dan bahan dasar`() {
        val resep = recipe(
            "Nasi goreng",
            ingredients = listOf(
                item("bawang merah", 4.0, Units.SIUNG, id = 10),
                item("telur", 2.0, Units.BUTIR, id = 11),
                item("garam", 1.0, Units.SDT, staple = true, id = 12),
            ),
        )
        val entries = ShoppingPlanner.missingEntries(resep, servings = 4, pantryIds = setOf(10L))
        assertEquals(listOf(11L), entries.map { it.ingredientId })
    }

    @Test
    fun `planner memakai jumlah porsi yang dipilih`() {
        val resep = recipe("Soto", ingredients = listOf(item("ayam", 500.0, Units.G, id = 20)))
        val entries = ShoppingPlanner.missingEntries(resep, servings = 8, pantryIds = emptySet())
        assertEquals(Quantity(1000.0, Units.G), entries.single().quantity)
    }

    @Test
    fun `planner menjaga secukupnya tanpa jumlah`() {
        val resep = recipe("Sup", ingredients = listOf(item("daun bawang", null, null, id = 30)))
        val entries = ShoppingPlanner.missingEntries(resep, servings = 6, pantryIds = emptySet())
        assertNull(entries.single().quantity.amount)
    }

    @Test
    fun `planner kosong bila semua bahan sudah ada`() {
        val resep = recipe("Telur dadar", ingredients = listOf(item("telur", 2.0, Units.BUTIR, id = 40)))
        assertTrue(ShoppingPlanner.missingEntries(resep, 4, setOf(40L)).isEmpty())
    }
}
