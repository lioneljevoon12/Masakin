package com.leon.masakin

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.leon.masakin.ui.navigation.MasakinRoot
import com.leon.masakin.ui.theme.MasakinTheme
import com.leon.masakin.util.appContainer

class MainActivity : ComponentActivity() {
    /**
     * Saat layar masak memasang penangkap, volume bawah = langkah berikutnya dan volume atas = sebelumnya.
     * Selain itu tombol volume bekerja seperti biasa.
     */
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val forward = when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_DOWN -> true
            KeyEvent.KEYCODE_VOLUME_UP -> false
            else -> return super.onKeyDown(keyCode, event)
        }
        val dispatcher = appContainer.volumeKeys
        if (!dispatcher.isActive) return super.onKeyDown(keyCode, event)
        if (event.repeatCount == 0) dispatcher.dispatch(forward)
        return true
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        val isVolume = keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP
        return if (isVolume && appContainer.volumeKeys.isActive) true else super.onKeyUp(keyCode, event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MasakinTheme {
                MasakinRoot()
            }
        }
    }
}
