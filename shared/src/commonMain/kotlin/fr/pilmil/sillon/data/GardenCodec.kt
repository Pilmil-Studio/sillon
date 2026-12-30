package fr.pilmil.sillon.data

import fr.pilmil.sillon.engine.DiagnosticJournal
import fr.pilmil.sillon.model.FrostDate
import fr.pilmil.sillon.model.Garden
import fr.pilmil.sillon.model.Parcel
import kotlinx.datetime.Clock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Une sauvegarde refusée, avec un message destiné à la personne (pas à un journal). */
class GardenValidationException(message: String) : Exception(message)

/** Le fichier vient d'une version de Sillon plus récente que celle-ci : on ne le lit pas, on ne l'écrase pas. */
class GardenVersionException(val foundVersion: Int, val supportedVersion: Int) :
    Exception("Version de potager $foundVersion non prise en charge (maximum $supportedVersion).")

/**
 * Sérialisation et validation du potager, sans dépendance Android : testable en JVM pure.
 */
object GardenCodec {
    /**
     * Version du format du fichier. Les fichiers sans champ `schemaVersion` sont en version 1.
     * La version 2 ajoute `customFrostDate` et `useCustomFrost` (dates de gelée saisies hors France).
     * La version 3 ajoute `diagnosticJournal` (problèmes notés sur les plantes).
     * La version 4 ajoute `seedLots` (grainothèque) et `seedBearing` sur les cases.
     * La version 5 ajoute la personnalisation terrain (`soilType`, `wateringSystem`, `hasShelterWeeksGain`,
     * `rotationYears`, parcelles vivaces) et les suivis de saison (`seedlingTrays`, `harvestLog`).
     */
    const val SCHEMA_VERSION = 5
    const val MAX_JOURNAL_ENTRIES = 1000
    const val MAX_SEED_LOTS = 500
    const val MAX_SEED_VARIETY_CHARS = 120
    const val MAX_SEED_QTY_CHARS = 80
    const val MAX_SEED_NOTES_CHARS = 500
    const val MAX_SEEDLING_TRAYS = 500
    const val MAX_HARVEST_ENTRIES = 5000
    const val MAX_PARCELS = 100
    const val MAX_SIDE = 50
    const val MAX_FILE_CHARS = 5_000_000
    private const val MIN_DATE = 946_684_800_000L // 1er janvier 2000
    private const val DAY_MS = 86_400_000L

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(garden: Garden): String {
        val fields = json.encodeToJsonElement(Garden.serializer(), garden).jsonObject
        val versioned = JsonObject(mapOf("schemaVersion" to JsonPrimitive(SCHEMA_VERSION)) + fields)
        return json.encodeToString(JsonElement.serializer(), versioned)
    }

    /**
     * Lecture brute, sans contrôle des bornes : sert au fichier local écrit par l'appli elle-même.
     * Lève [GardenVersionException] pour une version plus récente que [SCHEMA_VERSION].
     */
    fun decode(content: String): Garden {
        val root = json.parseToJsonElement(content).jsonObject
        val version = root["schemaVersion"]?.jsonPrimitive?.intOrNull ?: 1
        if (version > SCHEMA_VERSION) throw GardenVersionException(version, SCHEMA_VERSION)
        return json.decodeFromJsonElement(Garden.serializer(), migrate(root, version))
    }

    /**
     * Point d'accroche des migrations : amène un document de la version [from] à [SCHEMA_VERSION].
     * Version 2 -> 3 : `diagnosticJournal` n'existe pas, la lecture part d'un journal vide (valeur par défaut) ;
     * le champ est écarté d'un fichier plus ancien pour qu'il ne puisse pas en porter. Aucune autre donnée n'est touchée.
     * Version 1 -> 2 : les champs de dates saisies n'existent pas, la lecture est en mode département ;
     * ils sont écartés pour qu'un fichier v1 ne puisse jamais en porter. Le fichier n'est pas réécrit à la lecture.
     *
     * Les identifiants de plantes disparus du catalogue ([VegetableCatalog.LEGACY_IDS]) sont remplacés
     * à chaque lecture, quelle que soit la version : un potager, une sauvegarde JSON ou un fichier
     * `.pilmil` enregistrés avant la fusion de deux fiches continuent de s'ouvrir. L'opération ne change
     * rien à un fichier déjà à jour, donc elle ne porte pas de numéro de version propre.
     */
    internal fun migrate(root: JsonObject, from: Int): JsonObject {
        val dated = if (from < 2) JsonObject(root - setOf("customFrostDate", "useCustomFrost")) else root
        val journaled = if (from < 3) JsonObject(dated - "diagnosticJournal") else dated
        val seeded = if (from < 4) stripV4Fields(journaled) else journaled
        val personalized = if (from < 5) stripV5Fields(seeded) else seeded
        return renameLegacyVegetableIds(personalized) as JsonObject
    }

