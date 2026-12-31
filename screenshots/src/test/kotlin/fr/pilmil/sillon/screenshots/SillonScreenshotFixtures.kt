package fr.pilmil.sillon.screenshots

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.engine.DashboardPlanner
import fr.pilmil.sillon.engine.FrostEngine
import fr.pilmil.sillon.model.BotanicalFamily
import fr.pilmil.sillon.model.CotyledonShape
import fr.pilmil.sillon.model.CropHistoryEntry
import fr.pilmil.sillon.model.DiagnosticJournalEntry
import fr.pilmil.sillon.model.FrostDate
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.JournalStatus
import fr.pilmil.sillon.model.LocalWeather
import fr.pilmil.sillon.model.Parcel
import fr.pilmil.sillon.model.ParcelSlot
import fr.pilmil.sillon.model.ParcelType
import fr.pilmil.sillon.ui.catalog.CatalogScreen
import fr.pilmil.sillon.ui.dashboard.DashboardScreen
import fr.pilmil.sillon.ui.dashboard.ForecastHorizon
import fr.pilmil.sillon.ui.doctor.DoctorModeSwitcher
import fr.pilmil.sillon.ui.doctor.SeedlingGuidePanel
import fr.pilmil.sillon.ui.doctor.VisionBridgeUnavailableCard
import fr.pilmil.sillon.ui.garden.GardenScreen
import fr.pilmil.sillon.ui.garden.GardenViewMode
import fr.pilmil.sillon.ui.garden.LivePlacementAdvisorContent
import fr.pilmil.sillon.ui.garden.SkyClock
import fr.pilmil.sillon.ui.onboarding.CustomFrostPanel
import fr.pilmil.sillon.ui.theme.SillonTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn

/**
 * Initialise le fournisseur interne AndroidContextProvider utilisé par Compose Resources
 * lors du rendu hors appareil sous Paparazzi.
 */
internal object AndroidContextHolder {
    fun install(context: Context) {
        val provider = Class.forName("org.jetbrains.compose.resources.AndroidContextProvider")
        val companion = provider.getField("Companion").get(null)
        companion.javaClass.getMethod("setANDROID_CONTEXT", Context::class.java)
            .invoke(companion, context)
    }
}

internal object SillonScreenshotFixtures {
    val today = LocalDate(2026, 5, 10)
    val dayClock = SkyClock.fixed(today, 12, 0, utcOffsetMinutes = 120)
    val nightClock = SkyClock.fixed(today, 23, 0, utcOffsetMinutes = 120)

    private fun epoch(date: LocalDate): Long =
        date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

    val sampleGarden = Garden(
        id = "demo_garden",
        name = "Potager d'exemple",
        frostDate = FrostDate(5, 1),
        localWeather = LocalWeather.DRY_HOT,
        mulched = true,
        parcels = listOf(
            Parcel(
                id = "parcel_1",
                name = "Carré Nord",
                type = ParcelType.RAISED_BED_SQUARES,
                rows = 3,
                cols = 3,
                slots = listOf(
                    ParcelSlot(0, 0, "radis", plantedDate = epoch(LocalDate(2026, 4, 15))),
                    ParcelSlot(0, 1, "carotte", plantedDate = epoch(LocalDate(2026, 4, 20))),
                    ParcelSlot(0, 2, "poireau", plantedDate = epoch(LocalDate(2026, 4, 5))),
                    ParcelSlot(1, 0, "basilic", plantedDate = epoch(LocalDate(2026, 5, 1))),
                    ParcelSlot(1, 1, "tomate", plantedDate = epoch(LocalDate(2026, 4, 28))),
                    ParcelSlot(1, 2, "fenouil", plantedDate = epoch(LocalDate(2026, 4, 28))),
                    ParcelSlot(2, 0, "laitue", plantedDate = epoch(LocalDate(2026, 4, 10))),
                    ParcelSlot(2, 1, "haricot_nain", plantedDate = epoch(LocalDate(2026, 5, 2))),
                ),
            ),
        ),
        history = listOf(
            CropHistoryEntry("parcel_1", 2, 2, 2025, BotanicalFamily.FABACEAE, "pois"),
        ),
        diagnosticJournal = listOf(
            DiagnosticJournalEntry(
                id = "demo_entry",
                parcelId = "parcel_1",
                row = 1,
                col = 1,
                vegetableId = "tomate",
                diseaseId = "mildiou",
                noticedOn = LocalDate(2026, 5, 1),
                status = JournalStatus.OPEN,
            ),
        ),
    )

