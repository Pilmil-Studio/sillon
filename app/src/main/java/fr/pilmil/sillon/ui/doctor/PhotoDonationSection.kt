package fr.pilmil.sillon.ui.doctor

import android.content.ActivityNotFoundException
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import fr.pilmil.sillon.data.DiseaseCatalog
import fr.pilmil.sillon.data.localizedName
import fr.pilmil.sillon.engine.DonationForm
import fr.pilmil.sillon.engine.DonationLicense
import fr.pilmil.sillon.engine.PhotoDonation
import fr.pilmil.sillon.model.BotanicalFamily
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.vision.PhotoClassifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import java.io.ByteArrayOutputStream
import java.time.LocalDate

/**
 * Copie de la photo sans métadonnées, redressée et réduite, gardée en mémoire tant que le résultat est affiché.
 * Rien n'est écrit sur le téléphone sans export demandé.
 */
internal fun donationPhoto(context: Context, uri: Uri): ByteArray? = runCatching {
    val source = PhotoClassifier.decode(context, uri, target = 1024)
    // Dessin sur un fond blanc en sRGB : ni transparence, ni profil colorimétrique de l'appareil d'origine.
    val flat = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
    Canvas(flat).apply {
        drawColor(Color.WHITE)
        drawBitmap(source, 0f, 0f, null)
    }
    val out = ByteArrayOutputStream()
    check(flat.compress(Bitmap.CompressFormat.JPEG, 92, out))
    PhotoDonation.stripMetadata(out.toByteArray())
}.getOrNull()

/** Option de don, fermée par défaut : diagnostic confirmé, licence et accord sont choisis par la personne. */
@Composable
internal fun PhotoDonationSection(photos: List<ByteArray>, candidates: List<String>, plantFamily: BotanicalFamily?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var open by remember { mutableStateOf(false) }
    var form by remember { mutableStateOf(DonationForm()) }
    var saved by remember { mutableStateOf<Boolean?>(null) }
    val shape = RoundedCornerShape(4.dp)

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val chosen = form
        scope.launch {
            saved = withContext(Dispatchers.IO) {
                val written = runCatching {
                    check(PhotoDonation.canExport(chosen, candidates) && photos.isNotEmpty())
                    val manifest = PhotoDonation.manifest(chosen, plantFamily, LocalDate.now().toString(), photos.size)
                    checkNotNull(context.contentResolver.openOutputStream(uri)).use {
                        PhotoDonation.writeArchive(it, photos, manifest)
                    }
                }.isSuccess
                // Pas de fichier vide ou tronqué laissé derrière.
                if (!written) runCatching { DocumentsContract.deleteDocument(context.contentResolver, uri) }
                written
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
        if (!open) {
            TextButton(onClick = { open = true }, shape = shape, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(Res.string.photo_don_open))
            }
            return@Column
        }
        Text(
            stringResource(Res.string.photo_don_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(stringResource(Res.string.photo_don_intro), style = MaterialTheme.typography.bodySmall)
        photos.forEachIndexed { index, bytes ->
            val image = remember(bytes) { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }
            if (image != null) {
                Image(
                    bitmap = image,
                    contentDescription = stringResource(Res.string.photo_don_preview, index + 1),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }
        Text(stringResource(Res.string.photo_don_check), style = MaterialTheme.typography.bodySmall)

        SectionLabel(stringResource(Res.string.photo_don_diagnosis))
        Column(Modifier.selectableGroup()) {
            candidates.forEach { id ->
                val name = if (id == PhotoDonation.HEALTHY) {
                    stringResource(Res.string.photo_don_healthy)
                } else {
                    DiseaseCatalog.getById(id)?.localizedName() ?: id
                }
                ChoiceRow(name, selected = form.diagnosis == id) {
                    form = form.copy(diagnosis = id)
                    saved = null
                }
            }
        }
        OutlinedTextField(
            value = form.crop,
            onValueChange = { form = form.copy(crop = it.take(60)) },
            label = { Text(stringResource(Res.string.photo_don_crop)) },
            singleLine = true,
            shape = shape,
            modifier = Modifier.fillMaxWidth(),
        )

        SectionLabel(stringResource(Res.string.photo_don_license))
        Column(Modifier.selectableGroup()) {
            DonationLicense.entries.forEach { license ->
                val label = when (license) {
                    DonationLicense.CC0 -> Res.string.photo_don_cc0
                    DonationLicense.CC_BY -> Res.string.photo_don_ccby
                }
                ChoiceRow(stringResource(label), selected = form.license == license) {
                    // Changer de licence annule l'accord donné pour la précédente.
                    form = form.copy(license = license, consent = false)
                    saved = null
                }
            }
        }
        if (form.license == DonationLicense.CC_BY) {
            OutlinedTextField(
                value = form.author,
                onValueChange = { form = form.copy(author = it.take(80)) },
                label = { Text(stringResource(Res.string.photo_don_author)) },
                singleLine = true,
                shape = shape,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(value = form.consent, role = Role.Checkbox) {
                    form = form.copy(consent = it)
                    saved = null
                }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = form.consent, onCheckedChange = null)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(Res.string.photo_don_consent), style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = {
                saved = null
                val diagnosis = form.diagnosis ?: return@Button
                try {
                    export.launch(PhotoDonation.fileName(diagnosis, LocalDate.now().toString()))
                } catch (_: ActivityNotFoundException) {
                    saved = false
                }
            },
            enabled = PhotoDonation.canExport(form, candidates),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = shape,
            elevation = null,
        ) {
            Text(stringResource(Res.string.photo_don_export))
        }
        saved?.let { written ->
            Text(
                stringResource(if (written) Res.string.photo_don_saved else Res.string.photo_don_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = if (written) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        TextButton(
            onClick = {
                open = false
                form = DonationForm()
                saved = null
            },
            shape = shape,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(Res.string.photo_don_close))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, letterSpacing = 0.08.em),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
