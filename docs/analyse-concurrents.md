# Analyse concurrentielle — Sillon face aux références du potager (2026)

> Complément factuel à [`docs/benchmarks/market-audit.md`](benchmarks/market-audit.md).
> Dernière mise à jour : décembre 2026.

## 1. Synthèse comparative

| Critère | GrowVeg | Seedtime | Fryd | Permapôtes | PictureThis | Sillon |
| --- | --- | --- | --- | --- | --- | --- |
| Modèle économique | Abonnement annuel | Freemium / abonnement | Freemium / abonnement | Gratuit / soutien | Abonnement annuel | Libre (MPL-2.0), gratuit |
| Hors-ligne intégral | Non (application web) | Non (cloud requis) | Partiel | Partiel (PWA) | Non (cloud requis) | Oui (zéro permission `INTERNET`) |
| Compte utilisateur requis | Oui | Oui | Oui | Oui | Oui | Non |
| Plan en carrés & espacement | Oui | Oui | Oui | Oui | Non | Oui (grille 30×30 cm + schéma `Canvas`) |
| Plan d'actions hebdomadaire | Partiel (rappels email) | Oui (cœur du produit) | Partiel | Basique | Non | Oui (« Cette semaine au potager », hors-ligne) |
| Rotation 4 ans & maladies du sol | Rotation basique | Basique | Rotation + compagnonnage | Basique | Non | Oui (pause par famille + persistance sourcée) |
| Compagnonnage en direct au placement | Oui | Limité | Oui | Oui | Non | Oui (orthogonaux/diagonaux + niveau de preuve) |
| Diagnostic maladies hors-ligne | Non | Non | Non | Non | Non (cloud) | Oui (LiteRT Android + clé clinique manuelle) |
| Clé visuelle « Semis ou adventice ? » | Non | Non | Non | Non | Partiel (cloud) | Oui (clé structurée 30 profils hors-ligne) |
| Multilingue (fr/en/de/es/it/nl) | Anglais dominant | Anglais | Allemand / anglais | Français | Oui | Ressources XML + accueil/nouveaux modules (écrans hérités après PR #48) |
| Export ouvert sans verrou | Non | Limité | Non | Limité | Non | Oui (JSON, CSV, coffre `.pilmil` chiffré) |

## 2. Positionnement face à chaque acteur

### GrowVeg
GrowVeg excelle sur la clarté de son planificateur visuel, le guide d'espacement par culture et le calcul automatique de rotation entre saisons. Sillon reprend cette exigence avec un guide visuel d'espacement par carré de 30×30 cm (`SpacingGuideCanvas`), une vérification de rotation sur 4 ans couplée aux maladies persistantes du sol et des suggestions de successions culturales directement sur la case sélectionnée, le tout en natif sans abonnement ni compte distant.

### Seedtime
Seedtime s'est démarqué grâce à son calendrier d'actions hebdomadaires automatiquement généré depuis la date de dernière gelée et le plan du potager. Sillon propose désormais un plan « Cette semaine au potager » (`WeeklyActionPlanner`) qui calcule localement les semis sous abri, semis en pleine terre, repiquages, suivis sanitaires, contrôles d'humidité contextuels et récoltes actives, avec validation en un geste dans un journal local indépendant et sans minuteur rigide d'arrosage.

### Fryd
Fryd met l'accent sur le compagnonnage interactif, l'adaptation européenne et les conseils pratiques de culture. Sillon apporte un compagnonnage bidimensionnel en direct (voisins orthogonaux et diagonaux) priorisant les conflits (`AVOID > FAVORABLE > NEUTRAL`) avec mention explicite du niveau de preuve (étayé, plausible ou tradition), ainsi qu'une traduction en six langues européennes (`fr`, `en`, `de`, `es`, `it`, `nl`) et des repères de zones de rusticité hors France.

### Permapôtes
Permapôtes est apprécié en France pour sa communauté et sa pédagogie autour de la permaculture, mais reste tributaire d'un compte distant et d'une interface web. Sillon vise la même accessibilité pédagogique pour les jardiniers francophones tout en éliminant toute dépendance réseau, en qualifiant les associations de manière transparente et en offrant une application native utilisable au fond du jardin sans couverture mobile.

### PictureThis
PictureThis domine la reconnaissance visuelle grand public sur smartphone mais impose un modèle payant récurrent et téléverse chaque photo vers des serveurs distants. Sillon assume une approche différente : diagnostic local LiteRT sur Android (13 classes, jamais d'envoi d'image), clé clinique manuelle complète, bascule « Semis ou adventice ? » structurée hors-ligne pour les 18 cultures principales et 12 adventices européennes, et transparence totale sur l'absence actuelle de modèle Core ML intégré sur iOS.

## 3. Écarts restants assumés

- **Écrans hérités en `de`/`es`/`it`/`nl`** : les ressources XML et les nouveaux modules sont intégralement traduits dans les 6 langues ; le basculement des écrans hérités Catalogue, Potager, Docteur et Grainothèque vers `localizedName6()`/`localizedLabel6()` est différé jusqu'à la fusion de la PR #48.
- **Reconnaissance photo des plantules (Extension B)** : la clé visuelle structurée hors-ligne est livrée ; l'entraînement et l'embarquement d'un modèle photo dédié exigent un jeu d'images terrain annotées sous licences compatibles et une validation sur photos jamais vues.
- **Amélioration continue du modèle de maladies** : l'élargissement des classes minoritaires (`mildiou`, `alternariose`, `rouille`, `sain`) et du détecteur `sillon_detector.tflite` requiert de nouvelles photos terrain réelles hors dépôt.
- **Application iOS** : la coque `:shared` + `iosApp/` et le contrat de pont Core ML / LiteRT sont en place ; une validation complète sur iPhone physique et l'intégration effective d'un modèle Core ML restent à conduire avant une publication App Store.
- **Périmètre botanique** : Sillon reste centré sur le potager vivrier et les aromatiques ; la reconnaissance d'arbres d'ornement ou de plantes d'appartement rares (point fort de PictureThis) ne fait pas partie de la feuille de route.

## 4. Sources (consultées en décembre 2026)

Les caractéristiques des produits concurrents résumées ci-dessus s'appuient sur leurs présentations publiques et l'audit interne [`docs/benchmarks/market-audit.md`](benchmarks/market-audit.md) ; les tarifs, langues et fonctionnalités hors ligne peuvent évoluer :
- GrowVeg (Garden Planner, tarifs et FAQ) : https://www.growveg.com/
- Seedtime (calendrier de semis et formules) : https://seedtime.us/
- Fryd (planificateur, compagnonnage et application mobile) : https://fryd.app/
- Permapôtes (potager, calendrier et communauté francophone) : https://www.permapotes.com/
- PictureThis (diagnostic photo et abonnement) : https://www.picturethisai.com/
- USDA Plant Hardiness Zone Map (référence indicative de plages minimales hivernales) : https://planthardiness.ars.usda.gov/