    @Composable
    fun DashboardSnapshot(darkTheme: Boolean) {
        val engine = FrostEngine()
        val horizons = listOf(
            ForecastHorizon("Aujourd'hui", "10 mai", DashboardPlanner.plan(sampleGarden, today, engine)),
        )
        SillonTheme(darkTheme = darkTheme) {
            DashboardScreen(
                horizons = horizons,
                placeLabel = "Loiret (45)",
                tip = null,
                showIntroHints = false,
                garden = sampleGarden,
                today = today,
            )
        }
    }

    @Composable
    fun GardenFlatSnapshot(darkTheme: Boolean) {
        SillonTheme(darkTheme = darkTheme) {
            GardenScreen(
                garden = sampleGarden,
                vegetables = VegetableCatalog.ALL_VEGETABLES,
                onUpdateSlot = { _, _, _, _ -> },
                onAddParcel = { _, _, _, _ -> },
                onDeleteParcel = {},
                today = today,
                initialPerspective = false,
                viewMode = GardenViewMode.FLAT,
                skyClock = if (darkTheme) nightClock else dayClock,
            )
        }
    }

    @Composable
    fun GardenPerspectiveSnapshot(darkTheme: Boolean) {
        SillonTheme(darkTheme = darkTheme) {
            GardenScreen(
                garden = sampleGarden,
                vegetables = VegetableCatalog.ALL_VEGETABLES,
                onUpdateSlot = { _, _, _, _ -> },
                onAddParcel = { _, _, _, _ -> },
                onDeleteParcel = {},
                today = today,
                initialPerspective = true,
                viewMode = GardenViewMode.PERSPECTIVE,
                skyClock = if (darkTheme) nightClock else dayClock,
            )
        }
    }

    @Composable
    fun CatalogSnapshot(darkTheme: Boolean) {
        SillonTheme(darkTheme = darkTheme) {
            CatalogScreen(vegetables = VegetableCatalog.ALL_VEGETABLES.take(12))
        }
    }

    @Composable
    fun PlacementAdvisorSnapshot(darkTheme: Boolean) {
        SillonTheme(darkTheme = darkTheme) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            ) {
                LivePlacementAdvisorContent(
                    garden = sampleGarden,
                    today = today,
                    initialRow = 2,
                    initialCol = 2,
                    initialCandidateId = "tomate",
                    onPlaceVegetable = { _, _, _, _ -> true },
                )
            }
        }
    }

    @Composable
    fun SeedlingGuideSnapshot(darkTheme: Boolean) {
        SillonTheme(darkTheme = darkTheme) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                SeedlingGuidePanel(initialCotyledon = CotyledonShape.LINEAR, maxDisplayed = 4)
            }
        }
    }

    @Composable
    fun CustomFrostSnapshot(darkTheme: Boolean) {
        SillonTheme(darkTheme = darkTheme) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                CustomFrostPanel(
                    month = 4,
                    day = 24,
                    selectedZoneCode = "7a",
                    onMonthChange = {},
                    onDayChange = {},
                    onSelectZone = {},
                )
            }
        }
    }

    @Composable
    fun DoctorSwitcherSnapshot(darkTheme: Boolean) {
        SillonTheme(darkTheme = darkTheme) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp),
            ) {
                DoctorModeSwitcher(
                    diseaseContent = { VisionBridgeUnavailableCard(onOpenKey = {}) },
                )
            }
        }
    }

    @Composable
    fun VisionUnavailableSnapshot(darkTheme: Boolean) {
        SillonTheme(darkTheme = darkTheme) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp),
            ) {
                VisionBridgeUnavailableCard(onOpenKey = {})
            }
        }
    }
}
