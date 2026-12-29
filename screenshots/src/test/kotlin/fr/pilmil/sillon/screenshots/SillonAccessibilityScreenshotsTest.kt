package fr.pilmil.sillon.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test
import java.util.Locale

/**
 * Variantes d'accessibilité en allemand (libellés longs) à grande police (fontScale = 2.0).
 */
class SillonAccessibilityScreenshotsTest {
    init {
        Locale.setDefault(Locale.GERMAN)
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "de", fontScale = 2f),
        theme = "android:Theme.Material.Light.NoActionBar",
        maxPercentDifference = 0.2,
    )

    private fun snap(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        AndroidContextHolder.install(paparazzi.context)
        paparazzi.snapshot(name) { content() }
    }

    @Test fun dashboard_de_2x() = snap("dashboard_de_2x") { SillonScreenshotFixtures.DashboardSnapshot(false) }

    @Test fun catalog_de_2x() = snap("catalog_de_2x") { SillonScreenshotFixtures.CatalogSnapshot(false) }

    @Test fun garden_flat_de_2x() = snap("garden_flat_de_2x") { SillonScreenshotFixtures.GardenFlatSnapshot(false) }

    @Test fun placement_advisor_de_2x() = snap("placement_advisor_de_2x") { SillonScreenshotFixtures.PlacementAdvisorSnapshot(false) }

    @Test fun seedling_guide_de_2x() = snap("seedling_guide_de_2x") { SillonScreenshotFixtures.SeedlingGuideSnapshot(false) }

    @Test fun custom_frost_de_2x() = snap("custom_frost_de_2x") { SillonScreenshotFixtures.CustomFrostSnapshot(false) }

    @Test fun doctor_switcher_de_2x() = snap("doctor_switcher_de_2x") { SillonScreenshotFixtures.DoctorSwitcherSnapshot(false) }
}
