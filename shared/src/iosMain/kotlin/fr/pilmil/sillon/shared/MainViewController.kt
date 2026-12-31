package fr.pilmil.sillon.shared

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.ComposeUIViewController
import fr.pilmil.sillon.data.GardenSyncBridge
import fr.pilmil.sillon.ui.SillonApp
import fr.pilmil.sillon.ui.doctor.DoctorModeSwitcher
import fr.pilmil.sillon.ui.doctor.VisionBridgeUnavailableCard
import fr.pilmil.sillon.ui.theme.SillonTheme
import kotlinx.coroutines.flow.MutableStateFlow
import platform.UIKit.UIViewController

private val notificationEntry = MutableStateFlow<String?>(null)

fun openFollowUp(entryId: String) {
    notificationEntry.value = entryId
}

/** Point d'entrée iOS complet de Sillon (UI, persistance locale, rappels et pont vision hors-ligne). */
fun MainViewController(): UIViewController = ComposeUIViewController {
    val entryId by notificationEntry.collectAsState()
    val syncedGarden by GardenSyncBridge.externalUpdates.collectAsState()
    val visionStatus = IosVisionBridgeRegistry.current.status()

    SillonTheme(darkTheme = isSystemInDarkTheme()) {
        SillonApp(
            externalGarden = syncedGarden,
            onGardenReplaced = { GardenSyncBridge.clear() },
            photoDiagnosisContent = { _, onOpenKey, _ ->
                DoctorModeSwitcher(
                    diseaseContent = {
                        if (!visionStatus.available) {
                            VisionBridgeUnavailableCard(onOpenKey = onOpenKey)
                        }
                    },
                )
            },
            onApplyReminders = { enabled, _ ->
                IosSowingReminders.setEnabled(enabled) {}
            },
            onSyncFollowUps = IosFollowUpReminders::sync,
            followUpEntryId = entryId,
            onFollowUpOpened = { notificationEntry.compareAndSet(it, null) },
        )
    }
}
