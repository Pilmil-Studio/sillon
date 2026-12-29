package fr.pilmil.sillon.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test
import java.util.Locale

class SillonLightScreenshotsTest {
    init {
        Locale.setDefault(Locale.FRENCH)
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "fr"),
        theme = "android:Theme.Material.Light.NoActionBar",
        maxPercentDifference = 0.2,
    )

    private fun snap(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        AndroidContextHolder.install(paparazzi.context)
        paparazzi.snapshot(name) { content() }
    }

    @Test fun dashboard_light() = snap("dashboard_light") { SillonScreenshotFixtures.DashboardSnapshot(false) }

    @Test fun garden_flat_light() = snap("garden_flat_light") { SillonScreenshotFixtures.GardenFlatSnapshot(false) }

    @Test fun garden_perspective_light() = snap("garden_perspective_light") { SillonScreenshotFixtures.GardenPerspectiveSnapshot(false) }

    @Test fun catalog_light() = snap("catalog_light") { SillonScreenshotFixtures.CatalogSnapshot(false) }

    @Test fun placement_advisor_light() = snap("placement_advisor_light") { SillonScreenshotFixtures.PlacementAdvisorSnapshot(false) }

    @Test fun seedling_guide_light() = snap("seedling_guide_light") { SillonScreenshotFixtures.SeedlingGuideSnapshot(false) }

    @Test fun doctor_switcher_light() = snap("doctor_switcher_light") { SillonScreenshotFixtures.DoctorSwitcherSnapshot(false) }

    @Test fun custom_frost_light() = snap("custom_frost_light") { SillonScreenshotFixtures.CustomFrostSnapshot(false) }

    @Test fun ios_vision_unavailable_light() = snap("ios_vision_unavailable_light") { SillonScreenshotFixtures.VisionUnavailableSnapshot(false) }
}
