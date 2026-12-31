# Feuille de route : Sillon

> Dernière mise à jour : novembre 2026. Voir aussi `pilmil-prive/projets/sillon/feuille-de-route.md`.

## 1. Déjà livré
- Calendrier calé sur la date de dernière gelée, plan des parcelles (vue à plat et en perspective), compagnonnage, rotation sur 4 ans, historique par emplacement.
- Modes « Balcon » et « Intérieur » (pots, orientation, vent, estimation de la lumière) et climat tropical pour l'outre-mer, voir [`specs/balcon-interieur.md`](specs/balcon-interieur.md).
- Conseils d'arrosage tenant compte du paillage et de la météo saisie (100 % hors-ligne).
- Sauvegarde chiffrée `.pilmil`, export JSON et CSV.
- Diagnostic photo sur l'appareil : modèle v5 (288 px, 13 classes), précision de 0,861 sur 1 182 photos de terrain, `ECE 0.029`, 93,0 % de réponses justes au seuil 0,65, lecture sur deux vues, regroupement `mildiou`/`alternariose` et pré-cadrage `sillon_detector.tflite`. Le modèle est présenté comme une aide, en amélioration continue.
- Versions étiquetées sur GitHub : v1.0.0 (14 novembre 2026), v1.0.1 (14 novembre), v1.0.2 et v1.0.3 (15 novembre).
- Sauvegarde Android configurable par application (`-Ppilmil.allowAutoBackup=false` par défaut, avec `data_extraction_rules.xml` et `backup_rules.xml`).
- Export `.pilmil` branché sur `pilmil-core` (`AndroidBackupVault`).
- Diagnostic depuis le potager : « Il a un problème » sur un plant ouvre le diagnostic avec la plante, sa famille, sa date et la saison (causes réordonnées, aucune retirée) ; journal des problèmes par carré (schéma de données 3, migration testée) visible dans l'historique de l'emplacement ; rappel « Revérifier dans N jours » puis « Ça va mieux ? » ; avertissement de rotation l'année suivante pour les maladies qui persistent dans le sol (mildiou, alternariose, durées sourcées dans `docs/scientific-foundations.md` section 4.3) ; plant discrètement abîmé dans la scène tant que le problème est ouvert, sans pénalité.
- Diagnostic photo : a priori de plausibilité de la plante quand le diagnostic part d'une plantation, et deux questions pour départager mildiou et alternariose.
- Tests unitaires et `:app:lintDebug` exécutés en CI, analyse statique Detekt (avec baselines) et couverture Kover.

