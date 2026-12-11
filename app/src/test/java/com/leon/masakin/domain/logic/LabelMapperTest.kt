package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.DetectedLabel
import com.leon.masakin.domain.model.Ingredient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LabelMapperTest {
    private val master = listOf(
        Ingredient(1, "telur", "Susu & Telur", false),
        Ingredient(2, "tomat", "Sayuran", false),
        Ingredient(3, "wortel", "Sayuran", false),
        Ingredient(4, "bawang merah", "Bumbu", false),
        Ingredient(5, "bawang bombay", "Sayuran", false),
    )

    private fun names(labels: List<DetectedLabel>, min: Float = LabelMapper.DEFAULT_MIN_CONFIDENCE) =
        LabelMapper.map(labels, master, min).map { it.ingredient.name }

    @Test
    fun `label dikenali dan dipetakan ke bahan`() {
        assertEquals(listOf("telur"), names(listOf(DetectedLabel("Egg", 0.9f))))
    }

    @Test
    fun `huruf besar kecil dan spasi tepi tidak berpengaruh`() {
        assertEquals(listOf("tomat"), names(listOf(DetectedLabel("  TOMATO ", 0.8f))))
    }

    @Test
    fun `label umum tidak dipetakan`() {
        assertTrue(names(listOf(DetectedLabel("Food", 0.99f), DetectedLabel("Vegetable", 0.95f))).isEmpty())
    }

    @Test
    fun `label dengan keyakinan rendah diabaikan`() {
        assertTrue(names(listOf(DetectedLabel("Egg", 0.3f))).isEmpty())
        assertEquals(listOf("telur"), names(listOf(DetectedLabel("Egg", 0.3f)), min = 0.2f))
    }

    @Test
    fun `hasil diurutkan dari keyakinan tertinggi`() {
        val result = names(listOf(DetectedLabel("Carrot", 0.6f), DetectedLabel("Egg", 0.9f), DetectedLabel("Tomato", 0.7f)))
        assertEquals(listOf("telur", "tomat", "wortel"), result)
    }

    @Test
    fun `bahan yang sama dari beberapa label hanya muncul sekali`() {
        val result = LabelMapper.map(
            listOf(DetectedLabel("Egg", 0.6f), DetectedLabel("Chicken egg", 0.8f)),
            master,
        )
        assertEquals(1, result.size)
        assertEquals("Chicken egg", result.single().label)
    }

    @Test
    fun `bahan yang tidak ada di master dilewati`() {
        assertTrue(names(listOf(DetectedLabel("Garlic", 0.9f))).isEmpty())
    }

    @Test
    fun `bawang merah dan bombay dibedakan`() {
        assertEquals(listOf("bawang merah"), names(listOf(DetectedLabel("Shallot", 0.8f))))
        assertEquals(listOf("bawang bombay"), names(listOf(DetectedLabel("Onion", 0.8f))))
    }

    @Test
    fun `daftar label kosong menghasilkan daftar kosong`() {
        assertTrue(names(emptyList()).isEmpty())
    }
}
