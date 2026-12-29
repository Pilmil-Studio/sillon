package fr.pilmil.sillon.data

import fr.pilmil.sillon.model.FrostDate
import kotlin.math.abs

/**
 * Repère hors-ligne de zone de rusticité USDA/Europe pour la saisie de la date de dernière gelée
 * hors de France. Chaque date reste une médiane indicative, ajustable librement au jour près.
 */
data class HardinessZone(
    val code: String,
    val winterMinRange: String,
    val medianLastFrost: FrostDate,
    val referenceRegions: Map<SupportedLocale, String>,
) {
    fun localizedRegions(languageCode: String = currentLanguageCode()): String {
        val locale = resolveSupportedLocale(languageCode)
        return referenceRegions[locale] ?: referenceRegions[SupportedLocale.EN].orEmpty()
    }
}

object HardinessZoneCatalog {
    val ALL: List<HardinessZone> = listOf(
        HardinessZone(
            code = "4a",
            winterMinRange = "-34…-31 °C",
            medianLastFrost = FrostDate(5, 28),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Québec nord, Scandinavie intérieure, Alpes hautes",
                SupportedLocale.EN to "Northern Quebec, inland Scandinavia, high Alps",
                SupportedLocale.DE to "Nord-Québec, inneres Skandinavien, Hochalpen",
                SupportedLocale.ES to "Norte de Quebec, Escandinavia interior, altos Alpes",
                SupportedLocale.IT to "Quebec settentrionale, Scandinavia interna, alte Alpi",
                SupportedLocale.NL to "Noord-Quebec, binnenland Scandinavië, hoge Alpen",
            ),
        ),
        HardinessZone(
            code = "4b",
            winterMinRange = "-31…-29 °C",
            medianLastFrost = FrostDate(5, 22),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Montréal nord, Helsinki, Alpes d’altitude",
                SupportedLocale.EN to "North of Montreal, Helsinki, high Alpine valleys",
                SupportedLocale.DE to "Nördlich von Montreal, Helsinki, hohe Alpentäler",
                SupportedLocale.ES to "Norte de Montreal, Helsinki, valles alpinos altos",
                SupportedLocale.IT to "Nord di Montreal, Helsinki, alte valli alpine",
                SupportedLocale.NL to "Ten noorden van Montreal, Helsinki, hoge Alpendalen",
            ),
        ),
        HardinessZone(
            code = "5a",
            winterMinRange = "-29…-26 °C",
            medianLastFrost = FrostDate(5, 16),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Montréal, Ottawa, Stockholm nord",
                SupportedLocale.EN to "Montreal, Ottawa, northern Stockholm",
                SupportedLocale.DE to "Montreal, Ottawa, nördliches Stockholm",
                SupportedLocale.ES to "Montreal, Ottawa, norte de Estocolmo",
                SupportedLocale.IT to "Montreal, Ottawa, Stoccolma settentrionale",
                SupportedLocale.NL to "Montreal, Ottawa, noordelijk Stockholm",
            ),
        ),
        HardinessZone(
            code = "5b",
            winterMinRange = "-26…-23 °C",
            medianLastFrost = FrostDate(5, 12),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Toronto nord, Munich est, Innsbruck",
                SupportedLocale.EN to "North of Toronto, eastern Bavaria, Innsbruck",
                SupportedLocale.DE to "Nördlich von Toronto, Ostbayern, Innsbruck",
                SupportedLocale.ES to "Norte de Toronto, Baviera oriental, Innsbruck",
                SupportedLocale.IT to "Nord di Toronto, Baviera orientale, Innsbruck",
                SupportedLocale.NL to "Ten noorden van Toronto, oostelijk Beieren, Innsbruck",
            ),
        ),
        HardinessZone(
            code = "6a",
            winterMinRange = "-23…-20 °C",
            medianLastFrost = FrostDate(5, 6),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Bavière, Prague, Vienne nord, Boston ouest",
                SupportedLocale.EN to "Bavaria, Prague, northern Vienna, western Boston",
                SupportedLocale.DE to "Bayern, Prag, nördliches Wien, westliches Boston",
                SupportedLocale.ES to "Baviera, Praga, norte de Viena, oeste de Boston",
                SupportedLocale.IT to "Baviera, Praga, nord di Vienna, ovest di Boston",
                SupportedLocale.NL to "Beieren, Praag, noordelijk Wenen, westelijk Boston",
            ),
        ),
        HardinessZone(
            code = "6b",
            winterMinRange = "-20…-18 °C",
            medianLastFrost = FrostDate(4, 30),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Berlin est, Zurich, Ardennes belges, New York nord",
                SupportedLocale.EN to "Eastern Berlin, Zurich, Belgian Ardennes, upstate NY",
                SupportedLocale.DE to "Ost-Berlin, Zürich, belgische Ardennen, Upstate NY",
                SupportedLocale.ES to "Berlín este, Zúrich, Ardenas belgas, norte de NY",
                SupportedLocale.IT to "Berlino est, Zurigo, Ardenne belghe, nord di NY",
                SupportedLocale.NL to "Oost-Berlijn, Zürich, Belgische Ardennen, noordelijk NY",
            ),
        ),
        HardinessZone(
            code = "7a",
            winterMinRange = "-18…-15 °C",
            medianLastFrost = FrostDate(4, 24),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Berlin, Vienne, Écosse intérieure, New York",
                SupportedLocale.EN to "Berlin, Vienna, inland Scotland, New York City",
                SupportedLocale.DE to "Berlin, Wien, inneres Schottland, New York",
                SupportedLocale.ES to "Berlín, Viena, Escocia interior, Nueva York",
                SupportedLocale.IT to "Berlino, Vienna, Scozia interna, New York",
                SupportedLocale.NL to "Berlijn, Wenen, binnenland Schotland, New York",
            ),
        ),
        HardinessZone(
            code = "7b",
            winterMinRange = "-15…-12 °C",
            medianLastFrost = FrostDate(4, 18),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Hambourg, Genève, Milan nord, Madrid plateau",
                SupportedLocale.EN to "Hamburg, Geneva, northern Milan, Madrid plateau",
                SupportedLocale.DE to "Hamburg, Genf, nördliches Mailand, Madrid-Hochland",
                SupportedLocale.ES to "Hamburgo, Ginebra, norte de Milán, meseta de Madrid",
                SupportedLocale.IT to "Amburgo, Ginevra, nord di Milano, altopiano di Madrid",
                SupportedLocale.NL to "Hamburg, Genève, noordelijk Milaan, hoogvlakte Madrid",
            ),
        ),
        HardinessZone(
            code = "8a",
            winterMinRange = "-12…-9 °C",
            medianLastFrost = FrostDate(4, 10),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Bruxelles, Utrecht, Cologne, Milan, Édimbourg",
                SupportedLocale.EN to "Brussels, Utrecht, Cologne, Milan, Edinburgh",
                SupportedLocale.DE to "Brüssel, Utrecht, Köln, Mailand, Edinburgh",
                SupportedLocale.ES to "Bruselas, Utrecht, Colonia, Milán, Edimburgo",
                SupportedLocale.IT to "Bruxelles, Utrecht, Colonia, Milano, Edimburgo",
                SupportedLocale.NL to "Brussel, Utrecht, Keulen, Milaan, Edinburgh",
            ),
        ),
        HardinessZone(
            code = "8b",
            winterMinRange = "-9…-7 °C",
            medianLastFrost = FrostDate(4, 2),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Amsterdam, Londres, Dublin, Seattle, Turin",
                SupportedLocale.EN to "Amsterdam, London, Dublin, Seattle, Turin",
                SupportedLocale.DE to "Amsterdam, London, Dublin, Seattle, Turin",
                SupportedLocale.ES to "Ámsterdam, Londres, Dublín, Seattle, Turín",
                SupportedLocale.IT to "Amsterdam, Londra, Dublino, Seattle, Torino",
                SupportedLocale.NL to "Amsterdam, Londen, Dublin, Seattle, Turijn",
            ),
        ),
        HardinessZone(
            code = "9a",
            winterMinRange = "-7…-4 °C",
            medianLastFrost = FrostDate(3, 20),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Barcelone, Rome, Florence, Bilbao, Portland",
                SupportedLocale.EN to "Barcelona, Rome, Florence, Bilbao, Portland",
                SupportedLocale.DE to "Barcelona, Rom, Florenz, Bilbao, Portland",
                SupportedLocale.ES to "Barcelona, Roma, Florencia, Bilbao, Portland",
                SupportedLocale.IT to "Barcellona, Roma, Firenze, Bilbao, Portland",
                SupportedLocale.NL to "Barcelona, Rome, Florence, Bilbao, Portland",
            ),
        ),
        HardinessZone(
            code = "9b",
            winterMinRange = "-4…-1 °C",
            medianLastFrost = FrostDate(3, 6),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Naples, Séville, Lisbonne intérieur, Cornouailles",
                SupportedLocale.EN to "Naples, Seville, inland Lisbon, Cornwall",
                SupportedLocale.DE to "Neapel, Sevilla, inneres Lissabon, Cornwall",
                SupportedLocale.ES to "Nápoles, Sevilla, interior de Lisboa, Cornualles",
                SupportedLocale.IT to "Napoli, Siviglia, entroterra di Lisbona, Cornovaglia",
                SupportedLocale.NL to "Napels, Sevilla, binnenland Lissabon, Cornwall",
            ),
        ),
        HardinessZone(
            code = "10a",
            winterMinRange = "-1…+2 °C",
            medianLastFrost = FrostDate(2, 15),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Lisbonne côte, Valence, Palerme, San Francisco",
                SupportedLocale.EN to "Coastal Lisbon, Valencia, Palermo, San Francisco",
                SupportedLocale.DE to "Küste Lissabon, Valencia, Palermo, San Francisco",
                SupportedLocale.ES to "Costa de Lisboa, Valencia, Palermo, San Francisco",
                SupportedLocale.IT to "Costa di Lisbona, Valencia, Palermo, San Francisco",
                SupportedLocale.NL to "Kust Lissabon, Valencia, Palermo, San Francisco",
            ),
        ),
        HardinessZone(
            code = "10b",
            winterMinRange = "+2…+4 °C",
            medianLastFrost = FrostDate(1, 25),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Algarve, Malaga, sud de la Sicile, Los Angeles",
                SupportedLocale.EN to "Algarve, Malaga, southern Sicily, Los Angeles",
                SupportedLocale.DE to "Algarve, Málaga, Südsizilien, Los Angeles",
                SupportedLocale.ES to "Algarve, Málaga, sur de Sicilia, Los Ángeles",
                SupportedLocale.IT to "Algarve, Malaga, Sicilia meridionale, Los Angeles",
                SupportedLocale.NL to "Algarve, Málaga, zuidelijk Sicilië, Los Angeles",
            ),
        ),
        HardinessZone(
            code = "11a",
            winterMinRange = "+4…+7 °C",
            medianLastFrost = FrostDate(1, 10),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Canaries, Madère, zones côtières hors gel",
                SupportedLocale.EN to "Canary Islands, Madeira, frost-free coastal zones",
                SupportedLocale.DE to "Kanaren, Madeira, frostfreie Küstenlagen",
                SupportedLocale.ES to "Canarias, Madeira, zonas costeras sin heladas",
                SupportedLocale.IT to "Canarie, Madeira, zone costiere senza gelo",
                SupportedLocale.NL to "Canarische Eilanden, Madeira, vorstvrije kusten",
            ),
        ),
    )

    fun byCode(code: String): HardinessZone? =
        ALL.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }

    /** Retourne la zone dont la médiane indicative de dernière gelée est la plus proche de [frostDate]. */
    fun estimateZoneForFrostDate(frostDate: FrostDate): HardinessZone {
        val targetDay = frostDate.approximateDayOfYear()
        return ALL.minByOrNull { abs(it.medianLastFrost.approximateDayOfYear() - targetDay) } ?: ALL[8]
    }

    private fun FrostDate.approximateDayOfYear(): Int {
        val daysBeforeMonth = intArrayOf(0, 31, 60, 91, 121, 152, 182, 213, 244, 274, 305, 335)
        return daysBeforeMonth[(month - 1).coerceIn(0, 11)] + day.coerceIn(1, 31)
    }
}
