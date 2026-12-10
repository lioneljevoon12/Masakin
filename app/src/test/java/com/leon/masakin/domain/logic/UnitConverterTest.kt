package com.leon.masakin.domain.logic

import com.leon.masakin.domain.model.Quantity
import org.junit.Assert.assertEquals
import org.junit.Test

class UnitConverterTest {
    private fun metric(name: String, amount: Double?, unit: String?): Quantity =
        UnitConverter.toMetric(Quantity(amount, unit), name)

    private fun shown(name: String, amount: Double, unit: String) =
        QuantityFormatter.format(metric(name, amount, unit))

    @Test
    fun `sendok bahan di tabel densitas jadi gram`() {
        assertEquals(Quantity(12.0, "g"), metric("gula pasir", 1.0, "sdm"))
        assertEquals(Quantity(36.0, "g"), metric("kecap manis", 2.0, "sdm"))
    }

    @Test
    fun `sdt dihitung sepertiga sdm`() {
        assertEquals(Quantity(6.0, "g"), metric("garam", 1.0, "sdt"))
    }

    @Test
    fun `sendok bahan di luar tabel jadi ml`() {
        assertEquals(Quantity(15.0, "ml"), metric("tepung beras", 1.0, "sdm"))
        assertEquals(Quantity(10.0, "ml"), metric("kunyit bubuk", 2.0, "sdt"))
    }

    @Test
    fun `cup selalu jadi ml walau bahan ada di tabel`() {
        assertEquals(Quantity(240.0, "ml"), metric("air", 1.0, "cup"))
        assertEquals(Quantity(120.0, "ml"), metric("susu cair", 0.5, "cup"))
    }

    @Test
    fun `satuan hitung massa dan volume metrik tidak diubah`() {
        assertEquals(Quantity(3.0, "siung"), metric("bawang putih", 3.0, "siung"))
        assertEquals(Quantity(2.0, "butir"), metric("telur", 2.0, "butir"))
        assertEquals(Quantity(300.0, "g"), metric("nasi putih", 300.0, "g"))
        assertEquals(Quantity(500.0, "ml"), metric("santan", 500.0, "ml"))
    }

    @Test
    fun `jumlah null tetap secukupnya`() {
        assertEquals(Quantity(null, null), metric("garam", null, null))
    }

    @Test
    fun `hasil konversi tampil dengan aturan format g`() {
        assertEquals("24 g", shown("gula pasir", 2.0, "sdm"))
        assertEquals("55 g", shown("minyak goreng", 4.0, "sdm")) // 56 g -> kelipatan 5
    }

    @Test
    fun `konversi tidak peduli huruf besar nama bahan`() {
        assertEquals(Quantity(12.0, "g"), metric(" Gula Pasir ", 1.0, "sdm"))
    }
}
