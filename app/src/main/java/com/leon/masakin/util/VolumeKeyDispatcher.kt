package com.leon.masakin.util

/**
 * Jembatan antara tombol volume fisik (ditangkap [com.leon.masakin.MainActivity]) dan layar masak.
 * Selama [handler] terpasang, tombol volume dipakai untuk pindah langkah dan tidak mengubah volume.
 */
class VolumeKeyDispatcher {
    @Volatile
    var handler: ((forward: Boolean) -> Unit)? = null

    val isActive: Boolean get() = handler != null

    fun dispatch(forward: Boolean) {
        handler?.invoke(forward)
    }
}
