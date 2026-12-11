package com.leon.masakin.data.ml

import android.graphics.Bitmap
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.leon.masakin.domain.model.DetectedLabel
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/** Mengenali isi foto menjadi daftar label. Dipisah dari ML Kit agar ViewModel tidak bergantung padanya. */
interface LabelRecognizer {
    suspend fun recognize(bitmap: Bitmap): List<DetectedLabel>
}

/** Pelabelan gambar ML Kit dengan model bawaan yang ikut APK, jadi jalan tanpa internet. */
class MlKitLabelRecognizer : LabelRecognizer {
    private val labeler by lazy {
        ImageLabeling.getClient(ImageLabelerOptions.Builder().setConfidenceThreshold(CONFIDENCE_FLOOR).build())
    }

    override suspend fun recognize(bitmap: Bitmap): List<DetectedLabel> =
        labeler.process(InputImage.fromBitmap(bitmap, 0)).await().map { DetectedLabel(it.text, it.confidence) }

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { continuation.resume(it) }
        addOnFailureListener { continuation.resumeWithException(it) }
    }

    private companion object {
        /** Batas rendah di tingkat model; penyaringan sebenarnya dilakukan LabelMapper. */
        const val CONFIDENCE_FLOOR = 0.3f
    }
}
