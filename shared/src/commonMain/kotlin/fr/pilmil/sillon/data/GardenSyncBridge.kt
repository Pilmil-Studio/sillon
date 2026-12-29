package fr.pilmil.sillon.data

import fr.pilmil.sillon.model.Garden
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pont léger entre les feuilles autonomes (planification en direct) et SillonApp,
 * afin de synchroniser l'état du potager sans modifier SillonApp.kt ni le schéma JSON.
 */
object GardenSyncBridge {
    private val _externalUpdates = MutableStateFlow<Garden?>(null)
    val externalUpdates: StateFlow<Garden?> = _externalUpdates.asStateFlow()

    fun publish(garden: Garden) {
        _externalUpdates.value = garden
    }

    fun clear() {
        _externalUpdates.value = null
    }
}
