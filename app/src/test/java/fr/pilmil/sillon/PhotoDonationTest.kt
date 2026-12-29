package fr.pilmil.sillon

import fr.pilmil.sillon.engine.DonationForm
import fr.pilmil.sillon.engine.DonationLicense
import fr.pilmil.sillon.engine.PhotoDonation
import fr.pilmil.sillon.engine.PhotoVerdict
import fr.pilmil.sillon.model.BotanicalFamily
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

class PhotoDonationTest {

    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

    private fun segment(marker: Int, payload: String): ByteArray {
        val length = payload.length + 2
        return bytes(0xFF, marker, length shr 8, length and 0xFF) + payload.toByteArray(Charsets.US_ASCII)
    }

    private val soi = bytes(0xFF, 0xD8)
    private val eoi = bytes(0xFF, 0xD9)
    private val table = segment(0xDB, "table")
    // Données compressées avec un octet échappé et un marqueur de reprise, à conserver tels quels.
    private val scan = segment(0xDA, "scan") + bytes(0x12, 0xFF, 0x00, 0x34, 0xFF, 0xD0, 0x56)

    @Test
    fun metadataSegmentsAreRemoved() {
        val source = soi + segment(0xE0, "JFIF") + segment(0xE1, "Exif GPS 0.0") + segment(0xE2, "MPF") +
            segment(0xED, "IPTC") + segment(0xFE, "comment") + table + scan + eoi
        assertArrayEquals(soi + table + scan + eoi, PhotoDonation.stripMetadata(source))
    }

    @Test
    fun metadataBetweenScansAndAfterTheImageIsRemoved() {
        val source = soi + table + scan + segment(0xE1, "Exif") + scan + eoi + "latitude".toByteArray()
        assertArrayEquals(soi + table + scan + scan + eoi, PhotoDonation.stripMetadata(source))
    }

    @Test
    fun unreadableFilesAreRefused() {
        assertNull(PhotoDonation.stripMetadata(ByteArray(0)))
        assertNull(PhotoDonation.stripMetadata("not a jpeg".toByteArray()))
        assertNull(PhotoDonation.stripMetadata(soi + table))
        assertNull(PhotoDonation.stripMetadata(soi + scan))
        assertNull(PhotoDonation.stripMetadata(soi + bytes(0xFF, 0xE1, 0x7F, 0xFF, 0x00)))
    }

    @Test
    fun onlyDiagnosesShownCanBeConfirmed() {
        assertEquals(listOf("oidium"), PhotoDonation.candidates(PhotoVerdict.Disease("oidium", 0.9f), noSymptoms = false))
        assertEquals(listOf(PhotoDonation.HEALTHY), PhotoDonation.candidates(PhotoVerdict.Healthy(0.9f), noSymptoms = false))
        val unsure = PhotoVerdict.Unsure(listOf("mildiou" to 0.3f, "alternariose" to 0.3f), 0.3f, healthyPossible = true)
        assertEquals(listOf("mildiou", "alternariose", PhotoDonation.HEALTHY), PhotoDonation.candidates(unsure, noSymptoms = false))
        assertEquals(emptyList<String>(), PhotoDonation.candidates(PhotoVerdict.Unsure(emptyList(), 0.1f), noSymptoms = false))
        assertEquals(listOf(PhotoDonation.HEALTHY), PhotoDonation.candidates(unsure, noSymptoms = true))
    }

    @Test
    fun nothingIsPreselected() {
        val form = DonationForm()
        assertNull(form.diagnosis)
        assertNull(form.license)
        assertFalse(form.consent)
        assertFalse(PhotoDonation.canExport(form, listOf("oidium")))
    }

    @Test
    fun exportNeedsDiagnosisLicenseAndConsent() {
        val ready = DonationForm(diagnosis = "oidium", license = DonationLicense.CC0, consent = true)
        assertTrue(PhotoDonation.canExport(ready, listOf("oidium")))
        assertFalse(PhotoDonation.canExport(ready.copy(diagnosis = null), listOf("oidium")))
        assertFalse(PhotoDonation.canExport(ready.copy(license = null), listOf("oidium")))
        assertFalse(PhotoDonation.canExport(ready.copy(consent = false), listOf("oidium")))
        assertFalse(PhotoDonation.canExport(ready, listOf("rouille")))
    }

    @Test
    fun attributionLicenseNeedsAName() {
        val form = DonationForm(diagnosis = "oidium", license = DonationLicense.CC_BY, consent = true, author = "  ")
        assertFalse(PhotoDonation.canExport(form, listOf("oidium")))
        assertTrue(PhotoDonation.canExport(form.copy(author = "Jardin test"), listOf("oidium")))
    }

    @Test
    fun manifestHoldsOnlyTheDeclaredFields() {
        val form = DonationForm("mildiou", DonationLicense.CC_BY, true, author = " Jardin test ", crop = " Tomate ")
        val json = Json.parseToJsonElement(
            PhotoDonation.manifest(form, BotanicalFamily.SOLANACEAE, "2026-05-04", photoCount = 2),
        ).jsonObject
        assertEquals(
            setOf("format", "version", "photos", "date", "diagnostic", "famille", "culture", "licence", "auteur", "consentement"),
            json.keys,
        )
        assertEquals("mildiou", json.getValue("diagnostic").jsonPrimitive.content)
        assertEquals("SOLANACEAE", json.getValue("famille").jsonPrimitive.content)
        assertEquals("Tomate", json.getValue("culture").jsonPrimitive.content)
        assertEquals("CC-BY-4.0", json.getValue("licence").jsonPrimitive.content)
        assertEquals("Jardin test", json.getValue("auteur").jsonPrimitive.content)
        assertEquals(listOf("photo-1.jpg", "photo-2.jpg"), json.getValue("photos").jsonArray.map { it.jsonPrimitive.content })
    }

    @Test
    fun publicDomainManifestCarriesNoName() {
        val form = DonationForm(PhotoDonation.HEALTHY, DonationLicense.CC0, true, author = "Jardin test")
        val json = Json.parseToJsonElement(PhotoDonation.manifest(form, null, "2026-05-04", photoCount = 1)).jsonObject
        assertEquals("CC0-1.0", json.getValue("licence").jsonPrimitive.content)
        assertEquals(JsonNull, json.getValue("auteur"))
        assertEquals(JsonNull, json.getValue("famille"))
        assertEquals(JsonNull, json.getValue("culture"))
    }

    @Test
    fun archiveContainsThePhotosAndTheManifest() {
        val photos = listOf(soi + table + scan + eoi, soi + scan + eoi)
        val out = ByteArrayOutputStream()
        PhotoDonation.writeArchive(out, photos, "{}")
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(out.toByteArray())).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries[entry.name] = zip.readBytes()
            }
        }
        assertEquals(setOf("photo-1.jpg", "photo-2.jpg", "don.json"), entries.keys)
        assertArrayEquals(photos[0], entries["photo-1.jpg"])
        assertEquals("{}", entries.getValue("don.json").toString(Charsets.UTF_8))
    }

    @Test
    fun suggestedNameCarriesDiagnosisAndDateOnly() {
        assertEquals("sillon-don-oidium-2026-05-04.zip", PhotoDonation.fileName("oidium", "2026-05-04"))
    }
}
