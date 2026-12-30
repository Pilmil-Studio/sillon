# Spécification — Finalisation du socle v1.x

> Statut : Spécification de référence (décembre 2026).
> Complément à [`ROADMAP.md`](../ROADMAP.md) et [`specs/extensions-vision-ia.md`](./extensions-vision-ia.md).
> Objectif : Clôturer les chantiers ouverts du socle v1.x tout en maintenant le principe strict **100 % hors-ligne**, sans compte, sans serveur et sans permission `INTERNET`.

---

## État au 28 décembre 2026

Livré : durées de persistance au sol et table de gelées hors de France. Non livré : don de photos (un interrupteur sans export a été retiré), validation iOS sur appareil, F-Droid, modèles de vision.

## 1. Don volontaire de photos sans serveur

### 1.1 Problème résolu
Le modèle embarqué `sillon_disease.tflite` manque d’exemples de terrain pour certaines classes (`mildiou`, `alternariose`, `rouille`, `autre` et faux positifs `sain` / `hors_sujet`). Comme Sillon n’a aucune permission réseau, aucune photo ne peut être envoyée automatiquement.

### 1.2 Conception
- **Option explicite, désactivée par défaut** dans *Réglages* et proposée ponctuellement après un suivi validé (« Ça va mieux ? » ou diagnostic confirmé).
- **Préparation locale du paquet** : recadrage sur la zone végétale si disponible, suppression totale des métadonnées EXIF et GPS, génération d’un fichier manifeste JSON (`species`, `confirmedLabel`, `dateMonthYear`, `license`: `CC0` ou `CC-BY`).
- **Export par l’utilisateur** via le Storage Access Framework (SAF) d’Android ou la feuille de partage iOS sous forme d’archive `.zip` locale, que la personne choisit elle-même d’envoyer ou non par le canal de son choix.

---

## 2. Complétude sanitaire tellurique (`DiseaseCatalog.kt`)

### 2.1 État actuel
Seuls le mildiou (3 ans) et l’alternariose (2 ans) disposent d’un `SoilCarryover` sourcé dans `DiseaseCatalog.kt` et `docs/scientific-foundations.md` (section 4.3).

### 2.2 Travaux requis
- Sourcer et documenter dans `docs/scientific-foundations.md` les durées de persistance dans le sol pour : **anthracnose**, **fonte des semis**, **botrytis** et **mouche de la carotte** (`TODO(sources)` dans `DiseaseCatalog.kt`).
- Ajouter la **hernie du chou** (*Plasmodiophora brassicae*) à `DiseaseCatalog.kt` avec sa persistance tellurique sourcée (et sans durée inventée).
- Conserver la règle stricte : sans source vérifiée, `soilCarryover = null` et aucun avertissement de rotation n’est affiché.

---

## 3. Base $J_{\text{gel}}$ internationale hors-ligne

### 3.1 Problème résolu
L’interface est traduite en 6 langues (`fr`, `de`, `en`, `es`, `it`, `nl`), mais seuls les 105 territoires français disposent d’une base climatique intégrée (`FrenchFrostCatalog`). Hors de France, l’utilisateur doit saisir manuellement sa date de dernière gelée (`customFrostDate`).

### 3.2 Conception
- Embarquer un catalogue compact de repères climatiques régionaux/urbains hors-ligne couvrant les zones linguistiques cibles (Allemagne, Royaume-Uni / Amérique du Nord anglophone, Espagne, Italie, Pays-Bas / Belgique), avec date médiane de dernière gelée sourcée et climat associé (`TEMPERATE`, `MEDITERRANEAN`, `TROPICAL` le cas échéant).
- Conserver la possibilité d’ajuster au jour près via `customFrostDate` et `altitudeMeters`.

---

## 4. Validation iOS & distribution stores

### 4.1 Coque iOS (`iosApp/`)
1. Valider sur appareil physique : persistance locale (`GardenStore`), sélecteur de photos, rappels locaux (`UNUserNotificationCenter`), et accessibilité VoiceOver.
2. Publier une v1 iOS propre sans diagnostic photo si le pont d’inférence n’est pas encore prêt.
3. Porter le diagnostic photo sur iOS via **Core ML** ou **LiteRT iOS**, avec parité des seuils (confiance `0.65`, lecture deux vues, a priori hôte).

### 4.2 Distribution Android
- Finaliser la fiche et les métadonnées **F-Droid** (dépôt reproductible, zéro dépendance propriétaire dans le build libre, mise en avant de l’absence de permission `INTERNET`).
- Finaliser la publication **Google Play** dès configuration de `PLAY_SERVICE_ACCOUNT_JSON`.

---

## 5. Extensions vision IA (`specs/extensions-vision-ia.md`)

### 5.1 Jalons retenus
- **Jalon A — Cadrage assisté et détection en direct** : amélioration de `sillon_detector.tflite` (actuellement `mAP@50 = 0.362`) et indication claire netteté / exposition / part de végétal dans `SmartCameraViewfinder`, avant passage au détecteur temps réel (`YOLO11n` / `EfficientDet-Lite0` INT8 < 4 Mo).
- **Jalon B — Reconnaissance « Semis ou adventice ? »** : bascule dans `DoctorScreen` pour distinguer les jeunes pousses du `VegetableCatalog` d’une quinzaine d’adventices fréquentes au stade cotylédons + 2 feuilles, avec classe de rejet `incertain / autre_plante`.

---

## 6. Critères d’acceptation

- Aucune permission réseau ajoutée (`AndroidManifest.xml` et `Info.plist`).
- Chaque nouvelle donnée agronomique ou climatique cite sa source dans `docs/scientific-foundations.md` ou en commentaire du catalogue.
- Tests unitaires `:shared:testDebugUnitTest` et `:app:lintDebug` verts.
