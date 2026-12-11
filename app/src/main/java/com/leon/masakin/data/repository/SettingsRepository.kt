package com.leon.masakin.data.repository

import com.leon.masakin.domain.model.CookSettings
import kotlinx.coroutines.flow.StateFlow

/** Pengaturan aplikasi yang kecil dan disimpan di perangkat. */
interface SettingsRepository {
    val cookSettings: StateFlow<CookSettings>

    fun updateCookSettings(transform: (CookSettings) -> CookSettings)
}
