# Spécification — Personnalisation utilisateur & fonctionnalités émergentes (2027)

> Statut : Spécification de référence (décembre 2026).
> Objectif : Permettre à chaque jardinier d’adapter Sillon à son niveau, son terrain et son matériel, tout en préparant les usages émergents 2027 (adaptation climatique, IA explicable, écosystème local sans cloud).
> Décisions actées : choix du profil à l’onboarding avec écran comparatif ; modules activables/modifiables à tout moment dans *Réglages* ; **aucun calendrier lunaire**.

---

## État au 28 décembre 2026

Livré : choix Essentiel / Complet, modules godets, récoltes et semis échelonnés, filtre de compagnonnage, entrée du Docteur, sol, arrosage, abri, pause de rotation, parcelles vivaces, modèles. Non retenu pour l'instant, faute d'effet ou d'écran : unité d'espacement, jour de jardinage, interrupteur de boîte à graines. Sans écran : import CSV des relevés (`LocalWeatherCsvImporter`) et partage d'une parcelle (`GardenCodec.encodeParcel`).

## 1. Onboarding comparatif & personnalisation modulaire

### 1.1 Choix du profil à l’onboarding (`OnboardingScreen`)
Après le choix du lieu et de l’environnement (`OUTDOOR`, `BALCONY`, `INDOOR`), un nouvel écran présente clairement la différence entre deux modes de départ :

| Aspect | Mode **Essentiel** (par défaut) | Mode **Complet** |
|---|---|---|
| **Écran Aujourd’hui** | Travaux de la quinzaine ($J_{\text{gel}}$) | Travaux + semis échelonnés + alertes stock de graines |
| **Potager** | Carrés/planches, compagnonnage, rotation 4 ans | + Modèles pré-remplis, choix d’unité (carrés/cm), type de sol & arrosage, parcelles vivaces |
| **Semis & Récoltes** | Suivi de stade dans la case | + Boîte à graines, suivi godets, bilan de récolte |
| **Docteur** | Diagnostic photo + clé + journal | + Filtres de niveau de preuve & badges sécurité détaillés |

L’écran explique en une phrase qu’aucun choix n’est définitif : chaque module peut être activé ou désactivé individuellement dans *Réglages*.

### 1.2 Préférences globales (`SillonPrefs.kt`)
```kotlin
enum class ExperienceMode { ESSENTIAL, COMPLETE }
enum class SpacingUnit { SQUARES, CENTIMETERS }
enum class CompanionEvidenceFilter { ALL_WITH_BADGE, SCIENTIFIC_ONLY }
enum class DoctorEntryPreference { PHOTO_FIRST, KEY_FIRST }
```
Nouveaux champs dans `SillonPrefs` :
- `experienceMode: ExperienceMode`
- `preferredUnit: SpacingUnit`
- `preferredGardeningDayOfWeek: Int?` (1 = lundi … 7 = dimanche, `null` = par défaut)
- `companionEvidenceFilter: CompanionEvidenceFilter`
- `doctorEntryPreference: DoctorEntryPreference`
- Flags granulaires des modules : `enableSeedBox: Boolean`, `enableSeedlingTrays: Boolean`, `enableHarvestLog: Boolean`, `enableStaggeredSowing: Boolean`.

---

## 2. Personnalisation du terrain & des parcelles (`GardenModels.kt`)

### 2.1 Paramètres agronomiques du jardin (`Garden`)
```kotlin
@Serializable
enum class SoilType(val frenchLabel: String) {
    SANDY("Sableux (drainant, se réchauffe vite)"),
    LOAMY("Limoneux / équilibré"),
    CLAY("Argileux (retient l’eau, lent à réchauffer)"),
}

@Serializable
enum class WateringSystem(val frenchLabel: String) {
    MANUAL("Arrosoir / jet manuel"),
    DRIP("Goutte-à-goutte"),
    OLLA("Oyas / poterie enterrée"),
}
```
Ajouts sur `Garden` :
- `val soilType: SoilType? = null` : affine les conseils d’arrosage et signale les sols lents à réchauffer pour les semis directs précoces.
- `val wateringSystem: WateringSystem = WateringSystem.MANUAL` : adapte la fréquence des rappels d’arrosage (ex. espacement plus long avec oyas + paillage).
- `val hasShelterWeeksGain: Int = 0` : permet d’indiquer la présence d’un châssis, tunnel ou serre froide (avance typique de 2 à 4 semaines sur les semis/repiquages).
- `val rotationYears: Int = 4` : durée du cycle de rotation personnalisable (3, 4 ou 5 ans).