    private fun stripV5Fields(root: JsonObject): JsonObject {
        val stripped = root - setOf(
            "soilType",
            "wateringSystem",
            "hasShelterWeeksGain",
            "rotationYears",
            "seedlingTrays",
            "harvestLog",
        )
        val parcels = stripped["parcels"] as? JsonArray ?: return JsonObject(stripped)
        val cleaned = JsonArray(
            parcels.map { parcel -> (parcel as? JsonObject)?.let { JsonObject(it - setOf("isPerennial", "note")) } ?: parcel },
        )
        return JsonObject(stripped + ("parcels" to cleaned))
    }

    private fun stripV4Fields(root: JsonObject): JsonObject {
        val withoutLots = root - "seedLots"
        val parcels = withoutLots["parcels"] as? JsonArray ?: return JsonObject(withoutLots)
        val cleanedParcels = JsonArray(
            parcels.map { parcelEl ->
                val parcelObj = parcelEl as? JsonObject ?: return@map parcelEl
                val slots = parcelObj["slots"] as? JsonArray ?: return@map parcelObj
                val cleanedSlots = JsonArray(
                    slots.map { slotEl ->
                        val slotObj = slotEl as? JsonObject ?: return@map slotEl
                        JsonObject(slotObj - "seedBearing")
                    },
                )
                JsonObject(parcelObj + ("slots" to cleanedSlots))
            },
        )
        return JsonObject(withoutLots + ("parcels" to cleanedParcels))
    }

    /** Remplace toute valeur de champ `vegetableId` (cases et historique de cultures) par l'identifiant courant. */
    internal fun renameLegacyVegetableIds(element: JsonElement): JsonElement = when (element) {
        is JsonObject -> JsonObject(
            element.mapValues { (key, value) ->
                if (key == "vegetableId" && value is JsonPrimitive && value.isString) {
                    JsonPrimitive(VegetableCatalog.canonicalId(value.content))
                } else {
                    renameLegacyVegetableIds(value)
                }
            },
        )
        is JsonArray -> JsonArray(element.map { renameLegacyVegetableIds(it) })
        else -> element
    }

    /** Lecture d'un fichier importé : refuse tout ce qui sortirait du cadre de l'appli. */
    fun decodeAndValidate(content: String, now: Long = Clock.System.now().toEpochMilliseconds()): Garden {
        if (content.length > MAX_FILE_CHARS) throw GardenValidationException("Ce fichier est trop volumineux pour être une sauvegarde Sillon.")
        val garden = try {
            decode(content)
        } catch (e: GardenVersionException) {
            throw GardenValidationException("Cette sauvegarde a été créée par une version plus récente de Sillon. Mettez l'appli à jour pour la lire.")
        } catch (e: Exception) {
            throw GardenValidationException("Ce fichier n'est pas une sauvegarde Sillon lisible. Choisissez le fichier .json exporté depuis Sillon.")
        }
        validate(garden, now)
        return garden
    }

    fun validate(garden: Garden, now: Long = Clock.System.now().toEpochMilliseconds()) {
        fun refuse(reason: String): Nothing = throw GardenValidationException("Sauvegarde refusée : $reason")
        if (garden.parcels.size > MAX_PARCELS) refuse("plus de $MAX_PARCELS parcelles.")
        if (garden.parcels.map { it.id }.toSet().size != garden.parcels.size) refuse("deux parcelles portent le même identifiant.")
        garden.customFrostDate?.let { date ->
            if (!FrostDate.isValid(date.month, date.day)) refuse("date de gelée saisie invalide (${date.day}/${date.month}).")
        }
        garden.growLightHoursPerDay?.let { hours ->
            if (hours !in 1..24) refuse("durée d'éclairage invalide ($hours h/j, doit être entre 1 et 24).")
        }
        validateJournal(garden, ::refuse)
        validateSeedLots(garden, ::refuse)
        validateSeasonData(garden, ::refuse)
        garden.parcels.forEach { parcel ->
            if (parcel.rows !in 1..MAX_SIDE || parcel.cols !in 1..MAX_SIDE) {
                refuse("la parcelle « ${parcel.name} » doit avoir entre 1 et $MAX_SIDE lignes et colonnes (reçu : ${parcel.rows} × ${parcel.cols}).")
            }
            parcel.containerVolumeLiters?.let { vol ->
                if (vol !in 1..2000) refuse("volume de pot invalide dans « ${parcel.name} » ($vol L).")
            }
            val seen = HashSet<Pair<Int, Int>>()
            parcel.slots.forEach { slot ->
                if (slot.row !in 0 until parcel.rows || slot.col !in 0 until parcel.cols) {
                    refuse("une case de « ${parcel.name} » est hors de la parcelle (ligne ${slot.row + 1}, colonne ${slot.col + 1}).")
                }
                if (!seen.add(slot.row to slot.col)) refuse("« ${parcel.name} » contient deux plantes dans la même case.")
                slot.vegetableId?.let { id ->
                    if (VegetableCatalog.getById(id) == null) refuse("plante inconnue « $id ».")
                }
                slot.plantedDate?.let { date ->
                    if (date < MIN_DATE || date > now + DAY_MS) refuse("date de plantation invalide dans « ${parcel.name} ».")
                }
            }
        }
    }

