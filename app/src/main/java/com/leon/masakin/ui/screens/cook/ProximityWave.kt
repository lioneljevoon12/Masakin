package com.leon.masakin.ui.screens.cook

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.leon.masakin.domain.logic.WaveDetector

fun hasProximitySensor(context: Context): Boolean =
    ContextCompat.getSystemService(context, SensorManager::class.java)
        ?.getDefaultSensor(Sensor.TYPE_PROXIMITY) != null

/** Mendengarkan sensor jarak selama [enabled] dan layar tampil; [onWave] dipanggil tiap lambaian. */
@Composable
fun ProximityWaveEffect(enabled: Boolean, onWave: () -> Unit) {
    val context = LocalContext.current
    val currentOnWave by rememberUpdatedState(onWave)
    DisposableEffect(enabled) {
        val manager = ContextCompat.getSystemService(context, SensorManager::class.java)
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        if (!enabled || manager == null || sensor == null) return@DisposableEffect onDispose { }

        var state = WaveDetector.State()
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val near = event.values[0] < sensor.maximumRange
                val result = WaveDetector.step(state, near, SystemClock.elapsedRealtime())
                state = result.state
                if (result.waved) currentOnWave()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        onDispose { manager.unregisterListener(listener) }
    }
}
