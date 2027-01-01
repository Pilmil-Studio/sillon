package fr.pilmil.sillon.engine

import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.GrowingEnvironment
import fr.pilmil.sillon.model.LocalWeather
import fr.pilmil.sillon.model.Vegetable
import fr.pilmil.sillon.model.daysBetween
import fr.pilmil.sillon.model.epochMillisToLocalDate
import fr.pilmil.sillon.model.minusDays
import fr.pilmil.sillon.model.plusDays
import kotlinx.datetime.LocalDate

enum class WeeklyActionCategory {
    SOW_INDOORS,
    SOW_OUTDOORS,
    TRANSPLANT,
    MAINTENANCE,
    HARVEST,
}

enum class WeeklyActionPriority {
    HIGH,
    NORMAL,
    LOW,
}

enum class WeeklyDetailKind {
    SOW_INDOORS,
    SOW_OUTDOORS,
    TRANSPLANT,
    HARVEST_SLOT,
    HARVEST_SEASON,
    THIN_SEEDLINGS,
    SUPPORT_OR_EARTH_UP,
    CHECK_MOISTURE_DRY,
    CHECK_DRAINAGE_RAIN,
    FOLLOWUP_DIAGNOSIS,
}

data class WeeklyActionItem(
    val id: String,
    val category: WeeklyActionCategory,
    val priority: WeeklyActionPriority,
    val vegetableId: String? = null,
    val parcelId: String? = null,
    val parcelName: String? = null,
    val row: Int? = null,
    val col: Int? = null,
    val detailKind: WeeklyDetailKind,
    val detailValue: Int? = null,
    val dueDate: LocalDate,
    val done: Boolean = false,
)

data class WeeklyActionPlan(
    val weekKey: String,
    val weekStart: LocalDate,
    val weekEnd: LocalDate,
    val items: List<WeeklyActionItem>,
) {
    val totalCount: Int get() = items.size
    val completedCount: Int get() = items.count { it.done }
    val completionFraction: Float
        get() = if (items.isEmpty()) 0f else completedCount.toFloat() / items.size.toFloat()
}

/**
 * Génère hors-ligne un plan d'actions hebdomadaire (lundi–dimanche) à partir des plantations
 * du jardin, de la météo saisie, du journal sanitaire et de la date de dernière gelée.
 * Aucun minuteur rigide d'arrosage : seules des vérifications tactiles contextuelles sont proposées.
 */
object WeeklyActionPlanner {
    private const val MAX_CATALOG_ITEMS_PER_CATEGORY = 4
    private const val MAX_MAINTENANCE_PER_KIND = 4
    private const val MAX_HARVEST_ITEMS = 8
    private val SUPPORT_OR_EARTH_UP_IDS = setOf(
        "tomate",
        "tomate_cerise",
        "haricot_rames",
        "pois",
        "concombre",
        "pomme_de_terre",
        "poireau",
        "celeri_branche",
    )

    fun weekBounds(date: LocalDate): Pair<LocalDate, LocalDate> {
        val offset = date.dayOfWeek.ordinal.toLong() // 0 = lundi .. 6 = dimanche
        val start = date.minusDays(offset)
        val end = start.plusDays(6)
        return start to end
    }

    /** Clé déterministe « YYYY-Www » ancrée sur le lundi de la semaine. */
    fun weekKey(date: LocalDate): String {
        val (monday, _) = weekBounds(date)
        val weekNum = ((monday.dayOfYear - 1) / 7) + 1
        return "${monday.year}-W${weekNum.toString().padStart(2, '0')}"
    }

