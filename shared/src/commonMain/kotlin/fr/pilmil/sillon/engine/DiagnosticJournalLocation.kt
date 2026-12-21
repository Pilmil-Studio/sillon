package fr.pilmil.sillon.engine

import fr.pilmil.sillon.model.Garden

/**
 * Formate le repère spatial d'un plant (nom de parcelle si présent + libellé de case)
 * et le contexte complet d'un rappel de suivi (plante, maladie éventuelle, repère).
 */
object DiagnosticJournalLocation {

    fun formatLocation(parcelName: String?, slotLabel: String): String {
        val cleanParcel = parcelName?.trim()?.takeIf { it.isNotEmpty() }
        val cleanSlot = slotLabel.trim()
        return if (cleanParcel != null && cleanSlot.isNotEmpty()) {
            "$cleanParcel · $cleanSlot"
        } else {
            cleanParcel ?: cleanSlot
        }
    }

    fun parcelNameFor(garden: Garden?, parcelId: String): String? =
        garden?.parcels?.firstOrNull { it.id == parcelId }?.name?.trim()?.takeIf { it.isNotEmpty() }

    fun formatFollowUpSubject(
        plantName: String,
        diseaseName: String?,
        parcelName: String?,
        slotLabel: String?,
    ): String {
        val cleanPlant = plantName.trim()
        val cleanDisease = diseaseName?.trim()?.takeIf { it.isNotEmpty() }
        val problem = if (cleanDisease != null) "$cleanPlant ($cleanDisease)" else cleanPlant
        val location = slotLabel?.trim()?.takeIf { it.isNotEmpty() }?.let { formatLocation(parcelName, it) }
        return if (location != null) "$problem · $location" else problem
    }
}
