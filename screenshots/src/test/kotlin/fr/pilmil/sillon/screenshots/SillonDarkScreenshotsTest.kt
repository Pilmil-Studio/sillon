package fr.pilmil.sillon.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.NightMode
import org.junit.Rule
import org.junit.Test
import java.util.Locale

class SillonDarkScreenshotsTest {
    init {
        Locale.setDefault(Locale.FRENCH)
    }

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "fr", nightMode = NightMode.NIGHT),
        theme = "android:Theme.Material.NoActionBar",
        maxPercentDifference = 0.2,
    )

    private fun snap(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        AndroidContextHolder.install(paparazzi.context)
        paparazzi.snapshot(name) { content() }
    }

    @Test fun dashboard_dark() = snap("dashboard_dark") { SillonScreenshotFixtures.DashboardSnapshot(true) }

    @Test fun garden_flat_dark() = snap("garden_flat_dark") { SillonScreenshotFixtures.GardenFlatSnapshot(true) }

    @Test fun garden_perspective_dark() = snap("garden_perspective_dark") { SillonScreenshotFixtures.GardenPerspectiveSnapshot(true) }

    @Test fun catalog_dark() = snap("catalog_dark") { SillonScreenshotFixtures.CatalogSnapshot(true) }

    @Test fun placement_advisor_dark() = snap("placement_advisor_dark") { SillonScreenshotFixtures.PlacementAdvisorSnapshot(true) }

    @Test fun seedling_guide_dark() = snap("seedling_guide_dark") { SillonScreenshotFixtures.SeedlingGuideSnapshot(true) }

    @Test fun doctor_switcher_dark() = snap("doctor_switcher_dark") { SillonScreenshotFixtures.DoctorSwitcherSnapshot(true) }

    @Test fun custom_frost_dark() = snap("custom_frost_dark") { SillonScreenshotFixtures.CustomFrostSnapshot(true) }

    @Test fun ios_vision_unavailable_dark() = snap("ios_vision_unavailable_dark") { SillonScreenshotFixtures.VisionUnavailableSnapshot(true) }
}