    fun plan(
        garden: Garden,
        today: LocalDate,
        frostEngine: FrostEngine = FrostEngine(),
        vegetables: List<Vegetable> = VegetableCatalog.ALL_VEGETABLES,
        completedIds: Set<String> = emptySet(),
    ): WeeklyActionPlan {
        val (weekStart, weekEnd) = weekBounds(today)
        val key = weekKey(today)
        val catalogById = vegetables.associateBy { it.id }
        val activeCropIds = garden.parcels.flatMap { it.slots }.mapNotNull { it.vegetableId }.toSet()
        val seedCropIds = garden.seedLots.map { it.vegetableId }.toSet()
        val parcelNames = garden.parcels.associate { it.id to it.name }
        val items = mutableListOf<WeeklyActionItem>()

        // 1. Suivis sanitaires dus cette semaine.
        DiagnosticJournal.due(garden, weekEnd).forEach { entry ->
            val veg = VegetableCatalog.getById(entry.vegetableId)
            val actionId = "followup:$key:${entry.id}"
            items += WeeklyActionItem(
                id = actionId,
                category = WeeklyActionCategory.MAINTENANCE,
                priority = WeeklyActionPriority.HIGH,
                vegetableId = veg?.id,
                parcelId = entry.parcelId,
                parcelName = parcelNames[entry.parcelId],
                row = entry.row,
                col = entry.col,
                detailKind = WeeklyDetailKind.FOLLOWUP_DIAGNOSIS,
                dueDate = entry.followUpOn ?: today,
                done = actionId in completedIds,
            )
        }

        // 2. Récoltes actives dans les parcelles plantées (bornées pour rester lisibles).
        frostEngine.getGardenHarvestTasks(garden, today, catalogById)
            .sortedBy { it.daysRemainingInHarvest }
            .take(MAX_HARVEST_ITEMS)
            .forEach { task ->
                val actionId = "harvest-slot:$key:${task.parcelId}:${task.row}:${task.col}:${task.vegetable.id}"
                items += WeeklyActionItem(
                    id = actionId,
                    category = WeeklyActionCategory.HARVEST,
                    priority = if (task.daysRemainingInHarvest <= 5) WeeklyActionPriority.HIGH else WeeklyActionPriority.NORMAL,
                    vegetableId = task.vegetable.id,
                    parcelId = task.parcelId,
                    parcelName = task.parcelName,
                    row = task.row,
                    col = task.col,
                    detailKind = WeeklyDetailKind.HARVEST_SLOT,
                    detailValue = task.daysRemainingInHarvest.coerceAtLeast(0).toInt(),
                    dueDate = today,
                    done = actionId in completedIds,
                )
            }

        // 3. Entretiens ciblés déduits des cases plantées (éclaircissage, tuteurage/buttage).
        var thinCount = 0
        var supportCount = 0
        for (parcel in garden.parcels) {
            for (slot in parcel.slots) {
                val vegId = slot.vegetableId ?: continue
                val veg = catalogById[vegId] ?: continue
                val plantedMillis = slot.plantedDate ?: continue
                val daysSince = daysBetween(epochMillisToLocalDate(plantedMillis), today).toInt()
                val growth = GrowthEngine.growth(daysSince, veg.daysToHarvest, veg.harvestDurationWeeks)

                if (thinCount < MAX_MAINTENANCE_PER_KIND && veg.squareFootDensity >= 4 && growth.stage == GrowthStage.YOUNG) {
                    val actionId = "thin:$key:${parcel.id}:${slot.row}:${slot.col}:$vegId"
                    items += WeeklyActionItem(
                        id = actionId,
                        category = WeeklyActionCategory.MAINTENANCE,
                        priority = WeeklyActionPriority.NORMAL,
                        vegetableId = veg.id,
                        parcelId = parcel.id,
                        parcelName = parcel.name,
                        row = slot.row,
                        col = slot.col,
                        detailKind = WeeklyDetailKind.THIN_SEEDLINGS,
                        dueDate = today,
                        done = actionId in completedIds,
                    )
                    thinCount++
                }

                if (supportCount < MAX_MAINTENANCE_PER_KIND && veg.id in SUPPORT_OR_EARTH_UP_IDS && growth.stage == GrowthStage.GROWING) {
                    val actionId = "support:$key:${parcel.id}:${slot.row}:${slot.col}:$vegId"
                    items += WeeklyActionItem(
                        id = actionId,
                        category = WeeklyActionCategory.MAINTENANCE,
                        priority = WeeklyActionPriority.NORMAL,
                        vegetableId = veg.id,
                        parcelId = parcel.id,
                        parcelName = parcel.name,
                        row = slot.row,
                        col = slot.col,
                        detailKind = WeeklyDetailKind.SUPPORT_OR_EARTH_UP,
                        dueDate = today,
                        done = actionId in completedIds,
                    )
                    supportCount++
                }
            }
        }

        // 4. Contrôle d'humidité / drainage selon météo saisie (jamais un minuteur fixe).
        if (garden.parcels.any { p -> p.slots.any { it.vegetableId != null } }) {
            when (garden.localWeather) {
                LocalWeather.DRY_HOT -> {
                    val actionId = "weather-dry:$key"
                    items += WeeklyActionItem(
                        id = actionId,
                        category = WeeklyActionCategory.MAINTENANCE,
                        priority = WeeklyActionPriority.HIGH,
                        detailKind = WeeklyDetailKind.CHECK_MOISTURE_DRY,
                        dueDate = today,
                        done = actionId in completedIds,
                    )
                }
                LocalWeather.RAINY -> if (garden.environment != GrowingEnvironment.INDOOR) {
                    val actionId = "weather-rain:$key"
                    items += WeeklyActionItem(
                        id = actionId,
                        category = WeeklyActionCategory.MAINTENANCE,
                        priority = WeeklyActionPriority.NORMAL,
                        detailKind = WeeklyDetailKind.CHECK_DRAINAGE_RAIN,
                        dueDate = today,
                        done = actionId in completedIds,
                    )
                }
                LocalWeather.NORMAL, LocalWeather.HEATWAVE -> Unit
            }
        }

        // 5. Semis abri / pleine terre / repiquage / fenêtres de récolte calés sur la date de dernière gelée.
        val prioritize: (CalendarTask) -> Int = { task ->
            when (task.vegetable.id) {
                in activeCropIds -> 0
                in seedCropIds -> 1
                else -> 2
            }
        }

        val frost = DashboardPlanner.effectiveFrostDate(garden.activeFrostDate, garden.altitudeMeters, frostEngine.climate)
        val sowIndoors = if (garden.environment == GrowingEnvironment.INDOOR) {
            frostEngine.getIndoorYearRoundTasks(today, DashboardPlanner.TOLERANCE_DAYS, vegetables)
        } else {
            frostEngine.getSowIndoorsTasks(frost, today, DashboardPlanner.TOLERANCE_DAYS, vegetables)
        }
        sowIndoors.sortedWith(compareBy(prioritize, { kotlin.math.abs(it.daysUntilTarget) }))
            .take(MAX_CATALOG_ITEMS_PER_CATEGORY)
            .forEach { task ->
                val actionId = "sow-in:$key:${task.vegetable.id}"
                items += WeeklyActionItem(
                    id = actionId,
                    category = WeeklyActionCategory.SOW_INDOORS,
                    priority = if (task.vegetable.id in seedCropIds) WeeklyActionPriority.HIGH else WeeklyActionPriority.LOW,
                    vegetableId = task.vegetable.id,
                    detailKind = WeeklyDetailKind.SOW_INDOORS,
                    detailValue = task.vegetable.tempGerminationMin,
                    dueDate = task.targetDate.coerceIn(weekStart, weekEnd),
                    done = actionId in completedIds,
                )
            }

        if (garden.environment != GrowingEnvironment.INDOOR) {
            frostEngine.getSowOutdoorsTasks(frost, today, DashboardPlanner.TOLERANCE_DAYS, vegetables)
                .sortedWith(compareBy(prioritize, { kotlin.math.abs(it.daysUntilTarget) }))
                .take(MAX_CATALOG_ITEMS_PER_CATEGORY)
                .forEach { task ->
                    val actionId = "sow-out:$key:${task.vegetable.id}"
                    items += WeeklyActionItem(
                        id = actionId,
                        category = WeeklyActionCategory.SOW_OUTDOORS,
                        priority = if (task.vegetable.id in seedCropIds) WeeklyActionPriority.HIGH else WeeklyActionPriority.NORMAL,
                        vegetableId = task.vegetable.id,
                        detailKind = WeeklyDetailKind.SOW_OUTDOORS,
                        detailValue = task.vegetable.spacingInRowCm,
                        dueDate = task.targetDate.coerceIn(weekStart, weekEnd),
                        done = actionId in completedIds,
                    )
                }

            frostEngine.getTransplantTasks(frost, today, DashboardPlanner.TOLERANCE_DAYS, vegetables)
                .sortedWith(compareBy(prioritize, { kotlin.math.abs(it.daysUntilTarget) }))
                .take(MAX_CATALOG_ITEMS_PER_CATEGORY)
                .forEach { task ->
                    val actionId = "transplant:$key:${task.vegetable.id}"
                    items += WeeklyActionItem(
                        id = actionId,
                        category = WeeklyActionCategory.TRANSPLANT,
                        priority = WeeklyActionPriority.NORMAL,
                        vegetableId = task.vegetable.id,
                        detailKind = WeeklyDetailKind.TRANSPLANT,
                        detailValue = task.vegetable.squareFootDensity,
                        dueDate = task.targetDate.coerceIn(weekStart, weekEnd),
                        done = actionId in completedIds,
                    )
                }

            // Si aucune récolte plantée n'est active, signaler les fenêtres de récolte de saison.
            if (items.none { it.category == WeeklyActionCategory.HARVEST }) {
                frostEngine.getEstimatedCatalogHarvestTasks(frost, today, vegetables)
                    .sortedWith(compareBy(prioritize, { it.vegetable.id }))
                    .take(2)
                    .forEach { task ->
                        val actionId = "harvest-season:$key:${task.vegetable.id}"
                        items += WeeklyActionItem(
                            id = actionId,
                            category = WeeklyActionCategory.HARVEST,
                            priority = WeeklyActionPriority.LOW,
                            vegetableId = task.vegetable.id,
                            detailKind = WeeklyDetailKind.HARVEST_SEASON,
                            dueDate = today,
                            done = actionId in completedIds,
                        )
                    }
            }
        }

        val sorted = items.sortedWith(
            compareBy<WeeklyActionItem> { it.done }
                .thenBy { it.priority.ordinal }
                .thenBy { it.category.ordinal }
                .thenBy { it.dueDate },
        )

        return WeeklyActionPlan(
            weekKey = key,
            weekStart = weekStart,
            weekEnd = weekEnd,
            items = sorted,
        )
    }

    private fun LocalDate.coerceIn(start: LocalDate, end: LocalDate): LocalDate = when {
        this < start -> start
        this > end -> end
        else -> this
    }
}