### 2.2 Personnalisation par parcelle (`Parcel`) & modèles pré-remplis
- Ajout sur `Parcel` : `val isPerennial: Boolean = false` (désactive les avertissements de rotation annuelle pour les carrés de fraisiers, asperges, rhubarbe ou aromatiques vivaces) et `val note: String? = null`.
- **Modèles de parcelles pré-remplis** à la création d’une parcelle (sans imposer de compte ni de communauté en ligne) : *Carré débutant 3×3*, *Balcon aromatique*, *Association Trois Sœurs*, *Carré salades & radis*. Chaque modèle respecte `CompanionEngine`.

---

## 3. Fonctionnalités émergentes 2027 (100 % hors-ligne)

### 3.1 Adaptation climatique & résilience sécheresse / canicule
- Ajouter sur `Vegetable` des attributs sourcés :
  - `val droughtTolerance: WaterNeed? = null` ou `ToleranceLevel` (`LOW`, `MEDIUM`, `HIGH`),
  - `val heatTolerance: ToleranceLevel? = null`.
- Ajouter un filtre dans `CatalogScreen` : **« Résistant à la sécheresse »** et **« Variétés anciennes / reproductibles »** (en exploitant `heirloomVarieties` déjà présent dans `Vegetable.kt`).
- Enrichir `LocalWeather` avec un état **`HEATWAVE` (Canicule / restriction d’eau)** déclenchant des conseils ciblés hors-ligne (ombrage temporaire, paillage épais, arrosage au pied tôt le matin, report des repiquages).

### 3.2 IA embarquée explicable & garde-fous de sécurité
- Ajouter des métadonnées de sécurité structurées sur les remèdes dans `Disease` (`Disease.kt` / `DiseaseCatalog.kt`) :
  - `pollinatorWarning: String?` (ex. application le soir hors floraison),
  - `petSafetyNote: String?` (précaution pour chiens/chats),
  - `preHarvestIntervalDays: Int?` (délai avant récolte après traitement naturel),
  - `sourceRef: String` (lien vers la référence dans `docs/scientific-foundations.md`).
- **Fusion contextuelle locale** : pondérer le diagnostic photo non seulement par la plante hôte (`HostPlausibility`), mais aussi par le stade de croissance (`GrowthEngine`) et la météo locale saisie (`LocalWeather` : ex. temps humide prolongé → hausse de vraisemblance du mildiou ; temps sec et chaud → hausse oïdium / stress hydrique).

### 3.3 Écosystème local sans cloud (capteurs & partage de parcelle)
- **Import local de relevés météo/sol** : possibilité d’importer un fichier CSV standard issu d’une station météo domestique ou d’un enregistreur température/humidité local pour pré-remplir `LocalWeather` ou détecter un gel tardif réel, sans aucune permission réseau ni SDK propriétaire.
- **Partage pair-à-pair d’une parcelle** : export/import d’une seule `Parcel` (avec ses cultures et notes, sans l’historique privé complet du jardin) au format `.sillon-parcel.json` pour les jardins partagés, associations ou échanges familiaux.

---

## 4. Maîtrise de la complexité visuelle

- Aucun nouveau bouton principal sur la barre de navigation (maintien strict des 5 onglets dans `SillonApp`).
- `SettingsScreen` regroupe les réglages en sections pliables (*Profil & Modules*, *Climat & Sol*, *Diagnostic & Caméra*, *Sauvegardes*).
- `GardenScreen` n’affiche les contrôles avancés (bilan de récolte, parcelle vivace, export de parcelle) que si le module correspondant est actif.
- Pas de calendrier lunaire : décision produit explicite pour préserver la cohérence scientifique du projet.
