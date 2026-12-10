package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Quantity
import org.junit.Assert.assertEquals
import org.junit.Test

class QuantityFormatterTest {
    private fun fmt(amount: Double?, unit: String?) = QuantityFormatter.format(Quantity(amount, unit))

    @Test
    fun `g di bawah 10 dibulatkan satu desimal half-up`() {
        assertEquals("7,3 g", fmt(7.25, "g"))
        assertEquals("5 g", fmt(5.0, "g"))
    }

    @Test
    fun `g 10 sampai di bawah 50 dibulatkan bilangan bulat`() {
        assertEquals("13 g", fmt(12.5, "g"))
        assertEquals("49 g", fmt(49.4, "g"))
    }

    @Test
    fun `g 50 ke atas dibulatkan ke kelipatan 5`() {
        assertEquals("55 g", fmt(52.5, "g"))
        assertEquals("50 g", fmt(52.4, "g"))
        assertEquals("300 g", fmt(301.0, "g"))
    }

    @Test
    fun `g 1000 atau lebih jadi kg tanpa nol di belakang`() {
        assertEquals("1 kg", fmt(1000.0, "g"))
        assertEquals("1,5 kg", fmt(1500.0, "g"))
        assertEquals("2 kg", fmt(2000.0, "g"))
        assertEquals("1,25 kg", fmt(1250.0, "g"))
    }

    @Test
    fun `ml 1000 atau lebih jadi l dan kg masukan dinormalkan ke g`() {
        assertEquals("1 l", fmt(1000.0, "ml"))
        assertEquals("1,5 l", fmt(1500.0, "ml"))
        assertEquals("500 g", fmt(0.5, "kg"))
        assertEquals("250 ml", fmt(0.25, "l"))
    }

    @Test
    fun `sendok dibulatkan ke seperempat dengan simbol pecahan`() {
        assertEquals("1½ sdm", fmt(1.5, "sdm"))
        assertEquals("¾ cup", fmt(0.75, "cup"))
        assertEquals("2¼ sdm", fmt(2.2, "sdm"))
        assertEquals("½ sdm", fmt(0.375, "sdm")) // 1,5 seperempat dibulatkan ke atas
    }

    @Test
    fun `sendok punya minimal seperempat`() {
        assertEquals("¼ sdt", fmt(0.05, "sdt"))
        assertEquals("¼ cup", fmt(0.0, "cup"))
    }

    @Test
    fun `sdt 3 atau lebih diubah ke sdm lalu diformat ulang`() {
        assertEquals("1 sdm", fmt(3.0, "sdt"))
        assertEquals("1¼ sdm", fmt(4.0, "sdt"))
        assertEquals("2½ sdt", fmt(2.5, "sdt"))
        assertEquals("1 sdm", fmt(2.95, "sdt")) // dibulatkan ke 3 sdt dulu
    }

    @Test
    fun `satuan hitung dibulatkan ke setengah terdekat dengan minimal setengah`() {
        assertEquals("4½ siung", fmt(4.5, "siung"))
        assertEquals("½ buah", fmt(0.1, "buah"))
        assertEquals("2½ lembar", fmt(2.25, "lembar")) // 2,25 -> setengah terdekat dibulatkan ke atas
        assertEquals("2 batang", fmt(2.2, "batang"))
        assertEquals("1 ikat", fmt(1.0, "ikat"))
    }

    @Test
    fun `butir dibulatkan ke bilangan bulat dengan minimal 1`() {
        assertEquals("2 butir", fmt(1.5, "butir"))
        assertEquals("2 butir", fmt(2.4, "butir"))
        assertEquals("1 butir", fmt(0.4, "butir"))
    }

    @Test
    fun `jumlah null tampil secukupnya`() {
        assertEquals("secukupnya", fmt(null, null))
        assertEquals("secukupnya", fmt(null, "g"))
    }
}
