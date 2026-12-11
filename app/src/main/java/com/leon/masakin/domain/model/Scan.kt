package com.leon.masakin.domain.model

/** Satu label mentah dari pengenal gambar. [confidence] 0..1. */
data class DetectedLabel(val text: String, val confidence: Float)

/** Bahan di master yang dicocokkan dari sebuah label foto. */
data class ScannedIngredient(
    val ingredient: Ingredient,
    val label: String,
    val confidence: Float,
)
