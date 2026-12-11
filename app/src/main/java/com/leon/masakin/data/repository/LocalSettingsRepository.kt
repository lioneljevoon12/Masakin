package com.leon.masakin.data.repository

import android.content.Context
import com.leon.masakin.domain.model.CookSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/** Menyimpan pengaturan di SharedPreferences (data kecil, bukan tabel Room). Penulisan memakai apply() yang asinkron. */
class LocalSettingsRepository(context: Context) : SettingsRepository {
    private val prefs = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val state = MutableStateFlow(read())

    override val cookSettings: StateFlow<CookSettings> = state

    override fun updateCookSettings(transform: (CookSettings) -> CookSettings) {
        state.update(transform)
        val value = state.value
        prefs.edit()
            .putBoolean(KEY_VIBRATE, value.vibrate)
            .putBoolean(KEY_SOUND, value.sound)
            .putBoolean(KEY_VOLUME_KEYS, value.volumeKeys)
            .putBoolean(KEY_WAVE, value.wave)
            .apply()
    }

    private fun read(): CookSettings {
        val defaults = CookSettings()
        return CookSettings(
            vibrate = prefs.getBoolean(KEY_VIBRATE, defaults.vibrate),
            sound = prefs.getBoolean(KEY_SOUND, defaults.sound),
            volumeKeys = prefs.getBoolean(KEY_VOLUME_KEYS, defaults.volumeKeys),
            wave = prefs.getBoolean(KEY_WAVE, defaults.wave),
        )
    }

    private companion object {
        const val FILE_NAME = "masakin_settings"
        const val KEY_VIBRATE = "cook_vibrate"
        const val KEY_SOUND = "cook_sound"
        const val KEY_VOLUME_KEYS = "cook_volume_keys"
        const val KEY_WAVE = "cook_wave"
    }
}
