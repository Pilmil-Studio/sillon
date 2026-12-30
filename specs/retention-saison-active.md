# Spécification — Rétention utilisateur & saison active

> Statut : Spécification de référence (décembre 2026).
> Objectif : Transformer Sillon d’un planificateur consulté au printemps en un compagnon utile du semis jusqu’au bilan d’automne, sans notification intrusive ni surcharge cognitive.
> Contraintes inchangées : 100 % hors-ligne, aucune donnée transmise, aucune gamification punitive.

---

## État au 28 décembre 2026

La boîte à graines (`SeedPacket`) décrite ci-dessous est abandonnée : la grainothèque (`SeedLot`, schéma 4) livrée par la découverte guidée couvre le besoin. Les godets, le journal des récoltes et les champs de terrain sont en schéma 5. Reste à faire : bilan annuel par surface, digest hebdomadaire unique, suppression d'une entrée depuis l'interface.

## 1. Boîte à graines locale (`SeedPacket`)

### 1.1 Besoin couvert
Éviter les achats en double, exploiter ses sachets avant perte de faculté germinative, et relier le stock réel aux travaux de la quinzaine dans `DashboardPlanner`.

### 1.2 Modèle de données (`GardenModels.kt`)
```kotlin
@Serializable
data class SeedPacket(
    val id: String,
    val vegetableId: String,
    val varietyName: String? = null,
    val harvestOrPurchaseYear: Int,
    val expiryYear: Int? = null,
    val quantityNote: String? = null,
    val selfSaved: Boolean = false,
)
```
Ajout dans `Garden` : `val seedBox: List<SeedPacket> = emptyList()`.

### 1.3 Intégration produit
- Écran ou onglet secondaire accessible depuis *Catalogue* (« Mes graines ») quand le module est activé.
- Badge « En stock » sur les fiches de `CatalogScreen` et mise en avant douce dans `DashboardScreen` des sachets dont l’année de validité approche.

---

## 2. Semis échelonnés automatiques

### 2.1 Besoin couvert
Les cultures à cycle court (radis, laitues à couper, roquette, épinards, haricots nains) se sèment plusieurs fois dans la saison pour étaler les récoltes.

### 2.2 Conception
- Ajouter sur `Vegetable` un champ optionnel `val staggeredSowingWeeks: Int? = null` (valeurs sourcées uniquement, `null` sinon).
- Quand l’utilisateur active l’option sur une culture ou dans les réglages du module, `DashboardPlanner` propose une relance tous les $N$ semaines tant que la fenêtre climatique (avant premières gelées d’automne ou en mode `INDOOR`) reste ouverte.

---

## 3. Suivi optionnel « Terrines & Godets » (`SeedlingTray`)

### 3.1 Besoin couvert
Suivre les semis démarrés à l’abri avant qu’ils n’occupent une case définitive dans `GardenScreen`.

### 3.2 Modèle de données
```kotlin
@Serializable
enum class SeedlingStage { SOWN, EMERGED, READY_TO_TRANSPLANT, PLANTED_OUT }

@Serializable
data class SeedlingTray(
    val id: String,
    val vegetableId: String,
    val varietyName: String? = null,
    val sownDateEpochDay: Long,
    val stage: SeedlingStage = SeedlingStage.SOWN,
    val expectedTransplantEpochDay: Long? = null,
)
```
Ajout dans `Garden` : `val seedlingTrays: List<SeedlingTray> = emptyList()`.

### 3.3 Parcours UX
- Liste simple de godets en cours, sans gestion lourde de plateaux multi-alvéoles.
- Bouton « Planter au potager » qui ouvre `GardenScreen` avec la plante présélectionnée et transfère la date de plantation vers le carré choisi.

---

## 4. Journal de récolte & bilan annuel (`HarvestOutcome`)

### 4.1 Besoin couvert
Boucler la saison entre le plan de printemps et la préparation de l’année suivante sans transformer le potager en tableur comptable.

### 4.2 Modèle de données
```kotlin
@Serializable
enum class HarvestRating { ABUNDANT, OK, POOR }

@Serializable
data class HarvestLogEntry(
    val id: String,
    val parcelId: String,
    val row: Int,
    val col: Int,
    val vegetableId: String,
    val year: Int,
    val dateEpochDay: Long,
    val rating: HarvestRating,
    val quantityNote: String? = null,
)
```
Ajout dans `Garden` : `val harvestLog: List<HarvestLogEntry> = emptyList()`.

### 4.3 Parcours UX
- Action rapide « Noter la récolte » depuis la fiche d’un plant prêt à récolter dans `GardenScreen` : un appui sur *Abondant / Correct / Raté*, note libre facultative.
- Vue « Bilan de la saison » en fin d’été / hiver : résumé par légume et par parcelle pour guider les choix de l’année suivante.

---

## 5. Digest hebdomadaire de notifications

### 5.1 Problème résolu
Éviter de multiplier les notifications séparées (semis hebdomadaires, suivis « Revérifier dans N jours », semis échelonnés).

### 5.2 Conception
- Un seul canal de synthèse hebdomadaire (ou bi-hebdomadaire) calé sur le **jour préféré de jardinage** choisi dans `SillonPrefs`.
- Regroupe dans une notification unique le nombre de semis ouverts, les godets prêts à repiquer et les plants à revérifier.
- Les suivis sanitaires urgents peuvent rester à date fixe si l’utilisateur l’a explicitement demandé.

---

## 6. Rétrocompatibilité & tests

- Passage de `GardenCodec` à `schemaVersion = 4` avec valeurs par défaut (`emptyList()`) sur tous les nouveaux champs.
- Tests unitaires requis dans `shared/src/commonTest` : migration v3 → v4, calcul des semis échelonnés, transition `SeedlingTray` → `ParcelSlot`, agrégation du bilan annuel.