    private fun validateJournal(garden: Garden, refuse: (String) -> Nothing) {
        val journal = garden.diagnosticJournal
        if (journal.size > MAX_JOURNAL_ENTRIES) refuse("plus de $MAX_JOURNAL_ENTRIES entrées dans le journal.")
        if (journal.map { it.id }.toSet().size != journal.size) refuse("deux entrées du journal portent le même identifiant.")
        journal.forEach { entry ->
            if (entry.row < 0 || entry.col < 0) refuse("une entrée du journal a un emplacement invalide.")
            if (VegetableCatalog.getById(entry.vegetableId) == null) refuse("plante inconnue « ${entry.vegetableId} » dans le journal.")
            entry.diseaseId?.let { id ->
                if (DiseaseCatalog.getById(id) == null) refuse("problème inconnu « $id » dans le journal.")
            }
            if ((entry.action?.length ?: 0) > DiagnosticJournal.MAX_ACTION_CHARS) refuse("une action du journal est trop longue.")
            if (entry.followUpDays?.let { it !in 1..60 } == true) refuse("intervalle de revérification invalide dans le journal.")
        }
    }

    private fun validateSeasonData(garden: Garden, refuse: (String) -> Nothing) {
        if (garden.rotationYears != null && garden.rotationYears !in 3..5) refuse("durée de rotation invalide (${garden.rotationYears} ans).")
        if (garden.hasShelterWeeksGain !in 0..6) refuse("gain d'abri invalide (${garden.hasShelterWeeksGain} semaines).")
        if (garden.seedlingTrays.size > MAX_SEEDLING_TRAYS) refuse("plus de $MAX_SEEDLING_TRAYS terrines suivies.")
        if (garden.harvestLog.size > MAX_HARVEST_ENTRIES) refuse("plus de $MAX_HARVEST_ENTRIES récoltes notées.")
        garden.seedlingTrays.forEach { tray ->
            if (VegetableCatalog.getById(tray.vegetableId) == null) refuse("plante inconnue « ${tray.vegetableId} » dans les terrines.")
        }
        garden.harvestLog.forEach { entry ->
            if (VegetableCatalog.getById(entry.vegetableId) == null) refuse("plante inconnue « ${entry.vegetableId} » dans les récoltes.")
        }
    }

    private fun validateSeedLots(garden: Garden, refuse: (String) -> Nothing) {
        val lots = garden.seedLots
        if (lots.size > MAX_SEED_LOTS) refuse("plus de $MAX_SEED_LOTS lots dans la grainothèque.")
        if (lots.map { it.id }.toSet().size != lots.size) refuse("deux lots de semences portent le même identifiant.")
        lots.forEach { lot ->
            if (VegetableCatalog.getById(lot.vegetableId) == null) refuse("plante inconnue « ${lot.vegetableId} » dans la grainothèque.")
            if (lot.harvestYear !in 1990..2100) refuse("année de récolte invalide (${lot.harvestYear}) dans la grainothèque.")
            if (lot.varietyName.length > MAX_SEED_VARIETY_CHARS) refuse("nom de variété trop long dans la grainothèque.")
            if (lot.quantityNote.length > MAX_SEED_QTY_CHARS) refuse("note de quantité trop longue dans la grainothèque.")
            if (lot.notes.length > MAX_SEED_NOTES_CHARS) refuse("note de semence trop longue dans la grainothèque.")
            lot.germinationRatePercent?.let { rate ->
                if (rate !in 0..100) refuse("taux de germination invalide ($rate %) dans la grainothèque.")
            }
        }
    }

    /** Exporte une seule parcelle au format `.sillon-parcel.json` pour partage pair-à-pair. */
    fun encodeParcel(parcel: Parcel): String {
        val fields = json.encodeToJsonElement(Parcel.serializer(), parcel).jsonObject
        val versioned = JsonObject(mapOf("parcelSchemaVersion" to JsonPrimitive(1)) + fields)
        return json.encodeToString(JsonElement.serializer(), versioned)
    }

    /** Lit et valide une parcelle partagée au format `.sillon-parcel.json`. */
    fun decodeAndValidateParcel(content: String): Parcel {
        if (content.length > MAX_FILE_CHARS) throw GardenValidationException("Ce fichier est trop volumineux.")
        val parcel = try {
            val root = renameLegacyVegetableIds(json.parseToJsonElement(content).jsonObject) as JsonObject
            json.decodeFromJsonElement(Parcel.serializer(), root)
        } catch (e: Exception) {
            throw GardenValidationException("Ce fichier ne contient pas une parcelle Sillon valide.")
        }
        if (parcel.rows !in 1..MAX_SIDE || parcel.cols !in 1..MAX_SIDE) {
            throw GardenValidationException("Parcelle refusée : dimensions invalides (${parcel.rows} × ${parcel.cols}).")
        }
        parcel.slots.forEach { slot ->
            slot.vegetableId?.let { id ->
                if (VegetableCatalog.getById(id) == null) {
                    throw GardenValidationException("Parcelle refusée : plante inconnue « $id ».")
                }
            }
        }
        return parcel
    }
}
