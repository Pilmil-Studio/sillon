package fr.pilmil.sillon.ui.dashboard

import fr.pilmil.sillon.model.DiagnosticJournalEntry

internal const val MAX_FOLLOW_UPS_SHOWN = 3

/** Extrait affiché sur la carte de suivis de l'accueil, avec le nombre d'entrées restantes. */
internal data class DashboardFollowUpSummary(
    val visible: List<DiagnosticJournalEntry>,
    val hiddenCount: Int,
)

/** Retourne les suivis à afficher immédiatement sur l'accueil et le nombre d'entrées masquées au-delà de [maxShown]. */
internal fun summarizeFollowUps(
    entries: List<DiagnosticJournalEntry>,
    maxShown: Int = MAX_FOLLOW_UPS_SHOWN,
): DashboardFollowUpSummary {
    val limit = maxShown.coerceAtLeast(0)
    val visible = entries.take(limit)
    return DashboardFollowUpSummary(
        visible = visible,
        hiddenCount = (entries.size - visible.size).coerceAtLeast(0),
    )
}

/**
 * Formate l'emplacement d'un suivi pour l'accueil en préfixant le nom de la parcelle lorsqu'il est connu,
 * afin de distinguer des cases de mêmes coordonnées sur plusieurs parcelles.
 */
internal fun formatFollowUpLocation(parcelName: String?, slotLabel: String): String {
    val name = parcelName?.trim().orEmpty()
    return if (name.isEmpty()) slotLabel else "$name · $slotLabel"
}
