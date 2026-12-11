package com.leon.masakin

import android.content.Context
import com.leon.masakin.data.local.MasakinDatabase
import com.leon.masakin.data.ml.LabelRecognizer
import com.leon.masakin.data.ml.MlKitLabelRecognizer
import com.leon.masakin.data.repository.LocalRecipeRepository
import com.leon.masakin.data.repository.LocalPantryRepository
import com.leon.masakin.data.repository.LocalSettingsRepository
import com.leon.masakin.data.repository.LocalShoppingRepository
import com.leon.masakin.data.repository.PantryRepository
import com.leon.masakin.data.repository.RecipeRepository
import com.leon.masakin.data.repository.SettingsRepository
import com.leon.masakin.data.repository.ShoppingRepository
import com.leon.masakin.data.seed.SeedLoader
import com.leon.masakin.util.VolumeKeyDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Penyedia dependensi manual (tanpa Hilt). Dipegang oleh [MasakinApp]. */
class AppContainer(context: Context) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val database = MasakinDatabase.create(context)

    val recipeRepository: RecipeRepository = LocalRecipeRepository(database.recipeDao())
    val pantryRepository: PantryRepository = LocalPantryRepository(database)
    val shoppingRepository: ShoppingRepository = LocalShoppingRepository(database)
    val settingsRepository: SettingsRepository = LocalSettingsRepository(context)
    val labelRecognizer: LabelRecognizer = MlKitLabelRecognizer()

    /** Menyalurkan tombol volume fisik ke layar masak. */
    val volumeKeys = VolumeKeyDispatcher()

    private val _isReady = MutableStateFlow(false)

    /** true setelah seed resep selesai dimuat (hanya lama pada peluncuran pertama). */
    val isReady: StateFlow<Boolean> = _isReady

    init {
        appScope.launch {
            SeedLoader(context.applicationContext, database).seedIfEmpty()
            _isReady.value = true
        }
    }
}
