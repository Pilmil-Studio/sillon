package fr.pilmil.sillon

import android.app.AlertDialog
import android.app.KeyguardManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import fr.pilmil.sillon.backup.BackupPolicy
import fr.pilmil.sillon.backup.CloudBackupConsent
import fr.pilmil.sillon.data.GardenRepository
import fr.pilmil.sillon.data.GardenValidationException
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.reminders.FollowUpReminders
import fr.pilmil.sillon.reminders.SowingReminders
import fr.pilmil.sillon.ui.SillonApp
import fr.pilmil.sillon.ui.doctor.PhotoDiagnosisCard
import fr.pilmil.sillon.ui.theme.SillonTheme
import fr.pilmil.sillon.vision.PhotoClassifier
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.LocalDate
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {

    private lateinit var repository: GardenRepository
    private val diskExecutor = Executors.newSingleThreadExecutor()
    private val disk: CoroutineDispatcher = diskExecutor.asCoroutineDispatcher()

    private var followUpEntryId by mutableStateOf<String?>(null)

    private companion object {
        const val STATE_FOLLOW_UP = "follow_up_entry"
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        FollowUpReminders.entryToOpen(intent)?.let { followUpEntryId = it }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_FOLLOW_UP, followUpEntryId)
    }

    override fun onResume() {
        super.onResume()
        syncFollowUps()
    }

    private fun syncFollowUps() {
        lifecycleScope.launch(Dispatchers.IO) { FollowUpReminders.sync(applicationContext) }
    }

    private fun offerExactFollowUps() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || FollowUpReminders.canScheduleExact(this)) return
        AlertDialog.Builder(this)
            .setMessage(R.string.followup_exact_explanation)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.followup_exact_settings) { _, _ ->
                try {
                    startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.fromParts("package", packageName, null)))
                } catch (_: ActivityNotFoundException) {
                    // Certains appareils n’exposent pas cet écran. Le rappel reste approximatif.
                }
            }
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        diskExecutor.shutdown()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        repository = GardenRepository(this)
        followUpEntryId = if (savedInstanceState == null) {
            FollowUpReminders.entryToOpen(intent)
        } else {
            savedInstanceState.getString(STATE_FOLLOW_UP)
        }

        setContent {
            SillonTheme(darkTheme = isSystemInDarkTheme()) {
                val scope = rememberCoroutineScope()
                val cloudConsent = remember { CloudBackupConsent(noBackupFilesDir) }
                var cloudBackupOn by remember { mutableStateOf(cloudConsent.enabled) }
                val deviceSecure = remember {
                    (getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager)?.isDeviceSecure == true
                }
                val photoAvailable = remember { PhotoClassifier.isAvailable(this@MainActivity) }
                var importedGarden by remember { mutableStateOf<Garden?>(null) }
                var pendingPilmilPassphrase by remember { mutableStateOf<CharArray?>(null) }

                val exportPilmilLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("application/octet-stream")
                ) { uri ->
                    val pass = pendingPilmilPassphrase
                    pendingPilmilPassphrase = null
                    if (uri != null && pass != null) {
                        scope.launch {
                            val written = withContext(disk) {
                                try {
                                    contentResolver.openOutputStream(uri)?.use { out ->
                                        repository.exportToPilmil(out, pass)
                                    } != null
                                } catch (_: Exception) {
                                    false
                                } finally {
                                    pass.fill('\u0000')
                                }
                            }
                            Toast.makeText(
                                this@MainActivity,
                                if (written) "Coffre .pilmil exporté" else "Échec de l'export .pilmil.",
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    } else {
                        pass?.fill('\u0000')
                    }
                }

                val importPilmilLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri ->
                    val pass = pendingPilmilPassphrase
                    pendingPilmilPassphrase = null
                    if (uri != null && pass != null) {
                        scope.launch {
                            val result = withContext(disk) {
                                try {
                                    contentResolver.openInputStream(uri)?.use {
                                        repository.importFromPilmil(it, pass)
                                    } ?: Result.failure(IOException("Flux illisible"))
                                } catch (e: Exception) {
                                    Result.failure(e)
                                } finally {
                                    pass.fill('\u0000')
                                }
                            }
                            result.onSuccess { imported ->
                                importedGarden = imported
                                Toast.makeText(this@MainActivity, "Coffre .pilmil restauré", Toast.LENGTH_SHORT).show()
                            }.onFailure {
                                Toast.makeText(this@MainActivity, "Phrase secrète incorrecte ou fichier invalide.", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        pass?.fill('\u0000')
                    }
                }

                val exportJsonLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("application/json")
                ) { uri ->
                    if (uri != null) {
                        scope.launch {
                            val written = withContext(disk) {
                                try {
                                    contentResolver.openOutputStream(uri)?.use { out -> repository.exportToJson(out) } != null
                                } catch (_: Exception) {
                                    false
                                }
                            }
                            Toast.makeText(
                                this@MainActivity,
                                if (written) "Sauvegarde exportée avec succès" else "La sauvegarde n'a pas pu être écrite. Réessayez en choisissant un autre dossier.",
                                if (written) Toast.LENGTH_SHORT else Toast.LENGTH_LONG,
                            ).show()
                        }
                    }
                }

                val importJsonLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        scope.launch {
                            val result = withContext(disk) {
                                try {
                                    contentResolver.openInputStream(uri)?.use { repository.importFromJson(it) }
                                        ?: Result.failure(IOException("Flux illisible"))
                                } catch (e: Exception) {
                                    Result.failure(e)
                                }
                            }
                            result.onSuccess { imported ->
                                importedGarden = imported
                                Toast.makeText(
                                    this@MainActivity,
                                    "Potager restauré (${imported.parcels.size} parcelles). L'ancien est gardé en copie de secours.",
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }.onFailure { error ->
                                val message = (error as? GardenValidationException)?.message
                                    ?: "Le fichier n'a pas pu être importé. Réessayez ou choisissez un autre fichier."
                                Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }

                val exportCsvLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("text/csv")
                ) { uri ->
                    if (uri != null) {
                        scope.launch {
                            val written = withContext(disk) {
                                try {
                                    contentResolver.openOutputStream(uri)?.use { out -> repository.exportToCsv(out) } != null
                                } catch (_: Exception) {
                                    false
                                }
                            }
                            Toast.makeText(
                                this@MainActivity,
                                if (written) "Fichier tableur CSV exporté" else "Le fichier tableur n'a pas pu être écrit. Réessayez en choisissant un autre dossier.",
                                if (written) Toast.LENGTH_SHORT else Toast.LENGTH_LONG,
                            ).show()
                        }
                    }
                }

                SillonApp(
                    externalGarden = importedGarden,
                    onGardenReplaced = { importedGarden = null },
                    photoDiagnosisContent = if (photoAvailable) {
                        { onOpenDisease, onOpenKey, plantFamily ->
                            PhotoDiagnosisCard(onOpenDisease = onOpenDisease, onOpenKey = onOpenKey, plantFamily = plantFamily)
                        }
                    } else {
                        null
                    },
                    onApplyReminders = { enabled, _ ->
                        SowingReminders.apply(this@MainActivity, enabled)
                    },
                    onSyncFollowUps = { syncFollowUps() },
                    onFollowUpNotificationsEnabled = ::offerExactFollowUps,
                    followUpEntryId = followUpEntryId,
                    onFollowUpOpened = { if (followUpEntryId == it) followUpEntryId = null },
                    cloudBackupAvailable = BackupPolicy.settingAvailable(Build.VERSION.SDK_INT),
                    cloudBackupPossible = deviceSecure,
                    cloudBackupOn = cloudBackupOn,
                    onCloudBackupChange = { on ->
                        cloudConsent.enabled = on
                        cloudBackupOn = on
                    },
                    onExportJson = {
                        exportJsonLauncher.launch("sillon_sauvegarde_${LocalDate.now()}.json")
                    },
                    onImportJson = {
                        importJsonLauncher.launch(arrayOf("application/json", "*/*"))
                    },
                    onExportPilmil = { passphrase ->
                        pendingPilmilPassphrase = passphrase
                        exportPilmilLauncher.launch("sillon_coffre_${LocalDate.now()}.pilmil")
                    },
                    onImportPilmil = { passphrase, _ ->
                        pendingPilmilPassphrase = passphrase
                        importPilmilLauncher.launch(arrayOf("application/octet-stream", "*/*"))
                    },
                    onExportCsv = {
                        exportCsvLauncher.launch("sillon_potager_${LocalDate.now()}.csv")
                    },
                )
            }
        }
    }
}
