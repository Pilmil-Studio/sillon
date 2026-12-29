package fr.pilmil.sillon.data

import fr.pilmil.sillon.model.FrostDate
import fr.pilmil.sillon.model.Garden
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Pont synchronisé entre les feuilles autonomes (planification en direct), les imports
 * et SillonApp, afin d'éviter toute écriture concurrente obsolète sans modifier SillonApp.kt
 * ni le schéma JSON.
 */
object GardenSyncBridge {
    private val ioMutex = Mutex()
    private val _externalUpdates = MutableStateFlow<Garden?>(null)
    val externalUpdates: StateFlow<Garden?> = _externalUpdates.asStateFlow()

    fun publish(garden: Garden) {
        _externalUpdates.value = garden
    }

    fun clear() {
        _externalUpdates.value = null
    }

    /**
     * Relit impérativement la version la plus récente sur disque avant de placer une culture,
     * afin de ne jamais écraser un changement effectué entre-temps par SillonApp (grainothèque,
     * département, paramètres). Refuse toute écriture si le fichier est absent, illisible, corrompu
     * ou d'une version de schéma plus récente.
     */
    suspend fun reloadAndUpdateSlot(
        store: GardenStore,
        parcelId: String,
        row: Int,
        col: Int,
        vegetableId: String?,
    ): GardenUpdate = ioMutex.withLock {
        when (val file = store.read()) {
            is GardenFile.Found -> {
                store.adopt(file.garden)
                val update = store.updateSlot(parcelId, row, col, vegetableId)
                if (update.saved && !update.refused) {
                    publish(update.garden)
                }
                update
            }
            else -> GardenUpdate(
                garden = Garden(id = "", name = "", frostDate = FrostDate(5, 1)),
                saved = false,
                refused = true,
            )
        }
    }
}
