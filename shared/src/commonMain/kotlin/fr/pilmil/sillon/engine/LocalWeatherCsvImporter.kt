package fr.pilmil.sillon.engine

import fr.pilmil.sillon.model.LocalWeather

data class LocalWeatherCsvSummary(
    val rowCount: Int,
    val avgTempMaxC: Double,
    val minTempC: Double,
    val avgHumidityPercent: Double?,
    val frostDetected: Boolean,
    val suggestedWeather: LocalWeather,
)

/**
 * Analyseur CSV purement local (sans réseau) pour importer les relevés d'une station météo
 * domestique ou d'un enregistreur de serre/sol.
 *
 * Colonnes attendues (séparateur `,` ou `;`, en-tête tolérant la casse) :
 * `date,tmin,tmax,humidity` (la colonne `humidity` est facultative).
 */
object LocalWeatherCsvImporter {

    fun parse(csvContent: String): LocalWeatherCsvSummary? {
        val lines = csvContent.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()
        if (lines.size < 2) return null

        val sep = if (lines.first().count { it == ';' } > lines.first().count { it == ',' }) ';' else ','
        val headers = lines.first().split(sep).map { it.trim().lowercase() }
        val tMinIdx = headers.indexOfFirst { it in setOf("tmin", "temp_min", "t_min", "min") }
        val tMaxIdx = headers.indexOfFirst { it in setOf("tmax", "temp_max", "t_max", "max") }
        val humIdx = headers.indexOfFirst { it in setOf("humidity", "humidite", "rh", "hr") }
        if (tMinIdx < 0 || tMaxIdx < 0) return null

        val tMins = mutableListOf<Double>()
        val tMaxs = mutableListOf<Double>()
        val hums = mutableListOf<Double>()

        for (line in lines.drop(1)) {
            val cols = line.split(sep).map { it.trim().replace(',', '.') }
            val tMin = cols.getOrNull(tMinIdx)?.toDoubleOrNull() ?: continue
            val tMax = cols.getOrNull(tMaxIdx)?.toDoubleOrNull() ?: continue
            tMins.add(tMin)
            tMaxs.add(tMax)
            if (humIdx >= 0) {
                cols.getOrNull(humIdx)?.toDoubleOrNull()?.let { hums.add(it) }
            }
        }
        if (tMaxs.isEmpty()) return null

        val avgMax = tMaxs.average()
        val minT = tMins.min()
        val avgHum = hums.takeIf { it.isNotEmpty() }?.average()

        val suggested = when {
            avgMax >= 32.0 -> LocalWeather.HEATWAVE
            avgMax >= 26.0 && (avgHum == null || avgHum < 55.0) -> LocalWeather.DRY_HOT
            avgHum != null && avgHum >= 80.0 -> LocalWeather.RAINY
            else -> LocalWeather.NORMAL
        }

        return LocalWeatherCsvSummary(
            rowCount = tMaxs.size,
            avgTempMaxC = avgMax,
            minTempC = minT,
            avgHumidityPercent = avgHum,
            frostDetected = minT <= 0.0,
            suggestedWeather = suggested,
        )
    }
}
