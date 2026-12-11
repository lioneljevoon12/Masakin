package com.leon.masakin.util

import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.content.ContextCompat

/** Getar (permission VIBRATE) dan bunyi singkat di mode masak. Gagal diam-diam bila perangkat tidak mendukung. */
object CookFeedback {
    private val TIMER_PATTERN = longArrayOf(0, 400, 200, 400)
    private const val STEP_TICK_MS = 30L

    /** Timer selesai: getar dua kali dan/atau bunyi, sesuai pengaturan. */
    fun timerFinished(context: Context, vibrate: Boolean, sound: Boolean) {
        if (vibrate) vibrate(context, VibrationEffectSpec.Pattern(TIMER_PATTERN))
        if (sound) beep(context)
    }

    /** Getar pendek saat pindah langkah. */
    fun stepChanged(context: Context) = vibrate(context, VibrationEffectSpec.Tick(STEP_TICK_MS))

    private sealed interface VibrationEffectSpec {
        class Pattern(val timings: LongArray) : VibrationEffectSpec
        class Tick(val millis: Long) : VibrationEffectSpec
    }

    private fun vibrate(context: Context, spec: VibrationEffectSpec) {
        val vibrator = ContextCompat.getSystemService(context, Vibrator::class.java) ?: return
        if (!vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = when (spec) {
                is VibrationEffectSpec.Pattern -> VibrationEffect.createWaveform(spec.timings, -1)
                is VibrationEffectSpec.Tick -> VibrationEffect.createOneShot(spec.millis, VibrationEffect.DEFAULT_AMPLITUDE)
            }
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            when (spec) {
                is VibrationEffectSpec.Pattern -> vibrator.vibrate(spec.timings, -1)
                is VibrationEffectSpec.Tick -> vibrator.vibrate(spec.millis)
            }
        }
    }

    private fun beep(context: Context) {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(context.applicationContext, uri) ?: return
            ringtone.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            ringtone.play()
        }
    }
}
