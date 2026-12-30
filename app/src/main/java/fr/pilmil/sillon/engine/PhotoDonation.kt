package fr.pilmil.sillon.engine

import fr.pilmil.sillon.model.BotanicalFamily
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class DonationLicense(val spdx: String) { CC0("CC0-1.0"), CC_BY("CC-BY-4.0") }

/** Choix de la personne : rien n'est prérempli ni précoché. */
data class DonationForm(
    val diagnosis: String? = null,
    val license: DonationLicense? = null,
    val consent: Boolean = false,
    val author: String = "",
    val crop: String = "",
)

/**
 * Don de photos volontaire (specs/modele-diagnostic-ia.md § 5.3) : un fichier que la personne enregistre
 * et transmet elle-même. Ni position, ni métadonnées EXIF, ni serveur.
 */
object PhotoDonation {
    const val HEALTHY = "sain"
    private const val MANIFEST_NAME = "don.json"

    /** Diagnostics que la personne peut confirmer : uniquement ceux que l'écran a proposés. */
    fun candidates(verdict: PhotoVerdict, noSymptoms: Boolean): List<String> = when {
        noSymptoms -> listOf(HEALTHY)
        verdict is PhotoVerdict.Healthy -> listOf(HEALTHY)
        verdict is PhotoVerdict.Disease -> listOf(verdict.catalogId)
        verdict is PhotoVerdict.Unsure ->
            verdict.leads.map { it.first } + listOfNotNull(HEALTHY.takeIf { verdict.healthyPossible })
        else -> emptyList()
    }

    /** CC-BY impose de citer quelqu'un : un nom ou un pseudonyme est alors obligatoire. */
    fun canExport(form: DonationForm, candidates: List<String>): Boolean =
        form.consent &&
            form.diagnosis in candidates &&
            form.license != null &&
            (form.license != DonationLicense.CC_BY || form.author.isNotBlank())

    fun photoName(index: Int): String = "photo-${index + 1}.jpg"

    fun fileName(diagnosis: String, date: String): String = "sillon-don-$diagnosis-$date.zip"

    fun manifest(form: DonationForm, family: BotanicalFamily?, date: String, photoCount: Int): String {
        val license = requireNotNull(form.license)
        return buildJsonObject {
            put("format", "sillon-don-photo")
            put("version", 1)
            putJsonArray("photos") { repeat(photoCount) { add(photoName(it)) } }
            put("date", date)
            put("diagnostic", requireNotNull(form.diagnosis))
            put("famille", family?.name)
            put("culture", form.crop.trim().ifEmpty { null })
            put("licence", license.spdx)
            put("auteur", form.author.trim().takeIf { license == DonationLicense.CC_BY })
            put("consentement", form.consent)
        }.toString()
    }

    fun writeArchive(out: OutputStream, photos: List<ByteArray>, manifest: String) {
        ZipOutputStream(out).use { zip ->
            val entries = photos.mapIndexed { i, photo -> photoName(i) to photo } +
                (MANIFEST_NAME to manifest.toByteArray(Charsets.UTF_8))
            entries.forEach { (name, content) ->
                // Date fixe : l'archive ne porte pas l'heure de l'export.
                zip.putNextEntry(ZipEntry(name).apply { time = 315_532_800_000L })
                zip.write(content)
                zip.closeEntry()
            }
        }
    }

    /**
     * Retire d'un JPEG les blocs APPn (EXIF, XMP, IPTC, miniatures), les commentaires et tout ce qui suit la fin
     * de l'image. Renvoie null si le fichier n'est pas un JPEG complet : mieux vaut ne rien exporter.
     */
    fun stripMetadata(jpeg: ByteArray): ByteArray? {
        fun at(i: Int) = jpeg[i].toInt() and 0xFF
        if (jpeg.size < 4 || at(0) != 0xFF || at(1) != 0xD8) return null
        val out = ByteArrayOutputStream(jpeg.size)
        out.write(jpeg, 0, 2)
        var i = 2
        var scanned = false
        while (i + 1 < jpeg.size) {
            if (at(i) != 0xFF) return null
            val marker = at(i + 1)
            if (marker == 0xD9) {
                if (!scanned) return null
                out.write(jpeg, i, 2)
                return out.toByteArray()
            }
            if (i + 3 >= jpeg.size) return null
            val length = (at(i + 2) shl 8) or at(i + 3)
            var end = i + 2 + length
            if (length < 2 || end > jpeg.size) return null
            if (marker == 0xDA) {
                scanned = true
                // Données compressées : jusqu'au prochain vrai marqueur (hors octets échappés et reprises).
                while (end + 1 < jpeg.size && !(at(end) == 0xFF && at(end + 1) != 0x00 && at(end + 1) !in 0xD0..0xD7)) end++
            }
            if (marker !in 0xE0..0xEF && marker != 0xFE) out.write(jpeg, i, end - i)
            i = end
        }
        return null
    }
}
