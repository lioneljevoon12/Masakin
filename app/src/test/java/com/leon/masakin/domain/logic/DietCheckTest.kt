package com.leon.masakin.domain.logic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DietCheckTest {
    @Test
    fun `resep tanpa bahan hewani adalah vegetarian`() {
        assertTrue(DietCheck.isVegetarian(listOf("tempe", "bawang putih", "kecap manis")))
    }

    @Test
    fun `telur tidak membuat resep non vegetarian`() {
        assertTrue(DietCheck.isVegetarian(listOf("telur", "tepung terigu", "daun bawang")))
    }

    @Test
    fun `daging unggas dan ikan membuat resep non vegetarian`() {
        assertFalse(DietCheck.isVegetarian(listOf("ayam", "kunyit")))
        assertFalse(DietCheck.isVegetarian(listOf("daging sapi")))
        assertFalse(DietCheck.isVegetarian(listOf("bawang", "ikan lele")))
    }

    @Test
    fun `seafood dan turunannya dihitung non vegetarian`() {
        assertFalse(DietCheck.isVegetarian(listOf("udang")))
        assertFalse(DietCheck.isVegetarian(listOf("kangkung", "saus tiram")))
        assertFalse(DietCheck.isVegetarian(listOf("labu siam", "terasi")))
    }

    @Test
    fun `daftar kosong dianggap vegetarian`() {
        assertTrue(DietCheck.isVegetarian(emptyList()))
    }
}
