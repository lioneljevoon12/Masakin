package com.leon.masakin.domain.model

/** Pengaturan mode masak yang disimpan di perangkat. */
data class CookSettings(
    /** Getar saat timer selesai dan saat pindah langkah. */
    val vibrate: Boolean = true,
    /** Bunyi saat timer selesai. */
    val sound: Boolean = true,
    /** Tombol volume bawah = langkah berikutnya, volume atas = sebelumnya. */
    val volumeKeys: Boolean = true,
    /** Lambaian tangan di atas sensor jarak = langkah berikutnya. */
    val wave: Boolean = false,
)
