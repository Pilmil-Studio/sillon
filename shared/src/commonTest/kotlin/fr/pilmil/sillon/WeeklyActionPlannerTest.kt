package fr.pilmil.sillon

import fr.pilmil.sillon.data.InMemoryWeeklyJournalStorage
import fr.pilmil.sillon.data.WeeklyActionJournalStore
import fr.pilmil.sillon.data.WeeklyJournalCodec
import fr.pilmil.sillon.engine.FrostEngine
import fr.pilmil.sillon.engine.WeeklyActionCategory
import fr.pilmil.sillon.engine.WeeklyActionPlanner
import fr.pilmil.sillon.engine.WeeklyDetailKind
import fr.pilmil.sillon.model.FrostDate
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.GrowingEnvironment
import fr.pilmil.sillon.model.LocalWeather
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.ParcelSlot
import fr.pilmil.sillon.model.ParcelType
import fr.pilmil.sillon.model.daysBetween
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WeeklyActionPlannerTest {
    private fun epochOf(date: LocalDate): Long =
        date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

    @Test
    fun weekBoundsAlwaysSpanMondayToSunday() {
        val wednesday = LocalDate(2026, 5, 6) // mercredi
        val (start, end) = WeeklyActionPlanner.weekBounds(wednesday)
        assertEquals(LocalDate(2026, 5, 4), start)
        assertEquals(LocalDate(2026, 5, 10), end)
        assertEquals(6L, daysBetween(start, end))
        assertEquals(WeeklyActionPlanner.weekKey(start), WeeklyActionPlanner.weekKey(end))
    }

    @Test
    fun springGardenGeneratesSowTransplantAndWeatherChecks() {
        val today = LocalDate(2026, 5, 15)
        val garden = Garden(
            id = "g1",
            name = "Test",
            frostDate = FrostDate(5, 15),
            localWeather = LocalWeather.DRY_HOT,
            parcels = listOf(
                Parcel(
                    id = "p1",
                    name = "Carré 1",
                    type = ParcelType.RAISED_BED_SQUARES,
                    rows = 2,
                    cols = 2,
                    slots = listOf(
                        ParcelSlot(0, 0, "carotte", plantedDate = epochOf(LocalDate(2026, 5, 1))),
                        ParcelSlot(0, 1, "tomate", plantedDate = epochOf(LocalDate(2026, 4, 1))),
                    ),
                ),
            ),
        )

        val plan = WeeklyActionPlanner.plan(garden, today, FrostEngine())
        assertTrue(plan.items.isNotEmpty())
        assertTrue(plan.items.any { it.detailKind == WeeklyDetailKind.CHECK_MOISTURE_DRY })
        assertTrue(
            plan.items.any {
                it.category == WeeklyActionCategory.SOW_OUTDOORS || it.category == WeeklyActionCategory.TRANSPLANT
            },
        )
    }

    @Test
    fun readyCropProducesActiveHarvestTask() {
        val today = LocalDate(2026, 6, 1)
        val garden = Garden(
            id = "g2",
            name = "Test",
            frostDate = FrostDate(5, 1),
            parcels = listOf(
                Parcel(
                    id = "p1",
                    name = "Carré Radis",
                    type = ParcelType.RAISED_BED_SQUARES,
                    rows = 1,
                    cols = 1,
                    slots = listOf(ParcelSlot(0, 0, "radis", plantedDate = epochOf(LocalDate(2026, 5, 5)))),
                ),
            ),
        )

        val plan = WeeklyActionPlanner.plan(garden, today, FrostEngine())
        assertTrue(plan.items.any { it.detailKind == WeeklyDetailKind.HARVEST_SLOT && it.vegetableId == "radis" })
    }

    @Test
    fun journalStoreTogglesAndPersistsSafely() {
        val store = WeeklyActionJournalStore(InMemoryWeeklyJournalStorage())
        val today = LocalDate(2026, 5, 10)
        val garden = Garden(
            id = "g3",
            name = "Intérieur",
            frostDate = FrostDate(5, 15),
            environment = GrowingEnvironment.INDOOR,
        )
        val plan = WeeklyActionPlanner.plan(garden, today, FrostEngine())
        val first = plan.items.first()

        store.toggle(first, plan.weekKey, today)
        assertEquals(setOf(first.id), store.completedIdsForWeek(plan.weekKey))

        val updatedPlan = WeeklyActionPlanner.plan(
            garden,
            today,
            FrostEngine(),
            completedIds = store.completedIdsForWeek(plan.weekKey),
        )
        assertEquals(1, updatedPlan.completedCount)
        assertTrue(updatedPlan.items.last().done)

        store.toggle(first, plan.weekKey, today)
        assertTrue(store.completedIdsForWeek(plan.weekKey).isEmpty())
        assertTrue(WeeklyJournalCodec.decode("{invalid json").isEmpty())
    }
}
