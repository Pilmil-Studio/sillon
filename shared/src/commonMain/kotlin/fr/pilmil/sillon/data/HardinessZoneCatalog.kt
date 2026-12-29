package fr.pilmil.sillon.data

import fr.pilmil.sillon.model.FrostDate

/**
 * Repères climatologiques régionaux indicatifs hors de France, fondés sur les ordres de grandeur
 * des cartes de rusticité USDA (2023) et européennes (températures minimales hivernales moyennes).
 * Les dates de dernière gelée sont des repères approximatifs à ajuster selon le service météo local
 * ou les observations du jardinier ; aucune garantie n'est fournie contre une gelée tardive.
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
                SupportedLocale.FR to "Québec nord, Laponie finlandaise, Alpes hautes",
                SupportedLocale.EN to "Northern Quebec, Finnish Lapland, high Alps",
                SupportedLocale.DE to "Nord-Québec, finnisches Lappland, Hochalpen",
                SupportedLocale.ES to "Norte de Quebec, Laponia finlandesa, altos Alpes",
                SupportedLocale.IT to "Quebec settentrionale, Lapponia finlandese, alte Alpi",
                SupportedLocale.NL to "Noord-Quebec, Fins Lapland, hoge Alpen",
            ),
        ),
        HardinessZone(
            code = "4b",
            winterMinRange = "-31…-29 °C",
            medianLastFrost = FrostDate(5, 22),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Saguenay, Oulu, hautes vallées alpines",
                SupportedLocale.EN to "Saguenay, Oulu, high Alpine valleys",
                SupportedLocale.DE to "Saguenay, Oulu, hohe Alpentäler",
                SupportedLocale.ES to "Saguenay, Oulu, valles alpinos altos",
                SupportedLocale.IT to "Saguenay, Oulu, alte valli alpine",
                SupportedLocale.NL to "Saguenay, Oulu, hoge Alpendalen",
            ),
        ),
        HardinessZone(
            code = "5a",
            winterMinRange = "-29…-26 °C",
            medianLastFrost = FrostDate(5, 16),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Montréal, Tampere, vallées alpines intérieures",
                SupportedLocale.EN to "Montreal, Tampere, inland Alpine valleys",
                SupportedLocale.DE to "Montreal, Tampere, innere Alpentäler",
                SupportedLocale.ES to "Montreal, Tampere, valles alpinos interiores",
                SupportedLocale.IT to "Montreal, Tampere, valli alpine interne",
                SupportedLocale.NL to "Montreal, Tampere, binnenlandse Alpendalen",
            ),
        ),
        HardinessZone(
            code = "5b",
            winterMinRange = "-26…-23 °C",
            medianLastFrost = FrostDate(5, 12),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Ottawa, Helsinki (intérieur), Innsbruck",
                SupportedLocale.EN to "Ottawa, inland Helsinki, Innsbruck",
                SupportedLocale.DE to "Ottawa, inneres Helsinki, Innsbruck",
                SupportedLocale.ES to "Ottawa, Helsinki interior, Innsbruck",
                SupportedLocale.IT to "Ottawa, entroterra di Helsinki, Innsbruck",
                SupportedLocale.NL to "Ottawa, binnenland Helsinki, Innsbruck",
            ),
        ),
        HardinessZone(
            code = "6a",
            winterMinRange = "-23…-20 °C",
            medianLastFrost = FrostDate(5, 6),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Toronto, Stockholm nord, Bavière, Prague",
                SupportedLocale.EN to "Toronto, northern Stockholm, Bavaria, Prague",
                SupportedLocale.DE to "Toronto, nördliches Stockholm, Bayern, Prag",
                SupportedLocale.ES to "Toronto, norte de Estocolmo, Baviera, Praga",
                SupportedLocale.IT to "Toronto, Stoccolma nord, Baviera, Praga",
                SupportedLocale.NL to "Toronto, noordelijk Stockholm, Beieren, Praag",
            ),
        ),
        HardinessZone(
            code = "6b",
            winterMinRange = "-20…-18 °C",
            medianLastFrost = FrostDate(4, 30),
            referenceRegions = mapOf(
                SupportedLocale.FR to "Stockholm, Berlin est, Zurich, Ardennes belges",
                SupportedLocale.EN to "Stockholm, eastern Berlin, Zurich, Belgian Ardennes",
                SupportedLocale.DE to "Stockholm, Ost-Berlin, Zürich, belgische Ardennen",
                SupportedLocale.ES to "Estocolmo, Berlín este, Zúrich, Ardenas belgas",
                SupportedLocale.IT to "Stoccolma, Berlino est, Zurigo, Ardenne belghe",
                SupportedLocale.NL to "Stockholm, Oost-Berlijn, Zürich, Belgische Ardennen",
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
}
