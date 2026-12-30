package fr.pilmil.sillon.data

import fr.pilmil.sillon.model.Climate
import fr.pilmil.sillon.model.FrostDate

/**
 * Repère climatique hors-ligne pour les régions hors de France métropolitaine / outre-mer.
 * Les dates sont des médianes indicatives de dernière gelée printanière (ajustables au jour près).
 */
data class InternationalFrostRegion(
    val code: String,
    val countryCode: String,
    val label: String,
    val frostDate: FrostDate,
    val climate: Climate = Climate.TEMPERATE,
)

object InternationalFrostCatalog {
    val ALL: List<InternationalFrostRegion> = listOf(
        // Allemagne (de)
        InternationalFrostRegion("DE-BER", "DE", "Berlin / Brandebourg (DE)", FrostDate(4, 25)),
        InternationalFrostRegion("DE-MUC", "DE", "Munich / Bavière (DE)", FrostDate(5, 12)),
        InternationalFrostRegion("DE-CGN", "DE", "Cologne / Rhénanie (DE)", FrostDate(4, 15)),
        InternationalFrostRegion("DE-HAM", "DE", "Hambourg / Nord (DE)", FrostDate(4, 28)),
        // Belgique & Pays-Bas (nl / fr)
        InternationalFrostRegion("BE-BRU", "BE", "Bruxelles / Brabant (BE)", FrostDate(4, 25)),
        InternationalFrostRegion("NL-AMS", "NL", "Amsterdam / Hollande (NL)", FrostDate(4, 20)),
        InternationalFrostRegion("NL-UTR", "NL", "Utrecht / Centre (NL)", FrostDate(4, 25)),
        // Royaume-Uni & Amérique du Nord (en)
        InternationalFrostRegion("UK-LON", "GB", "Londres / Sud-Est (UK)", FrostDate(4, 15)),
        InternationalFrostRegion("UK-EDI", "GB", "Édimbourg / Écosse (UK)", FrostDate(5, 10)),
        InternationalFrostRegion("CA-MTL", "CA", "Montréal / Québec (CA)", FrostDate(5, 15)),
        InternationalFrostRegion("US-NYC", "US", "New York / Nord-Est (US)", FrostDate(4, 20)),
        InternationalFrostRegion("US-SEA", "US", "Seattle / Nord-Ouest (US)", FrostDate(4, 5)),
        // Espagne (es)
        InternationalFrostRegion("ES-MAD", "ES", "Madrid / Castille (ES)", FrostDate(4, 10)),
        InternationalFrostRegion("ES-BCN", "ES", "Barcelone / Catalogne (ES)", FrostDate(3, 15)),
        InternationalFrostRegion("ES-SEV", "ES", "Séville / Andalousie (ES)", FrostDate(2, 15)),
        // Italie (it)
        InternationalFrostRegion("IT-MIL", "IT", "Milan / Plaine du Pô (IT)", FrostDate(4, 5)),
        InternationalFrostRegion("IT-ROM", "IT", "Rome / Latium (IT)", FrostDate(3, 15)),
        InternationalFrostRegion("IT-NAP", "IT", "Naples / Campanie (IT)", FrostDate(3, 1)),
    )

    fun search(query: String): List<InternationalFrostRegion> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return ALL
        return ALL.filter {
            it.label.lowercase().contains(q) || it.countryCode.lowercase().contains(q)
        }
    }
}