## 2. À venir
- **Finalisation du socle v1.x** : voir [`specs/finalisation-v1.md`](specs/finalisation-v1.md) (don volontaire de photos sans serveur, validation iOS, F-Droid / Play Store, extensions vision IA).
- **Saison active** : voir [`specs/retention-saison-active.md`](specs/retention-saison-active.md) (bilan annuel par surface, digest hebdomadaire).
- **Personnalisation** : voir [`specs/personnalisation-et-emergents-2027.md`](specs/personnalisation-et-emergents-2027.md) (écrans d'import CSV météo et de partage de parcelle).
- **Publication sur les boutiques** : la release GitHub est faite. L'envoi vers Google Play n'a lieu que si le secret `PLAY_SERVICE_ACCOUNT_JSON` est configuré, et aucune fiche F-Droid n'est référencée dans le dépôt.
- **Interface multilingue** : français, anglais, allemand, espagnol, italien et néerlandais, avec saisie manuelle de la date de dernière gelée hors de France.
- **Modèle photo** : élargir le jeu **terrain** (hors fond uni) et porter les effectifs de test au-delà de `60` à `100` images pour `mildiou` (`n = 49`), `alternariose` (`n = 28`), `rouille` (`n = 57`) et `autre` (`n = 61`), renforcer `sain` contre les faux positifs `oidium`/`hors_sujet`, et améliorer `sillon_detector.tflite` (actuellement `mAP@50 = 0.362` en test), voir [`specs/modele-diagnostic-ia.md`](specs/modele-diagnostic-ia.md) et [`tools/ml/README.md`](tools/ml/README.md#pistes-damélioration-pour-le-prochain-entraînement-v15).
- **Persistance dans le sol** : durées sourcées renseignées pour le mildiou (3 ans), l'alternariose (2 ans), l'anthracnose (2 ans), le botrytis (2 ans), la mouche de la carotte (3 ans) et la hernie du chou (7 ans, fiche `hernie_chou` ajoutée dans `DiseaseCatalog.kt`). La fonte des semis reste signalée comme maladie de plantules (`seedlingStageOnly = true`).
- **Modèle photo, a priori de la plante** : lancer `tools/ml/eval_host_prior.py` sur le test de terrain (images non incluses au dépôt) avant de toucher au seuil.
- **Don de photos volontaire** (Android, à publier) : depuis le résultat d'une analyse, fichier exporté par la personne avec photo sans EXIF, diagnostic confirmé, date et licence (CC0 ou CC-BY), sans serveur. Restent le don après « Ça va mieux », le canal de réception, l'import dans `tools/ml` et iOS. Voir [`specs/modele-diagnostic-ia.md`](specs/modele-diagnostic-ia.md).
- **Catalogue et autonomie semencière** : variétés anciennes et semences reproductibles élargies dans `VegetableCatalog.kt`, profils de re-semençage (autogamie/allogamie, difficulté, isolement, durée germinative) dans `SeedSavingCatalog.kt`, grainothèque personnelle et suivi du pouvoir germinatif (`SeedAutonomyEngine`, schéma 4).
- **v2.0 (horizon 2028, sous réserve de partenariat/financement)** : détection d'objets en direct caméra (type YOLO nano quantifié TFLite/ONNX) après constitution d'un jeu d'images annotées.

## 3. Aspect visuel & UX
- Aide au cadrage photo enrichie dans `SmartCameraViewfinder` (indicateurs netteté / lumière / part de végétal + pré-localisation YOLO en direct) et fusion à deux vues dans `PhotoDiagnosisCard`.
- Découverte progressive de l'application (`DiscoveryStep` sur l'accueil, parcours d'amorçage sur parcelle vide).
- **Plan hebdomadaire, successions & plantules (déc. 2026)** : section « Cette semaine au potager » (`WeeklyActionPlanner` + journal local indépendant), conseiller de succession/compagnonnage en direct filtré par climat et guide `SpacingGuideCanvas` 30×30 cm, clé visuelle hors-ligne « Semis ou adventice ? » (30 profils, 6 langues, schémas de cotylédons `Canvas`), repères de zones de rusticité hors France dans `CustomFrostDialog`. Respect des règles UI Pilmil (« Carnet de terrain × Objet-Outil ») et de `pilmil-ergonomie`.
- **Tests de captures d'écran Paparazzi (`:screenshots`)** : fiches cultures, plan du potager (à plat et perspective), accueil hebdomadaire, conseiller de placement, clé plantules, dialogue gelée/rusticité et carte pont vision en clair, sombre / mode nuit et allemand `fontScale = 2.0`.

## 4. Qualité de code & sécurité
- `ktlint` (`org.jlleitschuh.gradle.ktlint`, baselines héritées `:app` et `:shared`), Detekt, Kover, `:app:lintDebug`, tests JVM/KMP (dont couverture XML et catalogues 6 langues) et vérifications Paparazzi configurés dans `android.yml`.
- Vérification automatisée dans `android.yml` de l'absence de `android.permission.INTERNET` sur le manifeste Android fusionné.

## 5. Feuille de route iOS
- **État actuel** : catalogues, moteurs et interface sont en Kotlin / Compose Multiplatform (`:shared`), coque iOS (`iosApp/`) consolidée avec contrat de pont synchrone `PlatformVisionBridge` (`CoreMLVisionBridge.swift`, `IosVisionBridgeRegistry`) et carte UI explicite `VisionBridgeUnavailableCard` tant qu'aucun modèle Core ML n'est embarqué.
- **Étapes** :
  1. **Éprouver sur iPhone physique** (non réalisable sur CI macOS / conteneur Linux) : persistance locale, sélecteur de photos, rappels `UNUserNotificationCenter`, VoiceOver et Dynamic Type.
  2. Publier une v1 iOS sans diagnostic photo (soumission App Store soumise à accord explicite du mainteneur).
  3. Embarquer un modèle `.mlmodelc` validé dans le pont `CoreMLVisionBridge.swift`.

## 6. État honnête des preuves (décembre 2026)
- **Prouvé localement** : ressources XML 6 langues (`fr`, `en`, `de`, `es`, `it`, `nl`) et catalogues multilingues (`MultilingualCatalogLocalization` + tests automatisés), localisations 6 langues actives sur l'accueil (`DashboardScreen`), le plan hebdomadaire, le conseiller de placement, la clé des plantules, `CustomFrostDialog` et les toasts Android ; moteur hebdomadaire « Cette semaine au potager » ; successions 4 ans / maladies du sol / filtre climat / compagnonnage en direct / espacement 30×30 cm ; synchronisation sécurisée `GardenSyncBridge` testée contre la perte de données concurrente ; clé visuelle hors-ligne « Semis ou adventice ? » (30 profils) ; pont vision iOS (`VisionBridgeContract` + état UI neutre/iOS) ; `ktlint`, Detekt, Kover, `:app:lintDebug`, absence d'`INTERNET` dans le manifeste fusionné, 25 captures Paparazzi clair/sombre/`fontScale = 2.0`, parcours émulateur Android clair/sombre/`fontScale = 2.0` et analyse [`docs/analyse-concurrents.md`](docs/analyse-concurrents.md).
- **En attente de la fusion de la PR #48** : basculement des écrans hérités Catalogue, Potager, Docteur et Grainothèque de `localizedName()`/`localizedLabel()` (anglais hors FR) vers `localizedName6()`/`localizedLabel6()` (`de`, `es`, `it`, `nl`), différé pour éviter tout conflit de fichiers.
- **Requiert des photos terrain réelles** : ré-entraînement v1.5 du classifieur `sillon_disease` (`mildiou`, `alternariose`, `rouille`, `sain`), amélioration du détecteur `sillon_detector.tflite` et entraînement d'un modèle photo dédié pour l'Extension B (« Semis ou adventice ? »).
- **Requiert un appareil iOS physique** : validation terrain de la coque iOS (stockage, rappels, capture photo, accessibilité VoiceOver et inférence Core ML).
- **Requiert une soumission boutique (accord explicite requis)** : publication Play Store, F-Droid et App Store.
